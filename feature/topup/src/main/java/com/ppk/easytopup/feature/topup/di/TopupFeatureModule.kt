package com.ppk.easytopup.feature.topup.di

import com.ppk.easytopup.core.common.di.ApplicationScope
import com.ppk.easytopup.feature.topup.data.local.DefaultCatalogLoader
import com.ppk.easytopup.feature.topup.data.local.LocalTopupDataSource
import com.ppk.easytopup.feature.topup.data.local.cache.CatalogCacheImpl
import com.ppk.easytopup.feature.topup.data.local.cache.IspPrefixCacheImpl
import com.ppk.easytopup.feature.topup.data.remote.service.TopupRemoteService
import com.ppk.easytopup.feature.topup.data.repository.CatalogRepositoryImpl
import com.ppk.easytopup.feature.topup.data.repository.CompleteTopupRepositoryImpl
import com.ppk.easytopup.feature.topup.data.repository.IspPrefixRepositoryImpl
import com.ppk.easytopup.feature.topup.data.repository.UserBalanceRepositoryImpl
import com.ppk.easytopup.feature.topup.domain.cache.CatalogCache
import com.ppk.easytopup.feature.topup.domain.cache.IspPrefixCache
import com.ppk.easytopup.feature.topup.domain.repository.CatalogRepository
import com.ppk.easytopup.feature.topup.domain.repository.CompleteTopupRepository
import com.ppk.easytopup.feature.topup.domain.repository.IspPrefixRepository
import com.ppk.easytopup.feature.topup.domain.repository.UserBalanceRepository
import com.ppk.easytopup.feature.topup.domain.usecase.CashInUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.CompleteTopupUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.DetectIspUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.EvaluateTopupEligibilityUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveCatalogSyncStatusUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveCatalogUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveIspPrefixesUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveUserBalanceUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.RefreshUserBalanceUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.SyncCatalogUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.SyncIspPrefixesUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ValidateCustomAmountUseCase
import com.ppk.easytopup.feature.topup.presentation.screens.confirm.ConfirmViewModel
import com.ppk.easytopup.feature.topup.presentation.screens.home.HomeViewModel
import com.ppk.easytopup.feature.topup.presentation.screens.review.ReviewViewModel
import com.ppk.easytopup.feature.topup.presentation.screens.success.SuccessViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val topupFeatureModule = module {
    single { DefaultCatalogLoader(androidContext()) }
    single {
        LocalTopupDataSource(
            catalogLoader = get(),
            catalogCache = get(),
            prefs = get(),
            currentUser = get(),
        )
    }
    single<TopupRemoteService> { get<LocalTopupDataSource>() }

    single<CatalogCache> { CatalogCacheImpl(ispDao = get(), planDao = get()) }
    single<IspPrefixCache> { IspPrefixCacheImpl(dao = get()) }

    single<CatalogRepository> {
        CatalogRepositoryImpl(
            cache = get(),
            remote = get(),
            storage = get(),
            appScope = get(ApplicationScope),
            dispatchers = get(),
        )
    }
    single<IspPrefixRepository> {
        IspPrefixRepositoryImpl(
            cache = get(),
            remote = get(),
            appScope = get(ApplicationScope),
            dispatchers = get(),
        )
    }
    single<UserBalanceRepository> {
        UserBalanceRepositoryImpl(remote = get(), preferences = get(), currentUser = get())
    }
    single<CompleteTopupRepository> {
        CompleteTopupRepositoryImpl(local = get())
    }

    factory { DetectIspUseCase() }
    factory { ValidateCustomAmountUseCase() }
    factory { EvaluateTopupEligibilityUseCase() }
    factoryOf(::ObserveCatalogUseCase)
    factoryOf(::ObserveCatalogSyncStatusUseCase)
    factoryOf(::SyncCatalogUseCase)
    factoryOf(::ObserveIspPrefixesUseCase)
    factoryOf(::SyncIspPrefixesUseCase)
    factoryOf(::ObserveUserBalanceUseCase)
    factoryOf(::RefreshUserBalanceUseCase)
    factoryOf(::CashInUseCase)
    factoryOf(::CompleteTopupUseCase)

    viewModel {
        HomeViewModel(
            observeCatalog = get(),
            syncCatalog = get(),
            syncIspPrefixes = get(),
            observeUserBalance = get(),
            refreshUserBalance = get(),
            cashIn = get(),
            networkMonitor = get(),
            currentUser = get(),
        )
    }
    viewModel {
        ConfirmViewModel(
            savedStateHandle = get(),
            observeCatalog = get(),
            observeCatalogSyncStatus = get(),
            syncCatalog = get(),
            syncIspPrefixes = get(),
            observeIspPrefixes = get(),
            observeUserBalance = get(),
            detectIsp = get(),
            validateCustomAmount = get(),
            evaluateEligibility = get(),
            networkMonitor = get(),
        )
    }
    viewModel {
        ReviewViewModel(
            savedStateHandle = get(),
            completeTopup = get(),
        )
    }
    viewModelOf(::SuccessViewModel)
}
