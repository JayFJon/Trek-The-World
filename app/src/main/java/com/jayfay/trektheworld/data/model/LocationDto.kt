package com.jayfay.trektheworld.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LocationDto(
    val id: String = "",
    val name: String = "",
    val place: String = "",
    val event: String = "",
    val book: String = "",
    val era: String = "",
    val eraName: String = "",
    val year: Int = 0,
    val px: Float = 0f,
    val py: Float = 0f,
    val description: String = ""
)
