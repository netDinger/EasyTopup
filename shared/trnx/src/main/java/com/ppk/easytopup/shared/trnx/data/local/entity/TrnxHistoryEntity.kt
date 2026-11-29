package com.ppk.easytopup.shared.trnx.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trnx_history",
    indices = [
        Index(value = ["user_id", "created_at", "id"]),
        Index(value = ["user_id", "isp_code"]),
        Index(value = ["user_id", "status"]),
    ],
)
data class TrnxHistoryEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "phone_number") val phoneNumber: String,
    @ColumnInfo(name = "isp_code") val ispCode: String,
    @ColumnInfo(name = "isp_name") val ispName: String,
    @ColumnInfo(name = "plan_name") val planName: String,
    @ColumnInfo(name = "plan_kind") val planKind: String,
    @ColumnInfo(name = "amount_mmk") val amountMmk: Long,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "validity_days") val validityDays: Int?,
    @ColumnInfo(name = "created_at") val createdAtMillis: Long,
)
