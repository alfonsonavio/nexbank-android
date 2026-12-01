package com.alfonsonavio.nexbank.core.network

import com.alfonsonavio.nexbank.core.model.NexBankError
import com.alfonsonavio.nexbank.core.network.mapper.toTransferRejectionReason
import com.alfonsonavio.nexbank.core.network.model.ProblemDto
import java.io.IOException
import java.time.DateTimeException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Runs a backend call and translates every failure into a [NexBankError].
 *
 * Cancellation is deliberately not caught: it must propagate so that coroutines stop.
 */
internal suspend fun <T> apiCall(block: suspend () -> T): T = try {
    block()
} catch (e: HttpException) {
    throw e.toNexBankError()
} catch (e: IOException) {
    throw NexBankError.Network(e)
} catch (e: IllegalArgumentException) {
    // Includes SerializationException and invalid values rejected by the mappers.
    throw NexBankError.Unexpected(traceId = null, cause = e)
} catch (e: DateTimeException) {
    throw NexBankError.Unexpected(traceId = null, cause = e)
}

private fun HttpException.toNexBankError(): NexBankError {
    val problem = response()?.errorBody()?.string()?.let(::parseProblemOrNull)
    return when (code()) {
        401 -> NexBankError.SessionExpired()
        404 -> NexBankError.NotFound()
        422 -> NexBankError.Rejected(problem?.code.toTransferRejectionReason())
        else -> NexBankError.Unexpected(traceId = problem?.traceId, cause = this)
    }
}

private fun parseProblemOrNull(body: String): ProblemDto? = try {
    networkJson.decodeFromString(ProblemDto.serializer(), body)
} catch (e: SerializationException) {
    null
}
