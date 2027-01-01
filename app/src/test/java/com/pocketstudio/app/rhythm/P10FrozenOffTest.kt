package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, S-72-4: « Piste par piste », a frozen track turned off is off, not empty. */
class P10FrozenOffTest {
    private fun frozen(muted: Boolean): Project {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A"))).sanitized().addTrack("Basse", 0)!!
        val t = p.tracks.last()
        val f = Freeze.frozen(p.withTrack(t.copy(notes = NoteClip(16, listOf(Note(0, 24, 60))))), t.id, "a.wav", 4.0, "❄ Basse")!!
        return if (muted) f.copy(song = listOf(SongPart(0, muted = setOf(SongPart.audio(f.audioTracks.last().id))))) else f
    }

    private fun frozenSkips(p: Project) = stemSkips(p, true, mapOf(AudioTrack.mixerChannel(p.audioTracks.last().id) to "❄ Basse"))

    /** Frozen, then turned off in every part: it is off, not empty. */
    @Test
    fun aFrozenTrackTurnedOffIsNotSaidEmpty() = assertEquals(listOf("❄ Basse (coupée)"), frozenSkips(frozen(true)))

    @Test
    fun control_aFrozenTrackHeardIsNotListed() = assertEquals(emptyList<String>(), frozenSkips(frozen(false)))
}
