package com.pocketstudio.model

import kotlin.random.Random
import org.junit.Assert.assertEquals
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
}
