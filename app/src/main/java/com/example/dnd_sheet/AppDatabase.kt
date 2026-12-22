package com.example.dnd_sheet

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dnd_sheet.Data.CharacterEntity
import com.example.dnd_sheet.Models.*
import kotlinx.serialization.json.Json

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
    version = 8,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun characterDetailDao(): CharacterDetailDao
    abstract fun cacheDao(): CacheDao

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }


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
                data class Row(
                    val id: Long, val inventory: String, val skills: String,
                    val attacks: String, val spells: String,
                    val spellSlots: String, val features: String
                )

                val rows = mutableListOf<Row>()
                db.query("SELECT id, inventory, skills, attacks, spells, spellSlots, features FROM characters")
                    .use { c ->
                        while (c.moveToNext()) {
                            rows += Row(
                                id = c.getLong(0),
                                inventory = c.getString(1) ?: "[]",
                                skills = c.getString(2) ?: "[]",
                                attacks = c.getString(3) ?: "[]",
                                spells = c.getString(4) ?: "[]",
                                spellSlots = c.getString(5) ?: "{}",
                                features = c.getString(6) ?: "[]"
                            )
                        }
                    }

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `characters_new` (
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
                        `sortOrder` INTEGER NOT NULL DEFAULT 0, 
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO characters_new (
                        id, nickname, characterClass, level, exp, strength, dexterity, constitution,
                        intelligence, wisdom, charisma, currentHp, maxHp, currentState,
                        deathSavesSuccesses, deathSavesFailures, currentCountDice, maxCountDice,
                        avatarUri, alignment, backstory, ideals, bonds, flaws, notes,
                        proficiencies, proficientSaves, saveExtraBonuses, sortOrder
                    )
                    SELECT 
                        id, nickname, characterClass, level, exp, strength, dexterity, constitution,
                        intelligence, wisdom, charisma, currentHp, maxHp, currentState,
                        deathSavesSuccesses, deathSavesFailures, currentCountDice, maxCountDice,
                        avatarUri, alignment, backstory, ideals, bonds, flaws, notes,
                        proficiencies, proficientSaves, saveExtraBonuses, sortOrder
                    FROM characters
                """.trimIndent())

                db.execSQL("DROP TABLE characters")
                db.execSQL("ALTER TABLE characters_new RENAME TO characters")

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
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, 
                        `name` TEXT NOT NULL, `stat` TEXT NOT NULL, 
                        `proficiency` TEXT NOT NULL, `extraBonus` INTEGER NOT NULL, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_skills_characterId` ON `skills` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `attacks` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, 
                        `name` TEXT NOT NULL, `attackBonus` TEXT NOT NULL, 
                        `damage` TEXT NOT NULL, `damageType` TEXT NOT NULL, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_attacks_characterId` ON `attacks` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `spells` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, 
                        `name` TEXT NOT NULL, `level` TEXT NOT NULL, 
                        `description` TEXT NOT NULL, `isPrepared` INTEGER NOT NULL, 
                        `school` TEXT NOT NULL, `castTime` TEXT NOT NULL, 
                        `range` TEXT NOT NULL, `components` TEXT NOT NULL, 
                        `duration` TEXT NOT NULL, 
                        PRIMARY KEY(`id`), 
                        FOREIGN KEY(`characterId`) REFERENCES `characters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_spells_characterId` ON `spells` (`characterId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `features` (
                        `id` INTEGER NOT NULL, `characterId` INTEGER NOT NULL, 
                        `name` TEXT NOT NULL, `description` TEXT NOT NULL, 
                        `sortOrder` INTEGER NOT NULL, 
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

                rows.forEach { row ->
                    val charId = row.id

                    val items: List<Item> = try {
                        json.decodeFromString<List<Item>>(row.inventory)
                    } catch (e: Exception) { emptyList() }
                    items.forEach { item ->
                        db.execSQL(
                            """INSERT OR REPLACE INTO inventory_items
                            (id, characterId, name, weight, count, itemType, damage, damageType, armorClass, armorType, effect, description)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""".trimIndent(),
                            arrayOf(
                                item.id, charId, item.name, item.weight, item.count, item.itemType.name,
                                (item as? Weapon)?.damage,
                                (item as? Weapon)?.damageType,
                                (item as? Armor)?.armorClass,
                                (item as? Armor)?.armorType,
                                (item as? Consumable)?.effect,
                                (item as? SimpleItem)?.description
                            )
                        )
                    }

                    val skills: List<Skill> = try {
                        json.decodeFromString<List<Skill>>(row.skills)
                    } catch (e: Exception) { emptyList() }
                    skills.forEachIndexed { index, skill ->
                        db.execSQL(
                            """INSERT OR REPLACE INTO skills (id, characterId, name, stat, proficiency, extraBonus)
                            VALUES (?, ?, ?, ?, ?, ?)""".trimIndent(),
                            arrayOf(charId * 1000L + index, charId, skill.name, skill.stat.name, skill.proficiency.name, skill.extraBonus)
                        )
                    }

                    val attacks: List<Attack> = try {
                        json.decodeFromString<List<Attack>>(row.attacks)
                    } catch (e: Exception) { emptyList() }
                    attacks.forEach { a ->
                        db.execSQL(
                            """INSERT OR REPLACE INTO attacks (id, characterId, name, attackBonus, damage, damageType)
                            VALUES (?, ?, ?, ?, ?, ?)""".trimIndent(),
                            arrayOf(a.id, charId, a.name, a.attackBonus, a.damage, a.damageType)
                        )
                    }

                    val spells: List<Spell> = try {
                        json.decodeFromString<List<Spell>>(row.spells)
                    } catch (e: Exception) { emptyList() }
                    spells.forEach { s ->
                        db.execSQL(
                            """INSERT OR REPLACE INTO spells
                            (id, characterId, name, level, description, isPrepared, school, castTime, range, components, duration)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""".trimIndent(),
                            arrayOf(s.id, charId, s.name, s.level.name, s.description, if (s.isPrepared) 1 else 0,
                                s.school, s.castTime, s.range, s.components, s.duration)
                        )
                    }

                    val features: List<Feature> = try {
                        json.decodeFromString<List<Feature>>(row.features)
                    } catch (e: Exception) { emptyList() }
                    features.forEachIndexed { index, f ->
                        db.execSQL(
                            """INSERT OR REPLACE INTO features (id, characterId, name, description, sortOrder)
                            VALUES (?, ?, ?, ?, ?)""".trimIndent(),
                            arrayOf(f.id, charId, f.name, f.description, index)
                        )
                    }

                    val slotsMap: Map<SpellLevel, SpellSlots> = try {
                        json.decodeFromString<Map<SpellLevel, SpellSlots>>(row.spellSlots)
                    } catch (e: Exception) { emptyMap() }
                    slotsMap.forEach { (level, slots) ->
                        db.execSQL(
                            """INSERT OR REPLACE INTO spell_slots (characterId, level, max, used)
                            VALUES (?, ?, ?, ?)""".trimIndent(),
                            arrayOf(charId, level.name, slots.max, slots.used)
                        )
                    }
                }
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

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE characters ADD COLUMN tempHp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN armorClass INTEGER NOT NULL DEFAULT 10")
                db.execSQL("ALTER TABLE characters ADD COLUMN race TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE characters ADD COLUMN initiative INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN speed INTEGER NOT NULL DEFAULT 30")
                db.execSQL("ALTER TABLE characters ADD COLUMN inspiration INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN spellcastingAbility TEXT NOT NULL DEFAULT 'INT'")
            }
        }


        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE attacks ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("""
            UPDATE attacks SET sortOrder = (
                SELECT COUNT(*) FROM attacks a2
                WHERE a2.characterId = attacks.characterId
                  AND a2.id < attacks.id
            )
        """.trimIndent())
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE characters ADD COLUMN copper INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN silver INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN electrum INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN gold INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE characters ADD COLUMN platinum INTEGER NOT NULL DEFAULT 0")
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8
        )
    }
}