// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.db.CryoDatabase
import io.github.h3yk0.cryo.domain.Gam3ya
import io.github.h3yk0.cryo.domain.Snapshot
import java.io.File
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A gam3ya is two bills: they are saved together or not at all, and they share one id (group column). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class Gam3yaAtomicTest {
    private val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Test fun billsShareOneGroupId() {
        val (pay, get) = Gam3ya.bills("Circle", 100_000, 10, 4, 202611, 5, 0, "g-1")
        assertEquals("g-1", pay.gam3yaGroup)
        assertEquals("g-1", get.gam3yaGroup)
        val plain = Gam3ya.bills("Circle", 100_000, 10, 4, 202611, 5)
        assertNull(plain[0].gam3yaGroup)
    }

    @Test fun bothBillsAreSaved() = runBlocking {
        val c = AppContainer(ctx)
        c.repo.ensureSeeded()
        val before = c.repo.loadOnce().bills.size
        val ids = c.repo.saveBills(Gam3ya.bills("Circle", 100_000, 10, 4, 202611, 5, 0, "g-ok"))
        assertEquals(2, ids.size)
        val saved = c.repo.loadOnce().bills.filter { it.gam3yaGroup == "g-ok" }
        assertEquals(2, saved.size)
        assertEquals(before + 2, c.repo.loadOnce().bills.size)
    }

    @Test fun failureInTheMiddleSavesNothing() = runBlocking {
        val c = AppContainer(ctx)
        c.repo.ensureSeeded()
        val before = c.repo.loadOnce().bills.size
        val failed = runCatching { c.repo.saveBills(Gam3ya.bills("Circle", 100_000, 10, 4, 202611, 5, 0, "g-bad"), failAt = 1) }
        assertTrue(failed.isFailure)
        val after = c.repo.loadOnce().bills
        assertEquals(before, after.size)
        assertTrue(after.none { it.gam3yaGroup == "g-bad" })
    }

    @Test fun groupSurvivesBackup() {
        val bills = Gam3ya.bills("Circle", 100_000, 10, 4, 202611, 5, 0, "g-backup").mapIndexed { i, b -> b.copy(id = i + 1L) }
        val back = Backup.import(Backup.export(Snapshot(bills = bills))).snapshot.bills
        assertEquals(listOf("g-backup", "g-backup"), back.map { it.gam3yaGroup })
    }

    @Test fun oldBackupBillsHaveNoGroup() {
        val bills = Gam3ya.bills("Circle", 100_000, 10, 4, 202611, 5).mapIndexed { i, b -> b.copy(id = i + 1L) }
        val json = Backup.export(Snapshot(bills = bills))
        assertTrue(!json.contains("gam3yaGroup"))
        assertTrue(Backup.import(json).snapshot.bills.all { it.gam3yaGroup == null })
    }

    /** An existing database (schema 6, with a bill) opens on the current version, keeps the bill, and the new column works. */
    @Test fun oldDatabaseGetsTheGroupColumn() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        val schema = JSONObject(File("schemas/io.github.h3yk0.cryo.data.db.CryoDatabase/6.json").readText()).getJSONObject("database")
        file.parentFile?.mkdirs()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        val entities = schema.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val e = entities.getJSONObject(i)
            val table = e.getString("tableName")
            db.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", table))
            val idx = e.optJSONArray("indices") ?: continue
            for (j in 0 until idx.length()) db.execSQL(idx.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
        }
        val setup = schema.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
        db.insert(
            "bills", null,
            ContentValues().apply {
                put("name", "Gym"); put("amount", 12_000); put("dueDay", 10); put("kind", "EXPENSE")
                put("remind", 1); put("remindDaysBefore", 1); put("active", 1); put("startYm", 202601); put("createdAt", 0)
                put("every", 1); put("installments", 1); put("cashAmount", 0); put("endYm", 0)
            },
        )
        db.version = 6
        db.close()

        val room = CryoDatabase.build(ctx)
        val bill = room.dao().billsOnce().single()
        assertEquals("Gym", bill.name)
        assertNull(bill.gam3yaGroup)
        val id = room.dao().putBill(bill.copy(id = 0, name = "Circle", gam3yaGroup = "g-9"))
        assertNotNull(room.dao().billsOnce().firstOrNull { it.id == id && it.gam3yaGroup == "g-9" })
        room.close()
    }
}
