package com.atabekdev.moneymanagerclaude.ui.currency

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atabekdev.moneymanagerclaude.R
import com.atabekdev.moneymanagerclaude.domain.model.Currency
import com.atabekdev.moneymanagerclaude.domain.usecase.AddCurrencyUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.DeleteCurrencyUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.GetCurrenciesUseCase
import com.atabekdev.moneymanagerclaude.domain.usecase.UpdateCurrencyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getCurrencies: GetCurrenciesUseCase,
    private val addCurrency: AddCurrencyUseCase,
    private val updateCurrency: UpdateCurrencyUseCase,
    private val deleteCurrency: DeleteCurrencyUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CurrencyState())
    val state: StateFlow<CurrencyState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getCurrencies().collect { currencies ->
                _state.update { it.copy(currencies = currencies) }
            }
        }
    }

    fun showAddDialog() = _state.update {
        it.copy(showAddDialog = true, editingCurrency = null, dialogCode = "", dialogName = "", dialogRate = "")
    }

    fun showEditDialog(currency: Currency) = _state.update {
        it.copy(
            showAddDialog = true,
            editingCurrency = currency,
            dialogCode = currency.code,
            dialogName = currency.name,
            dialogRate = currency.rateToUzs.toString()
        )
    }

    fun hideDialog() = _state.update { it.copy(showAddDialog = false, editingCurrency = null) }

    fun onCodeChange(v: String) = _state.update { it.copy(dialogCode = v) }
    fun onNameChange(v: String) = _state.update { it.copy(dialogName = v) }
    fun onRateChange(v: String) = _state.update { it.copy(dialogRate = v) }

    fun saveDialog() {
        val s = _state.value
        val rate = s.dialogRate.toDoubleOrNull() ?: return
        if (s.dialogCode.isBlank() || s.dialogName.isBlank()) return
        viewModelScope.launch {
            if (s.editingCurrency != null) {
                updateCurrency(s.editingCurrency.copy(code = s.dialogCode, name = s.dialogName, rateToUzs = rate))
            } else {
                addCurrency(Currency(code = s.dialogCode.uppercase(), name = s.dialogName, rateToUzs = rate))
            }
            hideDialog()
        }
    }

    fun delete(currency: Currency) {
        if (currency.code == "UZS") {
            Toast.makeText(context, R.string.error_cannot_delete_uzs, Toast.LENGTH_SHORT).show()
            return
        }
        viewModelScope.launch { deleteCurrency(currency) }
    }
}