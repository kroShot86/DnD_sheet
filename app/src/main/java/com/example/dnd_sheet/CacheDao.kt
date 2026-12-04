package com.example.dnd_sheet

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface CacheDao {
    @Query("SELECT * FROM cached_items")
    suspend fun getAllItems(): List<CachedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<CachedItemEntity>)

    @Query("DELETE FROM cached_items")
    suspend fun clearItems()

    @Transaction
    suspend fun replaceItems(items: List<CachedItemEntity>) {
        clearItems()
        insertItems(items)
    }

    @Query("SELECT * FROM cached_spells")
    suspend fun getAllSpells(): List<CachedSpellEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpells(spells: List<CachedSpellEntity>)

    @Query("DELETE FROM cached_spells")
    suspend fun clearSpells()

    @Transaction
    suspend fun replaceSpells(spells: List<CachedSpellEntity>) {
        clearSpells()
        insertSpells(spells)
    }

    @Query("SELECT * FROM cache_meta WHERE key = :key")
    suspend fun getMeta(key: String): CacheMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: CacheMetaEntity)
}