package com.eeema.android.domain.di

import com.eeema.android.domain.usecases.GetTransactionsUseCase
import com.eeema.android.domain.usecases.LogoutUseCase
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import com.eeema.android.domain.usecases.SaveTransactionUseCase
import com.eeema.android.domain.usecases.SignInUseCase
import com.eeema.android.domain.usecases.SignUpUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::GetTransactionsUseCase)
    singleOf(::SaveTransactionUseCase)
    singleOf(::SignInUseCase)
    singleOf(::SignUpUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::ObserveSessionUseCase)
}
