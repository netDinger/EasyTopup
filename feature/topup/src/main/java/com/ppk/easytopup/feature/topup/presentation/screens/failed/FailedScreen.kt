package com.ppk.easytopup.feature.topup.presentation.screens.failed

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.ppk.easytopup.core.common.format.formatDateTime
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.format.formatValidity
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.ui.components.AppCard
import com.ppk.easytopup.core.ui.components.AppDetailRow
import com.ppk.easytopup.core.ui.components.AppDivider
import com.ppk.easytopup.core.ui.components.AppOperatorLogo
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.topup.R
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.presentation.ispLogoRes
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupNavCallbacks
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.core.ui.R as UiR

fun NavGraphBuilder.failedScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TopupNavCallbacks) -> Unit,
) {
    composable<TopupRoutes.Failed> { entry ->
        val route = entry.toRoute<TopupRoutes.Failed>()
        BackHandler { onNavRoute(TopupNavCallbacks.Failed.BackToTopup) }
        FailedScreen(
            route = route,
            onGoHome = { onNavRoute(TopupNavCallbacks.Failed.BackToTopup) },
            modifier = modifier,
        )
    }
}

@Composable
fun FailedScreen(
    route: TopupRoutes.Failed,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenHorizontal)
                    .padding(top = spacing.section, bottom = spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ResultHeader(
                    title = stringResource(R.string.topup_failed_title),
                    icon = AppIcons.Error,
                    iconTint = colors.error,
                    message = stringResource(R.string.topup_failed_message),
                )
                FailedReceiptCard(route = route)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenHorizontal, vertical = spacing.medium),
            ) {
                AppPrimaryButton(
                    text = stringResource(R.string.topup_success_go_home),
                    onClick = onGoHome,
                )
            }
        }
    }
}

@Composable
private fun ResultHeader(
    title: String,
    icon: Int,
    iconTint: androidx.compose.ui.graphics.Color,
    message: String,
) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    Box(
        modifier = Modifier
            .padding(top = spacing.extraLarge)
            .size(spacing.extraHuge)
            .clip(CircleShape)
            .background(iconTint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(spacing.hero),
        )
    }
    Text(
        text = title,
        style = MaterialTheme.appTypography.headlineSmall,
        color = colors.contentPrimary,
        textAlign = TextAlign.Center,
    )
    Text(
        text = message,
        style = MaterialTheme.appTypography.bodyMedium,
        color = colors.contentSecondary,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun FailedReceiptCard(route: TopupRoutes.Failed) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    val ispCode = IspCode.fromCode(route.ispCode)
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            AppOperatorLogo(
                url = null,
                operatorName = OperatorDisplayNames.forCode(route.ispCode),
                localDrawableRes = ispCode?.let(::ispLogoRes),
            )
            Text(
                text = OperatorDisplayNames.forCode(route.ispCode),
                style = MaterialTheme.appTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.contentPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(UiR.string.ds_receipt_status_failed),
                style = MaterialTheme.appTypography.labelMedium,
                color = colors.error,
            )
        }
        AppDivider(modifier = Modifier.padding(vertical = spacing.medium))
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_transaction_id),
            value = stringResource(R.string.topup_blank_transaction_id),
        )
        Row(
            modifier = Modifier.padding(top = spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(UiR.string.ds_receipt_amount),
                style = MaterialTheme.appTypography.titleMedium,
                color = colors.contentSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatKyat(route.amountMmk),
                style = MaterialTheme.appTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.contentPrimary,
            )
        }
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_phone),
            value = route.phoneNumber,
        )
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_operator),
            value = OperatorDisplayNames.forCode(route.ispCode),
        )
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_package),
            value = route.planName,
        )
        route.validityDays?.let {
            AppDetailRow(
                label = stringResource(UiR.string.ds_receipt_validity),
                value = formatValidity(it),
            )
        }
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_date),
            value = formatDateTime(route.createdAtMillis),
        )
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_status),
            value = stringResource(UiR.string.ds_receipt_status_failed),
        )
    }
}
