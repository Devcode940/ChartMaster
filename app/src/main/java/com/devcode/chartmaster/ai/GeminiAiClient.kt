package com.devcode.chartmaster.ai

import com.devcode.chartmaster.BuildConfig
import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.GenerateContentResponse
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

/**
 * Shared Gemini access for the app's AI features.
 *
 * Encapsulates model configuration, content-generation setup and the primary/fallback
 * retry behaviour so every screen that talks to Gemini (the Chart Tutor, the AI Assistant)
 * uses the same tuning, safety settings and error handling.
 *
 * Model ids are injected at build time from [com.devcode.chartmaster.BuildConfig]; the
 * fallback keeps features usable when the primary model is overloaded, rate-limited or
 * temporarily unavailable.
 */
class GeminiAiClient(
    private val firebaseAi: FirebaseAI,
    primaryModelId: String = BuildConfig.PRIMARY_AI_MODEL,
    fallbackModelId: String = BuildConfig.FALLBACK_AI_MODEL
) {

    private val primaryModel: GenerativeModel = firebaseAi.generativeModel(primaryModelId)
    private val fallbackModel: GenerativeModel = firebaseAi.generativeModel(fallbackModelId)

    /**
     * Streams a response from the primary model, automatically retrying the call against
     * the fallback model on transient errors or timeouts.
     *
     * The full generation — including streaming — is wrapped in [GENERATION_TIMEOUT_MS],
     * so a stalled stream cannot hang indefinitely. [onChunk] is invoked for each streamed
     * text delta so the caller can update a live UI; the final [Result] carries the complete
     * response text.
     *
     * Transient failures are those caused by temporary conditions that a retry can fix
     * (timeouts, overloaded/rate-limited/unavailable servers, exceeded quota). Non-transient
     * failures (bad request, invalid arguments, permission denied, etc.) are not retried.
     *
     * On primary failure the fallback model re-runs the full stream; [onChunk] is then
     * invoked with the fallback's own accumulated text, so the caller's live view never
     * mixes primary and fallback output. The final [Result] carries the successful attempt's
     * complete response text.
     */
    suspend fun generateContentStream(
        contents: List<Content>,
        systemInstruction: Content? = null,
        generationConfig: GenerationConfig? = null,
        onChunk: (String) -> Unit = {}
    ): Result<String> = runWithFallback(
        request = { streamFrom(primaryModel, contents, systemInstruction, generationConfig, onChunk) },
        fallback = { streamFrom(fallbackModel, contents, systemInstruction, generationConfig, onChunk) }
    )

    private suspend fun streamFrom(
        model: GenerativeModel,
        contents: List<Content>,
        systemInstruction: Content?,
        generationConfig: GenerationConfig?,
        onChunk: (String) -> Unit
    ): String = withTimeout(GENERATION_TIMEOUT_MS) {
        val buffer = StringBuilder()
        model.generateContentStream(
            contents,
            generationConfig = generationConfig,
            systemInstruction = systemInstruction
        ).collect { chunk: GenerateContentResponse ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    /**
     * Runs [primaryCall] against the primary model, and on a transient failure or
     * timeout retries the identical call against the fallback model. Non-transient
     * failures on the primary call propagate immediately.
     */
    private suspend fun <T> runWithFallback(
        request: suspend () -> T,
        fallback: suspend () -> T
    ): Result<T> = try {
        Result.success(request())
    } catch (timeout: TimeoutCancellationException) {
        try {
            Result.success(fallback())
        } catch (fallbackEx: Exception) {
            Result.failure(fallbackEx)
        }
    } catch (cancellation: CancellationException) {
        // Genuine coroutine cancellation (e.g. the screen left) — propagate untouched.
        Result.failure(cancellation)
    } catch (ex: Exception) {
        if (isTransientFailure(ex)) {
            try {
                Result.success(fallback())
            } catch (fallbackEx: Exception) {
                Result.failure(fallbackEx)
            }
        } else {
            Result.failure(ex)
        }
    }

    private companion object {
        const val GENERATION_TIMEOUT_MS = 90_000L

        // HTTP statuses that indicate a temporary condition a retry can resolve.
        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("""HTTP status code: (429|503|504)""")
        // HTTP statuses that indicate a permanent, non-retryable failure.
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("""HTTP status code: (400|401|403)""")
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
            "internal error",
            "backend error",
            "try again",
        )

        /**
         * Determines whether [ex] represents a transient failure that a retry against the
         * fallback model can plausibly resolve.
         */
        fun isTransientFailure(ex: Exception): Boolean {
            // Some failures are surfaced as plain exceptions without a helpful type.
            if (ex is java.io.IOException) {
                return true
            }
            val message = ex.message?.lowercase() ?: ""

            // Firebase AI wraps API failures in a GoogleApiException-like type whose message
            // contains the HTTP status code. A non-transient status means the request itself
            // is wrong — retrying it against the fallback model will fail identically.
            if (NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            if (TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return true
            }

            return TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> message.contains(phrase) }
        }
    }
}
