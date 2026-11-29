package com.ppk.easytopup.feature.topup.presentation.screens.success

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.topup.presentation.states.SuccessUiState
import com.ppk.easytopup.shared.trnx.domain.usecase.ObserveTrnxUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SuccessViewModel(
    savedStateHandle: SavedStateHandle,
    observeTrnx: ObserveTrnxUseCase,
) : ViewModel() {

    private val trnxId = savedStateHandle.toRoute<TopupRoutes.Success>().trnxId

    val uiState: StateFlow<SuccessUiState> = observeTrnx(trnxId)
        .map { trnx -> trnx?.let(SuccessUiState::Ready) ?: SuccessUiState.Loading }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuccessUiState.Loading)
}
