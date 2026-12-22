package com.example.dnd_sheet.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dnd_sheet.*
import com.example.dnd_sheet.Models.CharacterAttributes
import com.example.dnd_sheet.Models.Spell
import com.example.dnd_sheet.Models.SpellLevel
import com.example.dnd_sheet.Models.SpellSlots
import com.example.dnd_sheet.Models.StatType
import com.example.dnd_sheet.ui.theme.DnD_sheetTheme
import com.example.dnd_sheet.R

@Composable
fun MagikScreen(
    character: CharacterAttributes,
    spellUiState: SpellUiState,
    onSpellQueryChange: (String) -> Unit,
    onAddSpell: (Spell) -> Unit,
    onUpdateSpell: (Spell) -> Unit,
    onRemoveSpell: (Long) -> Unit,
    onTogglePrepared: (Long) -> Unit,
    onUpdateSlot: (SpellLevel, Int) -> Unit,
    onUseSlot: (SpellLevel) -> Unit,
    onRestoreSlot: (SpellLevel) -> Unit,
    onUpdateSpellcastingAbility: (StatType) -> Unit,
    toBack: () -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var spellToEditId by rememberSaveable { mutableStateOf<Long?>(null) }
    var spellToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var slotToEdit by rememberSaveable { mutableStateOf<SpellLevel?>(null) }

    val spellsByLevel = character.spells.groupBy { it.level }
    val spellToEdit = spellToEditId?.let { id -> character.spells.find { it.id == id } }
    val spellToDelete = spellToDeleteId?.let { id -> character.spells.find { it.id == id } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
    ) {
        Image(
            painter = painterResource(R.drawable.back_magik_screen),
            contentDescription = "Магический лес",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A192F).copy(alpha = 0.7f),
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 45.dp, end = 16.dp, bottom = 50.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = toBack,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, TextCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = TextCyan,
                            containerColor = Color.Black.copy(alpha = 0.3f)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Назад", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "✨ Магия",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextCyan,
                            style = TextStyle(shadow = Shadow(Color(0xFF00E5FF), Offset(0f, 0f), 12f))
                        )
                        Text(
                            text = "Уровень заклинателя: ${character.level}",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xCC0A192F)),
                    border = BorderStroke(1.dp, TextCyan.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        var abilityExpanded by remember { mutableStateOf(false) }

                        fun abilityName(stat: StatType): String = when (stat) {
                            StatType.STR -> "Сил"
                            StatType.DEX -> "Лов"
                            StatType.CON -> "Тел"
                            StatType.INT -> "Инт"
                            StatType.WIS -> "Мдр"
                            StatType.CHA -> "Хар"
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box {
                                OutlinedButton(
                                    onClick = { abilityExpanded = true },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, TextCyan.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = TextCyan,
                                        containerColor = Color.Black.copy(alpha = 0.3f)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.fillMaxWidth().height(44.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = abilityName(character.spellcastingAbility),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextCyan
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("▼", fontSize = 10.sp, color = TextCyan.copy(alpha = 0.7f))
                                    }
                                }

                                DropdownMenu(
                                    expanded = abilityExpanded,
                                    onDismissRequest = { abilityExpanded = false },
                                    modifier = Modifier.background(Color(0xFF101820))
                                ) {
                                    StatType.entries.forEach { stat ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = abilityName(stat),
                                                    color = if (character.spellcastingAbility == stat) TextCyan else Color.White
                                                )
                                            },
                                            onClick = {
                                                onUpdateSpellcastingAbility(stat)
                                                abilityExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "БАЗОВАЯ\nХАРАКТЕРИСТИКА",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.3f))
                                    .border(1.dp, TextCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${character.spellSaveDC}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "СЛОЖНОСТЬ СПАСЕНИЯ",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.3f))
                                    .border(1.dp, TextCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (character.spellAttackBonus >= 0) "+${character.spellAttackBonus}" else "${character.spellAttackBonus}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "БОНУС АТАКИ\nЗАКЛИНАНИЕМ",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp
                            )
                        }
                    }
                }
            }

            item {
                Text("🔮 Ячейки", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextCyan)
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().height(90.dp)
                ) {
                    items(SpellLevel.entries.filter { it != SpellLevel.CANTRIP }) { level ->
                        val slots = character.spellSlots[level] ?: SpellSlots(max = 0, used = 0)
                        SpellSlotCard(
                            level = level,
                            slots = slots,
                            onEdit = { slotToEdit = level },
                            onUse = { onUseSlot(level) },
                            onRestore = { onRestoreSlot(level) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📖 Заклинания", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextCyan)
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = TextCyan.copy(alpha = 0.2f), contentColor = TextCyan),
                        border = BorderStroke(1.dp, TextCyan),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("➕ Добавить", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            SpellLevel.entries.forEach { level ->
                val spells = spellsByLevel[level].orEmpty()
                if (spells.isNotEmpty() || level == SpellLevel.CANTRIP) {
                    item(key = level.name) {
                        Text(
                            text = level.displayName,
                            color = GoldAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(spells, key = { it.id }) { spell ->
                        SpellCard(
                            spell = spell,
                            onTogglePrepared = { onTogglePrepared(spell.id) },
                            onEdit = { spellToEditId = spell.id },
                            onDelete = { spellToDeleteId = spell.id }
                        )
                    }
                }
            }

            if (character.spells.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Заклинаний пока нет...", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        SpellDialog(
            spellToEdit = null,
            uiState = spellUiState,
            onQueryChange = onSpellQueryChange,
            onDismiss = { showAddDialog = false },
            onSave = { onAddSpell(it) }
        )
    }

    if (spellToEdit != null) {
        SpellDialog(
            spellToEdit = spellToEdit,
            uiState = spellUiState,
            onQueryChange = onSpellQueryChange,
            onDismiss = { spellToEditId = null },
            onSave = { onUpdateSpell(it); spellToEditId = null }
        )
    }

    if (spellToDelete != null) {
        AlertDialog(
            onDismissRequest = { spellToDeleteId = null },
            containerColor = Color(0xE6101520),
            title = { Text("Удалить заклинание?", color = Color.White) },
            text = { Text("Вы уверены, что хотите удалить «${spellToDelete.name}»?", color = Color.LightGray) },
            confirmButton = {
                Button(
                    onClick = { onRemoveSpell(spellToDelete.id); spellToDeleteId = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Удалить") }
            },
            dismissButton = {
                OutlinedButton(onClick = { spellToDeleteId = null }) { Text("Отмена", color = Color.LightGray) }
            }
        )
    }

    if (slotToEdit != null) {
        val currentLevel = slotToEdit!!
        val currentMax = character.spellSlots[currentLevel]?.max ?: 0
        SpellSlotDialog(
            currentMax = currentMax,
            onDismiss = { slotToEdit = null },
            onSave = {
                onUpdateSlot(currentLevel, it)
                slotToEdit = null
            }
        )
    }
}

@Composable
fun SpellSlotCard(
    level: SpellLevel,
    slots: SpellSlots,
    onEdit: () -> Unit,
    onUse: () -> Unit,
    onRestore: () -> Unit
) {
    val totalDisplayed = slots.max.coerceAtMost(5)
    val available = (slots.max - slots.used).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .width(70.dp)
            .fillMaxHeight()
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .border(1.dp, TextCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .clickable { onEdit() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = level.displayName.replace(" уровень", " ур."),
                color = TextCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(totalDisplayed) { index ->
                    val isAvailable = index < available
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isAvailable) TextCyan else Color.Transparent)
                            .border(1.dp, TextCyan, CircleShape)
                            .clickable {
                                if (isAvailable) {
                                    if (slots.used < slots.max) onUse()
                                } else {
                                    if (slots.used > 0) onRestore()
                                }
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${slots.max - slots.used}/${slots.max}",
                color = GoldAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SpellCard(
    spell: Spell,
    onTogglePrepared: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0A192F)),
        border = BorderStroke(
            width = 1.dp,
            color = if (spell.isPrepared) TextCyan else Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(2.dp, if (spell.isPrepared) TextCyan else Color.Gray, CircleShape)
                        .background(if (spell.isPrepared) TextCyan else Color.Transparent, CircleShape)
                        .clickable { onTogglePrepared() }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spell.name,
                        color = if (spell.isPrepared) TextCyan else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val schoolText = if (spell.school.isNotBlank()) " • ${spell.school}" else ""
                    Text(
                        text = "${spell.level.displayName}$schoolText",
                        color = GoldAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                    Text("✎", fontSize = 14.sp, color = GoldGlow)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Text("✕", fontSize = 14.sp, color = DangerRed)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpellStat(icon = "⏱", value = spell.castTime, modifier = Modifier.weight(1f), iconColor = GoldGlow, textColor = Color.White)
                SpellStat(icon = "🎯", value = spell.range, modifier = Modifier.weight(1f), iconColor = TextCyan, textColor = Color.White)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpellStat(icon = "🧪", value = spell.components, modifier = Modifier.weight(1f), iconColor = Color.LightGray, textColor = Color.White)
                SpellStat(icon = "⏳", value = spell.duration, modifier = Modifier.weight(1f), iconColor = GoldAccent, textColor = Color.White)
            }

            if (spell.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = spell.description,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isExpanded) "Скрыть ▲" else "Читать далее ▼",
                    color = TextCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 2.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SpellStat(
    icon: String,
    value: String,
    modifier: Modifier = Modifier,
    iconColor: Color = Color.White,
    textColor: Color = Color.White
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            icon,
            fontSize = 12.sp,
            color = iconColor,
            modifier = Modifier.padding(end = 4.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
        ) {
            Text(
                text = value.ifEmpty { "—" },
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Preview(showBackground = true, name = "Магия")
@Composable
fun PreviewMagikScreen() {
    DnD_sheetTheme {
        MagikScreen(
            character = CharacterAttributes(nickname = "Арагорн"),
            spellUiState = SpellUiState.Idle,
            onSpellQueryChange = {},
            onAddSpell = {},
            onUpdateSpell = {},
            onRemoveSpell = {},
            onTogglePrepared = {},
            onUpdateSlot = { _, _ -> },
            onUseSlot = {},
            onRestoreSlot = {},
            onUpdateSpellcastingAbility = {},
            toBack = {}
        )
    }
}