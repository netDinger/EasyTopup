package com.ppk.easytopup.feature.auth.data.provider

import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.feature.auth.domain.model.AuthState
import com.ppk.easytopup.feature.auth.domain.repository.AuthSessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class SessionCurrentUserProvider(
    repository: AuthSessionRepository,
    scope: CoroutineScope,
) : CurrentUserProvider {
    private val authenticatedUser = repository.authState
        .map { (it as? AuthState.Authenticated)?.user }
        .distinctUntilChanged()
        .stateIn(
            scope,
            SharingStarted.Eagerly,
            (repository.authState.value as? AuthState.Authenticated)?.user,
        )

    override val userId: StateFlow<String?> = authenticatedUser
        .map { it?.id }
        .stateIn(scope, SharingStarted.Eagerly, authenticatedUser.value?.id)

    override val username: StateFlow<String?> = authenticatedUser
        .map { it?.username }
        .stateIn(scope, SharingStarted.Eagerly, authenticatedUser.value?.username)
}
