package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalIndicator(progressIndicatorColour: Color = MaterialTheme.colorScheme.onBackground) {
    CircularProgressIndicator(
        modifier = Modifier.size(ButtonDefaults.IconSize),
        color = progressIndicatorColour
    )
}