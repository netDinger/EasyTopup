package com.ppk.easytopup.feature.trnxhistory.presentation.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.ppk.easytopup.feature.trnxhistory.presentation.screens.detail.trnxDetailScreen
import com.ppk.easytopup.feature.trnxhistory.presentation.screens.history.trnxHistoryScreen

fun NavGraphBuilder.trnxhistoryNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onOpenTopup: () -> Unit = {},
) {
    val onNavRoute: (TrnxHistoryNavCallbacks) -> Unit = { callback ->
        when (callback) {
            TrnxHistoryNavCallbacks.NavigateUp -> navController.navigateUp()
            TrnxHistoryNavCallbacks.History.ToTopup -> onOpenTopup()
            is TrnxHistoryNavCallbacks.History.ToDetail ->
                navController.navigate(TrnxHistoryRoutes.Detail(callback.trnxId))
        }
    }
    trnxHistoryScreen(modifier = modifier, onNavRoute = onNavRoute)
    trnxDetailScreen(modifier = modifier, onNavRoute = onNavRoute)
}
