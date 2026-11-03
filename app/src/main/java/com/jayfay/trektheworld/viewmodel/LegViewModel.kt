package com.jayfay.trektheworld.viewmodel

import androidx.core.graphics.toColorInt
import com.jayfay.trektheworld.ui.screens.LegItemUi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.ModeOfTravelRepository
import com.jayfay.trektheworld.data.repository.UserState
import com.jayfay.trektheworld.data.repository.UserPreferencesRepository
import com.jayfay.trektheworld.model.DistanceUnit
import com.jayfay.trektheworld.model.toUnit
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

@HiltViewModel(assistedFactory = LegViewModel.Factory::class)
class LegViewModel @AssistedInject constructor(
    @Assisted("gameId") private val gameId: String,
    private val gameRepository: GameRepository,
    userPreferencesRepository: UserPreferencesRepository,
    fellowshipRepository: FellowshipRepository,
    characterRepository: CharacterRepository,
    modesOfTravelRepository: ModeOfTravelRepository,
    authRepository: AuthRepository,
    @Assisted("initialLegId") initialLegId: String? = null,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("gameId") gameId: String,
            @Assisted("initialLegId") initialLegId: String? = null
        ): LegViewModel
    }

    // region Models

    data class LegState(
        val showLoadError: Boolean = false,
        val isRefreshing: Boolean = false,
        val isLoading: Boolean = true,
        val legItems: List<LegItemUi> = emptyList(),
        val legId: String?,
        val legName: String?,
        val nextLegId: String? = null,
        val previousLegId: String? = null,
        val canTrack: Boolean = false
    )

    sealed interface LegEvent {
        data object LoadFailed : LegEvent
    }

    // endregion

    // region Private Properties

    private val _legEvents = Channel<LegEvent>(Channel.BUFFERED)
    private val legState = MutableStateFlow<LegState>(LegState(legId = initialLegId, legName = ""))

    // endregion

    // region Public Properties

    val events = _legEvents.receiveAsFlow()

    val metadataFlow = combine(
        fellowshipRepository.fellowshipState,
        characterRepository.characters,
        modesOfTravelRepository.modesOfTravel
    ) { fellowships, characters, modes ->
        Triple(fellowships, characters, modes)
    }

    val state: StateFlow<LegState> = combine(
        authRepository.userState,
        gameRepository.gameStates,
        userPreferencesRepository.distanceUnit,
        legState,
        metadataFlow
    ) { userState, games, preferredUnit, state, metadata ->

        val (allFellowship, allCharacters, allModesOfTransport) = metadata

        val userName = (userState as? UserState.Authenticated)?.name ?: return@combine state
        val game = games[gameId] ?: return@combine state
        val charId = game.userCharacters[userName] ?: return@combine state

        val currentFellowshipId = game.characterFellowshipsOrdered[charId]
            ?.firstOrNull { fellowshipId -> game.fellowshipStatusLookup[fellowshipId]?.completed != true }

        val displayedFellowshipId = state.legId ?: currentFellowshipId ?: return@combine state
        val displayedFellowship = allFellowship.find { it.id == displayedFellowshipId }

        // Previous & next Fellowship buttons
        val displayedFellowshipIndex =
            game.characterFellowshipsOrdered[charId]?.indexOfFirst { it == displayedFellowshipId }
                ?: return@combine state

        val nextIndex = displayedFellowshipIndex.plus(1)
        val canGoToNextFellowship = nextIndex != -1
                && nextIndex <= (game.characterFellowshipsOrdered[charId]?.lastIndex ?: 0)
                && displayedFellowshipId != currentFellowshipId

        val nextLegId =
            if (canGoToNextFellowship) game.characterFellowshipsOrdered[charId]?.getOrNull(nextIndex) else null

        val previousLegId = if (displayedFellowshipIndex > 0) {
            game.characterFellowshipsOrdered[charId]?.getOrNull(displayedFellowshipIndex - 1)
        } else null


        val fellowship = metadata.first.firstOrNull { it.id == displayedFellowshipId } ?: run {
            _legEvents.send(LegEvent.LoadFailed)
            return@combine state
        }

        val nextFellowship = nextLegId?.let { id -> allFellowship.find { it.id == id } }

        gameRepository.updateActiveTheme(fellowship.theme)

        val totalDistanceCoveredMetres = (game.fellowshipStatusLookup[displayedFellowshipId]
            ?.distanceMetres
            ?: 0)

        val numberCharactersInFellowship = game.fellowshipCharactersLookup[displayedFellowshipId]
            ?.required
            ?.size
            ?.coerceAtLeast(1)
            ?: 1

        val progress = fellowship.let { fellowship ->

            val distanceRequiredMetres = fellowship.distanceMetres
            val distanceCoveredAveragedMetres = totalDistanceCoveredMetres
                .toDouble()
                .div(numberCharactersInFellowship)
            val progress =
                distanceCoveredAveragedMetres.toFloat() / distanceRequiredMetres.toFloat()
                    .coerceAtLeast(1F)
            LegItemUi.LegProgress(
                fellowship.theme.primary.toColorInt(),
                nextFellowship?.theme?.primary?.toColorInt() ?: 0xFFC5A059.toInt(),
                progress,
                totalDistanceIU = distanceRequiredMetres.toDouble()
                    .toUnit(DistanceUnit.METRE, preferredUnit),
                id = "progress",
                distanceUnit = preferredUnit.label
            )
        }

        val totalDistancePerCharacter = fellowship.let { fellowship ->
            LegItemUi.TotalDistance(
                totalDistanceIU = totalDistanceCoveredMetres
                    .toDouble()
                    .div(numberCharactersInFellowship)
                    .toUnit(DistanceUnit.METRE, preferredUnit),
                id = fellowship.id,
                locationName = fellowship.name,
                distanceUnit = preferredUnit.label
            )
        }

        val contributions = game.fellowshipCharactersLookup[displayedFellowshipId]
            ?.required
            ?.map { characterId ->

                val charName = allCharacters.find { it.id == characterId }?.name
                val characterDetails = game.characterDistances[characterId]
                    ?.get(displayedFellowshipId)
                LegItemUi.CharacterContribution(
                    charName.orEmpty(),
                    totalDistanceIU = characterDetails?.distanceMetres?.toDouble()
                        ?.toUnit(DistanceUnit.METRE, preferredUnit) ?: 0.0,
                    characterDetails?.modesMetres?.mapNotNull { wanted ->
                        allModesOfTransport.find { it.id == wanted.key }
                    }
                        .orEmpty(),
                    characterId,
                    distanceUnit = preferredUnit.label
                )
            }
            .orEmpty()
            .sortedByDescending { it.totalDistanceIU }

        val charactersInLeg =
            game.fellowshipCharactersLookup[displayedFellowshipId]?.present.orEmpty()
        val canTrack =
            charactersInLeg.contains(charId) && currentFellowshipId == displayedFellowshipId

        state.copy(
            isLoading = false,
            legId = displayedFellowshipId,
            legName = displayedFellowship?.name,
            legItems = buildList {
                add(totalDistancePerCharacter)
                add(progress)
                addAll(contributions)
            },
            nextLegId = nextLegId,
            previousLegId = previousLegId,
            canTrack = canTrack
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = legState.value
    )

    // endregion

    // region Public API

    fun onLegAction(legId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            legState.update { it.copy(legId = legId) }
        }
    }

    fun refreshLeg() {

        viewModelScope.launch {

            legState.update {
                it.copy(
                    isRefreshing = true,
                    showLoadError = false
                )
            }

            try {
                withTimeout(10_000L) {
                    val result = gameRepository.fetchGame(gameId)
                    if (result == null) {
                        legState.update { it.copy(isRefreshing = false, showLoadError = true) }
                        return@withTimeout
                    }
                    legState.update {
                        it.copy(
                            isRefreshing = false, showLoadError = false,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                legState.update {
                    it.copy(
                        isRefreshing = false, showLoadError = true,
                        isLoading = false
                    )
                }
            }
        }
    }

    // endregion

    // region Private API

    // endregion
}