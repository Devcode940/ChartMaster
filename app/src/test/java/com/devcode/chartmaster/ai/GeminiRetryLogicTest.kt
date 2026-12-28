package com.devcode.chartmaster.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Unit tests for the retry/fallback logic of [GeminiAiClient]:
 * - [isTransientFailure] classification (top-level, testable without Firebase)
 * - [GeminiAiClient.runWithFallback] control flow and cancellation semantics
 * - [friendlyAiError] ensuring raw exception text never leaks into UI messages
 */
class GeminiRetryLogicTest {

    // ------------------------------------------------------------------
    // isTransientFailure classification
    // ------------------------------------------------------------------

    @Test
    fun ioExceptionIsTransient() {
        assertTrue(isTransientFailure(java.io.IOException("connection reset")))
    }

    @Test
    fun rateLimitedHttpStatusIsTransient() {
        assertTrue(isTransientFailure(Exception("Request failed: HTTP status code: 429")))
    }

    @Test
    fun serviceUnavailableHttpStatusIsTransient() {
        assertTrue(isTransientFailure(Exception("Request failed: HTTP status code: 503")))
    }

    @Test
    fun gatewayTimeoutHttpStatusIsTransient() {
        assertTrue(isTransientFailure(Exception("Request failed: HTTP status code: 504")))
    }

    @Test
    fun badRequestHttpStatusIsNotTransient() {
        assertFalse(isTransientFailure(Exception("Request failed: HTTP status code: 400")))
    }

    @Test
    fun unauthorizedHttpStatusIsNotTransient() {
        assertFalse(isTransientFailure(Exception("Request failed: HTTP status code: 401")))
    }

    @Test
    fun forbiddenHttpStatusIsNotTransient() {
        assertFalse(isTransientFailure(Exception("Request failed: HTTP status code: 403")))
    }

    @Test
    fun transientServerPhrasesAreDetected() {
        val phrases = listOf(
            "The model is OVERLOADED, try again later",
            "high demand right now",
            "Resource exhausted. Please try again later.",
            "Quota exceeded for the project",
            "rate limit reached",
            "Too many requests",
            "Deadline exceeded",
            "Internal error encountered",
            "backend error"
        )
        phrases.forEach { message ->
            assertTrue("Expected transient: $message", isTransientFailure(Exception(message)))
        }
    }

    @Test
    fun unknownErrorIsNotTransient() {
        assertFalse(isTransientFailure(IllegalStateException("something broke locally")))
        assertFalse(isTransientFailure(Exception()))
    }

    // ------------------------------------------------------------------
    // runWithFallback control flow
    // ------------------------------------------------------------------

    /**
     * The lambdas passed to [GeminiAiClient.runWithFallback] never touch the injected
     * FirebaseAI instance, so a null reference is sufficient for these control-flow tests.
     */
    @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    private fun client(): GeminiAiClient =
        GeminiAiClient(firebaseAi = null, primaryModelId = "primary", fallbackModelId = "fallback")

    @Test
    fun successOnPrimarySkipsFallback() = runTest {
        var fallbackCalled = false
        val result = client().runWithFallback(
            request = { "ok" },
            fallback = { fallbackCalled = true; "fb" }
        )
        assertEquals("ok", result.getOrNull())
        assertFalse("Fallback must not run when primary succeeds", fallbackCalled)
    }

    @Test
    fun transientFailureRetriesFallback() = runTest {
        var fallbackCalled = false
        val result = client().runWithFallback<String>(
            request = { throw java.io.IOException("boom") },
            fallback = { fallbackCalled = true; "from-fallback" }
        )
        assertTrue("Transient failure must trigger the fallback", fallbackCalled)
        assertEquals("from-fallback", result.getOrNull())
    }

    @Test
    fun timeoutRetriesFallback() = runTest {
        var fallbackCalled = false
        val result = client().runWithFallback<String>(
            request = { throw TimeoutCancellationException("timed out") },
            fallback = { fallbackCalled = true; "late-ok" }
        )
        assertTrue("Local timeout must trigger the fallback", fallbackCalled)
        assertEquals("late-ok", result.getOrNull())
    }

    @Test
    fun nonTransientFailureDoesNotRetryFallback() = runTest {
        var fallbackCalled = false
        val ex = Exception("Request failed: HTTP status code: 400 — bad prompt")
        val result = client().runWithFallback<String>(
            request = { throw ex },
            fallback = { fallbackCalled = true; "fb" }
        )
        assertFalse("Non-transient failure must NOT hit the fallback", fallbackCalled)
        assertSame(ex, result.exceptionOrNull())
    }

    @Test
    fun fallbackFailureIsReportedAsFailedResult() = runTest {
        val fallbackEx = IllegalStateException("fallback also broken")
        val result = client().runWithFallback<String>(
            request = { throw java.io.IOException("primary down") },
            fallback = { throw fallbackEx }
        )
        assertSame(fallbackEx, result.exceptionOrNull())
    }

    @Test
    fun genuineCancellationIsRethrownNotWrapped() = runTest {
        val cancellation = CancellationException("job cancelled")
        try {
            client().runWithFallback<String>(
                request = { throw cancellation },
                fallback = { fail("fallback must not run on cancellation"); "fb" }
            )
            fail("CancellationException must be rethrown, not converted to Result.failure")
        } catch (e: CancellationException) {
            assertSame(cancellation, e)
        }
    }

    @Test
    fun cancellationRaisedInsideFallbackIsRethrown() = runTest {
        val cancellation = CancellationException("cancelled during fallback")
        try {
            client().runWithFallback<String>(
                request = { throw java.io.IOException("primary down") },
                fallback = { throw cancellation }
            )
            fail("Cancellation inside the fallback attempt must propagate untouched")
        } catch (e: CancellationException) {
            assertSame(cancellation, e)
        }
    }

    @Test
    fun cancelledCallerJobPreventsFallbackAttempt() = runBlocking {
        // A real coroutine whose job is cancelled mid-request: runWithFallback must NOT
        // start the fallback against a dead scope, and must rethrow the cancellation.
        var fallbackStarted = false
        var propagated = false
        val job = launch {
            try {
                client().runWithFallback<String>(
                    request = {
                        // Cancel our own job, then surface a plain cancellation like
                        // OkHttp/coroutines do when a call gets interrupted.
                        currentCoroutineContext[Job]?.cancel(null)
                        throw CancellationException("parent cancelled")
                    },
                    fallback = { fallbackStarted = true; "fb" }
                )
            } catch (e: CancellationException) {
                propagated = true
                throw e
            }
        }
        job.join()
        assertFalse("Fallback must not run once the caller's job is cancelled", fallbackStarted)
        assertTrue("Cancellation must propagate to the caller", propagated)
    }

    @Test
    fun cancellationAfterTransientFailureStopsBeforeFallback() = runBlocking {
        // Transient failure occurs, but the job gets cancelled before the retry starts:
        // ensureActive() must abort the retry instead of firing it into a dead scope.
        var fallbackStarted = false
        var propagated = false
        val job = launch {
            try {
                client().runWithFallback<String>(
                    request = {
                        currentCoroutineContext[Job]?.cancel(null)
                        throw java.io.IOException("primary down")
                    },
                    fallback = { fallbackStarted = true; "fb" }
                )
            } catch (e: CancellationException) {
                propagated = true
                throw e
            }
        }
        job.join()
        assertFalse("ensureActive must stop the retry on a cancelled job", fallbackStarted)
        assertTrue("Cancellation must propagate to the caller", propagated)
    }

    // ------------------------------------------------------------------
    // friendlyAiError — raw exception text must not leak into UI messages
    // ------------------------------------------------------------------

    @Test
    fun friendlyAiErrorHidesRawHttpDetails() {
        val message = friendlyAiError(
            Exception("Request failed: HTTP status code: 400, body: {\"api_key\":\"SECRET\"}")
        )
        assertFalse(message.contains("HTTP status code"))
        assertFalse(message.contains("SECRET"))
    }

    @Test
    fun friendlyAiErrorClassifiesTimeout() {
        assertTrue(
            friendlyAiError(TimeoutCancellationException("timeout")).contains("timed out")
        )
    }

    @Test
    fun friendlyAiErrorClassifiesNetworkProblem() {
        assertTrue(
            friendlyAiError(java.io.IOException("socket closed")).contains("Network")
        )
    }

    @Test
    fun friendlyAiErrorClassifiesTransientServiceFailure() {
        assertTrue(
            friendlyAiError(Exception("The model is overloaded"))
                .contains("temporarily unavailable")
        )
    }
}
