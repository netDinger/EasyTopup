package com.ppk.easytopup.shared.trnx.domain.usecase

import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository
import kotlinx.coroutines.flow.Flow

class ObserveTrnxHistoryUseCase(private val repository: TrnxRepository) {
    /** Emits the first [pageCount] pages of the filtered, sorted history from the local cache. */
    operator fun invoke(query: TrnxQuery, pageCount: Int): Flow<List<Trnx>> =
        repository.observeHistory(query, limit = pageCount.coerceAtLeast(1) * TrnxQuery.PAGE_SIZE)
}
