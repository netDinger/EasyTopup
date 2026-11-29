package com.ppk.easytopup.feature.auth

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.model.CredentialsValidator
import com.ppk.easytopup.feature.auth.domain.model.PasswordConfirmationValidation
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation
import com.ppk.easytopup.feature.auth.domain.model.UsernameValidation
import com.ppk.easytopup.feature.auth.domain.repository.AuthRepository
import com.ppk.easytopup.feature.auth.domain.usecase.SignInUseCase
import com.ppk.easytopup.feature.auth.domain.usecase.SignUpUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthCredentialsTest {

    private val repository = FakeAuthRepository()

    @Test
    fun phonePasswordAndUsernameValidation() {
        assertEquals(PhoneValidation.EMPTY, CredentialsValidator.validatePhone("  "))
        assertEquals(PhoneValidation.INVALID, CredentialsValidator.validatePhone("09123"))
        assertEquals(PhoneValidation.VALID, CredentialsValidator.validatePhone(" 09 123 456 789 "))
        assertEquals("09123456789", CredentialsValidator.normalizePhone("+959123456789"))
        assertEquals(PasswordValidation.TOO_SHORT, CredentialsValidator.validatePassword("12345"))
        assertEquals(PasswordValidation.VALID, CredentialsValidator.validatePassword("123456"))
        assertEquals(
            PasswordConfirmationValidation.MISMATCH,
            CredentialsValidator.validateConfirmation("abcdef", "abcdeg"),
        )
        assertEquals(UsernameValidation.EMPTY, CredentialsValidator.validateUsername("  "))
        assertEquals(UsernameValidation.INVALID, CredentialsValidator.validateUsername("ab"))
        assertEquals(UsernameValidation.INVALID, CredentialsValidator.validateUsername("bad@name"))
        assertEquals(UsernameValidation.VALID, CredentialsValidator.validateUsername("Pyae Phyo"))
    }

    @Test
    fun signInNormalizesPhoneAndRejectsInvalidInputBeforeBackend() = runTest {
        assertEquals(
            DataResult.Error(AuthError.INVALID_PHONE),
            SignInUseCase(repository)("bad", "secret"),
        )
        assertTrue(repository.signIns.isEmpty())

        SignInUseCase(repository)(" 09-123-456-789 ", "secret")

        assertEquals(listOf("09123456789" to "secret"), repository.signIns)
    }

    @Test
    fun signUpEnforcesUsernameAndPassword() = runTest {
        assertEquals(
            DataResult.Error(AuthError.INVALID_USERNAME),
            SignUpUseCase(repository)("09123456789", "123456", "ab"),
        )
        assertEquals(
            DataResult.Error(AuthError.WEAK_PASSWORD),
            SignUpUseCase(repository)("09123456789", "123", "Aung Thiha"),
        )
        assertEquals(
            DataResult.Success(Unit),
            SignUpUseCase(repository)("09 123 456 789", "123456", "Aung Thiha"),
        )
        assertEquals(listOf(Triple("09123456789", "123456", "Aung Thiha")), repository.signUps)
    }

    private class FakeAuthRepository : AuthRepository {
        val signIns = mutableListOf<Pair<String, String>>()
        val signUps = mutableListOf<Triple<String, String, String>>()

        override suspend fun signIn(
            phoneNumber: String,
            password: String,
        ): DataResult<Unit, AuthError> {
            signIns += phoneNumber to password
            return DataResult.Success(Unit)
        }

        override suspend fun signUp(
            phoneNumber: String,
            password: String,
            username: String,
        ): DataResult<Unit, AuthError> {
            signUps += Triple(phoneNumber, password, username)
            return DataResult.Success(Unit)
        }
    }
}
