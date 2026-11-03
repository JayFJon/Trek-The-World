package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.model.ThemeDto
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

interface ThemeRepository {
    val themes: StateFlow<List<Theme>>
    suspend fun addThemes(themes: List<ThemeDto>): Boolean
    suspend fun addTheme(theme: ThemeDto): Boolean
    suspend fun fetchTheme(themeId: String): Theme?
    suspend fun fetchFromNetwork()
}

class DefaultThemeRepository @Inject constructor(
    private val firebaseDatabase: NetworkDatabaseAPI,
    private val localDatabase: LocalDatabase,
    @ApplicationScope private val applicationScope: CoroutineScope
) : ThemeRepository {

    private val _themes = MutableStateFlow<List<Theme>>(emptyList())
    override val themes: StateFlow<List<Theme>> = _themes.asStateFlow()

    init {
        applicationScope.launch {
            loadFromLocal()
            fetchFromNetwork()
        }
    }

    // region Public API

    override suspend fun addThemes(themes: List<ThemeDto>): Boolean =
        firebaseDatabase.addThemes(themes)

    override suspend fun addTheme(theme: ThemeDto): Boolean =
        firebaseDatabase.addTheme(theme)

    override suspend fun fetchTheme(themeId: String): Theme? =
        firebaseDatabase.fetchTheme(themeId)?.toTheme()

    override suspend fun fetchFromNetwork() {
        val themes = firebaseDatabase.fetchThemes()?.map { it.toTheme() }
        themes?.let {
            saveToLocal(themes)
            _themes.value = themes
        }
    }

    // endregion

    // region Private API

    private suspend fun loadFromLocal() {
        _themes.value = localDatabase.loadAllThemes()
    }

    private suspend fun saveToLocal(themes: List<Theme>) {
        localDatabase.saveAllThemes(themes)
    }

    private fun ThemeDto.toTheme() = Theme(
        id = id,
        name = name,
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        tertiary = tertiary,
        onTertiary = onTertiary,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface
    )

    // endregion
}
