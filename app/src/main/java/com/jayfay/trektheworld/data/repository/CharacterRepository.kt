package com.jayfay.trektheworld.data.repository

import androidx.core.graphics.toColorInt
import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.model.CharacterDto
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.di.ApplicationScope
import com.jayfay.trektheworld.model.Character
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

interface CharacterRepository {
    val characters: StateFlow<List<Character>>
    suspend fun addCharacters(characters: List<CharacterDto>): Boolean
    suspend fun addCharacter(character: CharacterDto): Boolean
    suspend fun fetchCharacter(characterId: String): Character?
    suspend fun fetchFromNetwork()
}

class DefaultCharacterRepository @Inject constructor(
    private val firebaseDatabase: NetworkDatabaseAPI,
    private val localDatabase: LocalDatabase,
    @ApplicationScope applicationScope: CoroutineScope
) : CharacterRepository {

    private val _characters = MutableStateFlow<List<Character>>(emptyList())
    override val characters: StateFlow<List<Character>> = _characters.asStateFlow()

    init {
        applicationScope.launch {
            loadFromLocal()
            fetchFromNetwork()
        }
    }

    // region Public API

    override suspend fun addCharacters(characters: List<CharacterDto>): Boolean =
        firebaseDatabase.addCharacters(characters)

    override suspend fun addCharacter(character: CharacterDto): Boolean =
        firebaseDatabase.addCharacter(character)

    override suspend fun fetchCharacter(characterId: String): Character? =
        firebaseDatabase.fetchCharacter(characterId)?.toCharacter()

    override suspend fun fetchFromNetwork() {
        val characters = firebaseDatabase.fetchCharacters()?.map { it.toCharacter() }
        characters?.let {
            saveToLocal(characters)
            _characters.value = characters
        }
    }

    // endregion

    // region Private API

    private suspend fun loadFromLocal() {
        _characters.value = localDatabase.loadAllCharacters()
    }

    private suspend fun saveToLocal(characters: List<Character>) {
        localDatabase.saveAllCharacters(characters)
    }

    private fun CharacterDto.toCharacter() =
        Character(id = id, name = name, colourInt = colour.toColorInt())

    // endregion
}