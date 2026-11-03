package com.jayfay.trektheworld.model

import kotlinx.serialization.Serializable

@Serializable
data class Fellowship(
    val id: String,
    val name: String,
    val modesOfTravel: List<ModeOfTravel>,
    val distanceMetres: Int,
    val theme: Theme
)
