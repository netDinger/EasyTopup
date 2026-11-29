package com.ppk.easytopup.feature.topup.presentation.screens.review

import com.ppk.easytopup.feature.topup.domain.model.IspCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewUiStateTest {

    @Test
    fun flagsInsufficientBalanceWhenPriceExceedsWallet() {
        val state = sampleState(balanceMmk = 500L, displayAmountMmk = 1_000L)
        assertTrue(state.isBalanceLikelyInsufficient)
    }

    @Test
    fun doesNotFlagInsufficientBalanceWhenWalletCoversAmount() {
        val state = sampleState(balanceMmk = 5_000L, displayAmountMmk = 1_000L)
        assertFalse(state.isBalanceLikelyInsufficient)
    }

    @Test
    fun buildsTopupRequestFromSelection() {
        val request = sampleState(
            planId = "plan-1",
            customAmountMmk = null,
        ).toTopupRequest(idempotencyKey = "key-1")

        assertEquals("09793168992", request.phoneNumber)
        assertEquals(IspCode.ATOM, request.ispCode)
        assertEquals("plan-1", request.planId)
        assertEquals(null, request.customAmountMmk)
        assertEquals("key-1", request.idempotencyKey)
    }

    private fun sampleState(
        balanceMmk: Long? = 500_000L,
        displayAmountMmk: Long = 1_000L,
        planId: String? = "plan-1",
        customAmountMmk: Long? = null,
    ) = ReviewUiState(
        phoneNumber = "09793168992",
        ispCode = "ATOM",
        ispName = "ATOM",
        planId = planId,
        customAmountMmk = customAmountMmk,
        displayAmountMmk = displayAmountMmk,
        planName = "Airtime top-up",
        planDetails = null,
        balanceMmk = balanceMmk,
        validityDays = null,
    )
}
