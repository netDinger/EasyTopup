package com.ppk.easytopup.feature.topup.data.repository

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.data.local.LocalTopupDataSource
import com.ppk.easytopup.feature.topup.data.local.LocalTopupException
import com.ppk.easytopup.feature.topup.domain.model.TopupError
import com.ppk.easytopup.feature.topup.domain.model.TopupReceipt
import com.ppk.easytopup.feature.topup.domain.model.TopupRequest
import com.ppk.easytopup.feature.topup.domain.repository.CompleteTopupRepository
import kotlinx.coroutines.CancellationException

internal class CompleteTopupRepositoryImpl(
    private val local: LocalTopupDataSource,
) : CompleteTopupRepository {

    override suspend fun submit(request: TopupRequest): DataResult<TopupReceipt, TopupError> =
        try {
            DataResult.Success(local.submitLocal(request))
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (localError: LocalTopupException) {
            DataResult.Error(localError.error)
        } catch (_: Throwable) {
            DataResult.Error(TopupError.Unknown)
        }
}
