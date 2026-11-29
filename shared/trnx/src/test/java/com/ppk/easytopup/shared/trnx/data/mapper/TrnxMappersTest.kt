package com.ppk.easytopup.shared.trnx.data.mapper

import com.ppk.easytopup.shared.trnx.data.local.entity.TrnxHistoryEntity
import com.ppk.easytopup.shared.trnx.domain.model.PlanKind
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class TrnxMappersTest {

    @Test
    fun statusAndPlanKindRoundTripThroughStorageStrings() {
        assertEquals(TrnxStatus.Success, "SUCCESS".toTrnxStatus())
        assertEquals(TrnxStatus.Pending, "pending".toTrnxStatus())
        assertEquals(TrnxStatus.Failed, "FAILED".toTrnxStatus())
        assertEquals(TrnxStatus.Success, "weird".toTrnxStatus())

        assertEquals("SUCCESS", TrnxStatus.Success.toStorage())
        assertEquals("PENDING", TrnxStatus.Pending.toStorage())
        assertEquals("FAILED", TrnxStatus.Failed.toStorage())

        assertEquals(PlanKind.Denomination, "DENOMINATION".toPlanKind())
        assertEquals(PlanKind.DataPackage, "DATA_PACKAGE".toPlanKind())
        assertEquals(PlanKind.CustomAmount, "CUSTOM_AMOUNT".toPlanKind())
        assertEquals("DENOMINATION", PlanKind.Denomination.toStorage())
    }

    @Test
    fun entityDomainRoundTripLowercasesId() {
        val domain = Trnx(
            id = "AbC-123",
            userId = "user-1",
            phoneNumber = "09420000000",
            ispCode = "MPT",
            ispName = "MPT",
            planName = "1,000 MMK",
            planKind = PlanKind.Denomination,
            amountMmk = 1_000,
            status = TrnxStatus.Pending,
            validityDays = null,
            createdAtMillis = 1_700_000_000_000L,
        )

        val entity = domain.toEntity()
        assertEquals(
            TrnxHistoryEntity(
                id = "abc-123",
                userId = "user-1",
                phoneNumber = "09420000000",
                ispCode = "MPT",
                ispName = "MPT",
                planName = "1,000 MMK",
                planKind = "DENOMINATION",
                amountMmk = 1_000,
                status = "PENDING",
                validityDays = null,
                createdAtMillis = 1_700_000_000_000L,
            ),
            entity,
        )
        assertEquals(domain.copy(id = "abc-123"), entity.toDomain())
    }
}
