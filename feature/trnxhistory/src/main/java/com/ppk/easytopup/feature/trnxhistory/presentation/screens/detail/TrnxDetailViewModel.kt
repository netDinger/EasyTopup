package com.ppk.easytopup.feature.trnxhistory.presentation.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryRoutes
import com.ppk.easytopup.feature.trnxhistory.presentation.states.TrnxDetailUiState
import com.ppk.easytopup.shared.trnx.domain.usecase.ObserveTrnxUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Reads the persisted purchase snapshot from Room. */
class TrnxDetailViewModel(
    savedStateHandle: SavedStateHandle,
    observeTrnx: ObserveTrnxUseCase,
) : ViewModel() {

    private val trnxId = savedStateHandle.toRoute<TrnxHistoryRoutes.Detail>().trnxId

    val uiState: StateFlow<TrnxDetailUiState> = observeTrnx(trnxId)
        .map { trnx -> trnx?.let(TrnxDetailUiState::Ready) ?: TrnxDetailUiState.NotFound }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrnxDetailUiState.Loading)
}
