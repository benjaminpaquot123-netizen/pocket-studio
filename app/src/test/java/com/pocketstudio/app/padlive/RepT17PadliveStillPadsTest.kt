package com.pocketstudio.app.padlive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-T17-PADLIVE: the line of both takes (T17-55) never costs the pads the room kept under them for the notes: when
 * « Perf gardée » shows, they keep their size and place, on every upright phone where they did before that line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w480dp-h1040dp-port-hdpi")
class RepT17PadliveStillPadsTest {
    @get:Rule
    val compose = createComposeRule()

    private data class Phone(val width: Int, val height: Int, val text: Float, val lang: Lang = Lang.FR)

    private val pads: LivePads = PadLive.placed(LivePads(), 0, List(16) { LiveClip("s$it.wav", "Pad $it", 1, oneShot = true) })
    private var phone by mutableStateOf(Phone(360, 780, 1.3f))
    private var kept by mutableStateOf(false)

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun node(tag: String): SemanticsNode? = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes().firstOrNull()

    private fun padsNow(): List<Rect> = (0 until 16).map { node("padlive_pad_$it")!!.boundsInRoot }

    /** The phones, among [phones], whose pads move or change size when « Perf gardée » shows. */
    private fun moved(phones: List<Phone>): List<String> {
        I18n.lang = phones.first().lang
        phone = phones.first()
        compose.setContent {
            val p = phone
            key(p) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, p.text)) {
                    PocketStudioTheme {
                        Box(Modifier.requiredSize(p.width.dp, p.height.dp)) {
                            PadLiveScreen(
                                PadLiveUi(
                                    pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
                                    takeDone = kept, perfSeconds = 42,
                                ),
                                PadLiveActions(), clockOf = { -1 }, still = true,
                            )
                        }
                    }
                }
            }
        }
        return phones.mapNotNull { p ->
            kept = false
            I18n.lang = p.lang
            phone = p
            compose.waitForIdle()
            val before = padsNow()
            kept = true
            compose.waitForIdle()
            assertNotNull("« Perf gardée » shows: $p", node("padlive_perf"))
            val after = padsNow()
            if (before == after) null else "$p: ${before.last()} -> ${after.last()}"
        }
    }

    /** Width, height and text size of the phones whose pads were still before the line of both takes. */
    @Test
    fun thePadsStayStillWhenThePerfIsKept() {
        val phones = listOf(
            Triple(360, 720, 1f), Triple(360, 740, 1f), Triple(360, 760, 1f), Triple(360, 780, 1f), Triple(360, 780, 1.15f), Triple(360, 780, 1.3f),
            Triple(360, 800, 1f), Triple(360, 800, 1.15f), Triple(360, 800, 1.3f), Triple(384, 832, 1.15f), Triple(384, 832, 1.3f), Triple(384, 832, 1.5f),
            Triple(393, 851, 1.15f), Triple(393, 851, 1.3f), Triple(393, 851, 1.5f), Triple(411, 891, 1f), Triple(411, 891, 1.3f), Triple(411, 891, 1.5f),
            Triple(480, 1040, 1f), Triple(480, 1040, 1.5f),
        )
        val moved = moved(phones.map { (w, h, text) -> Phone(w, h, text) })
        assertTrue("pads moved: $moved", moved.isEmpty())
    }

    @Test
    fun thePadsStayStillInEveryLanguage() {
        val moved = moved(Lang.entries.flatMap { l -> listOf(Phone(360, 800, 1f, l), Phone(360, 800, 1.3f, l), Phone(411, 891, 1.3f, l)) })
        assertTrue("pads moved: $moved", moved.isEmpty())
    }

    /** « Plus » folding gives its room back to the pads: they only grow, the line does not flash in and out meanwhile. */
    @Test
    fun thePadsOnlyGrowWhilePlusFolds() {
        moved(listOf(Phone(360, 780, 1.3f)))
        kept = false
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        val open = padsNow()[0].height
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("padlive_more").performClick()
        val heights = ArrayList<Float>()
        val line = ArrayList<Boolean>()
        repeat(60) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
            heights += padsNow()[0].height
            line += placed("padlive_two_takes")
        }
        compose.mainClock.autoAdvance = true
        assertTrue("« Plus » took room from the pads: $open, then $heights", heights.last() > open)
        assertTrue("the pads shrank while « Plus » folded: $heights", heights.zipWithNext().all { (a, b) -> b >= a })
        assertTrue("the line flashed while « Plus » folded: $line, pads $heights", !line.last() && line.none { it })
    }

    /** Held, « Filtre » shows its bar without taking room: the pads stay, the line of both takes too, whatever the phone. */
    @Test
    fun thePadsStayStillWhileTheFilterIsHeld() {
        moved(listOf(Phone(360, 780, 1.3f)))
        kept = false
        val problems = ArrayList<String>()
        var barSeen = 0
        for (text in listOf(1f, 1.15f, 1.3f, 1.5f)) for (width in listOf(360, 411)) for (height in 760..920 step 8) {
            phone = Phone(width, height, text)
            compose.waitForIdle()
            val line = placed("padlive_two_takes")
            val before = padsNow()
            compose.onNodeWithTag("padlive_fx_filter").performTouchInput { down(center) }
            compose.waitForIdle()
            if (placed("padlive_fx_filter_progress")) barSeen++
            val after = padsNow()
            if (before != after || placed("padlive_two_takes") != line) problems += "$phone line $line: ${before.last()} -> ${after.last()}"
            compose.onNodeWithTag("padlive_fx_filter").performTouchInput { up() }
            compose.waitForIdle()
        }
        assertTrue("the filter's bar shows", barSeen > 0)
        assertTrue("${problems.size} moved: $problems", problems.isEmpty())
    }

    private fun placed(tag: String) = node(tag)?.layoutInfo?.isPlaced == true
}
