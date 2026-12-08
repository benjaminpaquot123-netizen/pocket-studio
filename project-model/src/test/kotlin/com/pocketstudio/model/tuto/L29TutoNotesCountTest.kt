package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29-TUTO-3, TUTOB-25 (tour 9, seats t9-0x: text says 8 notes, the counter says 6 or 9; it says notes left on a step
 * already « Réussi »): « Quand je pose une note, je vois le compteur baisser d'une note, le même nombre que la consigne. »
 * Every style and level, the course replayed: a note step that counts N notes shows N dotted notes left on arrival,
 * and none left once the step is done.
 */
class L29TutoNotesCountTest {
    private val count = Regex("""(\d+) notes(?! reviennent)|les (\d+) de la mesure""")

    /** Every count the text says (« les 3 notes … et les 2 de la mesure 4 »: 5). */
    private fun said(text: String): Int? = count.findAll(text).map { m -> m.groupValues.drop(1).first { it.isNotEmpty() }.toInt() }
        .toList().takeIf { it.isNotEmpty() }?.sum()

    private fun left(s: TutoStep, p: com.pocketstudio.model.Project, target: TutoTarget): Int? {
        val (id, ghosts) = TutoChecks.ghostNotes(s, p, target) ?: return null
        val have = TutoChecks.sceneNotes(p, p.scene, id).map { it.pitch to it.start }.toSet()
        return ghosts.count { (it.pitch to it.start) !in have }
    }

    @Test
    fun theNotesCountedAreTheNotesLeft() {
        val bad = ArrayList<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val course = TutoCourse.of(style) ?: continue
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.entries) {
                var p = target.blank()
                for (s in course.chaptersFor(level).flatMap { it.steps }) {
                    val done = TutoChecks.done(s, p, target)
                    val said = said(s.textFor(level))
                    // « Copier » offered first (« Motif posé ! « Copier » remplit la suite. »): the count is read once it is done.
                    var q = p
                    repeat(4) {
                        val need = TutoChecks.need(s, q, target)
                        if (need is TutoNeed.Copy && left(s, q, target) == 0) q = TutoChecks.fulfil(need, s, q, target, level)?.first ?: q
                    }
                    val n = left(s, q, target)
                    if (!done && said != null && n != null) {
                        checked++
                        if (n != said) bad += "$style ${level.name} ${s.id}: says $said notes, $n dotted left"
                    }
                    if (!done) p = TutoChecks.show(s, p, target) ?: p
                    val after = left(s, p, target)
                    if (TutoChecks.done(s, p, target) && after != null && after > 0)
                        bad += "$style ${level.name} ${s.id}: done, still $after dotted left"
                }
            }
        }
        assertTrue("no counted step met", checked > 0)
        assertTrue("${bad.size} counts off:\n" + bad.take(80).joinToString("\n"), bad.isEmpty())
    }
}
