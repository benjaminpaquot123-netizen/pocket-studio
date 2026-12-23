package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CHERCHE-18, zone « rythme »: a copy of the assistant's bass, emptied, takes the sub and the second
 * bass of the original along. Red on the frozen code.
 */
class Cherche18RythmeModelCopieBasseTest {
    private val style = StarterWizard.style("jump_up")!!

    /** A song of the assistant, one of its other tracks taken off when there is no room for a copy. */
    private fun song(): Project {
        var p = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).switchScene(2).sanitized()
        val kept = setOf("Basse", StarterWizard.SUB_TRACK, StarterWizard.BASS_SWITCH_TRACK)
        while (p.duplicateTrack(id(p, "Basse")) == null) p = p.removeTrack(p.tracks.last { it.name !in kept }.id).sanitized()
        return p
    }

    private fun id(p: Project, name: String) = p.instrumentTracks.first { it.name == name }.id
    private fun Project.emptied(track: Int): Project =
        LinkedNotes.sync(this, withTrack(track(track).let { it.copy(notes = it.notes.cleared()) }), track).sanitized()

    @Test
    fun aCopyOfTheBassEmptiedLeavesTheSubAlone() {
        val p = song()
        val bass = id(p, "Basse"); val sub = id(p, StarterWizard.SUB_TRACK); val second = id(p, StarterWizard.BASS_SWITCH_TRACK)
        val before = p.track(sub).notes.notes
        assertTrue("the sub plays", before.isNotEmpty())
        val copied = p.duplicateTrack(bass)!!.sanitized()
        val copy = copied.instrumentTracks.first { t -> p.instrumentTracks.none { it.id == t.id } }
        assertTrue("the copy has a name of its own: ${copy.name}", copy.name !in setOf(StarterWizard.SUB_TRACK, StarterWizard.BASS_SWITCH_TRACK))
        val after = copied.emptied(copy.id)
        assertEquals("the bass keeps its line", p.track(bass).notes.notes, after.track(bass).notes.notes)
        assertEquals("the sub keeps its line", before, after.track(sub).notes.notes)
        assertEquals("the second bass too", p.track(second).notes.notes, after.track(second).notes.notes)
    }

    /** Control: the bass itself still leads both, a copy beside it or not. */
    @Test
    fun control_theBassEmptiedEmptiesItsSub() {
        val p = song()
        val bass = id(p, "Basse")
        for (q in listOf(p, p.duplicateTrack(bass)!!.sanitized())) {
            val after = q.emptied(bass)
            assertTrue(after.track(id(p, StarterWizard.SUB_TRACK)).notes.notes.isEmpty())
            assertTrue(after.track(id(p, StarterWizard.BASS_SWITCH_TRACK)).notes.notes.isEmpty())
        }
    }
}
