package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L01, TUTOB-24 (tour 9, t9-20: « tippe auf die 3 langen gestrichelten Noten in Takt 1 und 2 », the third out of
 * the screen on the right, no sign; t9-40: one note out of sight, guess). Acceptance: quand il me reste des notes à
 * poser, la grille me les montre ou une flèche me dit où aller. The line counts every dotted note left; with some in
 * sight and one more out of the time in sight, it points to it ([TutoRollHint.further]); a touch first lights a note in
 * sight (the view does not go back and forth), and once those are laid, brings the far one whole into sight
 * ([TutoRollHint.brought]) and lights it ([TutoRollHint.lit]).
 */
class L01NotesLeftOutOfSightPointedTest {
    private val step = 40f
    private val row = 30f
    private val high = 96
    private val tick = NoteClip.TICKS_PER_STEP

    /** Rows 44..55 in sight, [steps] sixteenths wide from [from]. */
    private fun view(from: Int, steps: Int) = TutoRollView(from * step, (from + steps) * step, (high - 55) * row, (high - 43) * row, step, row, high)

    private fun TutoRollView.moved(d: Pair<Float, Float>) = copy(left = left + d.first, right = right + d.first, top = top + d.second, bottom = bottom + d.second)

    private fun check(name: String, left: List<Note>, v: TutoRollView, way: TutoWay, far: Note, bad: MutableList<String>) {
        assertTrue("$name: the test checks nothing (no note in sight)", left.any { TutoRollHint.inTime(it, v) && TutoRollHint.inRows(it, v) })
        assertTrue("$name: the test checks nothing (the far note in sight)", !TutoRollHint.inTime(far, v))
        val said = TutoRollHint.way(left, v, 16) ?: TutoRollHint.also(left, v, 16) ?: TutoRollHint.further(left, v, 16)
        if (said != way) bad += "$name: the line points $said, the note left is $way"
        val first = TutoRollHint.lit(left, v, 16)
        if (first == null || !TutoRollHint.inTime(first, v.moved(TutoRollHint.brought(left, v, 16)))) bad += "$name: a touch lights no note in sight"
        val rest = left.filter { !(TutoRollHint.inTime(it, v) && TutoRollHint.inRows(it, v)) }
        val now = v.moved(TutoRollHint.brought(rest, v, 16))
        if (!TutoRollHint.inTime(far, now) || !TutoRollHint.inRows(far, now)) bad += "$name: once the notes in sight are laid, a touch leaves the far note out of sight"
        if (TutoRollHint.lit(rest, v, 16) != far) bad += "$name: the note lit is not the one gone to"
    }

    @Test
    fun aNoteOutOfTheTimeInSightIsPointedTo() {
        val bad = ArrayList<String>()
        // t9-20: three long notes, bars 1 and 2; the roll shows bar 1 only (a 16-sixteenth width).
        val three = listOf(Note(0, 4 * tick, 48), Note(8 * tick, 4 * tick, 50), Note(16 * tick, 4 * tick, 52))
        check("bar 2 to the right", three, view(0, 16), TutoWay.Later, three[2], bad)
        // The same bar wider than the screen: its last note out on the right while the first ones are in sight.
        val one = listOf(Note(0, tick, 48), Note(2 * tick, tick, 50), Note(13 * tick, tick, 52))
        check("same bar to the right", one, view(0, 8), TutoWay.Later, one[2], bad)
        // Scrolled past a note left behind.
        val behind = listOf(Note(0, tick, 48), Note(10 * tick, tick, 50), Note(12 * tick, tick, 52))
        check("left behind", behind, view(8, 8), TutoWay.Earlier, behind[0], bad)
        assertTrue("${bad.size} notes left with no sign:\n" + bad.joinToString("\n"), bad.isEmpty())
        // Every one in sight: no arrow.
        assertEquals(null, TutoRollHint.further(three.take(2), view(0, 16), 16))
    }
}
