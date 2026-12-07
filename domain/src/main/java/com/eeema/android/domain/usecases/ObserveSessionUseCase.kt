package com.eeema.android.domain.usecases

import com.eeema.android.domain.model.User
import com.eeema.android.domain.repository.AuthenticationRepository
import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase(
    private val repository: AuthenticationRepository,
) {

    operator fun invoke(): Flow<User?> = repository.currentUser
}
