package com.jayfay.trektheworld.model

import kotlinx.serialization.Serializable

@Serializable
data class ModeOfTravel(
    val id: String,
    val displayName: String,
    val iconResId: Int,
    val description: String = ""
)
