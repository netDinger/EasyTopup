package com.ppk.easytopup.shared.trnx.domain.usecase

import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository
import kotlinx.coroutines.flow.Flow

class ObserveTrnxCountUseCase(private val repository: TrnxRepository) {
    operator fun invoke(query: TrnxQuery): Flow<Int> = repository.observeCount(query)
}
