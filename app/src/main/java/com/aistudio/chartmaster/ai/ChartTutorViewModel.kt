package com.aistudio.chartmaster.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.chartmaster.BuildConfig
import com.aistudio.chartmaster.data.TextbookSeedData
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "ChartTutorVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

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

sealed interface ChartTutorUiState {
    data object Idle : ChartTutorUiState
    data object Loading : ChartTutorUiState
    data class Streaming(val text: String) : ChartTutorUiState
    data class Success(val text: String) : ChartTutorUiState
    data class Error(val message: String) : ChartTutorUiState
}

class ChartTutorViewModel : ViewModel() {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(buildTutorSystemPrompt()) }
        )

    private val primaryModel by lazy {
        createModel(modelName = BuildConfig.PRIMARY_AI_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = BuildConfig.FALLBACK_AI_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<ChartTutorUiState>(ChartTutorUiState.Idle)
    val uiState: StateFlow<ChartTutorUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun analyzeChart(bitmap: Bitmap, userQuestion: String) {
        val trimmedQuestion = userQuestion.trim().ifBlank {
            "Analyze this Forex chart screenshot strictly following the educational sections."
        }
        viewModelScope.launch {
            _uiState.value = ChartTutorUiState.Loading
            try {
                val prompt = content {
                    image(bitmap)
                    text(trimmedQuestion)
                }
                val fullText = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.value = ChartTutorUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                if (fullText.isNotBlank()) {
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
                _uiState.value = ChartTutorUiState.Error(
                    e.localizedMessage ?: "Unable to analyze screenshot right now."
                )
            }
        }
    }

    fun reset() {
        _uiState.value = ChartTutorUiState.Idle
    }
}
