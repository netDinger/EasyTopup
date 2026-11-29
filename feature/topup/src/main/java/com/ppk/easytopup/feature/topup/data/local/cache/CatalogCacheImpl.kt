package com.ppk.easytopup.feature.topup.data.local.cache

import com.ppk.easytopup.feature.topup.data.local.dao.IspDao
import com.ppk.easytopup.feature.topup.data.local.dao.TopupPlanDao
import com.ppk.easytopup.feature.topup.data.mapper.toDomain
import com.ppk.easytopup.feature.topup.data.mapper.toEntities
import com.ppk.easytopup.feature.topup.domain.cache.CatalogCache
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class CatalogCacheImpl(
    private val ispDao: IspDao,
    private val planDao: TopupPlanDao,
) : CatalogCache {

    override fun observeCatalog(): Flow<List<IspCatalog>> =
        ispDao.observeWithPlans().map { rows -> rows.mapNotNull { it.toDomain() } }

    override suspend fun replaceCatalog(catalog: List<IspCatalog>) {
        val entities = catalog.map { it.toEntities() }
        // Deleting ISPs cascades topup_plans via FK.
        ispDao.deleteAll()
        ispDao.insertAll(entities.map { it.first })
        planDao.insertAll(entities.flatMap { it.second })
    }
}
