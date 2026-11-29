package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidation
import com.ppk.easytopup.feature.topup.domain.eligibility.TopupEligibility
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.model.TopupBlocker
import com.ppk.easytopup.feature.topup.domain.model.TopupSelection
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus

class EvaluateTopupEligibilityUseCase {
    operator fun invoke(
        phone: PhoneNumberStatus,
        catalog: IspCatalog?,
        selection: TopupSelection?,
        customAmount: CustomAmountValidation?,
        isOnline: Boolean,
    ): TopupBlocker? = TopupEligibility.blocker(phone, catalog, selection, customAmount, isOnline)
}
