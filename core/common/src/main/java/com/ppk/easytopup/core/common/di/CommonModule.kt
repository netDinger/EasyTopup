package com.ppk.easytopup.core.common.di

import com.ppk.easytopup.core.common.coroutines.DefaultDispatcherProvider
import com.ppk.easytopup.core.common.coroutines.DispatcherProvider
import com.ppk.easytopup.core.common.network.ConnectivityNetworkMonitor
import com.ppk.easytopup.core.common.network.NetworkMonitor
import com.ppk.easytopup.core.common.share.GalleryImageSaver
import com.ppk.easytopup.core.common.share.ImageUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val ApplicationScope = named("applicationScope")

val commonModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single(ApplicationScope) {
        val dispatchers = get<DispatcherProvider>()
        CoroutineScope(SupervisorJob() + dispatchers.default)
    }
    single<NetworkMonitor> { ConnectivityNetworkMonitor(androidContext(), get(ApplicationScope)) }
    factory { ImageUtil(androidContext(), get()) }
    factory { GalleryImageSaver(androidContext(), get()) }
}
