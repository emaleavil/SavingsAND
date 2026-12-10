package com.eeema.android.savings.di

import com.eeema.android.savings.session.SessionScopesViewModel
import com.eeema.android.savings.startup.StartupViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::StartupViewModel)
    viewModelOf(::SessionScopesViewModel)
}
