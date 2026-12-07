package com.eeema.android.login

import com.eeema.android.domain.model.AuthenticationError
import com.eeema.android.domain.model.AuthenticationException

internal fun AuthenticationError.toLoginError(): LoginError = when (this) {
    AuthenticationError.InvalidEmail -> LoginError.InvalidEmail
    AuthenticationError.InvalidCredentials -> LoginError.InvalidCredentials
    AuthenticationError.UserDisabled -> LoginError.UserDisabled
    AuthenticationError.EmailAlreadyInUse -> LoginError.EmailAlreadyInUse
    AuthenticationError.WeakPassword -> LoginError.WeakPassword
    AuthenticationError.TooManyRequests -> LoginError.TooManyRequests
    AuthenticationError.OperationNotAllowed -> LoginError.OperationNotAllowed
    AuthenticationError.Network -> LoginError.Network
    AuthenticationError.Unknown -> LoginError.Unknown
}

internal fun Throwable.toLoginError(): LoginError {
    val error = (this as? AuthenticationException)?.error
    return error?.toLoginError() ?: LoginError.Unknown
}
