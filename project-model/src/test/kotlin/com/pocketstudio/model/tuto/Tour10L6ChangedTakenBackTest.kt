package com.pocketstudio.model.tuto

import com.pocketstudio.model.tuto.TutoPlay.End
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, lot L6, V1 (tester's G1, « déjà-fait-faux » on the variation steps): a "changed:" step ticked by the user's
 * own change kept its tick once that change was taken back, the panel said « Déjà fait, rien à toucher ». Acceptance:
 * « Une étape « change… » dont on défait le changement redevient à faire, son bouton revient. »
 */
class Tour10L6ChangedTakenBackTest {
    @Test
    fun aChangedStepWhoseChangeIsTakenBackIsToDoAgain() {
        val kept = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            var p = target.blank()
            for (c in TutoCourse.of(style)!!.chaptersFor(level)) {
                for (s in c.steps.filterNot { it.manual || it.listening || it.check == "shared" }) {
                    val from = p
                    val o = TutoPlay.play(s, p, target, level)
                    p = o.project
                    if (o.end != End.Done || !s.check.startsWith("changed:")) continue
                    val start = o.before ?: from
                    val base = TutoPlay.base(s, o.base, start)
                    if (start == o.project || TutoPlay.done(s, start, target, base)) continue
                    seen++
                    if (!TutoPlay.takenBack(s, start, target, base)) kept += "$style $level ${s.id} [${s.check}]"
                }
            }
        }
        assertTrue("nothing played", seen > 20)
        assertTrue("${kept.size} of $seen changed steps keep their tick once taken back\n" + kept.take(40).joinToString("\n"), kept.isEmpty())
    }

    /** A step reached already done (base taken on arrival, nothing changed since) is not « taken back ». */
    @Test
    fun withoutABaseNothingIsTakenBack() {
        val style = TutoCourse.STYLES.first()
        val target = TutoTarget.of(style)!!
        val s = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.first { it.check.startsWith("changed:") }
        assertTrue(!TutoPlay.takenBack(s, target.blank(), target))
    }
}
