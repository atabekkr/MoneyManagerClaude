package com.atabekdev.moneymanagerclaude.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.usecase.DeleteTransactionUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.GetCurrenciesUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.GetTransactionsUseCase
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val getCurrencies: GetCurrenciesUseCase,
    private val deleteTransaction: DeleteTransactionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                getCurrencies(),
                snapshotState()
            ) { currencies, snap ->
                currencies to snap
            }.collectLatest { (currencies, snap) ->
                val (fromDate, toDate, currencyCode) = snap
                getTransactions(fromDate, toDate, currencyCode)
                    .collectLatest { transactions ->
                        val rateMap = currencies.associate { it.code to it.rateToUzs }
                        val incomeUzs = transactions
                            .filter { it.type == TransactionType.INCOME }
                            .sumOf { it.amount * (rateMap[it.currencyCode] ?: 1.0) }
                        val expenseUzs = transactions
                            .filter { it.type == TransactionType.EXPENSE }
                            .sumOf { it.amount * (rateMap[it.currencyCode] ?: 1.0) }
                        _state.update {
                            it.copy(
                                transactions = transactions,
                                totalIncomeUzs = incomeUzs,
                                totalExpenseUzs = expenseUzs,
                                currencies = currencies
                            )
                        }
                    }
            }
        }
    }

    private fun snapshotState(): Flow<Triple<Long?, Long?, String?>> =
        _state.map { Triple(it.filterFromDate, it.filterToDate, it.filterCurrencyCode) }.distinctUntilChanged()

    fun showTypePicker() = _state.update { it.copy(showTypePickerDialog = true) }
    fun hideTypePicker() = _state.update { it.copy(showTypePickerDialog = false) }
    fun showFilter() = _state.update { it.copy(showFilterDialog = true) }
    fun hideFilter() = _state.update { it.copy(showFilterDialog = false) }

    fun applyFilter(fromDate: Long?, toDate: Long?, currencyCode: String?) {
        _state.update {
            it.copy(
                filterFromDate = fromDate,
                filterToDate = toDate,
                filterCurrencyCode = currencyCode,
                showFilterDialog = false
            )
        }
    }

    fun clearFilter() {
        _state.update {
            it.copy(filterFromDate = null, filterToDate = null, filterCurrencyCode = null)
        }
    }

    fun delete(transaction: Transaction) = viewModelScope.launch {
        deleteTransaction(transaction)
    }
}