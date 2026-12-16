package com.eeema.android.domain.repository

import com.eeema.android.domain.model.NewTransaction

interface TransactionRepository {
    suspend fun save(transaction: NewTransaction): Result<Unit>
}
