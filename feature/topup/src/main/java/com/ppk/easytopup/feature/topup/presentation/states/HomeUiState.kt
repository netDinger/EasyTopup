package com.ppk.easytopup.feature.topup.presentation.states

import com.ppk.easytopup.feature.topup.domain.usecase.CashInError

data class HomeUiState(
    val username: String? = null,
    val balance: BalanceUiState = BalanceUiState(),
    val isps: List<IspUiModel> = emptyList(),
    val isOnline: Boolean = true,
    val isCashingIn: Boolean = false,
    val cashInError: CashInError? = null,
)
