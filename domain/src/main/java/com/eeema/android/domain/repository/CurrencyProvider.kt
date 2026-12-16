package com.eeema.android.domain.repository

import com.eeema.android.domain.model.CurrencyInfo

interface CurrencyProvider {
    fun getCurrentCurrency(): CurrencyInfo
}
