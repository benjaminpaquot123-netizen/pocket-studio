package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** What the tests of lot P-38 share: files written and read by the app, or made by another program. */
internal object P38Midi {
    const val STEP = NoteClip.TICKS_PER_STEP

    fun hit(tick: Int, pitch: Int = 36, velocity: Int = 100) = MidiNote(MidiFile.DRUM_CHANNEL, pitch, tick, 6, velocity)
    fun note(tick: Int, pitch: Int = 60, length: Int = STEP) = MidiNote(0, pitch, tick, length, 100)

    /** What another program's file, holding [notes], makes of [into]. */
    fun foreign(vararg notes: MidiNote, into: Project = Project()) = MidiFile.importCounted(into, MidiFile.Content(notes.toList(), 120.0))

    fun file(p: Project, song: Boolean = p.song.isNotEmpty()) = MidiFile.read(MidiFile.export(p.sanitized(), song))
    fun back(p: Project, song: Boolean = p.song.isNotEmpty(), into: Project = Project()) = MidiFile.importInto(into, file(p, song))

    fun beat(vararg lanes: Pair<Int, Map<Int, Hit>>, steps: Int = 16): DrumPattern {
        val by = lanes.toMap()
        return DrumPattern(steps = steps).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> l.copy(hits = by[i] ?: emptyMap()) }) }
    }

    fun line(vararg steps: Int, offset: Float = 0f) = steps.associateWith { Hit(0.8f, offset = offset) }
    fun with808(drums: DrumPattern, swing: Double = 0.0) =
        Project(tempoBpm = 120.0, swing = swing, padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = drums)

    /** The steps the pad [lane] plays. */
    fun Project.on(lane: Int) = drums.lanes[lane].hits.keys.sorted()
    fun NoteClip.places() = notes.map { it.start }.sorted()
}

/** S-58-3: « J'exporte puis réimporte une 808 : ses notes reviennent à leur place sur toutes les mesures. » */
class P38LoopLengthTest {
    private fun NoteClip.barsWithNotes(bars: Int) = P38Midi.run {
        val played = (0 until bars * 16 step steps).flatMap { loop -> places().map { loop * STEP + it } }.filter { it < bars * 16 * STEP }
        played.map { it / (16 * STEP) }.toSet()
    }

    /** A song of three bars, the 808 on each: a loop of four left the fourth bar silent, and moved all that came after. */
    @Test
    fun an808OfThreeBarsComesBackOnThreeBars() {
        val back = P38Midi.back(P38Midi.with808(P38Midi.beat(1 to P38Midi.line(0, 8))).copy(song = listOf(SongPart(0, 3))))
        assertEquals("the loop", 48, back.synthNotes.steps)
        assertEquals((0 until 3).flatMap { listOf(it * 384, it * 384 + 192) }, P38Midi.run { back.synthNotes.places() })
    }

    @Test
    fun an808OfTwelveBarsIsOnEveryBar() {
        val back = P38Midi.back(P38Midi.with808(P38Midi.beat(1 to P38Midi.line(0))).copy(song = listOf(SongPart(0, 12))))
        assertEquals((0 until 24).map { it % 12 }.toSet(), back.synthNotes.barsWithNotes(12))
        assertEquals("the loop", 192, back.synthNotes.steps)
    }

    /** Two bars, the 808 on the first alone: it came back every bar. */
    @Test
    fun an808OnTheFirstOfTwoBarsStaysThere() {
        val back = P38Midi.back(P38Midi.with808(P38Midi.beat(1 to P38Midi.line(0, 4), steps = 32)))
        assertEquals("the loop", 32, back.synthNotes.steps)
        assertEquals(listOf(0, 96), P38Midi.run { back.synthNotes.places() })
    }

    /** The drums beside it are on the same loop. */
    @Test
    fun theDrumsAndThe808KeepOneLoop() {
        val back = P38Midi.back(P38Midi.with808(P38Midi.beat(0 to P38Midi.line(0), 1 to P38Midi.line(4))).copy(song = listOf(SongPart(0, 3))))
        assertEquals(listOf(48, 48), listOf(back.synthNotes.steps, back.drums.steps))
        assertEquals(listOf(0, 16, 32), P38Midi.run { back.on(0) })
    }

    /** Green control: another program's melody of three bars keeps the piano roll's lengths. */
    @Test
    fun control_anotherProgramsMelodyKeepsTheUsualLengths() {
        val p = P38Midi.foreign(P38Midi.note(0), P38Midi.note(2 * 384)).project
        assertEquals(64, p.synthNotes.steps)
    }

    /** Green control: a song past the longest loop is cut to it. */
    @Test
    fun control_aSongPastTheLongestLoopIsCut() {
        val back = P38Midi.back(P38Midi.with808(P38Midi.beat(1 to P38Midi.line(0))).copy(song = listOf(SongPart(0, 20))))
        assertEquals(256, back.synthNotes.steps)
        assertEquals(16, back.synthNotes.notes.size)
    }
}
