// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.ui.screens.ShortcutPrefs
import org.junit.Assert.assertEquals
import org.junit.Test

class ShortcutPrefsTest {
    private val ids = listOf("a", "b", "c")

    @Test fun movesDownAndUp() {
        assertEquals(listOf("b", "a", "c"), ShortcutPrefs.move(ids, 0, 1))
        assertEquals(listOf("a", "c", "b"), ShortcutPrefs.move(ids, 2, -1))
    }

    @Test fun neverMovesPastTheEnds() {
        assertEquals(ids, ShortcutPrefs.move(ids, 0, -1))
        assertEquals(ids, ShortcutPrefs.move(ids, 2, 1))
    }

    @Test fun shoppingIsNotInTheDefaults() {
        assertEquals(false, "shopping" in ShortcutPrefs.DEFAULT)
        assertEquals(true, "loans" in ShortcutPrefs.DEFAULT && "gam3ya" in ShortcutPrefs.DEFAULT)
    }
}
