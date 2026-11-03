package com.jayfay.trektheworld.model

import kotlinx.serialization.Serializable

@Serializable
data class Location(
    val id: String,
    val name: String,
    val place: String,
    val event: String,
    val book: String,
    val era: String,
    val eraName: String,
    val year: Int,
    val px: Float,
    val py: Float,
    val description: String
)
