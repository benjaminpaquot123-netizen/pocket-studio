package com.pocketstudio.app.rhythm

import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: what « Piste par piste » says of a frozen track. Red on the frozen code. */
class Cherche18RythmeGeleeTest {
    private fun song(notes: Boolean): Project {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A"))).sanitized().addTrack("Basse", 0)!!
        val t = p.tracks.last()
        return if (notes) p.withTrack(t.copy(notes = NoteClip(16, listOf(Note(0, 24, 60))))) else p
    }

    private fun skips(p: Project) = stemSkips(p, true, mixerStrips(p).associate { it.ch to DefaultNames.shown(it.name) })

    @Test
    fun control_anEmptyTrackIsSaidEmpty() = skips(song(false)).let { assertTrue("$it", "Basse (vide)" in it) }

    @Test
    fun control_aTrackWithNotesIsNotListed() = skips(song(true)).let { s -> assertFalse("$s", s.any { "Basse" in it }) }

    @Test
    fun aFrozenTrackFullOfNotesIsNotSaidEmpty() {
        val p = song(true)
        val f = Freeze.frozen(p, p.tracks.last().id, "a.wav", 4.0, "❄ Basse")!!
        assertTrue("its sound has a file: ${stemExports(f, true).map { it.first }}", stemExports(f, true).any { "basse" in it.first })
        val s = skips(f)
        assertFalse("$s", "Basse (vide)" in s)
    }
}
