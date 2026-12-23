package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

/** Lot C18T-58: a MIDI file read into the project plays as the file has it. */
class C18t58MidiImportTest {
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

    /** Every track of the file shares the one origin, the added ones too. */
    @Test
    fun aSecondChannelStaysInTimeToo() {
        val p = MidiFile.importInto(Project(), MidiFile.Content(listOf(note(0, 60, 16.0), note(1, 48, 48.0), note(9, 36, 32.0)), null))
        assertEquals(listOf(0), p.synthNotes.notes.map { it.start / 24 })
        assertEquals(listOf(32), p.tracks.single().notes.notes.map { it.start / 24 })
        assertEquals(setOf(16), p.drums.lanes[0].hits.keys)
    }

    /** Drums that enter after the longest loop (16 bars) are not lost: they start on their own bar. */
    @Test
    fun aPartThatEntersPastTheLongestLoopIsKept() {
        val p = MidiFile.importInto(Project(), MidiFile.Content(listOf(note(0, 60, 0.0), note(9, 36, 16.0 * 20 + 4), note(1, 48, 16.0 * 18)), null))
        assertEquals(setOf(4), p.drums.lanes[0].hits.keys)
        assertEquals(listOf(0), p.tracks.single().notes.notes.map { it.start / 24 })
    }

    /** The longest loop is full: a last hit rounded past its end stays on its last step. */
    @Test
    fun aLastHitOfTheLongestLoopIsKept() {
        val last = 256 * 24 - 1
        val p = MidiFile.importInto(Project(), MidiFile.Content(listOf(note(9, 36, 0.0), MidiNote(9, 38, last, 24, 100)), null))
        assertEquals(256, p.drums.steps)
        assertEquals(setOf(255), p.drums.lanes[2].hits.keys)
    }

    /** In 4/4 the lengths stay the ones they were: 1, 2, 4, 8 or 16 bars of notes. */
    @Test
    fun control_inFourFourTheLengthsAreTheSame() {
        fun steps(end: Int) = MidiFile.importInto(Project(), MidiFile.Content(listOf(note(0, 60, 0.0), note(0, 62, end - 1.0)), null)).synthNotes.steps
        assertEquals(listOf(16, 32, 64, 128, 256), listOf(16, 32, 48, 128, 200).map(::steps))
    }

    /** Every time signature: loops of whole bars, however long the file. */
    @Test
    fun everyTimeSignatureLoopsOnWholeBars() {
        for (beats in Project.MIN_BEATS..Project.MAX_BEATS) for (end in listOf(1, 13, 50, 130, 255, 400)) {
            val notes = listOf(note(9, 36, 0.0), note(9, 38, end - 1.0), note(0, 60, 0.0), note(0, 62, end - 1.0))
            val p = MidiFile.importInto(Project(beatsPerBar = beats), MidiFile.Content(notes, null))
            assertEquals("$beats/4, drums ${p.drums.steps}", 0, p.drums.steps % (beats * 4))
            assertEquals("$beats/4, notes ${p.synthNotes.steps}", 0, p.synthNotes.steps % (beats * 4))
        }
    }

    /** One bar that ends on a roll, or on a swung hit: written then read back, it is still one bar. */
    @Test
    fun aBarEndingOnARollOrASwungHitStaysOneBar() {
        for (swing in listOf(0.0, 0.25, 0.5, Project.MAX_SWING)) for (roll in 1..4) {
            val drums = Project().drums.let { d ->
                d.copy(lanes = d.lanes.toMutableList().also { it[0] = it[0].copy(hits = mapOf(0 to Hit())); it[4] = it[4].copy(hits = mapOf(15 to Hit(repeats = roll))) })
            }
            val p = MidiFile.importInto(Project(), MidiFile.read(MidiFile.export(Project(swing = swing, drums = drums).sanitized(), song = false)))
            assertEquals("swing $swing, roll $roll: steps", 16, p.drums.steps)
            assertEquals("swing $swing, roll $roll: hits", setOf(15), p.drums.lanes[4].hits.keys)
        }
    }

    /** A hit a hair before the bar line is the next bar's first beat, not a hit a whole step early. */
    @Test
    fun aHitAHairBeforeTheBarLineIsOnIt() {
        val p = MidiFile.importInto(Project(), MidiFile.Content(listOf(note(9, 36, 0.0), MidiNote(9, 38, 383, 24, 100)), null))
        assertEquals(32, p.drums.steps)
        assertEquals(setOf(16), p.drums.lanes[2].hits.keys)
    }

    /** Hats played by hand on every step: the last one, a hair before the bar line, is not taken for a roll. */
    @Test
    fun aHandPlayedHitAfterOneOnTheLastStepIsKept() {
        val hats = listOf(0, 360, 381).map { MidiNote(9, 42, it, 6, 100) }
        val p = MidiFile.importInto(Project(), MidiFile.Content(hats, null))
        assertEquals(32, p.drums.steps)
        assertEquals(listOf(0, 15, 16), p.drums.lanes.flatMap { it.hits.keys }.sorted())
    }

    /** A roll of two or three hits on the last step, played a little late: its bar is still one bar. */
    @Test
    fun aBarEndingOnALateRollStaysOneBar() {
        for (hits in listOf(listOf(369, 381), listOf(363, 371, 379))) {
            val file = MidiFile.Content((listOf(0) + hits).map { MidiNote(9, 42, it, 6, 100) }, null)
            assertEquals("$hits", 16, MidiFile.importInto(Project(), file).drums.steps)
        }
    }
}
