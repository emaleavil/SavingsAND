package com.eeema.android.login

import androidx.annotation.StringRes

internal sealed class LoginError(@get:StringRes val messageRes: Int) {
    data object InvalidEmail : LoginError(R.string.login_error_invalid_email)
    data object InvalidCredentials : LoginError(R.string.login_error_invalid_credentials)
    data object UserDisabled : LoginError(R.string.login_error_user_disabled)
    data object EmailAlreadyInUse : LoginError(R.string.login_error_email_already_in_use)
    data object WeakPassword : LoginError(R.string.login_error_weak_password)
    data object TooManyRequests : LoginError(R.string.login_error_too_many_requests)
    data object OperationNotAllowed : LoginError(R.string.login_error_operation_not_allowed)
    data object Network : LoginError(R.string.login_error_network)
    data object Unknown : LoginError(R.string.login_error_unknown)
}
