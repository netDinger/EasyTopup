package com.ppk.easytopup.shared.trnx.domain.usecase

import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository
import kotlinx.coroutines.flow.Flow

class ObserveTrnxUseCase(private val repository: TrnxRepository) {
    operator fun invoke(trnxId: String): Flow<Trnx?> = repository.observeById(trnxId)
}
