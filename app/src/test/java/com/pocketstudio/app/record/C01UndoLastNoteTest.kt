package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C01, SONS-56: « Pendant une prise, je peux annuler ce que je viens de jouer. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class C01UndoLastNoteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun at(pos: Double) {
        h.vm.recordPositionForTest = pos
        h.vm.playedClockForTest = pos
    }

    private fun play(pitch: Int, from: Double) {
        at(from)
        h.vm.synthNoteOn(pitch, 0.8f)
        at(from + 1.0)
        h.vm.synthNoteOff(pitch)
        compose.waitForIdle()
    }

    @Test
    fun theLastNotePlayedComesOffDuringTheTake() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.playingForTest = true
        at(0.5)
        tap("record_start")
        assertEquals(TakePhase.RECORDING, h.vm.noteTake.value?.phase)
        compose.onNodeWithTag("record_undo_last").assertIsNotEnabled()
        play(60, 1.0)
        play(64, 3.0)
        assertEquals(2, h.vm.noteTake.value?.notes)
        tap("record_undo_last")
        assertEquals("the last note comes off", 1, h.vm.noteTake.value?.notes)
        val mine = h.vm.project.value.tracks.first { it.name == com.pocketstudio.model.SimpleMelody.NAME }
        assertEquals(listOf(60), mine.notes.notes.map { it.pitch })
        // Still recording: what is played next is kept.
        assertEquals(TakePhase.RECORDING, h.vm.noteTake.value?.phase)
        compose.onNodeWithTag("record_undo_last").assertIsEnabled()
        tap("record_undo_last")
        compose.onNodeWithTag("record_undo_last").assertIsNotEnabled()
        play(67, 5.0)
        tap("record_stop")
        assertEquals(1, h.vm.noteTake.value?.notes)
        val after = h.vm.project.value.tracks.first { it.name == com.pocketstudio.model.SimpleMelody.NAME }
        assertEquals(listOf(67), after.notes.notes.map { it.pitch })
    }

    @Test
    fun aPadHitComesOffAndAStrengthPlayedAgainGoesBack() {
        h.start()
        h.vm.playingForTest = true
        at(0.0)
        h.vm.recordTake(TakeSource.PADS)
        compose.waitForIdle()
        val before = h.vm.project.value.drums.lanes[3].hits
        h.vm.hitPad(3)
        assertEquals(before.size + 1, h.vm.project.value.drums.lanes[3].hits.size)
        h.vm.undoLastTakeGesture()
        assertEquals(before, h.vm.project.value.drums.lanes[3].hits)
        assertEquals(0, h.vm.noteTake.value?.hits)
        // A hit already there, played again (its strength changed): its strength comes back.
        val lane = h.vm.project.value.drums.lanes.indexOfFirst { it.hits.containsKey(0) }
        if (lane >= 0) {
            val old = h.vm.project.value.drums.lanes[lane].hits
            h.vm.hitPad(lane)
            h.vm.undoLastTakeGesture()
            assertEquals(old, h.vm.project.value.drums.lanes[lane].hits)
        }
        h.vm.recordTake(TakeSource.PADS)
        assertNull("nothing left to take back", h.vm.noteTake.value?.takeIf { it.hits > 0 })
    }
}
