package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.phone.InvalidPhoneReason
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefix
import com.ppk.easytopup.feature.topup.domain.phone.IspPrefixTable
import com.ppk.easytopup.feature.topup.domain.phone.PhoneNumberStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class DetectIspUseCaseTest {

    private val detectIsp = DetectIspUseCase()

    @Test
    fun detectsKnownPrefixesFromDefaultTable() {
        assertEquals(
            PhoneNumberStatus.Detected("09420000000", IspCode.MPT),
            detectIsp("0942 000 0000"),
        )
        assertEquals(
            PhoneNumberStatus.Detected("09770000000", IspCode.ATOM),
            detectIsp("+959770000000"),
        )
        assertEquals(
            PhoneNumberStatus.Detected("09950000000", IspCode.OOREDOO),
            detectIsp("09950000000"),
        )
        assertEquals(
            PhoneNumberStatus.Detected("09680000000", IspCode.MYTEL),
            detectIsp("09680000000"),
        )
    }

    @Test
    fun reportsEmptyIncompleteInvalidAndUnsupported() {
        assertEquals(PhoneNumberStatus.Empty, detectIsp("   "))
        assertEquals(PhoneNumberStatus.Incomplete("09"), detectIsp("09"))
        assertEquals(
            PhoneNumberStatus.Invalid("abc", InvalidPhoneReason.INVALID_CHARACTERS),
            detectIsp("abc"),
        )
        assertEquals(
            PhoneNumberStatus.Unsupported("09990000000"),
            detectIsp("09990000000"),
        )
    }

    @Test
    fun prefersLongestMatchFromCustomTable() {
        val prefixes = IspPrefixTable(
            listOf(
                IspPrefix("09", IspCode.MPT),
                IspPrefix("0977", IspCode.ATOM),
            ),
        )

        assertEquals(
            PhoneNumberStatus.Detected("09770000000", IspCode.ATOM),
            detectIsp("09770000000", prefixes),
        )
    }
}
