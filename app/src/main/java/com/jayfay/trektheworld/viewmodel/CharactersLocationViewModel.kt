package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.model.Fellowship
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel(assistedFactory = CharactersLocationViewModel.Factory::class)
class CharactersLocationViewModel @AssistedInject constructor(
    @Assisted private val gameId: String,
    private val gameRepository: GameRepository,
    fellowshipRepository: FellowshipRepository,
    characterRepository: CharacterRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(gameId: String): CharactersLocationViewModel
    }

    // region Models

    data class CharactersLocationState(
        val isLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val showLoadError: Boolean = false,
        val characters: List<CharacterLocationUi> = emptyList(),
        val sortOrder: SortOrder = SortOrder.CHARACTER_NAME
    )

    data class CharacterLocationUi(
        val characterId: String,
        val characterName: String,
        val currentFellowship: Fellowship?
    )

    enum class SortOrder {
        CHARACTER_NAME,
        FELLOWSHIP_NAME
    }

    //endregion

    // region Private Properties

    private val _state = MutableStateFlow(CharactersLocationState())

    //endregion

    // region Public Properties

    val state: StateFlow<CharactersLocationState> = combine(
        gameRepository.gameStates,
        fellowshipRepository.fellowshipState,
        characterRepository.characters,
        _state
    ) { games, allFellowships, allCharacters, currentState ->

        val game = games[gameId] ?: return@combine currentState.copy(isLoading = false)

        val charactersUi = game.playableCharacters.map { (charId, _) ->
            val charName = allCharacters.find { it.id == charId }?.name ?: ""

            val characterFellowships = game.characterFellowshipsOrdered[charId].orEmpty()
            val currentFellowshipId = characterFellowships.firstOrNull { fellowshipId ->
                game.fellowshipStatusLookup[fellowshipId]?.completed != true
            } ?: characterFellowships.lastOrNull()

            val currentFellowship = allFellowships.find { it.id == currentFellowshipId }

            CharacterLocationUi(
                characterId = charId,
                characterName = charName,
                currentFellowship = currentFellowship
            )
        }.let { list ->
            when (currentState.sortOrder) {
                SortOrder.CHARACTER_NAME -> list.sortedBy { it.characterName }
                SortOrder.FELLOWSHIP_NAME -> list
                    .sortedBy { it.characterName }
                    .sortedBy { it.currentFellowship?.name.orEmpty() }
            }
        }

        currentState.copy(
            isLoading = false,
            characters = charactersUi,
            showLoadError = false
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CharactersLocationState()
    )

    // endregion

    // region Public API

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, showLoadError = false) }
            try {
                withTimeout(10_000L.milliseconds) {
                    val result = gameRepository.fetchGame(gameId)
                    if (result == null) {
                        _state.update { it.copy(isRefreshing = false, showLoadError = true) }
                    } else {
                        _state.update { it.copy(isRefreshing = false, showLoadError = false) }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isRefreshing = false, showLoadError = true) }
            }
        }
    }

    fun onSortOrderChanged(sortOrder: SortOrder) {
        _state.update { it.copy(sortOrder = sortOrder) }
    }

    // endregion
}
