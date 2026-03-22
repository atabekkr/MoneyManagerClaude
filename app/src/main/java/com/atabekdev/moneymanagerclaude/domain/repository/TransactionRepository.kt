package com.atabekdev.moneymanagerclaude.domain.repository

import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getFiltered(fromDate: Long?, toDate: Long?, currencyCode: String?): Flow<List<Transaction>>
    fun getFilteredByType(
        type: TransactionType,
        fromDate: Long?,
        toDate: Long?,
        currencyCode: String?,
        label: String?
    ): Flow<List<Transaction>>
    suspend fun add(transaction: Transaction)
    suspend fun delete(transaction: Transaction)
}