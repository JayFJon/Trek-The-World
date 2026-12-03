package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface AuthRepository {
    val userState: SharedFlow<UserState>
    suspend fun authenticateAnonymously(): UserState
    suspend fun startUserSession(userName: String): Boolean
}

sealed interface UserState {
    data object Loading : UserState
    data object Disconnected : UserState
    data object Unauthenticated : UserState
    data class Authenticated(val name: String) : UserState
}

class DefaultAuthRepository @Inject constructor(
    private val firebaseDatabase: NetworkDatabaseAPI,
    private val localDatabase: LocalDatabase,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AuthRepository {

    private val _userState = MutableStateFlow<UserState>(UserState.Loading)
    override val userState = _userState.asStateFlow()

    // region Public API

    fun startAnonymousAuthentication(){
        applicationScope.launch {
            authenticateAnonymously()
        }
    }

    override suspend fun authenticateAnonymously(): UserState = withContext(ioDispatcher) {
        val authResult = firebaseDatabase.signInAnonymously()
        if (authResult == null) {
            _userState.update { UserState.Disconnected }
        } else {
            val userName = localDatabase.loadLatestUserName()
            if (userName == null) _userState.update { UserState.Unauthenticated }
            else _userState.update { UserState.Authenticated(userName) }
        }
        _userState.value
    }

    override suspend fun startUserSession(userName: String): Boolean {
        return try {
            localDatabase.clearLatestGameId()
            localDatabase.saveLatestUserName(userName)
            authenticateAnonymously()
            true
        } catch (e: Exception) {
            false
        }
    }

    // endregion
}