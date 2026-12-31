package com.pocketstudio.model

import com.pocketstudio.model.i18n.tr
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.SortedSet
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** A note of a MIDI file: [start] and [length] in sixteenths × [NoteClip.TICKS_PER_STEP] ticks. */
data class MidiNote(val channel: Int, val pitch: Int, val start: Int, val length: Int, val velocity: Int)

/**
 * Standard MIDI files (type 1) to and from projects. One quarter note = 96 ticks, the piano roll's
 * own resolution, so nothing is rounded on the way out.
 */
object MidiFile {
    const val PPQ = 4 * NoteClip.TICKS_PER_STEP
    const val DRUM_CHANNEL = 9

    /** General MIDI drum note of each pad, in DrumKit order (Kick, Kick 2, Caisse…). */
    val PAD_NOTES = listOf(36, 35, 38, 40, 39, 42, 46, 41, 45, 48, 37, 56, 49, 70, 63, 75)

    // --- Export -----------------------------------------------------------------------------

    /**
     * The project as MIDI: the whole song (scenes chained) when it has one and [song] is set, else
     * the current scene once. Tracks: the first instrument track (channel 1), Acid 303 (2), the
     * added instrument tracks (3 to 9), one for each pad playing the 808 (11 to 16: its line has
     * notes, the drums' channel only has drums), Batterie (10).
     */
    fun export(project: Project, song: Boolean = project.song.isNotEmpty()): ByteArray {
        val scenes = project.allScenes
        val useSong = song && project.song.isNotEmpty()
        // Each song part plays its scene for all its repeats in one go, as the engine does: a loop
        // whose length does not divide the scene's (an acid line of 12 steps) runs on across the
        // repeats instead of starting over.
        // A part written from the live grid: each track its own scene, carrying on from where it was.
        val parts: List<SongPart> = if (useSong) project.song else listOf(SongPart(project.scene.coerceIn(0, scenes.lastIndex)))
        val synth = ArrayList<MidiNote>()
        val acid = ArrayList<MidiNote>()
        val drums = ArrayList<PadHit>()
        val added = project.tracks.associate { it.id to ArrayList<MidiNote>() }
        var at = 0
        parts.forEach { part ->
            if (scenes.getOrNull(part.scene) == null) return@forEach
            val partSteps = project.partSteps(part)
            val partTicks = partSteps * NoteClip.TICKS_PER_STEP
            // A song part leaves out its muted tracks (the timeline).
            fun plays(key: String) = part.plays(key) && scenes.getOrNull(part.sceneFor(key)) != null
            fun sceneOf(key: String) = scenes[part.sceneFor(key)]
            // Steps the track had already played: its notes from there on, those before left out.
            fun skip(key: String) = part.fromBars(key) * project.stepsPerBar
            fun MutableList<MidiNote>.addFrom(key: String, make: (steps: Int, offset: Int) -> List<MidiNote>) {
                val skipped = skip(key) * NoteClip.TICKS_PER_STEP
                this += make(skip(key) + partSteps, at - skipped).filter { it.start >= at }
            }
            if (plays(SongPart.inst(0))) synth.addFrom(SongPart.inst(0)) { steps, off -> loopNotes(sceneOf(SongPart.inst(0)).synthNotes, steps * NoteClip.TICKS_PER_STEP, off) }
            if (plays(SongPart.ACID)) acid.addFrom(SongPart.ACID) { steps, off -> acidNotes(sceneOf(SongPart.ACID).acid, project.acid.root, steps, off) }
            // The drums by the step they are on: a hit moved early on a part's first step stays in the file.
            if (plays(SongPart.DRUMS)) drums += drumNotes(project, sceneOf(SongPart.DRUMS).drums, skip(SongPart.DRUMS), partSteps, at)
            project.tracks.forEach { t ->
                val key = SongPart.inst(t.id)
                if (plays(key)) sceneOf(key).trackNotes[t.id]?.let { clip -> added.getValue(t.id).addFrom(key) { steps, off -> loopNotes(clip, steps * NoteClip.TICKS_PER_STEP, off) } }
            }
            at += partTicks
        }
        // The swing, as heard: every other sixteenth starts late by its share of a sixteenth (the
        // drums already have it, drumNotes).
        val late = swingTicks(project)
        // Notes between the sixteenths (triplets, 1/32), as the engine plays them (NoteTrack): an
        // odd sixteenth starts late and is that much shorter, time inside it squeezed, so a note
        // never passes the next sixteenth (audit 06). On the grid, the same as the drums.
        fun warp(t: Int): Int {
            val step = Math.floorDiv(t, NoteClip.TICKS_PER_STEP)
            val into = Math.floorMod(t, NoteClip.TICKS_PER_STEP)
            if (step % 2 == 0) return t
            return step * NoteClip.TICKS_PER_STEP + late + (into * (NoteClip.TICKS_PER_STEP - late) / NoteClip.TICKS_PER_STEP.toDouble()).roundToInt()
        }
        fun warped(notes: List<MidiNote>) = if (late == 0) notes else notes.map { n ->
            val start = warp(n.start)
            n.copy(start = start, length = (warp(n.start + n.length) - start).coerceAtLeast(1))
        }
        val tempo = (60_000_000.0 / project.tempoBpm).roundToInt()
        val conductor = Track().apply {
            name(project.name)
            meta(0, 0x51, byteArrayOf((tempo shr 16).toByte(), (tempo shr 8).toByte(), tempo.toByte()))
            meta(0, 0x58, byteArrayOf(project.beatsPerBar.toByte(), 2, 24, 8))  // n/4
            // The swing the notes are written with, even none, for [read]: neither it nor a roll can be
            // told from the hits of a file played by hand.
            meta(0, 0x7F, SWING_MARK + late.toByte())
            // How long the piece is: its last bars may be silent, its first ones too.
            meta(0, 0x7F, LENGTH_MARK + int32(at / NoteClip.TICKS_PER_STEP))
            // The swing itself: a whole number of ticks is it only nearly.
            val swing = project.swing.takeIf { it.isFinite() } ?: 0.0
            meta(0, 0x7F, EXACT_SWING_MARK + int32((swing * SWING_UNIT).roundToInt()))
            // The steps of the drum hits heard off them: pushed, pulled or in a roll, nothing in the
            // ticks tells an early hit from the late one of the step before.
            hitsMap(drums.filterNot { it.is808 }, late)?.let { meta(0, 0x7F, HITS_MARK + it) }
        }
        val program = project.instrument?.takeIf { it.bank < 128 }?.program ?: programOf(project.synthEngine)
        val tracks = listOf(
            conductor,
            noteTrack(project.synthTrackName, 0, program, warped(synth)),
            noteTrack(tr("Acid 303"), 1, 38, warped(acid)),  // GM "Synth Bass 1"
        ) + project.tracks.map { t ->
            // Channels 3..9 (index 2..8): never the drums' channel 10.
            noteTrack(t.name, 1 + t.id, t.instrument?.takeIf { it.bank < 128 }?.program ?: programOf(t.engine), warped(added.getValue(t.id)))
        } + drums.filter { it.is808 }.groupBy { it.lane }.toSortedMap().entries.mapIndexed { i, (lane, line) ->
            // Channels 11 to 16 (index 10..15), which no track takes; past six 808 pads, the last is shared.
            val channel = minOf(DRUM_CHANNEL + 1 + i, 15)
            noteTrack(project.padVoices.getValue(lane).name, channel, BASS_PROGRAM, line808(project, lane, line))
        } + noteTrack(tr("Batterie"), DRUM_CHANNEL, null, drums.filterNot { it.is808 }.map { h ->
            MidiNote(DRUM_CHANNEL, PAD_NOTES[h.lane], h.start, h.length, h.velocity)
        })
        val out = ByteArrayOutputStream()
        out.write("MThd".toByteArray())
        out.int32(6)
        out.int16(1)
        out.int16(tracks.size)
        out.int16(PPQ)
        tracks.forEach { t ->
            val body = t.finish()
            out.write("MTrk".toByteArray())
            out.int32(body.size)
            out.write(body)
        }
        return out.toByteArray()
    }

    /** The clip's notes over [sceneTicks], the clip repeating like it does when the scene plays. */
    private fun loopNotes(clip: NoteClip, sceneTicks: Int, offset: Int): List<MidiNote> {
        val out = ArrayList<MidiNote>()
        // A clip of no length (a damaged file) would loop forever.
        if (clip.ticks <= 0 || clip.notes.isEmpty()) return out
        // As heard: an arpeggio or a strum played out, as the engine is sent them.
        val played = clip.performance.expand(clip)
        var loop = 0
        while (loop < sceneTicks) {
            played.forEach { n ->
                val start = loop + n.start
                if (start < sceneTicks) out += MidiNote(0, n.pitch, offset + start, minOf(n.length, sceneTicks - start), velocity(n.velocity))
            }
            loop += clip.ticks
        }
        return out
    }

    private fun acidNotes(acid: AcidPattern, root: Int, sceneSteps: Int, offset: Int): List<MidiNote> {
        val out = ArrayList<MidiNote>()
        val step = NoteClip.TICKS_PER_STEP
        if (acid.length <= 0 || acid.steps.size < acid.length) return out  // a damaged file
        var s = 0
        while (s < sceneSteps) {
            val a = acid.steps[s % acid.length]
            if (a.gate) {
                // A slide into a note overlaps it a little (legato: synths glide there); else half a step.
                val pitch = (root + a.note + 12 * a.octave).coerceIn(0, 127)
                out += MidiNote(1, pitch, offset + s * step, if (acid.holdsIntoNext(s % acid.length)) step + SLIDE_TICKS else step / 2, if (a.accent) 120 else 90)
            }
            s++
        }
        return out
    }

    /** The swing's delay of an odd sixteenth, in ticks. */
    private fun swingTicks(project: Project) = (project.swing * NoteClip.TICKS_PER_STEP).roundToInt()

    /** The General MIDI program of an engine without an instrument of the bank. */
    private fun programOf(engine: Int) = if (engine == InstrumentTrack.ENGINE_808) BASS_PROGRAM else 81  // GM "Lead 2 (sawtooth)"

    private const val BASS_PROGRAM = 38  // GM "Synth Bass 1"

    /** A hit of the pad [lane], on the [step] of the file, as heard: [start] and [length] in ticks, [pitch] its own semitones ([Hit.pitch]), [is808] a note of the tuned 808 rather than a drum. */
    private class PadHit(val lane: Int, val step: Int, val is808: Boolean, val pitch: Int, val start: Int, val length: Int, val velocity: Int)

    /**
     * The hits of [steps] steps of [drums] from its step [from] on, which is at tick [at] of the
     * file, as the engine plays them (Engine::queueStepHits): an odd step late by the swing; a
     * roll's hits evenly over what is left of its step, a triplet's over its steps ([Hit.span],
     * their true length with the swing); the roll's strength along its ramp ([Hit.ramp]); the whole
     * moved by its micro-timing ([Hit.offset]), never before the start of the file.
     */
    private fun drumNotes(project: Project, drums: DrumPattern, from: Int, steps: Int, at: Int): List<PadHit> {
        val out = ArrayList<PadHit>()
        if (drums.steps <= 0) return out  // a damaged file
        val step = NoteClip.TICKS_PER_STEP
        val late = swingTicks(project)
        for (s in from until from + steps) {
            val onGrid = at + (s - from) * step + if (s % 2 == 1) late else 0
            drums.lanes.take(PAD_NOTES.size).forEachIndexed { lane, l ->
                // Phase 37: each pad on its own loop, and a hit with a chance drawn as the engine
                // draws it, at its place in the song (the file is the song heard).
                val local = drums.laneStep(lane, s)
                // A pad with a sound of its own plays that sound, whatever its voice (Engine::startHit).
                val is808 = l.sample == null && project.padVoices[lane]?.kind == PadVoice.BASS_808
                // A triplet over the end of its pad's loop: only its hits before the end, as the engine plays it (Hit.within).
                l.hits[local]?.takeIf { DrumChance.plays(project.drumSeed, lane, at / step + s - from, it.chance) }?.within(local, l.loopSteps(drums.steps))?.let { hit ->
                    val n = hit.repeats.coerceIn(1, DrumPattern.MAX_REPEATS)
                    val span = hit.span.coerceIn(1, Hit.MAX_SPAN)
                    // Over one step, an odd one is shorter by the swing; over several, up to where the step after them starts.
                    val swing = project.swing
                    val length = step * if (span == 1) (if (s % 2 == 1) 1.0 - swing else 1.0)
                        else span + (if ((s + span) % 2 == 1) swing else 0.0) - (if (s % 2 == 1) swing else 0.0)
                    val every = length / n
                    val moved = (hit.offset * PPQ * project.tempoBpm / 60_000).roundToInt()
                    for (k in 0 until n) {
                        val into = (k * every).toInt()
                        val next = if (k + 1 < n) ((k + 1) * every).toInt() else (step * span)
                        val along = if (n > 1) k / (n - 1f) else 1f
                        val v = hit.velocity * when {
                            hit.ramp > 0 -> 1f - ROLL_RAMP * (1f - along)
                            hit.ramp < 0 -> 1f - ROLL_RAMP * along
                            else -> 0.85.pow(k).toFloat()
                        }
                        out += PadHit(lane, at / step + s - from, is808, hit.pitch, (onGrid + moved + into).coerceAtLeast(0), minOf(step / 2, next - into).coerceAtLeast(1), velocity(v))
                    }
                }
            }
        }
        return out
    }

    /**
     * Where the [hits] off their step's start are from, for [read]: for each instant of a drum with
     * one of them, the ticks since the one before, the drum, how many steps, and how far each is
     * from the instant's own. Null when they are all on the grid, the swing [late].
     */
    private fun hitsMap(hits: List<PadHit>, late: Int): ByteArray? {
        val step = NoteClip.TICKS_PER_STEP
        val out = ByteArrayOutputStream()
        var last = 0
        hits.groupBy { it.start to it.lane }.entries.sortedWith(compareBy({ it.key.first }, { it.key.second })).forEach { (at, same) ->
            val (start, lane) = at
            if (same.all { start == it.step * step + if (it.step % 2 == 1) late else 0 }) return@forEach
            out.varLen(start - last)
            last = start
            out.write(PAD_NOTES[lane])
            val steps = same.map { it.step }.distinct().take(MOST_HITS)
            out.write(steps.size)
            steps.forEach { out.write(it - start / step + STEP_ZERO) }
        }
        return out.toByteArray().takeIf { it.isNotEmpty() }
    }

    /** The most steps one instant of a drum can hold: those a hit may be moved from, and the triplets begun before. */
    private const val MOST_HITS = 16

    /** Where the difference of steps of [hitsMap] is zero, on its byte. */
    private const val STEP_ZERO = 64

    /** How far a rising or falling roll goes: from or to half its strength (the app's RAMP_AMOUNT). */
    private const val ROLL_RAMP = 0.5f

    /**
     * The 808 line of the pad [lane] as notes: its tune (the engine's own when not set) and each
     * hit's semitones, one note at a time, held as long as the voice rings: the last one past
     * the end of the piece, as it is heard.
     */
    private fun line808(project: Project, lane: Int, hits: List<PadHit>): List<MidiNote> {
        val voice = project.padVoices.getValue(lane)
        val tune = voice.param(PadVoice.TUNE) ?: DEFAULT_808_TUNE
        val rings = ((voice.param(PadVoice.DECAY) ?: DEFAULT_808_DECAY) * PPQ * project.tempoBpm / 60).roundToInt().coerceAtLeast(1)
        // Two hits moved onto one tick: the later one is heard, as in the engine.
        val line = hits.sortedBy { it.start }.associateBy { it.start }.values.toList()
        return line.mapIndexed { i, h ->
            val length = minOf(rings, line.getOrNull(i + 1)?.let { it.start - h.start } ?: rings).coerceAtLeast(1)
            MidiNote(0, (tune + h.pitch).coerceIn(12f, 72f).roundToInt(), h.start, length, h.velocity)
        }
    }

    // The engine's 808 when a pad has not set its own (DrumKit::defaultsOf).
    private const val DEFAULT_808_TUNE = 36f
    private const val DEFAULT_808_DECAY = 0.8f

    private fun velocity(v: Float) = (v * 127).roundToInt().coerceIn(1, 127)

    private fun noteTrack(name: String, channel: Int, program: Int?, notes: List<MidiNote>): Track = Track().apply {
        name(name)
        if (program != null) event(0, byteArrayOf((0xC0 or channel).toByte(), program.toByte()))
        // Note-offs before note-ons at the same tick, so repeated notes are never cut short. Two
        // notes of one pitch overlapping (a long note under an arpeggio, a note held past the
        // loop's end): the first ends where the next starts, else its note-off would cut the next.
        val events = separated(notes).flatMap { n ->
            listOf(
                Triple(n.start, 1, byteArrayOf((0x90 or channel).toByte(), n.pitch.toByte(), n.velocity.toByte())),
                Triple(n.start + n.length, 0, byteArrayOf((0x80 or channel).toByte(), n.pitch.toByte(), 0)),
            )
        }.sortedWith(compareBy({ it.first }, { it.second }))
        events.forEach { (tick, _, bytes) -> event(tick, bytes) }
    }

    /** [notes] with each note of a pitch ending by the time the next one of that pitch starts (one at the same start: the longer kept). */
    private fun separated(notes: List<MidiNote>): List<MidiNote> =
        notes.groupBy { it.pitch }.values.flatMap { same ->
            val sorted = same.sortedWith(compareBy({ it.start }, { -it.length })).distinctBy { it.start }
            sorted.mapIndexed { i, n ->
                val next = sorted.getOrNull(i + 1) ?: return@mapIndexed n
                if (n.start + n.length > next.start) n.copy(length = next.start - n.start) else n
            }
        }

    private class Track {
        private val bytes = ByteArrayOutputStream()
        private var lastTick = 0

        fun event(tick: Int, data: ByteArray) {
            bytes.varLen(maxOf(0, tick - lastTick))
            lastTick = maxOf(lastTick, tick)
            bytes.write(data)
        }

        fun meta(tick: Int, type: Int, data: ByteArray) {
            event(tick, byteArrayOf(0xFF.toByte(), type.toByte()))
            bytes.varLen(data.size)
            bytes.write(data)
        }

        fun name(text: String) = meta(0, 0x03, text.toByteArray(Charsets.UTF_8).take(127).toByteArray())

        fun finish(): ByteArray {
            meta(lastTick, 0x2F, ByteArray(0))  // end of track
            return bytes.toByteArray()
        }
    }

    private fun ByteArrayOutputStream.varLen(v: Int) {
        var buffer = v and 0x7F
        var rest = v shr 7
        while (rest > 0) {
            buffer = (buffer shl 8) or 0x80 or (rest and 0x7F)
            rest = rest shr 7
        }
        while (true) {
            write(buffer and 0xFF)
            if (buffer and 0x80 != 0) buffer = buffer shr 8 else break
        }
    }

    private fun int32(v: Int) = byteArrayOf((v shr 24).toByte(), (v shr 16).toByte(), (v shr 8).toByte(), v.toByte())
    private fun ByteArrayOutputStream.int32(v: Int) { write(v shr 24); write(v shr 16); write(v shr 8); write(v) }
    private fun ByteArrayOutputStream.int16(v: Int) { write(v shr 8); write(v) }

    // --- Import -----------------------------------------------------------------------------

    /**
     * What a MIDI file holds: its notes (ticks rescaled to ours), its first tempo, if any, and, in
     * a file of this app ([export]), how late its odd sixteenths are, in ticks (null: another program's
     * file) and the [swing] of its project, how many sixteenths it lasts, [steps], and the steps of its drum hits that are off
     * them, [hitSteps], by tick and drum note.
     */
    data class Content(
        val notes: List<MidiNote>, val tempoBpm: Double?, val swingTicks: Int? = null, val steps: Int? = null,
        val swing: Double? = null,
        val hitSteps: Map<Pair<Int, Int>, List<Int>> = emptyMap(),
    )

    /** What comes before the swing in the event only this app writes and reads (0x7D: no maker's number). */
    private val SWING_MARK = mark("PSswing")

    /** The same before the length of the piece in sixteenths, on four bytes. */
    private val LENGTH_MARK = mark("PSlength")

    /** The same before the swing of the project, in [SWING_UNIT]ths, on four bytes. */
    private val EXACT_SWING_MARK = mark("PSexact")
    private const val SWING_UNIT = 10_000

    /** The same before the steps of the drum hits ([hitsMap]). */
    private val HITS_MARK = mark("PShits")

    private fun mark(name: String) = byteArrayOf(0x7D) + name.toByteArray(Charsets.US_ASCII)

    /** What this app wrote after [mark], null when these bytes are another's. */
    private fun ByteArray.after(mark: ByteArray): ByteArray? =
        if (size > mark.size && copyOf(mark.size).contentEquals(mark)) copyOfRange(mark.size, size) else null

    /** Reads a type 0 or 1 file. Throws IOException when it is not a MIDI file. */
    fun read(data: ByteArray): Content {
        val r = Reader(data)
        if (r.text(4) != "MThd") throw IOException(tr("pas un fichier MIDI"))
        val headerLength = r.int32()
        r.int16()  // format
        val tracks = r.int16()
        val division = r.int16()
        r.skip(headerLength - 6)
        if (division <= 0 || division and 0x8000 != 0) throw IOException(tr("fichier MIDI en SMPTE non pris en charge"))
        val notes = ArrayList<MidiNote>()
        var tempo: Double? = null
        var swing: Int? = null
        var steps: Int? = null
        var exact: Double? = null
        var hitSteps = emptyMap<Pair<Int, Int>, List<Int>>()
        repeat(tracks) {
            if (r.remaining < 8) return@repeat
            val id = r.text(4)
            val length = r.int32()
            if (length < 0 || length > r.remaining) throw IOException(tr("fichier MIDI tronqué"))
            if (id != "MTrk") { r.skip(length); return@repeat }
            val end = r.pos + length
            var tick = 0L
            var status = 0
            val open = HashMap<Int, Pair<Long, Int>>()  // channel*128+pitch -> (start, velocity)
            while (r.pos < end) {
                tick += r.varLen()
                var b = r.u8()
                if (b == 0xFF) {
                    val type = r.u8()
                    val len = r.varLen()
                    if (type == 0x51 && len == 3 && tempo == null) {
                        val us = (r.u8() shl 16) or (r.u8() shl 8) or r.u8()
                        if (us > 0) tempo = 60_000_000.0 / us
                    } else if (type == 0x7F && len <= r.remaining) {
                        val said = ByteArray(len) { r.u8().toByte() }
                        said.after(SWING_MARK)?.takeIf { it.size == 1 }?.let { swing = it[0].toInt().coerceIn(0, NoteClip.TICKS_PER_STEP - 1) }
                        said.after(LENGTH_MARK)?.takeIf { it.size == 4 }?.let { steps = Reader(it).int32().takeIf { n -> n > 0 } }
                        said.after(EXACT_SWING_MARK)?.takeIf { it.size == 4 }?.let { exact = Reader(it).int32() / SWING_UNIT.toDouble() }
                        said.after(HITS_MARK)?.let { hitSteps = readHits(it) }
                    } else r.skip(len)
                    continue
                }
                if (b == 0xF0 || b == 0xF7) { r.skip(r.varLen()); continue }
                if (b < 0x80) { r.pos--; b = status } else status = b
                val channel = b and 0x0F
                when (b and 0xF0) {
                    0x90, 0x80 -> {
                        val pitch = r.u8()
                        val vel = r.u8()
                        val key = channel * 128 + pitch
                        val off = b and 0xF0 == 0x80 || vel == 0
                        open.remove(key)?.let { (start, v) ->
                            notes += MidiNote(channel, pitch, scale(start, division), maxOf(1, scale(tick, division) - scale(start, division)), v)
                        }
                        if (!off) open[key] = tick to vel
                    }
                    0xA0, 0xB0, 0xE0 -> r.skip(2)
                    0xC0, 0xD0 -> r.skip(1)
                    else -> throw IOException(tr("événement MIDI inconnu"))
                }
            }
            // A note the track never closes is held to the track's end (a sixteenth at least, to be heard).
            open.forEach { (key, note) ->
                val start = scale(note.first, division)
                notes += MidiNote(key / 128, key % 128, start, maxOf(NoteClip.TICKS_PER_STEP, scale(tick, division) - start), note.second)
            }
            r.pos = end
        }
        return Content(notes.sortedWith(compareBy({ it.start }, { it.pitch })), tempo, swing, steps, exact, hitSteps)
    }

    /** What [hitsMap] wrote; nothing of it when it is damaged. */
    private fun readHits(data: ByteArray): Map<Pair<Int, Int>, List<Int>> = try {
        val r = Reader(data)
        val out = HashMap<Pair<Int, Int>, List<Int>>()
        var tick = 0
        while (r.remaining > 0) {
            tick = Math.addExact(tick, r.varLen())
            val pitch = r.u8()
            val steps = List(r.u8()) { (tick / NoteClip.TICKS_PER_STEP + r.u8() - STEP_ZERO).coerceAtLeast(0) }
            if (steps.size in 1..MOST_HITS) out[tick to pitch] = steps
        }
        out
    } catch (_: IOException) {
        emptyMap()
    } catch (_: ArithmeticException) {
        emptyMap()
    }

    private fun scale(tick: Long, division: Int) = (tick * PPQ / division).coerceAtMost(Int.MAX_VALUE / 2L).toInt()

    /**
     * What an import could not take: [notes] past the longest loop or a clip's room, whole [channels]
     * with no track left to go on, and [drumsWithoutPad], drum notes no pad plays.
     */
    data class LeftOut(val notes: Int = 0, val channels: Int = 0, val drumsWithoutPad: Int = 0) {
        val any: Boolean get() = notes > 0 || channels > 0 || drumsWithoutPad > 0
    }

    /**
     * A project with a file's notes in it, and what is to be told: what of the file was [leftOut], how
     * many of its drum notes came in, [drumHits], those sharing a step too, and whether it swings by
     * hand, no two notes alike, [swingLeft]: the project keeps its own swing then.
     */
    data class Imported(val project: Project, val leftOut: LeftOut, val drumHits: Int = 0, val swingLeft: Boolean = false)

    /** [importCounted], the project alone. */
    fun importInto(project: Project, content: Content): Project = importCounted(project, content).project

    /**
     * Puts imported notes into the project's current scene: channel 10 onto the drum pads (nearest
     * sixteenth, a swung hit or a roll on the step that plays it), every other channel into the piano
     * roll. All of them start on the bar of the file's first event and share one loop of whole bars of
     * the project's time signature (16 bars of 4/4 at most), so the parts stay in time with each other
     * and none comes back sooner than in the file. A file of this app comes back at its own place, on
     * its own length ([Content.steps]), when that is a loop. A drum note no pad plays is as if it were not there.
     * The tempo follows the file when it has one.
     */
    fun importCounted(project: Project, file: Content): Imported {
        // Another program's file: its own swing, else the project's when that is the one its notes were played with.
        val own = swingTicks(project)
        val telling = Swung.telling(file.notes)
        val played = Swung.of(telling)
        val swing = file.swingTicks ?: played?.exact ?: own.takeIf { it >= LEAST_LATE && Swung.isBy(it, telling) }
        // Played by hand, no two notes alike: how late, for the drums' steps, but no setting of the project.
        val byHand = if (swing == null) played?.byHand else null
        val content = if (swing == null || swing == 0) file else file.copy(notes = unswung(file.notes, swing, file.swingTicks != null))
        val step = NoteClip.TICKS_PER_STEP
        val channels = content.notes.filter { it.channel != DRUM_CHANNEL }.groupBy { it.channel }.toSortedMap()
        // One channel per instrument track: the first channel on the first track, the others on new
        // tracks, as long as there is room. Those left out count for nothing in the loop.
        val room = generateSequence(project) { it.addTrack("") }.take(channels.size).count()
        val melodic = channels.entries.take(room).associate { it.key to it.value }
        val drumHits = content.notes.filter { it.channel == DRUM_CHANNEL && padFor(it.pitch) != null }
        val perBar = project.stepsPerBar
        val barTicks = perBar * step
        // A first note a hair before a bar line is on it: its bar is the one it starts, not the one it ends.
        // A drum hit is on a step, the nearest: half of one before the line, less when the last step swings.
        // In a file of this app it is known.
        val app = file.swingTicks != null
        // All of it played ahead, the melodies are as far before the line as the drums.
        val pushed = !app && content.notes.count { (it.start + step / 2) % step - step / 2 <= -HAIR_TICKS } * 4 >= content.notes.size * 3
        val ahead = if (byHand != null) played?.ahead ?: 0 else 0
        val toLine = (step - (swing ?: byHand ?: 0)) / 2 + ahead
        fun home(n: MidiNote) = when {
            n.channel != DRUM_CHANNEL -> n.start + if (pushed) step / 2 else HAIR_TICKS
            else -> content.hitSteps[n.start to n.pitch]?.let { it.min() * step } ?: (n.start + if (app) HAIR_TICKS else toLine).coerceAtLeast(0)
        }
        fun barOf(notes: List<MidiNote>) = notes.minOf(::home) / barTicks * barTicks
        // One, two, four… bars (as the piano roll's lengths), else as many whole bars as fit.
        val mostBars = NoteClip.MAX_STEPS / perBar
        val lengths = (generateSequence(1) { it * 2 }.takeWhile { it < mostBars } + mostBars).map { it * perBar }.toList()
        val maxSteps = lengths.last()
        val all = melodic.values.flatten() + drumHits
        // A file of this app says how long it is: when that is a loop, it comes back as it was, silent
        // bars included (whole bars of this project), and nothing moves.
        val known = content.steps?.let { it.coerceAtMost(maxSteps + 1) + perBar - 1 }?.let { it / perBar * perBar }
            ?.takeIf { it <= maxSteps && all.all { n -> n.start < (maxSteps + if (n.channel >= DRUM_CHANNEL) LATE_STEPS else 0) * step } }
        // A longer song starts there too, and is cut at its end.
        val origin = if (all.isEmpty() || content.steps != null && all.minOf { it.start } < maxSteps * step) 0 else barOf(all)
        // A part that only enters after the longest loop would be empty: it starts on its own bar instead.
        fun originOf(part: List<MidiNote>) = if (known != null || part.minOf { it.start } - origin < maxSteps * step) origin else barOf(part)
        val drumFirst = if (drumHits.isEmpty()) 0 else originOf(drumHits)
        val drumsOn = stepsOfHits(drumHits, drumFirst, swing, byHand ?: 0, ahead, content.hitSteps)
        val drumSteps = if (drumHits.isEmpty()) 0 else barsOfHits(drumsOn, drumFirst, perBar, swing) * perBar
        // The loop holds the start of every note, and its end but for a tail, a beat or
        // a quarter of the loop (a slide into the loop's start, a last chord let ring).
        fun holds(steps: Int) = steps >= drumSteps && melodic.all { (channel, part) ->
            val first = originOf(part)
            // The 808 of a pad, in a file of this app: its last hit may start late, past the end, and rings.
            if (known != null && channel > DRUM_CHANNEL) return@all part.all { it.start < (steps + LATE_STEPS) * step }
            part.all { it.start - first < steps * step && it.start + it.length - first <= steps * step + maxOf(PPQ, steps * step / 4) }
        }
        // The melodies and the drums, all on the same loop; drums alone may have three bars, five…
        val steps = if (melodic.isEmpty()) maxOf(drumSteps, known ?: 0).coerceIn(DrumPattern.MIN_STEPS, maxSteps)
            else (listOfNotNull(known) + lengths.filter { it > (known ?: 0) }).firstOrNull(::holds) ?: maxSteps
        var p = project
        var cut = 0  // notes past the loop or the clip's room
        melodic.entries.forEachIndexed { i, (channel, group) ->
            val first = originOf(group)
            val end = steps * step
            // The 808 of a pad, in a file of this app: its last note rings past the end of the piece. In the
            // loop it ends there, but for a hit on the very last step or late past it, heard whole.
            val rings = known != null && channel > DRUM_CHANNEL
            val inside = group.filter { it.start - first < end + if (rings) LATE_STEPS * step else 0 }
            val notes = inside.map {
                val early = (first - it.start).coerceAtLeast(0)
                val start = (it.start - first + early).coerceAtMost(end - 1)
                val length = (it.length - early).coerceAtLeast(1)
                Note(start, if (rings && start <= end - step) minOf(length, end - start) else length, it.pitch, it.velocity / 127f)
            }
            // Two notes on one start and pitch are one: only the others missing are left out.
            fun cutFrom(clip: NoteClip) = group.size - inside.size + notes.distinctBy { it.start to it.pitch }.size - clip.notes.size
            if (i == 0) {
                // The old track's arpeggio or strum is not the file's: its notes play as written.
                p = p.copy(synthNotes = p.synthNotes.copy(steps = steps, notes = notes, hidden = emptyList(), performance = Performance()).sanitized())
                cut += cutFrom(p.synthNotes)
            } else {
                val next = p.addTrack("Canal ${channel + 1}") ?: return@forEachIndexed
                val t = next.tracks.first { n -> p.tracks.none { it.id == n.id } }
                val clip = NoteClip(steps = steps, notes = notes).sanitized()
                p = next.withTrack(t.copy(notes = clip))
                cut += cutFrom(clip)
            }
        }
        var landed = 0  // drum hits, those sharing a step too
        if (drumHits.isNotEmpty()) {
            // Each pad over the whole pattern: a loop of its own, kept, would cut the file's hits.
            val lanes = p.drums.lanes.map { it.copy(hits = emptyMap(), length = 0) }.toMutableList()
            drumsOn.forEach { (n, s, sure) ->
                val lane = padFor(n.pitch) ?: return@forEach
                val hits = lanes[lane].hits
                if (s >= steps && (sure || n.start - drumFirst >= steps * step)) { cut++; return@forEach }
                landed++
                // A hit only rounded past the loop's end stays on its last step; several on one step: the loudest is heard.
                val at = s.coerceAtMost(steps - 1)
                val velocity = maxOf(n.velocity / 127f, hits[at]?.velocity ?: 0f)
                lanes[lane] = lanes[lane].copy(hits = hits + (at to Hit(velocity)))
            }
            p = p.copy(drums = p.drums.copy(steps = steps, lanes = lanes))
        }
        content.tempoBpm?.let { p = p.copy(tempoBpm = it) }
        // Its notes are back on the grid: without its swing, they would no longer be played as they were.
        // To a tick, another program's rounding, the project's own swing is the file's.
        swing?.let {
            p = p.copy(swing = when {
                app -> content.swing?.takeIf { exact -> abs(exact * step - it) <= 1 } ?: (it / step.toDouble())
                it > 0 && abs(own - it) <= 1 -> project.swing
                else -> it / step.toDouble()
            })
        }
        val padless = content.notes.count { it.channel == DRUM_CHANNEL && padFor(it.pitch) == null }
        return Imported(p.sanitized(), LeftOut(cut, channels.size - melodic.size, padless), landed, swing == null && (byHand != null || played?.unsure == true || Swung.eighths(telling) || Swung.inPart(telling)))
    }

    /**
     * The [notes] of the instruments back on the grid, in a file whose odd sixteenths are [late]: the
     * [app]'s own had been squeezed after it. A note before the swung place was put there in another
     * program. Nothing the app plays sounds between the straight place of an odd sixteenth and its
     * swung one: it goes to the nearer end of that hole, still before the next note of its key. The
     * 808 of a pad alone may be there in the app's own file, played early: it is on the sixteenth.
     */
    private fun unswung(notes: List<MidiNote>, late: Int, app: Boolean): List<MidiNote> {
        val step = NoteClip.TICKS_PER_STEP
        fun back(t: Int, pad: Boolean): Int {
            val into = t % step
            return when {
                t / step % 2 == 0 -> t
                // A tick aside, another program's rounding, is on it.
                into >= late - 1 || pad -> t - into + ((into - late).coerceAtLeast(0) * step / (step - late).toDouble()).roundToInt()
                into + 1 <= late - into -> t - into - 1
                else -> t - into
            }
        }
        val (drums, melodic) = notes.partition { it.channel == DRUM_CHANNEL }
        return drums + melodic.groupBy { it.channel to it.pitch }.flatMap { (key, same) ->
            val pad = app && key.first > DRUM_CHANNEL
            // From the last to the first: two notes of the file stay two, in their order.
            val starts = HashMap<Int, Int>()
            var next = Int.MAX_VALUE
            same.map { it.start }.distinct().sortedDescending().forEach { t ->
                next = minOf(back(t, pad), next - 1).coerceAtLeast(0)
                starts[t] = next
            }
            same.map { n ->
                val start = starts.getValue(n.start)
                n.copy(start = start, length = (back(n.start + n.length, pad) - start).coerceAtLeast(1))
            }
        }
    }

    /** A drum note of a file on a [step] of the pattern, [sure] when the file says so. */
    private data class OnStep(val note: MidiNote, val step: Int, val sure: Boolean = false)

    /**
     * Each of the [hits] with its step from [first] on: the one a file of this app tells ([told], by
     * tick and drum; two hits of a drum on one instant are one note there, on two steps), else the
     * nearest, and the step of its first one for a roll's. The odd sixteenths are late by the
     * [swing], when it is known, else by about [byHand], every hit [ahead] of the beat (after it,
     * below zero). When the swing is not known, a roll starts on a step, a hair aside: from anywhere
     * else, two hits near each other are as likely played by hand.
     */
    private fun stepsOfHits(hits: List<MidiNote>, first: Int, swing: Int?, byHand: Int, ahead: Int, told: Map<Pair<Int, Int>, List<Int>>): List<OnStep> {
        val step = NoteClip.TICKS_PER_STEP
        fun at(n: MidiNote) = (n.start - first).coerceAtLeast(0)
        val late = swing ?: byHand
        fun place(s: Int) = s * step - ahead + if (s % 2 == 1) late else 0
        val (known, others) = hits.partition { it.start to it.pitch in told }
        val steps = HashMap<Pair<Int, Int>, Int>()  // by drum and tick
        for ((pitch, ofDrum) in others.groupBy { it.pitch }) {
            val ticks = ofDrum.map(::at).toSortedSet()
            val rolled = HashSet<Int>()
            for (t in ticks) if (pitch to t !in steps) {
                // As near to two steps: the one the swing does not move.
                val s = (((t + minOf(ahead, 0)) / step).coerceAtLeast(0)..(t + maxOf(ahead, 0)) / step + 1).minWith(compareBy({ abs(t - place(it)) }, { if (swing == null) -it else it % 2 }))
                // By hand, a step has one roll, and the only hit near the next step is that one's.
                val near = if (swing == null) ticks.headSet(nextHit(ticks, place(s + 1))) else ticks
                val shorter = step - if (s % 2 == 1) late else 0
                val aside = abs(t - place(s))
                val alone = swing == null && (aside > HAIR_TICKS || !rolled.add(s))
                val fast = if (alone || swing != null) emptySet() else rollFrom(t, shorter, exact = true, holes = false, pairs = false, ticks.headSet((s + 1) * step - 1))
                val roll = when {
                    alone -> emptySet()
                    // So fast and even that its last hit is near the next step for good.
                    fast.any { it !in near } -> fast
                    else -> rollFrom(t, shorter, exact = swing == 0, holes = swing == null, pairs = swing != null || aside <= 1, near)
                }
                for (hit in roll + t) steps.putIfAbsent(pitch to hit, s)
            }
        }
        return known.flatMap { n -> told.getValue(n.start to n.pitch).map { OnStep(n, (it - first / step).coerceAtLeast(0), sure = true) } } +
            others.map { OnStep(it, steps.getValue(it.pitch to at(it))) }
    }

    /**
     * How another program's file swings its sixteenths: [exact], the odd ones late by that many ticks,
     * by the grid, every note on its place or a tick aside; else [byHand], about that late, all of it
     * played [ahead] of the beat, or after it; else perhaps so, [unsure], too few notes telling.
     */
    private class Swung(val exact: Int?, val byHand: Int?, val unsure: Boolean = false, val ahead: Int = 0) {
        companion object {
            private const val STEP = NoteClip.TICKS_PER_STEP
            private const val PAIR = 2 * STEP

            /** How far a note is from its pair of sixteenths, a hair before it included. */
            private fun MidiNote.into() = (start + HAIR_TICKS) % PAIR - HAIR_TICKS

            /** The part a note is of, and the pair of sixteenths it is in. */
            private fun line(n: MidiNote) = if (n.channel == DRUM_CHANNEL) n.pitch else -1 - n.channel
            private fun pair(n: MidiNote) = (n.start + HAIR_TICKS) / PAIR

            /** The notes between two eighths, then those on them. */
            private fun split(notes: List<MidiNote>) = notes.partition { it.into() > HAIR_TICKS + 1 }

            /** The [notes] without the hits a roll repeats, up to half a step after another of its drum and off the eighths. */
            fun telling(notes: List<MidiNote>): List<MidiNote> {
                val last = HashMap<Int, Int>()
                return notes.sortedBy { it.start }.filter { n ->
                    if (n.channel != DRUM_CHANNEL) return@filter true
                    val before = last.put(n.pitch, n.start)
                    before == null || n.start == before || n.start - before > STEP / 2 || abs(n.into()) <= LEAST_LATE
                }
            }

            /** The swing of [notes]; null when they are straight, in triplets, or too few to tell. */
            fun of(notes: List<MidiNote>): Swung? {
                val (odd, even) = split(notes)
                val mode = odd.groupingBy { it.into() - STEP }.eachCount().maxByOrNull { it.value }?.key ?: return null
                if (mode in LEAST_LATE..MOST_LATE && isBy(mode, notes, all = true)) return when {
                    sure(odd, even, mode) -> Swung(mode, null)
                    // Later, they may be 1/32 or grace notes, when each has the note it leads to.
                    mode < STEP / 2 - 1 || !leading(odd, even) -> Swung(null, mode.takeIf { odd.size > 1 }, unsure = true)
                    else -> null
                }
                return played(notes)
            }

            /**
             * The swing of [notes] played by hand: where its eighths are, ahead of the beat or after it, and
             * how late its sixteenths, both as near as can be to all of the notes. None when these are as
             * near to a straight beat, one hand's own unevenness aside, or when too many are near neither.
             */
            private fun played(notes: List<MidiNote>): Swung? {
                // A hit at the very start may have been cut there: it tells no place.
                val places = IntArray(PAIR).also { all -> notes.filter { it.start > 0 }.forEach { all[it.start % PAIR]++ } }
                fun off(place: Int, at: Int) = Math.floorMod(place - at + STEP, PAIR).let { abs(it - STEP) }
                fun cost(at: Int, late: Int) = places.indices.sumOf { places[it] * minOf(off(it, at), off(it, at + STEP + late)) }
                val (at, late) = (-MOST_EARLY..MOST_EARLY).flatMap { at -> (0..MOST_LATE).map { at to it } }
                    .minWith(compareBy({ (at, late) -> cost(at, late) }, { (_, late) -> late }, { (at, _) -> abs(at) }))
                if (late < HAND_LATE) return null
                val moved = notes.map { it.copy(start = it.start - at + PAIR) }
                val (odd, even) = moved.partition { off(it.start, STEP + late) < off(it.start, 0) }
                if (odd.isEmpty() || even.isEmpty()) return null
                val uneven = cost(at, late).toDouble() / places.sum()
                val straight = (1 - STEP / 2 until STEP / 2).minOf { cost(it, 0) }
                if (straight < NEARER * cost(at, late) + 1) return null
                // Very late, they are near the next eighth, as a straight one played early is.
                val sure = late >= UNEVEN * maxOf(uneven, 1.0) * sqrt(1.0 / odd.size + 1.0 / even.size) &&
                    STEP - late >= APART * uneven
                if (!sure || odd.count { off(it.start, STEP + late) <= HAIR_TICKS } * 4 < odd.size * 3) return null
                return when {
                    odd.size >= SWUNG_HITS && sure(odd, even, late) -> Swung(null, late, ahead = -at)
                    late < STEP / 2 - 1 || !leading(odd, even) ->
                        // So few of them are only moved when the straight steps are far.
                        if (at + late in FAR until STEP && late <= FEW_LATE) Swung(null, late, unsure = true, ahead = -at) else Swung(null, null, unsure = true)
                    else -> null
                }
            }

            /** Whether [notes] are on the grid swung by [late], a tick aside: [all] of them, or three quarters of the odd ones. */
            fun isBy(late: Int, notes: List<MidiNote>, all: Boolean = false): Boolean {
                val (odd, even) = split(notes)
                val on = odd.count { abs(it.into() - STEP - late) <= 1 }
                return if (all) on == odd.size && even.all { abs(it.into()) <= 1 } else on > 0 && on * 4 >= odd.size * 3
            }

            /**
             * Whether enough of the [odd] notes are no doubt swung. Between two [even] ones of its line it
             * is their middle one; before the next one alone, very late, it may be its grace note. Half a
             * sixteenth late is also the place of a 1/32, an ornament: only a run of them is a swing.
             */
            private fun sure(odd: List<MidiNote>, even: List<MidiNote>, late: Int): Boolean {
                val evens = even.map { line(it) to pair(it) }.toSet()
                val odds = odd.map { line(it) to pair(it) }.toSet()
                return odd.distinctBy { line(it) to pair(it) }.count { n ->
                    val at = pair(n)
                    fun on(pair: Int) = line(n) to pair in evens
                    when {
                        abs(late - STEP / 2) <= 1 -> on(at) && (line(n) to at - 1 in odds || line(n) to at + 1 in odds)
                        else -> on(at) || late < STEP / 2 && !on(at + 1)
                    }
                } >= SWUNG_HITS
            }

            /** Whether each of the [odd] notes, the last aside, leads to one of the [even] ones of its line; a line without any tells nothing. */
            private fun leading(odd: List<MidiNote>, even: List<MidiNote>): Boolean {
                val evens = even.map { line(it) to pair(it) }.toSet()
                val lines = even.map(::line).toSet()
                val last = odd.maxOf(::pair)
                return odd.all { pair(it) == last || line(it) !in lines || line(it) to pair(it) + 1 in evens }
            }

            /** Whether one part of [notes] swings by the grid, whatever the others do. */
            fun inPart(notes: List<MidiNote>): Boolean = notes.groupBy(::line).values.any { of(it)?.exact != null }

            /** Whether it is the eighths that swing, which the app has no setting for: the off-beats late, nothing much before them. */
            fun eighths(notes: List<MidiNote>): Boolean {
                val beat = 2 * PAIR
                val played = notes.map { (it.start + HAIR_TICKS) % beat - HAIR_TICKS }
                // All of it late as a whole does not swing.
                val behind = played.filter { it < STEP / 2 - 1 }.sorted().let { if (it.isEmpty()) 0 else it[it.size / 2].coerceAtLeast(0) }
                val into = played.map { it - behind }
                val late = into.filter { it in STEP + STEP / 2..3 * STEP }.map { it - PAIR }.sorted()
                val before = into.count { it in HAIR_TICKS + 1 until STEP + STEP / 2 }
                val after = into.count { it > 3 * STEP }
                return late.size >= SWUNG_HITS && late[late.size / 2] in HAND_LATE until STEP - 1 &&
                    late.count { it in LEAST_LATE until STEP - 1 } * 4 >= late.size * 3 && (before + after) * 4 <= late.size
            }
        }
    }

    /** Where a roll must stop, among one drum's [ticks], for the step at [place] to keep its own hit, on it or a hair before. */
    private fun nextHit(ticks: SortedSet<Int>, place: Int): Int =
        ticks.subSet(place - HAIR_TICKS / 2 - 1, place + HAIR_TICKS + 1).minByOrNull { abs(it - place) }?.coerceAtMost(place - 1) ?: (place - 1)

    /**
     * The other hits, among one drum's [ticks], of the roll [export] writes from [t] on: evenly over
     * the [length] of its step, all of them there, so that a hit played early after it is not one of
     * them. None for a hit alone. At the start of the file, which cuts a roll played early, it may
     * have begun before. Not [exact]: a tick aside, the swing's length being rounded. With [holes], one
     * of its hits may be missing, but the last. Two hits alone are a roll only with [pairs]: by hand,
     * away from the step itself, they are two sixteenths.
     */
    private fun rollFrom(t: Int, length: Int, exact: Boolean, holes: Boolean, pairs: Boolean, ticks: Set<Int>): Set<Int> {
        var best = emptySet<Int>()
        for (begin in t downTo if (t == 0) -NoteClip.TICKS_PER_STEP / 2 else t) for (n in DrumPattern.MAX_REPEATS downTo 2) {
            val due = (1 until n).map { begin + it * length / n }.filter { it > t }.distinct()
            // One hit each: two of the roll are never the same one.
            val found = due.mapNotNull { d -> (if (exact) listOf(d) else listOf(d, d - 1, d + 1)).firstOrNull { it > t && it in ticks } }.toSet()
            if (n == 2 && !pairs) continue
            val whole = found.size == due.size || holes && due.size >= 3 && found.size == due.size - 1 && found.any { abs(it - due.last()) <= 1 }
            if (whole && found.size > best.size) best = found
        }
        return best
    }

    /** How many bars of [perBar] steps from [first] on hold [hits]. */
    private fun barsOfHits(hits: List<OnStep>, first: Int, perBar: Int, swing: Int?): Int {
        val step = NoteClip.TICKS_PER_STEP
        val ticks = hits.map { it.note.pitch to it.note.start }.toSet()
        val taken = hits.map { padFor(it.note.pitch) to it.step }.toSet()
        // A hit a hair before a bar line is on it, and the loop holds that bar too. Earlier than that it
        // stays on the last step, unless its pad already plays there: it would be lost. The end of a
        // roll belongs to the bar it is in and adds none.
        return hits.distinct().maxOf { (n, s, sure) ->
            val at = (n.start - first).coerceAtLeast(0)
            val before = s * step - at
            val onStep = when {
                sure -> s
                swing != null -> if (before > HAIR_TICKS) at / step else s
                before <= 0 || s % perBar != 0 -> minOf(at / step, s)
                (1..ROLL_GAP_TICKS).any { n.pitch to n.start - it in ticks } -> at / step
                before <= HAIR_TICKS || before <= MOST_EARLY && padFor(n.pitch) to s - 1 in taken -> s
                else -> at / step
            }
            onStep / perBar + 1
        }
    }

    /** Played ahead of a bar line by more than that, a hit is as likely the end of the bar before. */
    private const val MOST_EARLY = NoteClip.TICKS_PER_STEP / 3

    /** How far a slide's note goes over the next one ([acidNotes]). */
    private const val SLIDE_TICKS = NoteClip.TICKS_PER_STEP / 4

    /** How far past its step a hit is moved late at most, in steps: 50 ms at 300 BPM is one, the swing under another. */
    private const val LATE_STEPS = 2

    /** The latest a swung sixteenth is, in ticks: the app's own most, [Project.swing] at three quarters. */
    private const val MOST_LATE = NoteClip.TICKS_PER_STEP * 3 / 4

    /** The lightest swing there is, in ticks: under it, another program's rounding. */
    private const val LEAST_LATE = 2

    /** The lightest swing by hand told from uneven playing, in ticks. */
    private const val HAND_LATE = 3

    /** By how many times a hand's own unevenness a swing is told from it. */
    private const val UNEVEN = 2.5

    /** How many times nearer to its notes than a straight beat a swing by hand is. */
    private const val NEARER = 1.3

    /** By how many times a hand's own unevenness its late sixteenths are apart from the eighths after them. */
    private const val APART = 7

    /** The latest that few swung sixteenths are, in ticks: later, they are as likely an uneven hand's straight eighths. */
    private const val FEW_LATE = NoteClip.TICKS_PER_STEP * 2 / 3

    /** From that late, a sixteenth is about as near to the step after its own. */
    private const val FAR = 10

    /** How many swung notes make a swing. */
    private const val SWUNG_HITS = 4

    /** How early a hit still counts as played on the bar line: under a quarter of a step. */
    private const val HAIR_TICKS = NoteClip.TICKS_PER_STEP / 4 - 1

    /** Two hits of one pad this close are a roll's: half a step, the gap of two even hits in one step. */
    private const val ROLL_GAP_TICKS = NoteClip.TICKS_PER_STEP / 2

    /** The pad playing a GM drum note: its own one, else the closest family (kick, snare, hats…). */
    fun padFor(note: Int): Int? {
        PAD_NOTES.indexOf(note).takeIf { it >= 0 }?.let { return it }
        return when (note) {
            34 -> 1
            44 -> 5                        // pedal hi-hat
            43 -> 7                        // low floor tom
            47 -> 8
            50 -> 9
            51, 52, 55, 57, 59 -> 12       // other cymbals
            53 -> 11                       // ride bell
            54, 69, 82 -> 13               // tambourine, cabasa, shaker
            in 60..68 -> 14                // bongos, congas, timbales, agogo
            in 71..81 -> 15                // whistles, guiro, claves, blocks, cuica, triangle
            else -> null
        }
    }

    private class Reader(val data: ByteArray) {
        var pos = 0
        val remaining get() = data.size - pos
        fun u8(): Int { if (pos >= data.size) throw IOException(tr("fichier MIDI tronqué")); return data[pos++].toInt() and 0xFF }
        fun int16() = (u8() shl 8) or u8()
        fun int32() = (u8() shl 24) or (u8() shl 16) or (u8() shl 8) or u8()
        fun text(n: Int) = String(ByteArray(n) { u8().toByte() }, Charsets.US_ASCII)
        fun skip(n: Int) { if (n < 0 || pos + n > data.size) throw IOException(tr("fichier MIDI tronqué")); pos += n }
        fun varLen(): Int {
            var v = 0
            repeat(4) {
                val b = u8()
                v = (v shl 7) or (b and 0x7F)
                if (b and 0x80 == 0) return v
            }
            throw IOException(tr("fichier MIDI abîmé"))
        }
    }
}
