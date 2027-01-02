package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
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

    /** A song of [song] frames at 100 frames a second whose last note rings for [ring] frames more, as the freeze renders it. */
    private fun rendered(song: Int, ring: Int, channels: Int) =
        FloatArray((song + Freeze.MAX_TAIL_SECONDS * 100) * channels) { if (it < (song + ring) * channels) 0.5f else 0f }

    /** S-86-8: the last note whole, up to a whole second, ended in silence. */
    @Test
    fun theEndOfTheLastNoteIsKeptAndTheSilenceAfterItIsNot() {
        for (ch in 1..2) for ((ring, seconds) in listOf(0 to 1, 50 to 1, 150 to 2, 200 to 3, 800 to 8)) {
            val out = Freeze.withoutSilence(rendered(1000, ring, ch), 1000, ch, 100)
            assertEquals("$ch, $ring", (1000 + seconds * 100) * ch, out.size)
            for (c in 1..ch) assertEquals("$ch, $ring: the engine knows the tail by it", mark(seconds), List(9) { out[out.size - c - (8 - it) * ch] })
            if (seconds < 8) for (i in 0 until (1000 + ring) * ch) assertEquals("$ch, $ring, $i", 0.5f, out[i], 0f)
        }
    }

    /** A long song's sound is never held twice: a phone short of memory refused to freeze it. */
    @Test
    fun aLongSongIsNotCopied() {
        for (ring in listOf(0, 150, 800)) {
            val whole = rendered(6100, ring, 1)
            val out = Freeze.withoutSilence(whole, 6100, 1, 100)
            assertSame("$ring", whole, out)
            assertEquals("$ring", mark(8), out.takeLast(9))
        }
    }

    /** What the engine reads at the end of a frozen sound (AudioTracks.cpp). */
    private fun mark(seconds: Int) = listOf(3, 1, 4, 1, 5, 9, 2, 6, seconds).map { it / 4194304f }
}
