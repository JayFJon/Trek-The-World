package com.jayfay.trektheworld.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.ExceptionManager
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.UserState
import com.jayfay.trektheworld.model.Character
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel(assistedFactory = SelectCharacterViewModel.Factory::class)
class SelectCharacterViewModel @AssistedInject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val characterRepository: CharacterRepository,
    private val exceptionManager: ExceptionManager,
    @Assisted private val gameId: String
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(gameId: String): SelectCharacterViewModel
    }

    // region Models

    data class SelectCharacterState(
        val isRefreshing: Boolean = false,
        val isLoading: Boolean = true,
        val isStarting: Boolean = false,
        val isSelecting: Boolean = false,
        val showLoadError: Boolean = false,
        val characters: List<SelectCharacterUi> = emptyList(),
        val currentCharId: String? = null,
        val canConfirm: Boolean = false,
        val canStart: Boolean = true,
        val startButtonVisible: Boolean = false
    )

    data class SelectCharacterUi(
        val character: Character,
        val image: Bitmap? = null,
        val isUser: Boolean,
        val isAvailable: Boolean,
        val comments: String? = null
    )

    sealed interface SelectCharacterEvent {
        data object SelectionConfirmed : SelectCharacterEvent
        data object GameStarted : SelectCharacterEvent
        data class SelectionFailed(val reason: String? = null, val reasonResId: Int? = null) :
            SelectCharacterEvent

        data object GameStartFailed : SelectCharacterEvent
    }

    // endregion

    // region Private Properties

    private val _events = Channel<SelectCharacterEvent>(Channel.BUFFERED)
    private val _selectedCharId = MutableStateFlow<String?>(null)
    private val _charsState = MutableStateFlow(SelectCharacterState())

    // endregion

    // region Public Properties

    val events = _events.receiveAsFlow()

    val state: StateFlow<SelectCharacterState> = combine(
        gameRepository.gameStates,
        _selectedCharId,
        authRepository.userState,
        _charsState,
        characterRepository.characters
    ) { games, selectedId, userState, localState, allCharacters ->

        val userName = (userState as? UserState.Authenticated)?.name
            ?: return@combine localState.copy(isLoading = true)

        val game = games[gameId]
            ?: return@combine localState.copy(isLoading = true)

        val otherUserCharIds = game.userCharacters
            .filterNot { gameChar -> gameChar.key == userName }
            .map { it.value }

        localState.copy(
            isLoading = false,
            showLoadError = localState.showLoadError,
            characters = game.playableCharacters.mapNotNull { (charId, notes) ->
                val userFinalSelectionId = selectedId ?: game.userCharacters[userName]
                val isUserChar = charId == userFinalSelectionId
                val character = allCharacters.find { it.id == charId }

                character?.let {
                    SelectCharacterUi(
                        character,
                        null,
                        isUserChar,
                        !isUserChar && !otherUserCharIds.contains(charId),
                        notes
                    )
                }
            }.sortedBy { it.character.name },
            currentCharId = selectedId,
            canConfirm = !localState.showLoadError && selectedId != null && selectedId != game.userCharacters[userName] && !localState.isSelecting && !localState.isStarting,
            canStart = !localState.showLoadError && !localState.isSelecting && !localState.isStarting,
            startButtonVisible = game.admin[userName] == true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = _charsState.value
    )

    // endregion

    init {
        observeGameStatus()
    }

    // region Public API

    fun onUserSelectCharacter(charId: String) {
        _selectedCharId.update { charId }
    }

    fun confirmSelection() {
        val selectedId = state.value.currentCharId
        val userState = authRepository.userState.replayCache.lastOrNull()
        val userName = (userState as? UserState.Authenticated)?.name

        if (selectedId == null || userName == null) {
            viewModelScope.launch {
                _events.send(
                    SelectCharacterEvent.SelectionFailed(
                        reason = null,
                        R.string.select_character_error
                    )
                )
            }
            return
        }

        viewModelScope.launch {

            _charsState.update { it.copy(isSelecting = true, showLoadError = false) }
            try {
                when (val result =
                    gameRepository.updateGameUserCharacter(gameId, userName, selectedId)) {
                    null -> {
                        _events.send(SelectCharacterEvent.SelectionConfirmed)
                        gameRepository.fetchGames()
                    }

                    else -> _events.send(
                        SelectCharacterEvent.SelectionFailed(
                            reason = null,
                            reasonResId = R.string.select_character_error
                        )
                    )
                }

            } catch (e: Exception) {
                exceptionManager.addThrowable(e)
                _events.send(
                    SelectCharacterEvent.SelectionFailed(reason = null, R.string.please_try_again)
                )
            } finally {
                _charsState.update { it.copy(isSelecting = false, showLoadError = false) }
            }
        }
    }

    fun refreshCharacters() {
        viewModelScope.launch {

            _charsState.update { it.copy(isRefreshing = true, showLoadError = false) }

            try {
                withTimeout(5000L.milliseconds) {
                    requireNotNull(gameRepository.fetchGames()) { "Failed to refresh Characters" }
                    _charsState.update {
                        it.copy(
                            isRefreshing = false,
                            showLoadError = false,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _charsState.update {
                    it.copy(
                        isRefreshing = false,
                        showLoadError = true,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun start() {
        viewModelScope.launch {
            _charsState.update { it.copy(isStarting = true, showLoadError = false) }
            val result = gameRepository.updateGameStarted(gameId, true)
            if (!result) {
                _charsState.update { it.copy(isStarting = false, showLoadError = false) }
                _events.send(SelectCharacterEvent.GameStartFailed)
            }
        }
    }

    // endregion

    // region Private API

    private fun observeGameStatus() {
        viewModelScope.launch {
            gameRepository.gameStates
                .mapNotNull { it[gameId] }
                .first { it.isStarted }

            _charsState.update { it.copy(isStarting = false, showLoadError = false) }
            _events.send(SelectCharacterEvent.GameStarted)
        }
    }

    // endregion
}
