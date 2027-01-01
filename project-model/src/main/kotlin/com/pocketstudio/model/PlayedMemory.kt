package com.pocketstudio.model

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * « Garder ce que je viens de jouer »: the keys and pads played lately, kept even when nothing is
 * recorded, so that the last bars played can still be kept afterwards (retroactive recording).
 *
 * A ring of [capacity] events in arrays made once: playing a note writes a few numbers and never
 * allocates (the keyboard calls it on every key). The oldest events go first. Positions are in
 * sixteenths on one continuous clock per [epoch] (the transport's while it plays, the wall clock at
 * the project's tempo while stopped); a new epoch starts each time that clock changes, and a
 * capture only takes the last one played on (two clocks do not line up): what was just played is
 * still there once the music stopped (T17-02).
 *
 * Not thread safe: the screen's thread only.
 */
class PlayedMemory(val capacity: Int = 2048) {
    private val kind = ByteArray(capacity)  // NOTE or PAD
    private val track = IntArray(capacity)  // instrument track, or the pad's lane
    private val pitch = IntArray(capacity)
    private val velocity = FloatArray(capacity)
    private val start = DoubleArray(capacity)
    private val end = DoubleArray(capacity)  // NaN while the key is held
    private val lineOf = DoubleArray(capacity)  // where the part it was played in began, on the same clock
    private val epochOf = IntArray(capacity)
    private val playingOf = BooleanArray(capacity)  // that epoch's [epochPlaying]
    private var head = 0  // the next slot written
    private var count = 0

    /** Keys up on their track (as the app names them) that the sustain pedal still holds: their notes end with it. One entry a key let go: two of the same note end both (S-80-2). */
    val pedalled = ArrayList<Long>()

    /** Where each key was last pressed, on the clock of [epoch] (NaN: not on this one, or its note is written). */
    val downAt = DoubleArray(128) { Double.NaN }

    /** How long each key still down when the clock last changed had been held by then (NaN: it was up, or nobody knows). */
    val heldBefore = DoubleArray(128) { Double.NaN }

    /** What was played on tracks that are gone, by the track itself (its number may come back on another one). */
    private class Aside(val owner: Any, val events: List<Event>)
    private class Event(val pitch: Int, val velocity: Float, val start: Double, val end: Double, val line: Double, val epoch: Int, val playing: Boolean)
    private val aside = ArrayList<Aside>()

    /** The clock the next events count on; see [newEpoch]. */
    var epoch = 0
        private set

    /** True when the clock of [epoch] is the transport's (the bars line up with the music). */
    var epochPlaying = false
        private set

    /** The clock changes (play, stop): what comes next counts on another one. [at]: where the old one was (NaN: unknown). */
    fun newEpoch(playing: Boolean, at: Double = Double.NaN) {
        epoch++
        epochPlaying = playing
        for (i in downAt.indices) heldBefore[i] = at - downAt[i]
        downAt.fill(Double.NaN)
        // Keys held across the change end there (their end is unknown on the new clock).
        for (i in 0 until count) {
            val k = slot(i)
            if (end[k].isNaN() && epochOf[k] == epoch - 1) {
                val shortest = start[k] + MIN_NOTE_STEPS
                end[k] = if (at.isNaN()) shortest else maxOf(at, shortest)
            }
        }
    }

    val isEmpty: Boolean get() = count == 0

    /** Nothing played on the current clock. */
    val isEmptyNow: Boolean get() = count == 0 || epochOf[slot(count - 1)] != epoch

    /** The last event's start on the current clock (NaN when none). */
    val lastAt: Double get() = if (isEmptyNow) Double.NaN else start[slot(count - 1)]

    /** Forgets the [keys], the [pads], or both; the others stay, in their order. */
    fun clear(keys: Boolean = true, pads: Boolean = true) {
        if (keys) aside.clear()
        drop { k -> if (kind[k] == NOTE) keys else pads }
    }

    /**
     * Forgets the notes of instrument track [id] (deleted: its number may come back on a new one); those of [owner], the
     * track itself, are put aside for [giveBack]. True when other notes are left.
     */
    fun forgetTrack(id: Int, owner: Any? = null): Boolean {
        val its = if (owner == null) emptyList() else (0 until count).map { slot(it) }.filter { kind[it] == NOTE && track[it] == id }.map { k ->
            Event(pitch[k], velocity[k], start[k], if (end[k].isNaN()) start[k] + MIN_NOTE_STEPS else end[k], lineOf[k], epochOf[k], playingOf[k])
        }
        if (owner != null && its.isNotEmpty()) {
            aside += Aside(owner, its)
            if (aside.size > MAX_ASIDE) aside.removeAt(0)
        }
        drop { k -> kind[k] == NOTE && track[k] == id }
        return (0 until count).any { kind[slot(it)] == NOTE }
    }

    /** Track [id] is back and it is [owner], the very one that had gone: its notes too, in the order they were played. True when there were some. */
    fun giveBack(id: Int, owner: Any): Boolean {
        val its = aside.filter { it.owner === owner }
        if (its.isEmpty()) return false
        aside.removeAll(its)
        // Every event is written again, oldest first: the ring keeps the last ones when there are too many.
        class Kept(val kind: Byte, val track: Int, val event: Event)
        val now = (0 until count).map { slot(it) }.map { k ->
            Kept(kind[k], track[k], Event(pitch[k], velocity[k], start[k], end[k], lineOf[k], epochOf[k], playingOf[k]))
        }
        val all = (its.flatMap { a -> a.events.map { Kept(NOTE, id, it) } } + now).sortedWith(compareBy({ it.event.epoch }, { it.event.start }))
        head = 0
        count = 0
        all.forEach { it.event.let { e -> push(it.kind, it.track, e.pitch, e.velocity, e.start, e.end, e.line, e.epoch, e.playing) } }
        return true
    }

    private inline fun drop(gone: (Int) -> Boolean) {
        val first = slot(0)
        var left = 0
        for (i in 0 until count) {
            val k = (first + i) % capacity
            if (gone(k)) continue
            val to = (first + left++) % capacity
            if (to == k) continue
            kind[to] = kind[k]
            track[to] = track[k]
            pitch[to] = pitch[k]
            velocity[to] = velocity[k]
            start[to] = start[k]
            end[to] = end[k]
            lineOf[to] = lineOf[k]
            epochOf[to] = epochOf[k]
            playingOf[to] = playingOf[k]
        }
        head = (first + left) % capacity
        count = left
    }

    private fun slot(i: Int): Int = Math.floorMod(head - count + i, capacity)

    private fun push(k: Byte, t: Int, p: Int, v: Float, at: Double, until: Double, line: Double, on: Int = epoch, playing: Boolean = epochPlaying) {
        kind[head] = k
        track[head] = t
        pitch[head] = p
        velocity[head] = v
        start[head] = at
        end[head] = until
        lineOf[head] = line
        epochOf[head] = on
        playingOf[head] = playing
        head = (head + 1) % capacity
        if (count < capacity) count++
    }

    /**
     * Key [p] down on instrument track [t] at [at] sixteenths. [line]: where the loops heard began on this
     * clock (the song part's first step): the bars kept count from there.
     */
    fun noteOn(t: Int, p: Int, v: Float, at: Double, line: Double = 0.0) = push(NOTE, t, p, v, at, Double.NaN, line)

    /**
     * Key [p] up on track [t] at [at]: its note gets its end. S-80-2: two keys of a controller may give the same
     * note (a scale that brings them together): the first one ends where the second was pressed, as it sounds, and
     * the second with the last key let go.
     */
    fun noteOff(t: Int, p: Int, at: Double) {
        var oldest = -1
        var next = Double.NaN
        for (i in count - 1 downTo 0) {
            val k = slot(i)
            if (kind[k] == NOTE && track[k] == t && pitch[k] == p && end[k].isNaN() && epochOf[k] == epoch) {
                if (oldest >= 0) next = start[oldest]
                oldest = k
            }
        }
        if (oldest >= 0) end[oldest] = maxOf(if (next.isNaN()) at else minOf(at, next), start[oldest] + MIN_NOTE_STEPS)
    }

    /** The notes of track [t] played from [from] on, on the clock of the last thing played, as they were; keys still down end at [now]. */
    fun notesSince(t: Int, from: Double, now: Double): List<KeptNote> {
        if (count == 0) return emptyList()
        val clock = epochOf[slot(count - 1)]
        return (0 until count).map { slot(it) }.filter { kind[it] == NOTE && track[it] == t && epochOf[it] == clock && start[it] >= from }.map { k ->
            KeptNote(t, pitch[k], velocity[k], start[k], (if (end[k].isNaN()) now - start[k] else end[k] - start[k]).coerceAtLeast(MIN_NOTE_STEPS))
        }
    }

    /** Pad [lane] hit at [at]; [line] as in [noteOn]. */
    fun pad(lane: Int, v: Float, at: Double, line: Double = 0.0) = push(PAD, lane, 0, v, at, at, line)

    /** A note kept: [start] and [length] in sixteenths from the capture's first bar line. */
    data class KeptNote(val track: Int, val pitch: Int, val velocity: Float, val start: Double, val length: Double)

    /** A pad hit kept, [at] sixteenths from the capture's first bar line. */
    data class KeptHit(val lane: Int, val velocity: Float, val at: Double)

    /**
     * What was played over the last [bars] bars of [stepsPerBar] up to the last event, on the clock it was played on:
     * [firstBar] is the bar the capture starts on, counted from where the loops of its last event began, [bars] how many it covers, from
     * the bar of its first event to the bar of its last. On the wall clock (stopped) the bars are
     * the player's own: the first note starts the first bar. Played over more than [bars] bars, the
     * oldest notes leave, never the last ones. Keys still held end at [now].
     * S-prises-2: a key or a pad tried alone long after (or on another clock) does not hide what was played before it.
     */
    data class Capture(val notes: List<KeptNote>, val hits: List<KeptHit>, val firstBar: Int, val bars: Int, val playing: Boolean) {
        val isEmpty: Boolean get() = notes.isEmpty() && hits.isEmpty()
    }

    /** [keys], [pads]: which are kept (audit ultra round 1, n° 31: the Clavier's « Garder » keeps the keys alone, not a pad hit touched before). */
    fun capture(now: Double, bars: Int, stepsPerBar: Int, keys: Boolean = true, pads: Boolean = true): Capture {
        @Suppress("NAME_SHADOWING") val bars = bars.coerceAtLeast(1)
        val bar = stepsPerBar.coerceAtLeast(1).toDouble()
        fun wanted(k: Int) = if (kind[k] == NOTE) keys else pads
        val events = (0 until count).map { slot(it) }.filter { wanted(it) }
        if (events.isEmpty()) return Capture(emptyList(), emptyList(), 0, 0, epochPlaying)
        fun firstLineOf(last: Int) = (floor(start[last] / bar) - (bars - 1)) * bar
        fun with(k: Int, last: Int) = epochOf[k] == epochOf[last] && start[k] <= start[last] &&
            if (playingOf[last]) start[k] >= firstLineOf(last) - EARLY_STEPS else start[k] > start[last] - bars * bar
        // Only neighbours can be together: the events are in the order they were played.
        val lastOne = events.indices.reversed().firstOrNull { it > 0 && with(events[it - 1], events[it]) }?.let { events[it] } ?: events.last()
        val onMusic = playingOf[lastOne]
        val last = start[lastOne]
        // On the transport: the bar of the last event and the ones before it, up to [bars] in all.
        fun taken(k: Int) = with(k, lastOne) && wanted(k)
        var first = last
        for (i in 0 until count) {
            val k = slot(i)
            if (taken(k)) first = minOf(first, start[k])
        }
        // On the transport, the bar lines are the music's; on the wall clock, the first note's.
        val origin = if (onMusic) floor((first + EARLY_STEPS) / bar) * bar else first
        val span = ((floor((last - origin) / bar) + 1).toInt()).coerceIn(1, bars)
        val notes = ArrayList<KeptNote>()
        val hits = ArrayList<KeptHit>()
        for (i in 0 until count) {
            val k = slot(i)
            if (!taken(k)) continue
            val at = (start[k] - origin).coerceAtLeast(0.0)
            if (at >= span * bar) continue
            if (kind[k] == NOTE) {
                val until = if (end[k].isNaN()) now else end[k]
                notes += KeptNote(track[k], pitch[k], velocity[k], at, (until - start[k]).coerceAtLeast(MIN_NOTE_STEPS))
            } else {
                hits += KeptHit(track[k], velocity[k], at)
            }
        }
        return Capture(notes, hits, ((origin - if (onMusic) lineOf[lastOne] else 0.0) / bar).roundToInt(), span, onMusic)
    }

    companion object {
        const val NOTE: Byte = 0
        const val PAD: Byte = 1
        /** The shortest note kept (half a sixteenth). */
        const val MIN_NOTE_STEPS = 0.5
        /** A note up to this much before a bar line (played a hair early) starts that bar. */
        const val EARLY_STEPS = 0.5
        /** Bars kept by « Garder ce que je viens de jouer ». */
        const val BARS = 8
        /** Gone tracks whose notes are put aside. */
        private const val MAX_ASIDE = 8
    }
}

/**
 * [capture] (see [PlayedMemory.capture]) written into instrument track [id]'s notes, unchanged where
 * it was played: the loop grows to hold it (whole bars, up to [NoteClip.MAX_STEPS]); played on the
 * music's clock, each note keeps its place in the loop heard ([PlayedMemory.Capture.firstBar]),
 * else the first note starts the loop. The notes already there stay. Null when nothing of that
 * track was played.
 */
fun NoteClip.withCaptured(capture: PlayedMemory.Capture, id: Int, stepsPerBar: Int): NoteClip? {
    val bar = stepsPerBar.coerceAtLeast(1)
    val longest = NoteClip.MAX_STEPS / bar * bar
    // More bars than the longest loop holds: the last ones that fit (folded, they would land on each other).
    val over = (capture.bars - longest / bar).coerceAtLeast(0)
    val mine = capture.notes.filter { it.track == id && it.start >= over * bar }.map { it.copy(start = it.start - over * bar) }
    if (mine.isEmpty()) return null
    val firstBar = capture.firstBar + over
    val needed = minOf(longest, (capture.bars - over) * bar)
    // Whole bars, and only longer (the notes already there keep their loop).
    // C18-remix-47: 1, 2, 4, 8 or 16 bars of the song's own time signature.
    val steps = maxOf(this.steps, generateSequence(bar) { it * 2 }.takeWhile { it <= longest }.firstOrNull { it >= needed } ?: longest)
    val loopBars = (steps / bar).coerceAtLeast(1)
    val shift = if (capture.playing) Math.floorMod(firstBar, loopBars) * bar else 0
    val ticks = steps * NoteClip.TICKS_PER_STEP
    // Never more than the clip can take (the last ones played): past it the clean-up would drop notes already there.
    val room = (NoteClip.MAX_NOTES - notes.size - hidden.size).coerceAtLeast(0)
    val added = mine.takeLast(room).map { n ->
        val start = Math.floorMod(((n.start + shift) * NoteClip.TICKS_PER_STEP).roundToInt(), ticks)
        Note(start, (n.length * NoteClip.TICKS_PER_STEP).roundToInt().coerceIn(1, NoteClip.MAX_TICKS), n.pitch, n.velocity)
    }
    return withSteps(steps).let { it.copy(notes = it.notes + added) }.sanitized()
}

/**
 * The pads of [capture] written into the drums on the nearest sixteenth, each in the loop its pad plays
 * (its own when it has one). A hit already there stays, and a triplet covering the place. Null when none.
 */
fun DrumPattern.withCaptured(capture: PlayedMemory.Capture, stepsPerBar: Int): DrumPattern? {
    if (capture.hits.isEmpty()) return null
    val shift = if (capture.playing) capture.firstBar * stepsPerBar.coerceAtLeast(1) else 0
    var out = this
    capture.hits.forEach { h ->
        val lane = out.lanes.getOrNull(h.lane) ?: return@forEach
        val step = Math.floorMod((h.at + shift).roundToInt(), lane.loopSteps(steps).coerceAtLeast(1))
        if (lane.hits[step] == null && lane.covering(step) == null) {
            out = out.copy(lanes = out.lanes.toMutableList().also { it[h.lane] = lane.copy(hits = lane.hits + (step to Hit(h.velocity))) })
        }
    }
    return out
}
