// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.h3yk0.cryo.ui.components.AccountChips
import io.github.h3yk0.cryo.ui.screens.LocalAddAccount
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Every account chip list has an "Add account" button, even when there are no accounts yet. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class AddAccountButtonTest {
    @get:Rule val rule = createComposeRule()

    @Test fun chipListShowsAddAccountAndOpensTheEditor() {
        var opened = 0
        rule.setContent {
            CompositionLocalProvider(LocalAddAccount provides { opened++ }) {
                AccountChips(emptyList(), null, {})
            }
        }
        rule.onNodeWithText("Add account").performClick()
        assertEquals(1, opened)
    }
}
