package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * CHERCHE-18, zone « rythme »: a ready-made 303 sound chosen before writing the line, then the project
 * reopened. Red on the frozen code.
 */
class Cherche18RythmeAcideBulleTest {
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
}
