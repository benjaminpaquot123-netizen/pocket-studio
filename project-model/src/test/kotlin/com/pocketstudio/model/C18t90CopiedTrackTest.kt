package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme-97: a duplicated track plays where its model plays, with its curves. */
class C18t90CopiedTrackTest {
    private fun melody(): Pair<Project, Int> {
        val p = Project().addTrack()!!
        val id = p.tracks.last().id
        val key = SongPart.inst(id)
        return p.copy(song = listOf(SongPart(0, muted = setOf(key)), SongPart(0))).sanitized() to id
    }

    /** A track silent in the first part of the song, copied: the copy is silent there too. */
    @Test
    fun aCopiedTrackIsSilentWhereItsModelIs() {
        val (p, id) = melody()
        assertFalse("the model", p.song[0].plays(SongPart.inst(id)))
        val d = p.duplicateTrackInSong(id)!!
        val copy = d.tracks.map { it.id }.first { n -> p.tracks.none { it.id == n } }
        assertTrue("the copy, part 2", d.song[1].plays(SongPart.inst(copy)))
        assertFalse("the copy, part 1", d.song[0].plays(SongPart.inst(copy)))
    }

    /** A track whose volume is drawn, copied: the copy has the same curve. */
    @Test
    fun aCopiedTrackKeepsItsCurves() {
        val (p, id) = melody()
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(id)), List(AutomationLane.STEPS) { 0.2f })
        val q = p.copy(automation = listOf(lane)).sanitized()
        assertEquals("the model's", 1, q.automation.size)
        val d = q.duplicateTrackInSong(id)!!
        val copy = d.tracks.map { it.id }.first { n -> p.tracks.none { it.id == n } }
        assertEquals("the copy's", 1, d.automation.count { it.target.ch == InstrumentTrack.mixerChannel(copy) })
    }

    /** The scene and the bar that the model plays in a part are the copy's too. */
    @Test
    fun aCopiedTrackPlaysTheScenesOfItsModel() {
        val (p, id) = melody()
        val key = SongPart.inst(id)
        val q = p.copy(scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0, play = mapOf(key to 1), from = mapOf(key to 1)), SongPart(0))).sanitized()
        assertEquals("the model", 1 to 1, q.song[0].sceneFor(key) to q.song[0].fromBars(key))
        val d = q.duplicateTrackInSong(id)!!.sanitized()
        val copy = SongPart.inst(d.tracks.map { it.id }.first { n -> q.tracks.none { it.id == n } })
        assertEquals("the copy, part 1", 1 to 1, d.song[0].sceneFor(copy) to d.song[0].fromBars(copy))
        assertEquals("the copy, part 2", 0 to 0, d.song[1].sceneFor(copy) to d.song[1].fromBars(copy))
    }

    /** Sixteen curves at most: the ones already drawn stay, the copy takes what is left. */
    @Test
    fun control_aCopyNeverTakesTheRoomOfTheCurvesAlreadyThere() {
        val (p, id) = melody()
        val ch = InstrumentTrack.mixerChannel(id)
        val all = (0..15).flatMap { kind -> (0..3).map { c -> AutoTarget(kind, if (kind == 0 && c == 0) ch else c) } }.filter { it.isValid }.distinct()
        val lanes = (listOf(AutoTarget(AutoTarget.VOLUME, ch)) + all).distinct().take(AutomationLane.MAX_LANES).map { AutomationLane(it, List(AutomationLane.STEPS) { 0.2f }) }
        val q = p.copy(automation = lanes)
        assertEquals("the control: no room left", AutomationLane.MAX_LANES, lanes.size)
        assertEquals(lanes, q.duplicateTrackInSong(id)!!.automation)
    }

    /** « Ma mélodie » takes the sound of the song's melody, not the parts where it is silent: it is heard everywhere. */
    @Test
    fun control_myMelodyIsHeardInEveryPart() {
        val (p, id) = melody()
        val d = SimpleMelody.add(p, id, null)!!
        assertTrue(d.song.all { it.plays(SongPart.inst(SimpleMelody.trackOf(d)!!)) })
    }

    /** Seven tracks after the first one was deleted; [names] for the first of them. */
    private fun sevenLeft(vararg names: String): Project {
        val full = (0..6).fold(Project()) { p, i -> p.addTrack(names.getOrNull(i) ?: "P$i")!! }
        assertEquals("the control: eight tracks, no ninth", null, full.addTrackOrFirst())
        return full.copy(scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0), SongPart(1))).sanitized().removeFirstTrack()
    }

    /** The eighth track after the first was deleted takes its place, empty, on a neutral strip (C18-rythme-137). */
    @Test
    fun theEighthTrackTakesTheDeletedFirstPlace() {
        val p = sevenLeft()
        assertTrue(p.firstTrackDeleted)
        assertEquals("the assistant's own way is untouched", null, p.addTrack())
        val d = p.addTrackOrFirst("Basse")!!
        assertFalse(d.firstTrackDeleted)
        assertEquals("Basse", d.track(0).name)
        assertEquals(p.tracks, d.tracks)
        assertEquals(Channel(), d.mixer.channels[InstrumentTrack.mixerChannel(0)])
        assertEquals("nothing changes when saved", d.sanitized(), d)
        assertEquals("the eighth, not the ninth", "Piste 8", p.addTrackOrFirst()!!.track(0).name)
    }

    /** The copy put there holds the notes of every scene, the strip, the silences and the curves. */
    @Test
    fun theCopyInTheDeletedFirstPlaceIsWhole() {
        val base = sevenLeft()
        val ch = InstrumentTrack.mixerChannel(3)
        val key = SongPart.inst(3)
        val notes = NoteClip(notes = listOf(Note(0, 40, 2)), steps = 16)
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, ch), List(AutomationLane.STEPS) { 0.2f })
        val p = base.copy(
            scenes = base.scenes.map { it.copy(trackNotes = it.trackNotes + (3 to notes)) },
            song = listOf(SongPart(0, muted = setOf(key)), SongPart(1)),
            mixer = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = 0.4f) else c }),
            automation = listOf(lane),
        )
        val d = p.duplicateTrackInSong(3)!!
        assertFalse(d.firstTrackDeleted)
        assertTrue("the notes of every scene", d.scenes.all { it.synthNotes == notes })
        assertEquals("the strip", 0.4f, d.mixer.channels[InstrumentTrack.mixerChannel(0)].volume, 0f)
        assertEquals("the silences", listOf(false, true), d.song.map { it.plays(SongPart.inst(0)) })
        assertEquals("the curve", 1, d.automation.count { it.target.ch == InstrumentTrack.mixerChannel(0) })
        assertEquals("the others are untouched", p.tracks, d.tracks)
    }
}
