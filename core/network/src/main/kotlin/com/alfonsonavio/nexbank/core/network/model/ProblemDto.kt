package com.alfonsonavio.nexbank.core.network.model

import kotlinx.serialization.Serializable

/**
 * Error body of the NexBank API (RFC 9457 Problem Details plus `code` and `traceId`).
 * Every field is optional: reading an error must never fail.
 */
@Serializable
internal data class ProblemDto(
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val code: String? = null,
    val traceId: String? = null,
)
