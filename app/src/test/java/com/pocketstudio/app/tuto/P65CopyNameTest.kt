package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-48-1: « Je copie une mesure au tuto ou au piano roll : le bouton porte le même nom. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
internal class P65CopyNameTest : P65Screen() {
    /** The roll of a step whose one dotted note is written ([done], « Copier » ready) or not yet. */
    private fun showRoll(l: Lang, f: Float, done: Boolean) { written = done; show(l, f) { Roll(written) } }

    /** The phone's text sizes, and the last one before the line changes its layout. */
    private val sizes = listOf(1f, 1.15f, 1.29f, 1.3f, 2f)

    /** Turned on with the roll on the screen: the last note goes in, the button comes. */
    private var written by mutableStateOf(false)

    @Composable
    private fun Roll(done: Boolean) = Box(Modifier.padding(12.dp)) { com.pocketstudio.ui.NeonCard { // as wide as on the synth's page
        val asked = Note(0, NoteClip.TICKS_PER_STEP, 48)
        PianoRoll(NoteClip(steps = 16, notes = if (done) listOf(asked) else emptyList()), emptyList(), -1, PianoRollActions(), hints = listOf(asked), trackName = "Basse", copyMotif = if (done) ({}) else null)
    } }

    private fun wordsIn(tag: String): String = compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().single().words()

    @Test
    fun theRollAndTheGridGiveTheSameName() {
        for (l in Lang.entries) {
            show(l) { Column { TutoGridLine(bar = 0, bars = 4, pad = "Kick", here = 0, elsewhere = null, go = {}, copy = {}) } }
            val grid = wordsIn("tuto_grid_copy")
            showRoll(l, 1f, done = true)
            assertEquals("$l", grid, wordsIn("tuto_roll_copy"))
        }
    }

    @Test
    fun theStepNamesTheButtonOfTheRoll() {
        showRoll(Lang.FR, 1f, done = true)
        val name = wordsIn("tuto_roll_copy")
        show { TutoPanel(ui("techno", TutoLevel.Facile) { it.check == "notes:bass" }.copy(need = TutoNeed.Copy("bass")), canShow = true, actions = TutoActions(), reducedMotion = true) }
        // The roll's button on the screen: the step sends to it.
        TutoHints.copyInSight = 1
        TutoHints.rollInSight = true
        compose.waitForIdle()
        assertTrue("${texts().map { it.words() }}", texts().any { it.words() == "À toi : touche « $name »." })
        assertEquals("the grid's name", "Copier sur les mesures suivantes", name)
    }

    /** The button's whole name is read, and the line keeps its height when it comes: the grid stays under the finger. */
    @Test
    fun theNameIsWholeAndTheLineKeepsItsHeight() {
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (f in sizes) {
            showRoll(l, f, done = false)
            val before = nodes("tuto_notes_left").single().size.height
            written = true
            compose.waitForIdle()
            val after = nodes("tuto_notes_left").single().size.height
            if (after != before) wrong += "$l at $f: $before then $after px high"
            val b = compose.onAllNodes(androidx.compose.ui.test.hasTestTag("tuto_roll_copy")).fetchSemanticsNodes().single()
            val name = b.words()
            val drawn = layouts().filter { it.layoutInput.text.text == name }
            if (drawn.isEmpty() || drawn.any { r -> r.didOverflowHeight || (0 until r.lineCount).any { r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1f } }) wrong += "$l at $f: « $name » is cut"
            if (drawn.any { r -> (0 until r.lineCount - 1).any { i -> r.getLineEnd(i).let { e -> e in 1 until name.length && name[e - 1].isLetter() && name[e].isLetter() && name[e].code < 0x2E80 } } }) wrong += "$l at $f: a word of « $name » is split"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** Seen on a screenshot of the lot at 130 %: the long name left « Basse · mesur… », the bar no longer read. */
    @Test
    fun theBarIsStillReadBesideTheButton() {
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (f in sizes) {
            showRoll(l, f, done = true)
            val line = nodes("tuto_roll_where").single().words()
            if (layouts().filter { it.layoutInput.text.text == line }.let { seen -> seen.isEmpty() || seen.any { r -> r.didOverflowHeight || (0 until r.lineCount).any(r::isLineEllipsized) } }) wrong += "$l at $f: « $line » is cut"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** Four notes to write, one of them out of sight, then one, then none, « Copier », and a note taken back: one height. */
    @Test
    fun theLineNeverMovesFromTheFirstNoteToTheLast() {
        val s = NoteClip.TICKS_PER_STEP
        val asked = listOf(Note(0, s, 48), Note(4 * s, s, 48), Note(8 * s, s, 50), Note(2 * s, s, 96))
        var notes by mutableStateOf(emptyList<Note>())
        var copy by mutableStateOf(false)
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (f in sizes) {
            notes = emptyList(); copy = false
            show(l, f) { Box(Modifier.padding(12.dp)) { com.pocketstudio.ui.NeonCard {
                PianoRoll(NoteClip(steps = 16, notes = notes), emptyList(), -1, PianoRollActions(), hints = asked, trackName = "Basse", copyMotif = if (copy) ({}) else null)
            } } }
            fun height(): Int { compose.waitForIdle(); return nodes("tuto_notes_left").single().size.height }
            val seen = ArrayList<Int>()
            seen += height()
            notes = asked.drop(1); seen += height()
            notes = asked.take(3); seen += height()
            notes = asked; seen += height()
            copy = true; seen += height()
            copy = false; notes = asked.drop(1); seen += height()
            if (seen.toSet().size > 1) wrong += "$l at $f: $seen px high"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** With a short track name or a long one (the words take one line or more), the line keeps its height when the button comes. */
    @Test
    fun theLineKeepsItsHeightWhateverTheTrackName() {
        val asked = Note(0, NoteClip.TICKS_PER_STEP, 48)
        var name by mutableStateOf("")
        var copy by mutableStateOf(false)
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (f in sizes) {
            show(l, f) { Box(Modifier.padding(12.dp)) { com.pocketstudio.ui.NeonCard {
                PianoRoll(NoteClip(steps = 256, notes = if (copy) listOf(asked) else emptyList()), emptyList(), -1, PianoRollActions(), hints = listOf(asked), trackName = name, copyMotif = if (copy) ({}) else null)
            } } }
            for (n in listOf("B", "Basse", "Basse 11", "Basse 1111")) { val seen = ArrayList<Int>(); for (done in listOf(false, true)) {
                name = n; copy = done
                compose.waitForIdle()
                seen += nodes("tuto_notes_left").single().size.height
                if (done) {
                    val said = nodes("tuto_notes_left_text").single().words()
                    if (layouts().filter { it.layoutInput.text.text == said }.let { all -> all.isEmpty() || all.any { r -> r.didOverflowHeight || (0 until r.lineCount).any(r::isLineEllipsized) } }) wrong += "$l at $f: « $said » is cut"
                }
            }
            if (seen.toSet().size > 1) wrong += "$l at $f, « $n »: $seen px high" }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** Further in a long loop, the track under its name in each language: « Baixo · compasso 10/16 » is read beside the button, and the line is as high as at bar 1. */
    @Test
    fun aFarBarIsReadWholeBesideTheButton() {
        val wrong = ArrayList<String>()
        val first = HashMap<String, Int>()
        for ((bar, bars) in listOf(1 to 8, 2 to 8, 1 to 16, 10 to 16)) {
            val asked = Note((bar - 1) * 16 * NoteClip.TICKS_PER_STEP, NoteClip.TICKS_PER_STEP, 48)
            var copy by mutableStateOf(false)
            for (l in Lang.entries) for (f in sizes) {
                copy = false
                show(l, f) { Box(Modifier.padding(12.dp)) { com.pocketstudio.ui.NeonCard {
                    PianoRoll(NoteClip(steps = bars * 16, notes = if (copy) listOf(asked) else emptyList()), emptyList(), -1, PianoRollActions(), hints = listOf(asked), trackName = com.pocketstudio.model.i18n.I18n.t("Basse"), copyMotif = if (copy) ({}) else null)
                } } }
                compose.waitForIdle()
                TutoHints.focusTouched = ++TutoHints.focus // as a touch on the line: the note comes in sight
                compose.mainClock.advanceTimeBy(1_500)
                compose.waitForIdle()
                val before = nodes("tuto_notes_left").single().size.height
                copy = true
                compose.waitForIdle()
                val line = nodes("tuto_roll_where").single().words()
                if ("$bar/$bars" !in line) wrong += "$l at $f: « $line », bar $bar expected"
                if (layouts().filter { it.layoutInput.text.text == line }.let { seen -> seen.isEmpty() || seen.any { r -> r.didOverflowHeight || (0 until r.lineCount).any(r::isLineEllipsized) } }) wrong += "$l at $f: « $line » is cut"
                val after = nodes("tuto_notes_left").single().size.height
                if (after != before) wrong += "$l at $f, bar $bar: $before then $after px high"
                if (first.getOrPut("$l $f $bars") { after } != after) wrong += "$l at $f: ${first["$l $f $bars"]} px at bar 1/$bars, $after at bar $bar/$bars"
            }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
