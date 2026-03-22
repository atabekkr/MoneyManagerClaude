package com.atabekdev.moneymanagerclaude.domain.model

data class Currency(
    val id: Long = 0,
    val code: String,
    val name: String,
    val rateToUzs: Double // How many UZS per 1 unit of this currency
)