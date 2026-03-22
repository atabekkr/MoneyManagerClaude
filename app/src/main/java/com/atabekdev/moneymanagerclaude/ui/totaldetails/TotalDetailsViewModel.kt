package com.atabekdev.moneymanagerclaude.ui.totaldetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import com.atabekdev.moneymanagerclaude.domain.usecase.GetCurrenciesUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.GetTransactionsByTypeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TotalDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTransactionsByType: GetTransactionsByTypeUseCase,
    private val getCurrencies: GetCurrenciesUseCase
) : ViewModel() {

    private val type = TransactionType.valueOf(
        savedStateHandle.get<String>("type") ?: TransactionType.INCOME.name
    )

    private val _state = MutableStateFlow(TotalDetailsState(type = type))
    val state: StateFlow<TotalDetailsState> = _state.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                getCurrencies(),
                filterSnapshot()
            ) { currencies, filter -> currencies to filter }.collectLatest { (currencies, filter) ->
                val (fromDate, toDate, currencyCode, label) = filter
                getTransactionsByType(type, fromDate, toDate, currencyCode, label)
                    .collectLatest { transactions ->
                        val rateMap = currencies.associate { it.code to it.rateToUzs }
                        val totalUzs = transactions.sumOf { it.amount * (rateMap[it.currencyCode] ?: 1.0) }
                        _state.update {
                            it.copy(
                                transactions = transactions,
                                totalUzs = totalUzs,
                                currencies = currencies
                            )
                        }
                    }
            }
        }
    }

    private fun filterSnapshot(): Flow<Filter> =
        _state.map { Filter(it.filterFromDate, it.filterToDate, it.filterCurrencyCode, it.filterLabel) }
            .distinctUntilChanged()

    fun showFilter() = _state.update { it.copy(showFilterDialog = true) }
    fun hideFilter() = _state.update { it.copy(showFilterDialog = false) }

    fun applyFilter(fromDate: Long?, toDate: Long?, currencyCode: String?, label: String?) {
        _state.update {
            it.copy(
                filterFromDate = fromDate,
                filterToDate = toDate,
                filterCurrencyCode = currencyCode,
                filterLabel = label.takeIf { l -> l?.isNotBlank() == true },
                showFilterDialog = false
            )
        }
    }

    fun clearFilter() = _state.update {
        it.copy(filterFromDate = null, filterToDate = null, filterCurrencyCode = null, filterLabel = null)
    }

    private data class Filter(
        val fromDate: Long?,
        val toDate: Long?,
        val currencyCode: String?,
        val label: String?
    )
}