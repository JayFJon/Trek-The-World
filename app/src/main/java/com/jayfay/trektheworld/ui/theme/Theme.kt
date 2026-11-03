package com.jayfay.trektheworld.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.jayfay.trektheworld.model.Theme

@Composable
fun TrekTheWorldTheme(
    theme: Theme? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = theme?.toColourScheme() ?: androidx.compose.material3.lightColorScheme()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

val defaultTheme = Theme(
    id = "default_theme",
    name = "Default Theme",
    primary = "#96CD38",
    onPrimary = "#142404",
    secondary = "#92AC74",
    onSecondary = "#192809",
    tertiary = "#E4861F",
    onTertiary = "#220E00",
    background = "#2E4C14",
    onBackground = "#F3C033",
    surface = "#2E4C14",
    onSurface = "#F3C033"
)

private fun Theme.toColourScheme() = androidx.compose.material3.lightColorScheme().copy(
    primary = Color(primary.toColorInt()),
    onPrimary = Color(onPrimary.toColorInt()),
    secondary = Color(secondary.toColorInt()),
    onSecondary = Color(onSecondary.toColorInt()),
    tertiary = Color(tertiary.toColorInt()),
    onTertiary = Color(onTertiary.toColorInt()),
    background = Color(background.toColorInt()),
    onBackground = Color(onBackground.toColorInt()),
    surface = Color(surface.toColorInt()),
    onSurface = Color(onSurface.toColorInt()),
)

data class Dimensions(
    val paddingMedium: Dp = 16.dp,
    val paddingSmall: Dp = 8.dp,
    val itemSpacing: Dp = 8.dp,
    val disableTextAlpha: Float = 0.38f,
    val disableContainerAlpha: Float = 0.12f,
    val emptyContentAlpha: Float = 0.5f,
    val textBig: TextUnit = 36.sp
)

val LocalDimens = androidx.compose.runtime.staticCompositionLocalOf { Dimensions() }
