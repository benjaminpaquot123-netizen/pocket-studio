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

    /** T15-R12, review: a piece of the other track (named in the workshop) is not lost, and « Annuler » brings it back. */
    @Test
    fun theOtherTracksOwnPieceIsKept() {
        val shelf = CutShelfStore(java.nio.file.Files.createTempDirectory("rep-coupe").toFile())
        val m = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson")
        fun place(stem: Int, start: Long, end: Long) {
            m.stem = stem
            m.ensureSpan()
            m.cursor = start; m.setStart()
            m.cursor = end; m.setEnd()
            assertEquals(start to end, m.span!!.let { it.start to it.end })
        }
        place(1, 8 * bar, 9 * bar)
        assertTrue(shelf.rename("song", m.span!!.id, "Ma basse"))
        place(VOCALS_STEM, 2 * bar, 4 * bar)
        val known = shelf.pieces("song").size

        m.switchStem(1)
        assertEquals("my piece follows", 2 * bar to 4 * bar, m.span!!.let { it.start to it.end })
        assertTrue("the bass's own piece is lost", shelf.pieces("song").any { it.name == "Ma basse" && it.start == 8 * bar && it.end == 9 * bar })
        m.undo()
        assertEquals("« Annuler » brings it back", 8 * bar to 9 * bar, m.span!!.let { it.start to it.end })

        m.switchStem(VOCALS_STEM)
        m.switchStem(0)
        m.switchStem(2)
        m.switchStem(VOCALS_STEM)
        assertTrue("looking at the tracks makes no piece: ${shelf.pieces("song").map { it.name }}", shelf.pieces("song").none { it.stem == 0 || it.stem == 2 })
        assertTrue(known <= shelf.pieces("song").size)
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
