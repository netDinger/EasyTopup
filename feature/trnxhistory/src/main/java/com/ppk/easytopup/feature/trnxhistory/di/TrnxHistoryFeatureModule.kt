package com.ppk.easytopup.feature.trnxhistory.di

import com.ppk.easytopup.feature.trnxhistory.presentation.screens.detail.TrnxDetailViewModel
import com.ppk.easytopup.feature.trnxhistory.presentation.screens.history.TrnxHistoryViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val trnxhistoryFeatureModule = module {
    viewModel {
        TrnxHistoryViewModel(
            savedStateHandle = get(),
            observeHistory = get(),
            observeCount = get(),
            syncPage = get(),
            networkMonitor = get(),
        )
    }
    viewModelOf(::TrnxDetailViewModel)
}
