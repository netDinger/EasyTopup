package com.ppk.easytopup.feature.trnxhistory.presentation.navigation

sealed interface TrnxHistoryNavCallbacks {
    data object NavigateUp : TrnxHistoryNavCallbacks

    sealed interface History : TrnxHistoryNavCallbacks {
        data object ToTopup : History
        data class ToDetail(val trnxId: String) : History
    }
}
