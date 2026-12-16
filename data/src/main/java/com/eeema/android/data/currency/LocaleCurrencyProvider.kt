package com.eeema.android.data.currency

import com.eeema.android.domain.model.CurrencyInfo
import com.eeema.android.domain.repository.CurrencyProvider
import java.util.Currency
import java.util.Locale

class LocaleCurrencyProvider(
    private val localeProvider: () -> Locale = { Locale.getDefault() },
) : CurrencyProvider {

    override fun getCurrentCurrency(): CurrencyInfo {
        val locale = localeProvider()
        val currency = resolveCurrency(locale)
        val symbol = runCatching { currency.getSymbol(locale) }
            .getOrNull()
            .orEmpty()
            .ifBlank { currency.currencyCode }
        val fractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
        return CurrencyInfo(
            code = currency.currencyCode,
            symbol = symbol,
            fractionDigits = fractionDigits,
        )
    }

    private fun resolveCurrency(locale: Locale): Currency {
        return runCatching { Currency.getInstance(locale) }.getOrElse { DEFAULT_CURRENCY }
    }

    private companion object {
        val DEFAULT_CURRENCY: Currency = Currency.getInstance("EUR")
    }
}
