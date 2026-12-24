package com.pocketstudio.model

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-75 (C18-rythme-179): « Générer » changes the notes, never the line's length, whatever the metre. */
class C18t75AcidLengthTest {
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

    @Test
    fun aBarAndAHalfStaysAsLongAsItIs() = assertEquals(24, generated(twoBarStyle, 4, 24))

    /** Every metre and length, with a key and without: the length is kept, the line is well formed. */
    @Test
    fun noLengthChangesInAnyMetre() {
        for (beats in 2..7) for (length in 1..AcidPattern.MAX_STEPS) for (harmony in listOf(Harmony(), Harmony(root = 9, scale = Scale.Minor))) {
            val made = WizardAcid.generateFor(Project(name = twoBarStyle, beatsPerBar = beats, harmony = harmony, acid = AcidPattern(length = length)), Random(length))
            assertEquals("$beats/4, $length steps", length, made.length)
            assertTrue("$beats/4, $length steps", made.sanitized() == made)
        }
    }

    /** In 3/4 the phrase answers after the song's bar: the second bar starts as the first one. */
    @Test
    fun thePhraseCountsByTheSongsBar() {
        val made = WizardAcid.generateFor(Project(name = twoBarStyle, beatsPerBar = 3, acid = AcidPattern(length = 24, density = 1f)), Random(1))
        assertEquals(made.steps.subList(0, 6), made.steps.subList(12, 18))
    }
}
