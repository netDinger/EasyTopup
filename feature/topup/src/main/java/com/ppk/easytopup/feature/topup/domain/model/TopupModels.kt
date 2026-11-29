package com.ppk.easytopup.feature.topup.domain.model

import com.ppk.easytopup.core.common.result.DataError
import com.ppk.easytopup.core.common.result.NetworkError
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import kotlinx.serialization.Serializable

@Serializable
enum class TopupTab { DENOMINATIONS, PACKAGES }

sealed interface TopupSelection {
    val amountMmk: Long

    data class Plan(val plan: TopupPlan) : TopupSelection {
        override val amountMmk: Long get() = plan.priceMmk
    }

    data class CustomAmount(override val amountMmk: Long) : TopupSelection
}

enum class TopupBlocker {
    INVALID_NUMBER,
    UNSUPPORTED_ISP,
    CATALOG_UNAVAILABLE,
    NO_SELECTION,
    INVALID_CUSTOM_AMOUNT,
    OFFLINE,
}

data class TopupRequest(
    val phoneNumber: String,
    val ispCode: IspCode,
    val planId: String?,
    val customAmountMmk: Long?,
    val idempotencyKey: String,
)

data class TopupReceipt(
    val trnx: Trnx,
    val balanceMmk: Long,
    val replayed: Boolean,
)

sealed interface TopupError : DataError {
    data class InsufficientBalance(val balanceMmk: Long?, val amountMmk: Long?) : TopupError
    data object InvalidPhoneNumber : TopupError
    data object UnsupportedIsp : TopupError
    data object PlanUnavailable : TopupError
    data object InvalidAmount : TopupError
    data object DuplicateRequest : TopupError
    data object SessionExpired : TopupError
    data object UserNotFound : TopupError
    data class Network(val error: NetworkError) : TopupError
    data object Unknown : TopupError
}
