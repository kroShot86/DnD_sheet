package com.example.dnd_sheet.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dnd_sheet.BookGlass
import com.example.dnd_sheet.Models.CharacterAttributes
import com.example.dnd_sheet.DarkShadow
import com.example.dnd_sheet.GoldInk
import com.example.dnd_sheet.R
import com.example.dnd_sheet.WarmText
import com.example.dnd_sheet.clearFocusOnTap
import com.example.dnd_sheet.ui.theme.DnD_sheetTheme


@Composable
fun HistoryScreen(
    character: CharacterAttributes,
    onUpdateAlignment: (String) -> Unit,
    onUpdateBackstory: (String) -> Unit,
    onUpdateIdeals: (String) -> Unit,
    onUpdateBonds: (String) -> Unit,
    onUpdateFlaws: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateRace: (String) -> Unit,
    toBack: () -> Unit,
) {

    var localAlignment by rememberSaveable(character.id) { mutableStateOf(character.alignment) }
    var localBackstory by rememberSaveable(character.id) { mutableStateOf(character.backstory) }
    var localIdeals by rememberSaveable(character.id) { mutableStateOf(character.ideals) }
    var localBonds by rememberSaveable(character.id) { mutableStateOf(character.bonds) }
    var localFlaws by rememberSaveable(character.id) { mutableStateOf(character.flaws) }
    var localNotes by rememberSaveable(character.id) { mutableStateOf(character.notes) }
    var localRace by rememberSaveable(character.id) { mutableStateOf(character.race) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
    ) {
        Image(
            painter = painterResource(R.drawable.back_history_screen),
            contentDescription = "Фон истории",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )


        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 45.dp, end = 16.dp, bottom = 50.dp)
                .imePadding()
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = toBack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldInk.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldInk)
                ) {
                    Text("↩️ Назад", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "📖 История и Заметки",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldInk,
                    style = TextStyle(shadow = Shadow(DarkShadow, Offset(2f, 2f), 4f))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))


            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    BookCard(
                        title = "Имя героя",
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = character.nickname.ifEmpty { "Безымянный" },
                            color = WarmText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    BookCard(
                        title = "Мировоззрение",
                        modifier = Modifier.weight(1f)
                    ) {
                        BookTextField(
                            value = localAlignment,
                            onValueChange = { newValue ->
                                localAlignment = newValue
                                onUpdateAlignment(newValue)
                            },
                            placeholder = "Например: Хаотично-добрый"
                        )
                    }
                }

                BookCard(title = "Раса") {
                    BookTextField(
                        value = localRace,
                        onValueChange = { newValue ->
                            localRace = newValue
                            onUpdateRace(newValue)
                        },
                        placeholder = "Например: Табакси"
                    )
                }

                BookCard(title = "Предыстория") {
                    BookTextField(
                        value = localBackstory,
                        onValueChange = { newValue ->
                            localBackstory = newValue
                            onUpdateBackstory(newValue)
                        },
                        placeholder = "Откуда пришел ваш герой? Кем он был до приключений?",
                    )
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookCard(title = "Идеалы", modifier = Modifier.weight(1f)) {
                        BookTextField(
                            value = localIdeals,
                            onValueChange = { newValue ->
                                localIdeals = newValue
                                onUpdateIdeals(newValue)
                            },
                            placeholder = "Во что он верит?",
                        )
                    }
                    BookCard(title = "Привязанности", modifier = Modifier.weight(1f)) {
                        BookTextField(
                            value = localBonds,
                            onValueChange = { newValue ->
                                localBonds = newValue
                                onUpdateBonds(newValue)
                            },
                            placeholder = "Кого или что он любит?",
                        )
                    }
                }


                BookCard(title = "Слабости") {
                    BookTextField(
                        value = localFlaws,
                        onValueChange = { newValue ->
                            localFlaws = newValue
                            onUpdateFlaws(newValue)
                        },
                        placeholder = "Что может его погубить?",
                    )
                }


                BookCard(title = "Заметки игрока") {
                    BookTextField(
                        value = localNotes,
                        onValueChange = { newValue ->
                            localNotes = newValue
                            onUpdateNotes(newValue)
                        },
                        placeholder = "Записывайте сюда важные события, имена NPC, зацепки сюжета...",
                    )
                }
            }
        }
    }
}


@Composable
fun BookCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(BookGlass, RoundedCornerShape(10.dp))
            .border(1.dp, GoldInk.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = title.uppercase(),
                color = GoldInk,

                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                style = TextStyle(shadow = Shadow(DarkShadow, Offset(1f, 1f), 2f)),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}


@Composable
fun BookTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = WarmText.copy(alpha = 0.3f),
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = WarmText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(GoldInk),
                modifier = Modifier.fillMaxWidth(),
                maxLines = if (isExpanded) Int.MAX_VALUE else 4,
                decorationBox = { innerTextField ->
                    Box {
                        innerTextField()
                    }
                }
            )
        }

        if (value.length > 120) {
            Text(
                text = if (isExpanded) "Скрыть ▲" else "Читать далее ▼",
                color = GoldInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, name = "История")
@Composable
fun PreviewHistoryScreen() {
    DnD_sheetTheme {
        HistoryScreen(
            character = CharacterAttributes(nickname = "Арагорн"),
            onUpdateAlignment = {},
            onUpdateBackstory = {},
            onUpdateIdeals = {},
            onUpdateBonds = {},
            onUpdateFlaws = {},
            onUpdateNotes = {},
            onUpdateRace = {},
            toBack = {}
        )
    }
}