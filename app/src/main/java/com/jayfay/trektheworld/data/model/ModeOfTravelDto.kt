package com.jayfay.trektheworld.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ModeOfTravelDto(
    val id: String = "",
    val displayName: String = "",
    val instructions: String = ""
)
