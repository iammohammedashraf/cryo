// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Snapshot
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The trash keeps deleted records as backup JSON, so a partial snapshot must survive a round trip. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class TrashTest {
    @Test fun partialSnapshotRoundTrips() {
        val txs = listOf(
            Tx(id = 7, type = TxType.EXPENSE, amount = 1250, date = LocalDate.of(2026, 3, 4), description = "Lunch", accountId = 99),
            Tx(id = 8, type = TxType.INCOME, amount = 500000, date = LocalDate.of(2026, 3, 5), description = "Pay", accountId = 99),
        )
        val back = Backup.import(Backup.export(Snapshot(txs = txs))).snapshot.txs
        assertEquals(txs.map { it.id }, back.map { it.id })
        assertEquals(txs.map { it.amount }, back.map { it.amount })
        assertEquals(txs.map { it.description }, back.map { it.description })
        assertEquals(listOf<Long?>(99, 99), back.map { it.accountId })
    }
}
