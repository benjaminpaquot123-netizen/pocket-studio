package com.pocketstudio.model.tuto

import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L33, REV-201 / LOT-AUDIT-1-5: the club courses with a bass line had no Pro « pompe » step (no sidechain on the bass).
 * Acceptance: l'étape « pompe » du tuto des styles club se valide comme décrit : the Pompe on the Basse (and on the
 * Sub when the course makes one) ticks the step, the song without it does not.
 */
class L33ClubPumpStepTest {
    private val club = listOf("techno", "detroit", "minimal", "retro_techno", "trance", "speed_garage", "uk_garage")

    @Test
    fun everyClubCourseWithABassPumpsIt() {
        for (style in club) {
            val course = TutoCourse.of(style)!!
            val steps = course.chapters.flatMap { it.steps }
            val pump = steps.singleOrNull { it.check == "insert:PUMP" }
            assertTrue("$style: no « pompe » step", pump != null)
            val roles = pump!!.target.split(',').map(String::trim)
            assertTrue("$style: the pump misses the Basse", "bass" in roles)
            if (steps.any { it.check == "track:sub" }) assertTrue("$style: the pump misses the Sub", "sub" in roles)
            val target = TutoTarget.of(style)!!
            // The example without any Pompe: the step is to do, « Je le fais » does it, and it ticks.
            val none = Insert(EffectType.NONE.ordinal)
            val bare = target.song.let { s ->
                s.copy(mixer = s.mixer.copy(channels = s.mixer.channels.map { c -> c.copy(inserts = c.inserts.map { if (it.effect == EffectType.PUMP) none else it }) }))
            }
            assertFalse("$style: ticked with no Pompe", TutoChecks.done(pump, bare, target))
            val shown = TutoChecks.show(pump, bare, target)
            assertTrue("$style: « Je le fais » does nothing", shown != null)
            assertTrue("$style: does not tick with the Pompe on", TutoChecks.done(pump, shown!!, target))
        }
    }
}
