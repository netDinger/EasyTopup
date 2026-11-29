package com.ppk.easytopup.feature.profile.presentation.navigation

import androidx.navigation.NavGraphBuilder
import com.ppk.easytopup.feature.profile.presentation.screens.profileScreen

fun NavGraphBuilder.profileNavGraph(callbacks: ProfileNavCallbacks = ProfileNavCallbacks()) {
    profileScreen()
}
