package com.example.dnd_sheet.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dnd_sheet.GlassDark
import com.example.dnd_sheet.GoldGlow
import com.example.dnd_sheet.GoldText
import com.example.dnd_sheet.Models.CharacterAttributes
import com.example.dnd_sheet.formatWeight
import kotlinx.coroutines.delay

@Composable
fun CharacterNotFound(
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Персонаж не найден",
                color = Color.White,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldText,
                    contentColor = Color.Black
                )
            ) {
                Text("Вернуться к списку")
            }
        }
    }
}




@Composable
fun AppSummary(
    characters: List<CharacterAttributes>,
    modifier: Modifier = Modifier
) {
    val totalCharacters = characters.size
    val totalLevels = characters.sumOf { it.level }
    val totalWeight = characters.sumOf { it.totalWeight.toDouble() }.toFloat()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = GlassDark.copy(alpha = 0.8f)),
        border = BorderStroke(1.dp, GoldGlow.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Героев", color = Color.Gray, fontSize = 12.sp)
                Text("$totalCharacters", color = GoldGlow, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Суммарный ур.", color = Color.Gray, fontSize = 12.sp)
                Text("$totalLevels", color = GoldGlow, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Общий вес", color = Color.Gray, fontSize = 12.sp)
                Text("${formatWeight(totalWeight)} фнт", color = GoldGlow, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
    }
}

