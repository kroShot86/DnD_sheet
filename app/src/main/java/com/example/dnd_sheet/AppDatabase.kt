package com.example.dnd_sheet

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dnd_sheet.Data.CharacterEntity

@Database(
    entities = [
        CharacterEntity::class,
        CachedItemEntity::class,
        CachedSpellEntity::class,
        CacheMetaEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun cacheDao(): CacheDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_items` (
                        `name` TEXT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `weight` REAL NOT NULL,
                        `count` INTEGER NOT NULL,
                        `damage` TEXT,
                        `damageType` TEXT,
                        `armorClass` INTEGER,
                        `armorType` TEXT,
                        `effect` TEXT,
                        `description` TEXT,
                        PRIMARY KEY(`name`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_spells` (
                        `nameRu` TEXT NOT NULL,
                        `nameEn` TEXT NOT NULL,
                        `level` TEXT NOT NULL,
                        `school` TEXT NOT NULL,
                        `time` TEXT NOT NULL,
                        `distance` TEXT NOT NULL,
                        `components` TEXT NOT NULL,
                        `duration` TEXT NOT NULL,
                        `characterClass` TEXT,
                        `text` TEXT NOT NULL,
                        PRIMARY KEY(`nameRu`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cache_meta` (
                        `key` TEXT NOT NULL,
                        `lastUpdated` INTEGER NOT NULL,
                        `lastError` TEXT,
                        PRIMARY KEY(`key`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE characters ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("""
                UPDATE characters SET sortOrder = (
                    SELECT COUNT(*) FROM characters c2 WHERE c2.nickname < characters.nickname
                )
            """.trimIndent())
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)

    }
}