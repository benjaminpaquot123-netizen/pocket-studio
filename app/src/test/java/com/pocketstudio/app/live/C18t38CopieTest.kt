package com.pocketstudio.app.live

import androidx.compose.ui.test.click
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

/** C18-live-46: « Copier une autre case » touched a little long. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t38CopieTest {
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

    /** C18-live-41: a cell the app refuses, then another one right away: the second is taken and the copy is over. */
    @Test
    fun aRefusedCellThenAnotherOne() {
        val asked = ArrayList<Int>()
        val full = project.copy(scenes = listOf(Scene("A", drums), Scene("B", drums), Scene("C")))
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(full), LiveActions(copyCell = { _, from, _, _ -> asked += from; from == 1 })) } }
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_2").performClick()
        compose.onNodeWithTag("live_cell_copy").performClick()
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_0").performClick()
        compose.onNodeWithTag("live_cell_copy_bar").assertExists()
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_1").performClick()
        compose.waitForIdle()
        assertEquals(listOf(0, 1), asked)
        compose.onNodeWithTag("live_cell_copy_bar").assertDoesNotExist()
    }
}
