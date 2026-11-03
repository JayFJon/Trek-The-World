package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.data.model.FellowshipDto
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.Fellowship
import com.jayfay.trektheworld.model.ModeOfTravel
import com.jayfay.trektheworld.model.Theme
import com.jayfay.trektheworld.ui.theme.defaultTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

interface FellowshipRepository {
    val fellowshipState: StateFlow<List<Fellowship>>
    suspend fun addFellowships(fellowships: List<FellowshipDto>): Boolean
    suspend fun addFellowship(fellowship: FellowshipDto): Boolean
    suspend fun fetchFellowships()
}

class DefaultFellowshipRepository @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val localDatabase: LocalDatabase,
    private val firebaseDatabase: NetworkDatabaseAPI,
    modesOfTravelRepository: ModeOfTravelRepository,
    themesRepository: ThemeRepository
) : FellowshipRepository {

    private val _fellowshipState = MutableStateFlow<List<FellowshipDto>>(emptyList())
    override val fellowshipState: StateFlow<List<Fellowship>> = combine(
        _fellowshipState,
        modesOfTravelRepository.modesOfTravel,
        themesRepository.themes
    ) { fellowshipsDto, allTravel, allThemes ->
        fellowshipsDto.map { it.toFellowship(allTravel, allThemes) }
    }.stateIn(
        scope = applicationScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        applicationScope.launch {
            loadFromLocal()
            fetchFellowships()
        }
    }

    // region Public API

    override suspend fun addFellowships(fellowships: List<FellowshipDto>): Boolean =
        firebaseDatabase.addFellowships(fellowships)

    override suspend fun addFellowship(fellowship: FellowshipDto): Boolean =
        firebaseDatabase.addFellowship(fellowship)

    override suspend fun fetchFellowships() {
        val fellowshipDto = firebaseDatabase.fetchFellowships()
        fellowshipDto?.let {
            saveToLocal(fellowshipDto)
            _fellowshipState.value = fellowshipDto
        }
    }

    // endregion

    // region Private API

    private suspend fun saveToLocal(fellowship: List<FellowshipDto>) {
        localDatabase.saveAllFellowships(fellowship)
    }

    private suspend fun loadFromLocal() {
        _fellowshipState.value = localDatabase.loadAllFellowships()
    }

    private fun FellowshipDto.toFellowship(
        allModesOfTravel: List<ModeOfTravel>,
        allThemes: List<Theme>
    ) = Fellowship(
        id = id,
        name = name,
        modesOfTravel = allModesOfTravel.filter { it.id in modesOfTravel },
        distanceMetres = distanceMetres,
        theme = allThemes.find { it.id == theme } ?: defaultTheme
    )

    // endregion
}
