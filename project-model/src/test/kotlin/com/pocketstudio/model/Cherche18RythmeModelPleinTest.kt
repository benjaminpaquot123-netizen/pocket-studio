package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: an ending with no curve left, an old version's effect curve, a remix piece moved past the first beat. */
class Cherche18RythmeModelPleinTest {
    private fun song(): Project = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().copy(song = listOf(SongPart(0, 4), SongPart(0, 4)))

    /** [n] song curves, none on the whole mix's volume. */
    private fun withCurves(n: Int): Project {
        val targets = (0 until 8).flatMap { ch -> listOf(AutoTarget(AutoTarget.SEND, ch, 0), AutoTarget(AutoTarget.SEND, ch, 1)) }
        return song().copy(automation = targets.take(n).map { AutomationLane(it, mode = AutomationLane.SONG).withSongPoint(0, 0.2f) }).sanitized()
    }

    private fun endsFadedOrUntouched(p: Project) {
        val q = p.withEnding()
        if (q.song.size == p.song.size) return
        val lane = q.automation.firstOrNull { it.target == AutoTarget.masterVolume() }
        assertTrue("an ending of ${q.songBars - p.songBars} bars added, without its fade", lane != null)
        assertEquals(PartIntents.FADE_FLOOR, lane!!.songCurve(q.songBars * lane.pointsPerBar(q.beatsPerBar)).last(), 0.01f)
    }

    @Test
    fun control_anEndingWithACurveLeftFades() {
        val p = withCurves(15)
        assertEquals(15, p.automation.size)
        assertEquals(p.song.size + 1, p.withEnding().song.size)
        endsFadedOrUntouched(p)
    }

    @Test
    fun anEndingWithSixteenCurvesFadesOrIsRefused() {
        val p = withCurves(16)
        assertEquals(AutomationLane.MAX_LANES, p.automation.size)
        endsFadedOrUntouched(p)
    }

    private fun Project.withEffect(type: EffectType) = copy(
        mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == 2) c.copy(inserts = c.inserts.mapIndexed { s, x -> if (s == 1) Insert(type.ordinal, type.defaults) else x }) else c }),
    )

    private val filterCurve = AutoTarget(AutoTarget.INSERT_PARAM, 2, 1, 0)

    private fun kept(): Project = song().withEffect(EffectType.FILTER)
        .copy(automation = listOf(AutomationLane(filterCurve, mode = AutomationLane.SONG, songValues = listOf(0.1f, 0.9f)))).sanitized()
        .withVersionKept(SongVersion.BEFORE_TAKE, 1)

    @Test
    fun control_aVersionBringsBackTheCurveOfTheSameEffect() =
        assertTrue(kept().copy(automation = emptyList()).restoreVersion(0, 2).automation.any { it.target == filterCurve })

    @Test
    fun aVersionLeavesTheEffectThatReplacedTheOldOneAlone() {
        val before = kept()
        val changed = before.withEffect(EffectType.CHORUS).withoutStaleInsertLanes(before)
        assertTrue("the filter's curve left with it", changed.automation.isEmpty())
        val back = changed.restoreVersion(0, 2)
        assertEquals("the chorus is still there", EffectType.CHORUS.ordinal, back.mixer.insertAt(2, 1)?.type)
        assertTrue("the filter's old curve moves the chorus", back.automation.none { it.target == filterCurve })
    }
}
