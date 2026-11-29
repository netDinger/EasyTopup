package com.ppk.easytopup.feature.topup.data.mapper

import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.network.StorageUrlResolver
import com.ppk.easytopup.feature.topup.data.local.entity.IspEntity
import com.ppk.easytopup.feature.topup.data.local.entity.IspPrefixEntity
import com.ppk.easytopup.feature.topup.data.local.entity.IspWithPlans
import com.ppk.easytopup.feature.topup.data.local.entity.TopupPlanEntity
import com.ppk.easytopup.feature.topup.data.remote.response.CompleteTopupFailureBodyDto
import com.ppk.easytopup.feature.topup.data.remote.response.CompleteTopupSuccessDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspPrefixDto
import com.ppk.easytopup.feature.topup.data.remote.response.TopupPlanDto
import com.ppk.easytopup.feature.topup.data.remote.response.TopupTrnxDto
import com.ppk.easytopup.feature.topup.domain.model.CustomAmountRule
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.model.PlanType
import com.ppk.easytopup.feature.topup.domain.model.TelecomIsp
import com.ppk.easytopup.feature.topup.domain.model.TopupError
import com.ppk.easytopup.feature.topup.domain.model.TopupPlan
import com.ppk.easytopup.feature.topup.domain.model.TopupReceipt
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import com.ppk.easytopup.shared.trnx.domain.model.PlanKind
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import java.time.Instant

private val ISP_PREFIX_FORMAT = Regex("^09[0-9]{2,3}$")

internal fun IspPrefixDto.toDomainOrNull(): IspPrefix? {
    if (!ISP_PREFIX_FORMAT.matches(prefix)) return null
    val code = IspCode.fromCode(ispCode) ?: return null
    return IspPrefix(prefix = prefix, isp = code)
}

internal fun IspPrefixEntity.toDomainOrNull(): IspPrefix? {
    val code = IspCode.fromCode(ispCode) ?: return null
    return IspPrefix(prefix = prefix, isp = code)
}

internal fun IspPrefix.toEntity() = IspPrefixEntity(prefix = prefix, ispCode = isp.code)

internal fun IspDto.toDomain(storage: StorageUrlResolver): IspCatalog? {
    val ispCode = IspCode.fromCode(code) ?: return null
    val mappedPlans = plans.mapNotNull { it.toDomain(ispCode) }
        .sortedWith(compareBy({ it.sortOrder }, { it.priceMmk }))
    return IspCatalog(
        isp = TelecomIsp(
            code = ispCode,
            displayName = OperatorDisplayNames.forCode(ispCode.code),
            fullName = name,
            logoUrl = storage.publicUrl(logoBucket, logoPath),
            customAmountRule = CustomAmountRule(
                minMmk = customAmountMinMmk,
                maxMmk = customAmountMaxMmk,
                stepMmk = customAmountStepMmk,
            ),
            sortOrder = sortOrder,
        ),
        denominations = mappedPlans.filter { it.type == PlanType.DENOMINATION },
        packages = mappedPlans.filter { it.type == PlanType.DATA_PACKAGE },
    )
}

private fun TopupPlanDto.toDomain(ispCode: IspCode): TopupPlan? {
    val type = PlanType.entries.firstOrNull { it.name == planType } ?: return null
    return TopupPlan(
        id = id.lowercase(),
        sku = sku,
        ispCode = ispCode,
        type = type,
        name = name,
        priceMmk = priceMmk,
        dataMb = dataAllowanceMb,
        validityDays = validityDays,
        isDemo = isDemo,
        sortOrder = sortOrder,
    )
}

internal fun IspWithPlans.toDomain(): IspCatalog? {
    val code = IspCode.fromCode(isp.code) ?: return null
    val mapped = plans.sortedWith(compareBy({ it.sortOrder }, { it.priceMmk }))
        .mapNotNull { it.toDomain(code) }
    return IspCatalog(
        isp = TelecomIsp(
            code = code,
            displayName = OperatorDisplayNames.forCode(code.code),
            fullName = isp.fullName,
            logoUrl = isp.logoUrl,
            customAmountRule = CustomAmountRule(
                minMmk = isp.customMinMmk,
                maxMmk = isp.customMaxMmk,
                stepMmk = isp.customStepMmk,
            ),
            sortOrder = isp.sortOrder,
        ),
        denominations = mapped.filter { it.type == PlanType.DENOMINATION },
        packages = mapped.filter { it.type == PlanType.DATA_PACKAGE },
    )
}

private fun TopupPlanEntity.toDomain(ispCode: IspCode): TopupPlan? {
    val type = PlanType.entries.firstOrNull { it.name == planType } ?: return null
    return TopupPlan(
        id = id,
        sku = sku,
        ispCode = ispCode,
        type = type,
        name = name,
        priceMmk = priceMmk,
        dataMb = dataMb,
        validityDays = validityDays,
        isDemo = true,
        sortOrder = sortOrder,
    )
}

internal fun TelecomIsp.toEntity() = IspEntity(
    code = code.code,
    displayName = displayName,
    fullName = fullName,
    logoUrl = logoUrl,
    customMinMmk = customAmountRule.minMmk,
    customMaxMmk = customAmountRule.maxMmk,
    customStepMmk = customAmountRule.stepMmk,
    sortOrder = sortOrder,
)

internal fun TopupPlan.toEntity() = TopupPlanEntity(
    id = id.lowercase(),
    sku = sku,
    ispCode = ispCode.code,
    planType = type.name,
    name = name,
    priceMmk = priceMmk,
    dataMb = dataMb,
    validityDays = validityDays,
    sortOrder = sortOrder,
)

internal fun IspCatalog.toEntities(): Pair<IspEntity, List<TopupPlanEntity>> =
    isp.toEntity() to (denominations + packages).map { it.toEntity() }

internal fun TopupTrnxDto.toTrnx(userId: String): Trnx = Trnx(
    id = id.lowercase(),
    userId = userId,
    phoneNumber = phoneNumber,
    ispCode = ispCode,
    ispName = ispName,
    planName = planName,
    planKind = when (planType.uppercase()) {
        "DENOMINATION" -> PlanKind.Denomination
        "DATA_PACKAGE" -> PlanKind.DataPackage
        else -> PlanKind.CustomAmount
    },
    amountMmk = amountMmk,
    status = when (status.uppercase()) {
        "PENDING" -> TrnxStatus.Pending
        "FAILED" -> TrnxStatus.Failed
        else -> TrnxStatus.Success
    },
    validityDays = validityDays,
    createdAtMillis = runCatching { Instant.parse(createdAt).toEpochMilli() }
        .getOrElse { System.currentTimeMillis() },
)

internal fun CompleteTopupSuccessDto.toReceipt(userId: String) = TopupReceipt(
    trnx = transaction.toTrnx(userId),
    balanceMmk = user.balanceMmk,
    replayed = replayed,
)

internal fun CompleteTopupFailureBodyDto.toTopupError(): TopupError = when (code) {
    "INSUFFICIENT_BALANCE" -> TopupError.InsufficientBalance(
        balanceMmk = balanceMmk ?: walletBalanceMmk,
        amountMmk = amountMmk,
    )
    "INVALID_PHONE_NUMBER" -> TopupError.InvalidPhoneNumber
    "UNSUPPORTED_ISP", "ISP_MISMATCH" -> TopupError.UnsupportedIsp
    "PLAN_NOT_AVAILABLE", "PLAN_ISP_MISMATCH" -> TopupError.PlanUnavailable
    "INVALID_AMOUNT" -> TopupError.InvalidAmount
    "IDEMPOTENCY_KEY_REUSED" -> TopupError.DuplicateRequest
    "UNAUTHORIZED" -> TopupError.SessionExpired
    "USER_NOT_FOUND" -> TopupError.UserNotFound
    else -> TopupError.Unknown
}
