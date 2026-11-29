package com.ppk.easytopup.feature.auth.domain.usecase

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.model.CredentialsValidator
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation
import com.ppk.easytopup.feature.auth.domain.repository.AuthRepository

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(phoneNumber: String, password: String): DataResult<Unit, AuthError> {
        if (CredentialsValidator.validatePhone(phoneNumber) != PhoneValidation.VALID) {
            return DataResult.Error(AuthError.INVALID_PHONE)
        }
        if (password.isEmpty()) return DataResult.Error(AuthError.INVALID_CREDENTIALS)
        return repository.signIn(CredentialsValidator.normalizePhone(phoneNumber), password)
    }
}
