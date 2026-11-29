package com.ppk.easytopup.feature.topup.presentation.screens.confirm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.common.format.KYAT_DECIMAL_SUFFIX
import com.ppk.easytopup.core.common.format.formatDataAllowance
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.format.formatKyatWhole
import com.ppk.easytopup.core.common.format.formatValidity
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.ui.components.AppBanner
import com.ppk.easytopup.core.ui.components.AppBannerTone
import com.ppk.easytopup.core.ui.components.AppDivider
import com.ppk.easytopup.core.ui.components.AppEmptyState
import com.ppk.easytopup.core.ui.components.AppOperatorLogo
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.components.AppSelectableCard
import com.ppk.easytopup.core.ui.components.AppTextField
import com.ppk.easytopup.core.ui.components.AppTopBar
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.topup.R
import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidation
import com.ppk.easytopup.feature.topup.domain.model.CustomAmountRule
import com.ppk.easytopup.feature.topup.domain.model.TopupPlan
import com.ppk.easytopup.feature.topup.domain.model.TopupTab
import com.ppk.easytopup.feature.topup.domain.phone.PhoneInputFormatting
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus
import com.ppk.easytopup.feature.topup.presentation.contact.rememberContactPhonePicker
import com.ppk.easytopup.feature.topup.presentation.ispLogoRes
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupNavCallbacks
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.topup.presentation.states.CatalogUiState
import com.ppk.easytopup.feature.topup.presentation.states.ConfirmEvent
import com.ppk.easytopup.feature.topup.presentation.states.ConfirmUiState
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

fun NavGraphBuilder.confirmScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TopupNavCallbacks) -> Unit,
) {
    composable<TopupRoutes.Confirm> {
        val viewModel: ConfirmViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val pickContact = rememberContactPhonePicker(onPhonePicked = viewModel::onPhoneNumberChange)

        LaunchedEffect(viewModel) {
            viewModel.confirmEvents.collect { event ->
                when (event) {
                    is ConfirmEvent.OpenReview ->
                        onNavRoute(TopupNavCallbacks.Confirm.ToReview(event.route))
                }
            }
        }

        ConfirmScreen(
            state = state,
            onNavigateUp = { onNavRoute(TopupNavCallbacks.NavigateUp) },
            onPhoneNumberChange = viewModel::onPhoneNumberChange,
            onClearPhoneNumber = { viewModel.onPhoneNumberChange("") },
            onPickContact = pickContact,
            onTabSelected = viewModel::onTabSelected,
            onPlanSelected = viewModel::onPlanSelected,
            onCustomAmountChange = viewModel::onCustomAmountChange,
            onRetryCatalog = viewModel::onRetryCatalog,
            onProceed = viewModel::onProceed,
            modifier = modifier,
        )
    }
}

@Composable
fun ConfirmScreen(
    state: ConfirmUiState,
    onNavigateUp: () -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onClearPhoneNumber: () -> Unit,
    onPickContact: () -> Unit,
    onTabSelected: (TopupTab) -> Unit,
    onPlanSelected: (String) -> Unit,
    onCustomAmountChange: (String) -> Unit,
    onRetryCatalog: () -> Unit,
    onProceed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    var packageInfo by remember { mutableStateOf<TopupPlan?>(null) }
    val phoneFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val detectedIsp = (state.phoneStatus as? PhoneNumberStatus.Detected)?.isp

    LaunchedEffect(detectedIsp) {
        if (detectedIsp == null) {
            phoneFocusRequester.requestFocus()
            delay(100)
            keyboardController?.show()
        } else {
            releasePhoneInputFocus(focusManager, keyboardController)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        AppTopBar(
            title = stringResource(R.string.topup_screen_title),
            onNavigateUp = onNavigateUp,
            navigateUpContentDescription = stringResource(R.string.topup_back),
            actions = {
                Text(
                    text = state.balanceMmk?.let {
                        "${formatKyatWhole(it)}$KYAT_DECIMAL_SUFFIX${stringResource(R.string.topup_kyat_suffix)}"
                    } ?: stringResource(R.string.topup_em_dash),
                    style = MaterialTheme.appTypography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary,
                    modifier = Modifier.padding(end = spacing.medium),
                )
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal)
                .padding(top = spacing.small, bottom = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            if (!state.isOnline) {
                AppBanner(
                    message = stringResource(R.string.topup_offline_banner),
                    tone = AppBannerTone.Warning,
                )
            }
            AppTextField(
                value = PhoneInputFormatting.suffixForDisplay(state.form.phoneInput),
                onValueChange = { suffix ->
                    onPhoneNumberChange(PhoneInputFormatting.fullNumberFromSuffix(suffix))
                },
                label = stringResource(R.string.topup_phone_label),
                placeholder = stringResource(R.string.topup_phone_placeholder),
                supportingText = phoneSupportingText(state),
                isError = state.phoneStatus is PhoneNumberStatus.Invalid ||
                    state.phoneStatus is PhoneNumberStatus.Unsupported,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = if (detectedIsp == null) AppIcons.Smartphone else null,
                leadingContent = detectedIsp?.let { isp ->
                    {
                        AppOperatorLogo(
                            url = state.isp?.logoUrl,
                            operatorName = OperatorDisplayNames.forCode(isp.code),
                            localDrawableRes = ispLogoRes(isp),
                            size = spacing.extraLarge,
                        )
                    }
                },
                prefix = {
                    Text(
                        text = stringResource(R.string.topup_phone_prefix),
                        style = MaterialTheme.appTypography.bodyLarge,
                        color = colors.contentPrimary,
                    )
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.form.phoneInput.isNotEmpty()) {
                            IconButton(onClick = onClearPhoneNumber) {
                                Box(
                                    modifier = Modifier
                                        .size(spacing.large)
                                        .clip(CircleShape)
                                        .background(colors.contentSecondary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(AppIcons.Close),
                                        contentDescription = stringResource(R.string.topup_clear_phone),
                                        tint = colors.surface,
                                        modifier = Modifier.size(spacing.medium),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onPickContact) {
                            Icon(
                                painter = painterResource(AppIcons.User),
                                contentDescription = stringResource(R.string.topup_pick_contact),
                                tint = colors.contentSecondary,
                            )
                        }
                    }
                },
                modifier = Modifier.focusRequester(phoneFocusRequester),
            )
            ConfirmTabRow(activeTab = state.form.activeTab, onTabSelected = onTabSelected)
            when (state.catalogState) {
                CatalogUiState.Loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(spacing.extraLarge))
                    }
                }
                is CatalogUiState.Unavailable -> AppEmptyState(
                    icon = AppIcons.CloudOff,
                    title = stringResource(R.string.topup_catalog_error_title),
                    message = stringResource(R.string.topup_catalog_error_message),
                    iconTint = colors.warning,
                    actionLabel = stringResource(R.string.topup_retry),
                    onAction = onRetryCatalog,
                )
                CatalogUiState.Ready -> when {
                    state.phoneStatus is PhoneNumberStatus.Unsupported ->
                        Hint(stringResource(R.string.topup_unsupported_hint))
                    state.phoneStatus !is PhoneNumberStatus.Detected ->
                        Hint(stringResource(R.string.topup_enter_number_hint))
                    state.form.activeTab == TopupTab.DENOMINATIONS -> DenominationSection(
                        denominations = state.denominations,
                        selectedPlanId = state.form.selectedPlanId,
                        customAmountInput = state.form.customAmountInput,
                        customAmountValidation = state.customAmountValidation,
                        customAmountRule = state.customAmountRule,
                        onPlanSelected = onPlanSelected,
                        onCustomAmountChange = onCustomAmountChange,
                    )
                    else -> PackageSection(
                        packages = state.packages,
                        selectedPlanId = state.form.selectedPlanId,
                        onPlanSelected = onPlanSelected,
                        onInfoClick = { packageInfo = it },
                    )
                }
            }
        }
        AppDivider()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.medium),
        ) {
            AppPrimaryButton(
                text = stringResource(R.string.topup_continue),
                onClick = onProceed,
                enabled = state.canProceed,
            )
        }
    }

    packageInfo?.let { plan ->
        AlertDialog(
            onDismissRequest = { packageInfo = null },
            title = { Text(stringResource(R.string.topup_package_info_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                    Text(plan.name, style = MaterialTheme.appTypography.titleMedium)
                    Text(stringResource(R.string.topup_package_info_price, formatKyat(plan.priceMmk)))
                    plan.dataMb?.let {
                        Text(stringResource(R.string.topup_package_info_data, formatDataAllowance(it)))
                    }
                    plan.validityDays?.let {
                        Text(stringResource(R.string.topup_package_info_validity, formatValidity(it)))
                    }
                    Text(stringResource(R.string.topup_package_info_demo_note))
                }
            },
            confirmButton = {
                TextButton(onClick = { packageInfo = null }) {
                    Text(stringResource(R.string.topup_package_info_ok))
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfirmTabRow(
    activeTab: TopupTab,
    onTabSelected: (TopupTab) -> Unit,
) {
    val colors = MaterialTheme.appColorScheme
    PrimaryTabRow(
        selectedTabIndex = activeTab.ordinal,
        modifier = Modifier.fillMaxWidth(),
        containerColor = colors.background,
        contentColor = colors.primary,
        indicator = {
            TabRowDefaults.PrimaryIndicator(
                modifier = Modifier.tabIndicatorOffset(activeTab.ordinal, matchContentSize = false),
                color = colors.primary,
            )
        },
        divider = { HorizontalDivider(color = colors.outlineVariant) },
    ) {
        TopupTab.entries.forEach { tab ->
            val selected = tab == activeTab
            Tab(
                selected = selected,
                onClick = { onTabSelected(tab) },
                selectedContentColor = colors.primary,
                unselectedContentColor = colors.contentSecondary,
                text = {
                    Text(
                        text = stringResource(
                            when (tab) {
                                TopupTab.DENOMINATIONS -> R.string.topup_tab_topup
                                TopupTab.PACKAGES -> R.string.topup_tab_packages
                            },
                        ),
                        style = MaterialTheme.appTypography.titleSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun DenominationSection(
    denominations: List<TopupPlan>,
    selectedPlanId: String?,
    customAmountInput: String,
    customAmountValidation: CustomAmountValidation,
    customAmountRule: CustomAmountRule?,
    onPlanSelected: (String) -> Unit,
    onCustomAmountChange: (String) -> Unit,
) {
    val spacing = MaterialTheme.appSpacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
        if (denominations.isEmpty()) {
            Hint(stringResource(R.string.topup_no_denominations))
        } else {
            denominations.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                ) {
                    row.forEach { plan ->
                        AppSelectableCard(
                            selected = plan.id == selectedPlanId,
                            onClick = { onPlanSelected(plan.id) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(spacing.extraExtraSmall),
                            ) {
                                Text(
                                    text = formatKyat(plan.priceMmk),
                                    style = MaterialTheme.appTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.appColorScheme.contentPrimary,
                                )
                                Text(
                                    text = plan.name,
                                    style = MaterialTheme.appTypography.bodySmall,
                                    color = MaterialTheme.appColorScheme.contentSecondary,
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        if (customAmountRule != null) {
            val error = customAmountError(customAmountValidation, customAmountRule)
            AppTextField(
                value = customAmountInput,
                onValueChange = onCustomAmountChange,
                label = stringResource(R.string.topup_custom_amount_label),
                supportingText = error
                    ?: stringResource(
                        R.string.topup_custom_amount_step_hint,
                        formatKyat(customAmountRule.stepMmk),
                    ),
                isError = error != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }
    }
}

@Composable
private fun PackageSection(
    packages: List<TopupPlan>,
    selectedPlanId: String?,
    onPlanSelected: (String) -> Unit,
    onInfoClick: (TopupPlan) -> Unit,
) {
    val spacing = MaterialTheme.appSpacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
        if (packages.isEmpty()) {
            Hint(stringResource(R.string.topup_no_packages))
        } else {
            packages.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                ) {
                    row.forEach { plan ->
                        AppSelectableCard(
                            selected = plan.id == selectedPlanId,
                            onClick = { onPlanSelected(plan.id) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = spacing.extraLarge),
                                    verticalArrangement = Arrangement.spacedBy(spacing.extraExtraSmall),
                                ) {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.appTypography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = MaterialTheme.appColorScheme.contentPrimary,
                                    )
                                    Text(
                                        text = formatKyat(plan.priceMmk),
                                        style = MaterialTheme.appTypography.bodyMedium,
                                        color = MaterialTheme.appColorScheme.contentSecondary,
                                    )
                                    plan.validityDays?.let {
                                        Text(
                                            text = formatValidity(it),
                                            style = MaterialTheme.appTypography.labelSmall,
                                            color = MaterialTheme.appColorScheme.contentSecondary,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onInfoClick(plan) },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(spacing.control),
                                ) {
                                    Icon(
                                        painter = painterResource(AppIcons.Info),
                                        contentDescription = stringResource(R.string.topup_package_info_title),
                                        tint = MaterialTheme.appColorScheme.primary,
                                        modifier = Modifier.size(spacing.large),
                                    )
                                }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.appTypography.bodyMedium,
        color = MaterialTheme.appColorScheme.contentSecondary,
    )
}

@Composable
private fun phoneSupportingText(state: ConfirmUiState): String = when (val status = state.phoneStatus) {
    PhoneNumberStatus.Empty -> stringResource(R.string.topup_phone_helper)
    is PhoneNumberStatus.Incomplete -> stringResource(R.string.topup_phone_incomplete)
    is PhoneNumberStatus.Invalid -> stringResource(R.string.topup_phone_invalid)
    is PhoneNumberStatus.Unsupported -> stringResource(R.string.topup_phone_unsupported)
    is PhoneNumberStatus.Detected -> OperatorDisplayNames.forCode(status.isp.code)
}

@Composable
private fun customAmountError(
    validation: CustomAmountValidation,
    rule: CustomAmountRule,
): String? = when (validation) {
    CustomAmountValidation.Empty -> null
    CustomAmountValidation.NotANumber -> stringResource(R.string.topup_custom_amount_not_number)
    is CustomAmountValidation.BelowMinimum ->
        stringResource(R.string.topup_custom_amount_below, formatKyat(rule.minMmk))
    is CustomAmountValidation.AboveMaximum ->
        stringResource(R.string.topup_custom_amount_above, formatKyat(rule.maxMmk))
    is CustomAmountValidation.InvalidStep ->
        stringResource(R.string.topup_custom_amount_step, formatKyat(rule.stepMmk))
    is CustomAmountValidation.Valid -> null
}

private fun releasePhoneInputFocus(
    focusManager: FocusManager,
    keyboardController: androidx.compose.ui.platform.SoftwareKeyboardController?,
) {
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
}
