package com.eeema.android.data.authentication.datasource

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

internal interface FirebaseAuthDataSource {

    val currentUser: Flow<FirebaseUser?>

    suspend fun signInWithEmailAndPassword(email: String, password: String)

    suspend fun createUserWithEmailAndPassword(email: String, password: String)

    suspend fun signOut()
}
