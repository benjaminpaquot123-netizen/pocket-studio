package com.pocketstudio.model

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a line keeps the length of its bar, whatever the metre. Red on the frozen code. */
class Cherche18RythmeModelLongueurTest {
    /** « Générer » on a 303 line of [length] steps, in a project the assistant made in [style]. */
    private fun generated(style: String, beats: Int, length: Int): Int =
        WizardAcid.generateFor(Project(name = style, beatsPerBar = beats, acid = AcidPattern(length = length)), Random(1)).length

    private val twoBarStyle = StarterWizard.STYLES.first { AcidGenerator.Feel.forStyle(it.id).phraseBars >= 2 }.name

    @Test
    fun oneBarOfFiveFourStaysOneBar() = assertEquals(20, generated(twoBarStyle, 5, 20))

    @Test
    fun twoBarsOfThreeFourStayTwoBars() = assertEquals(24, generated(twoBarStyle, 3, 24))

    @Test
    fun control_oneBarOfFourFourStaysOneBar() = assertEquals(16, generated(twoBarStyle, 4, 16))

    @Test
    fun control_twoBarsOfFourFourStayTwoBars() = assertEquals(32, generated(twoBarStyle, 4, 32))

    private fun heard(barSteps: Int): Int =
        Transcription.toClip(listOf(HeardNote(0.0, 1.4, 60, .8f)), 120.0, base = NoteClip(steps = barSteps)).steps

    @Test
    fun aHummedBarOfThreeFourIsOneBar() = assertEquals(12, heard(12))

    @Test
    fun control_aHummedBarOfFourFourIsOneBar() = assertEquals(16, heard(16))
}
