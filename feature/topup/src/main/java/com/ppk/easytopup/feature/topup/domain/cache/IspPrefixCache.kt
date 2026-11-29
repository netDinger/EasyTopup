package com.ppk.easytopup.feature.topup.domain.cache

import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import kotlinx.coroutines.flow.Flow

interface IspPrefixCache {
    fun observePrefixes(): Flow<List<IspPrefix>>
    suspend fun getPrefixes(): List<IspPrefix>
    suspend fun replacePrefixes(prefixes: List<IspPrefix>)
}
