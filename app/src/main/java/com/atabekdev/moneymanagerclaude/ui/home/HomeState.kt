package com.atabekdev.moneymanagerclaude.ui.home

import com.atabekdev.moneymanagerclaude.domain.model.Currency
import com.atabekdev.moneymanagerclaude.domain.model.Transaction

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val totalIncomeUzs: Double = 0.0,
    val totalExpenseUzs: Double = 0.0,
    val currencies: List<Currency> = emptyList(),
    val filterFromDate: Long? = null,
    val filterToDate: Long? = null,
    val filterCurrencyCode: String? = null,
    val showFilterDialog: Boolean = false,
    val showTypePickerDialog: Boolean = false
) {
    val isFilterActive: Boolean
        get() = filterFromDate != null || filterToDate != null || filterCurrencyCode != null
}