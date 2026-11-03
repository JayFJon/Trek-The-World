package com.jayfay.trektheworld.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.LocationRepository
import com.jayfay.trektheworld.model.FellowshipCharacters
import com.jayfay.trektheworld.model.Location
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.collections.emptyList

@HiltViewModel(assistedFactory = MapViewModel.Factory::class)
class MapViewModel @AssistedInject constructor(
    @Assisted private val gameId: String,
    locationRepository: LocationRepository,
    characterRepository: CharacterRepository,
    gameRepository: GameRepository,
    fellowshipRepository: FellowshipRepository
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(gameId: String): MapViewModel
    }

    // region Models

    data class FellowshipMapMarker(
        val fellowshipId: String,
        val fellowshipName: String,
        val characters: FellowshipCharacters,
        val characterNames: List<String>,
        val color: Int,
        val x: Float,
        val y: Float
    )

    /**
     * [characterLocations] Triple<ColourInt, X, Y>
     */
    data class MapState(
        val locations: List<Location> = emptyList(),
        val fellowshipLocations: List<FellowshipMapMarker> = listOf(),
        val imageWidth: Int = 0,
        val imageHeight: Int = 0
    )

    // endregion

    // region Private Properties

    private val _state = MutableStateFlow(MapState())

    // endregion

    // region Public Properties

    val state: StateFlow<MapState> = combine(
        _state,
        locationRepository.locations,
        gameRepository.gameStates,
        characterRepository.characters,
        fellowshipRepository.fellowshipState
    ) { localState, locations, games, allCharacters, allFellowships ->

        val game = games[gameId] ?: return@combine _state.value
        val characterFellowships = game.userCharacters.values
            .mapNotNull { charId ->
                game.characterFellowshipsOrdered[charId]
                    ?.firstOrNull { game.fellowshipStatusLookup[it]?.completed != true }
                    ?.let { charId to it }
            }
            .toMap()
        val distinctActiveFellowshipIds = characterFellowships.values.toSet()
        val fellowshipActiveCharacterIds =
            distinctActiveFellowshipIds.associateWith { fellowshipId ->
                characterFellowships.filter { it.value == fellowshipId }.map { it.key }.toList()
            }

        val fellowshipMarkers = distinctActiveFellowshipIds.mapNotNull { fellowshipId ->

            val presentCharacters = fellowshipActiveCharacterIds[fellowshipId]
                .orEmpty()
                .mapNotNull { characterId -> allCharacters.find { it.id == characterId } }
            if (presentCharacters.isEmpty()) return@mapNotNull null

            val (startingLocationId, endingLocationId) = try {
                if (fellowshipId.contains("_")) fellowshipId.split("_")
                else listOf(fellowshipId, fellowshipId)
            } catch (e: Exception) {
                listOf(fellowshipId, fellowshipId)
            }
            val startingLocation =
                locations.find { it.id == startingLocationId } ?: return@mapNotNull null
            val endingLocation =
                locations.find { it.id == endingLocationId } ?: return@mapNotNull null

            val numberOfCharactersInFellowship =
                game.fellowshipCharactersLookup[fellowshipId]
                    ?.required
                    ?.size
                    ?.coerceAtLeast(1)
                    ?: 1
            val distanceCoveredAveragedMetres = (game.fellowshipStatusLookup[fellowshipId]
                ?.distanceMetres
                ?.toDouble()
                ?: 0.0)
                .div(numberOfCharactersInFellowship)
            val distanceRequiredMetres =
                allFellowships.find { it.id == fellowshipId }?.distanceMetres
                    ?: return@mapNotNull null

            val progress =
                (distanceCoveredAveragedMetres.toFloat() / distanceRequiredMetres.toFloat())
                    .coerceIn(0F, 1F)

            val currentX =
                startingLocation.px + (endingLocation.px - startingLocation.px) * progress
            val currentY =
                startingLocation.py + (endingLocation.py - startingLocation.py) * progress

            val fellowship = allFellowships.find { it.id == fellowshipId }

            FellowshipMapMarker(
                fellowshipId = fellowshipId,
                fellowshipName = fellowship?.name ?: "",
                characters = game.fellowshipCharactersLookup[fellowshipId]
                    ?: FellowshipCharacters(),
                characterNames = presentCharacters.map { it.name },
                color = fellowship?.theme?.background?.runCatching { toColorInt() }?.getOrNull() ?: Color.Blue.toArgb(),
                x = currentX,
                y = currentY
            )
        }

        localState.copy(
            locations = locations,
            fellowshipLocations = fellowshipMarkers.sortedBy { it.fellowshipName }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MapState()
    )

    // endregion

    // region Public API

    fun setImageSize(width: Int, height: Int) {
        _state.update { it.copy(imageWidth = width, imageHeight = height) }
    }

    // endregion
}
