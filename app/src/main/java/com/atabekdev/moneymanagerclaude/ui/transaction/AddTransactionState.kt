package com.atabekdev.moneymanagerclaude.ui.transaction

import com.atabekdev.moneymanagerclaude.domain.model.Currency
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType

data class AddTransactionState(
    val type: TransactionType = TransactionType.EXPENSE,
    val title: String = "",
    val label: String = "",
    val amount: String = "",
    val currencyCode: String = "UZS",
    val timestamp: Long = System.currentTimeMillis(),
    val currencies: List<Currency> = emptyList(),
    val showDatePicker: Boolean = false,
    val isSaved: Boolean = false
)