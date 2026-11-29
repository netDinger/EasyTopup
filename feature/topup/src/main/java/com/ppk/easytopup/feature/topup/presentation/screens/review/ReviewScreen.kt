package com.ppk.easytopup.feature.topup.presentation.screens.review

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.format.formatValidity
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.ui.components.AppBanner
import com.ppk.easytopup.core.ui.components.AppBannerTone
import com.ppk.easytopup.core.ui.components.AppCard
import com.ppk.easytopup.core.ui.components.AppDetailRow
import com.ppk.easytopup.core.ui.components.AppDivider
import com.ppk.easytopup.core.ui.components.AppOperatorLogo
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.components.AppSecondaryButton
import com.ppk.easytopup.core.ui.components.AppTopBar
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.topup.R
import com.ppk.easytopup.feature.topup.presentation.ispLogoRes
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupNavCallbacks
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import org.koin.androidx.compose.koinViewModel
import com.ppk.easytopup.core.ui.R as UiR

fun NavGraphBuilder.reviewScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TopupNavCallbacks) -> Unit,
) {
    composable<TopupRoutes.Review> {
        val viewModel: ReviewViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(viewModel) {
            viewModel.reviewEvents.collect { event ->
                when (event) {
                    is ReviewEvent.Succeeded ->
                        onNavRoute(TopupNavCallbacks.Review.ToSuccess(event.trnxId))
                    is ReviewEvent.Failed ->
                        onNavRoute(TopupNavCallbacks.Review.ToFailed(event.route))
                }
            }
        }

        ReviewScreen(
            state = state,
            onNavigateUp = { onNavRoute(TopupNavCallbacks.NavigateUp) },
            onConfirm = viewModel::onConfirm,
            onDismissError = viewModel::onDismissError,
            modifier = modifier,
        )
    }
}

@Composable
fun ReviewScreen(
    state: ReviewUiState,
    onNavigateUp: () -> Unit,
    onConfirm: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .navigationBarsPadding(),
        ) {
            AppTopBar(
                title = stringResource(R.string.topup_confirm_title),
                onNavigateUp = onNavigateUp.takeUnless { state.isSubmitting },
                navigateUpContentDescription = stringResource(R.string.topup_back),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenHorizontal)
                    .padding(top = spacing.small, bottom = spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    ) {
                        AppOperatorLogo(
                            url = null,
                            operatorName = OperatorDisplayNames.forCode(state.ispCode),
                            localDrawableRes = state.ispCodeEnum()?.let(::ispLogoRes),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.phoneNumber,
                                style = MaterialTheme.appTypography.titleMedium,
                                color = colors.contentPrimary,
                            )
                            Text(
                                text = OperatorDisplayNames.forCode(state.ispCode),
                                style = MaterialTheme.appTypography.bodySmall,
                                color = colors.contentSecondary,
                            )
                        }
                    }
                    AppDivider(modifier = Modifier.padding(vertical = spacing.medium))
                    AppDetailRow(
                        label = stringResource(UiR.string.ds_receipt_phone),
                        value = state.phoneNumber,
                    )
                    AppDetailRow(
                        label = stringResource(UiR.string.ds_receipt_operator),
                        value = OperatorDisplayNames.forCode(state.ispCode),
                    )
                    AppDetailRow(
                        label = stringResource(UiR.string.ds_receipt_package),
                        value = state.planName,
                    )
                    state.planDetails?.let {
                        AppDetailRow(
                            label = stringResource(UiR.string.ds_receipt_details),
                            value = it,
                        )
                    }
                    state.validityDays?.let {
                        AppDetailRow(
                            label = stringResource(UiR.string.ds_receipt_validity),
                            value = formatValidity(it),
                        )
                    }
                    AppDetailRow(
                        label = stringResource(R.string.topup_confirm_balance),
                        value = state.balanceMmk?.let(::formatKyat)
                            ?: stringResource(R.string.topup_em_dash),
                    )
                    AppDivider(modifier = Modifier.padding(vertical = spacing.medium))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(UiR.string.ds_receipt_amount),
                            style = MaterialTheme.appTypography.titleMedium,
                            color = colors.contentSecondary,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatKyat(state.displayAmountMmk),
                            style = MaterialTheme.appTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.contentPrimary,
                        )
                    }
                }
                if (state.isBalanceLikelyInsufficient) {
                    AppBanner(
                        message = stringResource(R.string.topup_confirm_low_balance),
                        tone = AppBannerTone.Warning,
                        icon = AppIcons.Warning,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenHorizontal, vertical = spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                AppPrimaryButton(
                    text = stringResource(R.string.topup_confirm_action),
                    onClick = onConfirm,
                    enabled = !state.isSubmitting,
                    loading = state.isSubmitting,
                )
                AppSecondaryButton(
                    text = stringResource(R.string.topup_cancel),
                    onClick = onNavigateUp,
                    enabled = !state.isSubmitting,
                )
            }
        }

        if (state.isSubmitting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {},
                    ),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(spacing.extraHuge),
                    color = colors.primary,
                )
            }
        }
    }

    state.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text(stringResource(R.string.topup_confirm_error_title)) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(stringResource(R.string.topup_confirm_error_ok))
                }
            },
        )
    }
}
