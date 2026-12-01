package com.alfonsonavio.nexbank.core.domain.usecase

/** Reasons why a transfer cannot be sent, detected before it reaches the backend. */
enum class TransferValidationError {
    SOURCE_ACCOUNT_NOT_OPERATIONAL,
    CURRENCY_MISMATCH,
    INSUFFICIENT_FUNDS,
    SAME_ACCOUNT,
}
