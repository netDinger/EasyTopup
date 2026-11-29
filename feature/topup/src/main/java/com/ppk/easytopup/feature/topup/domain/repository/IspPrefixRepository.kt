package com.ppk.easytopup.feature.topup.domain.repository

import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import kotlinx.coroutines.flow.Flow

interface IspPrefixRepository {
    fun observePrefixes(): Flow<List<IspPrefix>>
    fun startLaunchRefresh()
    fun retryRefresh()
}
