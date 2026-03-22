package com.atabekdev.moneymanagerclaude.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.atabekdev.moneymanagerclaude.R
import com.atabekdev.moneymanagerclaude.ui.settings.SettingsViewModel

@Composable
fun DrawerContent(
    settingsViewModel: SettingsViewModel,
    onCurrencyClick: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val themeMode by settingsViewModel.themeMode.collectAsState()
    val language by settingsViewModel.language.collectAsState()

    ModalDrawerSheet {
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
            label = { Text(stringResource(R.string.drawer_currencies)) },
            selected = false,
            onClick = { onCurrencyClick(); onCloseDrawer() },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text(stringResource(R.string.drawer_language), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "en" to stringResource(R.string.drawer_language_en),
                    "uz" to stringResource(R.string.drawer_language_uz)
                ).forEach { (code, label) ->
                    FilterChip(
                        selected = language == code,
                        onClick = { settingsViewModel.setLanguage(code) },
                        label = { Text(label) }
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text(stringResource(R.string.drawer_theme), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "system" to stringResource(R.string.drawer_theme_system),
                    "light" to stringResource(R.string.drawer_theme_light),
                    "dark" to stringResource(R.string.drawer_theme_dark)
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { settingsViewModel.setThemeMode(mode) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}