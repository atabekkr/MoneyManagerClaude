package com.atabekdev.moneymanagerclaude.domain.model

data class Transaction(
    val id: Long = 0,
    val type: TransactionType,
    val title: String,
    val label: String,
    val amount: Double,
    val currencyCode: String,
    val timestamp: Long
)