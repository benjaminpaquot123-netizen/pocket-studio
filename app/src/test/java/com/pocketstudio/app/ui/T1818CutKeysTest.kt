package com.pocketstudio.app.ui

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.remix.CutHand
import com.pocketstudio.app.remix.CutModel
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** T18-18: on the cut's page, Ctrl+Z and Ctrl+Y of a physical keyboard do what the bars' ↶ and ↷ do (they undid the song). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land-hdpi")
class T1818CutKeysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        CutHand.open = null
        CutHand.song = null
        h.finish()
    }

    private val ctrl = KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON

    private fun press(code: Int) {
        compose.runOnUiThread {
            listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP).forEach { action ->
                KeyShortcuts.dispatch(KeyEvent(0L, 0L, action, code, 0, ctrl)) { compose.activity.window.superDispatchKeyEvent(it) }
            }
        }
        compose.waitForIdle()
    }

    private fun cut(): CutModel {
        var opened: CutModel? = null
        val model = CutModel("song", 48_000L * 20, 120.0, 0.0, SongCuts("song"), { CutHand.saving(opened, it) {} }, mode = AutoCut.Phrases)
        opened = model
        compose.runOnUiThread { CutHand.open = CutHand.Open(model, model::undo, model::redo) }
        return model
    }

    @Test
    fun ctrlZInTheCutUndoesTheCutNotTheSong() {
        h.start()
        h.vm.renameTrack(h.trackId("Lead"), "Mienne")
        compose.waitForIdle()
        val song = h.vm.project.value
        // As the Remix page tells them apart (rememberCutHandSong).
        CutHand.song = h.vm.session.let { s ->
            CutHand.Song({ s.undoTop }, { s.undoDepth }, { s.canRedo.value }, { true }, h.vm::undo, h.vm::redo, {}, { 0 })
        }
        val model = cut()
        val before = model.cuts
        compose.runOnUiThread { model.cutHere(48_000L * 5) }
        compose.waitForIdle()
        val after = model.cuts
        assertNotEquals("a cut is made", before, after)
        press(KeyEvent.KEYCODE_Z)
        assertEquals("the song moved instead of the cut", song, h.vm.project.value)
        assertEquals("the cut is still there", before, model.cuts)
        press(KeyEvent.KEYCODE_Y)
        assertEquals("the cut does not come back", after, model.cuts)
        assertEquals(song, h.vm.project.value)
    }

    /** Without a cut open, the song's as before. */
    @Test
    fun ctrlZElsewhereStillUndoesTheSong() {
        h.start()
        val lead = h.trackId("Lead")
        h.vm.renameTrack(lead, "Mienne")
        compose.waitForIdle()
        press(KeyEvent.KEYCODE_Z)
        assertEquals("Lead", h.vm.project.value.instrumentTracks.first { it.id == lead }.name)
        press(KeyEvent.KEYCODE_Y)
        assertEquals("Mienne", h.vm.project.value.instrumentTracks.first { it.id == lead }.name)
    }
}
