package com.pocketstudio.model.tuto

import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L01, SONS-49 (afro house, Pro, zh: « Em9 deux mesures, puis Am7 et Gmaj7 » and the grid seemed to say something
 * else). Acceptance: quand le tuto demande un Am7 en mesure 3, les pointillés forment un Am7 et mon Am7 compte. The
 * dotted chords are the named ones bar after bar, the Pro text names their notes (the check reads the dotted voicing,
 * as amapiano's, house's and uk garage's texts already say), and that Am7 written ticks the step.
 */
class L01AfroAm7Test {
    private val names = listOf("Do", "Do♯", "Ré", "Mi♭", "Mi", "Fa", "Fa♯", "Sol", "Sol♯", "La", "Si♭", "Si")

    @Test
    fun theAm7OfBar3IsDottedNamedAndCounts() {
        val t = TutoTarget.of("afro_house")!!
        val bar = 16 * NoteClip.TICKS_PER_STEP
        val dotted = t.roleNotes("pad")!!.notes.groupBy { it.start / bar }.toSortedMap().values.map { ns -> ns.sortedBy { it.pitch }.map { it.pitch } }
        val classes = dotted.take(4).map { it.map { p -> p % 12 }.toSet() }
        assertEquals("Em9, Em9, Am7, Gmaj7", listOf(setOf(4, 7, 11, 2, 6), setOf(4, 7, 11, 2, 6), setOf(9, 0, 4, 7), setOf(7, 11, 2, 6)), classes)
        val step = TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "pad_do" }
        val text = step.textFor(TutoLevel.Pro)
        for ((chord, notes) in listOf("Em9" to dotted[0], "Am7" to dotted[2], "Gmaj7" to dotted[3])) {
            val said = "$chord (" + notes.joinToString(" ") { names[it % 12] } + ")"
            assertTrue("the Pro text names the dotted $said: $text", said in text)
        }
        var p = t.blank()
        for (s in TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == "pad_do") break
            if (!TutoChecks.done(s, p, t)) p = TutoChecks.show(s, p, t) ?: p
        }
        assertTrue("the dotted chords written tick the step", TutoChecks.done(step, TutoChecks.show(step, p, t)!!, t))
    }
}
