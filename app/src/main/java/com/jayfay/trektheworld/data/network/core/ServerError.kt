package com.jayfay.trektheworld.data.network.core

import kotlinx.serialization.Serializable

class ServerError(
    override val message: String? = null,
    val code: String? = null
) : Throwable(message)

class EmptyResponse(override val message: String? = null) : Throwable(message)

@Serializable
data class ErrorResponse(
    val error: ErrorObject? = null,
    val result: Boolean
)

@Serializable
data class ErrorObject(
    val message: String? = null,
    val code: String
)