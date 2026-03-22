package com.atabekdev.moneymanagerclaude.ui.home
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
import com.atabekdev.moneymanagerclaude.ui.components.DrawerContent
import com.atabekdev.moneymanagerclaude.ui.components.FilterDialog
import com.atabekdev.moneymanagerclaude.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddTransaction: (String) -> Unit,
    onTotalClick: (String) -> Unit,
    onCurrencyClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                settingsViewModel = settingsViewModel,
                onCurrencyClick = onCurrencyClick,
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        if (state.isFilterActive) {
                            IconButton(onClick = { viewModel.clearFilter() }) {
                                Icon(Icons.Default.FilterAltOff, contentDescription = "Clear filter")
                            }
                        }
                        IconButton(onClick = { viewModel.showFilter() }) {
                            Icon(
                                if (state.isFilterActive) Icons.Default.FilterAlt else Icons.Default.FilterList,
                                contentDescription = "Filter",
                                tint = if (state.isFilterActive) MaterialTheme.colorScheme.primary
                                else LocalContentColor.current
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { viewModel.showTypePicker() }) {
                    Icon(Icons.Default.Add, contentDescription = "Add transaction")
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TotalCard(
                            label = stringResource(R.string.home_income),
                            amountUzs = state.totalIncomeUzs,
                            isIncome = true,
                            modifier = Modifier.weight(1f),
                            onClick = { onTotalClick(TransactionType.INCOME.name) }
                        )
                        TotalCard(
                            label = stringResource(R.string.home_expense),
                            amountUzs = state.totalExpenseUzs,
                            isIncome = false,
                            modifier = Modifier.weight(1f),
                            onClick = { onTotalClick(TransactionType.EXPENSE.name) }
                        )
                    }
                }

                if (state.transactions.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(R.string.home_no_transactions), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    item {
                        Text(
                            stringResource(R.string.home_recent_transactions),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(state.transactions, key = { it.id }) { transaction ->
                        TransactionItem(transaction = transaction, onDelete = { viewModel.delete(transaction) })
                    }
                }
            }
        }
    }

    if (state.showTypePickerDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideTypePicker() },
            title = { Text(stringResource(R.string.home_add_transaction)) },
            text = { Text(stringResource(R.string.home_select_type)) },
            confirmButton = {
                Button(onClick = { viewModel.hideTypePicker(); onAddTransaction(TransactionType.INCOME.name) }) {
                    Text(stringResource(R.string.home_income))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { viewModel.hideTypePicker(); onAddTransaction(TransactionType.EXPENSE.name) }) {
                    Text(stringResource(R.string.home_expense))
                }
            }
        )
    }

    if (state.showFilterDialog) {
        FilterDialog(
            currencies = state.currencies,
            initialFromDate = state.filterFromDate,
            initialToDate = state.filterToDate,
            initialCurrencyCode = state.filterCurrencyCode,
            onApply = { from, to, code -> viewModel.applyFilter(from, to, code) },
            onDismiss = { viewModel.hideFilter() }
        )
    }
}

@Composable
private fun TotalCard(
    label: String,
    amountUzs: Double,
    isIncome: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val color = if (isIncome) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
    val onColor = if (isIncome) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer

    Card(modifier = modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = onColor)
            Spacer(Modifier.height(4.dp))
            Text(formatUzs(amountUzs), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onColor)
            Text(stringResource(R.string.uzs), style = MaterialTheme.typography.labelSmall, color = onColor)
        }
    }
}

@Composable
private fun TransactionItem(transaction: Transaction, onDelete: () -> Unit) {
    val isIncome = transaction.type == TransactionType.INCOME
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                tint = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                if (transaction.label.isNotBlank()) {
                    Text(transaction.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(DateUtils.formatDateTime(transaction.timestamp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (isIncome) "+" else "-"}${transaction.amount} ${transaction.currencyCode}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

private fun formatUzs(amount: Double): String =
    NumberFormat.getNumberInstance(Locale.getDefault()).apply { maximumFractionDigits = 0 }.format(amount)