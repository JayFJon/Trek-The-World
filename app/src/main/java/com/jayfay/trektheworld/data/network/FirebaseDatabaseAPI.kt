package com.jayfay.trektheworld.data.network

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.jayfay.trektheworld.data.model.CharacterDistanceDto
import com.jayfay.trektheworld.data.model.CharacterDto
import com.jayfay.trektheworld.data.model.FellowshipCharactersDto
import com.jayfay.trektheworld.data.model.FellowshipDistanceDto
import com.jayfay.trektheworld.data.model.FellowshipDto
import com.jayfay.trektheworld.data.model.GameCharacterFellowshipDTO
import com.jayfay.trektheworld.data.model.GameDto
import com.jayfay.trektheworld.data.model.LocationDto
import com.jayfay.trektheworld.data.model.ModeOfTravelDto
import com.jayfay.trektheworld.data.model.ThemeDto
import com.jayfay.trektheworld.data.network.utils.retry
import com.jayfay.trektheworld.model.Fellowship
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume
import com.google.firebase.database.FirebaseDatabase
import com.jayfay.trektheworld.ExceptionManager

data class FirebaseDatabaseAPI @Inject constructor(
    private val db: FirebaseDatabase,
    private val exceptionManager: ExceptionManager
) : NetworkDatabaseAPI {

    // region Public Properties

    override fun authStateFlow(): Flow<String?> = callbackFlow {
        val auth = FirebaseAuth.getInstance()
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)

        awaitClose { auth.removeAuthStateListener(listener) }
    }

    // endregion

    // region Authentication

    override suspend fun signInAnonymously(): String? {
        val auth = FirebaseAuth.getInstance()
        auth.currentUser?.let { return it.uid }
        return try {
            retry(exceptionManager = exceptionManager) {
                val result = auth.signInAnonymously().await()
                result.user?.uid
            }
        } catch (e: Exception) {
            Timber.e(e, "Error signing in anonymously")
            null
        }
    }

    override suspend fun fetchMinAppVersion(): Int? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("minAppVersion").get().await()
                    .getValue(Int::class.java)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting min App version")
            null
        }
    }

    // endregion

    // region Characters

    override suspend fun addCharacter(character: CharacterDto): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("characters").child(character.id).setValue(character).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding character")
            false
        }
    }

    override suspend fun addCharacters(characters: List<CharacterDto>): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = characters.associateBy({ "characters/${it.id}" }, { it })
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding characters")
            false
        }
    }

    override suspend fun fetchCharacter(characterId: String): CharacterDto? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("characters").child(characterId).get().await()
                    .getValue(CharacterDto::class.java)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting character")
            null
        }
    }

    override suspend fun fetchCharacters(): List<CharacterDto>? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("characters").get().await().children.mapNotNull {
                    it.getValue(
                        CharacterDto::class.java
                    )
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting characters")
            null
        }
    }

    // endregion

    // region Fellowships

    override suspend fun addFellowship(fellowship: FellowshipDto): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("fellowships").child(fellowship.id).setValue(fellowship).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding fellowship")
            false
        }
    }

    override suspend fun addFellowships(fellowships: List<FellowshipDto>): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = fellowships.associateBy({ "fellowships/${it.id}" }, { it })
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding fellowships")
            false
        }
    }

    override suspend fun fetchFellowship(fellowshipId: String): FellowshipDto? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("fellowships").child(fellowshipId).get().await()
                    .getValue(FellowshipDto::class.java)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting fellowship")
            null
        }
    }

    override suspend fun fetchFellowships(): List<FellowshipDto>? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("fellowships").get().await().children.mapNotNull {
                    it.getValue(
                        FellowshipDto::class.java
                    )
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting fellowships")
            null
        }
    }

    // endregion

    // region Modes of Travel

    override suspend fun addModeOfTravel(mode: ModeOfTravelDto): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("modesOfTravel").child(mode.id).setValue(mode).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding mode of travel")
            false
        }
    }

    override suspend fun addModesOfTravel(modes: List<ModeOfTravelDto>): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = modes.associateBy({ "modesOfTravel/${it.id}" }, { it })
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding modes of travel")
            false
        }
    }

    override suspend fun fetchModeOfTravel(modeId: String): ModeOfTravelDto? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("modesOfTravel").child(modeId).get().await()
                    .getValue(ModeOfTravelDto::class.java)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting mode of travel")
            null
        }
    }

    override suspend fun fetchModesOfTravel(): List<ModeOfTravelDto>? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("modesOfTravel").get().await().children.mapNotNull {
                    it.getValue(
                        ModeOfTravelDto::class.java
                    )
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting modes of travel")
            null
        }
    }

    // endregion

    // region Themes

    override suspend fun addTheme(theme: ThemeDto): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("themes").child(theme.id).setValue(theme).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding theme")
            false
        }
    }

    override suspend fun addThemes(themes: List<ThemeDto>): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = themes.associateBy({ "themes/${it.id}" }, { it })
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding themes")
            false
        }
    }

    override suspend fun fetchTheme(themeId: String): ThemeDto? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("themes").child(themeId).get().await()
                    .getValue(ThemeDto::class.java)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting theme")
            null
        }
    }

    override suspend fun fetchThemes(): List<ThemeDto>? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("themes").get().await().children.mapNotNull {
                    it.getValue(
                        ThemeDto::class.java
                    )
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting themes")
            null
        }
    }

    // endregion

    // region Locations

    override suspend fun addLocation(location: LocationDto): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("locations").child(location.id).setValue(location).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding location")
            false
        }
    }

    override suspend fun addLocations(locations: List<LocationDto>): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = locations.associateBy({ "locations/${it.id}" }, { it })
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding locations")
            false
        }
    }

    override suspend fun fetchLocation(locationId: String): LocationDto? {
        return try {
            retry(exceptionManager = exceptionManager) {
                val snapshot = db.getReference("locations").child(locationId).get().await()
                snapshot.getValue(LocationDto::class.java)?.copy(id = snapshot.key ?: locationId)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting location")
            null
        }
    }

    override suspend fun fetchLocations(): List<LocationDto>? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("locations").get().await().children.mapNotNull { childSnapshot ->
                    val location = childSnapshot.getValue(LocationDto::class.java)
                    location?.copy(id = childSnapshot.key ?: location.id)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting locations")
            null
        }
    }

    // endregion

    // region Games

    override suspend fun addGame(game: GameDto): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(game.id).setValue(game).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding game")
            false
        }
    }

    override suspend fun addGames(games: List<GameDto>): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = games.associateBy({ "games_v2/${it.id}" }, { it })
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding games")
            false
        }
    }

    override suspend fun removeGame(gameId: String): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(gameId).removeValue().await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding game")
            false
        }
    }

    override suspend fun fetchGame(gameId: String): GameDto? {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(gameId).get().await()
                    .getValue(GameDto::class.java)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting game")
            null
        }
    }

    override suspend fun fetchGames(): List<GameDto>? {
        return try {
            retry(exceptionManager = exceptionManager) {
                val snapshot = db.getReference("games_v2").get().await()
                snapshot.children.mapNotNull { childSnapshot ->
                    val game = childSnapshot.getValue(GameDto::class.java)
                    game?.copy(id = childSnapshot.key ?: game.id)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting games")
            null
        }
    }

    // endregion

    // region Game Updates

    override suspend fun addGameCharacter(
        gameId: String,
        characterId: String,
        description: String
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(gameId).child("playableCharacters")
                    .child(characterId)
                    .setValue(description).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding playable character")
            false
        }
    }

    /**
     * @param characters <CharId, Description>
     */
    override suspend fun addGameCharacters(
        gameId: String,
        characters: Map<String, String>
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates =
                    characters.map { "games_v2/$gameId/playableCharacters/${it.key}" to it.value }
                        .toMap()
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding playable characters")
            false
        }
    }

    override suspend fun removeGameCharacter(
        gameId: String,
        charId: String
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = mapOf(
                    "games_v2/$gameId/characterFellowships/$charId" to null,
                    "games_v2/$gameId/playableCharacters/$charId" to null,
                    "games_v2/$gameId/characterDistances/$charId" to null
                )
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error removing character from game")
            false
        }
    }

    override suspend fun removeGameFellowship(
        gameId: String,
        fellowshipId: String
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val updates = mapOf(
                    "games_v2/$gameId/fellowshipDistances/$fellowshipId" to null,
                    "games_v2/$gameId/fellowshipCharacters/$fellowshipId" to null
                )
                db.reference.updateChildren(updates).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error removing game fellowship")
            false
        }
    }

    override suspend fun addGameFellowship(
        gameId: String,
        fellowshipId: String,
        fellowshipDistance: FellowshipDistanceDto
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                val ref =
                    db.getReference("games_v2").child(gameId).child("fellowshipDistances")
                        .child(fellowshipId)
                ref.setValue(fellowshipDistance).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding game fellowship distance")
            false
        }
    }

    override suspend fun updateGameCharacterFellowships(
        gameId: String,
        charId: String,
        fellowships: Map<String, GameCharacterFellowshipDTO>
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2")
                    .child(gameId)
                    .child("characterFellowships")
                    .child(charId)
                    .setValue(fellowships)
                    .await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating character fellowships")
            false
        }
    }

    override suspend fun updateGameFellowshipCharacters(
        gameId: String,
        fellowshipId: String,
        characters: FellowshipCharactersDto
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2")
                    .child(gameId)
                    .child("fellowshipCharacters")
                    .child(fellowshipId)
                    .setValue(characters)
                    .await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating fellowship characters")
            false
        }
    }

    override suspend fun updateGameCharacterDistanceMetres(
        gameId: String,
        userName: String,
        distanceM: Int,
        modeId: String,
        fellowshipLookup: Map<String, Fellowship>
    ): Boolean {
        return try {
            val gameRef = db.getReference("games_v2").child(gameId)

            suspendCancellableCoroutine { continuation ->
                gameRef.runTransaction(object : Transaction.Handler {
                    override fun doTransaction(mutableData: MutableData): Transaction.Result {

                        val game = mutableData.getValue(GameDto::class.java)?.let {
                            it.copy(id = mutableData.key ?: it.id)
                        } ?: return Transaction.success(mutableData)

                        val characterId =
                            game.userCharacters[userName] ?: return Transaction.abort()

                        val charFellowshipsMap = game.characterFellowships[characterId]
                            ?: return Transaction.abort()

                        val allSortedFellowships = charFellowshipsMap.entries
                            .sortedBy { it.value.sortOrder }

                        val currentFellowshipEntry = allSortedFellowships.firstOrNull { (fId, _) ->
                            !(game.fellowshipDistances[fId]?.completed ?: false)
                        } ?: allSortedFellowships.lastOrNull()
                        ?: return Transaction.abort()

                        val startingSortOrder = currentFellowshipEntry.value.sortOrder

                        val sortedUpdatableFellowshipsIds = allSortedFellowships
                            .filter { it.value.sortOrder >= startingSortOrder }
                            .map { it.key }

                        val mutableFellowshipDistances = game.fellowshipDistances.toMutableMap()
                        val mutableCharacterDistances = game.characterDistances.toMutableMap()
                        val mutableCharacterFellowships = game.characterFellowships.toMutableMap()

                        var remainingDistance = distanceM

                        for (fellowshipId in sortedUpdatableFellowshipsIds) {
                            if (remainingDistance <= 0) break

                            val fd =
                                mutableFellowshipDistances[fellowshipId] ?: FellowshipDistanceDto()
                            val fellowship = fellowshipLookup[fellowshipId] ?: continue

                            val totalTargetDistance =
                                fellowship.distanceMetres * (game.fellowshipCharacters[fellowshipId]?.required?.count()
                                    ?.coerceAtLeast(1) ?: 1)
                            val allowableDistance =
                                (totalTargetDistance - fd.distanceMetres).coerceAtLeast(0)
                            if (allowableDistance <= 0) continue

                            val usedDistance = remainingDistance.coerceAtMost(allowableDistance)
                            remainingDistance -= usedDistance

                            if (usedDistance > 0) {
                                // Update character distance for this fellowship
                                val charDistMap =
                                    mutableCharacterDistances[characterId]?.toMutableMap()
                                        ?: mutableMapOf()
                                val charDist =
                                    charDistMap[fellowshipId] ?: CharacterDistanceDto()

                                val newModesMetres = charDist.modesMetres.toMutableMap()
                                newModesMetres[modeId] =
                                    (newModesMetres[modeId] ?: 0) + usedDistance

                                charDistMap[fellowshipId] = charDist.copy(
                                    distanceMetres = charDist.distanceMetres + usedDistance,
                                    modesMetres = newModesMetres
                                )
                                mutableCharacterDistances[characterId] = charDistMap

                                // Update fellowship total distance
                                val newFdDistance = fd.distanceMetres + usedDistance
                                mutableFellowshipDistances[fellowshipId] = fd.copy(
                                    distanceMetres = newFdDistance,
                                    completed = newFdDistance >= totalTargetDistance
                                )
                            }
                        }

                        mutableData.value = game.copy(
                            fellowshipDistances = mutableFellowshipDistances,
                            characterDistances = mutableCharacterDistances,
                            characterFellowships = mutableCharacterFellowships
                        )
                        return Transaction.success(mutableData)
                    }

                    override fun onComplete(
                        error: DatabaseError?,
                        committed: Boolean,
                        snapshot: DataSnapshot?
                    ) {
                        continuation.resume(committed && error == null)
                    }
                })
            }
        } catch (e: Exception) {
            Timber.e(e, "Error adding character distance")
            false
        }
    }

    override suspend fun updateGameCharacterFellowshipStatus(
        gameId: String,
        charId: String,
        fellowshipId: String,
        status: String
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2")
                    .child(gameId)
                    .child("characterFellowships")
                    .child(charId)
                    .child(fellowshipId)
                    .child("status")
                    .setValue(status)
                    .await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating character fellowship status")
            false
        }
    }

    override suspend fun updateGameFellowshipCompleted(
        gameId: String,
        fellowshipId: String,
        isCompleted: Boolean
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(gameId).child("fellowshipDistances")
                    .child(fellowshipId)
                    .child("completed").setValue(isCompleted).await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating fellowship completion")
            false
        }
    }

    override suspend fun updateGameName(gameId: String, name: String): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(gameId).child("displayName").setValue(name)
                    .await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating game name")
            false
        }
    }

    override suspend fun updateGameStarted(
        gameId: String,
        isStarted: Boolean
    ): Boolean {
        return try {
            retry(exceptionManager = exceptionManager) {
                db.getReference("games_v2").child(gameId).child("started").setValue(isStarted)
                    .await()
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating game started")
            false
        }
    }

    override suspend fun updateGameUserCharacter(
        gameId: String,
        userName: String,
        charId: String
    ): ErrorCode? {
        return try {
            val gameRef = db.getReference("games_v2").child(gameId)
            var transactionError: ErrorCode? = null

            suspendCancellableCoroutine { continuation ->
                gameRef.runTransaction(object : Transaction.Handler {
                    override fun doTransaction(mutableData: MutableData): Transaction.Result {
                        val game = mutableData.getValue(GameDto::class.java)?.let {
                            it.copy(id = mutableData.key ?: it.id)
                        } ?: return Transaction.success(mutableData)

                        if (game.userCharacters.values.contains(charId)) {
                            // If charId is already assigned to someone, we can't take it.
                            transactionError = ErrorCode.CHAR_ALREADY_TAKEN
                            return Transaction.abort()
                        }

                        val updatedCharacters = game.userCharacters.toMutableMap()
                        updatedCharacters[userName] = charId

                        mutableData.value = game.copy(userCharacters = updatedCharacters)
                        return Transaction.success(mutableData)
                    }

                    override fun onComplete(
                        error: DatabaseError?,
                        committed: Boolean,
                        snapshot: DataSnapshot?
                    ) {
                        if (error != null) {
                            continuation.resume(ErrorCode.GENERIC)
                        } else if (!committed) {
                            continuation.resume(transactionError ?: ErrorCode.GENERIC)
                        } else {
                            continuation.resume(null)
                        }
                    }
                })
            }
        } catch (e: Exception) {
            Log.e("NETWORK", e.message.orEmpty())
            ErrorCode.GENERIC
        }
    }

    // endregion
}
