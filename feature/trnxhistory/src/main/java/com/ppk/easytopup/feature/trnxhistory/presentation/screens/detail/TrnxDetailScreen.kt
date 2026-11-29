package com.ppk.easytopup.feature.trnxhistory.presentation.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.common.format.formatDateTime
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.common.share.ImageUtil
import com.ppk.easytopup.core.ui.capture.CaptureController
import com.ppk.easytopup.core.ui.capture.capturable
import com.ppk.easytopup.core.ui.capture.rememberCaptureController
import com.ppk.easytopup.core.ui.components.AppCard
import com.ppk.easytopup.core.ui.components.AppDetailRow
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.trnxhistory.R
import com.ppk.easytopup.feature.trnxhistory.presentation.components.StatusChip
import com.ppk.easytopup.feature.trnxhistory.presentation.components.planTitle
import com.ppk.easytopup.feature.trnxhistory.presentation.components.validityLabel
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryNavCallbacks
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryRoutes
import com.ppk.easytopup.feature.trnxhistory.presentation.states.TrnxDetailUiState
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import com.ppk.easytopup.core.ui.R as UiR

fun NavGraphBuilder.trnxDetailScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TrnxHistoryNavCallbacks) -> Unit,
) {
    composable<TrnxHistoryRoutes.Detail> {
        val viewModel: TrnxDetailViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val imageUtil: ImageUtil = koinInject()
        val captureController = rememberCaptureController()
        val scope = rememberCoroutineScope()
        val chooserTitle = stringResource(R.string.history_share_chooser)
        var isSharing by remember { mutableStateOf(false) }

        TrnxDetailScreen(
            state = state,
            captureController = captureController,
            isSharing = isSharing,
            onNavigateUp = { onNavRoute(TrnxHistoryNavCallbacks.NavigateUp) },
            onShare = {
                if (isSharing || state !is TrnxDetailUiState.Ready) return@TrnxDetailScreen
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
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrnxDetailScreen(
    state: TrnxDetailUiState,
    captureController: CaptureController,
    isSharing: Boolean,
    onNavigateUp: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.history_detail_title)) },
            navigationIcon = {
                IconButton(onClick = onNavigateUp) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.history_back),
                    )
                }
            },
            actions = {
                if (state is TrnxDetailUiState.Ready) {
                    IconButton(onClick = onShare, enabled = !isSharing) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = stringResource(R.string.history_detail_share),
                        )
                    }
                }
            },
        )
        when (state) {
            TrnxDetailUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            TrnxDetailUiState.NotFound -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MaterialTheme.appSpacing.extraLarge),
                verticalArrangement = Arrangement.spacedBy(
                    MaterialTheme.appSpacing.small,
                    Alignment.CenterVertically,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.history_detail_not_found_title),
                    style = MaterialTheme.appTypography.titleMedium,
                    color = colors.contentPrimary,
                )
                Text(
                    stringResource(R.string.history_detail_not_found_message),
                    style = MaterialTheme.appTypography.bodyMedium,
                    color = colors.contentSecondary,
                )
            }
            is TrnxDetailUiState.Ready -> {
                val trnx = state.trnx
                val spacing = MaterialTheme.appSpacing
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = spacing.screenHorizontal, vertical = spacing.large),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    AppCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .capturable(captureController),
                    ) {
                        AppDetailRow(
                            label = stringResource(UiR.string.ds_receipt_transaction_id),
                            value = trnx.id,
                        )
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
                            value = trnx.planTitle(),
                        )
                        AppDetailRow(
                            label = stringResource(UiR.string.ds_receipt_amount),
                            value = formatKyat(trnx.amountMmk),
                        )
                        AppDetailRow(
                            label = stringResource(UiR.string.ds_receipt_date),
                            value = formatDateTime(trnx.createdAtMillis),
                        )
                        trnx.validityLabel()?.let {
                            AppDetailRow(
                                label = stringResource(UiR.string.ds_receipt_validity),
                                value = it,
                            )
                        }
                        AppDetailRow(
                            label = stringResource(UiR.string.ds_receipt_status),
                            value = "",
                            trailing = { StatusChip(status = trnx.status) },
                        )

                    }
                }
            }
        }
    }
}
