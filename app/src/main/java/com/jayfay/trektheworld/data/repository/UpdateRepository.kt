package com.jayfay.trektheworld.data.repository

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jayfay.trektheworld.BuildConfig
import com.jayfay.trektheworld.Configuration.MIN_APP_VERSION_ID
import com.jayfay.trektheworld.Configuration.UPDATE_URL_ID
import com.jayfay.trektheworld.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface UpdateRepository {
    val updateAppUrl: StateFlow<String?>
    suspend fun checkForUpdate()
}

class DefaultUpdateRepository @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val remoteConfig: FirebaseRemoteConfig
) : UpdateRepository {

    private val _updateAppUrl = MutableStateFlow<String?>(null)
    override val updateAppUrl: StateFlow<String?> = _updateAppUrl.asStateFlow()

    fun startUpdateCheck() {
        applicationScope.launch {
            checkForUpdate()
        }
    }

    override suspend fun checkForUpdate() {
        remoteConfig.fetchAndActivate().await()
        val minVersionCode = remoteConfig.getLong(MIN_APP_VERSION_ID)
        if (BuildConfig.VERSION_CODE < minVersionCode) {
            _updateAppUrl.value = remoteConfig.getString(UPDATE_URL_ID)
        }
    }
}
