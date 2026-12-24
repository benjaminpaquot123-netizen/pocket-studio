package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-N5, AIL-36: « Un basson n'est pas traité comme une basse, nulle part dans l'appli. » Each red test has its witness `control…`. */
class C18tN5ModelTest {
    private fun low(name: String) = Project(
        tracks = listOf(InstrumentTrack(1, name)),
        scenes = listOf(Scene("A", trackNotes = mapOf(1 to NoteClip(notes = listOf(Note(0, 24, 36)))))),
    )

    /** A bassoon plays low: its notes do not make it a bass (a Break would take it out). */
    @Test fun aBassoonThatPlaysLowIsNotABass() = listOf("Basson", "Bassoon 2", "Contrebasson").forEach {
        assertEquals(it, emptyList<Int>(), low(it).bassTrackIds())
        assertFalse(it, SongPart.inst(1) in low(it).bassKeys())
    }

    @Test fun controlALowLineWithoutATellingNameIsABass() = listOf("Piste 2", "Basse", "Basse et basson").forEach {
        assertEquals(it, listOf(1), low(it).bassTrackIds())
    }

    /** One rule for the two readers of a name: they never disagree on a bassoon. */
    @Test fun controlBothReadersOfANameAgree() {
        listOf("Basson", "bassons", "Bassoon", "Bassoons", "Contrebasson", "BASSON 3").forEach {
            assertFalse(it, TrackRoles.isBassName(it))
            assertNull(it, SoundKind.ofName(it))
        }
        listOf("Basse", "Bass", "Contrebasse", "Basse et basson", "Bass son", "Basse 808").forEach {
            assertTrue(it, TrackRoles.isBassName(it))
            assertEquals(it, SoundKind.BASS, SoundKind.ofName(it))
        }
    }
}
