package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-73 (C18-rythme-285, 403): a track made with « Dupliquer » is on its own, the assistant's sub and second bass still follow their bass. */
class C18t73CopyModelTest {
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

    /** The other way round: the original emptied or written over leaves its copy alone, its sub and « Basse 2 » follow. */
    @Test
    fun theBassEmptiedLeavesItsCopyAlone() {
        val p = song()
        val bass = id(p, "Basse")
        val copied = p.duplicateTrack(bass)!!.sanitized()
        val copy = copied.instrumentTracks.first { t -> p.instrumentTracks.none { it.id == t.id } }
        val after = copied.emptied(bass)
        assertEquals(copy.notes.notes, after.track(copy.id).notes.notes)
        assertTrue(after.track(id(p, StarterWizard.SUB_TRACK)).notes.notes.isEmpty())
    }

    /** « Basse » copied is named « Basse 2 », as the assistant's own: still on its own once saved and opened again. */
    @Test
    fun aCopyNamedAsTheAssistantsSecondBassStaysOnItsOwnOnceReopened() {
        val p = Project().addTrack("Basse")!!.let { q -> q.withTrack(q.tracks[0].copy(notes = NoteClip(notes = listOf(Note(0, 40, 2))))) }
        val copied = ProjectJson.decode(ProjectJson.encode(p.duplicateTrack(1)!!.sanitized()))
        assertEquals(StarterWizard.BASS_SWITCH_TRACK, copied.track(2).name)
        assertEquals(1, copied.emptied(1).track(2).notes.notes.size)
        // Control: a file saved before knows no copies, its « Basse 2 » follows as it did.
        val made = p.addTrack(StarterWizard.BASS_SWITCH_TRACK)!!.let { q -> q.withTrack(q.track(2).copy(notes = q.track(1).notes)) }.sanitized()
        assertTrue(made.emptied(1).track(2).notes.notes.isEmpty())
    }
}
