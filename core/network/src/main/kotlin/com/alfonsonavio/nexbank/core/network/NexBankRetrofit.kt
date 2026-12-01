package com.alfonsonavio.nexbank.core.network

import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Retrofit instance for the NexBank API.
 *
 * [baseUrl] must end with`/` (for example `http://10.0.2.2:80080/api/v1/`), so that relative
 * endpoint paths are appended to it
 */
internal fun createNexBankRetrofit(baseUrl: HttpUrl, okHttpClient: OkHttpClient): Retrofit {
    require(baseUrl.encodedPath.endsWith("/")) { "Base URL must end with '/'" }

    return Retrofit
        .Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(networkJson.asConverterFactory("application/json; charset=UTF-8".toMediaType()))
        .build()
}
