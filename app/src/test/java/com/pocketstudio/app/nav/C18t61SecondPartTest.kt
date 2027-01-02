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

/** Lot C18T-61 (C18-rythme-82): « Ma mélodie » taken with the keys in a part, then another take in the next part. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class C18t61SecondPartTest {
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

    @Test
    fun aMelodyTakenInTheSecondPartIsHeardInIt() {
        open()
        take(64)
        tap("take_keep")
        h.vm.selectScene(1)
        compose.waitForIdle()
        take(67)
        assertEquals(listOf(listOf(64), listOf(67), listOf(64)), heard())
    }

    @Test
    fun control_oneTakeIsHeardInEveryPart() {
        open()
        take(64)
        assertEquals(listOf(listOf(64), listOf(64), listOf(64)), heard())
    }
}
