package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserBalanceUseCase(private val repository: UserBalanceRepository) {
    operator fun invoke(): Flow<UserBalance?> = repository.observeBalance()
}
