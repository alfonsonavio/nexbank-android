package com.alfonsonavio.nexbank.core.domain

import com.alfonsonavio.nexbank.core.domain.repository.AccountRepository
import com.alfonsonavio.nexbank.core.model.Account
import com.sun.jdi.Value
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory [AccountRepository] whose accounts the test controls. */
class FakeAccountRepository : AccountRepository {
    private val accounts = MutableStateFlow<List<Account>>(emptyList())

    fun setAccounts(value: List<Account>) {
        accounts.value = value
    }

    override fun observeAccounts(): Flow<List<Account>> = accounts

    override suspend fun refresh() = Unit
}
