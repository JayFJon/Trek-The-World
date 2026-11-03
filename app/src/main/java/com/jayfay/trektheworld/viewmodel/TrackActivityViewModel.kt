package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.UserPreferencesRepository
import com.jayfay.trektheworld.data.repository.UserState
import com.jayfay.trektheworld.model.DistanceUnit
import com.jayfay.trektheworld.model.ModeOfTravel
import com.jayfay.trektheworld.model.toUnit
import com.jayfay.trektheworld.ui.screens.ModeOfTravelUi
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

@HiltViewModel(assistedFactory = TrackActivityViewModel.Factory::class)
class TrackActivityViewModel @AssistedInject constructor(
    @Assisted("gameId") private val gameId: String,
    @Assisted("fellowshipId") private val fellowshipId: String,
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    fellowshipRepository: FellowshipRepository,
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("gameId") gameId: String,
            @Assisted("fellowshipId") fellowshipId: String
        ): TrackActivityViewModel
    }

    // region Models

    data class RangerState(
        val showLoadError: Boolean = false,
        val isLoading: Boolean = true,
        val modesOfTravel: List<ModeOfTravelUi>? = null,
        val distancePreferredUnit: String? = null,
        val mode: ModeOfTravel? = null,
        val isSaving: Boolean = false,
        val canSave: Boolean = false,
        val preferredUnit: DistanceUnit = DistanceUnit.METRE,
        val showConfirmDialog: Boolean = false
    )

    sealed interface RangerEvent {
        data object TrackingSuccessful : RangerEvent
        data object TrackingFailed : RangerEvent
        data object InvalidDistance : RangerEvent
        data object InvalidModeOfTravel : RangerEvent
        data object InvalidSession : RangerEvent
    }

    // endregion

    // region Private Properties

    private val _trackEvents = Channel<RangerEvent>(Channel.BUFFERED)
    private val inputState = MutableStateFlow<RangerState>(RangerState())

    // endregion

    // region Public Properties

    val trackEvents = _trackEvents.receiveAsFlow()

    val trackState: StateFlow<RangerState> =
        combine(
            gameRepository.gameStates,
            inputState,
            fellowshipRepository.fellowshipState,
            userPreferencesRepository.distanceUnit
        ) { games, input, allFellowships, preferredUnit ->
            val fellowship = allFellowships.find { it.id == fellowshipId }
                ?: return@combine input.copy(isLoading = true)

            val distDoubleIU = input.distancePreferredUnit.toValidDistanceIU()
            val currentMode =
                if (input.mode != null && fellowship.modesOfTravel.contains(input.mode)) {
                    input.mode
                } else {
                    fellowship.modesOfTravel.firstOrNull()
                }

            input.copy(
                isLoading = false,
                mode = currentMode,
                modesOfTravel = fellowship.modesOfTravel.map {
                    ModeOfTravelUi(it, it.iconResId, it == currentMode)
                },
                preferredUnit = preferredUnit,
                canSave = !input.isSaving && currentMode != null && distDoubleIU > 0
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = inputState.value
        )

    // endregion

    // region Public API

    fun onModeAction(newModeOfTravel: ModeOfTravel) {
        inputState.update { it.copy(mode = newModeOfTravel) }
    }

    fun onDistanceAction(newDistanceIU: String) {
        inputState.update { it.copy(distancePreferredUnit = newDistanceIU) }
    }

    /**
     * @param forceSave bypasses confirmation flow if true
     */
    fun save(forceSave: Boolean) {
        val snapshot = trackState.value
        val distancePreferredUnit = snapshot.distancePreferredUnit?.toDoubleOrNull() ?: 0.0
        val mode = snapshot.mode
        val preferredUnit = snapshot.preferredUnit
        val userName =
            (authRepository.userState.replayCache.lastOrNull() as? UserState.Authenticated)?.name

        val distanceMetres = distancePreferredUnit.toUnit(preferredUnit, DistanceUnit.METRE).toInt()

        // Instant feedback (before coroutine)
        if (userName == null) {
            viewModelScope.launch { _trackEvents.send(RangerEvent.InvalidSession) }
            return
        }

        if (mode == null) {
            viewModelScope.launch { _trackEvents.send(RangerEvent.InvalidModeOfTravel) }
            return
        }

        if (distanceMetres >= REQUIRE_CONFIRMATION_DISTANCE_THRESHOLD && !forceSave) {
            inputState.update { it.copy(showConfirmDialog = true) }
            return
        }

        if (distanceMetres !in MIN_DISTANCE_METRES..MAX_DISTANCE_METRES) {
            viewModelScope.launch { _trackEvents.send(RangerEvent.InvalidDistance) }
            return
        }

        if (!snapshot.canSave) return

        inputState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {

                val result = gameRepository.updateGameCharacterDistanceMetres(
                    distanceMetres,
                    userName,
                    gameId,
                    mode.id
                )

                when (result) {
                    true -> {
                        _trackEvents.send(RangerEvent.TrackingSuccessful)
                        inputState.update {
                            it.copy(
                                isSaving = false,
                                distancePreferredUnit = null
                            )
                        }
                    }

                    false -> _trackEvents.send(RangerEvent.TrackingFailed)
                }
            } catch (e: Exception) {
                _trackEvents.send(RangerEvent.TrackingFailed)
            } finally {
                inputState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun refreshGames() {
        viewModelScope.launch(Dispatchers.IO) {
            inputState.update { it.copy(isLoading = true) }
            gameRepository.fetchGames()
            inputState.update { it.copy(isLoading = false) }
        }
    }

    fun confirmDialogDismissed() {
        inputState.update { it.copy(showConfirmDialog = false) }
    }

    // endregion

    // region Private API

    private fun String?.toValidDistanceIU(): Double = this?.toDoubleOrNull() ?: 0.0

    // endregion

    companion object {
        const val MAX_DISTANCE_METRES = 9_999_999
        const val MIN_DISTANCE_METRES = 1
        const val REQUIRE_CONFIRMATION_DISTANCE_THRESHOLD = 50_000
    }
}