package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone live: red proofs on « Copier une autre case » touched a little long, and on a turned phone while a cell records. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveCopieTest {
    @get:Rule
    val compose = createComposeRule()

    private val drums = DrumPattern().toggle(0, 0)
    private val project = Project(scenes = listOf(Scene("A", drums), Scene("B")), scene = 0, drums = drums)

    private fun copies(touch: androidx.compose.ui.test.TouchInjectionScope.() -> Unit): Int {
        var copied = 0
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(project), LiveActions(copyCell = { _, _, _, _ -> copied++; true })) } }
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_1").performClick()
        compose.onNodeWithTag("live_cell_copy").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_0").performTouchInput(touch)
        compose.waitForIdle()
        return copied
    }

    /** Witness: a short touch on the cell to copy copies it. */
    @Test
    fun aShortTouchCopies() = assertEquals(1, copies { click() })

    /** A touch held a little long copies it too. */
    @Test
    fun aLongTouchCopiesToo() = assertEquals(1, copies { longClick() })

    private fun turned(turn: Boolean) {
        var ui by mutableStateOf(LiveScreenUi(project))
        val restorer = StateRestorationTester(compose)
        restorer.setContent { PocketStudioTheme { LiveScreen(ui, LiveActions()) } }
        ui = LiveScreenUi(project, cellRecording = CellRecording(SongPart.DRUMS, 1))
        compose.waitForIdle()
        compose.onNodeWithTag("live_notes").assertExists()
        compose.onNodeWithTag("live_tab_Effets").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("live_notes").assertDoesNotExist()
        if (turn) restorer.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        compose.onNodeWithTag("live_notes").assertDoesNotExist()
    }

    /** Witness: « Effets » chosen while a cell records stays. */
    @Test
    fun theTabChosenWhileACellRecordsStays() = turned(turn = false)

    /** The phone turned: it stays there too. */
    @Test
    fun theTabChosenStaysWhenThePhoneTurns() = turned(turn = true)
}
