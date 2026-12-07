package com.eeema.android.data.di

import com.eeema.android.data.authentication.FirebaseAuthRepository
import com.eeema.android.data.authentication.datasource.FirebaseAuthDataSource
import com.eeema.android.data.authentication.datasource.FirebaseAuthDataSourceImpl
import com.eeema.android.domain.repository.AuthenticationRepository
import com.google.firebase.auth.FirebaseAuth
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { FirebaseAuth.getInstance() }
    singleOf(::FirebaseAuthDataSourceImpl) bind FirebaseAuthDataSource::class
    singleOf(::FirebaseAuthRepository) bind AuthenticationRepository::class
}
