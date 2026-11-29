package com.ppk.easytopup.feature.auth.presentation.states

import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.model.CredentialsValidator
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation

data class LoginUiState(
    val phoneNumber: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val showValidation: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: AuthError? = null,
) {
    val phoneValidation: PhoneValidation get() = CredentialsValidator.validatePhone(phoneNumber)
    val passwordValidation: PasswordValidation
        get() = if (password.isEmpty()) PasswordValidation.EMPTY else PasswordValidation.VALID
}
