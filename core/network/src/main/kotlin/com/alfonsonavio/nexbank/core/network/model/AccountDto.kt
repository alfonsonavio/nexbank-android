package com.alfonsonavio.nexbank.core.network.model

import kotlinx.serialization.Serializable

/** An account exactly as the API sends it (see `docs/api/nexbank-api.yaml`). */
@Serializable
internal data class AccountDto(
    val id: String,
    val iban: String,
    val alias: String?,
    val type: String,
    val status: String,
    val balance: MoneyDto,
    val availableBalance: MoneyDto,
    val createdAt: String,
)
