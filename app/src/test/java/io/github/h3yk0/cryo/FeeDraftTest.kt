// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.ui.tx.TxDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class FeeDraftTest {
    @Test fun feeDefaultsToZero() {
        assertEquals(0L, TxDraft(type = TxType.EXPENSE, amount = 5000).fee)
    }
}
