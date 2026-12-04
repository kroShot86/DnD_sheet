package com.example.dnd_sheet

import androidx.room.TypeConverter
import com.example.dnd_sheet.Models.*
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromItemList(value: String): List<Item> = json.decodeFromString(value)
    @TypeConverter
    fun itemListToString(list: List<Item>): String = json.encodeToString(list)

    @TypeConverter
    fun fromSkillList(value: String): List<Skill> = json.decodeFromString(value)
    @TypeConverter
    fun skillListToString(list: List<Skill>): String = json.encodeToString(list)

    @TypeConverter
    fun fromAttackList(value: String): List<Attack> = json.decodeFromString(value)
    @TypeConverter
    fun attackListToString(list: List<Attack>): String = json.encodeToString(list)

    @TypeConverter
    fun fromSpellList(value: String): List<Spell> = json.decodeFromString(value)
    @TypeConverter
    fun spellListToString(list: List<Spell>): String = json.encodeToString(list)

    @TypeConverter
    fun fromFeatureList(value: String): List<Feature> = json.decodeFromString(value)
    @TypeConverter
    fun featureListToString(list: List<Feature>): String = json.encodeToString(list)

    @TypeConverter
    fun fromSpellSlotsMap(value: String): Map<SpellLevel, SpellSlots> = json.decodeFromString(value)
    @TypeConverter
    fun spellSlotsMapToString(map: Map<SpellLevel, SpellSlots>): String = json.encodeToString(map)

    @TypeConverter
    fun fromStatTypeIntMap(value: String): Map<StatType, Int> = json.decodeFromString(value)
    @TypeConverter
    fun statTypeIntMapToString(map: Map<StatType, Int>): String = json.encodeToString(map)

    @TypeConverter
    fun fromStatTypeList(value: String): List<StatType> = json.decodeFromString(value)
    @TypeConverter
    fun statTypeListToString(list: List<StatType>): String = json.encodeToString(list)
}