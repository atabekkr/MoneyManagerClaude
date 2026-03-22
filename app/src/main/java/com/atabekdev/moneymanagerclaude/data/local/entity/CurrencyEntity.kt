package com.atabekdev.moneymanagerclaude.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "currencies")
data class CurrencyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val rateToUzs: Double // How many UZS per 1 unit of this currency
)