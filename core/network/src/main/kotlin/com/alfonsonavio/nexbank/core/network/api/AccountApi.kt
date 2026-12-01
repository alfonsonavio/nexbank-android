package com.alfonsonavio.nexbank.core.network.api

import com.alfonsonavio.nexbank.core.network.model.AccountDto
import retrofit2.http.GET

/** Account endpoints of the NexBank API (`docs/api/nexbank-api.yaml`), */
internal interface AccountApi {
    @GET("accounts")
    suspend fun getAccounts(): List<AccountDto>
}
