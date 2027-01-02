package com.pocketstudio.model.lotb

import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * SONS-29: « Quand le tuto montre l'accord pointillé de la mesure 2, il est au même temps qu'en mesure 1 ». The gabber
 * pad's phrase held its second chord on step 24 (the third beat of bar 2) while the first sat on step 0 (bar 1's
 * first beat): each bar's chord starts on the same beat of its bar.
 */
class Sons29GabberChordSameBeatTest {
    @Test
    fun theGabberPadChordStartsOnTheSameBeatInEveryBar() {
        val course = TutoCourse.of("gabber")!!
        val pad = course.lines.getValue("pad")
        val starts = pad.trim().split(Regex("\\s+")).map { it.substringBefore(':').toInt() }
        val byBar = starts.groupBy { it / 16 }.mapValues { (_, s) -> s.map { it % 16 } }
        assertEquals("one chord per bar over the phrase's bars: $pad", course.lineBars.getValue("pad"), byBar.size)
        assertEquals("each bar's chord starts on the same step of its bar: $pad", 1, byBar.values.flatten().toSet().size)
    }

    /** Bar 2 stays written by hand: were it bar 1's exact copy, one « Copier » would tick the Facile step pad_2 on arrival. */
    @Test
    fun theGabberPadSecondBarIsNotACopyOfTheFirst() {
        val pad = TutoCourse.of("gabber")!!.lines.getValue("pad")
        val bars = TutoChecks.lineBars(TutoTarget.parseLine(pad, 0.85f))
        assertEquals("two bars: $pad", 2, bars.size)
        assertNull("bar 2 is not a copy of bar 1: $pad", bars[1].from)
        assertNull("bar 2 shares no note with bar 1: $pad", bars[1].partial)
    }
}
