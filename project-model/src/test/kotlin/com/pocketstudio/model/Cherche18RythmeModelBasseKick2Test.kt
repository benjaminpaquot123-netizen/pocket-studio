package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.MixTips
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the Mix tip calls « Kick 2 » a bass. Red on the frozen code. */
class Cherche18RythmeModelBasseKick2Test {
    private fun tips(voices: Map<Int, PadVoice>): List<String> {
        val base = Project(padVoices = voices)
        val drums = DrumPattern().toggle(0, 0).toggle(0, 8).toggle(1, 4).toggle(1, 12)
        val channels = base.mixer.channels.toMutableList()
        val ch = Mixer.padChannel(1)
        channels[ch] = channels[ch].copy(volume = GuideLevels.faderOf(3f))
        return MixTips.of(base.copy(drums = drums, mixer = base.mixer.copy(channels = channels))).map { "$it" }
    }

    @Test
    fun aSecondKickIsNotCalledTheBass() {
        val said = tips(emptyMap())
        assertFalse(said.joinToString().take(300), said.any { "La basse et le kick" in it })
    }

    @Test
    fun control_an808OnThatPadIsTheBass() = assertTrue(tips(mapOf(1 to PadVoice(PadVoice.BASS_808))).any { "La basse et le kick" in it })
}
