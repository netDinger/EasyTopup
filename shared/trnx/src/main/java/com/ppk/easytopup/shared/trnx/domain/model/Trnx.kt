package com.ppk.easytopup.shared.trnx.domain.model

enum class TrnxStatus { Success, Pending, Failed }

enum class PlanKind { Denomination, DataPackage, CustomAmount }

data class Trnx(
    val id: String,
    val userId: String,
    val phoneNumber: String,
    val ispCode: String,
    val ispName: String,
    val planName: String,
    val planKind: PlanKind,
    val amountMmk: Long,
    val status: TrnxStatus,
    val validityDays: Int?,
    val createdAtMillis: Long,
)
