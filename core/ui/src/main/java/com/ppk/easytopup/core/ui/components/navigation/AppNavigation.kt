package com.ppk.easytopup.core.ui.components.navigation

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appShapes
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography

@Immutable
data class AppNavItem(
    val key: String,
    val label: String,
    @DrawableRes val icon: Int,
)

/**
 * Floating solid navigation bar (no liquid-glass on Android).
 * Floating bar layout with an opaque elevated surface.
 */
@Composable
fun AppFloatingNavBar(
    items: List<AppNavItem>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    val barShape = MaterialTheme.appShapes.pill

    Box(
        modifier = modifier
            .shadow(elevation = spacing.medium, shape = barShape, clip = false)
            .height(spacing.display)
            .clip(barShape)
            .background(colors.surfaceElevated),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val selected = item.key == selectedKey
                FloatingNavDestination(
                    item = item,
                    selected = selected,
                    onClick = { onSelect(item.key) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FloatingNavDestination(
    item: AppNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    val typography = MaterialTheme.appTypography
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.contentSecondary,
        animationSpec = spring(),
        label = "navContent",
    )
    val pillColor by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceElevated,
        animationSpec = spring(),
        label = "navPill",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = spacing.extraExtraSmall, vertical = spacing.extraExtraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(MaterialTheme.appShapes.pill)
                .background(pillColor)
                .padding(horizontal = spacing.medium, vertical = spacing.extraExtraSmall),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(item.icon),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(spacing.large),
            )
        }
        Text(
            text = item.label,
            style = typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = spacing.none),
        )
    }
}

/** Solid side rail for wider windows. */
@Composable
fun AppNavRail(
    items: List<AppNavItem>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    Column(
        modifier = modifier
            .width(spacing.rail)
            .fillMaxHeight()
            .background(colors.surfaceElevated)
            .padding(vertical = spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            val contentColor = if (selected) colors.onPrimaryContainer else colors.contentSecondary
            val bg = if (selected) colors.primaryContainer else colors.surfaceElevated
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.small)
                    .clip(MaterialTheme.appShapes.large)
                    .background(bg)
                    .clickable { onSelect(item.key) }
                    .padding(vertical = spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(item.icon),
                    contentDescription = item.label,
                    tint = contentColor,
                    modifier = Modifier.size(spacing.extraLarge),
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.appTypography.labelSmall,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
