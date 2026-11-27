// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.Gam3ya
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Gam3yaTest {
    @Test fun addMonthsCrossesYears() {
        assertEquals(202702, Gam3ya.addMonths(202611, 3))
        assertEquals(202612, Gam3ya.addMonths(202612, 0))
        assertEquals(202701, Gam3ya.addMonths(202612, 1))
    }

    @Test fun twoBillsPayMonthlyAndReceiveOnTurn() {
        val (pay, get) = Gam3ya.bills("Circle", monthly = 100_000, months = 10, turn = 4, startYm = 202611, dueDay = 5)
        assertEquals(CategoryKind.EXPENSE, pay.kind)
        assertEquals(100_000L, pay.amount)
        assertEquals(202611, pay.startYm)
        assertEquals(202708, pay.endYm)
        assertEquals(CategoryKind.INCOME, get.kind)
        assertEquals(1_000_000L, get.amount)
        assertEquals(202702, get.startYm)
        assertEquals(202702, get.endYm)
    }

    @Test fun validationRejectsBadInput() {
        assertTrue(Gam3ya.valid(100, 10, 10))
        assertFalse(Gam3ya.valid(0, 10, 1))
        assertFalse(Gam3ya.valid(100, 1, 1))
        assertFalse(Gam3ya.valid(100, 10, 11))
        assertFalse(Gam3ya.valid(100, 10, 0))
    }
}
