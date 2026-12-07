package com.eeema.android.login

import com.eeema.android.domain.model.AuthenticationError
import com.eeema.android.domain.model.AuthenticationException
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginErrorMapperTest {

    @Test
    fun `maps invalid email`() {
        assertEquals(LoginError.InvalidEmail, AuthenticationError.InvalidEmail.toLoginError())
    }

    @Test
    fun `maps invalid credentials`() {
        assertEquals(
            LoginError.InvalidCredentials,
            AuthenticationError.InvalidCredentials.toLoginError(),
        )
    }

    @Test
    fun `maps disabled user`() {
        assertEquals(LoginError.UserDisabled, AuthenticationError.UserDisabled.toLoginError())
    }

    @Test
    fun `maps email already in use`() {
        assertEquals(
            LoginError.EmailAlreadyInUse,
            AuthenticationError.EmailAlreadyInUse.toLoginError(),
        )
    }

    @Test
    fun `maps weak password`() {
        assertEquals(LoginError.WeakPassword, AuthenticationError.WeakPassword.toLoginError())
    }

    @Test
    fun `maps too many requests`() {
        assertEquals(LoginError.TooManyRequests, AuthenticationError.TooManyRequests.toLoginError())
    }

    @Test
    fun `maps operation not allowed`() {
        assertEquals(
            LoginError.OperationNotAllowed,
            AuthenticationError.OperationNotAllowed.toLoginError(),
        )
    }

    @Test
    fun `maps network`() {
        assertEquals(LoginError.Network, AuthenticationError.Network.toLoginError())
    }

    @Test
    fun `maps unknown`() {
        assertEquals(LoginError.Unknown, AuthenticationError.Unknown.toLoginError())
    }

    @Test
    fun `maps authentication exception to its error`() {
        val exception = AuthenticationException(AuthenticationError.Network)
        assertEquals(LoginError.Network, exception.toLoginError())
    }

    @Test
    fun `falls back to unknown for unexpected exceptions`() {
        assertEquals(LoginError.Unknown, IllegalStateException("boom").toLoginError())
    }
}
