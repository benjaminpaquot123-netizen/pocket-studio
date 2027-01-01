package com.pocketstudio.app.live

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsFullScreen
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-55, S-live-1: « Dans le Live, l'onglet « Pads » dit ce qu'il ouvre (« Pads du morceau »). » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P55OngletPadsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun theTabSaysItOpensTheSongsPads() {
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(Project(drums = DrumPattern().toggle(0, 0)).sanitized(), LiveState.on(0, 0), clock = -1, playing = false), LiveActions())
            }
        }
        compose.waitForIdle()
        val tab = compose.onAllNodes(hasText("Pads du morceau") and hasAnyAncestor(hasTestTag("live_dock")), useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals("the tab's words", 1, tab.size)
    }

    /** Its second line is drawn whole: the tab's rounded corners cut the « m » and the « u » of « morceau » (seen on a 360 dp phone). */
    private fun wholeWord(font: Float) {
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(Project(drums = DrumPattern().toggle(0, 0)).sanitized(), LiveState.on(0, 0), clock = -1, playing = false), LiveActions())
            }
        }
        compose.waitForIdle()
        val node = compose.onNode(hasText("Pads du morceau") and hasAnyAncestor(hasTestTag("live_dock")), useUnmergedTree = true)
        val layouts = mutableListOf<TextLayoutResult>()
        node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!(layouts)
        val layout = layouts.single()
        val line = layout.lineCount - 1
        assertEquals("two lines", 1, line)
        val box = node.fetchSemanticsNode().boundsInRoot
        val dock = compose.onNodeWithTag("live_dock").captureToImage().toPixelMap()
        val at = compose.onNodeWithTag("live_dock").fetchSemanticsNode().boundsInRoot
        val base = (box.top - at.top + layout.getLineBaseline(line)).toInt()
        val left = (box.left - at.left + layout.getLineLeft(line)).toInt()
        // The « m » stands on a straight stem: its foot starts where its middle starts.
        fun inkFrom(y: Int) = (left..left + 40).first { dock[it, y].luminance() > 0.45f }
        val middle = inkFrom(base - 8)
        assertTrue("the word starts at $left, its ink at $middle", middle - left <= 6)
        assertTrue("the foot of the « m » at ${inkFrom(base - 2)}, its middle at $middle", abs(inkFrom(base - 2) - middle) <= 1)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun theTabsWordsAreDrawnWholeOnASmallPhone() = wholeWord(1f)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun theTabsWordsAreDrawnWholeInBigText() = wholeWord(2f)

    /** The stage it opens bears the same words. */
    @Test
    @Config(qualifiers = "w891dp-h411dp-xxhdpi")
    fun theStageBearsTheSameWords() {
        compose.setContent {
            PocketStudioTheme {
                LivePadsFullScreen(
                    LivePadsUi(LivePads(8).with(0, LiveClip("k.wav", "Kick", 4)), List(8) { 0 }, editing = null), LivePadsActions(), close = {},
                    tempoBpm = 120.0, beatsPerBar = 4, playing = false, clockOf = { -1 }, effects = { m -> Box(m) },
                )
            }
        }
        compose.waitForIdle()
        assertEquals("the title", 1, compose.onAllNodes(hasText("Pads du morceau"), useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
