package com.ppk.easytopup.feature.topup.domain.amount

import com.ppk.easytopup.feature.topup.domain.model.CustomAmountRule
import org.junit.Assert.assertEquals
import org.junit.Test

class CustomAmountValidatorTest {

    private val rule = CustomAmountRule(minMmk = 1_000, maxMmk = 50_000, stepMmk = 1_000)

    @Test
    fun acceptsAmountsInsideRangeOnStep() {
        assertEquals(CustomAmountValidation.Valid(1_000), CustomAmountValidator.validate("1000", rule))
        assertEquals(CustomAmountValidation.Valid(2_000), CustomAmountValidator.validate("2,000", rule))
        assertEquals(CustomAmountValidation.Valid(50_000), CustomAmountValidator.validate("50000", rule))
    }

    @Test
    fun rejectsEmptyNonNumericOutOfRangeAndOffStep() {
        assertEquals(CustomAmountValidation.Empty, CustomAmountValidator.validate(" ", rule))
        assertEquals(CustomAmountValidation.NotANumber, CustomAmountValidator.validate("12a", rule))
        assertEquals(CustomAmountValidation.NotANumber, CustomAmountValidator.validate("-500", rule))
        assertEquals(CustomAmountValidation.BelowMinimum(1_000), CustomAmountValidator.validate("900", rule))
        assertEquals(CustomAmountValidation.AboveMaximum(50_000), CustomAmountValidator.validate("51000", rule))
        assertEquals(CustomAmountValidation.InvalidStep(1_000), CustomAmountValidator.validate("1500", rule))
        assertEquals(CustomAmountValidation.InvalidStep(1_000), CustomAmountValidator.validate("2300", rule))
    }

    @Test
    fun sanitizeKeepsDigitsOnlyAndCapsLength() {
        assertEquals("1500", CustomAmountValidator.sanitize("1,5 00 Ks"))
        assertEquals("123456789", CustomAmountValidator.sanitize("12345678901234"))
    }
}
