package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.LocationRepository
import com.jayfay.trektheworld.model.FellowshipCharacters
import com.jayfay.trektheworld.model.Location
import com.jayfay.trektheworld.usecase.CreateFellowshipMapMarkersUseCase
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

@HiltViewModel(assistedFactory = MapViewModel.Factory::class)
class MapViewModel @AssistedInject constructor(
    @Assisted private val gameId: String,
    locationRepository: LocationRepository,
    characterRepository: CharacterRepository,
    gameRepository: GameRepository,
    fellowshipRepository: FellowshipRepository,
    private val createFellowshipMapMarkersUseCase: CreateFellowshipMapMarkersUseCase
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

        val fellowshipMarkers = createFellowshipMapMarkersUseCase(
            game = game,
            locations = locations,
            allCharacters = allCharacters,
            allFellowships = allFellowships
        )

        localState.copy(
            locations = locations,
            fellowshipLocations = fellowshipMarkers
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
