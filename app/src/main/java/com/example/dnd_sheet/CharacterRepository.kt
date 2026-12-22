package com.example.dnd_sheet

import androidx.room.withTransaction
import com.example.dnd_sheet.Data.*
import com.example.dnd_sheet.Models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CharacterRepository @Inject constructor(
    private val db: AppDatabase,
    private val characterDao: CharacterDao,
    private val detailDao: CharacterDetailDao
) {

    fun getCharactersFlow(): Flow<List<CharacterAttributes>> {
        return characterDao.getAllCharactersFlow().map { entities ->
            entities.map { it.toDomain() }
        }.combine(detailDao.getAllInventoryFlow()) { chars, allInv ->
            val invByCharId = allInv.groupBy { it.characterId }
            chars.map { char ->
                val inv = invByCharId[char.id]?.map { it.toDomain() } ?: emptyList()
                char.copy(inventory = inv)
            }
        }
    }

    fun getFilteredInventoryFlow(characterId: Long, filter: Type?, search: String): Flow<List<Item>> {
        val dbFilter = if (filter == Type.ALL) null else filter
        return detailDao.getFilteredInventoryFlow(characterId, dbFilter, search)
            .map { list -> list.map { it.toDomain() } }
    }


    fun getFullCharacterFlow(id: Long, filterType: Type? = null): Flow<CharacterAttributes?> {
        return characterDao.getCharacterFlow(id).flatMapLatest { charEntity ->
            if (charEntity == null) {
                flowOf(null)
            } else {
                combine(
                    detailDao.getInventoryFlow(id, if (filterType == Type.ALL) null else filterType),
                    detailDao.getSkillsFlow(id),
                    detailDao.getAttacksFlow(id),
                    detailDao.getSpellsFlow(id),
                    detailDao.getFeaturesFlow(id),
                    detailDao.getSpellSlotsFlow(id)
                ) { values ->
                    val inv = values[0] as List<InventoryEntity>
                    val skills = values[1] as List<SkillEntity>
                    val attacks = values[2] as List<AttackEntity>
                    val spells = values[3] as List<SpellEntity>
                    val features = values[4] as List<FeatureEntity>
                    val slots = values[5] as List<SpellSlotEntity>

                    charEntity.toDomain().copy(
                        inventory = inv.map { it.toDomain() },
                        skills = skills.map { it.toDomain() },
                        attacks = attacks.map { it.toDomain() },
                        spells = spells.map { it.toDomain() },
                        features = features.map { it.toDomain() },
                        spellSlots = slots.associate { it.level to SpellSlots(it.max, it.used) }
                    )
                }
            }
        }
    }

    suspend fun toggleSave(characterId: Long, stat: StatType) {
        db.withTransaction {
            val entity = characterDao.getCharacterOnce(characterId) ?: return@withTransaction
            val newSaves = entity.proficientSaves.toMutableList()
            if (newSaves.contains(stat)) newSaves.remove(stat) else newSaves.add(stat)
            characterDao.insertOrUpdate(entity.copy(proficientSaves = newSaves)) // теперь Upsert
        }
    }

    suspend fun updateSaveExtraBonus(characterId: Long, stat: StatType, bonus: Int) {
        db.withTransaction {
            val entity = characterDao.getCharacterOnce(characterId) ?: return@withTransaction
            val newBonuses = entity.saveExtraBonuses.toMutableMap()
            newBonuses[stat] = bonus
            characterDao.insertOrUpdate(entity.copy(saveExtraBonuses = newBonuses)) // теперь Upsert
        }
    }

    fun getInventoryFlow(characterId: Long, filter: Type?): Flow<List<Item>> {
        val dbFilter = if (filter == Type.ALL) null else filter
        return detailDao.getInventoryFlow(characterId, dbFilter)
            .map { list -> list.map { it.toDomain() } }
    }

    // Персонажи
    suspend fun addCharacterToEnd(): CharacterAttributes {
        val newChar = db.withTransaction {
            val maxOrder = characterDao.getMaxSortOrder() ?: -1
            val created = CharacterAttributes(sortOrder = maxOrder + 1)
            characterDao.insertOrUpdate(created.toEntity())
            created
        }
        val defaultSkills = listOf(
            Skill("Акробатика", StatType.DEX), Skill("Анализ", StatType.INT),
            Skill("Атлетика", StatType.STR), Skill("Внимательность", StatType.WIS),
            Skill("Выживание", StatType.WIS), Skill("Выступление", StatType.CHA),
            Skill("Запугивание", StatType.CHA), Skill("История", StatType.INT),
            Skill("Ловкость рук", StatType.DEX), Skill("Магия", StatType.INT),
            Skill("Медицина", StatType.WIS), Skill("Обман", StatType.CHA),
            Skill("Природа", StatType.INT), Skill("Проницательность", StatType.WIS),
            Skill("Религия", StatType.INT), Skill("Скрытность", StatType.DEX),
            Skill("Убеждение", StatType.CHA), Skill("Уход за животными", StatType.WIS)
        )
        saveSkills(newChar.id, defaultSkills)
        return newChar
    }

    suspend fun saveCharacter(character: CharacterAttributes) {
        characterDao.insertOrUpdate(character.toEntity())
    }

    suspend fun deleteCharacter(character: CharacterAttributes) {
        characterDao.delete(character.toEntity())
    }

    suspend fun updateMany(characters: List<CharacterAttributes>) {
        characterDao.updateMany(characters.map { it.toEntity() })
    }

    // Инвентарь

    suspend fun insertItem(characterId: Long, item: Item) {
        val nextOrder = detailDao.getInventoryFlow(characterId, null).first()
            .maxOfOrNull { it.sortOrder }?.plus(1) ?: 0
        detailDao.insertItem(item.toEntity(characterId, nextOrder))
    }

    suspend fun updateItem(characterId: Long, item: Item) {
        val existing = detailDao.getItemById(item.id)
        val sortOrder = existing?.sortOrder ?: 0
        detailDao.insertItem(item.toEntity(characterId, sortOrder))
    }

    suspend fun moveInventoryItem(characterId: Long, itemId: Long, direction: Int) {
        val fullList = detailDao.getInventoryList(characterId, null).toMutableList()
        val currentIndex = fullList.indexOfFirst { it.id == itemId }
        if (currentIndex == -1) return

        val targetIndex = currentIndex + direction
        if (targetIndex !in fullList.indices) return

        val item = fullList.removeAt(currentIndex)
        fullList.add(targetIndex, item)

        detailDao.updateInventoryOrder(
            fullList.mapIndexed { index, entity -> entity.copy(sortOrder = index) }
        )
    }

    suspend fun moveFeature(characterId: Long, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        val current = detailDao.getFeaturesFlow(characterId).first().toMutableList()
        if (fromIndex in current.indices && toIndex in current.indices) {
            val item = current.removeAt(fromIndex)
            current.add(toIndex, item)
            detailDao.updateFeaturesOrder(
                current.mapIndexed { index, e -> e.copy(sortOrder = index) }
            )
        }
    }

    suspend fun deleteItem(itemId: Long) {
        detailDao.deleteItem(itemId)
    }

    suspend fun updateItemCount(itemId: Long, delta: Int) {
        val item = detailDao.getItemById(itemId) ?: return
        val newCount = (item.count + delta).coerceAtLeast(0)
        detailDao.insertItem(item.copy(count = newCount))
    }

    // Навыки, атаки, заклинания, умения

    suspend fun saveSkills(characterId: Long, skills: List<Skill>) {
        detailDao.clearSkills(characterId)
        detailDao.insertSkills(skills.map { it.toEntity(characterId) })
    }

    suspend fun insertAttack(characterId: Long, attack: Attack) {
        val existing = detailDao.getAttacksFlow(characterId).first().find { it.id == attack.id }
        val sortOrder = existing?.sortOrder ?: (detailDao.getMaxAttackSortOrder(characterId) + 1)
        detailDao.insertAttack(attack.toEntity(characterId).copy(sortOrder = sortOrder))
    }

    suspend fun moveAttack(characterId: Long, attackId: Long, direction: Int) {
        val list = detailDao.getAttacksFlow(characterId).first().toMutableList()
        val currentIndex = list.indexOfFirst { it.id == attackId }
        if (currentIndex == -1) return

        val targetIndex = currentIndex + direction
        if (targetIndex !in list.indices) return

        val item = list.removeAt(currentIndex)
        list.add(targetIndex, item)

        list.forEachIndexed { index, entity ->
            detailDao.insertAttack(entity.copy(sortOrder = index))
        }
    }

    suspend fun deleteAttack(attackId: Long) {
        detailDao.deleteAttack(attackId)
    }

    suspend fun insertSpell(characterId: Long, spell: Spell) {
        detailDao.insertSpell(spell.toEntity(characterId))
    }
    suspend fun deleteSpell(spellId: Long) {
        detailDao.deleteSpell(spellId)
    }

    suspend fun toggleSpellPrepared(characterId: Long, spellId: Long) {
        val spells = detailDao.getSpellsFlow(characterId).first()
        val spell = spells.find { it.id == spellId } ?: return
        detailDao.insertSpell(spell.copy(isPrepared = !spell.isPrepared))
    }

    suspend fun toggleSkill(characterId: Long, skillName: String) {
        val skills = detailDao.getSkillsFlow(characterId).first()
        val skill = skills.find { it.name == skillName } ?: return
        val newLevel = when (skill.proficiency) {
            ProficiencyLevel.NONE -> ProficiencyLevel.PROFICIENT
            ProficiencyLevel.PROFICIENT -> ProficiencyLevel.EXPERTISE
            ProficiencyLevel.EXPERTISE -> ProficiencyLevel.NONE
        }
        detailDao.updateSkill(skill.copy(proficiency = newLevel))
    }

    suspend fun updateSkillExtraBonus(characterId: Long, skillName: String, bonus: Int) {
        val skills = detailDao.getSkillsFlow(characterId).first()
        val skill = skills.find { it.name == skillName } ?: return
        detailDao.updateSkill(skill.copy(extraBonus = bonus))
    }


    suspend fun updateSpellSlotMax(characterId: Long, level: SpellLevel, newMax: Int) {
        val current = detailDao.getSpellSlot(characterId, level)
            ?: SpellSlotEntity(characterId, level, 0, 0)
        val safeMax = newMax.coerceAtLeast(0)
        val used = current.used.coerceIn(0, safeMax)
        detailDao.insertSpellSlot(current.copy(max = safeMax, used = used))
    }

    suspend fun useSpellSlot(characterId: Long, level: SpellLevel) {
        val current = detailDao.getSpellSlot(characterId, level) ?: return
        if (current.used < current.max) {
            detailDao.insertSpellSlot(current.copy(used = current.used + 1))
        }
    }

    suspend fun restoreSpellSlot(characterId: Long, level: SpellLevel) {
        val current = detailDao.getSpellSlot(characterId, level) ?: return
        if (current.used > 0) {
            detailDao.insertSpellSlot(current.copy(used = current.used - 1))
        }
    }

    suspend fun insertFeature(characterId: Long, feature: Feature) {
        detailDao.insertFeature(feature.toEntity(characterId))
    }
    suspend fun deleteFeature(featureId: Long) {
        detailDao.deleteFeature(featureId)
    }
    suspend fun saveFeatures(characterId: Long, features: List<Feature>) {
        detailDao.clearFeatures(characterId)
        detailDao.insertFeatures(features.mapIndexed { index, feature ->
            feature.toEntity(characterId).copy(sortOrder = index)
        })
    }


    suspend fun longRest(characterId: Long) {
        db.withTransaction {
            val entity = characterDao.getCharacterOnce(characterId) ?: return@withTransaction
            val restored = entity.toDomain().copy(
                currentHp = entity.maxHp.coerceAtLeast(1),
                tempHp = 0,
                currentState = CharState.HEALTHY,
                deathSavesSuccesses = 0,
                deathSavesFailures = 0,
                currentCountDice = entity.maxCountDice
            )
            characterDao.insertOrUpdate(restored.toEntity())

            val slots = detailDao.getSpellSlotsFlow(characterId).first()
            slots.forEach { slot ->
                detailDao.insertSpellSlot(slot.copy(used = 0))
            }
        }
    }
}


fun CharacterEntity.toDomain() = CharacterAttributes(
    id = id, nickname = nickname, characterClass = characterClass, level = level,
    exp = exp, strength = strength, dexterity = dexterity, constitution = constitution,
    intelligence = intelligence, wisdom = wisdom, charisma = charisma,
    currentHp = currentHp, maxHp = maxHp,
    tempHp = tempHp, armorClass = armorClass,
    race = race, initiative = initiative, speed = speed,
    inspiration = inspiration, spellcastingAbility = spellcastingAbility,
    currentState = currentState,
    deathSavesSuccesses = deathSavesSuccesses, deathSavesFailures = deathSavesFailures,
    currentCountDice = currentCountDice, avatarUri = avatarUri, alignment = alignment,
    backstory = backstory, ideals = ideals, bonds = bonds, flaws = flaws, notes = notes,
    proficiencies = proficiencies,
    proficientSaves = proficientSaves, saveExtraBonuses = saveExtraBonuses,
    sortOrder = sortOrder, copper = copper, silver = silver, electrum = electrum, gold = gold,
    platinum = platinum,
)

fun CharacterAttributes.toEntity() = CharacterEntity(
    id = id, nickname = nickname, characterClass = characterClass, level = level,
    exp = exp, strength = strength, dexterity = dexterity, constitution = constitution,
    intelligence = intelligence, wisdom = wisdom, charisma = charisma,
    currentHp = currentHp, maxHp = maxHp,
    tempHp = tempHp, armorClass = armorClass,
    race = race, initiative = initiative, speed = speed,
    inspiration = inspiration, spellcastingAbility = spellcastingAbility,
    currentState = currentState,
    deathSavesSuccesses = deathSavesSuccesses, deathSavesFailures = deathSavesFailures,
    currentCountDice = currentCountDice, maxCountDice = maxCountDice,
    avatarUri = avatarUri, alignment = alignment, backstory = backstory,
    ideals = ideals, bonds = bonds, flaws = flaws, notes = notes,
    proficiencies = proficiencies,
    proficientSaves = proficientSaves, saveExtraBonuses = saveExtraBonuses,
    sortOrder = sortOrder, copper = copper, silver = silver, electrum = electrum,
    gold = gold, platinum = platinum,
)

fun Item.toEntity(charId: Long, sortOrder: Int = 0) = InventoryEntity(
    id = id, characterId = charId, name = name, weight = weight, count = count, itemType = itemType,
    damage = (this as? Weapon)?.damage, damageType = (this as? Weapon)?.damageType,
    armorClass = (this as? Armor)?.armorClass, armorType = (this as? Armor)?.armorType,
    effect = (this as? Consumable)?.effect, description = (this as? SimpleItem)?.description,
    sortOrder = sortOrder
)

fun InventoryEntity.toDomain(): Item {
    return when (itemType) {
        Type.WEAPONS -> Weapon(id, name, weight, count, itemType, damage ?: "", damageType ?: "")
        Type.ARMORS -> Armor(id, name, weight, count, itemType, armorClass ?: 10, armorType ?: "")
        Type.CONSUMABLES -> Consumable(id, name, weight, count, itemType, effect ?: "")
        else -> SimpleItem(id, name, weight, count, itemType, description ?: "")
    }
}

fun Skill.toEntity(charId: Long) = SkillEntity(id = UUID.randomUUID().mostSignificantBits, characterId = charId, name = name, stat = stat, proficiency = proficiency, extraBonus = extraBonus)
fun SkillEntity.toDomain() = Skill(name, stat, proficiency, extraBonus)

fun Attack.toEntity(charId: Long, sortOrder: Int = 0) = AttackEntity(
    id, charId, name, attackBonus, damage, damageType, sortOrder
)

fun AttackEntity.toDomain() = Attack(id, name, attackBonus, damage, damageType)

fun Spell.toEntity(charId: Long) = SpellEntity(id, charId, name, level, description, isPrepared, school, castTime, range, components, duration)
fun SpellEntity.toDomain() = Spell(id, name, level, description, isPrepared, school, castTime, range, components, duration)

fun Feature.toEntity(charId: Long) = FeatureEntity(
    id = id,
    characterId = charId,
    name = name,
    description = description,
    sortOrder = 0
)

fun FeatureEntity.toDomain() = Feature(id, name, description)