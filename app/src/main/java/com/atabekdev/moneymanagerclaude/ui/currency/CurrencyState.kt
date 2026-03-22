package com.atabekdev.moneymanagerclaude.ui.currency

import com.atabekdev.moneymanagerclaude.domain.model.Currency

data class CurrencyState(
    val currencies: List<Currency> = emptyList(),
    val showAddDialog: Boolean = false,
    val editingCurrency: Currency? = null,
    val dialogCode: String = "",
    val dialogName: String = "",
    val dialogRate: String = ""
) {
    val isEditMode: Boolean get() = editingCurrency != null
}