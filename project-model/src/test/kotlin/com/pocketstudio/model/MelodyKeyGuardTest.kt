package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Review m16: `above`/`below` never loop for ever on chord tones the scale cannot reach. */
class MelodyKeyGuardTest {
    private val key = MelodyBuilder.Key(Harmony(0, Scale.Major), listOf(0, 3, 4, 0), seventh = false)

    @Test(timeout = 2000)
    fun aToneOutsideTheScaleStopsOneStepAway() {
        // C# is not in C major: the search ends on the next scale step instead of hanging.
        assertEquals(1, key.above(0, setOf(1)))
        assertEquals(-1, key.below(0, setOf(1)))
        assertEquals(1, key.above(0, emptySet()))
    }

    @Test
    fun reachableTonesAreFoundAsBefore() {
        // E (index 2) and G (index 4) above C; G an octave below (index -3).
        assertEquals(2, key.above(0, setOf(4, 7)))
        assertEquals(-3, key.below(0, setOf(7)))
    }
}
