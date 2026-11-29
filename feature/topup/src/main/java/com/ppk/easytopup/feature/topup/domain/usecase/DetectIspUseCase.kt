package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.phone.IspPrefixTable
import com.ppk.easytopup.feature.topup.domain.phone.MyanmarPhoneNumber
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus

class DetectIspUseCase {
    operator fun invoke(
        rawNumber: String,
        prefixes: IspPrefixTable = IspPrefixTable.Default,
    ): PhoneNumberStatus = MyanmarPhoneNumber.classify(rawNumber, prefixes)
}
