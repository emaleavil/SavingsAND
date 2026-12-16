package com.eeema.android.data.transactions.datasource

import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

internal class FirebaseTransactionDataSourceImpl(
    private val database: DatabaseReference,
) : FirebaseTransactionDataSource {

    override suspend fun saveTransaction(
        uid: String,
        monthKey: String,
        transactionId: String,
        payload: Map<String, Any?>,
    ) {
        database
            .child(USERS_NODE)
            .child(uid)
            .child(MONTHS_NODE)
            .child(monthKey)
            .child(TRANSACTIONS_NODE)
            .child(transactionId)
            .setValue(payload)
            .await()
    }

    private companion object {
        const val USERS_NODE = "users"
        const val MONTHS_NODE = "months"
        const val TRANSACTIONS_NODE = "transactions"
    }
}
