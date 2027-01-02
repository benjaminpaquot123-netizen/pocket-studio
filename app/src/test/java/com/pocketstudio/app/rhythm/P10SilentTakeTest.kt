package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, S-72-3: « Piste par piste », a take never heard makes no file. */
class P10SilentTakeTest {
    private fun voice(change: (AudioClip) -> AudioClip): Project {
        val p = Project(scenes = listOf(Scene("A"), Scene("B")), drums = DrumPattern().toggle(0, 0)).sanitized().addAudioTrack("Voix")!!
        val id = p.audioTracks.last().id
        return p.copy(audioTracks = p.audioTracks.map { if (it.id == id) it.copy(clip = change(AudioClip("v.wav", "Voix", seconds = 2.0, scene = 0))) else it })
    }

    private fun files(p: Project, song: Boolean = false) = stemExports(p, song).map { it.first }
    private fun skips(p: Project, song: Boolean = false) = stemSkips(p, song, mapOf(AudioTrack.mixerChannel(p.audioTracks.last().id) to "Voix"))

    @Test
    fun aTakeAtVolumeZeroMakesNoSilentFile() {
        val p = voice { it.copy(gain = 0f) }
        assertEquals(listOf("batterie"), files(p))
        assertEquals(listOf("Voix (vide)"), skips(p))
    }

    @Test
    fun aTakeAfterTheEndOfTheSongMakesNoSilentFile() {
        val p = voice { it.copy(song = true, scene = null, start = 400) }.copy(song = listOf(SongPart(0)))
        assertEquals(listOf("batterie"), files(p, true))
        assertEquals(listOf("Voix (vide)"), skips(p, true))
    }

    @Test
    fun aTakeAfterTheEndOfItsSceneMakesNoSilentFile() {
        val p = voice { it.copy(start = 400) }
        assertEquals(listOf("batterie"), files(p))
        assertEquals(listOf("batterie"), files(p.copy(song = listOf(SongPart(0))), true))
    }

    @Test
    fun control_aTakeInsideHasItsFile() {
        assertEquals(listOf("batterie", "voix"), files(voice { it.copy(start = 4) }))
        assertEquals(listOf("batterie", "voix"), files(voice { it.copy(song = true, scene = null, start = 4) }.copy(song = listOf(SongPart(0))), true))
    }
}
