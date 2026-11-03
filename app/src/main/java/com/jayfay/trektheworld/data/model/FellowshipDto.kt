package com.jayfay.trektheworld.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FellowshipDto(
    val id: String = "",
    val name: String = "",
    val modesOfTravel: List<String> = emptyList(),
    val distanceMetres: Int = 0,
    val theme: String? = null
)
