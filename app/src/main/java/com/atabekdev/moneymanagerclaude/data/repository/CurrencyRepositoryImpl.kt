package com.atabekdev.moneymanagerclaude.data.repository

import com.atabekdev.moneymanagerclaude.data.local.dao.CurrencyDao
import com.atabekdev.moneymanagerclaude.data.mapper.toDomain
import com.atabekdev.moneymanagerclaude.data.mapper.toEntity
import com.atabekdev.moneymanagerclaude.domain.model.Currency
import com.atabekdev.moneymanagerclaude.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(
    private val dao: CurrencyDao
) : CurrencyRepository {

    override fun getAll(): Flow<List<Currency>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getByCode(code: String): Currency? =
        dao.getByCode(code)?.toDomain()

    override suspend fun add(currency: Currency) = dao.insert(currency.toEntity())

    override suspend fun update(currency: Currency) = dao.update(currency.toEntity())

    override suspend fun delete(currency: Currency) = dao.delete(currency.toEntity())
}