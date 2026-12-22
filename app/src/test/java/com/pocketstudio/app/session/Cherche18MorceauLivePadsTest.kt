package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the microphone on the live pads' whole-screen page. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauLivePadsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var stops = 0
    private val recording = mutableStateOf<Float?>(null)
    private val asked = mutableListOf<Int>()

    private fun show() {
        compose.setContent {
            PocketStudioTheme {
                LivePadsFullScreen(
                    LivePadsUi(LivePads(), List(LivePads.ALL) { 0 }, editing = null, recording = recording.value),
                    LivePadsActions(record = { asked += it; recording.value = 0f }, stopRecord = { stops++; recording.value = null }),
                    close = {}, tempoBpm = 120.0, beatsPerBar = 4, playing = false, clockOf = { -1 }, effects = {},
                )
            }
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun recordOnPadOneThenBack() {
        show()
        compose.onNodeWithTag("live_full_pad_0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("live_chooser_record").performClick()
        compose.waitForIdle()
        assertEquals("the microphone records onto pad 1", listOf(0), asked)
        assertTrue(shown("live_chooser_stop"))
        Espresso.pressBack()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertTrue("the sheet is closed", !shown("live_pad_chooser"))
    }

    /** Back closes the sheet: the microphone stops, or the page still says it records (a « Arrêter » in reach). */
    @Test
    fun theMicrophoneNeverStaysOnUnseen() {
        recordOnPadOneThenBack()
        val seen = compose.onAllNodes(hasText("Enregistrement", substring = true)).fetchSemanticsNodes().size +
            compose.onAllNodes(hasText("Arrêter", substring = true)).fetchSemanticsNodes().size
        assertTrue("the microphone still records and nothing on the page says so", stops > 0 || seen > 0)
    }

    /** Pad 1 records; the sheet of pad 5 must not offer pad 1's recording as its own. */
    @Test
    fun anotherPadsSheetDoesNotShowThisPadsRecording() {
        recordOnPadOneThenBack()
        if (recording.value == null) return
        compose.onNodeWithTag("live_full_pad_4").performClick()
        compose.waitForIdle()
        assertTrue("« Pad 5 : … » shows the recording that goes to pad 1", !shown("live_chooser_stop"))
    }
}
