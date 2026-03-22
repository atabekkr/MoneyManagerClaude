package com.atabekdev.moneymanagerclaude.domain.usecase

import com.atabekdev.moneymanagerclaude.domain.model.Currency
import com.atabekdev.moneymanagerclaude.domain.repository.CurrencyRepository
import javax.inject.Inject

class UpdateCurrencyUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(currency: Currency) = repository.update(currency)
}