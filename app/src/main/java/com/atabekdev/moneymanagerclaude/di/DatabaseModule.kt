package com.atabekdev.moneymanagerclaude.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.atabekdev.moneymanagerclaude.data.local.dao.CurrencyDao
import com.atabekdev.moneymanagerclaude.data.local.dao.TransactionDao
import com.atabekdev.moneymanagerclaude.data.local.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    db.execSQL(
                        "INSERT INTO currencies (code, name, rateToUzs) VALUES " +
                        "('UZS', 'Uzbek Som', 1.0)," +
                        "('USD', 'US Dollar', 12700.0)," +
                        "('EUR', 'Euro', 13800.0)," +
                        "('RUB', 'Russian Ruble', 140.0)"
                    )
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    // Ensure UZS always exists (in case app data was partially cleared)
                    db.execSQL(
                        "INSERT INTO currencies (code, name, rateToUzs) " +
                        "SELECT 'UZS', 'Uzbek Som', 1.0 " +
                        "WHERE NOT EXISTS (SELECT 1 FROM currencies WHERE code = 'UZS')"
                    )
                }
            })
            .build()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideCurrencyDao(db: AppDatabase): CurrencyDao = db.currencyDao()
}