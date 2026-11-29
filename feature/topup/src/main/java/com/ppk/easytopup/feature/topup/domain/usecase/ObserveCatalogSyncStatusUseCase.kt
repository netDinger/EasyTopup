package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.model.CatalogSyncStatus
import com.ppk.easytopup.feature.topup.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveCatalogSyncStatusUseCase(private val repository: CatalogRepository) {
    operator fun invoke(): StateFlow<CatalogSyncStatus> = repository.syncStatus
}
