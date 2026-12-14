package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SEA-47 (lot BARRE-4, first written for the unmerged lot F29): « Quand j'annule deux fois de suite, mon deuxième appui annule encore : « Rétablir » ne prend pas
 * la place d'« Annuler ». » After the first ↶, ↷ appears (the Mode simple, or a narrow Pro bar where ↷ has nowhere
 * else); ↶ must stay where the thumb is, and ↷ must not land under it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class Barre4UndoPlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private fun undoStaysPut(width: Int, before: TopBarUi, after: TopBarUi) {
        val ui = mutableStateOf(before)
        compose.setContent {
            PocketStudioTheme { Box(Modifier.width(width.dp)) { TopBar(ui.value, TopBarActions()) } }
        }
        compose.onNodeWithTag("top_redo").assertDoesNotExist()
        val undoBefore = compose.onNodeWithTag("top_undo").getBoundsInRoot()
        ui.value = after
        compose.waitForIdle()
        val undoAfter = compose.onNodeWithTag("top_undo").getBoundsInRoot()
        val redo = compose.onNodeWithTag("top_redo").getBoundsInRoot()
        assertEquals("↶ moved when ↷ appeared", undoBefore.left, undoAfter.left)
        assertNotEquals("↷ took ↶'s place", undoBefore.left, redo.left)
    }

    @Test
    fun simpleModeUndoKeepsItsPlaceWhenRedoAppears() {
        fun ui(undone: Boolean) = TopBarUi(projectName = "Mon projet", playing = false, canUndo = true, canRedo = undone, redo = undone, mode = true)
        undoStaysPut(470, ui(false), ui(true))
    }

    @Test
    fun narrowProUndoKeepsItsPlaceWhenRedoComesFirst() {
        fun ui(undone: Boolean) = TopBarUi(projectName = "Mon projet", playing = false, canUndo = true, canRedo = undone, mode = false, redoFirst = undone)
        undoStaysPut(360, ui(false), ui(true))
    }

    /** Fresh review: « ▶ le morceau » used to go up to the name's line on the first ↶ (one width band), moving ↶. */
    private fun sweepWithSong(mode: Boolean) {
        val width = mutableStateOf(300)
        val undone = mutableStateOf(false)
        compose.setContent {
            val ui = TopBarUi(
                projectName = "Mon projet", playing = false, canUndo = true, canRedo = undone.value, redo = undone.value,
                mode = mode, redoFirst = undone.value, songButton = true,
            )
            PocketStudioTheme { Box(Modifier.width(width.value.dp)) { TopBar(ui, TopBarActions()) } }
        }
        val moved = mutableListOf<Int>()
        for (w in 300..480 step 4) {
            width.value = w
            undone.value = false
            compose.waitForIdle()
            val before = compose.onNodeWithTag("top_undo").getBoundsInRoot().left
            undone.value = true
            compose.waitForIdle()
            if (compose.onNodeWithTag("top_undo").getBoundsInRoot().left != before) moved += w
        }
        assertEquals("↶ moved on the first undo at these widths (dp)", emptyList<Int>(), moved)
    }

    @Test
    fun proUndoStaysPutWithTheSongButton() = sweepWithSong(mode = false)

    @Test
    fun simpleUndoStaysPutWithTheSongButton() = sweepWithSong(mode = true)

    @Test
    fun wideProKeepsUndoThenRedo() {
        val ui = TopBarUi(projectName = "Mon projet", playing = false, canUndo = true, canRedo = true, mode = false, redoFirst = true)
        compose.setContent { PocketStudioTheme { Box(Modifier.width(470.dp)) { TopBar(ui, TopBarActions()) } } }
        val undo = compose.onNodeWithTag("top_undo").getBoundsInRoot()
        val redo = compose.onNodeWithTag("top_redo").getBoundsInRoot()
        assert(undo.left < redo.left) { "wide Pro bar: ↶ then ↷, as before" }
    }
}
