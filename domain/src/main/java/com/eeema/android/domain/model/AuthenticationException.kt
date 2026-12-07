package com.eeema.android.domain.model

class AuthenticationException(
    val error: AuthenticationError,
    cause: Throwable? = null,
) : Exception(cause)
