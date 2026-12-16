package com.eeema.android.data.transactions.datasource

internal interface FirebaseTransactionDataSource {
    suspend fun saveTransaction(
        uid: String,
        monthKey: String,
        transactionId: String,
        payload: Map<String, Any?>,
    )
}
