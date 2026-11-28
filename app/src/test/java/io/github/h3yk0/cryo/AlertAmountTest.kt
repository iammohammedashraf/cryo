// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.domain.AlertAmount
import org.junit.Assert.assertEquals
import org.junit.Test

class AlertAmountTest {
    @Test fun newExpenseAddsTheWholeSavedAmountWithItsFee() = assertEquals(10_500L, AlertAmount.added(10_500L, null))
    @Test fun editSubtractsWhatWasThereBefore() = assertEquals(2_500L, AlertAmount.added(12_500L, 10_000L))
    @Test fun editCanLowerTheAmount() = assertEquals(-1_000L, AlertAmount.added(9_000L, 10_000L))
    @Test fun installmentsUseTheFirstPartOfTheSavedAmountWithFee() {
        val first = AlertAmount.firstInstallment(30_100L, 3)
        assertEquals(10_034L, first)
    }
    @Test fun oneInstallmentIsTheWholeAmount() = assertEquals(5_000L, AlertAmount.firstInstallment(5_000L, 1))
}
