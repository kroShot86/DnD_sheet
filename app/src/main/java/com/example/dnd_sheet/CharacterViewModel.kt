package com.example.dnd_sheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_sheet.Models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val repository: CharacterRepository
) : ViewModel() {

    val charactersState: StateFlow<List<CharacterAttributes>> = repository.getCharactersFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    private fun saveCharacter(character: CharacterAttributes) {
        viewModelScope.launch {
            repository.saveCharacter(character)
        }
    }


    fun getCharacter(id: Long): CharacterAttributes? {
        return charactersState.value.find { it.id == id }
    }

    fun addCharacter() {
        val nextOrder = (charactersState.value.maxOfOrNull { it.sortOrder } ?: -1) + 1
        saveCharacter(CharacterAttributes(sortOrder = nextOrder))
    }

    fun removeCharacter(id: Long) {
        val char = getCharacter(id) ?: return
        viewModelScope.launch {
            repository.deleteCharacter(char)
        }
    }

    fun updateCharacter(id: Long, newCharacter: CharacterAttributes) {
        saveCharacter(newCharacter)
    }

    fun moveCharacter(fromIndex: Int, toIndex: Int) {
        val list = charactersState.value.toMutableList()
        if (fromIndex !in list.indices || toIndex !in list.indices) return
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)

        val reordered = list.mapIndexed { index, c -> c.copy(sortOrder = index) }

        viewModelScope.launch {
            repository.updateMany(reordered)
        }
    }

    fun takeDamage(id: Long, amount: Int) {
        val character = getCharacter(id) ?: return
        val newHp = (character.currentHp - amount).coerceAtLeast(0)
        val newState = when {
            newHp > 0 -> character.currentState
            (character.currentState == CharState.HEALTHY) && (newHp == 0) -> CharState.UNCONSCIOUS
            else -> CharState.DEAD
        }
        updateCharacter(id, character.copy(currentHp = newHp, currentState = newState))
    }

    fun heal(id: Long, amount: Int) {
        val character = getCharacter(id) ?: return
        if (character.currentState == CharState.DEAD) return
        val newHp = (character.currentHp + amount).coerceAtMost(character.maxHp)
        updateCharacter(id, character.copy(currentHp = newHp, currentState = CharState.HEALTHY, deathSavesSuccesses = 0, deathSavesFailures = 0))
    }

    fun updateDeathSave(characterId: Long, isSuccess: Boolean, delta: Int) {
        val character = getCharacter(characterId) ?: return
        var newSuccesses = character.deathSavesSuccesses
        var newFailures = character.deathSavesFailures
        if (isSuccess) {
            newSuccesses = (newSuccesses + delta).coerceIn(0, 3)
        } else {
            newFailures = (newFailures + delta).coerceIn(0, 3)
        }
        updateCharacter(characterId, character.copy(deathSavesSuccesses = newSuccesses, deathSavesFailures = newFailures))
    }

    fun updateExp(id: Long, newExp: Int) {
        val character = getCharacter(id) ?: return
        val newLevel = when (newExp) {
            in 0..299 -> 1;
            in 300..899 -> 2;
            in 900..2699 -> 3;
            in 2700..6499 -> 4
            in 6500..13999 -> 5;
            in 14000..22999 -> 6;
            in 23000..33999 -> 7
            in 34000..47999 -> 8;
            in 48000..63999 -> 9;
            in 64000..84999 -> 10
            in 85000..99999 -> 11;
            in 100000..119999 -> 12;
            in 120000..139999 -> 13;
            in 140000..164999 -> 14;
            in 165000..194999 -> 15;
            in 195000..224999 -> 16;
            in 225000..264999 -> 17;
            in 265000..304999 -> 18;
            in 305000..354999 -> 19;
            else -> 20
        }
        updateCharacter(id, character.copy(exp = newExp, level = newLevel))
    }

    fun updateClass(id: Long, newClass: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(characterClass = newClass))
    }

    fun updateNickname(id: Long, newNickname: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(nickname = newNickname))
    }

    fun updateStat(id: Long, attributeName: String, value: Int) {
        val character = getCharacter(id) ?: return
        val newCharacter = when (attributeName) {
            "СИЛ" -> character.copy(strength = value)
            "ЛВК" -> character.copy(dexterity = value)
            "ТЕЛ" -> character.copy(constitution = value)
            "ИНТ" -> character.copy(intelligence = value)
            "МДР" -> character.copy(wisdom = value)
            "ХАР" -> character.copy(charisma = value)
            else -> character
        }
        updateCharacter(id, newCharacter)
    }

    fun updateAvatar(id: Long, newUri: String?) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(avatarUri = newUri))
    }

    fun reset(id: Long) {
        val character = getCharacter(id) ?: return

        val resetSlots = character.spellSlots.mapValues { it.value.copy(used = 0) }

        val newCharacter = character.copy(
            currentHp = character.maxHp,
            currentState = CharState.HEALTHY,
            deathSavesSuccesses = 0,
            deathSavesFailures = 0,
            currentCountDice = character.maxCountDice,
            spellSlots = resetSlots
        )

        updateCharacter(id, newCharacter)
    }

    fun updateMaxHp(id: Long, newMaxHp: Int) {
        val character = getCharacter(id) ?: return
        if (newMaxHp > 0) updateCharacter(id, character.copy(maxHp = newMaxHp))
    }

    fun updateHitDice(characterId: Long, delta: Int) {
        val character = getCharacter(characterId) ?: return
        val newCurrentCountDice = (character.currentCountDice - delta).coerceIn(0, character.level)
        updateCharacter(characterId, character.copy(currentCountDice = newCurrentCountDice))
    }

    // Атаки
    fun addAttack(characterId: Long, attack: Attack) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(attacks = character.attacks + attack))
    }
    fun updateAttack(characterId: Long, attack: Attack) {
        val character = getCharacter(characterId) ?: return
        val newAttacks = character.attacks.map { if (it.id == attack.id) attack else it }
        updateCharacter(characterId, character.copy(attacks = newAttacks))
    }
    fun removeAttack(characterId: Long, attackId: Long) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(attacks = character.attacks.filterNot { it.id == attackId }))
    }

    // Инвентарь
    fun addItem(id: Long, item: Item) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(inventory = character.inventory + item))
    }
    fun removeItem(id: Long, itemId: Long) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(inventory = character.inventory.filterNot { it.id == itemId }))
    }
    fun changeItemCount(characterId: Long, itemId: Long, delta: Int) {
        val character = getCharacter(characterId) ?: return
        val updatedInventory = character.inventory.map { item ->
            if (item.id == itemId) {
                val newCount = (item.count + delta).coerceAtLeast(0)
                when (item) {
                    is Weapon -> item.copy(count = newCount)
                    is Armor -> item.copy(count = newCount)
                    is Consumable -> item.copy(count = newCount)
                    is SimpleItem -> item.copy(count = newCount)
                }
            } else item
        }
        updateCharacter(characterId, character.copy(inventory = updatedInventory))
    }
    fun updateItem(characterId: Long, updatedItem: Item) {
        val character = getCharacter(characterId) ?: return
        val newInventory = character.inventory.map { if (it.id == updatedItem.id) updatedItem else it }
        updateCharacter(characterId, character.copy(inventory = newInventory))
    }
    fun moveItem(characterId: Long, fromIndex: Int, toIndex: Int) {
        val character = getCharacter(characterId) ?: return
        val inventory = character.inventory.toMutableList()
        if (fromIndex in inventory.indices && toIndex in inventory.indices) {
            val item = inventory.removeAt(fromIndex)
            inventory.add(toIndex, item)
            updateCharacter(characterId, character.copy(inventory = inventory))
        }
    }

    // Навыки
    fun toggleSkill(characterId: Long, skillName: String) {
        val character = getCharacter(characterId) ?: return
        val updatedSkills = character.skills.map { skill ->
            if (skill.name == skillName) {
                val newLevel = when (skill.proficiency) {
                    ProficiencyLevel.NONE -> ProficiencyLevel.PROFICIENT
                    ProficiencyLevel.PROFICIENT -> ProficiencyLevel.EXPERTISE
                    ProficiencyLevel.EXPERTISE -> ProficiencyLevel.NONE
                }
                skill.copy(proficiency = newLevel)
            } else skill
        }.sortedBy { it.name }
        updateCharacter(characterId, character.copy(skills = updatedSkills))
    }
    fun updateSkillExtraBonus(characterId: Long, skillName: String, bonus: Int) {
        val character = getCharacter(characterId) ?: return
        val updatedSkills = character.skills.map {
            if (it.name == skillName) it.copy(extraBonus = bonus) else it
        }.sortedBy { it.name }
        updateCharacter(characterId, character.copy(skills = updatedSkills))
    }
    fun toggleSave(characterId: Long, stat: StatType) {
        val character = getCharacter(characterId) ?: return
        val currentSaves = character.proficientSaves.toMutableList()
        if (currentSaves.contains(stat)) currentSaves.remove(stat) else currentSaves.add(stat)
        updateCharacter(characterId, character.copy(proficientSaves = currentSaves))
    }
    fun updateSaveExtraBonus(characterId: Long, stat: StatType, bonus: Int) {
        val character = getCharacter(characterId) ?: return
        val newBonuses = character.saveExtraBonuses.toMutableMap()
        newBonuses[stat] = bonus
        updateCharacter(characterId, character.copy(saveExtraBonuses = newBonuses))
    }

    // История
    fun updateAlignment(id: Long, value: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(alignment = value))
    }
    fun updateBackstory(id: Long, value: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(backstory = value))
    }
    fun updateIdeals(id: Long, value: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(ideals = value))
    }
    fun updateBonds(id: Long, value: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(bonds = value))
    }
    fun updateFlaws(id: Long, value: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(flaws = value))
    }
    fun updateNotes(id: Long, value: String) {
        val character = getCharacter(id) ?: return
        updateCharacter(id, character.copy(notes = value))
    }

    // Магия
    fun addSpell(characterId: Long, spell: Spell) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(spells = character.spells + spell))
    }
    fun updateSpell(characterId: Long, updatedSpell: Spell) {
        val character = getCharacter(characterId) ?: return
        val newSpells = character.spells.map { if (it.id == updatedSpell.id) updatedSpell else it }
        updateCharacter(characterId, character.copy(spells = newSpells))
    }
    fun removeSpell(characterId: Long, spellId: Long) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(spells = character.spells.filterNot { it.id == spellId }))
    }
    fun toggleSpellPrepared(characterId: Long, spellId: Long) {
        val character = getCharacter(characterId) ?: return
        val newSpells = character.spells.map {
            if (it.id == spellId) it.copy(isPrepared = !it.isPrepared) else it
        }
        updateCharacter(characterId, character.copy(spells = newSpells))
    }
    fun updateSpellSlot(characterId: Long, level: SpellLevel, newMax: Int? = null, newUsed: Int? = null) {
        val character = getCharacter(characterId) ?: return
        val currentSlots = character.spellSlots.toMutableMap()
        val current = currentSlots[level] ?: SpellSlots()
        currentSlots[level] = current.copy(max = newMax ?: current.max, used = newUsed ?: current.used)
        updateCharacter(characterId, character.copy(spellSlots = currentSlots))
    }


    // Умения
    fun updateProficiencies(characterId: Long, text: String) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(proficiencies = text))
    }
    fun addFeature(characterId: Long, feature: Feature) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(features = character.features + feature))
    }
    fun updateFeature(characterId: Long, feature: Feature) {
        val character = getCharacter(characterId) ?: return
        val newFeatures = character.features.map { if (it.id == feature.id) feature else it }
        updateCharacter(characterId, character.copy(features = newFeatures))
    }
    fun removeFeature(characterId: Long, featureId: Long) {
        val character = getCharacter(characterId) ?: return
        updateCharacter(characterId, character.copy(features = character.features.filterNot { it.id == featureId }))
    }
    fun moveFeature(characterId: Long, fromIndex: Int, toIndex: Int) {
        val character = getCharacter(characterId) ?: return
        val features = character.features.toMutableList()
        if (fromIndex in features.indices && toIndex in features.indices) {
            val feature = features.removeAt(fromIndex)
            features.add(toIndex, feature)
            updateCharacter(characterId, character.copy(features = features))
        }
    }
}