package com.example.dnd_sheet.Models

import com.example.dnd_sheet.Feature
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class CharState { HEALTHY, UNCONSCIOUS, DEAD }
@Serializable
data class CharacterAttributes(

    val id: Long = UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE,

    val nickname: String = "Инкогнито",
    val characterClass: String = "",
    val level: Int = 1,
    val exp: Int = 0,

    val tempHp: Int = 0,
    val armorClass: Int = 10,

    val race: String = "",
    val initiative: Int = 0,
    val speed: Int = 30,
    val inspiration: Boolean = false,
    val spellcastingAbility: StatType = StatType.INT,

    val strength: Int = 10,
    val dexterity: Int = 10,
    val constitution: Int = 10,
    val intelligence: Int = 10,
    val wisdom: Int = 10,
    val charisma: Int = 10,

    val maxHp: Int = 10,
    val currentHp: Int = 10,

    val deathSavesSuccesses: Int = 0,
    val deathSavesFailures: Int = 0,

    val attacks: List<Attack> = emptyList(),

    val currentCountDice: Int = level,

    val currentState: CharState = CharState.HEALTHY,

    val inventory: List<Item> = emptyList(),

    val skills: List<Skill> = listOf(
        Skill("Акробатика", StatType.DEX),
        Skill("Анализ", StatType.INT),
        Skill("Атлетика", StatType.STR),
        Skill("Внимательность", StatType.WIS),
        Skill("Выживание", StatType.WIS),
        Skill("Выступление", StatType.CHA),
        Skill("Запугивание", StatType.CHA),
        Skill("История", StatType.INT),
        Skill("Ловкость рук", StatType.DEX),
        Skill("Магия", StatType.INT),
        Skill("Медицина", StatType.WIS),
        Skill("Обман", StatType.CHA),
        Skill("Природа", StatType.INT),
        Skill("Проницательность", StatType.WIS),
        Skill("Религия", StatType.INT),
        Skill("Скрытность", StatType.DEX),
        Skill("Убеждение", StatType.CHA),
        Skill("Уход за животными", StatType.WIS)
    ),

    val proficientSaves: List<StatType> = emptyList(),
    val saveExtraBonuses: Map<StatType, Int> = emptyMap(),

    val avatarUri: String? = null,

    val alignment: String = "",        // Мировоззрение
    val backstory: String = "",        // Предыстория
    val ideals: String = "",           // Идеалы
    val bonds: String = "",            // Привязанности
    val flaws: String = "",            // Слабости
    val notes: String = "",            // Записи

    val spells: List<Spell> = emptyList(),
    val spellSlots: Map<SpellLevel, SpellSlots> = emptyMap(),

    val features: List<Feature> = emptyList(),
    val proficiencies: String = "",

    val sortOrder: Int = 0,

    val copper: Int = 0,
    val silver: Int = 0,
    val electrum: Int = 0,
    val gold: Int = 0,
    val platinum: Int = 0,

){

    val totalWeight: Float
        get() = inventory.sumOf { it.totalWeight.toDouble() }.toFloat()

    val maxCountDice: Int
        get() = level

    val proficiencyBonus: Int
        get() = when (level) {
            in 1..4 -> 2
            in 5..8 -> 3
            in 9..12 -> 4
            in 13..16 -> 5
            else -> 6
        }

    val spellcastingModifier: Int
        get() = when (spellcastingAbility) {
            StatType.STR -> Math.floorDiv(strength - 10, 2)
            StatType.DEX -> Math.floorDiv(dexterity - 10, 2)
            StatType.CON -> Math.floorDiv(constitution - 10, 2)
            StatType.INT -> Math.floorDiv(intelligence - 10, 2)
            StatType.WIS -> Math.floorDiv(wisdom - 10, 2)
            StatType.CHA -> Math.floorDiv(charisma - 10, 2)
        }

    val spellSaveDC: Int
        get() = 8 + proficiencyBonus + spellcastingModifier

    val spellAttackBonus: Int
        get() = proficiencyBonus + spellcastingModifier

    val passivePerception: Int
        get() {
            val perception = skills.find { it.name == "Внимательность" }
            val wisMod = Math.floorDiv(wisdom - 10, 2)
            val prof = when (perception?.proficiency) {
                ProficiencyLevel.PROFICIENT -> proficiencyBonus
                ProficiencyLevel.EXPERTISE -> proficiencyBonus * 2
                else -> 0
            }
            return 10 + wisMod + prof + (perception?.extraBonus ?: 0)
        }

}