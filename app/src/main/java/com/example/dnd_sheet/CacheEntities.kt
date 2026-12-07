package com.example.dnd_sheet

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_items")
data class CachedItemEntity(
    @PrimaryKey val name: String,
    val itemType: String,
    val weight: Float,
    val count: Int,
    val damage: String?,
    val damageType: String?,
    val armorClass: Int?,
    val armorType: String?,
    val effect: String?,
    val description: String?
)

@Entity(tableName = "cached_spells")
data class CachedSpellEntity(
    @PrimaryKey val nameRu: String,
    val nameEn: String,
    val level: String,
    val school: String,
    val time: String,
    val distance: String,
    val components: String,
    val duration: String,
    val characterClass: String?,
    val text: String
)

@Entity(tableName = "cache_meta")
data class CacheMetaEntity(
    @PrimaryKey val key: String,
    val lastUpdated: Long,
    val lastError: String? = null
)