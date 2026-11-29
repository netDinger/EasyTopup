package com.ppk.easytopup.shared.trnx.data.remote.service

import com.ppk.easytopup.shared.trnx.data.remote.response.TrnxDto
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery

/** No remote history sync — Room is the only store. */
internal class LocalTrnxRemoteService : TrnxRemoteService {
    override suspend fun fetch(query: TrnxQuery, limit: Int, offset: Int): List<TrnxDto> = emptyList()
}
