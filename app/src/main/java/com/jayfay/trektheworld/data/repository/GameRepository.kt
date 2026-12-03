package com.jayfay.trektheworld.data.repository

import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.model.CharacterDistanceDto
import com.jayfay.trektheworld.data.model.FellowshipCharactersDto
import com.jayfay.trektheworld.data.model.FellowshipDistanceDto
import com.jayfay.trektheworld.data.model.GameCharacterFellowshipDTO
import com.jayfay.trektheworld.data.model.GameDto
import com.jayfay.trektheworld.data.model.toGame
import com.jayfay.trektheworld.data.network.ErrorCode
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.Character
import com.jayfay.trektheworld.model.Fellowship
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.model.ModeOfTravel
import com.jayfay.trektheworld.model.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

interface GameRepository {
    val gameStates: Flow<Map<String, Game>>

    val activeTheme: StateFlow<Theme?>
    suspend fun updateActiveTheme(theme: Theme?)

    suspend fun getGameWhenReady(gameId: String, timeoutMs: Long = 10000L): Game?

    suspend fun saveLatestGameId(gameId: String)
    suspend fun loadLatestGameId(): String?
    suspend fun addGame(game: Game): Boolean
    suspend fun addGames(games: List<Game>): Boolean
    suspend fun removeGame(gameId: String): Boolean
    suspend fun addGameCharacter(
        gameId: String,
        characterId: String,
        description: String
    ): Boolean

    suspend fun addGameCharacters(gameId: String, characters: Map<String, String>): Boolean
    suspend fun removeGameCharacter(gameId: String, characterId: String): Boolean
    suspend fun addGameFellowship(
        gameId: String,
        fellowshipId: String,
        fellowshipDistance: FellowshipDistanceDto
    ): Boolean

    suspend fun removeGameFellowship(gameId: String, fellowshipId: String): Boolean
    suspend fun fetchGame(gameId: String): Game?
    suspend fun fetchGames(): List<Game>?
    suspend fun updateGameStarted(gameId: String, isStarted: Boolean): Boolean
    suspend fun updateGameName(gameId: String, name: String): Boolean
    suspend fun updateGameFellowshipCompleted(
        gameId: String,
        fellowshipId: String,
        isCompleted: Boolean
    ): Boolean

    suspend fun updateGameCharacterDistanceMetres(
        distanceMetres: Int,
        userName: String,
        gameId: String,
        modeId: String
    ): Boolean

    suspend fun updateGameUserCharacter(
        gameId: String,
        userName: String,
        charId: String
    ): ErrorCode?
}

class DefaultGameRepository @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val firebaseDatabase: NetworkDatabaseAPI,
    private val localDatabase: LocalDatabase,
    authRepository: AuthRepository,
    private val characterRepository: CharacterRepository,
    private val fellowshipRepository: FellowshipRepository,
    private val modesOfTravelRepository: ModeOfTravelRepository
) : GameRepository {

    private val _games = MutableStateFlow<Map<String, GameDto>>(mapOf())
    private val _activeTheme = MutableStateFlow<Theme?>(null)
    override val activeTheme: StateFlow<Theme?> = _activeTheme

    @OptIn(ExperimentalCoroutinesApi::class)
    override val gameStates: Flow<Map<String, Game>> = combine(
        authRepository.userState.filterNotNull(),
        _games.filterNotNull(),
        characterRepository.characters.filter { it.isNotEmpty() },
        fellowshipRepository.fellowshipState.filter { it.isNotEmpty() },
        modesOfTravelRepository.modesOfTravel.filter { it.isNotEmpty() }
    ) { userState, rawGames, characters, fellowships, modes ->
        rawGames.map { (id, gameDto) ->
            id to gameDto.toGame(characters, fellowships, modes)
        }.toMap()
    }.stateIn(
        scope = applicationScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyMap()
    )

    // region Public API

    fun startSetup() {
        applicationScope.launch {
            _activeTheme.value = localDatabase.loadActiveTheme()
            loadFromLocal()
            fetchGames()
        }
    }

    override suspend fun getGameWhenReady(gameId: String, timeoutMs: Long): Game? {
        return try {
            withTimeoutOrNull(timeoutMs.milliseconds) {
                gameStates
                    .mapNotNull { gamesMap -> gamesMap[gameId] }
                    .first()
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveLatestGameId(gameId: String) {
        localDatabase.saveLatestGameId(gameId)
    }

    override suspend fun loadLatestGameId(): String? = localDatabase.loadLatestGameId()

    override suspend fun addGame(game: Game): Boolean =
        firebaseDatabase.addGame(game.toGameDto())

    override suspend fun addGames(games: List<Game>): Boolean =
        firebaseDatabase.addGames(games.map { it.toGameDto() })

    override suspend fun removeGame(gameId: String): Boolean =
        firebaseDatabase.removeGame(gameId)

    override suspend fun addGameCharacter(
        gameId: String,
        characterId: String,
        description: String
    ): Boolean {
        val result = firebaseDatabase.addGameCharacter(gameId, characterId, description)
        if (result) fetchGame(gameId)
        return result
    }

    /**
     * @param characters <CharId, comments plain text>
     */
    override suspend fun addGameCharacters(
        gameId: String,
        characters: Map<String, String>
    ): Boolean {
        val result = firebaseDatabase.addGameCharacters(gameId, characters)
        if (result) fetchGame(gameId)
        return result
    }

    override suspend fun removeGameCharacter(gameId: String, characterId: String): Boolean {
        val result = firebaseDatabase.removeGameCharacter(gameId, characterId)
        if (result) fetchGames()
        return result
    }

    override suspend fun addGameFellowship(
        gameId: String,
        fellowshipId: String,
        fellowshipDistance: FellowshipDistanceDto
    ): Boolean {
        val result = firebaseDatabase.addGameFellowship(gameId, fellowshipId, fellowshipDistance)
        if (result) fetchGame(gameId)
        return result
    }

    override suspend fun removeGameFellowship(gameId: String, fellowshipId: String): Boolean {
        val result = firebaseDatabase.removeGameFellowship(gameId, fellowshipId)
        if (result) fetchGames()
        return result
    }

    override suspend fun fetchGame(gameId: String): Game? = try {
        val gameDto = firebaseDatabase.fetchGame(gameId)
        gameDto?.let { dto ->
            val dtoLookup = _games.value.toMutableMap().apply { put(gameId, dto) }
            saveToLocal(dtoLookup)
            _games.update { dtoLookup }
        }
        gameStates.first().values.find { it.id == gameId }
    } catch (e: Exception) {
        null
    }

    override suspend fun fetchGames(): List<Game>? = try {
        val gamesDto = firebaseDatabase.fetchGames()
        val gamesDtoLookup = gamesDto?.associate { it.id to it }
        gamesDtoLookup?.let { lookup ->
            saveToLocal(lookup)
            _games.update { lookup }
        }
        gameStates.first().values.toList()
    } catch (e: Exception) {
        null
    }

    override suspend fun updateGameStarted(gameId: String, isStarted: Boolean): Boolean {
        val result = firebaseDatabase.updateGameStarted(gameId, isStarted)
        if (result) fetchGame(gameId)
        return result
    }

    override suspend fun updateGameName(gameId: String, name: String): Boolean {
        val result = firebaseDatabase.updateGameName(gameId, name)
        if (result) fetchGame(gameId)
        return result
    }

    override suspend fun updateGameFellowshipCompleted(
        gameId: String,
        fellowshipId: String,
        isCompleted: Boolean
    ): Boolean {
        val result =
            firebaseDatabase.updateGameFellowshipCompleted(gameId, fellowshipId, isCompleted)
        if (result) fetchGame(gameId)
        return result
    }

    override suspend fun updateGameCharacterDistanceMetres(
        distanceMetres: Int,
        userName: String,
        gameId: String,
        modeId: String,
    ): Boolean = withContext(Dispatchers.IO) {
        val result =
            firebaseDatabase.updateGameCharacterDistanceMetres(
                gameId,
                userName,
                distanceMetres,
                modeId,
                fellowshipRepository.fellowshipState.value.associateBy { it.id }
            )
        if (result) fetchGame(gameId)
        result
    }

    override suspend fun updateGameUserCharacter(
        gameId: String,
        userName: String,
        charId: String
    ): ErrorCode? {
        val error = firebaseDatabase.updateGameUserCharacter(gameId, userName, charId)
        if (error == null) fetchGame(gameId)
        return error
    }

    override suspend fun updateActiveTheme(theme: Theme?) {
        _activeTheme.value = theme
        localDatabase.saveActiveTheme(theme)
    }

    // endregion

    // region Private API

    private suspend fun loadFromLocal() {
        _games.value = localDatabase.loadAllGames()
    }

    private suspend fun saveToLocal(games: Map<String, GameDto>) {
        localDatabase.saveAllGames(games)
    }

    private suspend fun getMappingDependencies(): Triple<List<Character>, List<Fellowship>, List<ModeOfTravel>> {
        val characters = characterRepository.characters.first { it.isNotEmpty() }
        val fellowships = fellowshipRepository.fellowshipState.first { it.isNotEmpty() }
        val modes = modesOfTravelRepository.modesOfTravel.first { it.isNotEmpty() }
        return Triple(characters, fellowships, modes)
    }

    private fun Game.toGameDto() = GameDto(
        id = id,
        displayName = displayName,
        isStarted = isStarted,
        playableCharacters = playableCharacters,
        characterDistances = characterDistances.mapValues { (_, innerMap) ->
            innerMap.mapValues { (_, dist) ->
                CharacterDistanceDto(dist.distanceMetres, dist.modesMetres)
            }
        },
        characterFellowships = characterFellowships.mapValues { (_, innerMap) ->
            innerMap.mapValues { (_, f) ->
                GameCharacterFellowshipDTO(f.sortOrder, f.status)
            }
        },
        fellowshipCharacters = fellowshipCharactersLookup.mapValues { (_, chars) ->
            FellowshipCharactersDto(chars.required.toList())
        },
        fellowshipDistances = fellowshipStatusLookup.mapValues { (_, status) ->
            FellowshipDistanceDto(status.distanceMetres, status.completed)
        },
        userCharacters = userCharacters,
        admin = admin.mapValues { it.value }
    )

    // endregion
}
