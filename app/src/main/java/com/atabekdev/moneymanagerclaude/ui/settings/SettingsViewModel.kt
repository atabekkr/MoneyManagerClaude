package com.atabekdev.moneymanagerclaude.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atabekdev.moneymanagerclaude.core.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PreferencesManager
) : ViewModel() {

    val themeMode = prefs.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "system"
    )

    val language = prefs.language.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "en"
    )

    fun setThemeMode(mode: String) = viewModelScope.launch { prefs.setThemeMode(mode) }

    fun setLanguage(lang: String) = viewModelScope.launch {
        prefs.setLanguage(lang)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
    }
}