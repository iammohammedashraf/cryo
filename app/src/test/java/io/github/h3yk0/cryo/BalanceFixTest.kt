// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.domain.BalanceFix
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceFixTest {
    @Test fun lowersOpeningBalanceWhenAccountHoldsLess() {
        assertEquals(500L, BalanceFix.newInitialBalance(initial = 1000, current = 5000, target = 4500))
    }

    @Test fun raisesOpeningBalanceWhenAccountHoldsMore() {
        assertEquals(1700L, BalanceFix.newInitialBalance(initial = 1000, current = 5000, target = 5700))
    }

    @Test fun sameBalanceChangesNothing() {
        assertEquals(1000L, BalanceFix.newInitialBalance(initial = 1000, current = 5000, target = 5000))
    }
}
