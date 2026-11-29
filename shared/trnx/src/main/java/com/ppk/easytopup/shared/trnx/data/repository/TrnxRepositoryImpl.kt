package com.ppk.easytopup.shared.trnx.data.repository

import com.ppk.easytopup.core.common.coroutines.DispatcherProvider
import com.ppk.easytopup.core.common.coroutines.artificialApiDelay
import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.core.common.result.LocalError
import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.core.network.toNetworkError
import com.ppk.easytopup.shared.trnx.data.local.dao.TrnxHistoryDao
import com.ppk.easytopup.shared.trnx.data.mapper.toDomain
import com.ppk.easytopup.shared.trnx.data.mapper.toEntity
import com.ppk.easytopup.shared.trnx.data.remote.service.TrnxRemoteService
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery
import com.ppk.easytopup.shared.trnx.domain.model.TrnxSortOrder
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxPageSync
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
internal class TrnxRepositoryImpl(
    private val dao: TrnxHistoryDao,
    private val remote: TrnxRemoteService,
    private val currentUser: CurrentUserProvider,
    private val dispatchers: DispatcherProvider,
) : TrnxRepository {

    override fun observeNewest(limit: Int): Flow<List<Trnx>> =
        currentUser.userId.flatMapLatest { userId ->
            if (userId == null) {
                flowOf(emptyList())
            } else {
                flow {
                    dao.deleteFailed()
                    emitAll(dao.observeNewest(userId, limit).map { rows -> rows.map { it.toDomain() } })
                }
            }
        }.flowOn(dispatchers.io)

    override fun observeHistory(query: TrnxQuery, limit: Int): Flow<List<Trnx>> =
        currentUser.userId.flatMapLatest { userId ->
            if (userId == null) return@flatMapLatest flowOf(emptyList())
            val filter = query.toLocalFilter()
            flow {
                dao.deleteFailed()
                val source = when (query.sortOrder) {
                    TrnxSortOrder.NEWEST_FIRST -> dao.observeNewestFirst(
                        userId,
                        filter.search,
                        filter.filterByIsp,
                        filter.ispCodes,
                        filter.filterByStatus,
                        filter.statuses,
                        filter.fromMillis,
                        filter.toMillis,
                        limit,
                    )
                    TrnxSortOrder.OLDEST_FIRST -> dao.observeOldestFirst(
                        userId,
                        filter.search,
                        filter.filterByIsp,
                        filter.ispCodes,
                        filter.filterByStatus,
                        filter.statuses,
                        filter.fromMillis,
                        filter.toMillis,
                        limit,
                    )
                }
                emitAll(source.map { rows -> rows.map { it.toDomain() } })
            }
        }.flowOn(dispatchers.io)

    override fun observeCount(query: TrnxQuery): Flow<Int> =
        currentUser.userId.flatMapLatest { userId ->
            if (userId == null) return@flatMapLatest flowOf(0)
            val filter = query.toLocalFilter()
            dao.observeCount(
                userId,
                filter.search,
                filter.filterByIsp,
                filter.ispCodes,
                filter.filterByStatus,
                filter.statuses,
                filter.fromMillis,
                filter.toMillis,
            )
        }.flowOn(dispatchers.io)

    override fun observeById(id: String): Flow<Trnx?> =
        currentUser.userId.flatMapLatest { userId ->
            if (userId == null) {
                flowOf(null)
            } else {
                dao.observeById(userId, id.lowercase()).map { it?.toDomain() }
            }
        }.flowOn(dispatchers.io)

    override suspend fun syncPage(
        query: TrnxQuery,
        pageIndex: Int,
    ): DataResult<TrnxPageSync, DataError> = withContext(dispatchers.io) {
        val userId = currentUser.userId.value ?: return@withContext DataResult.Error(LocalError.NO_ACTIVE_SESSION)
        try {
            artificialApiDelay()
            val page = remote.fetch(
                query = query,
                limit = TrnxQuery.PAGE_SIZE,
                offset = pageIndex * TrnxQuery.PAGE_SIZE,
            )
            if (currentUser.userId.value != userId) {
                return@withContext DataResult.Error(LocalError.NO_ACTIVE_SESSION)
            }
            if (page.isNotEmpty()) {
                dao.upsertAll(page.map { it.toDomain().toEntity() })
            }
            DataResult.Success(
                TrnxPageSync(
                    fetchedCount = page.size,
                    hasMore = page.size == TrnxQuery.PAGE_SIZE,
                ),
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            DataResult.Error(throwable.toNetworkError())
        }
    }

    override suspend fun ensureDemoStatusSamples() = withContext(dispatchers.io) {
        // History only keeps successful top-ups; drop any previously persisted failures.
        dao.deleteFailed()
    }

    override suspend fun saveConfirmed(trnx: Trnx) = withContext(dispatchers.io) {
        val userId = currentUser.userId.value ?: return@withContext
        dao.upsertAll(listOf(trnx.copy(userId = userId, id = trnx.id.lowercase()).toEntity()))
    }

    override suspend fun clearCache() = withContext(dispatchers.io) {
        dao.clearAll()
    }

    private data class LocalFilter(
        val search: String,
        val filterByIsp: Boolean,
        val ispCodes: List<String>,
        val filterByStatus: Boolean,
        val statuses: List<String>,
        val fromMillis: Long,
        val toMillis: Long,
    )

    private fun TrnxQuery.toLocalFilter() = LocalFilter(
        search = normalizedSearch,
        filterByIsp = ispCodes.isNotEmpty(),
        ispCodes = ispCodes.toList().ifEmpty { listOf("") },
        filterByStatus = statuses.isNotEmpty(),
        statuses = statuses.toList().ifEmpty { listOf("") },
        fromMillis = dateRange?.startMillis ?: Long.MIN_VALUE,
        toMillis = dateRange?.endMillisExclusive ?: Long.MAX_VALUE,
    )

}
