package com.jayfay.trektheworld.data.network.core

sealed class ServerResult<out T> {
    data class Success<out T>(val result: T) : ServerResult<T>()
    data class Error<out T>(val message: String, val code: String? = null, val data: String? = null) : ServerResult<T>()

    fun isFailure() = this is Error

    fun isSuccess() = this is Success

    fun asSuccess() = this as? Success

    fun asError() = this as? Error
}