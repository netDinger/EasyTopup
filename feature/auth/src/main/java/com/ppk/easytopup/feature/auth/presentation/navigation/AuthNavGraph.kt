package com.ppk.easytopup.feature.auth.presentation.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.ppk.easytopup.feature.auth.presentation.screens.login.loginScreen
import com.ppk.easytopup.feature.auth.presentation.screens.register.registerScreen

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    navigation<AuthRoutes.Graph>(
        startDestination = AuthRoutes.Login,
    ) {
        loginScreen(modifier = modifier) { callback ->
            when (callback) {
                AuthNavCallbacks.LoginToRegister -> navController.navigate(AuthRoutes.Register)
                AuthNavCallbacks.RegisterToLogin -> navController.popBackStack()
            }
        }
        registerScreen(modifier = modifier) { callback ->
            when (callback) {
                AuthNavCallbacks.RegisterToLogin -> navController.popBackStack()
                AuthNavCallbacks.LoginToRegister -> Unit
            }
        }
    }
}
