package com.jayfay.trektheworld.data.local

import android.content.SharedPreferences
import androidx.core.content.edit
import com.jayfay.trektheworld.data.model.FellowshipDto
import com.jayfay.trektheworld.data.model.GameDto
import com.jayfay.trektheworld.model.Character
import com.jayfay.trektheworld.model.DistanceUnit
import com.jayfay.trektheworld.model.Location
import com.jayfay.trektheworld.model.ModeOfTravel
import com.jayfay.trektheworld.model.Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class LocalDatabase @Inject constructor(
    private val sharedPreferences: SharedPreferences
) {

    suspend fun loadAllGames(): Map<String, GameDto> = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_GAMES, null)?.let {
            Json.Default.decodeFromString(it)
        } ?: emptyMap()
    }

    suspend fun saveAllGames(games: Map<String, GameDto>) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(
                KEY_GAMES,
                Json.encodeToString(games)
            )
        }
    }

    suspend fun loadAllCharacters(): List<Character> = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_CHARACTERS, null)?.let {
            Json.Default.decodeFromString(it)
        } ?: emptyList()
    }

    suspend fun saveAllCharacters(characters: List<Character>) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(
                KEY_CHARACTERS,
                Json.encodeToString(characters)
            )
        }
    }

    suspend fun loadAllFellowships(): List<FellowshipDto> = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_FELLOWSHIPS, null)?.let {
            Json.Default.decodeFromString(it)
        } ?: emptyList()
    }

    suspend fun saveAllFellowships(fellowships: List<FellowshipDto>) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(
                KEY_FELLOWSHIPS,
                Json.encodeToString(fellowships)
            )
        }
    }

    suspend fun loadAllModesOfTravel(): List<ModeOfTravel> = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_MODES_OF_TRAVEL, null)?.let {
            Json.Default.decodeFromString(it)
        } ?: emptyList()
    }

    suspend fun saveAllModesOfTravel(modesOfTravel: List<ModeOfTravel>) =
        withContext(Dispatchers.IO) {
            sharedPreferences.edit {
                putString(
                    KEY_MODES_OF_TRAVEL,
                    Json.encodeToString(modesOfTravel)
                )
            }
        }

    suspend fun loadLatestGameId(): String? = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_LATEST_GAME_ID, null)
    }

    suspend fun saveLatestGameId(gameId: String) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(KEY_LATEST_GAME_ID, gameId)
        }
    }

    suspend fun clearLatestGameId() = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            remove(KEY_LATEST_GAME_ID)
        }
    }

    suspend fun loadLatestUserName(): String? = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_LATEST_USERNAME, null)
    }

    fun saveLatestUserName(userName: String) = sharedPreferences.edit {
        putString(KEY_LATEST_USERNAME, userName)
    }

    suspend fun loadActiveTheme(): Theme? = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_ACTIVE_THEME, null)?.let {
            Json.decodeFromString<Theme>(it)
        }
    }

    suspend fun saveActiveTheme(theme: Theme?) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(KEY_ACTIVE_THEME, Json.encodeToString(theme))
        }
    }

    suspend fun loadAllThemes(): List<Theme> = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_THEMES, null)?.let {
            Json.Default.decodeFromString(it)
        } ?: emptyList()
    }

    suspend fun saveAllThemes(themes: List<Theme>) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(
                KEY_THEMES,
                Json.encodeToString(themes)
            )
        }
    }

    suspend fun loadAllLocations(): List<Location> = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_LOCATIONS, null)?.let {
            Json.Default.decodeFromString(it)
        } ?: emptyList()
    }

    suspend fun saveAllLocations(locations: List<Location>) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(
                KEY_LOCATIONS,
                Json.encodeToString(locations)
            )
        }
    }

    suspend fun loadDistanceUnit(): DistanceUnit = withContext(Dispatchers.IO) {
        sharedPreferences.getString(KEY_DISTANCE_UNIT, null)?.let {
            Json.decodeFromString<DistanceUnit>(it)
        } ?: DistanceUnit.KILOMETRE
    }

    suspend fun saveDistanceUnit(unit: DistanceUnit) = withContext(Dispatchers.IO) {
        sharedPreferences.edit {
            putString(KEY_DISTANCE_UNIT, Json.encodeToString(unit))
        }
    }

    companion object {
        private const val KEY_CHARACTERS = "KEY_CHARACTERS"
        private const val KEY_FELLOWSHIPS = "KEY_FELLOWSHIPS"
        private const val KEY_MODES_OF_TRAVEL = "KEY_MODES_OF_TRAVEL"
        private const val KEY_GAMES = "KEY_GAMES"
        private const val KEY_LATEST_GAME_ID = "KEY_LATEST_GAME_ID"
        private const val KEY_LATEST_USERNAME = "KEY_LATEST_USERNAME"
        private const val KEY_ACTIVE_THEME = "KEY_ACTIVE_THEME"
        private const val KEY_THEMES = "KEY_THEMES"
        private const val KEY_LOCATIONS = "KEY_LOCATIONS"
        private const val KEY_DISTANCE_UNIT = "KEY_DISTANCE_UNIT"
    }
}
