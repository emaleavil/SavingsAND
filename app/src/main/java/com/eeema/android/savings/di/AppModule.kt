package com.eeema.android.savings.di

import com.eeema.android.savings.session.SessionViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::SessionViewModel)
}
