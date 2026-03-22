package com.atabekdev.moneymanagerclaude.core.navigation

object Routes {
    const val HOME = "home"
    const val ADD_TRANSACTION = "add_transaction/{type}"
    const val CURRENCY = "currency"
    const val TOTAL_DETAILS = "total_details/{type}"

    fun addTransaction(type: String) = "add_transaction/$type"
    fun totalDetails(type: String) = "total_details/$type"
}