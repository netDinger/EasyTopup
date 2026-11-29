package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import com.ppk.easytopup.feature.topup.domain.repository.IspPrefixRepository
import kotlinx.coroutines.flow.Flow

class ObserveIspPrefixesUseCase(private val repository: IspPrefixRepository) {
    operator fun invoke(): Flow<List<IspPrefix>> = repository.observePrefixes()
}
