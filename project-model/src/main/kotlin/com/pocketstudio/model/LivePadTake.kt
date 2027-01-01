package com.pocketstudio.model

import kotlin.math.ceil
import kotlin.math.floor

/**
 * The live pads played during a Live take (« les pads sont enregistrés »): when each pad sounded,
 * as the engine played it (ClipLauncher: a tap on a silent pad waits for its grid line, its loop
 * length but at most a bar, on the transport's beats; a tap on a sounding or waiting one stops it
 * at once; a one-shot plays its sound once).
 */
object LivePadTake {
    /**
     * A tap on [pad] (-1: « Tout couper ») at transport step [at], [velocity] its strength (a controller's pad; 1 on the screen).
     * [bar] (Pad Live B2): its row was launched: it starts on the next bar line (one already waiting moves there, one
     * playing goes on). [clip]: what the pad held then (null: what it holds when the take ends). [cut]: not a finger, the
     * pad is silenced (another of its group was struck, it was emptied). [line]: it starts there, whatever its grid says; [origin]: see [Held].
     * [gone]: cut because its sound left the pad: at once, no « Fin » (ClipLauncher::install).
     */
    data class Tap(
        val pad: Int,
        val at: Double,
        val velocity: Float = 1f,
        val bar: Boolean = false,
        val clip: LiveClip? = null,
        val cut: Boolean = false,
        val line: Double? = null,
        val origin: Double? = null,
        val gone: Boolean = false,
    )

    /**
     * Pad [pad] sounding from transport step [from] until [until] (a one-shot: [oneShot], it plays
     * its whole sound once from [from], unless cut at [until]). A loop starts again every [LiveClip.beats] beats.
     * [velocity]: the strength of the tap that started it (as the engine plays it, see ClipLauncher).
     * [clip]: what it played, when its tap said it. [cutShort]: a loop whose sound left the pad: no « Fin » was heard.
     */
    data class Span(
        val pad: Int,
        val from: Double,
        val until: Double,
        val oneShot: Boolean = false,
        val velocity: Float = 1f,
        val clip: LiveClip? = null,
        val cutShort: Boolean = false,
    )

    /**
     * A pad struck before a take: the step it starts (or started) on, its strength and its sound. [origin]: a loop
     * refilled while it played, the step its passes count from (null: [from]); its sound is heard from [from].
     */
    data class Held(val from: Double, val velocity: Float = 1f, val clip: LiveClip? = null, val origin: Double? = null)

    /** Where [PadTakeRecord.clips] names the sound the take's pads make together (no pad: which of a track's takes the record tells). */
    const val WHOLE = -1

    /** The transport steps one pass of loop [clip] lasts. */
    private fun passOf(clip: LiveClip) = clip.beats.coerceAtLeast(1) * 4.0

    /**
     * Loop [h] given sound [now] at step [at], as the engine plays it (ClipLauncher::render): still waiting, it starts on
     * its line; else the pass it is in takes the new sound's length: already over, the new sound starts at once and again
     * on the next pass; not over, it comes with the next pass.
     */
    fun refilled(pad: Int, h: Held, old: LiveClip, now: LiveClip, at: Double): Tap {
        val tap = Tap(pad, at, h.velocity, clip = now)
        if (h.origin == null && h.from >= at) return tap.copy(line = h.from)
        val first = h.origin ?: h.from
        val length = passOf(now)
        var origin = first + floor((at - first) / passOf(old)) * passOf(old)
        if (at < origin + length) return tap.copy(line = if (at == origin) at else origin + length, origin = origin)
        origin += length
        if (at >= origin + length) origin = floor(at / length) * length
        return tap.copy(line = at, origin = origin)
    }

    /**
     * Loop [h] whose length went from [old]'s to [now]'s at step [at], its sound the same (ClipLauncher::set, Beats): the
     * pass it is in takes the new length; already longer than that, it starts again from where [refilled] says.
     */
    fun resized(pad: Int, h: Held, old: LiveClip, now: LiveClip, at: Double): List<Tap> {
        val first = h.origin ?: h.from
        val origin = first + (floor((at - first) / passOf(old)) * passOf(old)).coerceAtLeast(0.0)
        fun gone(step: Double) = Tap(pad, step, clip = old, cut = true, gone = true)
        // Not started yet, or this pass already over at the new length.
        if (h.from > at || at >= origin + passOf(now)) return listOf(gone(at), refilled(pad, h, old, now, at))
        val from = maxOf(origin, h.from)
        return listOf(gone(from), Tap(pad, from, h.velocity, clip = now, line = from, origin = origin))
    }

    private fun strength(velocity: Float) = velocity.takeIf { it.isFinite() && it > 0f }?.coerceAtMost(1f) ?: 1f

    private fun barLine(at: Double, beatsPerBar: Int): Double {
        val bar = beatsPerBar.coerceAtLeast(1) * 4.0
        return ceil(at / bar - 1e-9) * bar
    }

    /** The step a pad holding [clip], struck by [tap], starts on. */
    private fun lineOf(tap: Tap, clip: LiveClip, beatsPerBar: Int): Double {
        tap.line?.let { return it }
        if (tap.bar) return barLine(tap.at, beatsPerBar)
        val grid = minOf(clip.beats, beatsPerBar.coerceAtLeast(1)).coerceAtLeast(1) * 4.0
        return ceil(tap.at / grid - 1e-9) * grid
    }

    /** The pads struck so far ([held]) once [tap] came: kept all the time, so that a take armed later knows the loops already on. */
    fun after(held: Map<Int, Held>, tap: Tap, beatsPerBar: Int): Map<Int, Held> {
        if (tap.pad < 0) return emptyMap()
        val on = held[tap.pad]
        if (tap.cut) return held - tap.pad
        // C18-live-89: a hit still waiting for its beat is called off by a second tap, as a loop is (ClipLauncher::toggle).
        if (on != null && (on.clip?.oneShot != true || on.from > tap.at)) return when {
            !tap.bar -> held - tap.pad
            on.origin == null && on.from > tap.at -> held + (tap.pad to on.copy(from = barLine(tap.at, beatsPerBar)))
            else -> held
        }
        val clip = tap.clip ?: return held
        return held + (tap.pad to Held(lineOf(tap, clip, beatsPerBar), strength(tap.velocity), clip, tap.origin))
    }

    /**
     * What [clips] played between transport steps [start] and [end]: [atStart] the pads already
     * sounding or waiting when the take was armed, where and how hard [held] says they were struck (a pad it
     * does not know counts from the take's start), then [taps] in order. A loop keeps the step it
     * really started on, even before [start]: its place in its sound at the take's start.
     * C18-live-87: a one-shot heard before [start] is not in the take.
     */
    fun spans(
        clips: List<LiveClip?>,
        atStart: Set<Int>,
        taps: List<Tap>,
        start: Int,
        end: Int,
        beatsPerBar: Int,
        held: Map<Int, Held> = emptyMap(),
    ): List<Span> {
        val on = HashMap<Int, Held>()  // the loops on (their start may be ahead: waiting)
        val out = ArrayList<Span>()
        fun stop(pad: Int, at: Double, gone: Boolean = false) {
            val h = on.remove(pad) ?: return
            // Refilled in the middle of a pass: that pass's end, then the passes from their own line.
            val next = if (h.origin != null && h.clip != null) h.origin + passOf(h.clip) else h.from
            if (next > h.from && h.from > h.origin!! && minOf(at, next) > maxOf(h.from, start.toDouble())) out += Span(pad, h.from, minOf(at, next, end.toDouble()), velocity = h.velocity, clip = h.clip, cutShort = gone && at <= next)
            val from = if (h.origin != null && h.from > h.origin) maxOf(h.from, next) else h.from
            if (at > from && at > start && from < end) out += Span(pad, from, minOf(at, end.toDouble()), velocity = h.velocity, clip = h.clip, cutShort = gone)
        }
        fun begin(pad: Int, clip: LiveClip, h: Held) {
            if (h.from >= end) return
            if (!clip.oneShot) on[pad] = h
            else if (h.from >= start) out += Span(pad, h.from, Double.POSITIVE_INFINITY, oneShot = true, velocity = h.velocity, clip = h.clip)
        }
        for (pad in atStart) {
            val h = held[pad]
            val clip = h?.clip ?: clips.getOrNull(pad) ?: continue
            if (h != null) begin(pad, clip, h) else if (!clip.oneShot) begin(pad, clip, Held(start.toDouble()))
        }
        for (tap in taps.sortedBy { it.at }) {
            if (tap.at >= end) break
            if (tap.pad < 0) {
                on.keys.toList().forEach { stop(it, tap.at) }
                continue
            }
            if (tap.cut) {
                if (tap.pad in on) stop(tap.pad, tap.at, tap.gone) else {
                    // A hit cut short (« un seul à la fois »): heard up to there, never heard when it still waited.
                    val i = out.indexOfLast { it.pad == tap.pad && it.oneShot && !it.until.isFinite() }
                    if (i >= 0) { if (out[i].from >= tap.at) out.removeAt(i) else out[i] = out[i].copy(until = tap.at) }
                }
                continue
            }
            val clip = tap.clip ?: clips.getOrNull(tap.pad) ?: continue
            val h = on[tap.pad]
            if (h != null) {
                // A row launched: a pad still waiting waits for the bar line instead, one playing goes on.
                if (!tap.bar) stop(tap.pad, tap.at)
                else if (h.origin == null && h.from > tap.at) on[tap.pad] = h.copy(from = barLine(tap.at, beatsPerBar))
                continue
            }
            // C18-live-89: a hit still waiting for its beat: called off by a second tap, moved to the bar line by its row.
            val waiting = out.indexOfLast { it.pad == tap.pad && it.oneShot && !it.until.isFinite() && it.from > tap.at }
            if (waiting >= 0) {
                val line = barLine(tap.at, beatsPerBar)
                if (tap.bar && line < end) out[waiting] = out[waiting].copy(from = line) else out.removeAt(waiting)
                continue
            }
            begin(tap.pad, clip, Held(lineOf(tap, clip, beatsPerBar), strength(tap.velocity), tap.clip, tap.origin))
        }
        on.keys.toList().forEach { stop(it, end.toDouble()) }
        return out.sortedWith(compareBy({ it.from }, { it.pad }))
    }

    /**
     * [spans] with the sounds they played, by pad: a pad's present clip of [now] when it still holds the
     * sound played, else the clip it held then (C18-live-02: the pad emptied or refilled since). A pad
     * that played several sounds (or one at two lengths, or cut short of its « Fin »): each one past the first takes a
     * place of its own, on pages past the last: the pad's number is that place modulo [LivePads.ALL].
     */
    fun settled(spans: List<Span>, now: List<LiveClip?>): Pair<List<Span>, List<LiveClip?>> {
        val clips = ArrayList<LiveClip?>(List(maxOf(LivePads.ALL, now.size)) { now.getOrNull(it) })
        /** Its « Fin » was not heard: the clip played is not the pad's. */
        fun short(s: Span) = s.cutShort && (s.clip?.release ?: 0f) > 0f
        fun asNow(s: Span): Boolean {
            val played = s.clip ?: return true
            val held = now.getOrNull(s.pad) ?: return false
            return played.file == held.file && (s.oneShot || played.beats == held.beats) && !short(s)
        }
        val taken = spans.filter(::asNow).mapTo(HashSet()) { it.pad }
        val places = HashMap<List<Any>, Int>()
        val out = spans.map { s ->
            val clip = s.clip
            if (clip == null || asNow(s)) return@map s.copy(clip = null, cutShort = false)
            val place = places.getOrPut(listOf(s.pad, clip.file, if (s.oneShot) 0 else clip.beats, short(s))) {
                val at = generateSequence(s.pad) { it + LivePads.ALL }.first { it !in taken }
                taken += at
                while (clips.size <= at) clips += null
                clips[at] = if (short(s)) clip.copy(release = 0f) else clip
                at
            }
            s.copy(pad = place, clip = null, cutShort = false)
        }
        return out to clips
    }
}
