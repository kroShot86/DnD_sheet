package com.example.dnd_sheet.Data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.dnd_sheet.Models.*

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Long,

    val nickname: String,
    val characterClass: String,
    val level: Int,
    val exp: Int,
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int,
    val currentHp: Int,
    val maxHp: Int,
    val currentState: CharState,
    val deathSavesSuccesses: Int,
    val deathSavesFailures: Int,
    val currentCountDice: Int,
    val maxCountDice: Int,
    val avatarUri: String?,
    val alignment: String,
    val backstory: String,
    val ideals: String,
    val bonds: String,
    val flaws: String,
    val notes: String,
    val proficiencies: String,

    val proficientSaves: List<StatType>,
    val saveExtraBonuses: Map<StatType, Int>,

    val sortOrder: Int = 0,

    val tempHp: Int,
    val armorClass: Int,
    val race: String,
    val initiative: Int,
    val speed: Int,
    val inspiration: Boolean,
    val spellcastingAbility: StatType,

    val copper: Int,
    val silver: Int,
    val electrum: Int,
    val gold: Int,
    val platinum: Int,

)