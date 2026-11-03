package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.UserState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectUserViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // region Models

    data class SelectUserState(
        val currentUser: String? = null,
        val userNameInput: String = "",
        val isLoading: Boolean = true,
        val isSelecting: Boolean = false,
        val canSelect: Boolean = false
    )

    sealed interface SelectUserEvent {
        data object SelectionSuccessful : SelectUserEvent
        data object SelectionFailed : SelectUserEvent
    }

    // endregion

    // region Private Properties

    private val _uiEvents = Channel<SelectUserEvent>(Channel.BUFFERED)

    private val _inputState = MutableStateFlow(SelectUserState())

    // endregion

    // region Public properties

    val uiEvents = _uiEvents.receiveAsFlow()

    val uiState: StateFlow<SelectUserState> = authRepository.userState
        .combine(_inputState) { currentName, input ->
            input.copy(
                isLoading = false,
                currentUser = (currentName as? UserState.Authenticated)?.name,
                canSelect = input.userNameInput.isNotBlank() && !input.isSelecting && input.userNameInput.length <= USERNAME_MAX_LENGTH
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = _inputState.value
        )

    // endregion

    // region Public API

    fun onUserNameChange(newName: String) {
        _inputState.update { it.copy(userNameInput = newName) }
    }

    fun selectUser() {

        val name = uiState.value.userNameInput
        val snapshot = uiState.value

        if (name.isBlank() || snapshot.isLoading || snapshot.isSelecting) return

        _inputState.update { it.copy(isSelecting = true) }

        viewModelScope.launch {
            try {
                val success = authRepository.startUserSession(name)
                if (success) {
                    _uiEvents.send(SelectUserEvent.SelectionSuccessful)
                } else {
                    _uiEvents.send(SelectUserEvent.SelectionFailed)
                }
            } catch (e: Exception) {
                _uiEvents.send(SelectUserEvent.SelectionFailed)
            } finally {
                _inputState.update { it.copy(isSelecting = false) }
            }
        }
    }

    // endregion

    companion object {
        const val USERNAME_MAX_LENGTH = 30
    }
}
