package com.alfonsonavio.nexbank.core.network.mapper

import com.alfonsonavio.nexbank.core.model.Account
import com.alfonsonavio.nexbank.core.model.AccountId
import com.alfonsonavio.nexbank.core.model.AccountStatus
import com.alfonsonavio.nexbank.core.model.AccountType
import com.alfonsonavio.nexbank.core.model.Iban
import com.alfonsonavio.nexbank.core.model.Money
import com.alfonsonavio.nexbank.core.network.model.AccountDto
import com.alfonsonavio.nexbank.core.network.model.MoneyDto
import java.time.Instant

internal fun AccountDto.toDomain(): Account = Account(
    id = AccountId(id),
    iban = Iban.of(iban),
    alias = alias?.takeIf { it.isNotBlank() },
    type = type.toAccountType(),
    status = status.toAccountStatus(),
    balance = balance.toDomain(),
    availableBalance = availableBalance.toDomain(),
    createdAt = Instant.parse(createdAt),
)

internal fun MoneyDto.toDomain(): Money = Money.of(amount, currency)

private fun String.toAccountType(): AccountType = when (this) {
    "CHECKING" -> AccountType.CHECKING
    "SAVINGS" -> AccountType.SAVINGS
    else -> AccountType.OTHER
}

/** An unknown status is treated as blocked: when in doubt, the account cannot send money. */
private fun String.toAccountStatus(): AccountStatus = when (this) {
    "ACTIVE" -> AccountStatus.ACTIVE
    "BLOCKED" -> AccountStatus.BLOCKED
    "CLOSED" -> AccountStatus.CLOSED
    else -> AccountStatus.BLOCKED
}
