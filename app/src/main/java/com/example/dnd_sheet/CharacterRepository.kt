package com.example.dnd_sheet

import com.example.dnd_sheet.Data.CharacterEntity
import com.example.dnd_sheet.Models.CharacterAttributes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CharacterRepository @Inject constructor(
    private val characterDao: CharacterDao
) {
    fun getCharactersFlow(): Flow<List<CharacterAttributes>> {
        return characterDao.getAllCharactersFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getCharacterFlow(id: Long): Flow<CharacterAttributes?> {
        return characterDao.getCharacterFlow(id).map { it?.toDomain() }
    }

    suspend fun saveCharacter(character: CharacterAttributes) {
        characterDao.insertOrUpdate(character.toEntity())
    }

    suspend fun deleteCharacter(character: CharacterAttributes) {
        characterDao.delete(character.toEntity())
    }

    suspend fun replaceAll(characters: List<CharacterAttributes>) {
        characterDao.replaceAll(characters.map { it.toEntity() })
    }

    suspend fun updateMany(characters: List<CharacterAttributes>) {
        characterDao.updateMany(characters.map { it.toEntity() })
    }

}


fun CharacterEntity.toDomain() = CharacterAttributes(
    id = id, nickname = nickname, characterClass = characterClass, level = level,
    exp = exp, strength = strength, dexterity = dexterity, constitution = constitution,
    intelligence = intelligence, wisdom = wisdom, charisma = charisma,
    currentHp = currentHp, maxHp = maxHp, currentState = currentState,
    deathSavesSuccesses = deathSavesSuccesses, deathSavesFailures = deathSavesFailures,
    currentCountDice = currentCountDice, avatarUri = avatarUri, alignment = alignment, backstory = backstory,
    ideals = ideals, bonds = bonds, flaws = flaws, notes = notes,
    proficiencies = proficiencies, inventory = inventory, skills = skills,
    attacks = attacks, spells = spells, spellSlots = spellSlots,
    proficientSaves = proficientSaves, saveExtraBonuses = saveExtraBonuses,
    features = features, sortOrder = sortOrder
)

fun CharacterAttributes.toEntity() = CharacterEntity(
    id = id, nickname = nickname, characterClass = characterClass, level = level,
    exp = exp, strength = strength, dexterity = dexterity, constitution = constitution,
    intelligence = intelligence, wisdom = wisdom, charisma = charisma,
    currentHp = currentHp, maxHp = maxHp, currentState = currentState,
    deathSavesSuccesses = deathSavesSuccesses, deathSavesFailures = deathSavesFailures,
    currentCountDice = currentCountDice, maxCountDice = maxCountDice,
    avatarUri = avatarUri, alignment = alignment, backstory = backstory,
    ideals = ideals, bonds = bonds, flaws = flaws, notes = notes,
    proficiencies = proficiencies, inventory = inventory, skills = skills,
    attacks = attacks, spells = spells, spellSlots = spellSlots,
    proficientSaves = proficientSaves, saveExtraBonuses = saveExtraBonuses,
    features = features, sortOrder = sortOrder
)