package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.WholeWordsAutoSize
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-COUPE: the cut screen (« Un bout », its ruler, its way out). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepCoupeCutTest {
    @get:Rule
    val compose = createComposeRule()

    private val bar = 4 * 24_000L
    private var closed = 0
    private var cyan = Color.Unspecified

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun single(bars: Long = 2) = CutModel(
        "song", BoardTestKit.FRAMES, 120.0, 0.0,
        SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(2 * bar, (2 + bars) * bar)), auto = "Phrases", span = CutPiece(2 * bar, (2 + bars) * bar)))),
        mode = AutoCut.Selection,
    )

    private fun show(model: CutModel, scale: Float = 1f): CutTestKit.Board {
        val board = CutTestKit.Board(model.cuts)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    cyan = Neon.Cyan
                    Box(Modifier.size(360.dp, 480.dp).testTag("frame")) { CutScreen(BoardTestKit.ui(), board, onClose = { closed++ }, model = model) }
                }
            }
        }
        compose.waitForIdle()
        return board
    }

    /** T15-R14: « ← » closes at the first touch, even while the piece is heard. */
    @Test
    fun theArrowClosesAtTheFirstTouch() {
        val board = show(single())
        runCatching { compose.onNodeWithTag("cut_span_play").performScrollTo() }
        compose.onNodeWithTag("cut_span_play").performClick()
        compose.waitForIdle()
        assertTrue("the piece is heard", board.state.value.playing != null)
        runCatching { compose.onNodeWithTag("cut_close").performScrollTo() }
        compose.onNodeWithTag("cut_close").performClick()
        compose.waitForIdle()
        assertEquals(1, closed)
        assertTrue("silent once closed", board.state.value.playing == null)
    }

    /** T15-R7: the length said is the piece's, in bars and seconds that agree. */
    @Test
    fun barsAndSecondsAgree() {
        listOf(1L, 2L, 4L, 8L).forEach { n ->
            val m = single(n)
            val said = spanLength(m, m.span!!.frames)
            assertTrue(said, said.startsWith(if (n == 1L) "1 mesure" else "$n mesures"))
            assertTrue(said, said.endsWith(boardClock(n * bar)))
        }
        // 19 s hold no whole number of bars at 120 BPM: only the time is said.
        assertEquals(boardClock(19L * BOARD_RATE + 6_000), spanLength(single(), 19L * BOARD_RATE + 6_000))
    }

    /** T15-R12: another track keeps the piece chosen: same start, same end. */
    @Test
    fun anotherTrackKeepsMyPiece() {
        val far = CutPiece(20 * bar, 23 * bar)
        // The bass already has a piece of its own elsewhere; the drums were never cut.
        val m = CutModel(
            "song", BoardTestKit.FRAMES, 120.0, 0.0,
            SongCuts("song", listOf(
                StemCuts(1, listOf(CutPiece(0, 4 * bar)), auto = "Phrases", span = CutPiece(0, bar)),
                StemCuts(VOCALS_STEM, listOf(far), auto = "Phrases", span = far),
            )),
            mode = AutoCut.Selection,
        )
        show(m)
        for (stem in listOf(0, 1, VOCALS_STEM)) {
            runCatching { compose.onNodeWithTag("cut_stem_$stem").performScrollTo() }
            compose.onNodeWithTag("cut_stem_$stem").performClick()
            compose.waitForIdle()
            assertEquals(stem, m.stem)
            assertEquals("on stem $stem", far.start to far.end, m.span?.let { it.start to it.end })
        }
    }

    /**
     * T15-R12, review: looking at the other tracks writes nothing (no piece moved, none made, not even once the screen is
     * opened again); a gesture there keeps the other track's own piece in the workshop, and « Annuler » undoes it.
     */
    @Test
    fun lookingAtTheTracksLosesAndMakesNothing() {
        val shelf = CutShelfStore(java.nio.file.Files.createTempDirectory("rep-coupe").toFile())
        var saved = SongCuts("song")
        fun open() = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, saved, onChange = { saved = it }, mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson")
        fun CutModel.bounds() = span!!.let { it.start to it.end }
        fun CutModel.place(on: Int, start: Long, end: Long) {
            stem = on
            ensureSpan()
            cursor = start; setStart()
            cursor = end; setEnd()
            assertEquals(start to end, bounds())
        }
        val mine = 2 * bar to 4 * bar
        val bass = 8 * bar to 9 * bar
        val m = open()
        m.place(1, bass.first, bass.second)
        assertTrue(shelf.rename("song", m.span!!.id, "Ma basse"))
        m.place(VOCALS_STEM, mine.first, mine.second)
        val known = shelf.pieces("song")
        val undos = m.undoCount

        for (stem in listOf(0, 1, 2, 1, VOCALS_STEM)) {
            m.switchStem(stem)
            m.ensureSpan()
            assertEquals("my piece follows on $stem", mine, m.bounds())
        }
        assertEquals("looking changed the workshop", known, shelf.pieces("song"))
        assertEquals("looking is no step to undo", undos, m.undoCount)
        open()
        assertEquals("opening again changed the workshop", known, shelf.pieces("song"))

        // A gesture on the bass: its own piece stays in the workshop, the passage moves.
        m.switchStem(1)
        m.cursor = 5 * bar; m.setEnd()
        assertEquals(2 * bar to 5 * bar, m.bounds())
        fun kept() = shelf.pieces("song", 1).count { it.name == "Ma basse" && it.start == bass.first && it.end == bass.second }
        assertEquals("the bass's own piece", 1, kept())
        m.undo()
        assertEquals("« Annuler » undoes the gesture alone", mine, m.bounds())
        assertEquals("the bass's own piece", 1, kept())
        assertEquals("no double", known.size, shelf.pieces("song").size)

        // Put back by hand where it was: a piece of the bass's like any other.
        m.cursor = 5 * bar; m.setEnd()
        m.cursor = mine.second; m.setEnd()
        assertTrue("a piece placed by hand is kept", shelf.pieces("song", 1).any { it.start == mine.first && it.end == mine.second })

        // « Annuler » of a gesture made on the track the passage came from: the passage shown goes back too.
        m.switchStem(2)
        m.undo()
        assertEquals(2 * bar to 5 * bar, m.bounds())
    }

    /** T15-R12, review 3: back on the voice, « Annuler » of a gesture made on the bass shows the passage as it was. */
    @Test
    fun undoingFromTheFirstTrackShowsThePassageAsItWas() {
        val m = CutModel(
            "song", BoardTestKit.FRAMES, 120.0, 0.0,
            SongCuts("song", listOf(
                StemCuts(1, listOf(CutPiece(0, 4 * bar)), auto = "Phrases", span = CutPiece(8 * bar, 9 * bar)),
                StemCuts(VOCALS_STEM, listOf(CutPiece(0, 4 * bar)), auto = "Phrases", span = CutPiece(2 * bar, 4 * bar)),
            )),
            mode = AutoCut.Selection,
        )
        for (stem in listOf(1, 2)) {
            m.switchStem(stem)
            m.cursor = 5 * bar; m.setEnd()
            m.switchStem(VOCALS_STEM)
            assertEquals(2 * bar to 5 * bar, m.span!!.let { it.start to it.end })
            m.undo()
            assertEquals("after a gesture on $stem", 2 * bar to 4 * bar, m.span!!.let { it.start to it.end })
        }
    }

    /** T15-R12, review: what is sent from another track is that track's piece, kept in the workshop with its identity. */
    @Test
    fun aPassageSentFromAnotherTrackIsKept() {
        val shelf = CutShelfStore(java.nio.file.Files.createTempDirectory("rep-coupe").toFile())
        val m = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson")
        m.stem = VOCALS_STEM
        m.ensureSpan()
        m.cursor = 6 * bar; m.setEnd()
        val mine = m.span!!
        m.switchStem(1)
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        m.arrived(sel)
        val there = shelf.pieces("song", 1).single()
        assertEquals(Triple(mine.start, mine.end, true), Triple(there.start, there.end, there.free))
        assertEquals(mine.start to mine.end, m.span!!.let { it.start to it.end })
    }

    private fun assertWhole(tag: String) {
        runCatching { compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo() }
        compose.waitForIdle()
        val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n ->
            val r = ArrayList<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
            r.firstOrNull()
        }
        assertTrue("$tag has words", texts.isNotEmpty())
        texts.forEach { assertTrue("$tag: « ${it.layoutInput.text} » cut", WholeWordsAutoSize.fits(it, it.layoutInput.text.text)) }
    }

    /** CMA-01: in Arabic at 130 %, the mode's button and « Écouter le bout » with its length are read in full. */
    @Test
    fun theButtonsReadWholeInArabic() {
        I18n.lang = Lang.AR
        show(single(), 1.3f)
        compose.onNodeWithTag("frame").captureRoboImage("build/rep-coupe/cut_ar_130.png")
        assertWhole("cut_auto")
        assertWhole("cut_span_play")
    }

    /** CMA-07: the play head sits on a bar number's place and leaves the ruler's row to the numbers. */
    @Test
    fun thePlayHeadLeavesTheRulerToItsNumbers() {
        val m = single()
        show(m)
        compose.runOnIdle { m.cursor = 3 * bar + 4_000 }
        compose.waitForIdle()
        val px = compose.onNodeWithTag("cut_wave").captureToImage().toPixelMap()
        compose.onNodeWithTag("cut_wave").captureRoboImage("build/rep-coupe/ruler.png")
        val ruler = (18 * compose.density.density).toInt()
        fun near(c: Color) = kotlin.math.abs(c.red - cyan.red) + kotlin.math.abs(c.green - cyan.green) + kotlin.math.abs(c.blue - cyan.blue) < 0.1f
        fun count(rows: IntRange) = rows.sumOf { y -> (0 until px.width).count { x -> near(px[x, y]) } }
        assertTrue("the play head is on the curve", count(ruler + 6 until px.height) > 0)
        assertEquals("play head's pixels among the numbers", 0, count(0 until ruler - 1))
    }
}
