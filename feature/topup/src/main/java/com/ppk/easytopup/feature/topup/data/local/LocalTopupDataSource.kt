package com.ppk.easytopup.feature.topup.data.local

import com.ppk.easytopup.core.common.coroutines.artificialApiDelay
import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.core.prefs.CachedUserBalance
import com.ppk.easytopup.core.prefs.UserPrefs
import com.ppk.easytopup.feature.topup.data.remote.response.CompleteTopupRequestDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspPrefixDto
import com.ppk.easytopup.feature.topup.data.remote.response.UserBalanceDto
import com.ppk.easytopup.feature.topup.data.remote.service.TopupRemoteService
import com.ppk.easytopup.feature.topup.domain.cache.CatalogCache
import com.ppk.easytopup.feature.topup.domain.model.PlanType
import com.ppk.easytopup.feature.topup.domain.model.TopupError
import com.ppk.easytopup.feature.topup.domain.model.TopupReceipt
import com.ppk.easytopup.feature.topup.domain.model.TopupRequest
import com.ppk.easytopup.shared.trnx.domain.model.PlanKind
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Room + default.json backed topup data (fully local).
 */
internal class LocalTopupDataSource(
    private val catalogLoader: DefaultCatalogLoader,
    private val catalogCache: CatalogCache,
    private val prefs: UserPrefs,
    private val currentUser: CurrentUserProvider,
    private val clock: () -> Long = System::currentTimeMillis,
) : TopupRemoteService {

    private val mutex = Mutex()
    private val catalog by lazy { catalogLoader.load() }

    override suspend fun fetchCatalog(): List<IspDto> {
        artificialApiDelay()
        return catalog.isps
    }

    override suspend fun fetchIspPrefixes(): List<IspPrefixDto> {
        artificialApiDelay()
        return catalog.ispPrefixes
    }

    override suspend fun fetchUserBalance(): UserBalanceDto? {
        artificialApiDelay()
        val userId = currentUser.userId.value ?: return null
        val cached = prefs.peekUserBalance(userId) ?: CachedUserBalance(
            balanceMmk = catalog.defaultBalanceMmk,
            syncedAtMillis = clock(),
        ).also { prefs.saveUserBalance(userId, it) }
        return UserBalanceDto(balanceMmk = cached.balanceMmk)
    }

    override suspend fun completeTopup(request: CompleteTopupRequestDto): String {
        error("Use submitLocal() — Edge Function JSON path removed")
    }

    suspend fun submitLocal(request: TopupRequest): TopupReceipt = mutex.withLock {
        artificialApiDelay()
        val userId = currentUser.userId.value ?: throw LocalTopupException(TopupError.SessionExpired)
        val isps = catalogCache.observeCatalog().first()
        val ispCatalog = isps.firstOrNull { it.isp.code == request.ispCode }
            ?: throw LocalTopupException(TopupError.UnsupportedIsp)

        val amount: Long
        val planName: String
        val planKind: PlanKind
        val validityDays: Int?
        val planId: String?

        val forceFail: Boolean
        if (request.planId != null) {
            val plan = (ispCatalog.denominations + ispCatalog.packages)
                .firstOrNull { it.id.equals(request.planId, ignoreCase = true) }
                ?: throw LocalTopupException(TopupError.PlanUnavailable)
            amount = plan.priceMmk
            planName = plan.name
            planKind = when (plan.type) {
                PlanType.DENOMINATION -> PlanKind.Denomination
                PlanType.DATA_PACKAGE -> PlanKind.DataPackage
            }
            validityDays = plan.validityDays
            planId = plan.id
            forceFail = plan.sku.equals(FAIL_PACKAGE_SKU, ignoreCase = true) ||
                plan.name.equals(FAIL_PACKAGE_NAME, ignoreCase = true)
        } else {
            val custom = request.customAmountMmk
                ?: throw LocalTopupException(TopupError.InvalidAmount)
            val rule = ispCatalog.isp.customAmountRule
            if (custom < rule.minMmk || custom > rule.maxMmk || custom % rule.stepMmk != 0L) {
                throw LocalTopupException(TopupError.InvalidAmount)
            }
            amount = custom
            planName = "Custom amount"
            planKind = PlanKind.CustomAmount
            validityDays = null
            planId = null
            forceFail = false
        }

        val current = prefs.peekUserBalance(userId)?.balanceMmk ?: catalog.defaultBalanceMmk
        if (!forceFail && current < amount) {
            throw LocalTopupException(TopupError.InsufficientBalance(current, amount))
        }
        val newBalance = if (forceFail) {
            current
        } else {
            (current - amount).also { next ->
                prefs.saveUserBalance(
                    userId,
                    CachedUserBalance(balanceMmk = next, syncedAtMillis = clock()),
                )
            }
        }

        val trnx = Trnx(
            id = UUID.randomUUID().toString(),
            userId = userId,
            phoneNumber = request.phoneNumber,
            ispCode = request.ispCode.code,
            ispName = ispCatalog.isp.displayName,
            planName = planName,
            planKind = planKind,
            amountMmk = amount,
            status = if (forceFail) TrnxStatus.Failed else TrnxStatus.Success,
            validityDays = validityDays,
            createdAtMillis = clock(),
        )
        // planId unused in Trnx model — kept for clarity of local path
        @Suppress("UNUSED_VARIABLE")
        val ignoredPlanId = planId

        TopupReceipt(trnx = trnx, balanceMmk = newBalance, replayed = false)
    }

    private companion object {
        const val FAIL_PACKAGE_SKU = "ATOM-DEMO-PKG-FAIL"
        const val FAIL_PACKAGE_NAME = "Fail Package"
    }
}

internal class LocalTopupException(val error: TopupError) : Exception(error.toString())
