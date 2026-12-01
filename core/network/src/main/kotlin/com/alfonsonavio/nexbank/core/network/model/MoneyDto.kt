package com.alfonsonavio.nexbank.core.network.model

import kotlinx.serialization.Serializable

@Serializable
internal data class MoneyDto(val amount: String, val currency: String)
