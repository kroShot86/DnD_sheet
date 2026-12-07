package com.example.dnd_sheet.Ktor

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TestModeManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("test_mode_prefs", Context.MODE_PRIVATE)

    private val _isTestMode = MutableStateFlow(prefs.getBoolean("IS_TEST_MODE", false))
    val isTestMode: StateFlow<Boolean> = _isTestMode

    private val _scenario = MutableStateFlow(prefs.getString("MOCK_SCENARIO", "NONE") ?: "NONE")
    val scenario: StateFlow<String> = _scenario

    fun setTestMode(enabled: Boolean) {
        prefs.edit().putBoolean("IS_TEST_MODE", enabled).apply()
        _isTestMode.value = enabled
    }

    fun setScenario(newScenario: String) {
        prefs.edit().putString("MOCK_SCENARIO", newScenario).apply()
        _scenario.value = newScenario
    }
}