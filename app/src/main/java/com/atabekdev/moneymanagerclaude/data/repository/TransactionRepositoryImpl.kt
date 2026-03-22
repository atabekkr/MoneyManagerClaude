package com.atabekdev.moneymanagerclaude.data.repository

import com.atabekdev.moneymanagerclaude.data.local.dao.TransactionDao
import com.atabekdev.moneymanagerclaude.data.mapper.toDomain
import com.atabekdev.moneymanagerclaude.data.mapper.toEntity
import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType
import com.atabekdev.moneymanagerclaude.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getFiltered(
        fromDate: Long?,
        toDate: Long?,
        currencyCode: String?
    ): Flow<List<Transaction>> =
        dao.getFiltered(fromDate, toDate, currencyCode).map { list -> list.map { it.toDomain() } }

    override fun getFilteredByType(
        type: TransactionType,
        fromDate: Long?,
        toDate: Long?,
        currencyCode: String?,
        label: String?
    ): Flow<List<Transaction>> =
        dao.getFilteredByType(type.name, fromDate, toDate, currencyCode, label)
            .map { list -> list.map { it.toDomain() } }

    override suspend fun add(transaction: Transaction) = dao.insert(transaction.toEntity())

    override suspend fun delete(transaction: Transaction) = dao.delete(transaction.toEntity())
}