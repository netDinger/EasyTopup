package com.ppk.easytopup.feature.topup.data.remote.service

import com.ppk.easytopup.feature.topup.data.remote.response.CompleteTopupRequestDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspPrefixDto
import com.ppk.easytopup.feature.topup.data.remote.response.UserBalanceDto

internal interface TopupRemoteService {
    suspend fun fetchCatalog(): List<IspDto>
    suspend fun fetchIspPrefixes(): List<IspPrefixDto>
    suspend fun fetchUserBalance(): UserBalanceDto?
    suspend fun completeTopup(request: CompleteTopupRequestDto): String
}
