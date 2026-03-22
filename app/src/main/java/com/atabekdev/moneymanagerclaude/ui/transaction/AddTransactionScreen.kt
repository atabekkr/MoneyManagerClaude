package com.atabekdev.moneymanagerclaude.ui.transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.atabekdev.moneymanagerclaude.R
import com.atabekdev.moneymanagerclaude.core.util.DateUtils
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onBack: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSaved) { if (state.isSaved) onBack() }

    val presetLabels = if (state.type == TransactionType.INCOME) {
        listOf(
            stringResource(R.string.label_salary),
            stringResource(R.string.label_freelance),
            stringResource(R.string.label_business),
            stringResource(R.string.label_investment),
            stringResource(R.string.label_gift),
            stringResource(R.string.label_bonus),
            stringResource(R.string.label_rental),
            stringResource(R.string.label_other)
        )
    } else {
        listOf(
            stringResource(R.string.label_food),
            stringResource(R.string.label_transport),
            stringResource(R.string.label_entertainment),
            stringResource(R.string.label_health),
            stringResource(R.string.label_shopping),
            stringResource(R.string.label_dining),
            stringResource(R.string.label_utilities),
            stringResource(R.string.label_other)
        )
    }

    var currencyExpanded by remember { mutableStateOf(false) }
    var labelExpanded by remember { mutableStateOf(false) }

    if (state.showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.timestamp)
        DatePickerDialog(
            onDismissRequest = { viewModel.hideDatePicker() },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.onTimestampChange(it) }
                    viewModel.hideDatePicker()
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = { TextButton(onClick = { viewModel.hideDatePicker() }) { Text(stringResource(R.string.btn_cancel)) } }
        ) { DatePicker(state = datePickerState) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.type == TransactionType.INCOME) stringResource(R.string.add_income) else stringResource(R.string.add_expense)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = { viewModel.onTitleChange(it) },
                label = { Text(stringResource(R.string.field_title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            ExposedDropdownMenuBox(expanded = labelExpanded, onExpandedChange = { labelExpanded = it }) {
                OutlinedTextField(
                    value = state.label,
                    onValueChange = { viewModel.onLabelChange(it); labelExpanded = true },
                    label = { Text(stringResource(R.string.field_label_category)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = labelExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable).fillMaxWidth(),
                    singleLine = true
                )
                ExposedDropdownMenu(expanded = labelExpanded, onDismissRequest = { labelExpanded = false }) {
                    presetLabels.filter { it.contains(state.label, ignoreCase = true) || state.label.isBlank() }
                        .forEach { label ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { viewModel.onLabelChange(label); labelExpanded = false })
                        }
                }
            }

            OutlinedTextField(
                value = state.amount,
                onValueChange = { viewModel.onAmountChange(it) },
                label = { Text(stringResource(R.string.field_amount)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            ExposedDropdownMenuBox(expanded = currencyExpanded, onExpandedChange = { currencyExpanded = it }) {
                OutlinedTextField(
                    value = state.currencies.find { it.code == state.currencyCode }
                        ?.let { "${it.code} - ${it.name}" } ?: state.currencyCode,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.field_currency)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = currencyExpanded, onDismissRequest = { currencyExpanded = false }) {
                    state.currencies.forEach { currency ->
                        DropdownMenuItem(
                            text = { Text("${currency.code} - ${currency.name}") },
                            onClick = { viewModel.onCurrencyChange(currency.code); currencyExpanded = false }
                        )
                    }
                }
            }

            OutlinedButton(onClick = { viewModel.showDatePicker() }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.field_date, DateUtils.formatDate(state.timestamp)))
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { viewModel.save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.title.isNotBlank() && state.amount.isNotBlank()
            ) {
                Text(stringResource(R.string.btn_save))
            }
        }
    }
}