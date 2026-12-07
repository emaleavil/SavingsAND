package com.eeema.android.data.authentication

import com.eeema.android.data.authentication.datasource.FirebaseAuthDataSource
import com.eeema.android.domain.model.User
import com.eeema.android.domain.repository.AuthenticationRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class FirebaseAuthRepository(
    private val dataSource: FirebaseAuthDataSource,
) : AuthenticationRepository {

    override val currentUser: Flow<User?> = dataSource.currentUser.map { it?.toDomainUser() }

    override suspend fun access(email: String, password: String) {
        runAuth { dataSource.signInWithEmailAndPassword(email, password) }
    }

    override suspend fun register(email: String, password: String) {
        runAuth { dataSource.createUserWithEmailAndPassword(email, password) }
    }

    override suspend fun logout() {
        TODO("Not yet implemented")
    }

    private suspend fun runAuth(block: suspend () -> Unit) {
        try {
            block()
        } catch (exception: FirebaseException) {
            throw exception.toAuthenticationException()
        }
    }
}

private fun FirebaseUser.toDomainUser(): User = User(id = uid, email = email)
