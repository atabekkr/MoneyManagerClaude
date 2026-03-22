package com.atabekdev.moneymanagerclaude.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.atabekdev.moneymanagerclaude.R
import com.atabekdev.moneymanagerclaude.core.util.DateUtils
import com.atabekdev.moneymanagerclaude.domain.model.Currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    currencies: List<Currency>,
    initialFromDate: Long?,
    initialToDate: Long?,
    initialCurrencyCode: String?,
    onApply: (fromDate: Long?, toDate: Long?, currencyCode: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var fromDate by remember { mutableStateOf(initialFromDate) }
    var toDate by remember { mutableStateOf(initialToDate) }
    var selectedCurrency by remember { mutableStateOf(initialCurrencyCode) }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(false) }

    if (showFromPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = fromDate ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showFromPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    fromDate = datePickerState.selectedDateMillis?.let { DateUtils.startOfDay(it) }
                    showFromPicker = false
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = { TextButton(onClick = { showFromPicker = false }) { Text(stringResource(R.string.btn_cancel)) } }
        ) { DatePicker(state = datePickerState) }
    }

    if (showToPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = toDate ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showToPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    toDate = datePickerState.selectedDateMillis?.let { DateUtils.endOfDay(it) }
                    showToPicker = false
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = { TextButton(onClick = { showToPicker = false }) { Text(stringResource(R.string.btn_cancel)) } }
        ) { DatePicker(state = datePickerState) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.filter_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = { showFromPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (fromDate != null) stringResource(R.string.filter_from_selected, DateUtils.formatDate(fromDate!!))
                         else stringResource(R.string.filter_from_any))
                }
                OutlinedButton(onClick = { showToPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (toDate != null) stringResource(R.string.filter_to_selected, DateUtils.formatDate(toDate!!))
                         else stringResource(R.string.filter_to_any))
                }
                ExposedDropdownMenuBox(expanded = currencyExpanded, onExpandedChange = { currencyExpanded = it }) {
                    OutlinedTextField(
                        value = selectedCurrency ?: stringResource(R.string.filter_all_currencies),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.filter_currency)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = currencyExpanded, onDismissRequest = { currencyExpanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.filter_all_currencies)) }, onClick = {
                            selectedCurrency = null; currencyExpanded = false
                        })
                        currencies.forEach { c ->
                            DropdownMenuItem(text = { Text("${c.code} - ${c.name}") }, onClick = {
                                selectedCurrency = c.code; currencyExpanded = false
                            })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onApply(null, null, null) }) { Text(stringResource(R.string.filter_reset)) }
                Button(onClick = { onApply(fromDate, toDate, selectedCurrency) }) { Text(stringResource(R.string.filter_apply)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) } }
    )
}