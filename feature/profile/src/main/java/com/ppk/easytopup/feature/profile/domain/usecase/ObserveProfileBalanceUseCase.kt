package com.ppk.easytopup.feature.profile.domain.usecase

import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.core.prefs.UserPrefs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ObserveProfileBalanceUseCase(
    private val prefs: UserPrefs,
    private val currentUser: CurrentUserProvider,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Long?> =
        currentUser.userId.flatMapLatest { userId ->
            if (userId == null) {
                flowOf(null)
            } else {
                prefs.userBalance(userId).map { it?.balanceMmk }
            }
        }
}
