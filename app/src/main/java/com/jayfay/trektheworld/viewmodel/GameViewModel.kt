package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.UserState
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.ui.screens.GameItemUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    authRepository: AuthRepository
) : ViewModel() {

    // region Models

    data class GameState(
        val isLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val showLoadError: Boolean = false,
        val gameItems: List<GameItemUi> = emptyList(),
        val gameSelected: Boolean = false,
        val userName: String = "",
        val isAdmin: Boolean = false
    )

    sealed interface GameEvent {
        data class GameLobby(val gameId: String) : GameEvent
        data class GamePlay(val gameId: String) : GameEvent
    }

    // endregion

    // region Private Properties

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    private val _gameState = MutableStateFlow(GameState())

    private var selectGameJob: Job? = null

    // endregion

    // region Public Properties

    val gamesEvents = _events.receiveAsFlow()

    val state: StateFlow<GameState> = combine(
        authRepository.userState,
        gameRepository.gameStates,
        _gameState
    ) { userState, games, uiState ->
        uiState.copy(
            isLoading = false,
            gameItems = games
                .map { game ->
                    GameItemUi.GameEntry(
                        displayName = game.value.displayName,
                        isStarted = game.value.isStarted,
                        game = game.value,
                        id = game.value.id
                    )
                }.sortedBy { it.displayName },
            userName = (userState as? UserState.Authenticated)?.name.orEmpty()
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = _gameState.value
        )

    // endregion

    // region Public API

    fun onGameSelected(game: Game) {

        if (selectGameJob != null) return

        selectGameJob = viewModelScope.launch {

            try {
                gameRepository.saveLatestGameId(game.id)
                if (game.isStarted) {
                    _events.send(GameEvent.GamePlay(game.id))
                } else {
                    _events.send(GameEvent.GameLobby(game.id))
                }
            } finally {
                // Block multiple quick succession clicks
                kotlinx.coroutines.delay(1000L.milliseconds)
                selectGameJob = null
            }
        }
    }

    fun refreshGames() {
        viewModelScope.launch {

            _gameState.update {
                it.copy(
                    isRefreshing = true,
                    showLoadError = false
                )
            }

            try {
                withTimeout(10_000L.milliseconds) {
                    val result = gameRepository.fetchGames()
                    if (result == null) {
                        _gameState.update {
                            it.copy(
                                isRefreshing = false,
                                showLoadError = true
                            )
                        }
                        return@withTimeout
                    }
                    _gameState.update {
                        it.copy(
                            isRefreshing = false,
                            showLoadError = false,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _gameState.update {
                    it.copy(
                        isRefreshing = false,
                        showLoadError = true,
                        isLoading = false
                    )
                }
            }
        }
    }

    // endregion
}
