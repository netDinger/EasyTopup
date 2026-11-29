package com.ppk.easytopup.feature.topup.data.repository

import com.ppk.easytopup.core.common.coroutines.DispatcherProvider
import com.ppk.easytopup.core.common.result.NetworkError
import com.ppk.easytopup.core.network.StorageUrlResolver
import com.ppk.easytopup.core.network.toNetworkError
import com.ppk.easytopup.feature.topup.data.mapper.toDomain
import com.ppk.easytopup.feature.topup.data.remote.response.IspDto
import com.ppk.easytopup.feature.topup.data.remote.service.TopupRemoteService
import com.ppk.easytopup.feature.topup.domain.cache.CatalogCache
import com.ppk.easytopup.feature.topup.domain.model.CatalogSyncStatus
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.repository.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

internal class CatalogRepositoryImpl(
    private val cache: CatalogCache,
    private val remote: TopupRemoteService,
    private val storage: StorageUrlResolver,
    private val appScope: CoroutineScope,
    private val dispatchers: DispatcherProvider,
) : CatalogRepository {

    private val launchRefreshStarted = AtomicBoolean(false)
    private val latestGeneration = AtomicLong(0)
    private val writeMutex = Mutex()
    private val _syncStatus = MutableStateFlow<CatalogSyncStatus>(CatalogSyncStatus.Idle)

    override val syncStatus: StateFlow<CatalogSyncStatus> = _syncStatus.asStateFlow()

    override fun observeCatalog(): Flow<List<IspCatalog>> =
        cache.observeCatalog().flowOn(dispatchers.io)

    override fun startLaunchRefresh() {
        if (launchRefreshStarted.compareAndSet(false, true)) launchRefresh()
    }

    override fun retryRefresh() {
        launchRefreshStarted.set(true)
        launchRefresh()
    }

    private fun launchRefresh() {
        val generation = latestGeneration.incrementAndGet()
        _syncStatus.value = CatalogSyncStatus.Syncing
        appScope.launch(dispatchers.io) { refresh(generation) }
    }

    private suspend fun refresh(generation: Long) {
        val outcome = try {
            val catalog = remote.fetchCatalog()
            if (!catalog.isValid()) {
                CatalogSyncStatus.Failed(NetworkError.SERIALIZATION)
            } else {
                val mapped = catalog.mapNotNull { it.toDomain(storage) }
                if (mapped.isEmpty()) {
                    CatalogSyncStatus.Failed(NetworkError.SERIALIZATION)
                } else {
                    writeMutex.withLock {
                        if (generation == latestGeneration.get()) {
                            cache.replaceCatalog(mapped)
                        }
                    }
                    CatalogSyncStatus.Synced
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            CatalogSyncStatus.Failed(throwable.toNetworkError())
        }
        if (generation == latestGeneration.get()) _syncStatus.value = outcome
    }

    private fun List<IspDto>.isValid(): Boolean =
        isNotEmpty() &&
            all { isp -> IspCode.fromCode(isp.code) != null } &&
            all { isp -> isp.plans.all { it.priceMmk > 0 && it.ispCode == isp.code } }
}
