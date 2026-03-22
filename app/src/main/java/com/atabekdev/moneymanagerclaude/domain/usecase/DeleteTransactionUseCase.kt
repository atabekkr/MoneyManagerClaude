package com.atabekdev.moneymanagerclaude.domain.usecase

import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) = repository.delete(transaction)
}