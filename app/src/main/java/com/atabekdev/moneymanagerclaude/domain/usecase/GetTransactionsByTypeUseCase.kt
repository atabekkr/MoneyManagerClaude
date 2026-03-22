package com.atabekdev.moneymanagerclaude.domain.usecase

import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import com.atabekdev.moneymanagerclaude.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsByTypeUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(
        type: TransactionType,
        fromDate: Long? = null,
        toDate: Long? = null,
        currencyCode: String? = null,
        label: String? = null
    ): Flow<List<Transaction>> =
        repository.getFilteredByType(type, fromDate, toDate, currencyCode, label)
}