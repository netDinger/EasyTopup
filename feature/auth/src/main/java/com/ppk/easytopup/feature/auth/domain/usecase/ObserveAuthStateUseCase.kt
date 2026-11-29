package com.ppk.easytopup.feature.auth.domain.usecase

import com.ppk.easytopup.feature.auth.domain.model.AuthState
import com.ppk.easytopup.feature.auth.domain.repository.AuthSessionRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveAuthStateUseCase(private val repository: AuthSessionRepository) {
    operator fun invoke(): StateFlow<AuthState> = repository.authState
}
