package com.ppk.easytopup.presentation

import androidx.lifecycle.ViewModel
import com.ppk.easytopup.feature.auth.domain.model.AuthState
import com.ppk.easytopup.feature.auth.domain.usecase.ObserveAuthStateUseCase
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(
    observeAuthState: ObserveAuthStateUseCase,
) : ViewModel() {

    val authState: StateFlow<AuthState> = observeAuthState()
}
