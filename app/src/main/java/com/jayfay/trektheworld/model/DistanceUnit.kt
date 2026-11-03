package com.jayfay.trektheworld.model

import kotlinx.serialization.Serializable
import kotlin.math.round

@Serializable
enum class DistanceUnit(val label: String, val toDenomitanor: Double, val fromDenominator: Double) {
    METRE("m", 1.0, 1.0),
    KILOMETRE("kM", 1000.0, 0.001),
    MILE("mi", 1609.344, 1.0 / 1609.344)
}

fun Double.toUnit(inUnit: DistanceUnit, outUnit: DistanceUnit): Double {
    val result =  (this * inUnit.toDenomitanor) * outUnit.fromDenominator
    return round(result * 100) / 100.0
}

fun Int.toUnit(inUnit: DistanceUnit, outUnit: DistanceUnit): Double {
    return (this.toDouble() * inUnit.toDenomitanor) * outUnit.fromDenominator
}