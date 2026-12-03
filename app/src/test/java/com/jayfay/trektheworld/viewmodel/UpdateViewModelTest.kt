package com.jayfay.trektheworld.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.jayfay.trektheworld.data.repository.UpdateRepository
import com.jayfay.trektheworld.util.MainCoroutineRule
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class UpdateViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    // Mocks
    private lateinit var repository: UpdateRepository
    private lateinit var updateViewModel: UpdateViewModel
    private lateinit var fakeUpdateStateFlow: MutableStateFlow<String?>

    @Before
    fun setupTest() {
        repository = mockk()
        fakeUpdateStateFlow = MutableStateFlow(null)
        every { repository.updateAppUrl } returns fakeUpdateStateFlow
        updateViewModel = UpdateViewModel(repository)
    }

    /**
     * Core App feature, requires test coverage
     */
    @Test
    fun `Given repository provide an update URL, Then ViewModel's state reflects it'`() = runTest {
        updateViewModel.updateAppUrl.test {
            assertEquals(null, awaitItem())
            val testUrl = "testUrl"
            fakeUpdateStateFlow.value = testUrl
            assertEquals(testUrl, awaitItem())
        }
    }

    @Test
    fun isUpdateCheckCalled() {
        updateViewModel.onCheckForUpdatesAction()
        coVerify(exactly = 1) { repository.checkForUpdate() }
    }
}