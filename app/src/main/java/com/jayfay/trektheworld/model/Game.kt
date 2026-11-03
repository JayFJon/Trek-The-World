package com.jayfay.trektheworld.model

typealias FellowshipId = String

data class Game(
    val id: String = "",
    val displayName: String = "",
    val isStarted: Boolean = false,
    val playableCharacters: Map<String, String>,
    val characterDistances: Map<String, Map<FellowshipId, CharacterDistance>>,
    val characterFellowships: Map<String, Map<FellowshipId, GameCharacterFellowship>>,
    val fellowshipCharactersLookup: Map<FellowshipId, FellowshipCharacters>,
    val fellowshipStatusLookup: Map<FellowshipId, FellowshipStatus>,
    val userCharacters: Map<String, String>,
    val characterFellowshipsOrdered: Map<String, List<FellowshipId>>,
    val admin: Map<String, Boolean>
)

data class CharacterDistance(
    val distanceMetres: Int = 0,
    val modesMetres: Map<String, Int> = mapOf()
) {

}

data class GameCharacterFellowship(
    val sortOrder: Int,
    val status: String
)

data class FellowshipCharacters(
    val required: Set<String> = emptySet(),
    val present: Set<String> = required
)

data class FellowshipStatus(
    val distanceMetres: Int = 0,
    val completed: Boolean = false
)