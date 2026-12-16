package com.eeema.android.data.transactions

import com.eeema.android.domain.model.SaveTransactionError
import com.eeema.android.domain.model.SaveTransactionException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException

internal fun Throwable.toSaveTransactionError(): SaveTransactionError = when (this) {
    is SaveTransactionException -> error
    is FirebaseNetworkException -> SaveTransactionError.Network
    is DatabaseException -> {
        val code = runCatching { DatabaseError.fromException(this).code }.getOrNull()
        when (code) {
            DatabaseError.PERMISSION_DENIED -> SaveTransactionError.PermissionDenied
            DatabaseError.DISCONNECTED,
            DatabaseError.NETWORK_ERROR,
            DatabaseError.UNAVAILABLE,
                -> SaveTransactionError.Network

            else -> SaveTransactionError.Unknown
        }
    }

    else -> SaveTransactionError.Unknown
}
