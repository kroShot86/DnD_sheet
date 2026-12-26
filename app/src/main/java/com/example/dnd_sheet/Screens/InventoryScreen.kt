package com.example.dnd_sheet.Screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dnd_sheet.*
import com.example.dnd_sheet.Ktor.ItemSearchViewModel
import com.example.dnd_sheet.Models.*
import com.example.dnd_sheet.R
import com.example.dnd_sheet.ui.theme.DnD_sheetTheme

@Composable
fun InventoryScreen(
    character: CharacterAttributes,
    itemSearchViewModel: ItemSearchViewModel,
    inventory: List<Item>,
    selectedFilter: Type,
    searchQuery: String,
    onFilterChange: (Type) -> Unit,
    onSearchChange: (String) -> Unit,
    addItem: (Item) -> Unit,
    updateItem: (Item) -> Unit,
    removeItem: (Long) -> Unit,
    changeCount: (Long, Int) -> Unit,
    onMoveItem: (Long, Int) -> Unit,
    updateCopper: (Int) -> Unit,
    updateSilver: (Int) -> Unit,
    updateElectrum: (Int) -> Unit,
    updateGold: (Int) -> Unit,
    updatePlatinum: (Int) -> Unit,
    toBack: () -> Unit,
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var itemToEditId by rememberSaveable { mutableStateOf<Long?>(null) }
    var itemToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var itemToView by remember { mutableStateOf<Item?>(null) }

    val itemToEdit = itemToEditId?.let { id -> inventory.find { it.id == id } }
    val itemToDelete = itemToDeleteId?.let { id -> inventory.find { it.id == id } }

    val canReorder = searchQuery.isBlank()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var searchFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        Image(
            painter = painterResource(R.drawable.back_inventory_screen),
            contentDescription = "Инвентарь",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(colors = listOf(Color.Black.copy(alpha = 0.6f), Color.Black.copy(alpha = 0.85f)))
            )
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 30.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = toBack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldText.copy(alpha = 0.5f))
                    ) {
                        Text("↩️ Назад", color = GoldText)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(character.nickname.ifEmpty { "Безымянный" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Вес: ${formatWeight(character.totalWeight)} / ${character.strength * 15} фнт",
                            color = if (character.totalWeight <= character.strength * 15) GoldGlow else Color.Red,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            item {
                Text(
                    "🎒 Инвентарь",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterButton("⚔️", "Оружие", selectedFilter == Type.WEAPONS, Modifier.weight(1f)) { onFilterChange(Type.WEAPONS) }
                    FilterButton("🛡️", "Броня", selectedFilter == Type.ARMORS, Modifier.weight(1f)) { onFilterChange(Type.ARMORS) }
                    FilterButton("\uD83E\uDDEA", "Расходники", selectedFilter == Type.CONSUMABLES, Modifier.weight(1f)) { onFilterChange(Type.CONSUMABLES) }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterButton("✨", "Маг предметы", selectedFilter == Type.MAGIC_ITEMS, Modifier.weight(1f)) { onFilterChange(Type.MAGIC_ITEMS) }
                    FilterButton("\uD83D\uDCE6", "Другое", selectedFilter == Type.OTHER, Modifier.weight(1f)) { onFilterChange(Type.OTHER) }
                    FilterButton("\uD83C\uDF92", "Все предметы", selectedFilter == Type.ALL, Modifier.weight(1f)) { onFilterChange(Type.ALL) }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkStone),
                    border = BorderStroke(1.dp, GoldText.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CoinField("ММ", character.copper, { updateCopper(it) }, Modifier.weight(1f))
                            CoinField("СМ", character.silver, { updateSilver(it) }, Modifier.weight(1f))
                            CoinField("ЭМ", character.electrum, { updateElectrum(it) }, Modifier.weight(1f))
                            CoinField("ЗМ", character.gold, { updateGold(it) }, Modifier.weight(1f))
                            CoinField("ПМ", character.platinum, { updatePlatinum(it) }, Modifier.weight(1f))
                        }
                    }
                }
            }





            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (searchFocused || searchQuery.isNotEmpty()) DarkStone else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔍", fontSize = 18.sp, color = GoldText.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        cursorBrush = SolidColor(GoldText),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { searchFocused = it.isFocused },
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty() && !searchFocused) {
                                Text("Найти предмет...", color = Color.Gray.copy(alpha = 0.6f), fontSize = 14.sp)
                            }
                            inner()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        Text("✕", fontSize = 16.sp, color = Color.Gray, modifier = Modifier.clickable { onSearchChange("") })
                    }
                }
            }

            item {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp).padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41).copy(alpha = 0.9f), contentColor = GoldText),
                    border = BorderStroke(2.dp, GoldText.copy(alpha = 0.6f))
                ) {
                    Text("➕ Добавить предмет", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            itemsIndexed(inventory, key = { _, item -> item.id }) { index, item ->
                val canUp = canReorder && index > 0
                val canDown = canReorder && index < inventory.lastIndex

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkStone),
                    border = BorderStroke(1.dp, GoldText.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (canReorder) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(4.dp).padding(bottom = 5.dp)
                            ) {
                                IconButton(
                                    onClick = { if (canUp) onMoveItem(item.id, -1) },
                                    enabled = canUp,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Text("▲", fontSize = 12.sp, color = if (canUp) GoldText else Color.DarkGray)
                                }
                                IconButton(
                                    onClick = { if (canDown) onMoveItem(item.id, 1) },
                                    enabled = canDown,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Text("▼", fontSize = 12.sp, color = if (canDown) GoldText else Color.DarkGray)
                                }
                            }

                            Spacer(modifier = Modifier.width(2.dp))
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                item.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldText,
                                maxLines = 1,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .clickable { itemToView = item }
                            )

                            when (item) {
                                is Weapon -> Text("Урон: ${item.damage} (${item.damageType})", fontSize = 10.sp, color = Color(0xFFFF5252), maxLines = 2, lineHeight = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                                is Armor -> Text("КД: ${item.armorClass} (${item.armorType})", fontSize = 10.sp, color = Color(0xFF00E5FF), maxLines = 2, lineHeight = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                                is Consumable -> Text("Эффект: ${item.effect}", fontSize = 10.sp, color = Color(0xFF69F0AE), maxLines = 2, lineHeight = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                                is SimpleItem -> if (item.description.isNotEmpty()) Text(item.description, fontSize = 10.sp, color = Color.LightGray, maxLines = 2, lineHeight = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                                else -> {}
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.height(60.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(32.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(30.dp).clickable { changeCount(item.id, -1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("−", fontSize = 18.sp, color = Color.LightGray)
                                }
                                Box(
                                    modifier = Modifier.width(28.dp).height(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${item.count}",
                                        color = GoldText,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 14.sp,
                                            textAlign = TextAlign.Center
                                        ),
                                        maxLines = 1
                                    )
                                }
                                Box(
                                    modifier = Modifier.size(30.dp).clickable { changeCount(item.id, 1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", fontSize = 18.sp, color = GoldText)
                                }
                            }
                            Text(
                                text = "${formatWeight(item.totalWeight)} фнт",
                                color = GoldText.copy(alpha = 0.7f),
                                style = TextStyle(fontSize = 11.sp, lineHeight = 13.sp),
                                maxLines = 1
                            )
                        }

                        IconButton(onClick = { itemToEditId = item.id }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = GoldText.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        }

                        IconButton(onClick = { itemToDeleteId = item.id }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFFF5252).copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ItemDialog(
            itemToEdit = null,
            itemSearchViewModel = itemSearchViewModel,
            onDismiss = { showAddDialog = false },
            onSaveItem = { newItem -> addItem(newItem) }
        )
    }

    if (itemToEdit != null) {
        ItemDialog(
            itemToEdit = itemToEdit,
            itemSearchViewModel = itemSearchViewModel,
            onDismiss = { itemToEditId = null },
            onSaveItem = { updatedItem -> updateItem(updatedItem); itemToEditId = null }
        )
    }

    if (itemToDelete != null) {
        DeleteItemDialog(
            itemToDelete = itemToDelete,
            onDismiss = { itemToDeleteId = null },
            onConfirm = { itemId ->
                removeItem(itemId)
                itemToDeleteId = null
                Toast.makeText(context, "Предмет удалён", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (itemToView != null) {
        ItemViewDialog(
            item = itemToView!!,
            onDismiss = { itemToView = null }
        )
    }
}

@Composable
fun FilterButton(icon: String, text: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) GoldText.copy(alpha = 0.5f) else WoodBrown.copy(alpha = 0.8f),
            contentColor = if (isSelected) Color.White else GoldText
        ),
        border = BorderStroke(1.dp, GoldText.copy(alpha = 0.4f)),
        contentPadding = PaddingValues(2.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 20.sp)
            Text(text, fontSize = 12.sp, color = GoldText)
        }
    }
}



@Composable
private fun CoinField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf(if (value == 0) "" else value.toString()) }

    LaunchedEffect(value) {
        val expected = if (value == 0) "" else value.toString()
        if (text != expected) {
            text = expected
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color.Gray, fontSize = 10.sp)
        BasicTextField(
            value = text,
            onValueChange = { newText ->
                if (newText.length <= 5 && newText.all { it.isDigit() }) {
                    text = newText
                    onValueChange(newText.toIntOrNull() ?: 0)
                }
            },
            textStyle = TextStyle(
                color = GoldText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(GoldText),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                .padding(vertical = 4.dp)
        )
    }
}