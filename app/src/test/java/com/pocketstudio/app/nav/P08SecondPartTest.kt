package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-08 (S-61-2): a take in the second part, thrown away: the notes heard there before come back. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class P08SecondPartTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun take(pitch: Int) {
        tap("record_start")
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        h.vm.synthNoteOn(pitch, 0.8f)
        h.vm.recordPositionForTest = 2.0
        h.vm.playedClockForTest = 2.0
        h.vm.synthNoteOff(pitch)
        tap("record_stop")
    }

    /** What « Ma mélodie » plays in the song's three parts. */
    private fun heard(): List<List<Int>> {
        val p = h.vm.project.value
        val id = SimpleMelody.trackOf(p)!!
        return p.song.map { part -> p.sceneView(part.sceneFor(SongPart.inst(id))).track(id).notes.notes.map { it.pitch } }
    }

    private fun open() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.playingForTest = true
    }

    /** « Ma mélodie » taken and kept, then taken again in the second part: the second take waits on its card. */
    private fun secondTake() {
        open()
        take(64)
        tap("take_keep")
        h.vm.selectScene(1)
        compose.waitForIdle()
        take(67)
        assertEquals("the second take", listOf(listOf(64), listOf(67), listOf(64)), heard())
    }

    @Test
    fun redoingTheSecondPartsTakeGivesItsNotesBack() {
        secondTake()
        tap("take_redo")
        if (h.vm.recording.value) tap("record_stop")
        assertEquals(listOf(listOf(64), listOf(64), listOf(64)), heard())
    }

    /** The one take of the song thrown away leaves the song as it was. */
    @Test
    fun redoingTheFirstTakeLeavesTheSongAsBefore() {
        open()
        val before = h.vm.project.value.song
        take(64)
        tap("take_redo")
        if (h.vm.recording.value) tap("record_stop")
        assertEquals(before, h.vm.project.value.song)
    }
}
