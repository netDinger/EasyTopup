package com.ppk.easytopup.feature.auth.data.repository

import com.ppk.easytopup.feature.auth.data.local.LocalUserDao
import com.ppk.easytopup.feature.auth.domain.model.AuthState
import com.ppk.easytopup.feature.auth.domain.model.AuthUser
import com.ppk.easytopup.feature.auth.domain.repository.AuthSessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class LocalAuthSessionRepository(
    private val sessionStore: LocalSessionStore,
    private val userDao: LocalUserDao,
    scope: CoroutineScope,
) : AuthSessionRepository {

    override val authState: StateFlow<AuthState> = sessionStore.session
        .map { session ->
            if (session == null) {
                AuthState.Unauthenticated
            } else {
                AuthState.Authenticated(
                    AuthUser(
                        id = session.userId,
                        phoneNumber = session.phoneNumber,
                        username = session.username.takeIf { it.isNotBlank() },
                    ),
                )
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, AuthState.Initializing)

    init {
        scope.launch { backfillUsernameIfNeeded() }
    }

    private suspend fun backfillUsernameIfNeeded() {
        val session = sessionStore.session.first() ?: return
        if (session.username.isNotBlank()) return
        val user = userDao.findById(session.userId) ?: return
        sessionStore.setSession(
            userId = user.id,
            phoneNumber = user.phoneNumber,
            username = user.username,
        )
    }

    override suspend fun signOut() {
        sessionStore.clear()
    }
}
