package com.pocketstudio.app.session

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * - L-M1: « Sur téléphone déplié, le zoom et la hauteur des pistes passent en grand en même temps. »
 * - T17-97: « Sur la Ligne du temps, un bloc qui contient des notes les montre. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepMorceauTimelineTest {
    @get:Rule
    val compose = createComposeRule()

    private val rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue), TimelineRow(SongPart.inst(0), "Notes", Color.Green))

    /** Part B plays drums and notes, part A (the scene shown) is empty; [reps] parts each, B then A. */
    private fun project(steps: Int, reps: Int, pitch: Int = 60): Project {
        val full = Project(drums = DrumPattern(steps = steps).toggle(0, 4), synthNotes = NoteClip(steps, listOf(Note(48, 48, pitch)))).sanitized()
        val both = full.copySceneTo(1).copy(drums = DrumPattern(steps = steps), synthNotes = NoteClip(steps)).sanitized()
        return both.copy(song = List(reps) { SongPart(1, 1) } + List(reps) { SongPart(0, 1) }).sanitized()
    }

    private fun show(p: Project, barDp: Dp?) {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, rows), TimelineActions(), barDp = barDp) } }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }


    /** The colours in the middle of a clip's body (x0 until x1), row [row]. */
    private fun body(px: PixelMap, row: Int, x0: Int, x1: Int): Set<Color> {
        val density = compose.density.density
        val rowPx = compose.onNodeWithTag("timeline_header_${rows[row].key}", useUnmergedTree = true).fetchSemanticsNode().size.height
        val top = row * rowPx
        val out = HashSet<Color>()
        for (y in (top + 30 * density).toInt() until (top + rowPx - 8 * density).toInt()) for (x in x0 until x1) if (x in 0 until px.width) out += px[x, y]
        return out
    }

    private fun noteBlocksShowThem(p: Project, barDp: Dp, bars: Int) {
        show(p, barDp)
        val px = compose.onNodeWithTag("timeline_grid").captureToImage().toPixelMap()
        val bar = (barDp.value * compose.density.density)
        for (row in rows.indices) {
            // Inside one clip of each kind, off its rims.
            val full = body(px, row, 2, (bar * bars).toInt() - 2)
            val at = (bar * bars * (p.song.size / 2)).toInt()
            val empty = body(px, row, at + 2, at + (bar * bars).toInt() - 2)
            assertTrue("row $row: the block of notes looks like the empty one at $barDp a bar", (full - empty).isNotEmpty())
        }
    }

    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun notesShowInAWideBlock() = noteBlocksShowThem(project(16, 2), 40.dp, 1)

    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun notesShowWithALongSongOnTheScreen() = noteBlocksShowThem(project(64, 2), 2.dp, 4)

    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun notesShowAtTheOpeningsSmallestZoom() = noteBlocksShowThem(project(16, 2), 14.dp, 1)

    /** At the opening's smallest zoom the block draws the notes themselves (a high one is not a low one), no flat band. */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun theOpeningZoomDrawsTheNotesNotABand() {
        val p = Project(synthNotes = NoteClip(16, listOf(Note(0, 96, 48), Note(192, 96, 72)))).sanitized().copy(song = List(8) { SongPart(0, 1) }).sanitized()
        show(p, 14.dp)
        val px = compose.onNodeWithTag("timeline_grid").captureToImage().toPixelMap()
        val bar = 14 * compose.density.density
        // The low note is on the first beat, the high one on the third, nothing on the second.
        val gap = column(px, 1, (bar * 0.4f).toInt())
        fun marks(x: Float) = column(px, 1, (bar * x).toInt()).withIndex().filter { (i, c) -> c != gap[i] }.map { it.index }
        val low = marks(0.12f)
        val high = marks(0.62f)
        assertTrue("both notes are drawn: low $low, high $high", low.isNotEmpty() && high.isNotEmpty())
        assertTrue("the high note is drawn above the low one: low $low, high $high", high.average() < low.average())
    }

    private fun column(px: PixelMap, row: Int, x: Int): List<Color> {
        val rowPx = compose.onNodeWithTag("timeline_header_${rows[row].key}", useUnmergedTree = true).fetchSemanticsNode().size.height
        val d = compose.density.density
        return ((row * rowPx + 30 * d).toInt() until ((row + 1) * rowPx - 8 * d).toInt()).map { px[x, it] }
    }

    private fun rowHeight(): Dp = with(compose.density) { compose.onNodeWithTag("timeline_header_${SongPart.DRUMS}", useUnmergedTree = true).fetchSemanticsNode().size.height.toDp() }

    /**
     * 520 dp high is under the zoom's threshold: the rows must not go large on their own. It was 598 dp until lot P-17,
     * S-morceau-1: « Écran large de 532 à 599 dp de haut : je garde les grandes pistes de la Ligne du temps. »
     */
    @Test
    @Config(qualifiers = "w700dp-h520dp-xxhdpi")
    fun theRowsStaySmallWhileTheZoomDoes() {
        show(project(16, 2), null)
        assertTrue("rows of ${rowHeight()} with the small zoom", rowHeight() <= ROW_MAX + 1.dp)
    }

    @Test
    @Config(qualifiers = "w700dp-h840dp-xxhdpi")
    fun anUnfoldedPhoneGetsTheTallRows() {
        show(project(16, 2), null)
        assertTrue("rows of ${rowHeight()}", rowHeight() > ROW_MAX + 1.dp)
        assertEquals(ROW_TALL_MAX.value, rowHeight().value, 1f)
    }
}
