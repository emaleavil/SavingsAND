package com.eeema.android.domain.model

sealed interface AuthenticationError {
    data object InvalidEmail : AuthenticationError
    data object InvalidCredentials : AuthenticationError
    data object UserDisabled : AuthenticationError
    data object EmailAlreadyInUse : AuthenticationError
    data object WeakPassword : AuthenticationError
    data object TooManyRequests : AuthenticationError
    data object OperationNotAllowed : AuthenticationError
    data object Network : AuthenticationError
    data object Unknown : AuthenticationError
}
