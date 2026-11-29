package com.ppk.easytopup.feature.profile.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.prefs.AppearanceMode
import com.ppk.easytopup.core.ui.components.AppCard
import com.ppk.easytopup.core.ui.components.AppSecondaryButton
import com.ppk.easytopup.core.ui.components.AppTopBar
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.profile.R
import com.ppk.easytopup.feature.profile.presentation.components.ProfileLanguagePicker
import com.ppk.easytopup.feature.profile.presentation.navigation.ProfileRoutes
import com.ppk.easytopup.feature.profile.presentation.states.ProfileUiState
import org.koin.androidx.compose.koinViewModel

fun NavGraphBuilder.profileScreen(modifier: Modifier = Modifier) {
    composable<ProfileRoutes.Root> {
        val viewModel: ProfileViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val appVersion = remember(context) {
            runCatching {
                context.packageManager
                    .getPackageInfo(context.packageName, 0)
                    .versionName
            }.getOrNull().orEmpty().ifBlank { "—" }
        }
        ProfileScreen(
            state = state,
            appVersion = appVersion,
            onAppearanceSelected = viewModel::onAppearanceSelected,
            onLogoutClick = viewModel::onLogoutClick,
            onConfirmLogout = viewModel::onConfirmLogout,
            onDismissLogout = viewModel::onDismissLogout,
            modifier = modifier,
        )
    }
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    appVersion: String,
    onAppearanceSelected: (AppearanceMode) -> Unit,
    onLogoutClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissLogout: () -> Unit,
    modifier: Modifier = Modifier,
    languageSection: @Composable () -> Unit = { ProfileLanguagePicker() },
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppTopBar(title = stringResource(R.string.profile_title))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.medium)
                .padding(bottom = spacing.bottomNavigationClearance),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            ProfileIdentityCard(
                username = state.username,
                phoneNumber = state.phoneNumber,
                balanceMmk = state.balanceMmk,
            )

            ProfileSection(title = R.string.profile_appearance) {
                Column(Modifier.selectableGroup()) {
                    AppearanceOption(
                        label = R.string.profile_appearance_system,
                        description = R.string.profile_appearance_system_description,
                        selected = state.appearanceMode == AppearanceMode.System,
                        onClick = { onAppearanceSelected(AppearanceMode.System) },
                    )
                    AppearanceOption(
                        label = R.string.profile_appearance_light,
                        selected = state.appearanceMode == AppearanceMode.Light,
                        onClick = { onAppearanceSelected(AppearanceMode.Light) },
                    )
                    AppearanceOption(
                        label = R.string.profile_appearance_dark,
                        selected = state.appearanceMode == AppearanceMode.Dark,
                        onClick = { onAppearanceSelected(AppearanceMode.Dark) },
                    )
                }
            }

            ProfileSection(title = R.string.profile_language) {
                languageSection()
            }

            ProfileSection(title = R.string.profile_account) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painter = painterResource(AppIcons.Smartphone),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(28.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.profile_signed_in_as),
                            style = MaterialTheme.appTypography.bodySmall,
                            color = colors.contentSecondary,
                        )
                        Text(
                            text = state.phoneNumber
                                ?: stringResource(R.string.profile_phone_unknown),
                            style = MaterialTheme.appTypography.bodyLarge,
                            color = colors.contentPrimary,
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                AppSecondaryButton(
                    text = stringResource(R.string.profile_logout),
                    onClick = onLogoutClick,
                    enabled = !state.isSigningOut,
                    leadingIcon = AppIcons.Logout,
                    contentColor = colors.error,
                )
            }

            Text(
                text = stringResource(R.string.profile_version, appVersion),
                style = MaterialTheme.appTypography.bodyMedium,
                color = colors.contentSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (state.isLogoutConfirmationVisible) {
        AlertDialog(
            onDismissRequest = onDismissLogout,
            title = { Text(stringResource(R.string.profile_logout_confirm_title)) },
            text = { Text(stringResource(R.string.profile_logout_confirm_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmLogout) {
                    Text(
                        stringResource(R.string.profile_logout_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLogout) {
                    Text(stringResource(R.string.profile_logout_cancel))
                }
            },
        )
    }
}

@Composable
private fun ProfileIdentityCard(
    username: String?,
    phoneNumber: String?,
    balanceMmk: Long?,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    val displayName = username?.takeIf { it.isNotBlank() }
        ?: phoneNumber?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.profile_phone_unknown)

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Box(
                modifier = Modifier
                    .size(spacing.extraHuge)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(AppIcons.User),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(spacing.extraLarge),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.appTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.contentPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.profile_balance_label,
                        balanceMmk?.let(::formatKyat) ?: "—",
                    ),
                    style = MaterialTheme.appTypography.bodyMedium,
                    color = colors.contentSecondary,
                )
            }
        }
    }
}

@Composable
private fun ProfileSection(
    @StringRes title: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.appSpacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.appTypography.titleSmall,
            color = MaterialTheme.appColorScheme.contentSecondary,
            modifier = Modifier.padding(horizontal = spacing.extraExtraSmall),
        )
        AppCard(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun AppearanceOption(
    @StringRes label: Int,
    selected: Boolean,
    onClick: () -> Unit,
    @StringRes description: Int? = null,
) {
    val colors = MaterialTheme.appColorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Text(
                text = stringResource(label),
                style = MaterialTheme.appTypography.bodyLarge,
                color = colors.contentPrimary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        if (description != null) {
            Text(
                text = stringResource(description),
                style = MaterialTheme.appTypography.bodySmall,
                color = colors.contentSecondary,
                modifier = Modifier.padding(start = 48.dp, bottom = 4.dp),
            )
        }
    }
}
