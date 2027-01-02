package com.pocketstudio.model.tuto

import com.pocketstudio.model.tuto.TutoPlay.End
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, series 4, robot sweep « deja-fait-faux » (381 simple, 336 pro): a ticked step whose work is taken back (Annuler,
 * the notes erased) kept its tick, the panel said « rien à toucher » while the step was no longer done. Acceptance:
 * « Une étape dont on défait le travail redevient à faire, son bouton revient. » Every course played in order: for each
 * step that asks a gesture, the project as it was before the step, when the step is not done there, reads « à refaire ».
 */
class T9S4TutoUndoneWhenTakenBackTest {
    @Test
    fun aGestureStepWhoseWorkIsTakenBackIsToDoAgain() {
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
                    if (o.end != End.Done || s.check.startsWith("changed:") || !TutoPlay.asksAGesture(s)) continue
                    val start = o.before ?: from
                    if (start == o.project || TutoPlay.done(s, start, target, TutoPlay.base(s, o.base, start))) continue
                    seen++
                    if (!TutoPlay.takenBack(s, start, target)) kept += "$style $level ${s.id} [${s.check}]"
                }
            }
        }
        assertTrue("nothing played", seen > 100)
        assertTrue("${kept.size} of $seen steps keep their tick once their work is taken back\n" + kept.take(40).joinToString("\n"), kept.isEmpty())
    }
}
