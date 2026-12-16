package com.eeema.android.add

import androidx.annotation.StringRes

internal sealed class AddEntryError(@get:StringRes val messageRes: Int) {
    data object Unauthenticated : AddEntryError(R.string.add_entry_error_unauthenticated)
    data object Network : AddEntryError(R.string.add_entry_error_network)
    data object PermissionDenied : AddEntryError(R.string.add_entry_error_permission_denied)
    data object Unknown : AddEntryError(R.string.add_entry_error_unknown)
}
