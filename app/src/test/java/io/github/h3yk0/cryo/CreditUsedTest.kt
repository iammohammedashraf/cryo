// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.domain.CreditUsed
import org.junit.Assert.assertEquals
import org.junit.Test

class CreditUsedTest {
    @Test fun allCountsEverything() = assertEquals(355_00L, CreditUsed.compute(355_00, 118_33, false, 0))
    @Test fun billedOnlyIgnoresFuture() = assertEquals(118_33L, CreditUsed.compute(355_00, 118_33, true, 0))
    @Test fun adjustmentAddsOrSubtracts() {
        assertEquals(128_33L, CreditUsed.compute(355_00, 118_33, true, 10_00))
        assertEquals(345_00L, CreditUsed.compute(355_00, 118_33, false, -10_00))
    }
}
