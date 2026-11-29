package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository

class RefreshUserBalanceUseCase(private val repository: UserBalanceRepository) {
    suspend operator fun invoke(): DataResult<UserBalance, DataError> = repository.refresh()
}
