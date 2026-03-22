package com.atabekdev.moneymanagerclaude.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.atabekdev.moneymanagerclaude.data.local.dao.CurrencyDao
import com.atabekdev.moneymanagerclaude.data.local.dao.TransactionDao
import com.atabekdev.moneymanagerclaude.data.local.entity.CurrencyEntity
import com.atabekdev.moneymanagerclaude.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, CurrencyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun currencyDao(): CurrencyDao

    companion object {
        const val DATABASE_NAME = "money_manager_db"
    }
}