package com.ppk.easytopup.feature.auth.domain.usecase

import com.ppk.easytopup.feature.auth.domain.repository.AuthSessionRepository

/**
 * Clears the local session only. User-scoped Room history and wallet prefs stay on device
 * so the same account sees them again after sign-in.
 */
class SignOutUseCase(
    private val repository: AuthSessionRepository,
) {
    suspend operator fun invoke() {
        repository.signOut()
    }
}
