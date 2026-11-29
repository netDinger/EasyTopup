package com.ppk.easytopup.feature.topup.data.repository

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.core.common.result.LocalError
import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.core.prefs.CachedUserBalance
import com.ppk.easytopup.core.prefs.UserPrefs
import com.ppk.easytopup.feature.topup.data.remote.service.TopupRemoteService
import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
internal class UserBalanceRepositoryImpl(
    private val remote: TopupRemoteService,
    private val preferences: UserPrefs,
    private val currentUser: CurrentUserProvider,
    private val clock: () -> Long = System::currentTimeMillis,
) : UserBalanceRepository {

    override fun observeBalance(): Flow<UserBalance?> =
        currentUser.userId.flatMapLatest { userId ->
            if (userId == null) {
                flowOf(null)
            } else {
                preferences.userBalance(userId).map { cached ->
                    cached?.let { UserBalance(balanceMmk = it.balanceMmk, syncedAtMillis = it.syncedAtMillis) }
                }
            }
        }

    override suspend fun refresh(): DataResult<UserBalance, DataError> {
        val userId = currentUser.userId.value ?: return DataResult.Error(LocalError.NO_ACTIVE_SESSION)
        val remoteBalance = remote.fetchUserBalance()
            ?: return DataResult.Error(LocalError.NO_ACTIVE_SESSION)
        val balance = UserBalance(balanceMmk = remoteBalance.balanceMmk, syncedAtMillis = clock())
        preferences.saveUserBalance(userId, CachedUserBalance(balance.balanceMmk, balance.syncedAtMillis))
        return DataResult.Success(balance)
    }

    override suspend fun cacheConfirmedBalance(balanceMmk: Long) {
        val userId = currentUser.userId.value ?: return
        preferences.saveUserBalance(
            userId,
            CachedUserBalance(balanceMmk = balanceMmk, syncedAtMillis = clock()),
        )
    }
}
