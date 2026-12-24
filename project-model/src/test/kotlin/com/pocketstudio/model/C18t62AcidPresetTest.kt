package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-62, C18-rythme-446: a ready-made 303 sound chosen before writing the line, then the project reopened. */
class C18t62AcidPresetTest {
    private fun chosen(name: String, steps: List<AcidStep> = AcidPattern().steps): Project {
        val sound = SoundLibrary.ACID.first { it.name == name }.sound
        return Project(acid = AcidPattern(steps = steps, sound = SoundLibrary.withAcidPreset(sound, AcidSound()))).sanitized()
    }

    private fun reopened(p: Project) = ProjectJson.decode(ProjectJson.encode(p))

    @Test
    fun aReadyMadeSoundKeepsItsVolumeWhenTheProjectIsReopened() {
        val p = chosen("Bulle")
        assertEquals(p.acid.sound.level, reopened(p).acid.sound.level, 0f)
    }

    @Test
    fun control_theOtherReadyMadeSoundsKeepTheirs() = SoundLibrary.ACID.filter { it.name != "Bulle" }.forEach {
        val p = chosen(it.name)
        assertEquals(it.name, p.acid.sound.level, reopened(p).acid.sound.level, 0f)
    }

    @Test
    fun control_withALineWrittenItKeepsIt() {
        val p = chosen("Bulle", AcidPattern().steps.toMutableList().also { it[0] = AcidStep(gate = true) })
        assertEquals(p.acid.sound.level, reopened(p).acid.sound.level, 0f)
    }

    /** Tuned by the user, and in a part that is not shown: still « Bulle ». */
    @Test
    fun itsTuningAndTheOtherPartsToo() {
        val sound = chosen("Bulle").acid.sound.copy(tuning = 0.6f)
        val p = Project(scenes = listOf(Scene("A"), Scene("B", DrumPattern().setHit(0, 0, true), acid = AcidPattern(sound = sound))), scene = 0).sanitized()
        assertEquals(sound, reopened(p).allScenes[1].acid.sound)
    }

    /** A 303 of before the calibration, turned by hand, is still brought down. */
    @Test
    fun control_anOldSilentSoundIsStillCalibrated() {
        val p = Project(acid = AcidPattern(sound = AcidSound(cutoff = 0.9f, level = AcidSound.OLD_LEVEL))).sanitized()
        assertEquals(AcidSound.DEFAULT_LEVEL, reopened(p).acid.sound.level, 0f)
    }
}
