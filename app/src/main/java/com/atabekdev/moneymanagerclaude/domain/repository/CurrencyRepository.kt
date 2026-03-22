package com.atabekdev.moneymanagerclaude.domain.repository

import com.atabekdev.moneymanagerclaude.domain.model.Currency
import kotlinx.coroutines.flow.Flow

interface CurrencyRepository {
    fun getAll(): Flow<List<Currency>>
    suspend fun getByCode(code: String): Currency?
    suspend fun add(currency: Currency)
    suspend fun update(currency: Currency)
    suspend fun delete(currency: Currency)
}