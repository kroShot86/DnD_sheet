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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dnd_sheet.Ktor.ItemSearchViewModel
import com.example.dnd_sheet.Ktor.TestModeManager
import com.example.dnd_sheet.Screens.SpellSearchViewModel
import com.example.dnd_sheet.ui.theme.DnD_sheetTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var testModeManager: TestModeManager

    override fun onCreate(savedInstanceState: Bundle?) {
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
                        testModeManager = testModeManager,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}