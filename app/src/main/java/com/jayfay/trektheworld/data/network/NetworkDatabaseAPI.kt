package com.jayfay.trektheworld.data.network

import com.jayfay.trektheworld.data.model.CharacterDto
import com.jayfay.trektheworld.data.model.FellowshipCharactersDto
import com.jayfay.trektheworld.data.model.FellowshipDistanceDto
import com.jayfay.trektheworld.data.model.FellowshipDto
import com.jayfay.trektheworld.data.model.GameCharacterFellowshipDTO
import com.jayfay.trektheworld.data.model.GameDto
import com.jayfay.trektheworld.data.model.LocationDto
import com.jayfay.trektheworld.data.model.ModeOfTravelDto
import com.jayfay.trektheworld.data.model.ThemeDto
import com.jayfay.trektheworld.model.Fellowship
import kotlinx.coroutines.flow.Flow

enum class ErrorCode { CHAR_ALREADY_TAKEN, GENERIC }

interface NetworkDatabaseAPI {

    // region Authentication

    fun authStateFlow(): Flow<String?>

    suspend fun signInAnonymously(): String?

    suspend fun fetchMinAppVersion(): Int?

    // endregion

    // region Characters

    suspend fun addCharacters(characters: List<CharacterDto>): Boolean
    suspend fun addCharacter(character: CharacterDto): Boolean
    suspend fun fetchCharacter(characterId: String): CharacterDto?
    suspend fun fetchCharacters(): List<CharacterDto>?

    // endregion

    // region Fellowships

    suspend fun addFellowships(fellowships: List<FellowshipDto>): Boolean
    suspend fun addFellowship(fellowship: FellowshipDto): Boolean
    suspend fun fetchFellowship(fellowshipId: String): FellowshipDto?
    suspend fun fetchFellowships(): List<FellowshipDto>?

    // endregion

    // region Modes of Travel

    suspend fun addModeOfTravel(mode: ModeOfTravelDto): Boolean
    suspend fun addModesOfTravel(modes: List<ModeOfTravelDto>): Boolean
    suspend fun fetchModeOfTravel(modeId: String): ModeOfTravelDto?
    suspend fun fetchModesOfTravel(): List<ModeOfTravelDto>?

    // endregion

    // region Themes

    suspend fun addTheme(theme: ThemeDto): Boolean
    suspend fun addThemes(themes: List<ThemeDto>): Boolean
    suspend fun fetchTheme(themeId: String): ThemeDto?
    suspend fun fetchThemes(): List<ThemeDto>?

    // endregion

    // region Locations

    suspend fun addLocation(location: LocationDto): Boolean
    suspend fun addLocations(locations: List<LocationDto>): Boolean
    suspend fun fetchLocation(locationId: String): LocationDto?
    suspend fun fetchLocations(): List<LocationDto>?

    // endregion

    // region Games

    suspend fun addGame(game: GameDto): Boolean
    suspend fun addGames(games: List<GameDto>): Boolean
    suspend fun removeGame(gameId: String): Boolean
    suspend fun fetchGame(gameId: String): GameDto?
    suspend fun fetchGames(): List<GameDto>?

    // endregion

    // region Game Updates

    suspend fun addGameCharacter(
        gameId: String,
        characterId: String,
        description: String
    ): Boolean

    suspend fun addGameCharacters(gameId: String, characters: Map<String, String>): Boolean

    suspend fun removeGameCharacter(
        gameId: String,
        charId: String
    ): Boolean

    suspend fun addGameFellowship(
        gameId: String,
        fellowshipId: String,
        fellowshipDistance: FellowshipDistanceDto
    ): Boolean

    suspend fun removeGameFellowship(
        gameId: String,
        fellowshipId: String
    ): Boolean

    suspend fun updateGameCharacterFellowships(
        gameId: String,
        charId: String,
        fellowships: Map<String, GameCharacterFellowshipDTO>
    ): Boolean

    suspend fun updateGameFellowshipCharacters(
        gameId: String,
        fellowshipId: String,
        characters: FellowshipCharactersDto
    ): Boolean


    suspend fun updateGameCharacterDistanceMetres(
        gameId: String,
        userName: String,
        distanceM: Int,
        modeId: String,
        fellowshipLookup: Map<String, Fellowship>
    ): Boolean

    suspend fun updateGameCharacterFellowshipStatus(
        gameId: String,
        charId: String,
        fellowshipId: String,
        status: String
    ): Boolean

    suspend fun updateGameFellowshipCompleted(
        gameId: String,
        fellowshipId: String,
        isCompleted: Boolean
    ): Boolean

    suspend fun updateGameName(gameId: String, name: String): Boolean
    suspend fun updateGameStarted(gameId: String, isStarted: Boolean): Boolean
    suspend fun updateGameUserCharacter(
        gameId: String,
        userName: String,
        charId: String
    ): ErrorCode?

    // endregion
}
