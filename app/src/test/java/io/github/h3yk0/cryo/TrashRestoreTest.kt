// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Snapshot
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Trash must be wiped with the data, and restoring from it must never overwrite newer records. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class TrashRestoreTest {
    private lateinit var c: AppContainer

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking { c.repo.ensureSeeded() }
    }

    private suspend fun newTx(amount: Long): Tx {
        val acc = c.repo.saveAccount(Account(name = "Cash", initialBalance = 0, color = 0))
        val t = Tx(type = TxType.EXPENSE, amount = amount, date = LocalDate.of(2026, 10, 1), description = "Lunch", accountId = acc)
        return t.copy(id = c.repo.saveTx(t))
    }

    @Test fun eraseAllAlsoEmptiesTheTrash() = runBlocking {
        val t = newTx(1_000)
        c.repo.trashTxs(listOf(t))
        assertTrue(c.repo.trashOnce().isNotEmpty())
        c.repo.eraseAll()
        assertTrue(c.repo.trashOnce().isEmpty())
    }

    @Test fun replacingAllDataAlsoEmptiesTheTrash() = runBlocking {
        val t = newTx(1_000)
        c.repo.trashTxs(listOf(t))
        c.repo.replaceAll(Snapshot())
        assertTrue(c.repo.trashOnce().isEmpty())
    }

    @Test fun restoreRefusesToOverwriteANewerRecord() = runBlocking {
        val t = newTx(1_000)
        c.repo.trashTxs(listOf(t))
        val item = c.repo.trashOnce().first { it.ref == t.id.toString() }
        c.repo.saveTx(t.copy(amount = 999))
        assertFalse(c.repo.restoreTrash(item))
        assertEquals(999L, c.repo.txById(t.id)!!.amount)
        assertTrue(c.repo.trashOnce().any { it.id == item.id })
    }

    @Test fun restoreWorksWhenTheRecordIsGone() = runBlocking {
        val t = newTx(1_000)
        c.repo.trashTxs(listOf(t))
        val item = c.repo.trashOnce().first { it.ref == t.id.toString() }
        c.repo.deleteTx(t)
        assertNull(c.repo.txById(t.id))
        assertTrue(c.repo.restoreTrash(item))
        assertEquals(1_000L, c.repo.txById(t.id)!!.amount)
        assertTrue(c.repo.trashOnce().none { it.id == item.id })
        assertNotNull(c.repo.txById(t.id))
    }
}
