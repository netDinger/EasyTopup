package com.ppk.easytopup.feature.trnxhistory.presentation.navigation

import kotlinx.serialization.Serializable

object TrnxHistoryRoutes {
    @Serializable
    data object Root

    @Serializable
    data class Detail(val trnxId: String)
}
