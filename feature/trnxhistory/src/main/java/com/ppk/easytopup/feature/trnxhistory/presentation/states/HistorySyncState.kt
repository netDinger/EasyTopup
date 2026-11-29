package com.ppk.easytopup.feature.trnxhistory.presentation.states

import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery

data class HistorySyncState(
    val isSyncing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val lastSyncFailed: Boolean = false,
    /** Whether the last remote page for [query] was full (more rows may exist on the server). */
    val remoteHasMore: Boolean = false,
    val query: TrnxQuery? = null,
)
