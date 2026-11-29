package com.ppk.easytopup.feature.topup.presentation.screens.review

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.model.TopupError
import com.ppk.easytopup.feature.topup.domain.model.TopupRequest
import com.ppk.easytopup.feature.topup.domain.usecase.CompleteTopupUseCase
import com.ppk.easytopup.feature.topup.presentation.navigation.TopupRoutes
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ReviewUiState(
    val phoneNumber: String,
    val ispCode: String,
    val ispName: String,
    val planId: String?,
    val customAmountMmk: Long?,
    val displayAmountMmk: Long,
    val planName: String,
    val planDetails: String?,
    val balanceMmk: Long?,
    val validityDays: Int?,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
) {
    val isBalanceLikelyInsufficient: Boolean
        get() = balanceMmk != null && balanceMmk < displayAmountMmk

    fun toTopupRequest(idempotencyKey: String = UUID.randomUUID().toString()): TopupRequest =
        TopupRequest(
            phoneNumber = phoneNumber,
            ispCode = requireNotNull(IspCode.fromCode(ispCode)),
            planId = planId,
            customAmountMmk = customAmountMmk,
            idempotencyKey = idempotencyKey,
        )

    fun ispCodeEnum(): IspCode? = IspCode.fromCode(ispCode)
}

sealed interface ReviewEvent {
    data class Succeeded(val trnxId: String) : ReviewEvent
    data class Failed(val route: TopupRoutes.Failed) : ReviewEvent
}

class ReviewViewModel(
    savedStateHandle: SavedStateHandle,
    private val completeTopup: CompleteTopupUseCase,
) : ViewModel() {
    private val route = savedStateHandle.toRoute<TopupRoutes.Review>()

    private val _uiState = MutableStateFlow(
        ReviewUiState(
            phoneNumber = route.phoneNumber,
            ispCode = route.ispCode,
            ispName = route.ispName,
            planId = route.planId,
            customAmountMmk = route.customAmountMmk,
            displayAmountMmk = route.displayAmountMmk,
            planName = route.planName,
            planDetails = route.planDetails,
            balanceMmk = route.balanceMmk,
            validityDays = route.validityDays,
        ),
    )
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private val events = Channel<ReviewEvent>(Channel.BUFFERED)
    val reviewEvents: Flow<ReviewEvent> = events.receiveAsFlow()

    fun onDismissError() = _uiState.update { it.copy(errorMessage = null) }

    fun onConfirm() {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = completeTopup(_uiState.value.toTopupRequest())) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val receipt = result.data.trnx
                    if (receipt.status == TrnxStatus.Failed) {
                        events.send(
                            ReviewEvent.Failed(
                                TopupRoutes.Failed(
                                    phoneNumber = receipt.phoneNumber,
                                    ispCode = receipt.ispCode,
                                    ispName = receipt.ispName,
                                    planName = receipt.planName,
                                    amountMmk = receipt.amountMmk,
                                    validityDays = receipt.validityDays,
                                    createdAtMillis = receipt.createdAtMillis,
                                    planKind = receipt.planKind.name,
                                ),
                            ),
                        )
                    } else {
                        events.send(ReviewEvent.Succeeded(receipt.id))
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.error.toUserMessage(),
                        )
                    }
                }
            }
        }
    }
}

private fun TopupError.toUserMessage(): String = when (this) {
    is TopupError.InsufficientBalance -> "Insufficient wallet balance."
    TopupError.InvalidPhoneNumber -> "Invalid phone number."
    TopupError.UnsupportedIsp -> "This operator is not supported."
    TopupError.PlanUnavailable -> "This package is no longer available."
    TopupError.InvalidAmount -> "Custom amount is invalid."
    TopupError.DuplicateRequest -> "This top-up was already submitted."
    TopupError.SessionExpired -> "Your session expired. Sign in again."
    TopupError.UserNotFound -> "User not found."
    is TopupError.Network -> "Network error. Please try again."
    TopupError.Unknown -> "Something went wrong. Please try again."
}
