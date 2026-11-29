package com.ppk.easytopup.feature.topup.domain.repository

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import kotlinx.coroutines.flow.Flow

interface UserBalanceRepository {
    fun observeBalance(): Flow<UserBalance?>
    suspend fun refresh(): DataResult<UserBalance, DataError>
    suspend fun cacheConfirmedBalance(balanceMmk: Long)
}
