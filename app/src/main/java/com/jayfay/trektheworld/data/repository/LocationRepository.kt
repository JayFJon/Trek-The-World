package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.model.LocationDto
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.Location
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

interface LocationRepository {
    val locations: StateFlow<List<Location>>
    suspend fun addLocations(locations: List<LocationDto>): Boolean
    suspend fun addLocation(location: LocationDto): Boolean
    suspend fun fetchLocation(locationId: String): Location?
    suspend fun fetchFromNetwork()
}

class DefaultLocationRepository @Inject constructor(
    private val firebaseDatabase: NetworkDatabaseAPI,
    private val localDatabase: LocalDatabase,
    @ApplicationScope applicationScope: CoroutineScope
) : LocationRepository {

    private val _locations = MutableStateFlow<List<Location>>(emptyList())
    override val locations: StateFlow<List<Location>> = _locations.asStateFlow()

    init {
        applicationScope.launch {
            loadFromLocal()
            fetchFromNetwork()
        }
    }

    // region Public API

    override suspend fun addLocations(locations: List<LocationDto>): Boolean =
        firebaseDatabase.addLocations(locations)

    override suspend fun addLocation(location: LocationDto): Boolean =
        firebaseDatabase.addLocation(location)

    override suspend fun fetchLocation(locationId: String): Location? =
        firebaseDatabase.fetchLocation(locationId)?.toLocation()

    override suspend fun fetchFromNetwork() {
        val locations = firebaseDatabase.fetchLocations()?.map { it.toLocation() }
        locations?.let {
            saveToLocal(locations)
            _locations.value = locations
        }
    }

    // endregion

    // region Private API

    private suspend fun loadFromLocal() {
        _locations.value = localDatabase.loadAllLocations()
    }

    private suspend fun saveToLocal(locations: List<Location>) {
        localDatabase.saveAllLocations(locations)
    }

    private fun LocationDto.toLocation() = Location(
        id = id,
        name = name,
        place = place,
        event = event,
        book = book,
        era = era,
        eraName = eraName,
        year = year,
        px = px,
        py = py,
        description = description
    )

    // endregion
}
