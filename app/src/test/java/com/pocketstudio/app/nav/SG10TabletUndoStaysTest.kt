package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.synth.NotesView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 12, S-g10 (seat Ab, 8" tablet, Mode simple, Clavier): « Le bouton Annuler reste au même endroit. » Opening the
 * Notes view hid the thumb's bar on a tablet, so ↶ jumped to the top bar.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w600dp-h960dp")
class SG10TabletUndoStaysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        NotesView.shown = false
        h.finish()
    }

    private fun undoAt(view: String) = compose.onAllNodesWithTag("thumb_undo").fetchSemanticsNodes().let { nodes ->
        assertTrue("↶ is in the thumb's bar ($view)", nodes.size == 1)
        compose.onNodeWithTag("thumb_undo").getBoundsInRoot()
    }

    @Test
    fun undoStaysWhenTheNotesOpenOnATablet() {
        h.start(simple = true)
        compose.onNodeWithTag("tab_simple_Clavier").performClick()
        compose.waitForIdle()
        compose.runOnIdle { NotesView.shown = false }
        compose.waitForIdle()
        val keys = undoAt("Clavier")
        compose.runOnIdle { NotesView.shown = true }
        compose.waitForIdle()
        val notes = undoAt("Notes")
        assertEquals("↶ moved (left)", keys.left.value, notes.left.value, 0.5f)
        assertEquals("↶ moved (top)", keys.top.value, notes.top.value, 0.5f)
    }
}
