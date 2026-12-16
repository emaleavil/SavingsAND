package com.eeema.android.data.di

import com.eeema.android.data.authentication.FirebaseAuthRepository
import com.eeema.android.data.authentication.datasource.FirebaseAuthDataSource
import com.eeema.android.data.authentication.datasource.FirebaseAuthDataSourceImpl
import com.eeema.android.data.currency.LocaleCurrencyProvider
import com.eeema.android.data.transactions.FirebaseTransactionRepository
import com.eeema.android.data.transactions.datasource.FirebaseTransactionDataSource
import com.eeema.android.data.transactions.datasource.FirebaseTransactionDataSourceImpl
import com.eeema.android.domain.repository.AuthenticationRepository
import com.eeema.android.domain.repository.CurrencyProvider
import com.eeema.android.domain.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseDatabase.getInstance().reference }
    singleOf(::FirebaseAuthDataSourceImpl) bind FirebaseAuthDataSource::class
    singleOf(::FirebaseAuthRepository) bind AuthenticationRepository::class

    single<CurrencyProvider> { LocaleCurrencyProvider() }
    singleOf(::FirebaseTransactionDataSourceImpl) bind FirebaseTransactionDataSource::class
    single<TransactionRepository> {
        FirebaseTransactionRepository(
            dataSource = get(),
            auth = get(),
        )
    }
}
