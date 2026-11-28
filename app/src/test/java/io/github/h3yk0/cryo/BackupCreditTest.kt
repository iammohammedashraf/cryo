// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.domain.CreditSettings
import io.github.h3yk0.cryo.domain.CreditUsed
import io.github.h3yk0.cryo.domain.Snapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The "credit used" choices must survive a backup and restore, and old backups must still open. */
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
@org.robolectric.annotation.Config(sdk = [35], application = TestApp::class)
class BackupCreditTest {
    @After fun reset() {
        CreditUsed.current = { null }
        CreditUsed.applier = {}
    }

    @Test fun settingsRoundTrip() {
        val json = Backup.export(Snapshot(), credit = CreditSettings(true, mapOf(1L to 2_500L, 7L to -1_000L)))
        val back = Backup.import(json).creditUsed
        assertEquals(CreditSettings(true, mapOf(1L to 2_500L, 7L to -1_000L)), back)
    }

    @Test fun backupWithoutSettingsHasNone() {
        val json = Backup.export(Snapshot(), credit = null)
        assertNull(Backup.import(json).creditUsed)
    }

    @Test fun defaultsComeFromTheCurrentHook() {
        CreditUsed.current = { CreditSettings(true, mapOf(3L to 500L)) }
        assertEquals(CreditSettings(true, mapOf(3L to 500L)), Backup.import(Backup.export(Snapshot())).creditUsed)
    }

    @Test fun restoreAppliesOnlyWhenTheBackupHasSettings() {
        var applied: CreditSettings? = null
        CreditUsed.applier = { applied = it }
        CreditUsed.restore(null)
        assertNull(applied)
        CreditUsed.restore(CreditSettings(false, mapOf(2L to 100L)))
        assertEquals(CreditSettings(false, mapOf(2L to 100L)), applied)
    }
}
