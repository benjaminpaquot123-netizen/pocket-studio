package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-5 (from F27-B), CMA-43 (tour, Mode simple, « Clavier »: ↶ Annuler moved the screen and the grid).
 * « Quand j'annule, l'écran ne bouge pas et la grille reste où elle était »: in the Mode simple's Clavier, on the keys
 * and on the notes' grid, once the page has been slid down, ↶ puts the edit back and leaves every piece where it stood.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Barre5UndoKeepsPlaceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun tearDown() {
        h.finish()
    }

    private fun places(): Map<String, Float> =
        run {
            val out = HashMap<String, Float>()
            fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
                val t = n.config.getOrNull(SemanticsProperties.TestTag)
                if (t != null && !t.startsWith("top_") && !t.startsWith("thumb_")) out.putIfAbsent(t, n.boundsInRoot.top)
                n.children.forEach { walk(it) }
            }
            walk(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
            out
        }

    private fun undoKeepsPlace(notes: Boolean, noteEdit: Boolean = false) {
        h.start(simple = true)
        compose.onNodeWithTag("tab_simple_Clavier").performClick()
        compose.waitForIdle()
        if (notes) {
            val n = compose.onAllNodesWithTag("mode_notes", useUnmergedTree = true).fetchSemanticsNodes()
            assertTrue("notes grid offered", n.isNotEmpty())
            compose.onNodeWithTag("mode_notes", useUnmergedTree = true).performClick()
            compose.waitForIdle()
        }
        val top = places()
        compose.onRoot().performTouchInput { swipeUp(startY = centerY + 200f, endY = centerY - 200f) }
        compose.mainClock.advanceTimeBy(1500)
        compose.waitForIdle()
        val slid = places()
        assertTrue("the page slid down first: $top\n$slid", top.any { (t, y) -> slid[t] != null && slid[t]!! < y - 20f })
        val before = h.vm.project.value.tempoBpm
        val song = h.vm.project.value
        if (noteEdit) h.vm.addNote(com.pocketstudio.model.Note(start = 0, length = 96, pitch = 61)) else h.vm.setTempo(before + 7)
        assertTrue("an edit to undo", h.vm.project.value != song)
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        val placed = places()
        val undo = listOf("top_undo", "thumb_undo").firstOrNull { compose.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty() }
        assertTrue("undo offered", undo != null)
        compose.onNodeWithTag(undo!!).performClick()
        compose.mainClock.advanceTimeBy(1500)
        compose.waitForIdle()
        assertEquals(before, h.vm.project.value.tempoBpm, 0.01)
        assertEquals("undone", song.tracks, h.vm.project.value.tracks)
        val after = places()
        val moved = placed.filter { (t, y) -> after[t] != null && kotlin.math.abs(after[t]!! - y) > 2f }
            .map { (t, y) -> "$t $y -> ${after[t]}" }
        assertTrue("moved on undo (notes=$notes): $moved\nbefore=$placed", moved.isEmpty())
    }

    @Test fun undoOnTheKeysKeepsThePage() = undoKeepsPlace(notes = false)

    @Test fun undoOnTheGridKeepsTheGrid() = undoKeepsPlace(notes = true)

    @Test fun undoOfANoteOnTheGridKeepsTheGrid() = undoKeepsPlace(notes = true, noteEdit = true)

    @Test fun undoOfANoteOnTheKeysKeepsThePage() = undoKeepsPlace(notes = false, noteEdit = true)
}
