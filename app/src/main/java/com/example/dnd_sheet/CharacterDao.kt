package com.example.dnd_sheet

import androidx.room.*
import com.example.dnd_sheet.Data.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY sortOrder ASC, nickname ASC")
    fun getAllCharactersFlow(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :id")
    fun getCharacterFlow(id: Long): Flow<CharacterEntity?>

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun getCharacterOnce(id: Long): CharacterEntity?

    @Query("SELECT MAX(sortOrder) FROM characters")
    suspend fun getMaxSortOrder(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(character: CharacterEntity)

    @Delete
    suspend fun delete(character: CharacterEntity)

    @Transaction
    suspend fun replaceAll(characters: List<CharacterEntity>) {
        characters.forEach { insertOrUpdate(it) }
    }

    @Transaction
    suspend fun updateMany(characters: List<CharacterEntity>) {
        characters.forEach { insertOrUpdate(it) }
    }
}