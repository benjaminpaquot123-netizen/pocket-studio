package com.pocketstudio.model

import kotlin.math.abs
import kotlin.math.ceil

/**
 * Pad Live's challenges (n° 25, lot B3, « refais ce rythme »): a short rhythm on the « coup » pads
 * of the page shown is played once, then the player plays it back on the pads and gets 0 to 3
 * stars. Pure: the app plays the example and times the touches.
 *
 * A level's rhythm is written with « voices » (0, 1, 2): the first, second and third « coup » pad
 * of the page in the order of [shotsOf]; a page with fewer of them uses them again in turn.
 */
object PadChallenge {
    /** A hit of the rhythm: [voice] (0..2) on beat [beat] of the bar (quarter notes from 0). */
    data class Note(val voice: Int, val beat: Double)

    /** A level: its [name] (French, translated by the app) and its bar of [notes]. */
    data class Level(val name: String, val notes: List<Note>)

    /** A rhythm to play back: [pad] (0..63) hit on [beat] (from the first hit, quarter notes). */
    data class Hit(val pad: Int, val beat: Double)

    data class Challenge(val level: Int, val name: String, val bpm: Double, val hits: List<Hit>) {
        /** Milliseconds of a beat. */
        val beatMs: Double get() = 60_000.0 / bpm
    }

    /** A touch while playing back: [pad] at [ms] (any clock, only the gaps count). */
    data class Tap(val pad: Int, val ms: Long)

    /**
     * How it went: [right] hits played on the right pad close enough to their place, of [total];
     * [extra] touches that were none of them; [stars] 0..3; [matched] per hit of the rhythm.
     * [tendency]: -1 rushed, 1 dragged, 0 neither (the gaps between the hits, compared).
     */
    data class Result(val right: Int, val total: Int, val extra: Int, val stars: Int, val matched: List<Boolean>, val tendency: Int) {
        /** The next level opens with two stars. */
        val won: Boolean get() = stars >= 2
    }

    val LEVELS: List<Level> = listOf(
        Level("Boum boum", listOf(Note(0, 0.0), Note(0, 1.0), Note(0, 2.0), Note(0, 3.0))),
        Level("Ping-pong", listOf(Note(0, 0.0), Note(1, 1.0), Note(0, 2.0), Note(1, 3.0))),
        Level("Le galop", listOf(Note(0, 0.0), Note(0, 0.5), Note(1, 1.0), Note(0, 2.0), Note(0, 2.5), Note(1, 3.0))),
        Level("Le contretemps", listOf(Note(0, 0.0), Note(1, 1.0), Note(0, 1.5), Note(2, 2.5), Note(1, 3.0))),
        Level("Le roulement", listOf(Note(0, 0.0), Note(1, 1.0), Note(0, 2.0), Note(2, 3.0), Note(2, 3.25), Note(2, 3.5), Note(2, 3.75))),
        Level("Le boss", listOf(Note(0, 0.0), Note(2, 0.75), Note(1, 1.0), Note(0, 1.5), Note(0, 2.25), Note(1, 3.0), Note(2, 3.5), Note(2, 3.75))),
    )

    /** The tempo a challenge is played at: the project's, kept between these (a child keeps up). */
    const val MIN_BPM = 80.0
    const val MAX_BPM = 120.0

    /** How far from its place a hit still counts, in beats (a sixteenth). */
    const val TOLERANCE_BEATS = 0.25

    /** Three stars: on average this close (after the whole rhythm is lined up), in beats. */
    const val TIGHT_BEATS = 0.12

    /**
     * Level [level] (1-based, clamped to the levels there are) on [shots], the « coup » pads of the
     * page, the easiest to reach first ([shotsOf]); null when the page has none.
     */
    fun make(level: Int, shots: List<Int>, tempoBpm: Double): Challenge? {
        if (shots.isEmpty()) return null
        val n = level.coerceIn(1, LEVELS.size)
        val l = LEVELS[n - 1]
        val bpm = tempoBpm.takeIf { it.isFinite() && it > 0 }?.coerceIn(MIN_BPM, MAX_BPM) ?: MAX_BPM
        return Challenge(n, l.name, bpm, l.notes.map { Hit(shots[it.voice % shots.size], it.beat) })
    }

    /**
     * The « coup » pads of [page] (the ones a touch plays once), the easiest to reach first: T17-05, the phone held in
     * one hand, the thumb has the lower rows, so the kick leads (« Boum boum » is a kick, T17-121), then the lower rows,
     * then the pads on top.
     */
    fun shotsOf(pads: LivePads, page: Int): List<Int> =
        (0 until PadLive.PAGE_SIZE).filter { slot -> pads.at(PadLive.pad(page, slot))?.let { PadLive.modeOf(it) == PadMode.SHOT } == true }
            .sortedBy { slot ->
                when {
                    KICK.containsMatchIn(pads.at(PadLive.pad(page, slot))!!.name) -> 0
                    slot >= PadLive.HITS_FROM -> 1
                    else -> 2
                }
            }
            .map { PadLive.pad(page, it) }

    private val KICK = Regex("kick|grosse caisse", RegexOption.IGNORE_CASE)

    /**
     * [taps] played back against [c]. Each hit is paired with a touch of its pad close enough to its
     * place ([paired]), the places counted from the first touch (from the second hit when the first was forgotten); then the whole rhythm is lined up on
     * its touches (a first touch a little late is forgiven) and the gaps are measured.
     */
    fun score(c: Challenge, taps: List<Tap>): Result {
        val total = c.hits.size
        if (taps.isEmpty() || total == 0) return Result(0, total, taps.size, 0, List(total) { false }, 0)
        val t0 = taps.first().ms
        val at = taps.map { (it.ms - t0) / c.beatMs }
        val (from, pairs) = paired(c, taps, at)
        val first = c.hits[from].beat
        val matched = pairs.map { it != null }
        val right = matched.count { it }
        val extra = taps.size - right
        // Lined up on its touches: the mean gap removed, what is left is how steady it was.
        val errors = pairs.withIndex().mapNotNull { (i, k) -> k?.let { at[it] - (c.hits[i].beat - first) } }
        val shift = if (errors.isEmpty()) 0.0 else errors.average()
        val steady = if (errors.isEmpty()) 1.0 else errors.map { abs(it - shift) }.average()
        val stars = when {
            right == total && extra == 0 && steady <= TIGHT_BEATS -> 3
            right * 4 >= total * 3 && extra <= 1 -> 2
            right * 2 >= total -> 1
            else -> 0
        }
        // Rushing or dragging: the touches' span against the rhythm's. T5-DEFI-TENDANCE: as many touches as hits, the whole
        // try is compared (a rushed fourth touch taken for the third hit made the try look dragged); else its matched ends.
        // C18-live-69: a bounce takes the place of the touch that would have ended the try. Without it, the touches left
        // are all hits (their matched ends), or they are compared with as many hits from the first, if that is the better
        // likeness: two hits of a roll a little too close look like a bounce too.
        val kept = withoutBounces(c, taps, at)
        val onlyHits = right < total && kept.all { it in pairs }
        val bounced = taps.size == total && kept.size < total && unlikeness(c, kept.map { at[it] }) < unlikeness(c, at)
        val firstI = pairs.indexOfFirst { it != null }
        val lastI = pairs.indexOfLast { it != null }
        val tendency = when {
            // P-20, C18-live-69: a bounce in a fast roll, too far from its touch for [withoutBounces]: without it, all in time.
            taps.size == total && total >= 2 && inTimeButForABounce(c, taps, at, allRight = right == total) -> 0
            taps.size == total && total >= 2 && !onlyHits ->
                if (bounced) pace(c.hits[kept.size - 1].beat - first, at[kept.last()]) else pace(c.hits.last().beat - first, at.last())
            lastI <= 0 -> 0
            else -> pace(c.hits[lastI].beat - c.hits[firstI].beat, at[pairs[lastI]!!] - at[pairs[firstI]!!])
        }
        return Result(right, total, extra, stars, matched, tendency)
    }

    /**
     * The touch each hit of [c] is paired with (null: none), the touches [at] these beats, both in order; and the hit the
     * first touch stands for. C18-live-68: the whole rhythm is weighed at once, the most hits first, then the least distance
     * in all. Taken one hit after the other, a hit forgotten in a roll took its neighbour's touch (a sixteenth away, still
     * close enough), and the roll's last hit was the one said forgotten. The distance is the least around any shift of the
     * whole try (each gap is tried as the shift): a first touch a little early does not move the forgotten hit.
     * With touches missing, the first hit may be the forgotten one: the second leads if that explains more of them.
     * S-15-1: with touches missing, the hand's own tempo is tried too ([HAND_TEMPOS]): a hand that rushes or drags a little
     * comes to a roll early or late, and the wrong hit of the roll was the one said forgotten.
     */
    private fun paired(c: Challenge, taps: List<Tap>, at: List<Double>): Pair<Int, List<Int?>> {
        var best = Pairing(-1, 0.0, emptyList())
        var least = 0.0
        var from = 0
        val leads = if (taps.size < c.hits.size && taps.first().pad == c.hits[1].pad) 0..1 else 0..0
        for (lead in leads) {
            val gaps = c.hits.map { h -> taps.indices.map { k -> if (taps[k].pad == h.pad) at[k] - (h.beat - c.hits[lead].beat) else Double.MAX_VALUE } }
            val shifts = listOf(0.0) + gaps.flatten().filter { abs(it) <= TOLERANCE_BEATS }.distinct().sortedBy { abs(it) }
            for (tempo in if (taps.size < c.hits.size) HAND_TEMPOS else listOf(1.0)) {
                // How much later than [c] this hand plays each hit.
                val late = c.hits.map { h -> (h.beat - c.hits[lead].beat) * (tempo - 1) }
                val centres = if (tempo == 1.0) shifts
                else gaps.flatMapIndexed { i, g -> g.filter { abs(it) <= TOLERANCE_BEATS }.map { it - late[i] } }.distinct().sortedBy { abs(it) }
                for (shift in centres) {
                    val p = pairedAround(gaps, late.map { it + shift })
                    val far = if (taps.size < c.hits.size) misfit(c, at, p.touches) else p.far
                    if (p.count > best.count || (p.count == best.count && lead == from && far < least - 1e-9)) {
                        best = p
                        least = far
                        from = lead
                    }
                }
            }
        }
        return from to best.touches
    }

    /** The tempos a hand may play at, against the challenge's: up to 6 % away, the challenge's own first. */
    private val HAND_TEMPOS = (0..6).flatMap { listOf(1 + it / 100.0, 1 - it / 100.0) }.distinct()

    /** How badly the paired [touches] keep the rhythm of [c], at the start and the tempo that suit them best (least squares; a tempo far from the challenge's costs). */
    private fun misfit(c: Challenge, at: List<Double>, touches: List<Int?>): Double {
        val places = touches.withIndex().mapNotNull { (i, k) -> k?.let { c.hits[i].beat to at[it] - c.hits[i].beat } }
        if (places.isEmpty()) return 0.0
        val beat = places.map { it.first }.average()
        val late = places.map { it.second }.average()
        val together = places.sumOf { (b, l) -> (b - beat) * (l - late) }
        return places.sumOf { (_, l) -> (l - late) * (l - late) } - together * together / (places.sumOf { (b, _) -> (b - beat) * (b - beat) } + 1)
    }

    /** [count] hits paired, [far] beats from the shift in all, [touches] per hit. */
    private class Pairing(val count: Int, val far: Double, val touches: List<Int?>)

    /** The best pairing for [gaps] (per hit, per touch, in beats), their distance counted from the [shifts], one per hit. */
    private fun pairedAround(gaps: List<List<Double>>, shifts: List<Double>): Pairing {
        val n = gaps.size
        val m = gaps.first().size
        // [count], [far]: the best that hits i.. and touches k.. can do together.
        val count = Array(n + 1) { IntArray(m + 1) }
        val far = Array(n + 1) { DoubleArray(m + 1) }
        fun fits(i: Int, k: Int) = abs(gaps[i][k]) <= TOLERANCE_BEATS
        fun gap(i: Int, k: Int) = abs(gaps[i][k] - shifts[i])
        fun better(n1: Int, d1: Double, n2: Int, d2: Double) = n1 > n2 || (n1 == n2 && d1 < d2)
        for (i in n - 1 downTo 0) for (k in m - 1 downTo 0) {
            val skipHit = !better(count[i][k + 1], far[i][k + 1], count[i + 1][k], far[i + 1][k])
            count[i][k] = if (skipHit) count[i + 1][k] else count[i][k + 1]
            far[i][k] = if (skipHit) far[i + 1][k] else far[i][k + 1]
            if (fits(i, k)) {
                val with = count[i + 1][k + 1] + 1
                val d = far[i + 1][k + 1] + gap(i, k)
                if (!better(count[i][k], far[i][k], with, d)) { count[i][k] = with; far[i][k] = d }
            }
        }
        val out = arrayOfNulls<Int>(n)
        var i = 0
        var k = 0
        while (i < n && k < m) {
            when {
                fits(i, k) && count[i][k] == count[i + 1][k + 1] + 1 && far[i][k] == far[i + 1][k + 1] + gap(i, k) -> out[i++] = k++
                count[i][k] == count[i + 1][k] && far[i][k] == far[i + 1][k] -> i++
                else -> k++
            }
        }
        return Pairing(count[0][0], far[0][0], out.toList())
    }

    /** A pad touched again within this many milliseconds bounced, unless the rhythm itself asks for hits that close. */
    private const val BOUNCE_MS = 120.0

    /**
     * P-20: a gap between two touches against its written length, once the bounce is left out. Tighter below: a squeezed roll
     * has short gaps. Higher than 0.8, a bounce in an unsteady roll is said « trop vite » more often; lower, a squeezed roll is not.
     */
    private val BOUNCE_GAP = 0.8..1.3

    /**
     * The touches (their places in [at]) that did not bounce: within [BOUNCE_MS] of the one before, and under half the closest two hits the
     * rhythm has there (on that pad for the same pad, anywhere for another). A bounce is an accident: more than one touch in
     * three that close is a player in a hurry, and all of them count.
     */
    private fun withoutBounces(c: Challenge, taps: List<Tap>, at: List<Double>): List<Int> {
        fun closest(hits: List<Hit>) = hits.zipWithNext { a, b -> b.beat - a.beat }.minOrNull() ?: Double.MAX_VALUE
        val anywhere = closest(c.hits)
        val onPad = c.hits.groupBy { it.pad }.mapValues { closest(it.value) }
        val kept = ArrayList<Int>()
        for (k in at.indices) {
            val last = kept.lastOrNull()
            val gap = if (last != null && taps[last].pad == taps[k].pad) onPad[taps[k].pad] ?: anywhere else anywhere
            if (last == null || at[k] - at[last] >= minOf(gap / 2, BOUNCE_MS / c.beatMs)) kept += k
        }
        return if ((at.size - kept.size) * 3 <= at.size) kept else at.indices.toList()
    }

    /**
     * P-20: one touch right after another on the same pad ([BOUNCE_MS]) left out, the others are the first hits of [c], each
     * on its pad and in time, as far from the one before as written ([BOUNCE_GAP]): a squeezed roll is near its hits too.
     * [allRight]: no hit was missed, so the touch must also come well before the hit it took, or it is that hit played a
     * little fast (a sixteenth at 120 BPM lasts 125 ms).
     */
    private fun inTimeButForABounce(c: Challenge, taps: List<Tap>, at: List<Double>, allRight: Boolean): Boolean = (1 until taps.size).any { b ->
        val left = taps.indices - b
        taps[b].pad == taps[b - 1].pad && (at[b] - at[b - 1]) * c.beatMs <= BOUNCE_MS &&
            (!allRight || at[b] - at[b - 1] < (c.hits[b].beat - c.hits[b - 1].beat) * BOUNCE_GAP.start) &&
            left.withIndex().all { (i, k) -> taps[k].pad == c.hits[i].pad } &&
            (1 until left.size).all { i ->
                (at[left[i]] - at[left[i - 1]]) / (c.hits[i].beat - c.hits[i - 1].beat) in BOUNCE_GAP
            } &&
            left.withIndex().map { (i, k) -> at[k] - (c.hits[i].beat - c.hits.first().beat) }.let { off ->
                val late = off.average()
                off.all { abs(it - late) <= TIGHT_BEATS }
            }
    }

    /** How far [at] is from the first hits of [c], one touch each, at the player's own tempo (mean gap, in beats). */
    private fun unlikeness(c: Challenge, at: List<Double>): Double {
        val hits = at.indices.map { c.hits[it].beat - c.hits.first().beat }
        val square = hits.sumOf { it * it }
        if (square <= 0.0) return 0.0
        val tempo = hits.indices.sumOf { hits[it] * at[it] } / square
        return hits.indices.sumOf { abs(at[it] - tempo * hits[it]) } / at.size
    }

    /** -1 when the touches took clearly less than the [want] beats of the rhythm ([got]), 1 clearly more, else 0. */
    private fun pace(want: Double, got: Double): Int = when {
        want <= 0 -> 0
        got < want - TOLERANCE_BEATS / 2 -> -1
        got > want + TOLERANCE_BEATS / 2 -> 1
        else -> 0
    }

    /** Touches still awaited before [c] is scored on its own (each of its hits once). */
    fun left(c: Challenge, taps: Int): Int = (c.hits.size - taps).coerceAtLeast(0)

    /** Frames of the example of [c] at [rate] (its last hit plus a beat to ring). */
    fun exampleFrames(c: Challenge, rate: Int): Int = ceil((c.hits.maxOf { it.beat } - c.hits.first().beat + 1.0) * c.beatMs / 1000.0 * rate).toInt()

    /** Where hit [i] of [c] starts in its example, in frames at [rate]. */
    fun frameOf(c: Challenge, i: Int, rate: Int): Int = Math.round((c.hits[i].beat - c.hits.first().beat) * c.beatMs / 1000.0 * rate).toInt()
}
