package com.ppk.easytopup.feature.topup.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class IspWithPlans(
    @Embedded val isp: IspEntity,
    @Relation(parentColumn = "code", entityColumn = "isp_code")
    val plans: List<TopupPlanEntity>,
)
