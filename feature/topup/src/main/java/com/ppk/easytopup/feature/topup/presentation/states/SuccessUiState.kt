package com.ppk.easytopup.feature.topup.presentation.states

import com.ppk.easytopup.shared.trnx.domain.model.Trnx

sealed interface SuccessUiState {
    data object Loading : SuccessUiState
    data class Ready(val trnx: Trnx) : SuccessUiState
}
