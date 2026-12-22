package com.example.dnd_sheet

import androidx.room.*
import com.example.dnd_sheet.Models.SpellLevel
import com.example.dnd_sheet.Models.Type
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDetailDao {
    // Инвентарь
    @Query("""
        SELECT * FROM inventory_items 
        WHERE characterId = :charId 
          AND (:type IS NULL OR itemType = :type)
        ORDER BY sortOrder ASC, name ASC
    """)
    fun getInventoryFlow(charId: Long, type: Type?): Flow<List<InventoryEntity>>

    @Query("""
    SELECT * FROM inventory_items 
    WHERE characterId = :charId 
      AND (:type IS NULL OR itemType = :type)
    ORDER BY sortOrder ASC, name ASC
""")
    suspend fun getInventoryList(charId: Long, type: Type?): List<InventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: InventoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<InventoryEntity>)

    @Query("DELETE FROM inventory_items WHERE id = :itemId")
    suspend fun deleteItem(itemId: Long)

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getItemById(id: Long): InventoryEntity?

    @Query("UPDATE inventory_items SET sortOrder = :newOrder WHERE id = :itemId")
    suspend fun updateItemOrder(itemId: Long, newOrder: Int)

    @Query("SELECT * FROM inventory_items")
    fun getAllInventoryFlow(): Flow<List<InventoryEntity>>

    @Query("""
    SELECT * FROM inventory_items 
    WHERE characterId = :charId 
      AND (:type IS NULL OR itemType = :type)
      AND (name LIKE '%' || :search || '%')
    ORDER BY sortOrder ASC, name ASC
""")
    fun getFilteredInventoryFlow(
        charId: Long,
        type: Type?,
        search: String
    ): Flow<List<InventoryEntity>>

    @Transaction
    suspend fun updateInventoryOrder(items: List<InventoryEntity>) {
        items.forEach { insertItem(it) }
    }


    // Навыки
    @Query("SELECT * FROM skills WHERE characterId = :charId ORDER BY name ASC")
    fun getSkillsFlow(charId: Long): Flow<List<SkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkills(skills: List<SkillEntity>)

    @Query("DELETE FROM skills WHERE characterId = :charId")
    suspend fun clearSkills(charId: Long)


    // Атаки
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttack(attack: AttackEntity)

    @Query("DELETE FROM attacks WHERE id = :attackId")
    suspend fun deleteAttack(attackId: Long)

    @Query("SELECT * FROM attacks WHERE characterId = :charId ORDER BY sortOrder ASC, id ASC")
    fun getAttacksFlow(charId: Long): Flow<List<AttackEntity>>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM attacks WHERE characterId = :charId")
    suspend fun getMaxAttackSortOrder(charId: Long): Int


    // Заклинания
    @Query("SELECT * FROM spells WHERE characterId = :charId ORDER BY level ASC, name ASC")
    fun getSpellsFlow(charId: Long): Flow<List<SpellEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpell(spell: SpellEntity)

    @Query("DELETE FROM spells WHERE id = :spellId")
    suspend fun deleteSpell(spellId: Long)


    // Умения
    @Query("SELECT * FROM features WHERE characterId = :charId ORDER BY sortOrder ASC")
    fun getFeaturesFlow(charId: Long): Flow<List<FeatureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeature(feature: FeatureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeatures(features: List<FeatureEntity>)

    @Query("DELETE FROM features WHERE characterId = :charId")
    suspend fun clearFeatures(charId: Long)

    @Query("DELETE FROM features WHERE id = :featureId")
    suspend fun deleteFeature(featureId: Long)

    @Transaction
    suspend fun updateFeaturesOrder(features: List<FeatureEntity>) {
        features.forEach { insertFeature(it) }
    }

    @Update
    suspend fun updateSkill(skill: SkillEntity)


    // Ячейки заклинаний
    @Query("SELECT * FROM spell_slots WHERE characterId = :charId")
    fun getSpellSlotsFlow(charId: Long): Flow<List<SpellSlotEntity>>

    @Query("SELECT * FROM spell_slots WHERE characterId = :charId AND level = :level")
    suspend fun getSpellSlot(charId: Long, level: SpellLevel): SpellSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpellSlot(slot: SpellSlotEntity)
}