package com.ppk.easytopup.feature.topup.presentation.states

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidation
import com.ppk.easytopup.feature.topup.domain.model.CustomAmountRule
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.model.TopupBlocker
import com.ppk.easytopup.feature.topup.domain.model.TopupPlan
import com.ppk.easytopup.feature.topup.domain.model.TopupSelection
import com.ppk.easytopup.feature.topup.domain.model.TopupTab
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmFormState(
    val phoneInput: String = "",
    val activeTab: TopupTab = TopupTab.DENOMINATIONS,
    val selectedPlanId: String? = null,
    val isCustomAmountVisible: Boolean = true,
    val customAmountInput: String = "",
    val selectionIsp: IspCode? = null,
    val isConfirmationVisible: Boolean = false,
)

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Unavailable(val error: DataError?) : CatalogUiState
    data object Ready : CatalogUiState
}

data class ConfirmationUi(
    val phoneNumber: String,
    val isp: IspUiModel,
    val selection: TopupSelection,
    val priceMmk: Long,
    val balanceMmk: Long?,
) {
    val isBalanceLikelyInsufficient: Boolean
        get() = balanceMmk != null && balanceMmk < priceMmk
}

data class ConfirmUiState(
    val form: ConfirmFormState = ConfirmFormState(),
    val balanceMmk: Long? = null,
    val phoneStatus: PhoneNumberStatus = PhoneNumberStatus.Empty,
    val isp: IspUiModel? = null,
    val catalogState: CatalogUiState = CatalogUiState.Loading,
    val isCatalogStale: Boolean = false,
    val denominations: List<TopupPlan> = emptyList(),
    val packages: List<TopupPlan> = emptyList(),
    val customAmountRule: CustomAmountRule? = null,
    val customAmountValidation: CustomAmountValidation = CustomAmountValidation.Empty,
    val selection: TopupSelection? = null,
    val isOnline: Boolean = true,
    val blocker: TopupBlocker? = TopupBlocker.INVALID_NUMBER,
    val confirmation: ConfirmationUi? = null,
) {
    val canProceed: Boolean get() = blocker == null
}

sealed interface ConfirmEvent {
    data class OpenReview(val route: TopupRoutes.Review) : ConfirmEvent
}
