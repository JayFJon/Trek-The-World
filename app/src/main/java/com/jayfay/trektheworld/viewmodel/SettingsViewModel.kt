package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.UserPreferencesRepository
import com.jayfay.trektheworld.model.DistanceUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // region Models

    data class SelectUnitState(
        val selectedUnit: DistanceUnit = DistanceUnit.KILOMETRE
    )

    // endregion

    // region Public properties

    val uiState: StateFlow<SelectUnitState> = userPreferencesRepository.distanceUnit
        .map { SelectUnitState(selectedUnit = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SelectUnitState()
        )

    // endregion

    // region Public API

    fun onUnitSelected(unit: DistanceUnit) {
        viewModelScope.launch {
            userPreferencesRepository.updateDistanceUnit(unit)
        }
    }

    // endregion
}
