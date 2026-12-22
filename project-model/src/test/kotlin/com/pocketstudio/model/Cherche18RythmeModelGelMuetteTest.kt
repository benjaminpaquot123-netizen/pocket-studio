package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: freezing a track keeps it muted, or alone. Red on the frozen code. */
class Cherche18RythmeModelGelMuetteTest {
    private fun frozen(strip: (Channel) -> Channel): Channel {
        val ch = InstrumentTrack.mixerChannel(0)
        val base = Project(synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = listOf(SongPart(0)))
        val p = base.copy(mixer = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) strip(c) else c }))
        val after = Freeze.frozen(p, 0, "c18.wav", 6.0, "Essai")!!
        return after.mixer.channels[AudioTrack.mixerChannel(after.audioTracks.single { it.frozenFrom == 0 }.id)]
    }

    @Test
    fun control_aTrackHeardIsStillHeardOnceFrozen() = assertEquals(false to false, frozen { it }.let { it.mute to it.solo })

    @Test
    fun aMutedTrackStaysMutedOnceFrozen() = assertEquals("muted", true, frozen { it.copy(mute = true) }.mute)

    @Test
    fun aTrackHeardAloneStaysHeardOnceFrozen() = assertEquals("alone", true, frozen { it.copy(solo = true) }.solo)
}
