package com.ppk.easytopup.feature.topup.domain.phone

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneInputFormattingTest {

    @Test
    fun suffixForDisplayStripsLocalPrefix() {
        assertEquals("", PhoneInputFormatting.suffixForDisplay(""))
        assertEquals("", PhoneInputFormatting.suffixForDisplay("09"))
        assertEquals("793168992", PhoneInputFormatting.suffixForDisplay("09793168992"))
        assertEquals("793168992", PhoneInputFormatting.suffixForDisplay("+959793168992"))
    }

    @Test
    fun fullNumberFromSuffixPrependsPrefixAndCapsLength() {
        assertEquals("", PhoneInputFormatting.fullNumberFromSuffix(""))
        assertEquals("", PhoneInputFormatting.fullNumberFromSuffix("abc"))
        assertEquals("09793168992", PhoneInputFormatting.fullNumberFromSuffix("793168992"))
        assertEquals("09793168992", PhoneInputFormatting.fullNumberFromSuffix("7-931-68992"))
        assertEquals(
            "09793168999",
            PhoneInputFormatting.fullNumberFromSuffix("793168999999"),
        )
    }
}
