package com.example.dnd_sheet

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.dnd_sheet.Data.CharacterEntity
import com.example.dnd_sheet.Models.*

@Entity(
    tableName = "inventory_items",
    foreignKeys = [ForeignKey(
        entity = CharacterEntity::class,
        parentColumns = ["id"],
        childColumns = ["characterId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("characterId")]
)
data class InventoryEntity(
    @PrimaryKey val id: Long,
    val characterId: Long,
    val name: String,
    val weight: Float,
    val count: Int,
    val itemType: Type,
    val damage: String?,
    val damageType: String?,
    val armorClass: Int?,
    val armorType: String?,
    val effect: String?,
    val description: String?,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "skills",
    foreignKeys = [ForeignKey(CharacterEntity::class, ["id"], ["characterId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("characterId")]
)
data class SkillEntity(
    @PrimaryKey val id: Long,
    val characterId: Long,
    val name: String,
    val stat: StatType,
    val proficiency: ProficiencyLevel,
    val extraBonus: Int
)

@Entity(
    tableName = "attacks",
    foreignKeys = [ForeignKey(CharacterEntity::class, ["id"], ["characterId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("characterId")]
)
data class AttackEntity(
    @PrimaryKey val id: Long,
    val characterId: Long,
    val name: String,
    val attackBonus: String,
    val damage: String,
    val damageType: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "spells",
    foreignKeys = [ForeignKey(CharacterEntity::class, ["id"], ["characterId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("characterId")]
)
data class SpellEntity(
    @PrimaryKey val id: Long,
    val characterId: Long,
    val name: String,
    val level: SpellLevel,
    val description: String,
    val isPrepared: Boolean,
    val school: String,
    val castTime: String,
    val range: String,
    val components: String,
    val duration: String
)

@Entity(
    tableName = "features",
    foreignKeys = [ForeignKey(CharacterEntity::class, ["id"], ["characterId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("characterId")]
)
data class FeatureEntity(
    @PrimaryKey val id: Long,
    val characterId: Long,
    val name: String,
    val description: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "spell_slots",
    primaryKeys = ["characterId", "level"],
    foreignKeys = [ForeignKey(CharacterEntity::class, ["id"], ["characterId"], onDelete = ForeignKey.CASCADE)]
)
data class SpellSlotEntity(
    val characterId: Long,
    val level: SpellLevel,
    val max: Int,
    val used: Int
)