package com.example.dnd_sheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_sheet.Models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    val repository: CharacterRepository
) : ViewModel() {

    val charactersState: StateFlow<List<CharacterAttributes>> = repository.getCharactersFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getCharacter(id: Long): CharacterAttributes? {
        return charactersState.value.find { it.id == id }
    }

    private fun saveCharacter(character: CharacterAttributes) {
        viewModelScope.launch { repository.saveCharacter(character) }
    }

    fun addCharacter() {
        viewModelScope.launch { repository.addCharacterToEnd() }
    }

    fun removeCharacter(id: Long) {
        val char = getCharacter(id) ?: return
        viewModelScope.launch { repository.deleteCharacter(char) }
    }

    fun updateCharacter(id: Long, newCharacter: CharacterAttributes) {
        saveCharacter(newCharacter)
    }

    fun getFilteredInventoryFlow(characterId: Long, filter: Type?, search: String): Flow<List<Item>> {
        return repository.getFilteredInventoryFlow(characterId, filter, search)
    }

    fun moveCharacter(fromIndex: Int, toIndex: Int) {
        val list = charactersState.value.toMutableList()
        if (fromIndex in list.indices && toIndex in list.indices && fromIndex != toIndex) {
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            val reordered = list.mapIndexed { index, c -> c.copy(sortOrder = index) }
            viewModelScope.launch { repository.updateMany(reordered) }
        }
    }

    fun takeDamage(id: Long, amount: Int) {
        val character = getCharacter(id) ?: return
        val absorbed = minOf(character.tempHp, amount)
        val remaining = amount - absorbed
        val newTempHp = character.tempHp - absorbed
        val newHp = (character.currentHp - remaining).coerceAtLeast(0)
        val newState = when {
            newHp > 0 -> character.currentState
            (character.currentState == CharState.HEALTHY) && (newHp == 0) -> CharState.UNCONSCIOUS
            else -> CharState.DEAD
        }
        updateCharacter(id, character.copy(
            currentHp = newHp,
            tempHp = newTempHp,
            currentState = newState
        ))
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
        if (isSuccess) newSuccesses = (newSuccesses + delta).coerceIn(0, 3)
        else newFailures = (newFailures + delta).coerceIn(0, 3)
        updateCharacter(characterId, character.copy(deathSavesSuccesses = newSuccesses, deathSavesFailures = newFailures))
    }

    fun updateExp(id: Long, newExp: Int) {
        val character = getCharacter(id) ?: return
        val newLevel = when (newExp) {
            in 0..299 -> 1; in 300..899 -> 2; in 900..2699 -> 3; in 2700..6499 -> 4
            in 6500..13999 -> 5; in 14000..22999 -> 6; in 23000..33999 -> 7
            in 34000..47999 -> 8; in 48000..63999 -> 9; in 64000..84999 -> 10
            in 85000..99999 -> 11; in 100000..119999 -> 12; in 120000..139999 -> 13
            in 140000..164999 -> 14; in 165000..194999 -> 15; in 195000..224999 -> 16
            in 225000..264999 -> 17; in 265000..304999 -> 18; in 305000..354999 -> 19
            else -> 20
        }
        updateCharacter(id, character.copy(exp = newExp, level = newLevel))
    }

    fun updateClass(id: Long, newClass: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(characterClass = newClass)) }
    fun updateNickname(id: Long, newNickname: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(nickname = newNickname)) }
    fun updateAvatar(id: Long, newUri: String?) = getCharacter(id)?.let { updateCharacter(id, it.copy(avatarUri = newUri)) }
    fun updateMaxHp(id: Long, newMaxHp: Int) { if (newMaxHp > 0) getCharacter(id)?.let { updateCharacter(id, it.copy(maxHp = newMaxHp)) } }
    fun updateHitDice(characterId: Long, delta: Int) = getCharacter(characterId)?.let {
        updateCharacter(characterId, it.copy(currentCountDice = (it.currentCountDice - delta).coerceIn(0, it.level)))
    }

    fun updateStat(id: Long, attributeName: String, value: Int) = getCharacter(id)?.let {
        val c = when (attributeName) {
            "СИЛ" -> it.copy(strength = value); "ЛВК" -> it.copy(dexterity = value)
            "ТЕЛ" -> it.copy(constitution = value); "ИНТ" -> it.copy(intelligence = value)
            "МДР" -> it.copy(wisdom = value); "ХАР" -> it.copy(charisma = value)
            else -> it
        }
        updateCharacter(id, c)
    }

    fun reset(id: Long) {
        viewModelScope.launch { repository.longRest(id) }
    }


    fun addItem(id: Long, item: Item) = viewModelScope.launch { repository.insertItem(id, item) }
    fun updateItem(id: Long, item: Item) = viewModelScope.launch { repository.updateItem(id, item) }
    fun removeItem(itemId: Long) = viewModelScope.launch { repository.deleteItem(itemId) }
    fun changeItemCount(characterId: Long, itemId: Long, delta: Int) = viewModelScope.launch { repository.updateItemCount(itemId, delta) }

    fun toggleSkill(characterId: Long, skillName: String) {
        viewModelScope.launch { repository.toggleSkill(characterId, skillName) }
    }
    fun updateSkillExtraBonus(characterId: Long, skillName: String, bonus: Int) {
        viewModelScope.launch { repository.updateSkillExtraBonus(characterId, skillName, bonus) }
    }

    fun addAttack(characterId: Long, attack: Attack) = viewModelScope.launch { repository.insertAttack(characterId, attack) }
    fun removeAttack(attackId: Long) = viewModelScope.launch { repository.deleteAttack(attackId) }
    fun updateAttack(characterId: Long, attack: Attack) = viewModelScope.launch { repository.insertAttack(characterId, attack) }

    fun addSpell(characterId: Long, spell: Spell) = viewModelScope.launch { repository.insertSpell(characterId, spell) }
    fun updateSpell(characterId: Long, spell: Spell) = viewModelScope.launch { repository.insertSpell(characterId, spell) }
    fun removeSpell(spellId: Long) = viewModelScope.launch { repository.deleteSpell(spellId) }
    fun toggleSpellPrepared(characterId: Long, spellId: Long) {
        viewModelScope.launch { repository.toggleSpellPrepared(characterId, spellId) }
    }

    fun updateSpellSlotMax(characterId: Long, level: SpellLevel, newMax: Int) {
        viewModelScope.launch { repository.updateSpellSlotMax(characterId, level, newMax) }
    }

    fun useSpellSlot(characterId: Long, level: SpellLevel) {
        viewModelScope.launch { repository.useSpellSlot(characterId, level) }
    }

    fun restoreSpellSlot(characterId: Long, level: SpellLevel) {
        viewModelScope.launch { repository.restoreSpellSlot(characterId, level) }
    }

    fun addFeature(characterId: Long, feature: Feature) = viewModelScope.launch { repository.insertFeature(characterId, feature) }
    fun updateFeature(characterId: Long, feature: Feature) = viewModelScope.launch { repository.insertFeature(characterId, feature) }
    fun removeFeature(featureId: Long) = viewModelScope.launch { repository.deleteFeature(featureId) }

    fun toggleSave(characterId: Long, stat: StatType) {
        viewModelScope.launch { repository.toggleSave(characterId, stat) }
    }

    fun updateSaveExtraBonus(characterId: Long, stat: StatType, bonus: Int) {
        viewModelScope.launch { repository.updateSaveExtraBonus(characterId, stat, bonus) }
    }

    fun updateAlignment(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(alignment = value)) }
    fun updateBackstory(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(backstory = value)) }
    fun updateIdeals(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(ideals = value)) }
    fun updateBonds(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(bonds = value)) }
    fun updateFlaws(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(flaws = value)) }
    fun updateNotes(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(notes = value)) }
    fun updateProficiencies(id: Long, value: String) = getCharacter(id)?.let { updateCharacter(id, it.copy(proficiencies = value)) }

    fun moveFeature(characterId: Long, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch { repository.moveFeature(characterId, fromIndex, toIndex) }
    }

    fun moveInventoryItem(characterId: Long, itemId: Long, direction: Int) {
        viewModelScope.launch { repository.moveInventoryItem(characterId, itemId, direction) }
    }

    fun updateArmorClass(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(armorClass = value.coerceAtLeast(0))) }

    fun updateTempHp(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(tempHp = value.coerceAtLeast(0))) }

    fun updateRace(id: Long, value: String) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(race = value)) }

    fun updateInitiative(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(initiative = value)) }

    fun updateSpeed(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(speed = value.coerceAtLeast(0))) }

    fun toggleInspiration(id: Long) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(inspiration = !it.inspiration)) }

    fun updateSpellcastingAbility(id: Long, stat: StatType) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(spellcastingAbility = stat)) }


    fun moveAttack(characterId: Long, attackId: Long, direction: Int) {
        viewModelScope.launch { repository.moveAttack(characterId, attackId, direction) }
    }

    fun updateCopper(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(copper = value.coerceAtLeast(0))) }
    fun updateSilver(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(silver = value.coerceAtLeast(0))) }
    fun updateElectrum(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(electrum = value.coerceAtLeast(0))) }
    fun updateGold(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(gold = value.coerceAtLeast(0))) }
    fun updatePlatinum(id: Long, value: Int) =
        getCharacter(id)?.let { updateCharacter(id, it.copy(platinum = value.coerceAtLeast(0))) }

}