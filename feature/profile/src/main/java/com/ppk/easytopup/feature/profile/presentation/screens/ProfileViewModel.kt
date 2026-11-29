package com.ppk.easytopup.feature.profile.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppk.easytopup.core.prefs.AppearanceMode
import com.ppk.easytopup.feature.auth.domain.model.AuthState
import com.ppk.easytopup.feature.auth.domain.usecase.ObserveAuthStateUseCase
import com.ppk.easytopup.feature.auth.domain.usecase.SignOutUseCase
import com.ppk.easytopup.feature.profile.domain.usecase.ObserveAppearanceModeUseCase
import com.ppk.easytopup.feature.profile.domain.usecase.ObserveProfileBalanceUseCase
import com.ppk.easytopup.feature.profile.domain.usecase.SetAppearanceModeUseCase
import com.ppk.easytopup.feature.profile.presentation.states.ProfileUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    observeAppearanceMode: ObserveAppearanceModeUseCase,
    private val setAppearanceMode: SetAppearanceModeUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    observeProfileBalance: ObserveProfileBalanceUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private val dialogState = MutableStateFlow(ProfileUiState())

    private val authAndBalance = combine(observeAuthState(), observeProfileBalance(), ::Pair)

    val uiState: StateFlow<ProfileUiState> = combine(
        observeAppearanceMode(),
        authAndBalance,
        dialogState,
    ) { mode, authBalance, dialog ->
        val (auth, balance) = authBalance
        val user = (auth as? AuthState.Authenticated)?.user
        dialog.copy(
            appearanceMode = mode,
            username = user?.username,
            phoneNumber = user?.phoneNumber,
            balanceMmk = balance,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun onAppearanceSelected(mode: AppearanceMode) {
        viewModelScope.launch { setAppearanceMode(mode) }
    }

    fun onLogoutClick() = dialogState.update { it.copy(isLogoutConfirmationVisible = true) }

    fun onDismissLogout() = dialogState.update { it.copy(isLogoutConfirmationVisible = false) }

    fun onConfirmLogout() {
        if (dialogState.value.isSigningOut) return
        dialogState.update { it.copy(isLogoutConfirmationVisible = false, isSigningOut = true) }
        viewModelScope.launch { signOut() }
    }
}
