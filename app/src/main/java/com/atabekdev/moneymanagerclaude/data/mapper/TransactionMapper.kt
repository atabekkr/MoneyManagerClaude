package com.atabekdev.moneymanagerclaude.data.mapper

import com.atabekdev.moneymanagerclaude.data.local.entity.TransactionEntity
import com.atabekdev.moneymanagerclaude.domain.model.Transaction
import com.atabekdev.moneymanagerclaude.domain.model.TransactionType

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    type = TransactionType.valueOf(type),
    title = title,
    label = label,
    amount = amount,
    currencyCode = currencyCode,
    timestamp = timestamp
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    type = type.name,
    title = title,
    label = label,
    amount = amount,
    currencyCode = currencyCode,
    timestamp = timestamp
)