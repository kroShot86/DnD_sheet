package com.example.dnd_sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.example.dnd_sheet.Models.SpellSlots
import com.example.dnd_sheet.Models.Type
import com.example.dnd_sheet.Screens.*
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import com.example.dnd_sheet.Ktor.ItemSearchViewModel
import com.example.dnd_sheet.Ktor.TestModeManager
import kotlinx.coroutines.delay

@Serializable data object MainScreenRoute : NavKey
@Serializable data class CharacterScreenRoute(val characterId: Long) : NavKey
@Serializable data class InventoryScreenRoute(val characterId: Long) : NavKey
@Serializable data class SkillsScreenRoute(val characterId: Long) : NavKey
@Serializable data class HistoryScreenRoute(val characterId: Long) : NavKey
@Serializable data class MagikScreenRoute(val characterId: Long) : NavKey
@Serializable data class FeaturesScreenRoute(val characterId: Long) : NavKey

@Composable
fun AppNavigation(
    characterViewModel: CharacterViewModel,
    itemViewModel: ItemSearchViewModel,
    spellViewModel: SpellSearchViewModel,
    testModeManager: TestModeManager,
    modifier: Modifier
) {
    val backStack = rememberNavBackStack(MainScreenRoute)
    val characters by characterViewModel.charactersState.collectAsState()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {

            entry<MainScreenRoute> {
                MainScreen(
                    characters = characters,
                    onAddCharacter = { characterViewModel.addCharacter() },
                    onCharacterClick = { id -> backStack.add(CharacterScreenRoute(id)) },
                    onRemoveCharacter = { id -> characterViewModel.removeCharacter(id) },
                    onMoveCharacter = { from, to -> characterViewModel.moveCharacter(from, to) },
                    testModeManager = testModeManager
                )
            }

            entry<CharacterScreenRoute> { route ->
                val characterFlow = characterViewModel.repository.getFullCharacterFlow(route.characterId)
                val character by characterFlow.collectAsState(initial = null)

                if (character != null) {
                    CharacterScreen(
                        character = character!!,
                        allCharacters = characters,
                        takeDamage = { characterViewModel.takeDamage(route.characterId, it) },
                        heal = { characterViewModel.heal(route.characterId, it) },
                        updateDeathSave = { isSuccess, delta -> characterViewModel.updateDeathSave(route.characterId, isSuccess, delta) },
                        updateExp = { newExp -> characterViewModel.updateExp(route.characterId, newExp) },
                        updateClass = { newClass -> characterViewModel.updateClass(route.characterId, newClass) },
                        updateNickname = { newNickname -> characterViewModel.updateNickname(route.characterId, newNickname) },
                        updateAvatar = { uri -> characterViewModel.updateAvatar(route.characterId, uri) },
                        reset = { characterViewModel.reset(route.characterId) },
                        updateMaxHp = { newMaxHp -> characterViewModel.updateMaxHp(route.characterId, newMaxHp) },
                        updateHitDice = { delta -> characterViewModel.updateHitDice(route.characterId, delta) },
                        onAddAttack = { attack -> characterViewModel.addAttack(route.characterId, attack) },
                        onUpdateAttack = { attack -> characterViewModel.updateAttack(route.characterId, attack) },
                        onRemoveAttack = { attackId -> characterViewModel.removeAttack(attackId) },
                        toInventory = { id -> backStack.add(InventoryScreenRoute(id)) },
                        toSkills = { id -> backStack.add(SkillsScreenRoute(id)) },
                        toHistory = { id -> backStack.add(HistoryScreenRoute(id)) },
                        toMagik = { id -> backStack.add(MagikScreenRoute(id)) },
                        toFeatures = { id -> backStack.add((FeaturesScreenRoute(id))) },
                        toBack = { backStack.removeLastOrNull() },
                        modifier = modifier
                    )
                } else {
                    CharacterNotFound(onBack = { backStack.removeLastOrNull() })
                }
            }

            entry<InventoryScreenRoute> { route ->
                val characterFlow = characterViewModel.repository.getFullCharacterFlow(route.characterId)
                val character by characterFlow.collectAsState(initial = null)

                if (character != null) {
                    var selectedFilter by rememberSaveable { mutableStateOf(Type.ALL) }
                    var searchQuery by rememberSaveable { mutableStateOf("") }
                    var sortBy by rememberSaveable { mutableStateOf("name") }
                    var debouncedQuery by remember { mutableStateOf("") }

                    LaunchedEffect(searchQuery) {
                        delay(300)
                        debouncedQuery = searchQuery
                    }

                    val inventoryFlow = characterViewModel.getFilteredInventoryFlow(
                        route.characterId, selectedFilter, debouncedQuery, sortBy
                    )
                    val inventory by inventoryFlow.collectAsState(initial = emptyList())

                    InventoryScreen(
                        character = character!!,
                        itemSearchViewModel = itemViewModel,
                        inventory = inventory,
                        selectedFilter = selectedFilter,
                        searchQuery = searchQuery,
                        sortBy = sortBy,
                        onFilterChange = { selectedFilter = it },
                        onSearchChange = { searchQuery = it },
                        onSortChange = { sortBy = it },
                        addItem = { item -> characterViewModel.addItem(route.characterId, item) },
                        updateItem = { item -> characterViewModel.updateItem(route.characterId, item) },
                        removeItem = { itemId -> characterViewModel.removeItem(itemId) },
                        changeCount = { itemId, delta -> characterViewModel.changeItemCount(route.characterId, itemId, delta) },
                        onMoveItem = { from, to -> characterViewModel.moveInventoryItem(route.characterId, from, to, selectedFilter) },
                        toBack = { backStack.removeLastOrNull() }
                    )
                } else {
                    CharacterNotFound(onBack = { backStack.removeLastOrNull() })
                }
            }

            entry <SkillsScreenRoute> { route ->
                val characterFlow = characterViewModel.repository.getFullCharacterFlow(route.characterId)
                val character by characterFlow.collectAsState(initial = null)

                if (character != null){
                    SkillsScreen(
                        character = character!!,
                        onToggleSkill = {skillName -> characterViewModel.toggleSkill(route.characterId, skillName)},
                        onToggleSave = { statName -> characterViewModel.toggleSave(route.characterId, statName) },
                        onUpdateSkillBonus = { skillName, bonus -> characterViewModel.updateSkillExtraBonus(route.characterId, skillName, bonus) },
                        onUpdateSaveBonus = { stat, bonus -> characterViewModel.updateSaveExtraBonus(route.characterId, stat, bonus) },
                        onUpdateStat = { stat, value -> characterViewModel.updateStat(route.characterId, stat, value) },
                        toBack = { backStack.removeLastOrNull() }
                    )
                } else {
                    CharacterNotFound(onBack = { backStack.removeLastOrNull() })
                }
            }

            entry <HistoryScreenRoute> { route ->
                val characterFlow = characterViewModel.repository.getFullCharacterFlow(route.characterId)
                val character by characterFlow.collectAsState(initial = null)

                if (character != null){
                    HistoryScreen(
                        character = character!!,
                        onUpdateAlignment = { alignment -> characterViewModel.updateAlignment(route.characterId, alignment) },
                        onUpdateBackstory = { backstory -> characterViewModel.updateBackstory(route.characterId, backstory) },
                        onUpdateIdeals = { ideals -> characterViewModel.updateIdeals(route.characterId, ideals) },
                        onUpdateBonds = { bonds -> characterViewModel.updateBonds(route.characterId, bonds) },
                        onUpdateFlaws = { flaws -> characterViewModel.updateFlaws(route.characterId, flaws) },
                        onUpdateNotes = { notes -> characterViewModel.updateNotes(route.characterId, notes) },
                        toBack = { backStack.removeLastOrNull() },
                    )
                } else {
                    CharacterNotFound(onBack = { backStack.removeLastOrNull() })
                }
            }

            entry<MagikScreenRoute> { route ->
                val characterFlow = characterViewModel.repository.getFullCharacterFlow(route.characterId)
                val character by characterFlow.collectAsState(initial = null)

                if (character != null) {
                    val spellUiState by spellViewModel.uiState.collectAsState()

                    MagikScreen(
                        character = character!!,
                        spellUiState = spellUiState,
                        onSpellQueryChange = { query -> spellViewModel.onQueryChange(query) },
                        onSpellRefresh = { spellViewModel.refresh() },
                        onSilentRefresh = { spellViewModel.silentRefresh() },
                        onAddSpell = { spell -> characterViewModel.addSpell(route.characterId, spell) },
                        onUpdateSpell = { spell -> characterViewModel.updateSpell(route.characterId, spell) },
                        onRemoveSpell = { spellId -> characterViewModel.removeSpell(spellId) },
                        onTogglePrepared = { spellId -> characterViewModel.toggleSpellPrepared(route.characterId, spellId) },
                        onUpdateSlot = { level, max -> characterViewModel.updateSpellSlotMax(route.characterId, level, max) },
                        onUseSlot = { level -> characterViewModel.useSpellSlot(route.characterId, level) },
                        onRestoreSlot = { level -> characterViewModel.restoreSpellSlot(route.characterId, level) },
                        reset = { characterViewModel.reset(route.characterId) },
                        toBack = { backStack.removeLastOrNull() }
                    )
                } else {
                    CharacterNotFound(onBack = { backStack.removeLastOrNull() })
                }
            }

            entry <FeaturesScreenRoute> { route ->
                val characterFlow = characterViewModel.repository.getFullCharacterFlow(route.characterId)
                val character by characterFlow.collectAsState(initial = null)

                if (character != null){
                    FeaturesScreen(
                        character = character!!,
                        onUpdateProficiencies = { text -> characterViewModel.updateProficiencies(route.characterId, text) },
                        onAddFeature = { feature -> characterViewModel.addFeature(route.characterId, feature) },
                        onUpdateFeature = { feature -> characterViewModel.updateFeature(route.characterId, feature) },
                        onRemoveFeature = { featureId -> characterViewModel.removeFeature(featureId) },
                        onMoveFeature = { from, to -> characterViewModel.moveFeature(route.characterId, from, to) },
                        toBack = { backStack.removeLastOrNull() },
                    )
                } else {
                    CharacterNotFound(onBack = { backStack.removeLastOrNull() })
                }
            }
        }
    )
}