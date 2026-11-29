package com.ppk.easytopup.shared.trnx.data.remote.service

import com.ppk.easytopup.shared.trnx.data.remote.response.TrnxDto
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery

internal interface TrnxRemoteService {
    suspend fun fetch(query: TrnxQuery, limit: Int, offset: Int): List<TrnxDto>
}
