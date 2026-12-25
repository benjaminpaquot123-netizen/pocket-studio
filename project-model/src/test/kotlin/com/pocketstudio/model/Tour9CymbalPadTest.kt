package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 9, lot CYMBALE-RIDE: the Cymbal pad (pad 12) was treated as a second open hat.
 * D3 « Le pad Cymbale d'un kit de pack prend une ride, puis une crash/cymbale ; un charleston ouvert
 * seulement s'il n'y a rien d'autre. »
 * D4 « Ouvrir la bibliothèque depuis le pad Cymbale montre d'abord les rides/cymbales, pas les charlestons ouverts. »
 */
class Tour9CymbalPadTest {
    private fun pack(vararg s: PackSound) = PackManifest(id = "p", name = "P", sounds = s.toList())
    private fun cymbal(m: PackManifest) = PackKits.sounds(m).toMap()[12]

    @Test
    fun aPackRideGoesOnTheCymbalPad() {
        val m = pack(PackSound("k.wav", "kick", "Kick"), PackSound("oh.wav", "open_hat", "Open hat"), PackSound("r.wav", "ride", "Ride"))
        assertEquals("r.wav", cymbal(m)?.file)
    }

    @Test
    fun withoutARideTheCymbalPadTakesACrashBeforeAnOpenHat() {
        val m = pack(
            PackSound("k.wav", "kick", "Kick"), PackSound("oh.wav", "open_hat", "Open hat"),
            PackSound("fx1.wav", "fx", "Riser"), PackSound("cr.wav", "fx", "Crash 1"),
        )
        assertEquals("cr.wav", cymbal(m)?.file)
        // The fx pad still takes the pack's fx, not the crash the Cymbal pad already holds.
        assertEquals("fx1.wav", PackKits.sounds(m).toMap()[15]?.file)
    }

    @Test
    fun anOpenHatOnlyWhenThereIsNothingElse() {
        val m = pack(PackSound("k.wav", "kick", "Kick"), PackSound("oh.wav", "open_hat", "Open hat"))
        assertEquals("oh.wav", cymbal(m)?.file)
    }

    @Test
    fun withoutACymbalTwoOpenHatsStayAsBefore() {
        // Fresh review: pad 6 keeps the pack's first open hat, the Cymbal pad the second (as before the lot).
        val m = pack(PackSound("k.wav", "kick", "Kick"), PackSound("oh1.wav", "open_hat", "Open hat 1"), PackSound("oh2.wav", "open_hat", "Open hat 2"))
        val s = PackKits.sounds(m).toMap()
        assertEquals("oh1.wav", s[6]?.file)
        assertEquals("oh2.wav", s[12]?.file)
    }

    @Test
    fun aCrashAloneInItsKindIsNotTakenAgainByAnotherPad() {
        val m = pack(PackSound("k.wav", "kick", "Kick"), PackSound("cr.wav", "fx", "Crash"), PackSound("p.wav", "perc", "Perc"))
        val s = PackKits.sounds(m).toMap()
        assertEquals("cr.wav", s[12]?.file)
        assertEquals(listOf(12), s.filterValues { it.file == "cr.wav" }.keys.toList())
    }

    @Test
    fun theCymbalPadsLibraryOpensOnTheCymbals() {
        assertEquals("ride", MySounds.padKind(12))
        assertEquals("open_hat", MySounds.padKind(6))
    }
}
