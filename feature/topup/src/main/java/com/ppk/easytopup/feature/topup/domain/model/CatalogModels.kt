package com.ppk.easytopup.feature.topup.domain.model

import com.ppk.easytopup.core.common.result.DataError

data class CustomAmountRule(
    val minMmk: Long,
    val maxMmk: Long,
    val stepMmk: Long,
)

data class TelecomIsp(
    val code: IspCode,
    val displayName: String,
    val fullName: String,
    val logoUrl: String?,
    val customAmountRule: CustomAmountRule,
    val sortOrder: Int = 0,
)

enum class PlanType { DENOMINATION, DATA_PACKAGE }

data class TopupPlan(
    val id: String,
    val sku: String,
    val ispCode: IspCode,
    val type: PlanType,
    val name: String,
    val priceMmk: Long,
    val dataMb: Int?,
    val validityDays: Int?,
    val isDemo: Boolean = true,
    val sortOrder: Int = 0,
)

data class IspCatalog(
    val isp: TelecomIsp,
    val denominations: List<TopupPlan>,
    val packages: List<TopupPlan>,
)

sealed interface CatalogSyncStatus {
    data object Idle : CatalogSyncStatus
    data object Syncing : CatalogSyncStatus
    data object Synced : CatalogSyncStatus
    data class Failed(val error: DataError) : CatalogSyncStatus
}

data class UserBalance(
    val balanceMmk: Long,
    val syncedAtMillis: Long,
)
