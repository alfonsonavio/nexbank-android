package com.alfonsonavio.nexbank.core.network

import com.alfonsonavio.nexbank.core.model.Account

/** Accounts as returned by the NexBank backend, already mapped to the domain. */
interface AccountNetworkDataSource {
    /** @throws com.alfonsonavio.nexbank.core.model.NexBankError on any failure. */
    suspend fun getAccounts(): List<Account>
}
