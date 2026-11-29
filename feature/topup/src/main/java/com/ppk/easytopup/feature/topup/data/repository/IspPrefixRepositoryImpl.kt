package com.ppk.easytopup.feature.topup.data.repository

import com.ppk.easytopup.core.common.coroutines.DispatcherProvider
import com.ppk.easytopup.feature.topup.data.mapper.toDomainOrNull
import com.ppk.easytopup.feature.topup.data.remote.service.TopupRemoteService
import com.ppk.easytopup.feature.topup.domain.cache.IspPrefixCache
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import com.ppk.easytopup.feature.topup.domain.repository.IspPrefixRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

internal class IspPrefixRepositoryImpl(
    private val cache: IspPrefixCache,
    private val remote: TopupRemoteService,
    private val appScope: CoroutineScope,
    private val dispatchers: DispatcherProvider,
) : IspPrefixRepository {

    private val launchRefreshStarted = AtomicBoolean(false)
    private val latestGeneration = AtomicLong(0)
    private val writeMutex = Mutex()

    override fun observePrefixes(): Flow<List<IspPrefix>> =
        cache.observePrefixes().flowOn(dispatchers.io)

    override fun startLaunchRefresh() {
        if (launchRefreshStarted.compareAndSet(false, true)) launchRefresh()
    }

    override fun retryRefresh() {
        launchRefreshStarted.set(true)
        launchRefresh()
    }

    private fun launchRefresh() {
        val generation = latestGeneration.incrementAndGet()
        appScope.launch(dispatchers.io) { refresh(generation) }
    }

    private suspend fun refresh(generation: Long) {
        try {
            val mapped = remote.fetchIspPrefixes().mapNotNull { it.toDomainOrNull() }
            if (mapped.isEmpty()) return
            writeMutex.withLock {
                if (generation != latestGeneration.get()) return
                if (mapped.sortedBy { it.prefix } == cache.getPrefixes()) return
                cache.replacePrefixes(mapped)
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Throwable) {
            // Keep previously cached prefixes.
        }
    }
}
