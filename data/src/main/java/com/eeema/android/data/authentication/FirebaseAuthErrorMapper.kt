package com.eeema.android.data.authentication

import com.eeema.android.domain.model.AuthenticationError
import com.eeema.android.domain.model.AuthenticationException
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException

internal fun FirebaseException.toAuthenticationException(): AuthenticationException = when (this) {
    is FirebaseNetworkException -> AuthenticationException(AuthenticationError.Network, this)
    is FirebaseAuthException -> AuthenticationException(errorCode.toAuthenticationError(), this)
    else -> AuthenticationException(AuthenticationError.Unknown, this)
}

private fun String?.toAuthenticationError(): AuthenticationError = when (this) {
    "ERROR_INVALID_EMAIL" -> AuthenticationError.InvalidEmail

    "ERROR_WRONG_PASSWORD",
    "ERROR_INVALID_CREDENTIAL",
    "ERROR_INVALID_LOGIN_CREDENTIALS",
    "ERROR_USER_NOT_FOUND",
        -> AuthenticationError.InvalidCredentials

    "ERROR_USER_DISABLED" -> AuthenticationError.UserDisabled

    "ERROR_EMAIL_ALREADY_IN_USE",
    "ERROR_CREDENTIAL_ALREADY_IN_USE",
    "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL",
        -> AuthenticationError.EmailAlreadyInUse

    "ERROR_WEAK_PASSWORD",
    "ERROR_PASSWORD_DOES_NOT_MEET_REQUIREMENTS",
        -> AuthenticationError.WeakPassword

    "ERROR_TOO_MANY_REQUESTS",
    "ERROR_QUOTA_EXCEEDED",
        -> AuthenticationError.TooManyRequests

    "ERROR_OPERATION_NOT_ALLOWED" -> AuthenticationError.OperationNotAllowed

    "ERROR_NETWORK_REQUEST_FAILED" -> AuthenticationError.Network

    else -> AuthenticationError.Unknown
}
