package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 14, N5 (deep_house Pro, seat lotA/d #103-#105): « Copier la basse une octave plus bas » made the Sub, the step
 * said « Bravo », then « Annuler » took the Sub away and the « Bravo » stayed. Acceptance: « Si j'annule le geste qui
 * a validé, le Bravo disparaît et l'étape redevient à faire. »
 */
class T14N5UndoTrackStepTest {
    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    @Test
    fun undoingTheSubTakesTheStepBack() {
        val target = TutoTarget.of("deep_house")!!
        val s = TutoCourse.of("deep_house")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "bass_sub" }
        val before = upTo("deep_house", "bass_sub")
        val made = TutoChecks.fulfil(TutoChecks.need(s, before, target, null)!!, s, before, target)!!.first
        assertTrue("the button makes the Sub", TutoChecks.done(s, made, target, null))
        assertFalse("kept while the Sub is there", TutoPlay.takenBack(s, made, target))
        assertTrue("« Annuler » (the project before) takes the step back", TutoPlay.takenBack(s, before, target))
    }
}
