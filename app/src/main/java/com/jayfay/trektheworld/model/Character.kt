package com.jayfay.trektheworld.model

import kotlinx.serialization.Serializable

@Serializable
data class Character(
    val id: String,
    val name: String,
    val colourInt: Int = 0xFFFFD700.toInt()
)
