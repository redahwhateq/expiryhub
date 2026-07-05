package com.expiryhub.app.domain

import com.expiryhub.app.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ExpiryItemTest {
    private val today = LocalDate.of(2026, 7, 5)
    private fun item(day: LocalDate) = ExpiryItem("id","Milk",Category.FOOD,expiryEpochDay=day.toEpochDay(),createdAt=0,updatedAt=0)

    @Test fun `past date is expired`() = assertEquals(ItemStatus.EXPIRED, item(today.minusDays(1)).status(today))
    @Test fun `today and next 30 days are expiring soon`() {
        assertEquals(ItemStatus.EXPIRING_SOON, item(today).status(today))
        assertEquals(ItemStatus.EXPIRING_SOON, item(today.plusDays(30)).status(today))
    }
    @Test fun `beyond 30 days is active`() = assertEquals(ItemStatus.ACTIVE, item(today.plusDays(31)).status(today))
    @Test fun `timed item becomes expired after its time`() {
        val timed = item(today).copy(expiryMinuteOfDay = 12 * 60)
        assertEquals(ItemStatus.EXPIRED, timed.status(today, now = LocalDateTime.of(today, java.time.LocalTime.of(12, 1))))
        assertEquals(ItemStatus.EXPIRING_SOON, timed.status(today, now = LocalDateTime.of(today, java.time.LocalTime.of(11, 59))))
    }
}
