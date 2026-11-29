package com.ppk.easytopup.feature.topup.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.common.format.KYAT_DECIMAL_SUFFIX
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.format.formatKyatWhole
import com.ppk.easytopup.core.ui.components.AppCard
import com.ppk.easytopup.core.ui.components.AppOperatorLogo
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.components.AppSecondaryButton
import com.ppk.easytopup.core.ui.components.AppTopBar
import com.ppk.easytopup.core.ui.components.EtShimmerBox
import com.ppk.easytopup.core.ui.components.EtShimmerColumn
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appShapes
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.topup.R
import com.ppk.easytopup.feature.topup.domain.usecase.CashInError
import com.ppk.easytopup.feature.topup.domain.usecase.CashInUseCase
import com.ppk.easytopup.feature.topup.presentation.ispLogoRes
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupNavCallbacks
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.topup.presentation.states.HomeUiState
import com.ppk.easytopup.feature.topup.presentation.states.IspUiModel
import org.koin.androidx.compose.koinViewModel

private const val ON_PRIMARY_WELL_ALPHA = 0.16f
private const val ON_PRIMARY_SUPPORTING_ALPHA = 0.85f

fun NavGraphBuilder.homeScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TopupNavCallbacks) -> Unit,
) {
    composable<TopupRoutes.Root> {
        val viewModel: HomeViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()

        LifecycleStartEffect(viewModel) {
            viewModel.onScreenVisible()
            onStopOrDispose { }
        }

        HomeScreen(
            state = state,
            onStartTopup = { onNavRoute(TopupNavCallbacks.Home.ToConfirm) },
            onCashIn = viewModel::onCashIn,
            onDismissCashInError = viewModel::onDismissCashInError,
            onOperatorClick = { onNavRoute(TopupNavCallbacks.Home.ToConfirm) },
            modifier = modifier,
        )
    }
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onStartTopup: () -> Unit,
    onCashIn: () -> Unit,
    onDismissCashInError: () -> Unit,
    onOperatorClick: (IspUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    val showShimmer = state.balance.isRefreshing && state.balance.balanceMmk == null && state.isps.isEmpty()
    var balanceVisible by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AppTopBar(title = stringResource(R.string.topup_home_title))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = spacing.screenHorizontal)
                .padding(top = spacing.small, bottom = spacing.bottomNavigationClearance),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            if (showShimmer) {
                EtShimmerColumn(lines = 5)
            } else {
                WalletBalanceCard(
                    username = state.username,
                    balanceMmk = state.balance.balanceMmk,
                    isRefreshing = state.balance.isRefreshing,
                    balanceVisible = balanceVisible,
                    onToggleBalanceVisibility = { balanceVisible = !balanceVisible },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    AppPrimaryButton(
                        text = stringResource(R.string.topup_screen_title),
                        onClick = onStartTopup,
                        leadingIcon = AppIcons.Smartphone,
                        modifier = Modifier.weight(1f),
                    )
                    AppSecondaryButton(
                        text = stringResource(R.string.topup_home_cash_in),
                        onClick = onCashIn,
                        enabled = !state.isCashingIn,
                        leadingIcon = AppIcons.ChevronRight,
                        modifier = Modifier.weight(1f),
                    )
                }
                OperatorsCard(
                    operators = state.isps,
                    isLoading = state.isps.isEmpty() && state.balance.isRefreshing,
                    onOperatorClick = onOperatorClick,
                )
            }
        }
    }

    state.cashInError?.let { error ->
        AlertDialog(
            onDismissRequest = onDismissCashInError,
            title = { Text(stringResource(R.string.topup_home_cash_in)) },
            text = { Text(cashInErrorMessage(error)) },
            confirmButton = {
                TextButton(onClick = onDismissCashInError) {
                    Text(stringResource(R.string.topup_home_cash_in_ok))
                }
            },
        )
    }
}

@Composable
private fun WalletBalanceCard(
    username: String?,
    balanceMmk: Long?,
    isRefreshing: Boolean,
    balanceVisible: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    val supporting = colors.onPrimary.copy(alpha = ON_PRIMARY_SUPPORTING_ALPHA)
    val kyatSuffix = stringResource(R.string.topup_kyat_suffix)
    val displayName = username?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.topup_home_user_fallback)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.appShapes.large)
            .background(colors.primary)
            .padding(horizontal = spacing.large, vertical = spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.topup_home_welcome),
                style = MaterialTheme.appTypography.labelMedium,
                color = supporting,
            )
            Text(
                text = displayName,
                style = MaterialTheme.appTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.extraExtraSmall)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Box(
                    modifier = Modifier
                        .size(spacing.extraLarge)
                        .clip(CircleShape)
                        .background(colors.onPrimary.copy(alpha = ON_PRIMARY_WELL_ALPHA)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(AppIcons.Wallet),
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(spacing.large),
                    )
                }
                Text(
                    text = stringResource(R.string.topup_confirm_balance),
                    style = MaterialTheme.appTypography.labelMedium,
                    color = supporting,
                    modifier = Modifier.weight(1f),
                )
                if (isRefreshing && balanceMmk != null) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(spacing.medium),
                        color = colors.onPrimary,
                        strokeWidth = spacing.extraExtraSmall,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = spacing.extraLarge + spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                when {
                    balanceMmk == null && isRefreshing -> EtShimmerBox(
                        height = spacing.extraHuge,
                        modifier = Modifier.weight(1f),
                    )
                    balanceMmk == null -> Text(
                        text = stringResource(R.string.topup_em_dash),
                        style = MaterialTheme.appTypography.titleLarge,
                        color = colors.onPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    !balanceVisible -> Text(
                        text = stringResource(R.string.topup_home_balance_hidden, kyatSuffix),
                        style = MaterialTheme.appTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.onPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    else -> Text(
                        text = buildAnnotatedString {
                            append(formatKyatWhole(balanceMmk))
                            withStyle(
                                SpanStyle(
                                    fontSize = 12.sp,
                                    baselineShift = BaselineShift(0.35f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ) {
                                append(KYAT_DECIMAL_SUFFIX)
                            }
                            append(kyatSuffix)
                        },
                        style = MaterialTheme.appTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.onPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
                IconButton(
                    onClick = onToggleBalanceVisibility,
                    colors = IconButtonDefaults.iconButtonColors(contentColor = colors.onPrimary),
                ) {
                    Icon(
                        painter = painterResource(
                            if (balanceVisible) AppIcons.Visibility else AppIcons.VisibilityOff,
                        ),
                        contentDescription = stringResource(
                            if (balanceVisible) {
                                R.string.topup_home_hide_balance
                            } else {
                                R.string.topup_home_show_balance
                            },
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun OperatorsCard(
    operators: List<IspUiModel>,
    isLoading: Boolean,
    onOperatorClick: (IspUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.large)) {
            Text(
                text = stringResource(R.string.topup_home_operators),
                style = MaterialTheme.appTypography.titleSmall,
                color = MaterialTheme.appColorScheme.contentPrimary,
            )
            if (isLoading) {
                EtShimmerColumn(lines = 2)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    operators.forEach { operator ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOperatorClick(operator) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.small),
                        ) {
                            AppOperatorLogo(
                                url = operator.logoUrl,
                                operatorName = operator.displayName,
                                localDrawableRes = ispLogoRes(operator.code),
                            )
                            Text(
                                text = operator.displayName,
                                style = MaterialTheme.appTypography.labelMedium,
                                color = MaterialTheme.appColorScheme.contentSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun cashInErrorMessage(error: CashInError): String = when (error) {
    CashInError.WalletLimitReached -> stringResource(
        R.string.topup_home_cash_in_limit,
        formatKyat(CashInUseCase.MAX_WALLET_BALANCE_MMK),
    )
    CashInError.NoSession -> stringResource(R.string.topup_home_cash_in_failed)
}
