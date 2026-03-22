package com.atabekdev.moneymanagerclaude.ui.currency

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.atabekdev.moneymanagerclaude.R
import com.atabekdev.moneymanagerclaude.domain.model.Currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    onBack: () -> Unit,
    viewModel: CurrencyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.currencies_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { padding ->
        if (state.currencies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.currencies_empty))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.currencies, key = { it.id }) { currency ->
                    CurrencyItem(
                        currency = currency,
                        onEdit = { viewModel.showEditDialog(currency) },
                        onDelete = { viewModel.delete(currency) }
                    )
                }
            }
        }
    }

    if (state.showAddDialog) {
        CurrencyDialog(
            isEditMode = state.isEditMode,
            code = state.dialogCode,
            name = state.dialogName,
            rate = state.dialogRate,
            onCodeChange = { viewModel.onCodeChange(it) },
            onNameChange = { viewModel.onNameChange(it) },
            onRateChange = { viewModel.onRateChange(it) },
            onConfirm = { viewModel.saveDialog() },
            onDismiss = { viewModel.hideDialog() }
        )
    }
}

@Composable
private fun CurrencyItem(currency: Currency, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(currency.code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(currency.name, style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.currency_rate_label, currency.code, currency.rateToUzs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = null) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = null) }
        }
    }
}

@Composable
private fun CurrencyDialog(
    isEditMode: Boolean,
    code: String,
    name: String,
    rate: String,
    onCodeChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditMode) stringResource(R.string.edit_currency) else stringResource(R.string.add_currency)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = code, onValueChange = onCodeChange,
                    label = { Text(stringResource(R.string.currency_code_hint)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), enabled = !isEditMode
                )
                OutlinedTextField(
                    value = name, onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.currency_name_hint)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rate, onValueChange = onRateChange,
                    label = { Text(stringResource(R.string.currency_rate_hint)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = code.isNotBlank() && name.isNotBlank() && rate.isNotBlank()) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) } }
    )
}