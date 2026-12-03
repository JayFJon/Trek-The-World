package com.jayfay.trektheworld.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.jayfay.trektheworld.data.repository.UserPreferencesRepository
import com.jayfay.trektheworld.model.DistanceUnit
import com.jayfay.trektheworld.util.MainCoroutineRule
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class SettingsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var viewModel: SettingsViewModel
    private lateinit var userPreferencesRepository: UserPreferencesRepository

    @Before
    fun setup() {
        userPreferencesRepository = mockk(relaxed = true)
        viewModel = SettingsViewModel(userPreferencesRepository)
    }

    @Test
    fun `on new unit selected, ViewModel state reflects the new unit`() = runTest {
        
        val units = DistanceUnit.entries.toTypedArray()

        units.forEach {
            viewModel.onUnitSelected(it)
            coVerify { userPreferencesRepository.updateDistanceUnit(it) }
        }
    }
}