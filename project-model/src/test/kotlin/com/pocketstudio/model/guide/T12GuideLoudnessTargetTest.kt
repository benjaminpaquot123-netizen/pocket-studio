package com.pocketstudio.model.guide

import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.LoudnessTargets
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.TargetChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * T12-05 (guide part): « Le guide annonce la même cible de volume que le mix et le partage. » The
 * Guide's « master.headroom » fact reads [LoudnessTargets.of] (a pro target, Apple or free, and the
 * course's style for a song without one), as the mix and the share do.
 */
class T12GuideLoudnessTargetTest {
    private fun target(p: Project, courseStyle: String? = null): Float? =
        GuideFacts.of(p, courseStyle).list.first { it.id == "master.headroom" }.values.getOrNull(1)

    @Test
    fun anAppleTargetIsTheOneTheGuideAnnounces() {
        val p = Project(name = "Apple").let { it.copy(mixer = LoudnessTargets.choose(it.mixer, TargetChoice.APPLE)) }
        assertEquals(-16f, LoudnessTargets.of(p)!!, 0.01f)
        assertEquals(LoudnessTargets.of(p)!!, target(p)!!, 0.01f)
    }

    @Test
    fun aFreeTargetIsTheOneTheGuideAnnounces() {
        val p = Project(name = "Libre").let { it.copy(mixer = LoudnessTargets.choose(it.mixer, TargetChoice.FREE, -11f)) }
        assertEquals(-11f, target(p)!!, 0.01f)
    }

    @Test
    fun aSongWithoutStyleTakesTheCourseStyleAsTheMixDoes() {
        val p = Project(name = "Cours").let { it.copy(mixer = it.mixer.copy(target = LoudnessTarget.CLUB)) }
        val style = StarterWizard.STYLES.map { it.id }.firstOrNull { LoudnessTargets.of(p, it) != LoudnessTargets.of(p, null) }
        assertNotNull("a style whose club target differs", style)
        assertEquals(LoudnessTargets.of(p, style)!!, target(p, style)!!, 0.01f)
        assertEquals(LoudnessTargets.of(p, style)!!, GuideAnalyzer.analyze(p, courseStyle = style).facts.first { it.id == "master.headroom" }.values[1], 0.01f)
    }
}
