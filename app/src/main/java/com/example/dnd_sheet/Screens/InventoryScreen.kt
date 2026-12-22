package com.example.dnd_sheet.Screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dnd_sheet.*
import com.example.dnd_sheet.Ktor.ItemSearchViewModel
import com.example.dnd_sheet.Models.*
import com.example.dnd_sheet.R
import kotlinx.coroutines.launch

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
    toBack: () -> Unit,
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var itemToEditId by rememberSaveable { mutableStateOf<Long?>(null) }
    var itemToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    val itemToEdit = itemToEditId?.let { id -> inventory.find { it.id == id } }
    val itemToDelete = itemToDeleteId?.let { id -> inventory.find { it.id == id } }

    val canReorder = searchQuery.isBlank()

    val context = LocalContext.current

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var pendingScrollIndex by remember { mutableStateOf<Int?>(null) }
    var pendingScrollOffset by remember { mutableStateOf(0) }

    LaunchedEffect(inventory) {
        val idx = pendingScrollIndex
        if (idx != null) {
            listState.scrollToItem(idx, pendingScrollOffset)
            pendingScrollIndex = null
            pendingScrollOffset = 0
        }
    }

    Box(modifier = Modifier.clearFocusOnTap()) {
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

        Column(modifier = Modifier.fillMaxSize().padding(16.dp).padding(top = 30.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = toBack, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, GoldText.copy(alpha = 0.5f))) {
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

            Spacer(modifier = Modifier.height(16.dp))
            Text("🎒 Инвентарь", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GoldText, modifier = Modifier.padding(bottom = 8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterButton("⚔️", "Оружие", selectedFilter == Type.WEAPONS, Modifier.weight(1f)) { onFilterChange(Type.WEAPONS) }
                FilterButton("🛡️", "Броня", selectedFilter == Type.ARMORS, Modifier.weight(1f)) { onFilterChange(Type.ARMORS) }
                FilterButton("\uD83E\uDDEA", "Расходники", selectedFilter == Type.CONSUMABLES, Modifier.weight(1f)) { onFilterChange(Type.CONSUMABLES) }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterButton("✨", "Маг предметы", selectedFilter == Type.MAGIC_ITEMS, Modifier.weight(1f)) { onFilterChange(Type.MAGIC_ITEMS) }
                FilterButton("\uD83D\uDCE6", "Другое", selectedFilter == Type.OTHER, Modifier.weight(1f)) { onFilterChange(Type.OTHER) }
                FilterButton("\uD83C\uDF92", "Все предметы", selectedFilter == Type.ALL, Modifier.weight(1f)) { onFilterChange(Type.ALL) }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Поиск по названию") },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = GoldText,
                    unfocusedBorderColor = GoldText.copy(alpha = 0.3f)
                )
            )

            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41).copy(alpha = 0.9f), contentColor = GoldText),
                border = BorderStroke(2.dp, GoldText.copy(alpha = 0.6f))
            ) {
                Text("➕ Добавить предмет", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(inventory, key = { _, item -> item.id }) { index, item ->
                    val canUp = canReorder && index > 0
                    val canDown = canReorder && index < inventory.lastIndex

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkStone),
                        border = BorderStroke(1.dp, GoldText.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (canReorder) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (canUp) {
                                                pendingScrollIndex = listState.firstVisibleItemIndex
                                                pendingScrollOffset = listState.firstVisibleItemScrollOffset
                                                onMoveItem(item.id, -1)
                                            }
                                        },
                                        enabled = canUp,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("▲", fontSize = 16.sp, color = if (canUp) GoldText else Color.DarkGray)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (canDown) {
                                                pendingScrollIndex = listState.firstVisibleItemIndex
                                                pendingScrollOffset = listState.firstVisibleItemScrollOffset
                                                onMoveItem(item.id, 1)
                                            }
                                        },
                                        enabled = canDown,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("▼", fontSize = 16.sp, color = if (canDown) GoldText else Color.DarkGray)
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldText, maxLines = 1, modifier = Modifier.horizontalScroll(rememberScrollState()))

                                when(item) {
                                    is Weapon -> Text("Урон: ${item.damage} (${item.damageType})", fontSize = 11.sp, color = Color(0xFFFF5252), maxLines = 4)
                                    is Armor -> Text("КД: ${item.armorClass} (${item.armorType})", fontSize = 11.sp, color = Color(0xFF00E5FF), maxLines = 4)
                                    is Consumable -> Text("Эффект: ${item.effect}", fontSize = 11.sp, color = Color(0xFF69F0AE), maxLines = 4)
                                    is SimpleItem -> if (item.description.isNotEmpty()) Text(item.description, fontSize = 11.sp, color = Color.LightGray, maxLines = 4)
                                    else -> {}
                                }
                                Text("⚖️ ${formatWeight(item.weight)} фнт", fontSize = 11.sp, color = Color.LightGray)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { changeCount(item.id, -1) }, modifier = Modifier.size(28.dp)) {
                                        Text("−", fontSize = 18.sp, color = Color.LightGray)
                                    }
                                    Text("${item.count}", fontSize = 14.sp, color = GoldText, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                    IconButton(onClick = { changeCount(item.id, 1) }, modifier = Modifier.size(28.dp)) {
                                        Text("+", fontSize = 18.sp, color = GoldText)
                                    }
                                }
                                Text("${formatWeight(item.totalWeight)} фнт", fontSize = 14.sp, color = GoldText.copy(alpha = 0.7f), textAlign = TextAlign.Center, modifier = Modifier.padding(end = 5.dp))
                            }

                            IconButton(onClick = { itemToEditId = item.id }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = GoldText.copy(alpha = 0.7f))
                            }

                            IconButton(onClick = { itemToDeleteId = item.id }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFFF5252).copy(alpha = 0.8f))
                            }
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