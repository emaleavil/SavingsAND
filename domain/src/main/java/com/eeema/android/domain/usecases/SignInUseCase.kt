package com.eeema.android.domain.usecases

import com.eeema.android.domain.repository.AuthenticationRepository

class SignInUseCase(
    private val repository: AuthenticationRepository,
) {

    suspend operator fun invoke(email: String, password: String): Result<Unit> = runCatching {
        repository.access(email, password)
    }
}
