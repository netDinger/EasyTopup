package com.ppk.easytopup.feature.topup.domain.eligibility

import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidation
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.model.TopupBlocker
import com.ppk.easytopup.feature.topup.domain.model.TopupSelection
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus

object TopupEligibility {
    fun blocker(
        phone: PhoneNumberStatus,
        catalog: IspCatalog?,
        selection: TopupSelection?,
        customAmount: CustomAmountValidation?,
        isOnline: Boolean,
    ): TopupBlocker? {
        val detected = when (phone) {
            is PhoneNumberStatus.Detected -> phone
            is PhoneNumberStatus.Unsupported -> return TopupBlocker.UNSUPPORTED_ISP
            else -> return TopupBlocker.INVALID_NUMBER
        }
        if (catalog == null || catalog.isp.code != detected.isp) return TopupBlocker.CATALOG_UNAVAILABLE

        if (selection == null) {
            return if (customAmount != null && customAmount != CustomAmountValidation.Empty) {
                TopupBlocker.INVALID_CUSTOM_AMOUNT
            } else {
                TopupBlocker.NO_SELECTION
            }
        }
        if (selection is TopupSelection.Plan) {
            val belongs = selection.plan.ispCode == detected.isp &&
                (catalog.denominations + catalog.packages).any { it.id == selection.plan.id }
            if (!belongs) return TopupBlocker.NO_SELECTION
        }
        // Local Room/default.json mode — topup does not need network.
        @Suppress("UNUSED_PARAMETER")
        val ignoredOnline = isOnline
        return null
    }
}
