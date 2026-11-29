package com.ppk.easytopup.feature.trnxhistory.presentation.states

import com.ppk.easytopup.feature.trnxhistory.presentation.model.HistoryFilterState
import com.ppk.easytopup.shared.trnx.domain.model.Trnx

data class TrnxHistoryUiState(
    val filters: HistoryFilterState = HistoryFilterState(),
    val items: List<Trnx> = emptyList(),
    val matchingCachedCount: Int = 0,
    val isInitialLoad: Boolean = true,
    val isSyncing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val showSyncWarning: Boolean = false,
    val isOnline: Boolean = true,
    val canLoadMore: Boolean = false,
)
