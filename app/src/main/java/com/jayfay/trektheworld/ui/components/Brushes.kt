package com.jayfay.trektheworld.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.colorResource
import com.jayfay.trektheworld.R

@Composable
fun backgroundDefaultBrush(): Brush {

    val surface = MaterialTheme.colorScheme.surface
    val secondary = MaterialTheme.colorScheme.secondary
    val primary = MaterialTheme.colorScheme.primary

    return remember(surface, secondary, primary) {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader {
                val maxDim = size.maxDimension
                val gradientRadius = maxDim * 0.6f
                return RadialGradientShader(
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = gradientRadius,
                    colors = listOf(
                        surface,
                        surface,
                        secondary.copy(alpha = 0.4f),
                        primary.copy(alpha = 0.2f),
                        surface
                    ),
                    colorStops = listOf(0.0f, 0.3f, 0.65f, 0.85f, 1.0f),
                    tileMode = TileMode.Clamp
                )
            }
        }
    }
}