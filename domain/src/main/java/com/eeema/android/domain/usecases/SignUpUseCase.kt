package com.eeema.android.domain.usecases

import com.eeema.android.domain.repository.AuthenticationRepository

class SignUpUseCase(
    private val repository: AuthenticationRepository,
) {

    suspend operator fun invoke(email: String, password: String): Result<Unit> = runCatching {
        repository.register(email, password)
    }
}
