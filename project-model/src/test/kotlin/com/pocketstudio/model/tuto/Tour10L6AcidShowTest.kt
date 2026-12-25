package com.pocketstudio.model.tuto

import com.pocketstudio.model.tuto.TutoPlay.End
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, lot L6, D03 (tour 9, seats 01, 03, 05: ar, ko, ja). Acceptance: « Quand je touche « Montre-moi » sur une
 * étape acid, l'éditeur 303 s'ouvre avec la ligne écrite, et cette ligne valide l'étape. » acid_techno and acidcore's
 * Facile « acid_show » had no spot: « Montre-moi » wrote the line off screen, the 303 editor never opened.
 */
class Tour10L6AcidShowTest {
    @Test
    fun everyAcidStepOpensThe303AndItsLineTicks() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            var p = target.blank()
            for (c in TutoCourse.of(style)!!.chaptersFor(level)) for (s in c.steps.filterNot { it.manual || it.listening || it.check == "shared" }) {
                val o = TutoPlay.play(s, p, target, level)
                p = o.project
                if (s.check != "notes:acid") continue
                seen++
                if (s.spot != TutoTarget.ACID || s.target != TutoTarget.ACID) bad += "$style $level ${s.id}: spot « ${s.spot} », target « ${s.target} » (l'éditeur 303 ne s'ouvre pas)"
                if (o.end != End.Done) bad += "$style $level ${s.id}: la ligne de « Montre-moi » ne la valide pas (${o.end})"
            }
        }
        assertTrue("no acid step found", seen >= 3)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
