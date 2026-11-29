package com.ppk.easytopup.feature.topup.presentation.screens.confirm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppk.easytopup.core.common.network.NetworkMonitor
import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidation
import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidator
import com.ppk.easytopup.feature.topup.domain.model.CatalogSyncStatus
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.model.TopupSelection
import com.ppk.easytopup.feature.topup.domain.model.TopupTab
import com.ppk.easytopup.feature.topup.domain.model.UserBalance
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefixTable
import com.ppk.easytopup.feature.topup.domain.phone.MyanmarPhoneNumber
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus
import com.ppk.easytopup.feature.topup.domain.phone.resolvePrefixTable
import com.ppk.easytopup.feature.topup.domain.usecase.DetectIspUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.EvaluateTopupEligibilityUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveCatalogSyncStatusUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveCatalogUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveIspPrefixesUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveUserBalanceUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.SyncCatalogUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.SyncIspPrefixesUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ValidateCustomAmountUseCase
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.feature.topup.presentation.states.CatalogUiState
import com.ppk.easytopup.feature.topup.presentation.states.ConfirmEvent
import com.ppk.easytopup.feature.topup.presentation.states.ConfirmFormState
import com.ppk.easytopup.feature.topup.presentation.states.ConfirmUiState
import com.ppk.easytopup.feature.topup.presentation.states.ConfirmationUi
import com.ppk.easytopup.feature.topup.presentation.states.IspUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class ConfirmViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeCatalog: ObserveCatalogUseCase,
    observeCatalogSyncStatus: ObserveCatalogSyncStatusUseCase,
    private val syncCatalog: SyncCatalogUseCase,
    private val syncIspPrefixes: SyncIspPrefixesUseCase,
    observeIspPrefixes: ObserveIspPrefixesUseCase,
    observeUserBalance: ObserveUserBalanceUseCase,
    private val detectIsp: DetectIspUseCase,
    private val validateCustomAmount: ValidateCustomAmountUseCase,
    private val evaluateEligibility: EvaluateTopupEligibilityUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val formState = MutableStateFlow(restoreForm())
    private val events = Channel<ConfirmEvent>(Channel.BUFFERED)
    private val roomPrefixes = MutableStateFlow<List<IspPrefix>>(emptyList())

    val confirmEvents: Flow<ConfirmEvent> = events.receiveAsFlow()

    private val catalogInputs = combine(
        observeCatalog(),
        observeCatalogSyncStatus(),
    ) { catalog, status -> catalog to status }

    val uiState: StateFlow<ConfirmUiState> = combine(
        formState,
        catalogInputs,
        roomPrefixes,
        observeUserBalance(),
        networkMonitor.isOnline,
    ) { form, catalog, prefixes, balance, online ->
        buildUiState(
            form = form,
            catalogs = catalog.first,
            syncStatus = catalog.second,
            roomPrefixes = prefixes,
            balance = balance,
            isOnline = online,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ConfirmUiState(form = formState.value))

    init {
        syncCatalog()
        syncIspPrefixes()
        viewModelScope.launch {
            observeIspPrefixes().collect { roomPrefixes.value = it }
        }
    }

    fun onPhoneNumberChange(raw: String) {
        val normalized = MyanmarPhoneNumber.normalize(raw).take(MAX_PHONE_INPUT_LENGTH)
        val detected = (detectIsp(normalized, prefixTable()) as? PhoneNumberStatus.Detected)?.isp
        updateForm { form ->
            val ispChanged = detected != null && form.selectionIsp != null && detected != form.selectionIsp
            if (ispChanged) {
                form.copy(
                    phoneInput = normalized,
                    selectedPlanId = null,
                    customAmountInput = "",
                    selectionIsp = null,
                )
            } else {
                form.copy(phoneInput = normalized)
            }
        }
    }

    fun onTabSelected(tab: TopupTab) = updateForm { form ->
        if (form.activeTab == tab) {
            form
        } else {
            form.copy(
                activeTab = tab,
                selectedPlanId = null,
                customAmountInput = "",
                isCustomAmountVisible = true,
                selectionIsp = null,
            )
        }
    }

    fun onPlanSelected(planId: String) = updateForm { form ->
        form.copy(
            selectedPlanId = planId,
            customAmountInput = "",
            selectionIsp = currentIsp(form),
        )
    }

    fun onCustomAmountChange(input: String) = updateForm { form ->
        val sanitized = CustomAmountValidator.sanitize(input)
        form.copy(
            customAmountInput = sanitized,
            selectedPlanId = if (sanitized.isNotEmpty()) null else form.selectedPlanId,
            selectionIsp = if (sanitized.isNotEmpty()) currentIsp(form) else form.selectionIsp,
            isCustomAmountVisible = true,
        )
    }

    fun onRetryCatalog() = syncCatalog(retry = true)

    fun onProceed() {
        val state = uiState.value
        if (!state.canProceed) return
        val confirmation = state.confirmationPreview() ?: return
        val selection = confirmation.selection
        val plan = (selection as? TopupSelection.Plan)?.plan
        val details = plan?.let { packageDetails(it) }
        val route = TopupRoutes.Review(
            phoneNumber = confirmation.phoneNumber,
            ispCode = confirmation.isp.code.code,
            ispName = confirmation.isp.displayName,
            planId = plan?.id,
            customAmountMmk = (selection as? TopupSelection.CustomAmount)?.amountMmk,
            displayAmountMmk = confirmation.priceMmk,
            planName = when (selection) {
                is TopupSelection.Plan -> selection.plan.name
                is TopupSelection.CustomAmount -> "Custom amount"
            },
            planDetails = details,
            balanceMmk = confirmation.balanceMmk,
            validityDays = plan?.validityDays,
        )
        viewModelScope.launch { events.send(ConfirmEvent.OpenReview(route)) }
    }

    private fun packageDetails(plan: com.ppk.easytopup.feature.topup.domain.model.TopupPlan): String? {
        if (plan.type != com.ppk.easytopup.feature.topup.domain.model.PlanType.DATA_PACKAGE) return null
        val parts = buildList {
            plan.dataMb?.let { add(com.ppk.easytopup.core.common.format.formatDataAllowance(it)) }
            plan.validityDays?.let { add(com.ppk.easytopup.core.common.format.formatValidity(it)) }
            add(com.ppk.easytopup.core.common.format.formatKyat(plan.priceMmk))
        }
        return parts.joinToString(" · ").ifBlank { null }
    }

    private fun currentIsp(form: ConfirmFormState) =
        (detectIsp(form.phoneInput, prefixTable()) as? PhoneNumberStatus.Detected)?.isp

    private fun prefixTable(): IspPrefixTable = resolvePrefixTable(roomPrefixes.value)

    private fun updateForm(transform: (ConfirmFormState) -> ConfirmFormState) {
        val updated = formState.updateAndGet(transform)
        savedStateHandle[KEY_FORM] = Json.encodeToString(updated)
    }

    private fun restoreForm(): ConfirmFormState =
        savedStateHandle.get<String>(KEY_FORM)
            ?.let { runCatching { Json.decodeFromString<ConfirmFormState>(it) }.getOrNull() }
            ?: ConfirmFormState()

    private fun buildUiState(
        form: ConfirmFormState,
        catalogs: List<IspCatalog>,
        syncStatus: CatalogSyncStatus,
        roomPrefixes: List<IspPrefix>,
        balance: UserBalance?,
        isOnline: Boolean,
    ): ConfirmUiState {
        val phoneStatus = detectIsp(form.phoneInput, resolvePrefixTable(roomPrefixes))
        val detectedCode = (phoneStatus as? PhoneNumberStatus.Detected)?.isp
        val ispCatalog = catalogs.firstOrNull { it.isp.code == detectedCode }
        val isp = detectedCode?.let { code ->
            IspUiModel(
                code = code,
                displayName = com.ppk.easytopup.core.common.operator.OperatorDisplayNames.forCode(code.code),
                logoUrl = ispCatalog?.isp?.logoUrl,
            )
        }
        val rule = ispCatalog?.isp?.customAmountRule
        val customValidation = if (form.activeTab == TopupTab.DENOMINATIONS && rule != null) {
            validateCustomAmount(form.customAmountInput, rule)
        } else {
            CustomAmountValidation.Empty
        }
        val selection = resolveSelection(form, ispCatalog, customValidation)
        val blocker = evaluateEligibility(
            phone = phoneStatus,
            catalog = ispCatalog,
            selection = selection,
            customAmount = customValidation.takeIf {
                form.activeTab == TopupTab.DENOMINATIONS && form.selectedPlanId == null
            },
            isOnline = isOnline,
        )
        val catalogState = when {
            catalogs.isNotEmpty() -> CatalogUiState.Ready
            syncStatus is CatalogSyncStatus.Failed -> CatalogUiState.Unavailable(syncStatus.error)
            else -> CatalogUiState.Loading
        }
        return ConfirmUiState(
            form = form,
            balanceMmk = balance?.balanceMmk,
            phoneStatus = phoneStatus,
            isp = isp,
            catalogState = catalogState,
            isCatalogStale = catalogs.isNotEmpty() && syncStatus is CatalogSyncStatus.Failed,
            denominations = ispCatalog?.denominations.orEmpty(),
            packages = ispCatalog?.packages.orEmpty(),
            customAmountRule = rule,
            customAmountValidation = customValidation,
            selection = selection,
            isOnline = isOnline,
            blocker = blocker,
            confirmation = null,
        )
    }

    private fun ConfirmUiState.confirmationPreview(): ConfirmationUi? {
        val selection = selection ?: return null
        val isp = isp ?: return null
        if (blocker != null) return null
        val phone = phoneStatus.normalized
        return ConfirmationUi(
            phoneNumber = phone,
            isp = isp,
            selection = selection,
            priceMmk = selection.amountMmk,
            balanceMmk = balanceMmk,
        )
    }

    private fun resolveSelection(
        form: ConfirmFormState,
        catalog: IspCatalog?,
        customValidation: CustomAmountValidation,
    ): TopupSelection? {
        if (catalog == null) return null
        form.selectedPlanId?.let { id ->
            val plans = when (form.activeTab) {
                TopupTab.DENOMINATIONS -> catalog.denominations
                TopupTab.PACKAGES -> catalog.packages
            }
            return plans.firstOrNull { it.id == id }?.let(TopupSelection::Plan)
        }
        if (form.activeTab == TopupTab.DENOMINATIONS && customValidation is CustomAmountValidation.Valid) {
            return TopupSelection.CustomAmount(customValidation.amountMmk)
        }
        return null
    }

    private companion object {
        const val KEY_FORM = "confirm_form"
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MAX_PHONE_INPUT_LENGTH = 16
    }
}
