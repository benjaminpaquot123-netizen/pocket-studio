package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** N-1-62-1: « Je choisis « Bulle » sur la 303, je bouge un autre bouton sans rien écrire, je rouvre le projet : le volume n'a pas changé. » */
class P11BulleTest {
    private val bulle = SoundLibrary.withAcidPreset(SoundLibrary.ACID.first { it.name == "Bulle" }.sound, AcidSound())
    private fun of(sound: AcidSound) = Project(acid = AcidPattern(sound = sound)).sanitized()
    private fun reopened(p: Project) = ProjectJson.decode(ProjectJson.encode(p))

    @Test
    fun aKnobTurnedOnBulleKeepsItsVolumeWhenReopened() {
        val level = bulle.values().lastIndex
        for (i in bulle.values().indices.filter { it != level }) for (v in listOf(0f, 0.25f, 0.55f, 1f)) {
            val p = of(bulle.with(i, v))
            assertEquals("knob $i at $v", p.acid.sound, reopened(p).acid.sound)
        }
    }

    /** Half of its knobs put back where the 303 starts: still « Bulle » as much as the 303, its volume does not jump. */
    @Test
    fun threeKnobsPutBackKeepItsVolume() {
        val start = AcidSound().values()
        val turned = bulle.values().indices.filter { it != bulle.values().lastIndex && bulle.values()[it] != start[it] }
        assertEquals("witness", 6, turned.size)
        for (a in turned) for (b in turned.filter { it > a }) for (c in turned.filter { it > b }) {
            val s = listOf(a, b, c).fold(bulle) { x, i -> x.with(i, start[i]) }
            assertEquals("knobs $a $b $c", s, reopened(of(s)).acid.sound)
        }
    }

    /** Another part's 303 too, and opened again and again. */
    @Test
    fun inAnotherPartAndReopenedTwice() {
        val sound = bulle.copy(cutoff = 0.5f)
        val p = Project(scenes = listOf(Scene("A"), Scene("B", DrumPattern().setHit(0, 0, true), acid = AcidPattern(sound = sound))), scene = 0).sanitized()
        assertEquals(sound, reopened(reopened(p)).allScenes[1].acid.sound)
    }

    /** Control: a 303 of before the calibration, silent, one knob turned by hand, is still brought to the calibrated volume. */
    @Test
    fun control_anOldSilentSoundIsStillCalibrated() {
        for (s in listOf(AcidSound(), AcidSound(cutoff = 0.9f), AcidSound(resonance = 0.2f), AcidSound(decay = 0.15f), AcidSound(drive = 0.6f)))
            assertEquals(AcidSound.DEFAULT_LEVEL, reopened(of(s.copy(level = AcidSound.OLD_LEVEL))).acid.sound.level, 0f)
        // Another ready-made sound of that time, as far from « Bulle » as from the start.
        for (s in SoundLibrary.ACID.map { it.sound }.filter { it != bulle && it.level != AcidSound.OLD_LEVEL })
            assertEquals("$s", AcidSound.DEFAULT_LEVEL, reopened(of(s.copy(level = AcidSound.OLD_LEVEL))).acid.sound.level, 0f)
    }

    /** A project already saved opens the same, whatever its 303 plays; once calibrated, it does not move any more. */
    @Test
    fun aSavedProjectOpensTheSame() {
        val written = AcidPattern().steps.toMutableList().also { it[0] = AcidStep(gate = true) }
        for (s in SoundLibrary.ACID.map { it.sound } + AcidSound(level = AcidSound.OLD_LEVEL)) {
            val p = Project(acid = AcidPattern(steps = written, sound = s)).sanitized()
            assertEquals(p, reopened(p))
            val once = reopened(of(s))
            assertEquals(once, reopened(once))
        }
    }
}
