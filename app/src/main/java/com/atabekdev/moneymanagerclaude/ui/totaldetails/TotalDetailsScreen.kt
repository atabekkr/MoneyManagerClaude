package com.atabekdev.moneymanagerclaude.ui.totaldetails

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
import com.atabekdev.moneymanagerclaude.core.util.DateUtils
import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TotalDetailsScreen(
    onBack: () -> Unit,
    viewModel: TotalDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isIncome = state.type == TransactionType.INCOME

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isIncome) stringResource(R.string.income_details) else stringResource(R.string.expense_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
                actions = {
                    if (state.isFilterActive) {
                        IconButton(onClick = { viewModel.clearFilter() }) {
                            Icon(Icons.Default.FilterAltOff, contentDescription = null)
                        }
                    }
                    IconButton(onClick = { viewModel.showFilter() }) {
                        Icon(
                            if (state.isFilterActive) Icons.Default.FilterAlt else Icons.Default.FilterList,
                            contentDescription = null,
                            tint = if (state.isFilterActive) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val color = if (isIncome) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                val onColor = if (isIncome) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = color)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            if (isIncome) stringResource(R.string.total_income) else stringResource(R.string.total_expense),
                            style = MaterialTheme.typography.labelLarge, color = onColor
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${formatAmount(state.totalUzs)} ${stringResource(R.string.uzs)}",
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = onColor
                        )
                        Text(
                            stringResource(R.string.transaction_count, state.transactions.size),
                            style = MaterialTheme.typography.bodySmall, color = onColor
                        )
                    }
                }
            }

            if (state.transactions.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_transactions_found), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                items(state.transactions, key = { it.id }) { transaction ->
                    TransactionDetailItem(transaction = transaction)
                }
            }
        }
    }

    if (state.showFilterDialog) {
        TotalDetailsFilterDialog(
            state = state,
            onApply = { from, to, code, label -> viewModel.applyFilter(from, to, code, label) },
            onDismiss = { viewModel.hideFilter() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TotalDetailsFilterDialog(
    state: TotalDetailsState,
    onApply: (Long?, Long?, String?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var fromDate by remember { mutableStateOf(state.filterFromDate) }
    var toDate by remember { mutableStateOf(state.filterToDate) }
    var selectedCurrency by remember { mutableStateOf(state.filterCurrencyCode) }
    var label by remember { mutableStateOf(state.filterLabel ?: "") }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(false) }

    if (showFromPicker) {
        val dp = rememberDatePickerState(initialSelectedDateMillis = fromDate ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showFromPicker = false },
            confirmButton = { TextButton(onClick = { fromDate = dp.selectedDateMillis?.let { DateUtils.startOfDay(it) }; showFromPicker = false }) { Text(stringResource(R.string.btn_ok)) } },
            dismissButton = { TextButton(onClick = { showFromPicker = false }) { Text(stringResource(R.string.btn_cancel)) } }
        ) { DatePicker(state = dp) }
    }
    if (showToPicker) {
        val dp = rememberDatePickerState(initialSelectedDateMillis = toDate ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showToPicker = false },
            confirmButton = { TextButton(onClick = { toDate = dp.selectedDateMillis?.let { DateUtils.endOfDay(it) }; showToPicker = false }) { Text(stringResource(R.string.btn_ok)) } },
            dismissButton = { TextButton(onClick = { showToPicker = false }) { Text(stringResource(R.string.btn_cancel)) } }
        ) { DatePicker(state = dp) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.filter_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { showFromPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (fromDate != null) stringResource(R.string.filter_from_selected, DateUtils.formatDate(fromDate!!)) else stringResource(R.string.filter_from_any))
                }
                OutlinedButton(onClick = { showToPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (toDate != null) stringResource(R.string.filter_to_selected, DateUtils.formatDate(toDate!!)) else stringResource(R.string.filter_to_any))
                }
                ExposedDropdownMenuBox(expanded = currencyExpanded, onExpandedChange = { currencyExpanded = it }) {
                    OutlinedTextField(
                        value = selectedCurrency ?: stringResource(R.string.filter_all_currencies),
                        onValueChange = {}, readOnly = true,
                        label = { Text(stringResource(R.string.filter_currency)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = currencyExpanded, onDismissRequest = { currencyExpanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.filter_all_currencies)) }, onClick = { selectedCurrency = null; currencyExpanded = false })
                        state.currencies.forEach { c ->
                            DropdownMenuItem(text = { Text("${c.code} - ${c.name}") }, onClick = { selectedCurrency = c.code; currencyExpanded = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = label, onValueChange = { label = it },
                    label = { Text(stringResource(R.string.filter_label_hint)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onApply(null, null, null, null) }) { Text(stringResource(R.string.filter_reset)) }
                Button(onClick = { onApply(fromDate, toDate, selectedCurrency, label) }) { Text(stringResource(R.string.filter_apply)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) } }
    )
}

@Composable
private fun TransactionDetailItem(transaction: Transaction) {
    val isIncome = transaction.type == TransactionType.INCOME
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                tint = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                if (transaction.label.isNotBlank()) {
                    Text(transaction.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(DateUtils.formatDateTime(transaction.timestamp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "${transaction.amount} ${transaction.currencyCode}",
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
                color = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

private fun formatAmount(amount: Double): String =
    NumberFormat.getNumberInstance(Locale.getDefault()).apply { maximumFractionDigits = 0 }.format(amount)