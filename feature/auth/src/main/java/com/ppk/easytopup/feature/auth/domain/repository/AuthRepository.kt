package com.ppk.easytopup.feature.auth.domain.repository

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.auth.domain.model.AuthError

interface AuthRepository {
    suspend fun signIn(phoneNumber: String, password: String): DataResult<Unit, AuthError>
    suspend fun signUp(
        phoneNumber: String,
        password: String,
        username: String,
    ): DataResult<Unit, AuthError>
}
