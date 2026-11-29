package com.ppk.easytopup.feature.topup.presentation.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.ppk.easytopup.feature.topup.presentation.screens.confirm.confirmScreen
import com.ppk.easytopup.feature.topup.presentation.screens.failed.failedScreen
import com.ppk.easytopup.feature.topup.presentation.screens.home.homeScreen
import com.ppk.easytopup.feature.topup.presentation.screens.review.reviewScreen
import com.ppk.easytopup.feature.topup.presentation.screens.success.successScreen

fun NavGraphBuilder.topupNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onOpenHistory: () -> Unit = {},
) {
    navigation<TopupRoutes.Graph>(
        startDestination = TopupRoutes.Root,
    ) {
        val onNavRoute: (TopupNavCallbacks) -> Unit = { callback ->
            when (callback) {
                TopupNavCallbacks.NavigateUp -> navController.navigateUp()
                TopupNavCallbacks.Home.ToConfirm -> navController.navigate(TopupRoutes.Confirm)
                TopupNavCallbacks.Home.ToProfile -> Unit
                is TopupNavCallbacks.Confirm.ToReview -> navController.navigate(callback.route)
                is TopupNavCallbacks.Review.ToSuccess -> {
                    navController.navigate(TopupRoutes.Success(callback.trnxId)) {
                        popUpTo(TopupRoutes.Root) { inclusive = false }
                    }
                }
                is TopupNavCallbacks.Review.ToFailed -> {
                    navController.navigate(callback.route) {
                        popUpTo(TopupRoutes.Root) { inclusive = false }
                    }
                }
                TopupNavCallbacks.Success.BackToTopup -> {
                    navController.popBackStack(TopupRoutes.Root, inclusive = false)
                }
                TopupNavCallbacks.Success.ToHistory -> {
                    navController.popBackStack(TopupRoutes.Root, inclusive = false)
                    onOpenHistory()
                }
                TopupNavCallbacks.Failed.BackToTopup -> {
                    navController.popBackStack(TopupRoutes.Root, inclusive = false)
                }
            }
        }
        homeScreen(modifier = modifier, onNavRoute = onNavRoute)
        confirmScreen(modifier = modifier, onNavRoute = onNavRoute)
        reviewScreen(modifier = modifier, onNavRoute = onNavRoute)
        successScreen(modifier = modifier, onNavRoute = onNavRoute)
        failedScreen(modifier = modifier, onNavRoute = onNavRoute)
    }
}
