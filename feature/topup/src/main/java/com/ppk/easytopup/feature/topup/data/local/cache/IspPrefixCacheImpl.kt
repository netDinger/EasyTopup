package com.ppk.easytopup.feature.topup.data.local.cache

import com.ppk.easytopup.feature.topup.data.local.dao.IspPrefixDao
import com.ppk.easytopup.feature.topup.data.mapper.toDomainOrNull
import com.ppk.easytopup.feature.topup.data.mapper.toEntity
import com.ppk.easytopup.feature.topup.domain.cache.IspPrefixCache
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class IspPrefixCacheImpl(
    private val dao: IspPrefixDao,
) : IspPrefixCache {

    override fun observePrefixes(): Flow<List<IspPrefix>> =
        dao.observeAll().map { rows -> rows.mapNotNull { it.toDomainOrNull() } }

    override suspend fun getPrefixes(): List<IspPrefix> =
        dao.getAll().mapNotNull { it.toDomainOrNull() }

    override suspend fun replacePrefixes(prefixes: List<IspPrefix>) {
        dao.replaceAll(prefixes.map { it.toEntity() })
    }
}
