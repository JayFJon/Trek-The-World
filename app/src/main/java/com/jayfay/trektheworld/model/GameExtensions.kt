package com.jayfay.trektheworld.model

/**
 * @return Minimum of 1
 */
fun Game.numberOfCharactersIn(fellowshipId: String): Int {
    return this.fellowshipCharactersLookup[fellowshipId]
        ?.required
        ?.size
        ?.coerceAtLeast(1)
        ?: 1
}

fun Game.getDistanceCoveredAveraged(
    fellowshipId: String,
    unitConverter: (metres: Double) -> Double = { it }
): Double {
    val numberOfCharacters = numberOfCharactersIn(fellowshipId)
    val totalDistanceMetres = fellowshipStatusLookup[fellowshipId]?.distanceMetres?.toDouble() ?: 0.0
    val averagedDistanceMetres = totalDistanceMetres / numberOfCharacters
    return unitConverter(averagedDistanceMetres)
}

fun Game.getActiveFellowshipIdFor(charId: String): String? {
    return this.characterFellowshipsOrdered[charId]
        ?.firstOrNull { this.fellowshipStatusLookup[it]?.completed != true }
}

/**
 * @return Pair<FellowshipId, List<CharacterId>>
 */
fun Game.getActiveFellowshipCharacterMap(): Map<String, List<String>> {
    return this.userCharacters
        .values
        .distinct()
        .mapNotNull { charId ->
            getActiveFellowshipIdFor(charId)?.let { fellowshipId ->
                fellowshipId to charId
            }
        }
        .groupBy(
            keySelector = { it.first },
            valueTransform = { it.second }
        )
}
