package com.pocketstudio.model

import com.pocketstudio.model.LivePadTake.Span
import com.pocketstudio.model.LivePadTake.Tap
import org.junit.Assert.assertEquals
import org.junit.Test

/** Defect search 18, zone « moteur »: a one-shot pad stopped during a Live take stops in the take too, as it did in the ears. */
class Cherche18MoteurPadsPriseTest {
    private val clips = listOf<LiveClip?>(LiveClip("a.wav", "Impact", beats = 1, oneShot = true))

    private fun until(vararg taps: Tap): Double =
        LivePadTake.spans(clips, emptySet(), taps.toList(), start = 0, end = 64, beatsPerBar = 4).single { it.pad == 0 && it.from == 0.0 }.until

    @Test
    fun aOneShotCutByStopAllIsCutInTheTake() {
        assertEquals("« Tout couper » on step 4 cuts the sound there", 4.0, until(Tap(0, 0.0), Tap(-1, 4.0)), 0.0)
    }
}
