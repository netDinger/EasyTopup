package com.ppk.easytopup.feature.topup.domain.cache

import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import kotlinx.coroutines.flow.Flow

interface CatalogCache {
    fun observeCatalog(): Flow<List<IspCatalog>>
    suspend fun replaceCatalog(catalog: List<IspCatalog>)
}
