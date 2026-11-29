package com.ppk.easytopup.feature.profile.di

import com.ppk.easytopup.feature.profile.domain.usecase.ObserveAppearanceModeUseCase
import com.ppk.easytopup.feature.profile.domain.usecase.ObserveProfileBalanceUseCase
import com.ppk.easytopup.feature.profile.domain.usecase.SetAppearanceModeUseCase
import com.ppk.easytopup.feature.profile.presentation.screens.ProfileViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val profileFeatureModule = module {
    factoryOf(::ObserveAppearanceModeUseCase)
    factoryOf(::SetAppearanceModeUseCase)
    factoryOf(::ObserveProfileBalanceUseCase)
    viewModelOf(::ProfileViewModel)
}
