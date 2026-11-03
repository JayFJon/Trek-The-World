package com.jayfay.trektheworld.data.network.utils

import com.jayfay.trektheworld.ExceptionManager
import com.jayfay.trektheworld.data.network.core.ServerResult
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Retries a block that returns a value. If all attempts fail, the last exception is thrown.
 */
suspend fun <T> retry(
    times: Int = 3,
    initialDelay: Long = 500,
    maxDelay: Long = 10000,
    factor: Double = 2.0,
    exceptionManager: ExceptionManager,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    repeat(times - 1) {
        try {
            return block()
        } catch (e: Exception) {
            exceptionManager.addThrowable(e)
        }
        delay(currentDelay.milliseconds)
        currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
    }
    return block()
}

/**
 * Retries a block that returns a ServerResult.
 */
suspend fun <T> retryForResult(
    times: Int = 5,
    initialDelay: Long = 500,
    maxDelay: Long = 30000,
    factor: Double = 2.0,
    exceptionManager: ExceptionManager,
    block: suspend () -> ServerResult<T>
): ServerResult<T> {
    var currentDelay = initialDelay
    repeat(times - 1) {
        try {
            val result = block()
            if (result is ServerResult.Success) return result
        } catch (e: Exception) {
            exceptionManager.addThrowable(e)
        }
        delay(currentDelay.milliseconds)
        currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
    }
    return block()
}
