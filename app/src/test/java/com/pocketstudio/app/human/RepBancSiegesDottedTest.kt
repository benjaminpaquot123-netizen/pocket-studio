package com.pocketstudio.app.human

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Lot REP-BANC-SIEGES, T12-48: « la vue texte écrit chaque ligne une seule fois et dit les notes pointées ». The roll's grid
 * is one drawing: its line counted the notes written and said nothing of the tutorial's dotted ones, so a seat had to guess
 * where to touch. They are said as they are drawn: how many are left, and where those in sight are.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class RepBancSiegesDottedTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val t = NoteClip.TICKS_PER_STEP

    private fun lines(): List<String> {
        repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.waitForIdle() }
        return ScreenText(compose, compose.activity.resources.displayMetrics, reads = true, rtl = false).read().lines
    }

    private fun roll(notes: List<Note>, hints: List<Note>): List<String> {
        compose.setContent {
            PocketStudioTheme { PianoRoll(NoteClip(steps = 16, notes = notes), emptyList(), -1, PianoRollActions(), hints = hints, trackName = "Basse") }
        }
        return lines()
    }

    private fun grid(lines: List<String>) = lines.single { "Grille des notes" in it }

    @Test
    fun theDottedNotesLeftAreSaidWhereTheyAreDrawn() {
        // Three asked for, the first already written: two are drawn dotted.
        val said = roll(listOf(Note(0, t, 60)), listOf(Note(0, t, 60), Note(2 * t, t, 62), Note(4 * t, t, 60)))
        val line = grid(said)
        assertTrue("the notes written stay counted: $line", "1 note" in line)
        assertTrue("the dotted notes left are counted: $line", "2 en pointillé" in line)
        val at = Regex("pointillé @ (\\d+),(\\d+)").findAll(line).map { it.groupValues[1].toFloat() to it.groupValues[2].toFloat() }.toList()
        assertEquals("each dotted note in sight has its place: $line", 2, at.size)
        for ((place, pitch) in at.zip(listOf(62, 60))) {
            val key = compose.onNodeWithTag("roll_key_$pitch", useUnmergedTree = true).fetchSemanticsNode().boundsInWindow
            assertTrue("$place is on the row of $pitch ($key)", place.second > key.top && place.second < key.bottom)
        }
        // Two steps apart: two columns of the grid (its line's width over 16 steps).
        val step = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().size.width / 16f
        assertEquals("the second is two steps further", 2 * step, at[1].first - at[0].first, 2f)
    }

    @Test
    fun aDottedNoteOutOfSightIsCountedWithNoPlace() {
        val line = grid(roll(emptyList(), listOf(Note(0, t, 60), Note(2 * t, t, 107))))
        assertTrue("both are counted: $line", "2 en pointillé" in line)
        assertEquals("only the one in sight has a place: $line", 1, Regex("pointillé @").findAll(line).count())
    }

    @Test
    fun aDottedNoteUnderTheGridsRowsIsNotDrawnNorCounted() {
        val line = grid(roll(emptyList(), listOf(Note(0, t, 60), Note(2 * t, t, 12))))
        assertTrue("the grid draws one: $line", "1 en pointillé" in line)
    }

    @Test
    fun aGridWithNoDottedNoteSaysNothingOfThem() {
        val line = grid(roll(listOf(Note(0, t, 60)), emptyList()))
        assertFalse("nothing dotted is drawn: $line", "pointillé" in line)
    }

    @Test
    fun eachLineIsWrittenOnceAndOnOneLine() {
        compose.setContent { PocketStudioTheme { Column { Button({}) { Text("Écouter\nle bout") }; Text("Tempo") } } }
        val said = lines()
        assertTrue("a label drawn on two lines is one line of the screen's text: $said", said.any { "« Écouter le bout »" in it })
        assertTrue("no line holds a line break: $said", said.none { '\n' in it })
        assertEquals("each line once: $said", said.size, said.toSet().size)
    }
}
