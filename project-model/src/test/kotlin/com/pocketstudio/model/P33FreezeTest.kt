package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-33: a track frozen by an older version, and the tail a frozen sound keeps. */
class P33FreezeTest {
    private val inst = InstrumentTrack.mixerChannel(0)

    private fun Project.strip(ch: Int, e: (Channel) -> Channel) =
        copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == ch) e(c) else c }))

    /** As the versions before frozenContext left it: « Couper » and « Seule » still on the instrument, none on the frozen sound. */
    private fun old(mute: Boolean = false, solo: Boolean = false): Project {
        val p = Project(synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = listOf(SongPart(0))).sanitized()
        val f = Freeze.frozen(p, 0, "gel.wav", 3.0, "Gel")!!
        return f.withAudioTrack(f.audioTracks.single { it.frozenFrom == 0 }.copy(frozenContext = null)).strip(inst) { it.copy(mute = mute, solo = solo) }
    }

    private fun Project.switches(ch: Int = inst) = mixer.channels[ch].let { it.mute to it.solo }
    private val Project.ice get() = audioTracks.first { it.frozenFrom == 0 }.id

    @Test
    fun aTrackMutedThenFrozenByAnOlderVersionComesBackMuted() {
        assertEquals(true to false, Freeze.unfrozen(old(mute = true), 0).switches())
        assertEquals(false to true, Freeze.unfrozen(old(solo = true), 0).switches())
    }

    @Test
    fun theSameWhenItsSoundIsReplacedOrTakenOff() {
        for (emptied in listOf(false, true)) {
            val p = old(mute = true)
            assertEquals("$emptied", true to false, Freeze.released(p, p.ice, emptied).switches())
        }
    }

    @Test
    fun control_mutedOnItsFrozenSoundItComesBackMutedToo() {
        val p = old()
        assertEquals(false to false, Freeze.unfrozen(p, 0).switches())
        assertEquals(true to false, Freeze.unfrozen(p.strip(AudioTrack.mixerChannel(p.ice)) { it.copy(mute = true) }, 0).switches())
    }

    /** A track frozen by this version says it all on its frozen sound: heard again there, it comes back heard. */
    @Test
    fun control_aTrackFrozenNowComesBackAsItsFrozenSoundIs() {
        val p = Project(synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = listOf(SongPart(0))).sanitized().strip(inst) { it.copy(mute = true) }
        val f = Freeze.frozen(p, 0, "gel.wav", 3.0, "Gel")!!
        assertEquals(false to false, Freeze.unfrozen(f.strip(AudioTrack.mixerChannel(f.ice)) { it.copy(mute = false) }, 0).switches())
    }
}
