package com.ppk.easytopup.feature.auth.presentation.navigation

import kotlinx.serialization.Serializable

object AuthRoutes {
    @Serializable
    data object Graph

    @Serializable
    data object Login

    @Serializable
    data object Register
}
