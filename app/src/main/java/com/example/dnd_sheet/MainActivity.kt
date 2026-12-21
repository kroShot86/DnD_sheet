package com.example.dnd_sheet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dnd_sheet.Ktor.ItemSearchViewModel
import com.example.dnd_sheet.Screens.SpellSearchViewModel
import com.example.dnd_sheet.ui.theme.DnD_sheetTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DnD_sheetTheme {
                val characterViewModel: CharacterViewModel = hiltViewModel()
                val itemViewModel: ItemSearchViewModel = hiltViewModel()
                val spellViewModel: SpellSearchViewModel = hiltViewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        characterViewModel = characterViewModel,
                        itemViewModel = itemViewModel,
                        spellViewModel = spellViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}