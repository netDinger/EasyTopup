package com.ppk.easytopup.shared.trnx.data.mapper

import com.ppk.easytopup.shared.trnx.data.local.entity.TrnxHistoryEntity
import com.ppk.easytopup.shared.trnx.data.remote.response.TrnxDto
import com.ppk.easytopup.shared.trnx.domain.model.PlanKind
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import java.time.Instant

internal fun TrnxHistoryEntity.toDomain(): Trnx = Trnx(
    id = id,
    userId = userId,
    phoneNumber = phoneNumber,
    ispCode = ispCode,
    ispName = ispName,
    planName = planName,
    planKind = planKind.toPlanKind(),
    amountMmk = amountMmk,
    status = status.toTrnxStatus(),
    validityDays = validityDays,
    createdAtMillis = createdAtMillis,
)

internal fun Trnx.toEntity(): TrnxHistoryEntity = TrnxHistoryEntity(
    id = id.lowercase(),
    userId = userId,
    phoneNumber = phoneNumber,
    ispCode = ispCode,
    ispName = ispName,
    planName = planName,
    planKind = planKind.toStorage(),
    amountMmk = amountMmk,
    status = status.toStorage(),
    validityDays = validityDays,
    createdAtMillis = createdAtMillis,
)

internal fun TrnxDto.toDomain(): Trnx = Trnx(
    id = id.lowercase(),
    userId = userId,
    phoneNumber = phoneNumber,
    ispCode = ispCode,
    ispName = ispName,
    planName = planName,
    planKind = planType.toPlanKind(),
    amountMmk = amountMmk,
    status = status.toTrnxStatus(),
    validityDays = validityDays,
    createdAtMillis = runCatching { Instant.parse(createdAt).toEpochMilli() }
        .getOrElse { System.currentTimeMillis() },
)

internal fun String.toPlanKind(): PlanKind = when (uppercase()) {
    "DENOMINATION" -> PlanKind.Denomination
    "DATA_PACKAGE" -> PlanKind.DataPackage
    "CUSTOM_AMOUNT" -> PlanKind.CustomAmount
    else -> runCatching { PlanKind.valueOf(this) }.getOrDefault(PlanKind.CustomAmount)
}

internal fun PlanKind.toStorage(): String = when (this) {
    PlanKind.Denomination -> "DENOMINATION"
    PlanKind.DataPackage -> "DATA_PACKAGE"
    PlanKind.CustomAmount -> "CUSTOM_AMOUNT"
}

internal fun String.toTrnxStatus(): TrnxStatus = when (uppercase()) {
    "SUCCESS" -> TrnxStatus.Success
    "PENDING" -> TrnxStatus.Pending
    "FAILED" -> TrnxStatus.Failed
    else -> TrnxStatus.Success
}

internal fun TrnxStatus.toStorage(): String = when (this) {
    TrnxStatus.Success -> "SUCCESS"
    TrnxStatus.Pending -> "PENDING"
    TrnxStatus.Failed -> "FAILED"
}
