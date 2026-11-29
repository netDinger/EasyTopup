package com.ppk.easytopup.feature.topup.domain.repository

import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.TopupError
import com.ppk.easytopup.feature.topup.domain.model.TopupReceipt
import com.ppk.easytopup.feature.topup.domain.model.TopupRequest

interface CompleteTopupRepository {
    suspend fun submit(request: TopupRequest): DataResult<TopupReceipt, TopupError>
}
