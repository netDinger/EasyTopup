package com.ppk.easytopup.feature.topup.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class IspDto(
    @SerialName("code") val code: String,
    @SerialName("name") val name: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("logo_bucket") val logoBucket: String,
    @SerialName("logo_path") val logoPath: String,
    @SerialName("custom_amount_min_mmk") val customAmountMinMmk: Long,
    @SerialName("custom_amount_max_mmk") val customAmountMaxMmk: Long,
    @SerialName("custom_amount_step_mmk") val customAmountStepMmk: Long,
    @SerialName("sort_order") val sortOrder: Int,
    @SerialName("topup_plans") val plans: List<TopupPlanDto> = emptyList(),
) {
    companion object {
        const val UNIFIED_CATALOG_SELECT =
            "code,name,display_name,logo_bucket,logo_path," +
                "custom_amount_min_mmk,custom_amount_max_mmk,custom_amount_step_mmk,sort_order," +
                "topup_plans(id,sku,isp_code,plan_type,name,price_mmk,data_allowance_mb," +
                "validity_days,is_demo,sort_order)"
    }
}

@Serializable
internal data class TopupPlanDto(
    @SerialName("id") val id: String,
    @SerialName("sku") val sku: String,
    @SerialName("isp_code") val ispCode: String,
    @SerialName("plan_type") val planType: String,
    @SerialName("name") val name: String,
    @SerialName("price_mmk") val priceMmk: Long,
    @SerialName("data_allowance_mb") val dataAllowanceMb: Int? = null,
    @SerialName("validity_days") val validityDays: Int? = null,
    @SerialName("is_demo") val isDemo: Boolean = true,
    @SerialName("sort_order") val sortOrder: Int = 0,
)

@Serializable
internal data class IspPrefixDto(
    @SerialName("prefix") val prefix: String,
    @SerialName("isp_code") val ispCode: String,
)

@Serializable
internal data class UserBalanceDto(
    @SerialName("balance_mmk") val balanceMmk: Long,
    @SerialName("currency") val currency: String = "MMK",
)

@Serializable
internal data class CompleteTopupRequestDto(
    @SerialName("phone_number") val phoneNumber: String,
    @SerialName("isp_code") val ispCode: String,
    @SerialName("plan_id") val planId: String? = null,
    @SerialName("custom_amount_mmk") val customAmountMmk: Long? = null,
    @SerialName("idempotency_key") val idempotencyKey: String,
)

@Serializable
internal data class CompleteTopupSuccessDto(
    @SerialName("success") val success: Boolean,
    @SerialName("replayed") val replayed: Boolean = false,
    @SerialName("transaction") val transaction: TopupTrnxDto,
    @SerialName("user") val user: UserBalanceDto,
)

@Serializable
internal data class TopupTrnxDto(
    @SerialName("id") val id: String,
    @SerialName("phone_number") val phoneNumber: String,
    @SerialName("isp_code") val ispCode: String,
    @SerialName("isp_name") val ispName: String,
    @SerialName("plan_id") val planId: String? = null,
    @SerialName("plan_sku") val planSku: String? = null,
    @SerialName("plan_type") val planType: String,
    @SerialName("plan_name") val planName: String,
    @SerialName("validity_days") val validityDays: Int? = null,
    @SerialName("amount_mmk") val amountMmk: Long,
    @SerialName("status") val status: String,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
internal data class CompleteTopupFailureDto(
    @SerialName("success") val success: Boolean = false,
    @SerialName("error") val error: CompleteTopupFailureBodyDto,
)

@Serializable
internal data class CompleteTopupFailureBodyDto(
    @SerialName("code") val code: String,
    @SerialName("message") val message: String? = null,
    @SerialName("wallet_balance_mmk") val walletBalanceMmk: Long? = null,
    @SerialName("balance_mmk") val balanceMmk: Long? = null,
    @SerialName("amount_mmk") val amountMmk: Long? = null,
)
