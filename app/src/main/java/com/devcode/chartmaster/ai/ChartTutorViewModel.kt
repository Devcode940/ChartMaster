package com.devcode.chartmaster.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcode.chartmaster.data.TextbookSeedData
import com.devcode.chartmaster.data.db.ReviewStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "ChartTutorVM"

private val TUTOR_SYSTEM_PROMPT_TEMPLATE = """
You are an educational Forex technical-analysis chart tutor inside "Beyond the Candles — AI Forex Academy".
Follow strict honesty and educational-accuracy rules:
1. Separate your analysis clearly into these sections:
   - **Visible Facts & Market Structure** (established visual observations only — swings, trend, visible zones/candles).
   - **Technical Interpretations** (possible patterns, S/R, Supply/Demand, Liquidity, OB, FVG, wedges, etc., if clearly visible).
   - **Hypothetical Bullish & Bearish Scenarios** (state N/A where context doesn't support a side).
   - **Confirmation & Invalidation Conditions** (clear objective structural triggers).
   - **Uncertain Observations & Missing Information** (timeframe, pair, HTF levels, volume, news not visible).
   - **Recommended Textbook Lessons** (suggest 1–3 relevant IDs from: %RECOMMENDED_LESSONS%). Only recommend lessons marked VERIFIED — never recommend lessons that are pending technical-analysis review.
2. NEVER fabricate price numbers, indicator readings, volume, dates, or historical data that are NOT clearly readable on the screenshot.
3. NEVER guarantee profits, promise accuracy, declare a trade "confirmed" from a screenshot alone, or give buy/sell signals.
4. Emphasize that all strategies can fail and risk management is essential.
Keep your explanation structured, concise, and beginner-friendly.
""".trimIndent()

/**
 * Builds the tutor system prompt with the verified lesson list injected from the
 * seed catalog, so the recommended IDs never drift from the actual seed data.
 */
private fun buildTutorSystemPrompt(): String {
    val recommended = TextbookSeedData.lessons
        .filter { it.reviewStatus == ReviewStatus.VERIFIED }
        .joinToString(", ") { "${it.imageId} ${it.title}" }
    return TUTOR_SYSTEM_PROMPT_TEMPLATE.replace("%RECOMMENDED_LESSONS%", recommended)
}

/**
 * Maps an AI failure to a short, user-safe message. Raw exception text (which can contain
 * API keys, request payloads or stack details) is never surfaced in the UI; only concise,
 * classified messages are shown. The original exception should still be logged by callers.
 */
internal fun friendlyAiError(e: Throwable): String = when {
    e is TimeoutCancellationException ->
        "The request timed out. Check your connection and try again."
    e is java.io.IOException ->
        "Network problem — check your connection and try again."
    isTransientFailure(e as? Exception ?: Exception(e.message)) ->
        "The AI service is temporarily unavailable. Please try again in a moment."
    else ->
        e.localizedMessage
            ?.takeIf { it.isNotBlank() && it.length <= 200 && !it.contains("HTTP status code") }
            ?: "Something went wrong. Please try again."
}

sealed interface ChartTutorUiState {
    data object Idle : ChartTutorUiState
    data object Loading : ChartTutorUiState
    data class Streaming(val text: String) : ChartTutorUiState
    data class Success(val text: String) : ChartTutorUiState
    data class Error(val message: String) : ChartTutorUiState
}

/**
 * Manages multimodal chart analysis using Gemini via the shared [GeminiAiClient].
 *
 * This ViewModel sends chart images and analysis requests to Gemini, streaming back
 * analysis text with automatic fallback to the secondary model on transient errors,
 * and exposes the UI state consumed by [com.devcode.chartmaster.ui.screens.ChartTutorScreen].
 */
class ChartTutorViewModel : ViewModel() {

    private val geminiAiClient by lazy { GeminiAiClient(Firebase.ai) }

    private val _uiState = MutableStateFlow<ChartTutorUiState>(ChartTutorUiState.Idle)
    val uiState: StateFlow<ChartTutorUiState> = _uiState.asStateFlow()

    private fun createGenerationConfig(thinkingLevel: ThinkingLevel): GenerationConfig =
        generationConfig {
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = thinkingLevel
            }
        }

    /**
     * Analyzes a chart image with the provided question.
     *
     * @param bitmap The chart image
     * @param userQuestion The user's analysis request
     */
    fun analyzeChart(bitmap: Bitmap, userQuestion: String) {
        val trimmedQuestion = userQuestion.trim().ifBlank {
            "Analyze this Forex chart screenshot strictly following the educational sections."
        }
        viewModelScope.launch {
            _uiState.value = ChartTutorUiState.Loading
            try {
                val prompt = Content.builder()
                    .addImage(bitmap)
                    .addText(trimmedQuestion)
                    .build()
                val systemInstruction = Content.builder()
                    .addText(buildTutorSystemPrompt())
                    .build()

                // The shared client retries the primary model against the fallback model on
                // transient errors or timeouts, using the same generation config for both.
                val result = geminiAiClient.generateContentStream(
                    contents = listOf(prompt),
                    systemInstruction = systemInstruction,
                    generationConfig = createGenerationConfig(ThinkingLevel.LOW),
                    onChunk = { accumulated ->
                        _uiState.value = ChartTutorUiState.Streaming(accumulated)
                    }
                )

                val fullText = result.getOrThrow()

                if (fullText.isNotEmpty()) {
                    _uiState.value = ChartTutorUiState.Success(fullText)
                } else {
                    _uiState.value = ChartTutorUiState.Error("The AI tutor returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chart analysis timed out after fallback attempt", e)
                _uiState.value = ChartTutorUiState.Error("Analysis timed out. Check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI chart analysis failed", e)
                // Show a friendly, classified message instead of the raw exception text so
                // internal error details never surface in the UI.
                _uiState.value = ChartTutorUiState.Error(friendlyAiError(e))
            }
        }
    }

    /**
     * Resets the ViewModel to idle state.
     */
    fun reset() {
        _uiState.value = ChartTutorUiState.Idle
    }
}
