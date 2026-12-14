package com.pocketstudio.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-1, DIALOG-79 (rest): « le bandeau de confirmation disparaît vite (au plus ~2,5 s) ». Its place (over the
 * top bar, never on another line) is kept by C09ShellTest#theDoneLineLiesOverTheTopBarNotThePage; here, its time.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class Barre1DoneBarQuickTest {
    @get:Rule
    val compose = createComposeRule()

    private var text by mutableStateOf<String?>("Fait : Kit Techno")

    private fun show(overTopBar: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PocketStudioTheme { DoneBar(text, undo = { text = null }, dismiss = { text = null }, overTopBar = overTopBar) }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag("done_bar").assertExists()
    }

    @Test
    fun theDoneLineStaysLongEnoughToRead() {
        show(overTopBar = true)
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithTag("done_bar").assertExists()
    }

    @Test
    fun theDoneLineGoesWithinTwoAndAHalfSeconds() {
        show(overTopBar = true)
        compose.mainClock.advanceTimeBy(2600)
        compose.onNodeWithTag("done_bar").assertDoesNotExist()
    }

    @Test
    fun theDoneLineOverThePageGoesAsQuickly() {
        show(overTopBar = false)
        compose.mainClock.advanceTimeBy(2600)
        compose.onNodeWithTag("done_bar").assertDoesNotExist()
    }
}
