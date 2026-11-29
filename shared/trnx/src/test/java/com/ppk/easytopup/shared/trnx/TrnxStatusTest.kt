package com.ppk.easytopup.shared.trnx

import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrnxStatusTest {
    @Test
    fun statusNames_matchCodingTestLabels() {
        assertEquals("Success", TrnxStatus.Success.name)
        assertEquals("Pending", TrnxStatus.Pending.name)
        assertEquals("Failed", TrnxStatus.Failed.name)
    }

    @Test
    fun coversExactlyThreeUiStatuses() {
        assertEquals(3, TrnxStatus.entries.size)
        assertTrue(TrnxStatus.entries.containsAll(listOf(TrnxStatus.Success, TrnxStatus.Pending, TrnxStatus.Failed)))
    }
}
