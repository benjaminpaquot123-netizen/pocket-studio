package com.pocketstudio.model.tuto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N11: what the tutorial's steps ask is what they accept. */
class C18tN11ModeleTest {

    // Point 1: « Le chapitre 1 demande un tempo et valide ce tempo-là. »
    @Test
    fun leTempoDemandeEstCeluiQuiValide() {
        val refused = ArrayList<String>()
        var read = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filter { it.check == "tempo" }) {
                val asked = Regex("""(\d{2,3})\s*BPM""").findAll(s.textFor(level)).map { it.groupValues[1].toDouble() }.toList()
                if (asked.isEmpty()) continue
                read++
                if (!TutoChecks.done(s, target.blank().copy(tempoBpm = asked.first()), target)) refused += "$style/$level: ${asked.first()} asked, ${target.style.bpm} accepted"
            }
        }
        assertTrue("tempo steps read: $read", read >= TutoCourse.STYLES.size)
        assertEquals(emptyList<String>(), refused)
    }

    /** The course names one tempo from its first step to its last (the song's length in minutes comes from it). */
    @Test
    fun leCoursAcidNeParleQueDeSonTempo() {
        val target = TutoTarget.of("acid_house")!!
        val said = TutoLevel.entries.flatMap { l -> TutoCourse.of("acid_house")!!.chaptersFor(l).flatMap { it.steps } }
            .flatMap { listOf(it.textFor(TutoLevel.Facile), it.textFor(TutoLevel.Pro), it.why.orEmpty()) }
            .flatMap { t -> Regex("""(\d{2,3}) BPM""").findAll(t).map { it.groupValues[1].toInt() } }.toSet()
        assertEquals(setOf(target.style.bpm.toInt()), said)
    }
}
