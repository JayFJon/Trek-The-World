package com.jayfay.trektheworld.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.UserState
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.util.MainCoroutineRule
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LoadingViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var gameRepository: GameRepository
    private lateinit var authRepository: AuthRepository

    @Before
    fun setupTest() {
        gameRepository = mockk(relaxed = true)
        authRepository = mockk()
    }

    @Test
    fun `given user authenticated and game found in lobby, when viewmodel initializes, then GameLobby event is sent`() = runTest {
        val game = Game(
            id = "testGameId",
            isStarted = false,
            playableCharacters = emptyMap(),
            characterDistances = emptyMap(),
            characterFellowships = emptyMap(),
            fellowshipCharactersLookup = emptyMap(),
            fellowshipStatusLookup = emptyMap(),
            userCharacters = emptyMap(),
            characterFellowshipsOrdered = emptyMap(),
            admin = emptyMap()
        )
        coEvery { authRepository.authenticateAnonymously() } returns UserState.Authenticated("testUserId")
        coEvery { gameRepository.loadLatestGameId() } returns "testGameId"
        coEvery { gameRepository.getGameWhenReady(game.id, timeoutMs = 2000L) } returns game

        val loadingViewModel = LoadingViewModel(gameRepository, authRepository)

        loadingViewModel.loadingEvents.test {
            assertEquals(LoadingViewModel.GameLoadingEvent.GameLobby("testGameId"), awaitItem())
        }
    }

    @Test
    fun `given user authenticated and game in play, when viewmodel initializes, then GamePlay event is sent`() = runTest {
        val game = Game(
            id = "testGameId",
            isStarted = true,
            playableCharacters = emptyMap(),
            characterDistances = emptyMap(),
            characterFellowships = emptyMap(),
            fellowshipCharactersLookup = emptyMap(),
            fellowshipStatusLookup = emptyMap(),
            userCharacters = emptyMap(),
            characterFellowshipsOrdered = emptyMap(),
            admin = emptyMap()
        )
        coEvery { authRepository.authenticateAnonymously() } returns UserState.Authenticated("testUserId")
        coEvery { gameRepository.loadLatestGameId() } returns "testGameId"
        coEvery { gameRepository.getGameWhenReady(game.id, timeoutMs = 2000L) } returns game

        val loadingViewModel = LoadingViewModel(gameRepository, authRepository)

        loadingViewModel.loadingEvents.test {
            assertEquals(LoadingViewModel.GameLoadingEvent.GamePlay("testGameId"), awaitItem())
        }
    }

    @Test
    fun `given user authenticated and no game found, when viewmodel initializes, then GamesLoaded event is sent`() = runTest {
        coEvery { authRepository.authenticateAnonymously() } returns UserState.Authenticated("testId")
        coEvery { gameRepository.loadLatestGameId() } returns null

        val loadingViewModel = LoadingViewModel(gameRepository, authRepository)

        loadingViewModel.loadingEvents.test {
            assertEquals(LoadingViewModel.GameLoadingEvent.GamesLoaded, awaitItem())
        }
    }

    @Test
    fun `given user not authenticated, when viewmodel initializes, then RequiresSession event is sent`() = runTest {

        coEvery { authRepository.authenticateAnonymously() } returns UserState.Unauthenticated

        val loadingViewModel = LoadingViewModel(gameRepository, authRepository)

        loadingViewModel.loadingEvents.test {
            assertEquals(LoadingViewModel.GameLoadingEvent.RequiresSession, awaitItem())
        }
    }

    @Test
    fun `given user disconnected, when viewmodel initializes, then viewModel state is Error`() = runTest {

        coEvery { authRepository.authenticateAnonymously() } returns UserState.Disconnected
        val loadingViewModel = LoadingViewModel(gameRepository, authRepository)

        loadingViewModel.loadingState.test {
            assertEquals(LoadingViewModel.UiState.Error, awaitItem())
        }
    }

    @Test
    fun `When authentication is loading, Then viewModel state is error`() = runTest {

        coEvery { authRepository.authenticateAnonymously() } returns UserState.Loading
        val loadingViewModel = LoadingViewModel(gameRepository, authRepository)

        loadingViewModel.retryAuth()

        loadingViewModel.loadingState.test {
            assertEquals(LoadingViewModel.UiState.Error, awaitItem())
        }
    }
}
