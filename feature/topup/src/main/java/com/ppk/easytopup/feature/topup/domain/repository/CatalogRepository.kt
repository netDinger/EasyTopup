package com.ppk.easytopup.feature.topup.domain.repository

import com.ppk.easytopup.feature.topup.domain.model.CatalogSyncStatus
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CatalogRepository {
    val syncStatus: StateFlow<CatalogSyncStatus>
    fun observeCatalog(): Flow<List<IspCatalog>>
    fun startLaunchRefresh()
    fun retryRefresh()
}
