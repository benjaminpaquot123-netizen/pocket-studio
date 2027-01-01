package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-55, S-55-3: « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp")
class P55SceneTest {
    @get:Rule
    val compose = createComposeRule()

    private fun told(words: String) = compose.onAllNodes(hasContentDescription(words, substring = true)).fetchSemanticsNodes().size

    /** The stage shows page A, and has no word on an empty pad: what is read aloud is its only name, the one the other messages say. */
    @Test
    fun anEmptyPadOfTheStageIsReadByItsPageAndNumber() {
        compose.setContent {
            PocketStudioTheme {
                LivePadsFullScreen(
                    LivePadsUi(LivePads(16).with(0, LiveClip("k.wav", "Kick", 4)), List(16) { 0 }, editing = null), LivePadsActions(), close = {},
                    tempoBpm = 120.0, beatsPerBar = 4, playing = false, clockOf = { -1 }, effects = { m -> Box(m) },
                )
            }
        }
        assertEquals("the third pad by its page", 1, told("Pad A3 du Live"))
        assertEquals("« Pad 3 » is still said", 0, told("Pad 3 "))
    }
}
