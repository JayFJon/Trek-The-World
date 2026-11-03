package com.jayfay.trektheworld.utils.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/**
 * Uses Lifecycle.State.RESUMED to ensure no collisions on navigation
 */
@Composable
fun <T> CollectEventsSafely(
    flow: Flow<T>,
    onEvent: (T) -> Unit
) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    LaunchedEffect(flow, lifecycleOwner.lifecycle) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            flow.collect { event ->
                onEvent(event)
            }
        }
    }
}