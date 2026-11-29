package com.ppk.easytopup.shared.trnx.domain.usecase

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxPageSync
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository

class SyncTrnxPageUseCase(private val repository: TrnxRepository) {
    suspend operator fun invoke(query: TrnxQuery, pageIndex: Int): DataResult<TrnxPageSync, DataError> =
        repository.syncPage(query, pageIndex.coerceAtLeast(0))
}
