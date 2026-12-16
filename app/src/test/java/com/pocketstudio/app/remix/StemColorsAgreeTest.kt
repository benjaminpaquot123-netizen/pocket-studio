package com.pocketstudio.app.remix

import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.separation.Demucs
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Lot REMIX-RETOUCHES, R3 (audit remix 12-15, § 6.1): « La Voix a la même couleur dans le tableau et dans la découpe ; la
 * Batterie aussi. » The board takes its colours from SoundLooks; the cut's chips and curves must take the same.
 */
class StemColorsAgreeTest {
    @Test
    fun eachStemHasOneColour() {
        val family = mapOf("vocals" to "voix", "drums" to "batterie", "bass" to "basse")
        Demucs.STEMS.forEachIndexed { i, name ->
            val want = SoundLooks.of(family[name] ?: "claviers").color
            assertEquals("« ${StemStore.label(name)} » has two colours", want, cutStemColor(i))
        }
    }
}
