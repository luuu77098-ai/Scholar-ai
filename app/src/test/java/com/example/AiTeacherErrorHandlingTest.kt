package com.example

import com.example.ai.AiTeacherRepository
import com.google.firebase.ai.type.UnknownException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.EOFException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AiTeacherErrorHandlingTest {

    private fun makeUnknownException(message: String, cause: Throwable?): UnknownException {
        val ctor = UnknownException::class.java.getDeclaredConstructor(String::class.java, Throwable::class.java)
        ctor.isAccessible = true
        return ctor.newInstance(message, cause)
    }

    private fun makeTimeoutCancellation(): TimeoutCancellationException {
        var captured: TimeoutCancellationException? = null
        runBlocking {
            try {
                withTimeout(1L) {
                    kotlinx.coroutines.delay(50L)
                }
            } catch (e: TimeoutCancellationException) {
                captured = e
            }
        }
        return requireNotNull(captured)
    }

    @Test
    fun `treats UnknownException wrapping transient network IO as retryable`() {
        val timeoutErr = makeUnknownException("Something unexpected happened.", SocketTimeoutException("Read timed out"))
        val eofErr = makeUnknownException("Something unexpected happened.", EOFException("Stream closed"))
        val resetErr = makeUnknownException("Something unexpected happened.", IllegalStateException("Connection reset by peer"))
        val innerTimeout = makeUnknownException("Something unexpected happened.", makeTimeoutCancellation())
        assertTrue(AiTeacherRepository.isTransientAiFailure(timeoutErr))
        assertTrue(AiTeacherRepository.isTransientAiFailure(eofErr))
        assertTrue(AiTeacherRepository.isTransientAiFailure(resetErr))
        assertTrue(AiTeacherRepository.isTransientAiFailure(innerTimeout))
    }

    @Test
    fun `never falls back on cancellation, App Check, or HTTP 403`() {
        val appCheckErr = makeUnknownException("Something unexpected happened.", IllegalStateException("App Check token failed"))
        val forbiddenErr = makeUnknownException("Something unexpected happened.", IllegalStateException("HTTP 403 Forbidden"))
        val cancelErr = makeUnknownException("Something unexpected happened.", CancellationException("Job cancelled"))
        val bareUnknown = makeUnknownException("Something unexpected happened.", null)
        assertFalse(AiTeacherRepository.isTransientAiFailure(appCheckErr))
        assertFalse(AiTeacherRepository.isTransientAiFailure(forbiddenErr))
        assertFalse(AiTeacherRepository.isTransientAiFailure(cancelErr))
        assertFalse(AiTeacherRepository.isTransientAiFailure(CancellationException("cancelled")))
        assertFalse(AiTeacherRepository.isTransientAiFailure(bareUnknown))
    }

    @Test
    fun `describeError unwraps UnknownException to surface real cause`() {
        val dnsErr = makeUnknownException("Something unexpected happened.", UnknownHostException("firebasevertexai.googleapis.com"))
        val detailErr = makeUnknownException("Something unexpected happened.", IllegalStateException("Bad SSE payload"))
        val innerTimeout = makeUnknownException("Something unexpected happened.", makeTimeoutCancellation())
        val bareUnknown = makeUnknownException("Something unexpected happened.", null)

        assertTrue(AiTeacherRepository.describeError(dnsErr).contains("internet", ignoreCase = true))
        assertTrue(AiTeacherRepository.describeError(detailErr).contains("Bad SSE payload"))
        assertFalse(AiTeacherRepository.describeError(detailErr).contains("Something unexpected happened."))
        assertTrue(AiTeacherRepository.describeError(innerTimeout).contains("timed out", ignoreCase = true))
        assertTrue(AiTeacherRepository.describeError(bareUnknown).contains("Retry", ignoreCase = true))
    }
}
