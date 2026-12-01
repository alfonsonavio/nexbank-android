package com.alfonsonavio.nexbank.core.network.mapper

import com.alfonsonavio.nexbank.core.model.TransferRejectionReason

/** Business error codes of the contract; unknown or missing codes become [TransferRejectionReason.OTHER]. */
internal fun String?.toTransferRejectionReason(): TransferRejectionReason = when (this) {
    "INSUFFICIENT_FUNDS" -> TransferRejectionReason.INSUFFICIENT_FUNDS
    "ACCOUNT_BLOCKED" -> TransferRejectionReason.ACCOUNT_BLOCKED
    "SAME_ACCOUNT" -> TransferRejectionReason.SAME_ACCOUNT
    "INVALID_IBAN" -> TransferRejectionReason.INVALID_IBAN
    "LIMIT_EXCEEDED" -> TransferRejectionReason.LIMIT_EXCEEDED
    else -> TransferRejectionReason.OTHER
}
