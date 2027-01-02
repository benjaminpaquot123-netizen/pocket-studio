package com.pocketstudio.app

import com.pocketstudio.app.audio.PadBounce
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-05 (C18-live-88): « Coup » pads in a take, as they were heard. */
class C18t05CoupsTest {
    private val hit = LiveClip("h.wav", "Klaxon", beats = 1, oneShot = true)

    /** A sound of 3 beats at 120, 1000 frames a second (a beat = 500), tapped at the given steps. */
    private fun render(vararg at: Double): FloatArray {
        val clips = listOf(hit)
        val spans = LivePadTake.spans(clips, emptySet(), at.map { LivePadTake.Tap(0, it) }, 0, 16, 4)
        return PadBounce.render(spans, clips, mapOf(0 to Pcm(FloatArray(1500) { 0.5f }, 1, 1000)), 0, 16, 120.0, 1000)!!.data
    }

    /** A long hit tapped again while it rings starts over, as the engine plays it: it is not added to itself. */
    @Test
    fun aLongHitTappedAgainStartsOverInTheTake() {
        val out = render(0.0, 3.0)
        assertEquals("the second hit, heard alone", 0.5f, out[750], 1e-4f)
    }

    /** The witness: tapped once it has ended, each hit is heard at its own level. */
    @Test
    fun hitsFarApartKeepTheirLevel() {
        val out = render(0.0, 12.0)
        assertEquals(0.5f, out[750], 1e-4f)
        assertEquals(0.5f, out[1750], 1e-4f)
    }
}
