package com.ppk.easytopup.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.ppk.easytopup.core.ui.components.navigation.AppFloatingNavBar
import com.ppk.easytopup.core.ui.components.navigation.AppNavItem
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appSpacing

enum class EtTab { Home, History, Profile }

/** Solid floating bottom nav (no liquid-glass). */
@Composable
fun EtBottomBar(
    selected: EtTab,
    onSelect: (EtTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    val items = remember {
        listOf(
            AppNavItem(key = EtTab.Home.name, label = "Home", icon = AppIcons.Topup),
            AppNavItem(key = EtTab.History.name, label = "History", icon = AppIcons.History),
            AppNavItem(key = EtTab.Profile.name, label = "Profile", icon = AppIcons.User),
        )
    }
    AppFloatingNavBar(
        items = items,
        selectedKey = selected.name,
        onSelect = { key -> onSelect(EtTab.valueOf(key)) },
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.small),
    )
}
