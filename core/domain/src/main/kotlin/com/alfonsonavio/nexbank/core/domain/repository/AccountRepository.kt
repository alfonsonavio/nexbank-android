package com.alfonsonavio.nexbank.core.domain.repository

import com.alfonsonavio.nexbank.core.model.Account
import kotlinx.coroutines.flow.Flow

/**
 * The signed-in user's accounts.
 *
 * Offline-first: [observeAccounts] emits the locally stored accounts straight away and again
 * every time they change. [refresh] fetches fresh data from the backend and stores it, which
 * in turn makes [observeAccounts] emit the new values.
 */
interface AccountRepository {
    fun observeAccounts(): Flow<List<Account>>

    suspend fun refresh()
}
