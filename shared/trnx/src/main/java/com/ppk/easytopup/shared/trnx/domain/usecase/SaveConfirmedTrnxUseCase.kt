package com.ppk.easytopup.shared.trnx.domain.usecase

import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository

class SaveConfirmedTrnxUseCase(private val repository: TrnxRepository) {
    suspend operator fun invoke(trnx: Trnx) = repository.saveConfirmed(trnx)
}
