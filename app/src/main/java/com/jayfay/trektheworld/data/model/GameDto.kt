package com.jayfay.trektheworld.data.model

import com.google.firebase.database.PropertyName
import com.jayfay.trektheworld.model.Character
import com.jayfay.trektheworld.model.Fellowship
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.model.ModeOfTravel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameDto(
    val id: String = "",
    val displayName: String = "",
    @get:PropertyName("started")
    @PropertyName("started")
    @SerialName("started")
    val isStarted: Boolean = false,
    val playableCharacters: Map<String, String> = mapOf(),
    val characterDistances: Map<String, Map<String, CharacterDistanceDto>> = mapOf(),
    val characterFellowships: Map<String, Map<String, GameCharacterFellowshipDTO>> = mapOf(),
    val fellowshipCharacters: Map<String, FellowshipCharactersDto> = mapOf(),
    val fellowshipDistances: Map<String, FellowshipDistanceDto> = mapOf(),
    val userCharacters: Map<String, String> = mapOf(),
    val admin: Map<String, Boolean> = mapOf()
)

@Serializable
data class CharacterDistanceDto(
    val distanceMetres: Int = 0,
    val modesMetres: Map<String, Int> = mapOf()
)

@Serializable
data class GameCharacterFellowshipDTO(
    val sortOrder: Int = 0,
    val status: String = ""
)

@Serializable
data class FellowshipCharactersDto(
    val required: List<String> = emptyList()
)

@Serializable
data class FellowshipDistanceDto(
    val distanceMetres: Int = 0,
    val completed: Boolean = false
)

fun GameDto.toGame(
    allCharacters: List<Character>,
    allFellowships: List<Fellowship>,
    allModesOfTravel: List<ModeOfTravel>
): Game {
    return Game(
        id = id,
        isStarted = isStarted,
        displayName = displayName,
        userCharacters = userCharacters,
        playableCharacters = playableCharacters,
        characterDistances = characterDistances.mapValues { (_, distances) ->
            distances.mapValues { (_, distDto) ->
                com.jayfay.trektheworld.model.CharacterDistance(
                    distanceMetres = distDto.distanceMetres,
                    modesMetres = distDto.modesMetres
                )
            }
        },
        characterFellowships = characterFellowships.mapValues { (_, fellowships) ->
            fellowships.mapValues { (_, fDto) ->
                com.jayfay.trektheworld.model.GameCharacterFellowship(
                    sortOrder = fDto.sortOrder,
                    status = fDto.status
                )
            }
        },
        fellowshipCharactersLookup = fellowshipCharacters.mapValues { (_, fCharsDto) ->
            com.jayfay.trektheworld.model.FellowshipCharacters(
                required = fCharsDto.required.toSet()
            )
        },
        fellowshipStatusLookup = fellowshipDistances.mapValues { (_, fDistDto) ->
            com.jayfay.trektheworld.model.FellowshipStatus(
                distanceMetres = fDistDto.distanceMetres,
                completed = fDistDto.completed
            )
        },
        characterFellowshipsOrdered = characterFellowships.mapValues { (_, fellowshipsMap) ->
            fellowshipsMap.entries.sortedBy { it.value.sortOrder }.map { it.key }
        },
        admin = admin.mapValues { it.value }
    )
}
