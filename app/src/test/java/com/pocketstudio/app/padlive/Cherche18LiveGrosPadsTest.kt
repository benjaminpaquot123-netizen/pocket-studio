package com.pocketstudio.app.padlive

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LiveDivision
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

/** CHERCHE-18, zone live: « Gros pads », its way out, its ▶ and what it leaves behind. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveGrosPadsTest {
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

    /** « The last one chosen stays for the next press » ([HeldFx.division]). */
    private fun rollAfter(detour: Boolean): List<LiveDivision?> {
        val rolls = ArrayList<LiveDivision?>()
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(roll = { rolls += it }), clockOf = { -1 }, still = true) } }
        val button = compose.onNodeWithTag("padlive_fx_roll")
        button.performTouchInput { down(center); moveTo(androidx.compose.ui.geometry.Offset(5f, -height * 2f)) }
        compose.waitForIdle()
        val area = compose.onNodeWithTag("padlive_held_area").fetchSemanticsNode().boundsInRoot
        val at = button.fetchSemanticsNode().boundsInRoot
        button.performTouchInput { moveTo(androidx.compose.ui.geometry.Offset(area.left + 4f - at.left, area.center.y - at.top)); up() }
        compose.waitForIdle()
        if (detour) {
            compose.onNodeWithTag("padlive_more").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("padlive_party_open").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("padlive_party_leave").performClick()
            compose.waitForIdle()
        }
        rolls.clear()
        compose.onNodeWithTag("padlive_fx_roll").performTouchInput { down(center); up() }
        compose.waitForIdle()
        return rolls
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-hdpi")
    fun theRollChosenStaysForTheNextPress() = assertEquals(LiveDivision.QUARTER, rollAfter(detour = false).first { it != null })

    @Test
    @Config(qualifiers = "w360dp-h780dp-hdpi")
    fun theRollChosenStaysAfterTheBigPads() = assertEquals(LiveDivision.QUARTER, rollAfter(detour = true).first { it != null })
}
