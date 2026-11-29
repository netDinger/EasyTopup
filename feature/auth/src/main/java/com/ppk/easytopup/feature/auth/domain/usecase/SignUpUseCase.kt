package com.ppk.easytopup.feature.auth.domain.usecase

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.model.CredentialsValidator
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation
import com.ppk.easytopup.feature.auth.domain.model.UsernameValidation
import com.ppk.easytopup.feature.auth.domain.repository.AuthRepository

class SignUpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        phoneNumber: String,
        password: String,
        username: String,
    ): DataResult<Unit, AuthError> {
        if (CredentialsValidator.validateUsername(username) != UsernameValidation.VALID) {
            return DataResult.Error(AuthError.INVALID_USERNAME)
        }
        if (CredentialsValidator.validatePhone(phoneNumber) != PhoneValidation.VALID) {
            return DataResult.Error(AuthError.INVALID_PHONE)
        }
        if (CredentialsValidator.validatePassword(password) != PasswordValidation.VALID) {
            return DataResult.Error(AuthError.WEAK_PASSWORD)
        }
        return repository.signUp(
            phoneNumber = CredentialsValidator.normalizePhone(phoneNumber),
            password = password,
            username = CredentialsValidator.normalizeUsername(username),
        )
    }
}
