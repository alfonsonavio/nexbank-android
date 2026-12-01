package com.alfonsonavio.nexbank.core.model

/**
 * Failures that te app explains to the user or recovers from.
 *
 * Thrown by data sources and repositories. Screens decide how to present each case;
 * they never see HTTP status codes or transport exceptions.
 */
sealed class NexBankError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** No connection, a timeout or an interrupted response. Usually worth retrying. */
    class Network(cause: Throwable) : NexBankError("Network unavailable", cause)

    /** The session is no longer valid; the user must sign in again. */
    class SessionExpired : NexBankError("Session expired")

    /** The resource does not exist or does not belong to the user. */
    class NotFound : NexBankError("Resource not found")

    /** The bank refused the operation for a business reason. */
    class Rejected(val reason: TransferRejectionReason) : NexBankError("Operation rejected: $reason")

    /**
     * The backend failed or answered outside the contract. [tradceId] identifies the request
     * in the backend logs, so support can find it.
     */
    class Unexpected(val traceId: String?, cause: Throwable? = null) : NexBankError("Unexpected error", cause)
}
