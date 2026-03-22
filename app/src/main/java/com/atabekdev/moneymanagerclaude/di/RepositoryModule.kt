package com.atabekdev.moneymanagerclaude.di

import com.atabekdev.moneymanagerclaude.data.repository.CurrencyRepositoryImpl
import com.atabekdev.moneymanagerclaude.data.repository.TransactionRepositoryImpl
import com.atabekdev.moneymanagerclaude.domain.repository.CurrencyRepository
import com.atabekdev.moneymanagerclaude.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindCurrencyRepository(impl: CurrencyRepositoryImpl): CurrencyRepository
}