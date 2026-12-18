package com.pocketstudio.app.c10

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.ui.ScaledDropdownMenu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Lot C10 (SONS-87): with a drop-down menu open (the step sheet's « Coup %d »), Back closes the menu first; the
 * screen under it (its own Back: leave) stays.
 */
@RunWith(RobolectricTestRunner::class)
class DropdownBackFirstTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun backClosesTheOpenMenuAndTheScreenStays() {
        var open by mutableStateOf(true)
        var left = 0
        compose.setContent {
            BackHandler { left++ }
            ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                DropdownMenuItem(text = { Text("Coup 1") }, onClick = {})
            }
        }
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertFalse("Back closes the menu", open)
        assertEquals("the screen under the menu stays", 0, left)
        // Menu closed: the next Back is the screen's own.
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals(1, left)
    }
}
