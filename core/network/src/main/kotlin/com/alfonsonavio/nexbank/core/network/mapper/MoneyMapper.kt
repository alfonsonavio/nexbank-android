package com.alfonsonavio.nexbank.core.network.mapper

import com.alfonsonavio.nexbank.core.model.Money
import com.alfonsonavio.nexbank.core.network.model.MoneyDto

internal fun MoneyDto.toDomain(): Money = Money.of(amount, currency)
