// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtDirection
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.domain.Snapshot
import org.junit.Assert.assertEquals
import org.junit.Test; import org.junit.runner.RunWith; import org.robolectric.RobolectricTestRunner; import org.robolectric.annotation.Config

/** Backup compatibility for the new payable/receivable distinction. */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [35], application = TestApp::class) class ReceivableBackupTest {
    @Test fun receivableDirectionSurvivesBackupRoundTrip() {
        val receivable = Debt(
            id = 42,
            name = "Loan to friend",
            creditor = "Friend",
            kind = DebtKind.PERSON,
            direction = DebtDirection.RECEIVABLE,
            color = 0xFF4488AA.toInt(),
            initialBalance = 125_000,
            startYm = 202611,
        )

        val restored = Backup.import(Backup.export(Snapshot(debts = listOf(receivable)))).snapshot.debts.single()

        assertEquals(DebtDirection.RECEIVABLE, restored.direction)
        assertEquals(receivable.id, restored.id)
        assertEquals(receivable.initialBalance, restored.initialBalance)
    }

    @Test fun olderBackupsDefaultExistingDebtsToPayable() {
        val payable = Debt(
            id = 7,
            name = "Car loan",
            kind = DebtKind.FINANCING,
            color = 0,
            initialBalance = 900_000,
            startYm = 202611,
        )
        val legacyJson = Backup.export(Snapshot(debts = listOf(payable)))
            .replace(Regex(",\\s*\"direction\": \"PAYABLE\""), "")

        val restored = Backup.import(legacyJson).snapshot.debts.single()

        assertEquals(DebtDirection.PAYABLE, restored.direction)
        assertEquals(payable.initialBalance, restored.initialBalance)
    }
}
