package com.pocketstudio.app.padlive

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-live-103: « Gros pads », its ▶/■ on a narrow phone. */
@RunWith(RobolectricTestRunner::class)
class C18t15PartyTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 4)))

    private fun ui() = PadLiveUi(
        pads, List(LivePads.ALL) { if (it == 0) 2 else 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
    )

    private fun playWidth(): Float {
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(), clockOf = { -1 }, still = true, partyAtStart = true) } }
        val b = compose.onNodeWithTag("padlive_party_play").getUnclippedBoundsInRoot()
        return (b.right - b.left).value
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-hdpi")
    fun theBigPadsPlayIsWholeOnAUsualPhone() = assertEquals(52f, playWidth(), 1f)

    /** A small phone, or a usual one with « Taille d'affichage » made bigger: 320 dp across. */
    @Test
    @Config(qualifiers = "w320dp-h640dp-hdpi")
    fun theBigPadsPlayIsWholeOnASmallPhone() = playWidth().let { assertTrue("▶/■ is $it dp wide", it >= 44f) }

    /** The four pages keep a finger's width beside it. */
    @Test
    @Config(qualifiers = "w320dp-h640dp-hdpi")
    fun theBigPadsPagesKeepTheirWidthOnASmallPhone() {
        playWidth()
        for (letter in listOf("A", "B", "C", "D")) {
            val b = compose.onNodeWithTag("padlive_party_page_$letter").getUnclippedBoundsInRoot()
            assertEquals("page $letter", 44f, (b.right - b.left).value, 1f)
        }
    }
}
