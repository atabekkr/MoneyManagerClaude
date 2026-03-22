package com.atabekdev.moneymanagerclaude.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "INCOME" or "EXPENSE"
    val title: String,
    val label: String,
    val amount: Double,
    val currencyCode: String,
    val timestamp: Long
)