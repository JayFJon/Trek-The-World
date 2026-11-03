package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.UserState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoadingViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository
) :
    ViewModel() {

    // region Models

    sealed interface GameLoadingEvent {
        data object GamesLoaded : GameLoadingEvent
        data class GameLobby(val gameId: String) : GameLoadingEvent
        data class GamePlay(val gameId: String) : GameLoadingEvent
        data object RequiresSession : GameLoadingEvent
    }

    sealed interface UiState {
        data object Loading : UiState
        data object Error : UiState
    }

    // endregion

    // region Private Properties

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    private val _events = Channel<GameLoadingEvent>(Channel.BUFFERED)

    // endregion

    // region Public Properties

    val loadingEvents = _events.receiveAsFlow()
    val loadingState = _uiState.asStateFlow()

    // endregion

    init {
        retryAuth()
    }

    // region Public API

    fun retryAuth() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { UiState.Loading }
            val authResult = authRepository.authenticateAnonymously()
            when (authResult) {
                is UserState.Authenticated -> beginGame()
                UserState.Disconnected -> _uiState.update { UiState.Error }
                UserState.Loading -> _uiState.update { UiState.Error }
                UserState.Unauthenticated -> createNewSession()
            }
        }
    }

    // endregion

    // region Private API

    private suspend fun createNewSession() {
        _events.send(GameLoadingEvent.RequiresSession)
    }

    private suspend fun beginGame() {

        val latestGameId = gameRepository.loadLatestGameId()
        val found = latestGameId?.let {
            gameRepository.getGameWhenReady(latestGameId, timeoutMs = 2000L)
        }
        
        if (found != null) {
            if (found.isStarted) _events.send(GameLoadingEvent.GamePlay(found.id))
            else _events.send(GameLoadingEvent.GameLobby(found.id))
        } else _events.send(GameLoadingEvent.GamesLoaded)
    }

    // endregion
}