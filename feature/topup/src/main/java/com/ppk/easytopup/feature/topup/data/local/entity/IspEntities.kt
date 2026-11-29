package com.ppk.easytopup.feature.topup.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "isp")
data class IspEntity(
    @PrimaryKey @ColumnInfo(name = "code") val code: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "full_name") val fullName: String,
    @ColumnInfo(name = "logo_url") val logoUrl: String?,
    @ColumnInfo(name = "custom_min_mmk") val customMinMmk: Long,
    @ColumnInfo(name = "custom_max_mmk") val customMaxMmk: Long,
    @ColumnInfo(name = "custom_step_mmk") val customStepMmk: Long,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
)

@Entity(
    tableName = "topup_plans",
    foreignKeys = [
        ForeignKey(
            entity = IspEntity::class,
            parentColumns = ["code"],
            childColumns = ["isp_code"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("isp_code"), Index(value = ["sku"], unique = true)],
)
data class TopupPlanEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "sku") val sku: String,
    @ColumnInfo(name = "isp_code") val ispCode: String,
    @ColumnInfo(name = "plan_type") val planType: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "price_mmk") val priceMmk: Long,
    @ColumnInfo(name = "data_mb") val dataMb: Int?,
    @ColumnInfo(name = "validity_days") val validityDays: Int?,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
)

@Entity(tableName = "isp_prefixes")
data class IspPrefixEntity(
    @PrimaryKey @ColumnInfo(name = "prefix") val prefix: String,
    @ColumnInfo(name = "isp_code") val ispCode: String,
)
