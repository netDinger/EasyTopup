package com.ppk.easytopup.shared.trnx.domain.usecase

import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository

class EnsureDemoTrnxSamplesUseCase(private val repository: TrnxRepository) {
    suspend operator fun invoke() = repository.ensureDemoStatusSamples()
}
