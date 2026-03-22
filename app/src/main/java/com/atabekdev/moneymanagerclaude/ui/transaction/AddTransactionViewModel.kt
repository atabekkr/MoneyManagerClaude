package com.atabekdev.moneymanagerclaude.ui.transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import com.atabekdev.moneymanagerclaude.domain.usecase.AddTransactionUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.GetCurrenciesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addTransaction: AddTransactionUseCase,
    private val getCurrencies: GetCurrenciesUseCase
) : ViewModel() {

    private val type = TransactionType.valueOf(
        savedStateHandle.get<String>("type") ?: TransactionType.EXPENSE.name
    )

    private val _state = MutableStateFlow(AddTransactionState(type = type))
    val state: StateFlow<AddTransactionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getCurrencies().collect { currencies ->
                _state.update { s ->
                    s.copy(
                        currencies = currencies,
                        currencyCode = if (currencies.any { it.code == s.currencyCode })
                            s.currencyCode else currencies.firstOrNull()?.code ?: "UZS"
                    )
                }
            }
        }
    }

    fun onTitleChange(v: String) = _state.update { it.copy(title = v) }
    fun onLabelChange(v: String) = _state.update { it.copy(label = v) }
    fun onAmountChange(v: String) = _state.update { it.copy(amount = v) }
    fun onCurrencyChange(v: String) = _state.update { it.copy(currencyCode = v) }
    fun onTimestampChange(v: Long) = _state.update { it.copy(timestamp = v) }
    fun showDatePicker() = _state.update { it.copy(showDatePicker = true) }
    fun hideDatePicker() = _state.update { it.copy(showDatePicker = false) }

    fun save() {
        val s = _state.value
        val amount = s.amount.toDoubleOrNull() ?: return
        if (s.title.isBlank()) return
        viewModelScope.launch {
            addTransaction(
                Transaction(
                    type = s.type,
                    title = s.title.trim(),
                    label = s.label.trim(),
                    amount = amount,
                    currencyCode = s.currencyCode,
                    timestamp = s.timestamp
                )
            )
            _state.update { it.copy(isSaved = true) }
        }
    }
}