package com.eeema.android.domain.usecases

import com.eeema.android.domain.repository.AuthenticationRepository

class LogoutUseCase(
    private val repository: AuthenticationRepository,
) {

    suspend operator fun invoke(): Result<Unit> = runCatching {
        repository.logout()
    }
}
