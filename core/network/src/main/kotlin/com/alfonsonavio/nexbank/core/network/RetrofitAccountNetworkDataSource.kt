package com.alfonsonavio.nexbank.core.network

import com.alfonsonavio.nexbank.core.model.Account
import com.alfonsonavio.nexbank.core.network.api.AccountApi
import com.alfonsonavio.nexbank.core.network.mapper.toDomain

internal class RetrofitAccountNetworkDataSource(private val api: AccountApi) : AccountNetworkDataSource {
    override suspend fun getAccounts(): List<Account> = apiCall { api.getAccounts().map { it.toDomain() } }
}
