package com.ppk.easytopup.feature.profile.presentation.states

import com.ppk.easytopup.core.prefs.AppearanceMode

data class ProfileUiState(
    val appearanceMode: AppearanceMode = AppearanceMode.System,
    val username: String? = null,
    val phoneNumber: String? = null,
    val balanceMmk: Long? = null,
    val isLogoutConfirmationVisible: Boolean = false,
    val isSigningOut: Boolean = false,
)
