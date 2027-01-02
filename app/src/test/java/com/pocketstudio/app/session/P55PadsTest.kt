package com.pocketstudio.app.session

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot P-55, the pads' card of the Live.
 * S-57-6: « J'enregistre un pad hors du plein écran : je vois que l'enregistrement tourne. »
 * S-55-3: « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class P55PadsTest {
    @get:Rule
    val compose = createComposeRule()

    private val kick = LiveClip("k.wav", "Kick", 4)

    private fun card(size: Int, editing: Int, recording: Float? = null, stop: () -> Unit = {}) = compose.setContent {
        PocketStudioTheme {
            LivePadsCard(
                LivePadsUi(LivePads(size).with(size - 1, kick), List(size) { 0 }, editing = editing, recording = recording),
                LivePadsActions(stopRecord = stop),
            )
        }
    }

    private fun says(text: String) = compose.onAllNodes(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aPadRecordedOutsideTheFullScreenShowsTheRecordingAndItsStop() {
        var stopped = 0
        card(8, editing = 0, recording = 1.5f, stop = { stopped++ })
        assertTrue("nothing says the recording runs", says("Enregistrement"))
        compose.onNodeWithTag("live_card_stop").assertIsDisplayed().performClick()
        assertEquals(1, stopped)
    }

    @Test
    fun thePadBeingChosenIsNamedByItsPageAndNumber() {
        card(32, editing = 18)
        assertTrue("the pad by its page", says("son du pad B3"))
        assertTrue("« pad 19 » is still said", !says("pad 19") && !says("Pad 19"))
    }

    @Test
    fun theOpenPadIsNamedByItsPageAndNumber() {
        card(32, editing = 31)
        assertTrue("the pad by its page", says("Pad B16"))
        assertTrue("« pad 32 » is still said", !says("ad 32"))
    }
}
