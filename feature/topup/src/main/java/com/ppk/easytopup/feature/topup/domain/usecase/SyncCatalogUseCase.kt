package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.repository.CatalogRepository

class SyncCatalogUseCase(private val repository: CatalogRepository) {
    operator fun invoke(retry: Boolean = false) {
        if (retry) repository.retryRefresh() else repository.startLaunchRefresh()
    }
}
