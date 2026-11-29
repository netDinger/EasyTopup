package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidation
import com.ppk.easytopup.feature.topup.domain.amount.CustomAmountValidator
import com.ppk.easytopup.feature.topup.domain.model.CustomAmountRule

class ValidateCustomAmountUseCase {
    operator fun invoke(input: String, rule: CustomAmountRule): CustomAmountValidation =
        CustomAmountValidator.validate(input, rule)
}
