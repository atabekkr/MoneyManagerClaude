package com.atabekdev.moneymanagerclaude.domain.usecase

import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(
        fromDate: Long? = null,
        toDate: Long? = null,
        currencyCode: String? = null
    ): Flow<List<Transaction>> = repository.getFiltered(fromDate, toDate, currencyCode)
}