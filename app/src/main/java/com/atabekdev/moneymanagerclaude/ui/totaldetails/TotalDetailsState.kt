package com.atabekdev.moneymanagerclaude.ui.totaldetails

import com.atabekdev.moneymanagerclaude.domain.model.Currency
import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType

data class TotalDetailsState(
    val type: TransactionType = TransactionType.INCOME,
    val transactions: List<Transaction> = emptyList(),
    val totalUzs: Double = 0.0,
    val currencies: List<Currency> = emptyList(),
    val filterFromDate: Long? = null,
    val filterToDate: Long? = null,
    val filterCurrencyCode: String? = null,
    val filterLabel: String? = null,
    val showFilterDialog: Boolean = false
) {
    val isFilterActive: Boolean
        get() = filterFromDate != null || filterToDate != null ||
                filterCurrencyCode != null || filterLabel != null
}