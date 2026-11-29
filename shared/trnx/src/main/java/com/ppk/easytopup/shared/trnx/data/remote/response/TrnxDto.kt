package com.ppk.easytopup.shared.trnx.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TrnxDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("phone_number") val phoneNumber: String,
    @SerialName("isp_code") val ispCode: String,
    @SerialName("isp_name") val ispName: String,
    @SerialName("plan_type") val planType: String,
    @SerialName("plan_name") val planName: String,
    @SerialName("validity_days") val validityDays: Int? = null,
    @SerialName("amount_mmk") val amountMmk: Long,
    @SerialName("status") val status: String,
    @SerialName("created_at") val createdAt: String,
) {
    companion object {
        val COLUMNS = listOf(
            "id",
            "user_id",
            "phone_number",
            "isp_code",
            "isp_name",
            "plan_type",
            "plan_name",
            "validity_days",
            "amount_mmk",
            "status",
            "created_at",
        )
    }
}
