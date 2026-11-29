package com.ppk.easytopup.feature.topup.presentation.states

data class BalanceUiState(
    val balanceMmk: Long? = null,
    val isRefreshing: Boolean = false,
    val isStale: Boolean = false,
)
