package com.jayfay.trektheworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayfay.trektheworld.data.repository.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val updateRepository: UpdateRepository
) : ViewModel() {

    val updateAppUrl: StateFlow<String?> = updateRepository.updateAppUrl

    fun onCheckForUpdatesAction() {
        viewModelScope.launch {
            updateRepository.checkForUpdate()
        }
    }
}
