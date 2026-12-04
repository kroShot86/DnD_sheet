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
        InventoryEntity::class,
        SkillEntity::class,
        AttackEntity::class,
        SpellEntity::class,
        FeatureEntity::class,
        SpellSlotEntity::class,
        CachedItemEntity::class,
        CachedSpellEntity::class,
        CacheMetaEntity::class
    ],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun characterDetailDao(): CharacterDetailDao
    abstract fun cacheDao(): CacheDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `cached_items` (
                        `name` TEXT NOT NULL, `itemType` TEXT NOT NULL, `weight` REAL NOT NULL, 
                        `count` INTEGER NOT NULL, `damage` TEXT, `damageType` TEXT, 
                        `armorClass` INTEGER, `armorType` TEXT, `effect` TEXT, `description` TEXT, 
                        PRIMARY KEY(`name`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `cached_spells` (
                        `nameRu` TEXT NOT NULL, `nameEn` TEXT NOT NULL, `level` TEXT NOT NULL, 
                        `school` TEXT NOT NULL, `time` TEXT NOT NULL, `distance` TEXT NOT NULL, 
                        `components` TEXT NOT NULL, `duration` TEXT NOT NULL, 
                        `characterClass` TEXT, `text` TEXT NOT NULL, PRIMARY KEY(`nameRu`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `cache_meta` (
                        `key` TEXT NOT NULL, `lastUpdated` INTEGER NOT NULL, `lastError` TEXT, 
                        PRIMARY KEY(`key`)
                    )
                """.trimIndent())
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

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS characters")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `characters` (
                        `id` INTEGER NOT NULL, `nickname` TEXT NOT NULL, 
                        `characterClass` TEXT NOT NULL, `level` INTEGER NOT NULL, 
                        `exp` INTEGER NOT NULL, `strength` INTEGER NOT NULL, 
                        `dexterity` INTEGER NOT NULL, `constitution` INTEGER NOT NULL, 
                        `intelligence` INTEGER NOT NULL, `wisdom` INTEGER NOT NULL, 
                        `charisma` INTEGER NOT NULL, `currentHp` INTEGER NOT NULL, 
                        `maxHp` INTEGER NOT NULL, `currentState` TEXT NOT NULL, 
                        `deathSavesSuccesses` INTEGER NOT NULL, `deathSavesFailures` INTEGER NOT NULL, 
                        `currentCountDice` INTEGER NOT NULL, `maxCountDice` INTEGER NOT NULL, 
                        `avatarUri` TEXT, `alignment` TEXT NOT NULL, 
                        `backstory` TEXT NOT NULL, `ideals` TEXT NOT NULL, 
                        `bonds` TEXT NOT NULL, `flaws` TEXT NOT NULL, 
                        `notes` TEXT NOT NULL, `proficiencies` TEXT NOT NULL, 
                        `proficientSaves` TEXT NOT NULL, `saveExtraBonuses` TEXT NOT NULL, 
                        `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`)
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `inventory_items` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, 
                        `name` TEXT NOT NULL, `weight` REAL NOT NULL, `count` INTEGER NOT NULL, 
                        `itemType` TEXT NOT NULL, `damage` TEXT, `damageType` TEXT, 
                        `armorClass` INTEGER, `armorType` TEXT, `effect` TEXT, `description` TEXT, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_characterId` ON `inventory_items` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `skills` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, `name` TEXT NOT NULL, 
                        `stat` TEXT NOT NULL, `proficiency` TEXT NOT NULL, `extraBonus` INTEGER NOT NULL, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_skills_characterId` ON `skills` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `attacks` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, `name` TEXT NOT NULL, 
                        `attackBonus` TEXT NOT NULL, `damage` TEXT NOT NULL, `damageType` TEXT NOT NULL, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_attacks_characterId` ON `attacks` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `spells` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, `name` TEXT NOT NULL, 
                        `level` TEXT NOT NULL, `description` TEXT NOT NULL, `isPrepared` INTEGER NOT NULL, 
                        `school` TEXT NOT NULL, `castTime` TEXT NOT NULL, `range` TEXT NOT NULL, 
                        `components` TEXT NOT NULL, `duration` TEXT NOT NULL, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_spells_characterId` ON `spells` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `features` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, 
                        `name` TEXT NOT NULL, `description` TEXT NOT NULL, 
                        `sortOrder` INTEGER NOT NULL DEFAULT 0, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_features_characterId` ON `features` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `spell_slots` (
                        `characterId` INTEGER NOT NULL, `level` TEXT NOT NULL, 
                        `max` INTEGER NOT NULL, `used` INTEGER NOT NULL, 
                        PRIMARY KEY(`characterId`, `level`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE inventory_items ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("""
                    UPDATE inventory_items SET sortOrder = (
                        SELECT COUNT(*) FROM inventory_items i2
                        WHERE i2.characterId = inventory_items.characterId
                          AND i2.name < inventory_items.name
                    )
                """.trimIndent())
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
    }
}