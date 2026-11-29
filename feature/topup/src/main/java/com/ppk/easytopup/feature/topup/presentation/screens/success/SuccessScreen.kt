package com.ppk.easytopup.feature.topup.presentation.screens.success

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.common.format.formatDateTime
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.format.formatValidity
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.common.share.GalleryImageSaver
import com.ppk.easytopup.core.common.share.ImageUtil
import com.ppk.easytopup.core.ui.capture.CaptureController
import com.ppk.easytopup.core.ui.capture.capturable
import com.ppk.easytopup.core.ui.capture.rememberCaptureController
import com.ppk.easytopup.core.ui.components.AppCard
import com.ppk.easytopup.core.ui.components.AppDetailRow
import com.ppk.easytopup.core.ui.components.AppDivider
import com.ppk.easytopup.core.ui.components.AppOperatorLogo
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.components.AppSecondaryButton
import com.ppk.easytopup.core.ui.components.AppSuccessChip
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.topup.R
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveUserBalanceUseCase
import com.ppk.easytopup.feature.topup.presentation.ispLogoRes
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupNavCallbacks
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.topup.presentation.states.SuccessUiState
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import com.ppk.easytopup.core.ui.R as UiR

fun NavGraphBuilder.successScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TopupNavCallbacks) -> Unit,
) {
    composable<TopupRoutes.Success> {
        val viewModel: SuccessViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val observeBalance: ObserveUserBalanceUseCase = koinInject()
        val balance by observeBalance().collectAsStateWithLifecycle(initialValue = null)
        val imageUtil: ImageUtil = koinInject()
        val gallerySaver: GalleryImageSaver = koinInject()
        val captureController = rememberCaptureController()
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val chooserTitle = stringResource(R.string.topup_success_share_chooser)
        val savedMessage = stringResource(R.string.topup_success_saved_gallery)
        var isSharing by remember { mutableStateOf(false) }
        var savedReceiptId by remember { mutableStateOf<String?>(null) }

        BackHandler { onNavRoute(TopupNavCallbacks.Success.BackToTopup) }

        val succeeded = state as? SuccessUiState.Ready

        LaunchedEffect(succeeded?.trnx?.id) {
            val trnx = succeeded?.trnx ?: return@LaunchedEffect
            if (savedReceiptId == trnx.id) return@LaunchedEffect
            delay(350)
            val uri = runCatching {
                gallerySaver.save(captureController.capture(), fileNamePrefix = "topup-receipt")
            }.getOrNull()
            if (uri != null) {
                savedReceiptId = trnx.id
                Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
            }
        }

        SuccessScreen(
            state = state,
            remainingBalanceMmk = balance?.balanceMmk,
            captureController = captureController,
            isSharing = isSharing,
            onShare = {
                if (isSharing || succeeded == null) return@SuccessScreen
                isSharing = true
                scope.launch {
                    runCatching {
                        imageUtil.share(
                            bitmap = captureController.capture(),
                            fileNamePrefix = "topup-receipt",
                            chooserTitle = chooserTitle,
                        )
                    }
                    isSharing = false
                }
            },
            onSeeHistory = { onNavRoute(TopupNavCallbacks.Success.ToHistory) },
            onGoHome = { onNavRoute(TopupNavCallbacks.Success.BackToTopup) },
            modifier = modifier,
        )
    }
}

@Composable
fun SuccessScreen(
    state: SuccessUiState,
    remainingBalanceMmk: Long?,
    captureController: CaptureController,
    isSharing: Boolean,
    onShare: () -> Unit,
    onSeeHistory: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (state) {
            SuccessUiState.Loading -> LoadingContent()
            is SuccessUiState.Ready -> SucceededTopupContent(
                trnx = state.trnx,
                remainingBalanceMmk = remainingBalanceMmk,
                captureController = captureController,
                isSharing = isSharing,
                onShare = onShare,
                onSeeHistory = onSeeHistory,
                onGoHome = onGoHome,
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.appColorScheme.primary)
    }
}

@Composable
private fun SucceededTopupContent(
    trnx: Trnx,
    remainingBalanceMmk: Long?,
    captureController: CaptureController,
    isSharing: Boolean,
    onShare: () -> Unit,
    onSeeHistory: () -> Unit,
    onGoHome: () -> Unit,
) {
    val spacing = MaterialTheme.appSpacing
    ResultScaffold(
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                AppSecondaryButton(
                    text = stringResource(R.string.topup_success_see_history),
                    onClick = onSeeHistory,
                    leadingIcon = AppIcons.History,
                    modifier = Modifier.weight(1f),
                )
                AppSecondaryButton(
                    text = stringResource(R.string.topup_success_share),
                    onClick = onShare,
                    enabled = !isSharing,
                    leadingIcon = AppIcons.Share,
                    modifier = Modifier.weight(1f),
                )
            }
            AppPrimaryButton(
                text = stringResource(R.string.topup_success_go_home),
                onClick = onGoHome,
            )
        },
    ) {
        ResultHeader(
            title = stringResource(R.string.topup_success_title),
            icon = AppIcons.CheckCircle,
            iconTint = MaterialTheme.appColorScheme.success,
        )
        ReceiptCard(
            trnx = trnx,
            remainingBalanceMmk = remainingBalanceMmk,
            transactionId = trnx.id,
            modifier = Modifier.capturable(captureController),
        )
    }
}

@Composable
private fun ResultScaffold(
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.appSpacing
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
            content = content,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            content = footer,
        )
    }
}

@Composable
private fun ResultHeader(
    title: String,
    icon: Int,
    iconTint: androidx.compose.ui.graphics.Color,
    message: String? = null,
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
    if (message != null) {
        Text(
            text = message,
            style = MaterialTheme.appTypography.bodyMedium,
            color = colors.contentSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ReceiptCard(
    trnx: Trnx,
    remainingBalanceMmk: Long?,
    transactionId: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    val ispCode = IspCode.fromCode(trnx.ispCode)
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            AppOperatorLogo(
                url = null,
                operatorName = OperatorDisplayNames.forCode(trnx.ispCode),
                localDrawableRes = ispCode?.let(::ispLogoRes),
            )
            Text(
                text = OperatorDisplayNames.forCode(trnx.ispCode),
                style = MaterialTheme.appTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.contentPrimary,
                modifier = Modifier.weight(1f),
            )
            when (trnx.status) {
                TrnxStatus.Success -> AppSuccessChip(
                    text = stringResource(UiR.string.ds_receipt_status_success),
                )
                TrnxStatus.Pending -> Text(
                    text = stringResource(UiR.string.ds_receipt_status_pending),
                    style = MaterialTheme.appTypography.labelMedium,
                    color = colors.warning,
                )
                TrnxStatus.Failed -> Text(
                    text = stringResource(UiR.string.ds_receipt_status_failed),
                    style = MaterialTheme.appTypography.labelMedium,
                    color = colors.error,
                )
            }
        }
        AppDivider(modifier = Modifier.padding(vertical = spacing.medium))
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_transaction_id),
            value = transactionId,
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
                text = formatKyat(trnx.amountMmk),
                style = MaterialTheme.appTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.contentPrimary,
            )
        }
        remainingBalanceMmk?.let { remaining ->
            Row(
                modifier = Modifier.padding(top = spacing.small, bottom = spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.topup_success_remaining),
                    style = MaterialTheme.appTypography.bodyMedium,
                    color = colors.contentSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatKyat(remaining),
                    style = MaterialTheme.appTypography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.contentPrimary,
                )
            }
        }
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_phone),
            value = trnx.phoneNumber,
        )
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_operator),
            value = OperatorDisplayNames.forCode(trnx.ispCode),
        )
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_package),
            value = trnx.planName,
        )
        trnx.validityDays?.let {
            AppDetailRow(
                label = stringResource(UiR.string.ds_receipt_validity),
                value = formatValidity(it),
            )
        }
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_date),
            value = formatDateTime(trnx.createdAtMillis),
        )
        AppDetailRow(
            label = stringResource(UiR.string.ds_receipt_status),
            value = stringResource(trnx.status.receiptStatusRes()),
        )
    }
}

@StringRes
private fun TrnxStatus.receiptStatusRes(): Int = when (this) {
    TrnxStatus.Success -> UiR.string.ds_receipt_status_success
    TrnxStatus.Pending -> UiR.string.ds_receipt_status_pending
    TrnxStatus.Failed -> UiR.string.ds_receipt_status_failed
}
