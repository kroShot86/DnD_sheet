package com.example.dnd_sheet

import androidx.room.TypeConverter
import com.example.dnd_sheet.Models.*
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStatTypeIntMap(value: String): Map<StatType, Int> = json.decodeFromString(value)
    @TypeConverter
    fun statTypeIntMapToString(map: Map<StatType, Int>): String = json.encodeToString(map)

    @TypeConverter
    fun fromStatTypeList(value: String): List<StatType> = json.decodeFromString(value)
    @TypeConverter
    fun statTypeListToString(list: List<StatType>): String = json.encodeToString(list)
}