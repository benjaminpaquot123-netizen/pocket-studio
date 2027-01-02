package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-58: the MIDI file written holds what the engine plays (rolls, triplets, moved hits, the 808). */
class C18t58MidiExportTest {
    private fun drums(d: DrumPattern, swing: Double = 0.0): List<MidiNote> =
        MidiFile.read(MidiFile.export(Project(tempoBpm = 120.0, drums = d, swing = swing), song = false)).notes
            .filter { it.channel == MidiFile.DRUM_CHANNEL }.sortedBy { it.start }

    private fun roll(ramp: Int) = drums(DrumPattern().toggle(2, 4).withRoll(2, 4, 4, ramp)).map { it.velocity }

    /** Green control: a plain roll falls a little, as the engine plays it. */
    @Test
    fun control_aPlainRollFallsALittle() = assertEquals(listOf(127, 108, 92, 78), roll(0))

    /** The engine: from half the velocity up to all of it (Engine.cpp, queueStepHits, ramp 2). */
    @Test
    fun aRisingRollRisesInTheFile() {
        val v = roll(1)
        assertEquals(4, v.size)
        assertTrue("« ↗ Montant » written $v", v == v.sorted() && v.first() < v.last())
    }

    /** The engine: down to half the velocity (ramp 3), in even falls. */
    @Test
    fun aFallingRollEndsAtHalfInTheFile() {
        val v = roll(-1)
        assertTrue("« ↘ Descendant » written $v, the last hit is heard at 64", v.last() in 62..66)
    }

    private fun triplet(step: Int, swing: Double) = drums(DrumPattern().toggle(2, step).withSpread(2, step, 3, 2), swing).map { it.start }

    @Test
    fun control_aTripletWithoutSwingIsEven() = assertEquals(listOf(0, 16, 32), triplet(0, 0.0))

    @Test
    fun aTripletStaysEvenWithTheSwing() = assertEquals(listOf(0, 16, 32), triplet(0, 0.5))

    /** The same triplet from an odd step: it starts late with the swing (36), then runs evenly. */
    @Test
    fun aTripletFromAnOddStepStaysEvenWithTheSwing() {
        val at = triplet(1, 0.5)
        assertEquals("written at $at", listOf(16, 16), at.zipWithNext { a, b -> b - a })
    }

    private fun late(ms: Float) = drums(DrumPattern().toggle(2, 4).let { d ->
        d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 2) l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(offset = ms) }) else l })
    }).single().start

    @Test
    fun control_aHitOnTheGridIsWrittenOnTheGrid() = assertEquals(96, late(0f))

    /** 40 ms at 120 BPM (96 ticks a beat of 500 ms): 7.7 ticks. */
    @Test
    fun aHitMovedLateIsWrittenLate() = assertTrue("moved 40 ms late, written at ${late(40f)}", late(40f) in 102..106)

    private fun line(vararg hits: Pair<Int, Int>) = hits.associate { (step, pitch) -> step to Hit(0.8f, pitch = pitch) }
    private fun pattern(vararg lanes: Pair<Int, Map<Int, Hit>>): DrumPattern {
        val by = lanes.toMap()
        return DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> l.copy(hits = by[i] ?: emptyMap()) }) }
    }

    @Test
    fun the808LineOfAPadKeepsItsNotesInTheMidiFile() {
        val p = Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = pattern(1 to line(0 to 0, 4 to 3, 8 to -2))).sanitized()
        val keys = MidiFile.read(MidiFile.export(p, song = false)).notes.sortedBy { it.start }.map { it.pitch }
        assertEquals("three hits", 3, keys.size)
        assertEquals("steps from the first note", listOf(0, 3, -2), keys.map { it - keys[0] })
    }

    @Test
    fun control_aTrackKeepsItsNotesInTheMidiFile() {
        val notes = listOf(0 to 40, 96 to 43, 192 to 38).map { (at, pitch) -> Note(at, 24, pitch) }
        val keys = MidiFile.read(MidiFile.export(Project(synthNotes = NoteClip(16, notes)).sanitized(), song = false)).notes.sortedBy { it.start }.map { it.pitch }
        assertEquals(listOf(40, 43, 38), keys)
    }

    /** The programs announced (0xC0, the first track's channel) in the file of a song whose notes are on that track. */
    private fun programs(engine: Int, instrument: InstrumentChoice? = null): List<Int> {
        val p = Project(synthEngine = engine, instrument = instrument, synthNotes = NoteClip(16, listOf(Note(0, 24, 40)))).sanitized()
        val b = MidiFile.export(p)
        return (1 until b.size - 1).filter { b[it - 1].toInt() == 0 && (b[it].toInt() and 0xFF) == 0xC0 }.map { b[it + 1].toInt() }
    }

    @Test
    fun the808IsAnnouncedAsABass() {
        val said = programs(InstrumentTrack.ENGINE_808)
        assertTrue("programs $said: a bass is 32 to 39", said.isNotEmpty() && said.all { it in 32..39 })
    }

    @Test
    fun control_aBankInstrumentKeepsItsProgram() = assertEquals(listOf(33), programs(1, InstrumentChoice(0, 33, "Basse")))

    /** The 808's notes are the ones heard: its tune (else the engine's 36) and the hit's pitch, off the drums' channel, announced as a bass. */
    @Test
    fun the808OfAPadPlaysItsTuneOnAFreeChannel() {
        fun notes(voice: PadVoice) = MidiFile.read(MidiFile.export(
            Project(padVoices = mapOf(1 to voice), drums = pattern(0 to line(0 to 0), 1 to line(0 to 0, 4 to 3))).sanitized(), song = false)).notes
        val tuned = notes(PadVoice(PadVoice.BASS_808, mapOf(PadVoice.TUNE to 29f)))
        assertEquals(listOf(29, 32), tuned.filter { it.channel != MidiFile.DRUM_CHANNEL }.map { it.pitch })
        assertEquals("the kick stays a drum", listOf(36), tuned.filter { it.channel == MidiFile.DRUM_CHANNEL }.map { it.pitch })
        assertTrue("a channel no track can take", tuned.first { it.pitch == 29 }.channel in 10..15)
        assertEquals(listOf(36, 39), notes(PadVoice(PadVoice.BASS_808)).filter { it.channel != MidiFile.DRUM_CHANNEL }.map { it.pitch })
    }

    /** A pad with a sound of the user's plays that sound, not the 808 voice: it stays a drum. */
    @Test
    fun aPadWithItsOwnSoundStaysADrum() {
        val d = pattern(1 to line(0 to 0, 4 to 3)).withSample(1, PadSample("a.wav", "a"))
        val notes = MidiFile.read(MidiFile.export(Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = d).sanitized(), song = false)).notes
        assertEquals(setOf(MidiFile.DRUM_CHANNEL), notes.map { it.channel }.toSet())
    }

    /** An added 808 track is announced as a bass too, the others as before. */
    @Test
    fun anAdded808TrackIsAnnouncedAsABass() {
        val base = Project().sanitized().addTrack("Basse")!!.addTrack("Lead")!!
        val b = MidiFile.export(base.withTrack(base.track(1).copy(engine = InstrumentTrack.ENGINE_808)))
        fun program(channel: Int) = (1 until b.size - 1).first { b[it - 1].toInt() == 0 && (b[it].toInt() and 0xFF) == 0xC0 + channel }.let { b[it + 1].toInt() }
        assertTrue("${program(2)}", program(2) in 32..39)
        assertEquals(81, program(3))
    }

    /** A hit moved early on the first step: at 0 at the file's start, before the bar in a later part. */
    @Test
    fun aHitMovedEarlyOnAFirstStepIsNotLost() {
        val d = DrumPattern().toggle(2, 0).let { d ->
            d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 2) l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(offset = -40f) }) else l })
        }
        val p = Project(tempoBpm = 120.0, drums = d).sanitized().copy(song = listOf(SongPart(0, 1), SongPart(0, 1))).sanitized()
        val at = MidiFile.read(MidiFile.export(p)).notes.map { it.start }
        assertEquals("written at $at", listOf(0, 384 - 8), at)
    }

    /** The 808's last note ends with the song, as a track's does: read back, a bar is still one bar. */
    @Test
    fun aBarOfThe808ComesBackAsOneBar() {
        val p = Project(tempoBpm = 120.0, padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = pattern(1 to line(0 to 0, 12 to 3))).sanitized()
        val back = MidiFile.importInto(Project(), MidiFile.read(MidiFile.export(p, song = false)))
        assertEquals(listOf(0, 12), back.synthNotes.notes.map { it.start / 24 })
        assertEquals("steps", 16, back.synthNotes.steps)
    }

    /** Two 808 hits moved onto one instant: the later one is heard, so it is the one written. */
    @Test
    fun twoHitsOfThe808OnOneTickLeaveTheLaterOne() {
        val d = pattern(1 to line(4 to 0, 5 to 5)).let { d ->
            d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 1) l.copy(hits = l.hits.mapValues { (s, h) -> h.copy(offset = if (s == 4) 40f else -40f) }) else l })
        }
        val p = Project(tempoBpm = 187.5, padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = d).sanitized()
        val notes = MidiFile.read(MidiFile.export(p, song = false)).notes
        assertEquals(listOf(4 * 24 + 12 to 41), notes.map { it.start to it.pitch })
    }
}
