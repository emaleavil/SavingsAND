package com.eeema.android.domain.model

sealed interface SaveTransactionError {
    data object Unauthenticated : SaveTransactionError
    data object Network : SaveTransactionError
    data object PermissionDenied : SaveTransactionError
    data object Unknown : SaveTransactionError
}
