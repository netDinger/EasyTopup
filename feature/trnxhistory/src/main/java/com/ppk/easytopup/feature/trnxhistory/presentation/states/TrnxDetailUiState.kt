package com.ppk.easytopup.feature.trnxhistory.presentation.states

import com.ppk.easytopup.shared.trnx.domain.model.Trnx

sealed interface TrnxDetailUiState {
    data object Loading : TrnxDetailUiState
    data object NotFound : TrnxDetailUiState
    data class Ready(val trnx: Trnx) : TrnxDetailUiState
}
