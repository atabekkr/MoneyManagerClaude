package com.atabekdev.moneymanagerclaude.data.mapper

import com.atabekdev.moneymanagerclaude.data.local.entity.CurrencyEntity
import com.atabekdev.moneymanagerclaude.domain.model.Currency

fun CurrencyEntity.toDomain() = Currency(
    id = id,
    code = code,
    name = name,
    rateToUzs = rateToUzs
)

fun Currency.toEntity() = CurrencyEntity(
    id = id,
    code = code,
    name = name,
    rateToUzs = rateToUzs
)