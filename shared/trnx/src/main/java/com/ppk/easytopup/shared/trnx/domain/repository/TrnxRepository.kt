package com.ppk.easytopup.shared.trnx.domain.repository

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery
import kotlinx.coroutines.flow.Flow

/** Result of synchronizing one remote history page into the local cache. */
data class TrnxPageSync(
    val fetchedCount: Int,
    val hasMore: Boolean,
)

/**
 * The signed-in user's transactions. Room is the source of truth for the UI; remote reads are
 * scoped by the session + RLS and never pass a user id.
 */
interface TrnxRepository {
    fun observeNewest(limit: Int = 20): Flow<List<Trnx>>

    fun observeHistory(query: TrnxQuery, limit: Int): Flow<List<Trnx>>

    fun observeCount(query: TrnxQuery): Flow<Int>

    fun observeById(id: String): Flow<Trnx?>

    /** Fetches page [pageIndex] (0-based, [TrnxQuery.PAGE_SIZE] rows) and caches it. */
    suspend fun syncPage(query: TrnxQuery, pageIndex: Int): DataResult<TrnxPageSync, DataError>

    /**
     * Seeds a few Pending/Failed rows locally when the cache has only SUCCESS (coding-test demo).
     * Idempotent via stable demo ids.
     */
    suspend fun ensureDemoStatusSamples()

    suspend fun saveConfirmed(trnx: Trnx)

    suspend fun clearCache()
}
