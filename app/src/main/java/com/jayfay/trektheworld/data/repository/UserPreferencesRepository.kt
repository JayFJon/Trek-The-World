package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.DistanceUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update
import javax.inject.Inject

interface UserPreferencesRepository {
    val distanceUnit: StateFlow<DistanceUnit>
    suspend fun updateDistanceUnit(unit: DistanceUnit)
}

class DefaultUserPreferencesRepository @Inject constructor(
    private val localDatabase: LocalDatabase,
    @ApplicationScope private val applicationScope: CoroutineScope
) : UserPreferencesRepository {

    private val _distanceUnit = MutableStateFlow(DistanceUnit.KILOMETRE)
    override val distanceUnit: StateFlow<DistanceUnit> = _distanceUnit.asStateFlow()

    fun setup() {
        applicationScope.launch {
            _distanceUnit.value = localDatabase.loadDistanceUnit()
        }
    }

    override suspend fun updateDistanceUnit(unit: DistanceUnit) {
        localDatabase.saveDistanceUnit(unit)
        _distanceUnit.update { unit }
    }
}
