package com.ppk.easytopup.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.ppk.easytopup.feature.profile.presentation.navigation.ProfileRoutes
import com.ppk.easytopup.feature.profile.presentation.navigation.profileNavGraph
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.topup.presentation.navigation.topupNavGraph
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryRoutes
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.trnxhistoryNavGraph

@Composable
fun AppNavGraph(
    navController: NavHostController,
) {
    NavHost(
        navController = navController,
        startDestination = TopupRoutes.Graph,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { fadeOut() },
    ) {
        topupNavGraph(
            navController = navController,
            onOpenHistory = {
                // One navigate: pop payment stack to Home root and open History (no Home flash).
                navController.navigate(TrnxHistoryRoutes.Root) {
                    popUpTo(TopupRoutes.Root) { inclusive = false }
                    launchSingleTop = true
                }
            },
        )
        trnxhistoryNavGraph(
            navController = navController,
            onOpenTopup = {
                navController.navigateTopLevel(TopupRoutes.Graph)
            },
        )
        profileNavGraph()
    }
}

/**
 * Keep the Home leaf as the task root under other tabs.
 *
 * popUpTo(Graph) removes Home from the stack, so History/Profile become the only entry and
 * system Back exits — or a BackHandler that re-pushes Home stacks History under Home and loops.
 * popUpTo(Root) keeps Home underneath: History/Profile → Back → Home → Back → quit.
 */
fun NavHostController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(TopupRoutes.Root) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

object TopLevelRoutes {
    val topup = TopupRoutes.Graph
    val history = TrnxHistoryRoutes.Root
    val profile = ProfileRoutes.Root
}
