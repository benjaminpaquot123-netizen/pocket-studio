package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

/** CHERCHE-18, zone « rythme »: what the pads, notes, cells and MIDI files become in the project. Red on the frozen code. */
class Cherche18RythmeModelTest {
    private fun laneOf(p: Project, scene: Int, lane: Int) = p.sceneView(scene).drums.lanes[lane]

    private fun note(channel: Int, pitch: Int, step: Double, length: Int = 24) =
        MidiNote(channel, pitch, (step * 24).toInt(), length, 100)

    private fun twoParts(): Project {
        val drums = Project().drums.let { d ->
            d.copy(lanes = d.lanes.toMutableList().also { it[0] = it[0].copy(hits = mapOf(0 to Hit(), 3 to Hit()), length = 6) })
        }
        val p = Project(drums = drums)
        return p.copy(scenes = listOf(p.sceneOf(), Scene())).sanitized()
    }

    private fun Project.sceneOf() = allScenes[scene]

    /** Live, a drum cell copied onto an empty one: a pad looping over 6 steps keeps doing so. */
    @Test
    fun aCopiedDrumCellKeepsThePadsOwnLoop() {
        val p = twoParts()
        assertEquals("the source", 6, laneOf(p, 0, 0).length)
        val copied = p.withCopiedCell(SongPart.DRUMS, 0, SongPart.DRUMS, 1)!!
        assertEquals(6, laneOf(copied, 1, 0).length)
    }

    /** Live, a drum cell cleared: the new hits written there are heard over the whole loop. */
    @Test
    fun aClearedDrumCellForgetsThePadsOwnLoop() {
        val cleared = twoParts().withClearedCell(SongPart.DRUMS, 0)!!
        assertEquals(0, laneOf(cleared, 0, 0).length)
    }

    /** A chord of one sixteenth with a slow strum: all its notes are heard. */
    @Test
    fun aSlowStrumPlaysEveryNoteOfAShortChord() {
        val clip = NoteClip(notes = listOf(60, 64, 67).map { Note(0, 24, it) })
        val played = Performance(strum = 16).expand(clip)
        assertEquals(setOf(60, 64, 67), played.map { it.pitch }.toSet())
    }

    /** A file whose melody enters two bars after the drums: it still does once imported. */
    @Test
    fun anImportedMelodyStaysInTimeWithItsDrums() {
        val drums = (0 until 64 step 4).map { note(9, 36, it.toDouble()) }
        val p = MidiFile.importInto(Project(), MidiFile.Content(drums + note(0, 60, 32.0), null))
        assertEquals("the melody's first note, in steps", listOf(32), p.synthNotes.notes.map { it.start / 24 })
    }

    /** The pad looped over 6 steps: the file's drums play as the file has them. */
    @Test
    fun importedDrumsAreNotCutByAPadsOldLoop() {
        val p = MidiFile.importInto(twoParts(), MidiFile.Content((0 until 16 step 4).map { note(9, 36, it.toDouble()) }, null))
        val lane = p.drums.lanes[0]
        assertEquals("the kick's hits heard", setOf(0, 4, 8, 12), lane.hits.keys.filter { it < lane.loopSteps(p.drums.steps) }.toSet())
    }

    /** A song in 3/4: one bar of 3/4 imported loops on one bar of 3/4. */
    @Test
    fun aMidiFileImportedInAWaltzLoopsOnWholeBars() {
        val notes = listOf(note(9, 36, 0.0), note(9, 38, 8.0), note(0, 60, 0.0), note(0, 62, 8.0))
        val p = MidiFile.importInto(Project(beatsPerBar = 3), MidiFile.Content(notes, null))
        assertEquals("drums", 0, p.drums.steps % 12)
        assertEquals("notes", 0, p.synthNotes.steps % 12)
    }

    /** The first track had an arpeggio: the file's chord is heard as the file has it. */
    @Test
    fun importedNotesAreNotArpeggiatedByTheOldTrack() {
        val before = Project(synthNotes = NoteClip(performance = Performance(arp = ArpMode.UpDown)))
        val chord = listOf(60, 64, 67).map { note(0, it, 0.0, 96) }
        val clip = MidiFile.importInto(before, MidiFile.Content(chord, null)).synthNotes
        assertEquals("notes heard on the first step", 3, clip.performance.expand(clip).count { it.start == 0 })
    }

    /** A last hit played a hair before the bar line: it is in the loop like the others. */
    @Test
    fun aLastHitSlightlyEarlyIsNotLostOnImport() {
        val p = MidiFile.importInto(Project(), MidiFile.Content(listOf(note(9, 36, 0.0), MidiNote(9, 38, 383, 24, 100)), null))
        assertEquals("hits", 2, p.drums.lanes.sumOf { it.hits.size })
    }

    /** A file whose last note is never closed: the note is read, held to the end of its track. */
    @Test
    fun aNoteStillHeldAtTheEndOfTheTrackIsRead() {
        val events = byteArrayOf(0, 0x90.toByte(), 60, 100, 96, 0x80.toByte(), 60, 0, 0, 0x90.toByte(), 64, 100, 96, 0xFF.toByte(), 0x2F, 0)
        val out = ByteArrayOutputStream()
        out.write("MThd".toByteArray()); out.write(byteArrayOf(0, 0, 0, 6, 0, 0, 0, 1, 0, 96))
        out.write("MTrk".toByteArray()); out.write(byteArrayOf(0, 0, 0, events.size.toByte())); out.write(events)
        assertEquals(listOf(60, 64), MidiFile.read(out.toByteArray()).notes.map { it.pitch })
    }

    /** A loop stretched to the song's tempo: never said off the beat, its length counted as it plays. */
    @Test
    fun aLoopThatFollowsTheTempoIsNotSaidOffTheBeat() {
        val clip = AudioClip("b.wav", "b", seconds = 4.248, loopSteps = 32, bpm = 113.0, fit = true)
        assertFalse("said off the beat", clip.tempoDiffers(150.0))
    }

    @Test
    fun aLoopThatFollowsTheTempoIsExportedAtTheLengthItPlays() {
        val clip = AudioClip("b.wav", "b", seconds = 4.248, loopSteps = 32, bpm = 113.0, fit = true)
        val p = Project(tempoBpm = 150.0).addAudioTrack()!!.let { q -> q.copy(audioTracks = q.audioTracks.map { it.copy(clip = clip) }) }
        assertEquals("bars", 2, p.audioEndBars())
    }

    /** In 5/4, a long sound comes back on a bar line. */
    @Test
    fun aLongSoundInFiveFourLoopsOnTheBar() {
        val clip = AudioClip("b.wav", "b", seconds = 200.0, loopSteps = AudioClip.barsFor(200.0, 120.0, 5) * 20, bpm = 120.0).sanitized()
        assertEquals("steps past the last bar line", 0, clip.loopSteps % 20)
    }

    /** « Garder » in 3/4: one bar played into a loop of one bar leaves a loop of whole bars. */
    @Test
    fun keptNotesInAWaltzLeaveAWholeBarLoop() {
        val capture = PlayedMemory.Capture(listOf(PlayedMemory.KeptNote(0, 60, .8f, 0.0, 1.0)), emptyList(), 0, 1, true)
        assertEquals(0, NoteClip(12).withCaptured(capture, 0, 12)!!.steps % 12)
    }

    /** « Garder » after more than eight bars played on the music: the last notes played are there. */
    @Test
    fun keptAfterNineBarsHoldsTheNotesJustPlayed() {
        val m = PlayedMemory().apply { newEpoch(true) }
        for (at in 0..132 step 4) { m.noteOn(0, 60 + at / 4 % 12, .8f, at.toDouble()); m.noteOff(0, 60 + at / 4 % 12, at + 1.0) }
        val c = m.capture(136.0, 8, 16)
        val heard = c.notes.map { (it.start + c.firstBar * 16).toInt() }
        assertTrue("the last notes: $heard", heard.containsAll(listOf(128, 132)))
    }

    /** « Garder » pad hits on a pad with its own shorter loop: what was played is heard. */
    @Test
    fun keptHitsOnAPadWithItsOwnLoopAreHeard() {
        val drums = twoParts().drums.withLaneLength(0, 6)
        val capture = PlayedMemory.Capture(emptyList(), listOf(PlayedMemory.KeptHit(0, .8f, 10.0)), 0, 1, true)
        val lane = drums.withCaptured(capture, 16)!!.lanes[0]
        assertTrue("hits heard: ${lane.hits.keys}", lane.hits.keys.count { it < lane.loopSteps(16) } == 3)
    }

    /** « Ma mélodie » recorded in A, then another one in B: B plays its own in the song. */
    @Test
    fun aMelodyRecordedInASecondPartIsHeardInIt() {
        val drums = Project().drums.toggle(0, 0)
        val song = Project(scenes = listOf(Scene("A", drums), Scene("B", drums)), song = listOf(SongPart(0), SongPart(1))).syncScenes()
        val p = SimpleMelody.add(song, null, null)!!
        val id = SimpleMelody.trackOf(p)!!
        fun take(q: Project, scene: Int, pitch: Int) = SimpleMelody.spread(
            q.switchScene(scene).let { r -> r.withTrack(r.track(id).let { t -> t.copy(notes = t.notes.copy(notes = listOf(Note(0, 24, pitch)))) }) }.switchScene(0), id, scene)
        val one = take(p, 0, 60)
        assertEquals("the first take is heard in both parts", listOf(0, 0), one.song.map { it.sceneFor(SongPart.inst(id)) })
        val two = take(one, 1, 72)
        val heard = two.song.map { part -> two.sceneView(part.sceneFor(SongPart.inst(id))).track(id).notes.notes.map { it.pitch } }
        assertEquals("heard in A, then in B", listOf(listOf(60), listOf(72)), heard)
    }
}
