package com.alfonsonavio.nexbank.core.domain.usecase

import com.alfonsonavio.nexbank.core.domain.repository.AccountRepository
import com.alfonsonavio.nexbank.core.model.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Accounts that can be the source of a transfer: active, with money available to spend,
 * grouped by currency and ordered by available balance, highest first.
 */
class ObserveTransferSourceAccountsUseCase(private val accountRepository: AccountRepository) {
    operator fun invoke(): Flow<List<Account>> = accountRepository.observeAccounts().map { accounts ->
        accounts
            .filter { it.canSendMoney && it.availableBalance.isPositive }
            .sortedWith(
                compareBy<Account> { it.currency.currencyCode }
                    .thenByDescending { it.availableBalance.amount },
            )
    }
}
