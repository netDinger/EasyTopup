package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.repository.IspPrefixRepository

class SyncIspPrefixesUseCase(private val repository: IspPrefixRepository) {
    operator fun invoke(retry: Boolean = false) {
        if (retry) repository.retryRefresh() else repository.startLaunchRefresh()
    }
}
