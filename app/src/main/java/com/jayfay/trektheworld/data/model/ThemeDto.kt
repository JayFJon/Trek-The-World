package com.jayfay.trektheworld.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ThemeDto(
    val id: String = "",
    val name: String = "",
    val primary: String = "",
    val onPrimary: String = "",
    val secondary: String = "",
    val onSecondary: String = "",
    val tertiary: String = "",
    val onTertiary: String = "",
    val background: String = "",
    val onBackground: String = "",
    val surface: String = "",
    val onSurface: String = ""
)