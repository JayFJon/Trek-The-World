package com.jayfay.trektheworld.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CharacterDto(
    val id: String = "",
    val name: String = "",
    val colour: String = ""
)
