package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository
import kotlinx.coroutines.flow.first

sealed interface CashInError : DataError {
    data object WalletLimitReached : CashInError
    data object NoSession : CashInError
}

class CashInUseCase(
    private val repository: UserBalanceRepository,
) {
    suspend operator fun invoke(amountMmk: Long = CASH_IN_AMOUNT_MMK): DataResult<UserBalance, CashInError> {
        val current = repository.observeBalance().first()?.balanceMmk ?: 0L
        if (current >= MAX_WALLET_BALANCE_MMK) {
            return DataResult.Error(CashInError.WalletLimitReached)
        }
        val next = (current + amountMmk).coerceAtMost(MAX_WALLET_BALANCE_MMK)
        if (next == current) {
            return DataResult.Error(CashInError.WalletLimitReached)
        }
        return try {
            repository.cacheConfirmedBalance(next)
            DataResult.Success(UserBalance(balanceMmk = next, syncedAtMillis = System.currentTimeMillis()))
        } catch (_: Exception) {
            DataResult.Error(CashInError.NoSession)
        }
    }

    companion object {
        const val CASH_IN_AMOUNT_MMK = 10_000L
        const val MAX_WALLET_BALANCE_MMK = 999_999L
    }
}
