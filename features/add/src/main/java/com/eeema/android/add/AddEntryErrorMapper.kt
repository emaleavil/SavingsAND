package com.eeema.android.add

import com.eeema.android.domain.model.SaveTransactionError
import com.eeema.android.domain.model.SaveTransactionException

internal fun SaveTransactionError.toAddEntryError(): AddEntryError = when (this) {
    SaveTransactionError.Unauthenticated -> AddEntryError.Unauthenticated
    SaveTransactionError.Network -> AddEntryError.Network
    SaveTransactionError.PermissionDenied -> AddEntryError.PermissionDenied
    SaveTransactionError.Unknown -> AddEntryError.Unknown
}

internal fun Throwable.toAddEntryError(): AddEntryError {
    val error = (this as? SaveTransactionException)?.error
    return error?.toAddEntryError() ?: AddEntryError.Unknown
}
