package com.ppk.easytopup.feature.auth.presentation.states

import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.model.CredentialsValidator
import com.ppk.easytopup.feature.auth.domain.model.PasswordConfirmationValidation
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation
import com.ppk.easytopup.feature.auth.domain.model.UsernameValidation

data class RegisterUiState(
    val username: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val showValidation: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: AuthError? = null,
) {
    val usernameValidation: UsernameValidation get() = CredentialsValidator.validateUsername(username)
    val phoneValidation: PhoneValidation get() = CredentialsValidator.validatePhone(phoneNumber)
    val passwordValidation: PasswordValidation get() = CredentialsValidator.validatePassword(password)
    val confirmationValidation: PasswordConfirmationValidation
        get() = CredentialsValidator.validateConfirmation(password, confirmPassword)
    val isFormValid: Boolean
        get() = usernameValidation == UsernameValidation.VALID &&
            phoneValidation == PhoneValidation.VALID &&
            passwordValidation == PasswordValidation.VALID &&
            confirmationValidation == PasswordConfirmationValidation.VALID
}
