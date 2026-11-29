package com.ppk.easytopup.feature.profile.domain.usecase

import com.ppk.easytopup.core.prefs.AppearanceMode
import com.ppk.easytopup.core.prefs.UserPrefs
import kotlinx.coroutines.flow.Flow

class ObserveAppearanceModeUseCase(private val prefs: UserPrefs) {
    operator fun invoke(): Flow<AppearanceMode> = prefs.appearance
}

class SetAppearanceModeUseCase(private val prefs: UserPrefs) {
    suspend operator fun invoke(mode: AppearanceMode) = prefs.setAppearance(mode)
}
