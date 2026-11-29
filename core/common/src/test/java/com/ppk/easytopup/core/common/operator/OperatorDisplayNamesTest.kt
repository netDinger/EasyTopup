package com.ppk.easytopup.core.common.operator

import org.junit.Assert.assertEquals
import org.junit.Test

class OperatorDisplayNamesTest {

    @Test
    fun mapsKnownCodesIncludingU9() {
        assertEquals("MPT", OperatorDisplayNames.forCode("MPT"))
        assertEquals("ATOM", OperatorDisplayNames.forCode("atom"))
        assertEquals("U9", OperatorDisplayNames.forCode("OOREDOO"))
        assertEquals("Mytel", OperatorDisplayNames.forCode("MYTEL"))
    }
}
