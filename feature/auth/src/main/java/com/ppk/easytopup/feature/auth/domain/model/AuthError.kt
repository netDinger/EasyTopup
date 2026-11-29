package com.ppk.easytopup.feature.auth.domain.model

import com.ppk.easytopup.core.common.result.DataError

enum class AuthError : DataError {
    INVALID_CREDENTIALS,
    PHONE_ALREADY_REGISTERED,
    WEAK_PASSWORD,
    INVALID_PHONE,
    INVALID_USERNAME,
    SIGNUP_DISABLED,
    RATE_LIMITED,
    NO_CONNECTION,
    UNKNOWN,
}
