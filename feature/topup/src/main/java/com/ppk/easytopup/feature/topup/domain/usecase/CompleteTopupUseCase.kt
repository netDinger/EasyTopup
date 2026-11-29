package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.TopupError
import com.ppk.easytopup.feature.topup.domain.model.TopupReceipt
import com.ppk.easytopup.feature.topup.domain.model.TopupRequest
import com.ppk.easytopup.feature.topup.domain.repository.CompleteTopupRepository
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import com.ppk.easytopup.shared.trnx.domain.usecase.SaveConfirmedTrnxUseCase

class CompleteTopupUseCase(
    private val completeTopupRepository: CompleteTopupRepository,
    private val userBalanceRepository: UserBalanceRepository,
    private val saveConfirmedTrnx: SaveConfirmedTrnxUseCase,
) {
    suspend operator fun invoke(request: TopupRequest): DataResult<TopupReceipt, TopupError> {
        val result = completeTopupRepository.submit(request)
        // Failed attempts must never appear in History (no transaction id persisted).
        if (result is DataResult.Success && result.data.trnx.status == TrnxStatus.Success) {
            saveConfirmedTrnx(result.data.trnx)
            userBalanceRepository.cacheConfirmedBalance(result.data.balanceMmk)
        }
        if (result is DataResult.Error && result.error is TopupError.InsufficientBalance) {
            (result.error as TopupError.InsufficientBalance).balanceMmk?.let {
                userBalanceRepository.cacheConfirmedBalance(it)
            }
        }
        return result
    }
}
