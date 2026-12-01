package com.alfonsonavio.nexbank.core.network.mapper

import com.alfonsonavio.nexbank.core.model.AccountId
import com.alfonsonavio.nexbank.core.model.Iban
import com.alfonsonavio.nexbank.core.model.Transaction
import com.alfonsonavio.nexbank.core.model.TransactionCategory
import com.alfonsonavio.nexbank.core.model.TransactionDirection
import com.alfonsonavio.nexbank.core.model.TransactionId
import com.alfonsonavio.nexbank.core.model.TransactionStatus
import com.alfonsonavio.nexbank.core.model.TransferId
import com.alfonsonavio.nexbank.core.network.model.TransactionDto
import java.time.Instant
import java.time.LocalDate

internal fun TransactionDto.toDomain(): Transaction = Transaction(
    id = TransactionId(id),
    accountId = AccountId(accountId),
    direction = direction.toTransactionDirection(),
    category = category.toTransactionCategory(),
    status = status.toTransactionStatus(),
    amount = amount.toDomain(),
    balanceAfter = balanceAfter?.toDomain(),
    description = description,
    counterpartyName = counterpartyName?.takeIf { it.isNotBlank() },
    counterpartyIban = counterpartyIban?.toIbanOrNull(),
    transferId = transferId?.takeIf { it.isNotBlank() }?.let(::TransferId),
    bookedAt = Instant.parse(bookedAt),
    valueDate = LocalDate.parse(valueDate),
)

/** No safe default exists: guessing the direction could show money moving the wrong way. */
private fun String.toTransactionDirection(): TransactionDirection = when (this) {
    "DEBIT" -> TransactionDirection.DEBIT
    "CREDIT" -> TransactionDirection.CREDIT
    else -> throw IllegalArgumentException("Unknown transaction direction: $this")
}

private fun String.toTransactionCategory(): TransactionCategory = when (this) {
    "TRANSFER_IN" -> TransactionCategory.TRANSFER_IN
    "TRANSFER_OUT" -> TransactionCategory.TRANSFER_OUT
    "CARD_PAYMENT" -> TransactionCategory.CARD_PAYMENT
    "DIRECT_DEBIT" -> TransactionCategory.DIRECT_DEBIT
    "DEPOSIT" -> TransactionCategory.DEPOSIT
    "WITHDRAWAL" -> TransactionCategory.WITHDRAWAL
    "FEE" -> TransactionCategory.FEE
    "INTEREST" -> TransactionCategory.INTEREST
    else -> TransactionCategory.OTHER
}

/** An unknown status is shown as pending: the movement is not confirmed as far as the app knows. */
private fun String.toTransactionStatus(): TransactionStatus = when (this) {
    "BOOKED" -> TransactionStatus.BOOKED
    "PENDING" -> TransactionStatus.PENDING
    else -> TransactionStatus.PENDING
}

/** The counterparty IBAN is informative only: an invalid one is dropped instead of failing the page. */
private fun String.toIbanOrNull(): Iban? = try {
    Iban.of(this)
} catch (e: IllegalArgumentException) {
    null
}
