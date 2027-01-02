package com.pocketstudio.app.session

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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

/** Lot P-17, S-morceau-3: « Dézoomé, un rythme serré se lit encore comme des notes, à leur place dans le pas. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P17TightNotesTest {
    @get:Rule
    val compose = createComposeRule()

    private val row = TimelineRow(SongPart.inst(0), "Notes", Color.Green)

    /** How many notes the eye counts on the first bar's row of notes: the runs of light columns, at [barDp] a bar; then where they start, in steps. */
    private fun runs(notes: List<Note>, barDp: Dp): List<Float> {
        val p = Project(synthNotes = NoteClip(16, notes)).sanitized().copy(song = List(4) { SongPart(0, 1) }).sanitized()
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, listOf(row)), TimelineActions(), barDp = barDp) } }
        compose.waitForIdle()
        val px = compose.onNodeWithTag("timeline_grid").captureToImage().toPixelMap()
        val d = compose.density.density
        val high = compose.onNodeWithTag("timeline_header_${row.key}", useUnmergedTree = true).fetchSemanticsNode().size.height
        val bar = barDp.value * d
        val columns = (2 until bar.toInt() - 2)
        // One pitch: every note lies on one line; the brightest row of pixels is theirs.
        fun light(x: Int, y: Int) = px[x, y].let { it.red + it.green + it.blue }
        val y = ((34 * d).toInt() until (high - 10 * d).toInt()).maxBy { y -> columns.sumOf { light(it, y).toDouble() } }
        val lights = columns.map { light(it, y) }
        val middle = (lights.max() + lights.min()) / 2f
        return columns.filter { x -> light(x, y) > middle && (x == columns.first || light(x - 1, y) <= middle) }.map { it / bar * 16f }
    }

    /** Thirty-second notes: two a step, each half a step long. */
    @Test
    fun twoNotesAStepStayTwoNotes() {
        val starts = runs(List(32) { Note(it * 12, 12, 60) }, 48.dp)
        assertTrue("${starts.size} notes read: $starts", starts.size in 30..32)
    }

    @Test
    fun sixteenthsStayNotesAtTheOpeningsSmallestZoom() {
        val starts = runs(List(16) { Note(it * 24, 24, 60) }, 14.dp)
        assertTrue("${starts.size} notes read: $starts", starts.size in 14..16)
    }

    /** A note played half a step late is drawn half a step late. */
    @Test
    fun aNoteIsDrawnAtItsPlaceInTheStep() {
        val starts = runs(listOf(Note(4 * 24 + 12, 12, 60), Note(8 * 24, 12, 60)), 80.dp)
        assertEquals("$starts", 2, starts.size)
        assertEquals(4.5f, starts[0], 0.2f)
        assertEquals(8f, starts[1], 0.2f)
    }
}
