package com.pocketstudio.app.tuto

import com.pocketstudio.app.library.libraryCategories
import com.pocketstudio.model.MySounds
import com.pocketstudio.model.PackKits
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, lot CYMBALE-RIDE: the paths of the Cymbal pad (pad 12) as the app reads them.
 * Tutorial drums (D1), a pack's kit (D3) and the library opened from the pad (D4).
 */
class Tour9CymbalPathsTest {
    private fun hits(pattern: String) = pattern.indices.filter { pattern[it] != '.' }.toSet()

    @Test
    fun tutoCymbalLineIsOffTheOpenHat() {
        for (style in listOf("acid_techno", "hard_techno", "trance")) {
            val t = TutoTarget.of(style)!!
            val ride = hits(t.line("ride")!!.pattern)
            val open = hits(t.line("open_hat")!!.pattern)
            assertTrue("$style: no cymbal hit", ride.isNotEmpty())
            assertTrue("$style: cymbal $ride shares the open hat's $open", ride.intersect(open).isEmpty())
        }
    }

    @Test
    fun packKitCymbalPadTakesTheCrashBeforeTheOpenHat() {
        val m = PackManifest(
            id = "p", name = "P",
            sounds = listOf(PackSound("k.wav", "kick", "Kick"), PackSound("oh.wav", "open_hat", "Open hat"), PackSound("cr.wav", "fx", "Crash")),
        )
        assertEquals("cr.wav", PackKits.sounds(m).toMap()[12]?.file)
    }

    @Test
    fun libraryFromTheCymbalPadOpensOnTheRides() {
        assertEquals("ride", MySounds.padKind(12))
        val m = PackManifest(id = "p", name = "P", sounds = listOf(PackSound("oh.wav", "open_hat", "Open hat"), PackSound("r.wav", "ride", "Ride")))
        val sounds = libraryCategories(MySounds.padKind(12), listOf(m)).flatMap { it.options }.mapNotNull { (it.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.file }
        assertTrue("no open hat in the Cymbal pad's library: $sounds", "oh.wav" !in sounds)
        assertTrue("the pack's ride is in it: $sounds", "r.wav" in sounds)
    }
}
