package com.ppk.easytopup.feature.topup.presentation.navigation

import kotlinx.serialization.Serializable

object TopupRoutes {
    @Serializable
    data object Graph

    @Serializable
    data object Root

    /** Amount/package selection screen. */
    @Serializable
    data object Confirm

    /** Full-page confirmation before processing. */
    @Serializable
    data class Review(
        val phoneNumber: String,
        val ispCode: String,
        val ispName: String,
        val planId: String? = null,
        val customAmountMmk: Long? = null,
        val displayAmountMmk: Long,
        val planName: String,
        val planDetails: String? = null,
        val balanceMmk: Long? = null,
        val validityDays: Int? = null,
    )

    @Serializable
    data class Success(val trnxId: String)

    /** Ephemeral failure result — not stored in History (no transaction id). */
    @Serializable
    data class Failed(
        val phoneNumber: String,
        val ispCode: String,
        val ispName: String,
        val planName: String,
        val amountMmk: Long,
        val validityDays: Int? = null,
        val createdAtMillis: Long,
        val planKind: String = "DATA_PACKAGE",
    )
}
