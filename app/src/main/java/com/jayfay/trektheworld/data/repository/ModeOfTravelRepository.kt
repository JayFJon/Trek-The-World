package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.data.model.ModeOfTravelDto
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.ModeOfTravel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

interface ModeOfTravelRepository {
    val modesOfTravel: StateFlow<List<ModeOfTravel>>
    suspend fun addModeOfTravel(mode: ModeOfTravelDto): Boolean
    suspend fun addModesOfTravel(modes: List<ModeOfTravelDto>): Boolean
    suspend fun fetchModeOfTravel(modeId: String): ModeOfTravel?
    suspend fun fetchModesOfTravel()
}

class DefaultModeOfTravelRepository @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val localDatabase: LocalDatabase,
    private val firebaseDatabase: NetworkDatabaseAPI
) : ModeOfTravelRepository {

    private val _modesOfTravel = MutableStateFlow<List<ModeOfTravel>>(emptyList())
    override val modesOfTravel: StateFlow<List<ModeOfTravel>> = _modesOfTravel.asStateFlow()

    init {
        applicationScope.launch {
            loadFromLocal()
            fetchModesOfTravel()
        }
    }

    // region Public API

    override suspend fun addModeOfTravel(mode: ModeOfTravelDto): Boolean =
        firebaseDatabase.addModeOfTravel(mode)

    override suspend fun addModesOfTravel(modes: List<ModeOfTravelDto>): Boolean =
        firebaseDatabase.addModesOfTravel(modes)

    override suspend fun fetchModeOfTravel(modeId: String): ModeOfTravel? =
        firebaseDatabase.fetchModeOfTravel(modeId)?.toModeOfTravel()

    override suspend fun fetchModesOfTravel() {
        val modesDto = firebaseDatabase.fetchModesOfTravel()
        val modes = modesDto?.map { it.toModeOfTravel() }
        modes?.let {
            saveToLocal(modes)
            _modesOfTravel.value = modes
        }
    }

    // endregion

    // region Private API

    private suspend fun loadFromLocal() {
        _modesOfTravel.value = localDatabase.loadAllModesOfTravel()
    }

    private suspend fun saveToLocal(modes: List<ModeOfTravel>) {
        localDatabase.saveAllModesOfTravel(modes)
    }

    private fun ModeOfTravelDto.toModeOfTravel() = ModeOfTravel(
        id = id,
        displayName = displayName,
        iconResId = when (this.id) {
            "walk" -> R.drawable.ic_walk
            "run" -> R.drawable.ic_run
            "hike" -> R.drawable.ic_hiking
            "swim" -> R.drawable.ic_swimming
            "cycle" -> R.drawable.ic_ride
            "row" -> R.drawable.ic_boat
            "fly" -> R.drawable.ic_ride
            "climb" -> R.drawable.ic_climb
            else -> R.drawable.ic_walk
        },
        description = instructions
    )
}
