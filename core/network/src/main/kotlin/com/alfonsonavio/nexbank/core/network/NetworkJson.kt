package com.alfonsonavio.nexbank.core.network

import kotlinx.serialization.json.Json

/**
 * JSON configuration for the NexBank API.
 *
 * - Unknown fields are ignored, so new backend fields never break installed app versions.
 * - Missing nullable fields are read as null.
 */
internal val networkJson =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
