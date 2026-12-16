package com.eeema.android.add.di

import com.eeema.android.add.AddEntryViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val addModule = module {
    viewModelOf(::AddEntryViewModel)
}
