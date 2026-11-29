package com.ppk.easytopup.feature.auth.presentation.components

import androidx.annotation.StringRes
import com.ppk.easytopup.feature.auth.R
import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.model.PasswordConfirmationValidation
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation
import com.ppk.easytopup.feature.auth.domain.model.UsernameValidation

@StringRes
internal fun AuthError.messageRes(): Int = when (this) {
    AuthError.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
    AuthError.PHONE_ALREADY_REGISTERED -> R.string.auth_error_phone_registered
    AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
    AuthError.INVALID_PHONE -> R.string.auth_error_invalid_phone
    AuthError.INVALID_USERNAME -> R.string.auth_error_username_invalid
    AuthError.SIGNUP_DISABLED -> R.string.auth_error_signup_disabled
    AuthError.RATE_LIMITED -> R.string.auth_error_rate_limited
    AuthError.NO_CONNECTION -> R.string.auth_error_no_connection
    AuthError.UNKNOWN -> R.string.auth_error_unknown
}

@StringRes
internal fun UsernameValidation.messageRes(): Int? = when (this) {
    UsernameValidation.VALID -> null
    UsernameValidation.EMPTY -> R.string.auth_error_username_empty
    UsernameValidation.INVALID -> R.string.auth_error_username_invalid
}

@StringRes
internal fun PhoneValidation.messageRes(): Int? = when (this) {
    PhoneValidation.VALID -> null
    PhoneValidation.EMPTY -> R.string.auth_error_phone_empty
    PhoneValidation.INVALID -> R.string.auth_error_phone_invalid
}

@StringRes
internal fun PasswordValidation.messageRes(): Int? = when (this) {
    PasswordValidation.VALID -> null
    PasswordValidation.EMPTY -> R.string.auth_error_password_empty
    PasswordValidation.TOO_SHORT -> R.string.auth_error_password_short
}

@StringRes
internal fun PasswordConfirmationValidation.messageRes(): Int? = when (this) {
    PasswordConfirmationValidation.VALID -> null
    PasswordConfirmationValidation.EMPTY -> R.string.auth_error_confirm_empty
    PasswordConfirmationValidation.MISMATCH -> R.string.auth_error_confirm_mismatch
}
