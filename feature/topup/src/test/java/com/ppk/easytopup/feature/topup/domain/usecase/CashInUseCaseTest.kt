package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CashInUseCaseTest {

    @Test
    fun increasesBalanceByTenThousand() = runTest {
        val repository = FakeBalanceRepository(current = 500_000L)
        val result = CashInUseCase(repository)()

        assertTrue(result is DataResult.Success)
        assertEquals(510_000L, (result as DataResult.Success).data.balanceMmk)
        assertEquals(510_000L, repository.cached)
    }

    @Test
    fun rejectsWhenAlreadyAtWalletLimit() = runTest {
        val repository = FakeBalanceRepository(current = CashInUseCase.MAX_WALLET_BALANCE_MMK)
        val result = CashInUseCase(repository)()

        assertEquals(DataResult.Error(CashInError.WalletLimitReached), result)
        assertEquals(CashInUseCase.MAX_WALLET_BALANCE_MMK, repository.cached)
    }

    @Test
    fun capsIncreaseAtWalletLimit() = runTest {
        val repository = FakeBalanceRepository(current = 995_000L)
        val result = CashInUseCase(repository)()

        assertTrue(result is DataResult.Success)
        assertEquals(CashInUseCase.MAX_WALLET_BALANCE_MMK, (result as DataResult.Success).data.balanceMmk)
    }

    private class FakeBalanceRepository(
        current: Long,
    ) : UserBalanceRepository {
        private val balance = MutableStateFlow(
            UserBalance(balanceMmk = current, syncedAtMillis = 0L),
        )
        var cached: Long = current
            private set

        override fun observeBalance(): Flow<UserBalance?> = balance

        override suspend fun refresh(): DataResult<UserBalance, DataError> =
            DataResult.Success(balance.value!!)

        override suspend fun cacheConfirmedBalance(balanceMmk: Long) {
            cached = balanceMmk
            balance.value = UserBalance(balanceMmk = balanceMmk, syncedAtMillis = 1L)
        }
    }
}
