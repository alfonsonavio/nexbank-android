package com.alfonsonavio.nexbank.core.network.model

import kotlinx.serialization.Serializable

/** A transaction exactly as the API sends it (see `docs/api/nexbank-api.yaml`). */
@Serializable
internal data class TransactionDto(
    val id: String,
    val accountId: String,
    val direction: String,
    val category: String,
    val status: String,
    val amount: MoneyDto,
    val balanceAfter: MoneyDto?,
    val description: String,
    val counterpartyName: String?,
    val counterpartyIban: String?,
    val transferId: String?,
    val bookedAt: String,
    val valueDate: String,
)
