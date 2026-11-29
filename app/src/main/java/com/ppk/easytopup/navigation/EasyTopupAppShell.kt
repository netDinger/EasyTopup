package com.ppk.easytopup.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ppk.easytopup.core.ui.components.EtBottomBar
import com.ppk.easytopup.core.ui.components.EtTab
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.feature.auth.domain.model.AuthState
import com.ppk.easytopup.feature.auth.presentation.navigation.AuthRoutes
import com.ppk.easytopup.feature.auth.presentation.navigation.authNavGraph
import com.ppk.easytopup.feature.profile.presentation.navigation.ProfileRoutes
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryRoutes
import com.ppk.easytopup.presentation.MainViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Session gate + app shell.
 * Floating solid bottom nav overlays content (no liquid-glass).
 */
@Composable
fun EasyTopupAppShell(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = koinViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.appColorScheme.background),
    ) {
        when (val state = authState) {
            AuthState.Initializing -> Unit
            AuthState.Unauthenticated -> SignedOutShell()
            is AuthState.Authenticated -> key(state.user.id) {
                AuthenticatedShell()
            }
        }
    }
}

@Composable
private fun SignedOutShell() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AuthRoutes.Graph,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        authNavGraph(navController = navController)
    }
}

@Composable
private fun AuthenticatedShell() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route.orEmpty()

    val selected = when {
        route.contains("TrnxHistory", ignoreCase = true) -> EtTab.History
        route.contains("Profile", ignoreCase = true) -> EtTab.Profile
        else -> EtTab.Home
    }
    // Chrome only on tab roots. Nested pages (History Detail, Confirm…) hide it.
    val showBottomBar = when {
        route.contains("Detail", ignoreCase = true) -> false
        route.contains("Confirm", ignoreCase = true) -> false
        route.contains("Review", ignoreCase = true) -> false
        route.contains("Success", ignoreCase = true) -> false
        route.contains("Failed", ignoreCase = true) -> false
        else -> true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AppNavGraph(navController = navController)
        // Animate chrome so Success → Home/History does not hard-cut.
        AnimatedVisibility(
            visible = showBottomBar,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            EtBottomBar(
                selected = selected,
                onSelect = { tab ->
                    if (tab == selected) return@EtBottomBar
                    when (tab) {
                        EtTab.Home -> navController.navigateTopLevel(TopupRoutes.Graph)
                        EtTab.History -> navController.navigateTopLevel(TrnxHistoryRoutes.Root)
                        EtTab.Profile -> navController.navigateTopLevel(ProfileRoutes.Root)
                    }
                },
            )
        }
    }
}
