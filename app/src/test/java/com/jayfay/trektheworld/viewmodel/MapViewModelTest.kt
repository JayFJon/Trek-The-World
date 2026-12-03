package com.jayfay.trektheworld.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.LocationRepository
import com.jayfay.trektheworld.model.Character
import com.jayfay.trektheworld.model.Fellowship
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.model.Location
import com.jayfay.trektheworld.usecase.CreateFellowshipMapMarkersUseCase
import com.jayfay.trektheworld.util.MainCoroutineRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class MapViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var viewModel: MapViewModel
    private lateinit var locationRepository: LocationRepository
    private lateinit var characterRepository: CharacterRepository
    private lateinit var gameRepository: GameRepository
    private lateinit var fellowshipRepository: FellowshipRepository
    private lateinit var createFellowshipMapMarkersUseCase: CreateFellowshipMapMarkersUseCase

    private val gameId = "testGameId"

    @Before
    fun setup() {
        locationRepository = mockk(relaxed = true)
        characterRepository = mockk(relaxed = true)
        gameRepository = mockk(relaxed = true)
        fellowshipRepository = mockk(relaxed = true)
        createFellowshipMapMarkersUseCase = mockk(relaxed = true)

        viewModel = MapViewModel(
            gameId = gameId,
            locationRepository = locationRepository,
            characterRepository = characterRepository,
            gameRepository = gameRepository,
            fellowshipRepository = fellowshipRepository,
            createFellowshipMapMarkersUseCase = createFellowshipMapMarkersUseCase
        )
    }

    @Test
    fun `state emits correctly when upstream flows change`() = runTest {

        val mockLocations = listOf(mockk<Location>())
        val mockCharacters = listOf(mockk<Character>())
        val mockFellowships = listOf(mockk<Fellowship>())
        val mockGame = mockk<Game>()
        val mockGames = mapOf(gameId to mockGame)
        val mockMarkers = listOf(mockk<MapViewModel.FellowshipMapMarker>())

        val locationsFlow = MutableStateFlow(mockLocations)
        val gamesFlow = MutableStateFlow(mockGames)
        val charactersFlow = MutableStateFlow(mockCharacters)
        val fellowshipsFlow = MutableStateFlow(mockFellowships)

        coEvery { locationRepository.locations } returns locationsFlow
        coEvery { gameRepository.gameStates } returns gamesFlow
        coEvery { characterRepository.characters } returns charactersFlow
        coEvery { fellowshipRepository.fellowshipState } returns fellowshipsFlow

        coEvery {
            createFellowshipMapMarkersUseCase.invoke(
                game = mockGame,
                locations = mockLocations,
                allCharacters = mockCharacters,
                allFellowships = mockFellowships
            )
        } returns mockMarkers

        viewModel.state.test {
            val emittedState = awaitItem()
            assertEquals(mockLocations, emittedState.locations)
            assertEquals(mockMarkers, emittedState.fellowshipLocations)
        }
    }

    @Test
    fun `setImageSize updates the state correctly`() = runTest {

        val width = 800
        val height = 600

        viewModel.setImageSize(width, height)

        val currentState = viewModel.state.value
        assertEquals(width, currentState.imageWidth)
        assertEquals(height, currentState.imageHeight)
    }
}
