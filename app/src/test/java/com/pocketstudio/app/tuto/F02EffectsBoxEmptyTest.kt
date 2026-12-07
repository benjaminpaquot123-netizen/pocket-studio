package com.pocketstudio.app.tuto

import com.pocketstudio.model.EffectType
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * F02, DIALOG-07 (tour 9, seat t9-33, house Pro, step « bass_pump »): the Sub's effects box opened with « 1. Pompe »
 * already in it, before the user had put anything there. Every course, every level: when a step asks to put an
 * effect on a track, the course before it (each earlier step shown, as « Montre-moi » lays it) has not put that
 * effect there already: the box is empty of it until the user puts it.
 */
class F02EffectsBoxEmptyTest {
    @Test(timeout = 60_000)
    fun noStepFindsItsEffectAlreadyThere() {
        val wrong = mutableListOf<String>()
        var subPumps = 0
        for (style in TutoCourse.STYLES) {
            val course = TutoCourse.of(style) ?: continue
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.entries) {
                var p = target.blank()
                for (step in course.chaptersFor(level).flatMap { it.steps }) {
                    if (step.check.startsWith("insert:")) {
                        val effect = EffectType.entries.firstOrNull { it.name == step.check.substringAfter(':') }
                        val chs = TutoChecks.channelsToDo(step, p)
                        val already = step.target.split(',').map(String::trim).filter { it.isNotEmpty() }.mapNotNull { role ->
                            TutoChecks.stripOf(p, role)?.takeIf { ch -> ch !in chs && p.mixer.channels.getOrNull(ch)?.inserts?.any { it.effect == effect } == true }?.let { role }
                        }
                        if (effect == EffectType.PUMP && "sub" in step.target && TutoChecks.stripOf(p, "sub") in chs) subPumps++
                        if (already.isNotEmpty()) wrong += "$style/$level/${step.id}: ${step.check} already on $already"
                    }
                    p = runCatching { TutoChecks.show(step, p, target, level) }.getOrNull() ?: p
                }
            }
        }
        assertTrue("the seat's step (a Sub made, its pump still to put) is among those checked", subPumps > 0)
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
