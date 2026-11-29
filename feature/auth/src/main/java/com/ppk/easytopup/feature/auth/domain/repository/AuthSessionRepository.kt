package com.ppk.easytopup.feature.auth.domain.repository

import com.ppk.easytopup.feature.auth.domain.model.AuthState
import kotlinx.coroutines.flow.StateFlow

interface AuthSessionRepository {
    val authState: StateFlow<AuthState>
    suspend fun signOut()
}
