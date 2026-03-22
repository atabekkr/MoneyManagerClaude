package com.atabekdev.moneymanagerclaude

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.atabekdev.moneymanagerclaude.core.navigation.NavGraph
import com.atabekdev.moneymanagerclaude.core.util.PreferencesManager
import com.atabekdev.moneymanagerclaude.ui.settings.SettingsViewModel
import com.atabekdev.moneymanagerclaude.ui.theme.MoneyManagerClaudeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Restore locale (Hilt injects after super.onCreate)
        val savedLang = runBlocking { preferencesManager.language.first() }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(savedLang))
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val themeMode by settingsViewModel.themeMode.collectAsState()
            val systemDark = isSystemInDarkTheme()

            val isDark = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }

            MoneyManagerClaudeTheme(darkTheme = isDark, dynamicColor = false) {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}