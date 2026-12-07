package com.eeema.android.domain.repository

import com.eeema.android.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthenticationRepository {

    val currentUser: Flow<User?>

    suspend fun access(email: String, password: String)

    suspend fun register(email: String, password: String)

    suspend fun logout()
}
