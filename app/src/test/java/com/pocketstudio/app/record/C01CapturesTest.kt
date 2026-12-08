package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C01: the screens it touched, looked at whole (SONS-48, SONS-56). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C01CapturesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun open(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    /** The pads' record bar is there before the first pad, « Garder » greyed. */
    @Test
    fun rhythmPadsWithTheirRecordBar() {
        h.start(simple = true)
        open("tab_simple_Rythme")
        compose.onRoot().captureRoboImage("screenshots/c01_rythme_record_bar.png")
    }

    /** A melody take: the four bars' line over the tracks, « Annuler la dernière » in the bar. */
    @Test
    fun melodyTakeWithItsLineAndUndo() {
        h.start(simple = true)
        open("tab_simple_Clavier")
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        open("record_start")
        h.vm.synthNoteOn(64, 0.8f)
        h.vm.recordPositionForTest = 2.0
        h.vm.playedClockForTest = 2.0
        h.vm.synthNoteOff(64)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/c01_clavier_take.png")
    }
}
