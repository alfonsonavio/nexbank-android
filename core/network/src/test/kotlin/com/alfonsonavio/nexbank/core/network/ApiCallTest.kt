package com.alfonsonavio.nexbank.core.network

import com.alfonsonavio.nexbank.core.model.NexBankError
import com.alfonsonavio.nexbank.core.model.TransferRejectionReason
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiCallTest {
    @Test
    fun `successful call returns its value`() = runTest {
        assertEquals(42, apiCall { 42 })
    }

    @Test
    fun `connection failure is a network error`() {
        val error = failureOf { throw IOException("Connection refused") }

        assertTrue(error is NexBankError.Network)
    }

    @Test
    fun `401 means the session expired`() {
        assertTrue(failureOf { throw httpError(401) } is NexBankError.SessionExpired)
    }

    @Test
    fun `404 means not found`() {
        assertTrue(failureOf { throw httpError(404) } is NexBankError.NotFound)
    }

    @Test
    fun `422 carries the business reason from the problem body`() {
        val error = failureOf { throw httpError(422, problem(code = "INSUFFICIENT_FUNDS")) }

        assertEquals(TransferRejectionReason.INSUFFICIENT_FUNDS, (error as NexBankError.Rejected).reason)
    }

    @Test
    fun `422 with an unknown code is rejected for another reason`() {
        val error = failureOf { throw httpError(422, problem(code = "NEW_RULE")) }

        assertEquals(TransferRejectionReason.OTHER, (error as NexBankError.Rejected).reason)
    }

    @Test
    fun `server error keeps the trace id for support`() {
        val error = failureOf { throw httpError(500, problem(code = "INTERNAL_ERROR")) }

        assertEquals("6f1c2a9e8b7d4c3a", (error as NexBankError.Unexpected).traceId)
    }

    @Test
    fun `error body that is not JSON does not hide the error`() {
        val error = failureOf { throw httpError(502, "<html>Bad Gateway</html>") }

        assertNull((error as NexBankError.Unexpected).traceId)
    }

    @Test
    fun `invalid data from the backend is unexpected`() {
        val error = failureOf { throw IllegalArgumentException("Invalid IBAN check digits") }

        assertTrue(error is NexBankError.Unexpected)
    }

    @Test
    fun `cancellation is not turned into an error`() {
        assertThrows(CancellationException::class.java) {
            runTest { apiCall { throw CancellationException("Screen closed") } }
        }
    }

    private fun failureOf(block: suspend () -> Unit): NexBankError = assertThrows(NexBankError::class.java) {
        runTest { apiCall(block) }
    }

    private fun httpError(code: Int, body: String = ""): HttpException =
        HttpException(Response.error<Unit>(code, body.toResponseBody(PROBLEM_JSON)))

    private fun problem(code: String): String =
        """
        {
          "type": "https://api.nexbank.dev/problems/example",
          "title": "Example",
          "status": 422,
          "code": "$code",
          "traceId": "6f1c2a9e8b7d4c3a"
        }
        """.trimIndent()

    private companion object {
        val PROBLEM_JSON = "application/problem+json".toMediaType()
    }
}
