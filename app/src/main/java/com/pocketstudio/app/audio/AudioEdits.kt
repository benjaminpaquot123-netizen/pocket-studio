package com.pocketstudio.app.audio

import kotlin.math.abs

/** Destructive edits of an audio clip; each returns a new sound (the original stays for Annuler). */
object AudioEdits {
    /** The loudest point brought to -1 dBFS (silence stays silence). */
    fun normalize(pcm: Pcm, ceiling: Float = NORMAL_PEAK): Pcm {
        val peak = peak(pcm)
        if (peak < 1e-6f) return pcm
        return louder(pcm, ceiling / peak)
    }

    /** The loudest point of [pcm]. */
    fun peak(pcm: Pcm): Float {
        var peak = 0f
        for (v in pcm.data) peak = maxOf(peak, abs(v))
        return peak
    }

    private fun louder(pcm: Pcm, g: Float) = Pcm(FloatArray(pcm.data.size) { pcm.data[it] * g }, pcm.channels, pcm.sampleRate)

    /** Where « Normaliser » brings the loudest point of a clip whose volume is [gain]: -1 dBFS in its file, never past [VOICE_PEAK] once at its volume. */
    fun normalizedPeak(gain: Float): Float = if (gain <= 1f) NORMAL_PEAK else minOf(NORMAL_PEAK, VOICE_PEAK / gain)

    /** Whether a voice whose loudest point is [peak], at the volume [gain], stands right where « Normaliser » leaves one. */
    fun looksNormalized(peak: Float, gain: Float): Boolean = abs(peak - NORMAL_PEAK) < SAME_PEAK || abs(peak - normalizedPeak(gain)) < SAME_PEAK

    /**
     * How much louder [voice] was made than the microphone gives it, when nothing noted it (the app was opened again
     * since): beside [take], sung now, if the voice was normalised; else it was left as recorded (1).
     */
    fun guessedLevel(voice: Pcm, take: Pcm, gain: Float): Float {
        if (!looksNormalized(peak(voice), gain)) return 1f
        val old = loudPhrases(voice) ?: return 1f
        val new = loudPhrases(take) ?: return 1f
        return (old / new).coerceAtLeast(1f)
    }

    /** What to multiply [take] by to go into a voice made [raised] times louder, played at [gain]: raised, it stays under [VOICE_PEAK]. */
    fun passageLevel(take: Pcm, raised: Float, gain: Float): Float {
        val peak = peak(take) * gain.coerceAtLeast(1f)
        if (raised <= 1f || peak < 1e-6f) return raised
        return minOf(raised, VOICE_PEAK / peak).coerceAtLeast(1f)
    }

    /** The song frame [old]'s first frame is heard on (for [punch]): its step and its whole offset. */
    fun punchOldAt(old: com.pocketstudio.model.AudioClip, perStep: Double, rate: Int): Long =
        Math.round(old.start * perStep) + old.offsetFrames(rate)

    /**
     * The song frame a punch-in's take (started on step [takeStart]) is heard on: as late as [old]
     * was made by « Décaler la prise » (a latency correction the new bars need too), but not by
     * what a cut left in its offset, a place in time of the old sound only (03 M2).
     */
    fun punchNewAt(old: com.pocketstudio.model.AudioClip, takeStart: Int, perStep: Double, rate: Int): Long =
        Math.round(takeStart * perStep) + old.manualOffsetFrames(rate)

    /** Where « Normaliser » brings the loudest point: -1 dBFS. */
    const val NORMAL_PEAK = 0.89f

    /** How near its peak a normalised voice stands, its file kept in 32-bit float: a take the app set the volume of often peaks a hair away (C18-rythme-378). */
    private const val SAME_PEAK = 1e-5f
    /** Where the louder phrases of a voice take are brought (about -14 dBFS RMS over 50 ms). */
    const val VOICE_LEVEL = 0.2f
    /** …as long as its loudest point stays under this (+3 dBFS: the strip's compressor and the master take it). */
    const val VOICE_PEAK = 1.41f

    /**
     * The clip volume (1..[maxGain]) that brings a microphone take to a usual voice level (03 G2):
     * its louder phrases (the 90th percentile of 50 ms windows above -50 dBFS) at [VOICE_LEVEL],
     * unless its loudest point would go past [VOICE_PEAK]. Never quieter than recorded; 1 for
     * silence. Only the volume changes: the sound file stays as it was.
     */
    fun voiceLevelGain(pcm: Pcm, maxGain: Float = 4f): Float {
        val loud = loudPhrases(pcm) ?: return 1f
        val ch = pcm.channels.coerceAtLeast(1)
        var peak = 0f
        for (f in 0 until pcm.frames) peak = maxOf(peak, abs(pcm.data[f * ch]))
        if (peak < 1e-6f) return 1f
        val g = minOf(VOICE_LEVEL / loud, VOICE_PEAK / peak).coerceIn(1f, maxGain)
        return Math.round(g * 20f) / 20f
    }

    /** How loud the louder phrases of [pcm] are: the 90th percentile of its 50 ms windows above -50 dBFS (null: silence). */
    private fun loudPhrases(pcm: Pcm): Float? {
        val ch = pcm.channels.coerceAtLeast(1)
        val frames = pcm.frames
        val window = (pcm.sampleRate / 20).coerceAtLeast(1)
        val levels = ArrayList<Float>()
        var f = 0
        while (f < frames) {
            val end = minOf(frames, f + window)
            var sum = 0.0
            for (i in f until end) {
                val v = pcm.data[i * ch]
                sum += v.toDouble() * v
            }
            val rms = kotlin.math.sqrt(sum / (end - f)).toFloat()
            if (rms > 0.00316f) levels.add(rms)
            f = end
        }
        if (levels.isEmpty()) return null
        levels.sort()
        return levels[((levels.size - 1) * 0.9).toInt()]
    }

    /** Played backwards (frames reversed, channels kept). */
    fun reverse(pcm: Pcm): Pcm {
        val ch = pcm.channels
        val frames = pcm.frames
        val out = FloatArray(frames * ch)
        for (f in 0 until frames) for (c in 0 until ch) out[f * ch + c] = pcm.data[(frames - 1 - f) * ch + c]
        return Pcm(out, ch, pcm.sampleRate)
    }

    /** Keeps [from]..[to] (fractions 0..1 of the length), with a 2 ms ramp where a cut is made, so it never clicks (an edge left alone keeps its attack). */
    fun trim(pcm: Pcm, from: Float, to: Float): Pcm {
        val ch = pcm.channels
        val frames = pcm.frames
        val a = (from.coerceIn(0f, 1f) * frames).toInt()
        val b = (to.coerceIn(0f, 1f) * frames).toInt().coerceAtLeast(a + 1).coerceAtMost(frames)
        val out = pcm.data.copyOfRange(a * ch, b * ch)
        val n = b - a
        val ramp = minOf(pcm.sampleRate / 500, n / 2)
        for (i in 0 until ramp) {
            val g = i.toFloat() / ramp
            for (c in 0 until ch) {
                if (a > 0) out[i * ch + c] *= g
                if (b < frames) out[(n - 1 - i) * ch + c] *= g
            }
        }
        return Pcm(out, ch, pcm.sampleRate)
    }

    /**
     * Punch-in (« Refaire mes. 5-8 »): [old] with the stretch [from] until [until] (frames on the
     * song's clock) taken from [new], the rest kept. [oldAt] and [newAt]: the song frame each
     * sound's first frame is heard on. The new sound fades in and out over [fadeFrames] across
     * the edges (no click, no gap); [old] grows when the stretch goes past its end, or begins before
     * its first frame (the result is then heard from [from]). The result has [old]'s channels ([new]
     * is mixed down or doubled) and [new]'s rate, the one every frame here is counted in.
     */
    fun punch(old: Pcm, new: Pcm, oldAt: Long, newAt: Long, from: Long, until: Long, fadeFrames: Int = new.sampleRate / 100): Pcm {
        // C18-moteur-31: an imported voice at 44.1 kHz has its bars elsewhere, counted in 48 kHz frames.
        if (old.sampleRate != new.sampleRate) return punch(resample(old, new.sampleRate), new, oldAt, newAt, from, until, fadeFrames)
        val ch = old.channels
        // C18-moteur-32: the voice began inside the bars sung again: silence first, so that they fit whole.
        val lead = if (until > from) (oldAt - from).coerceIn(0L, Int.MAX_VALUE.toLong() / ch - old.frames) else 0L
        if (lead > 0) {
            val whole = FloatArray(((lead + old.frames) * ch).toInt())
            System.arraycopy(old.data, 0, whole, (lead * ch).toInt(), old.frames * ch)
            return punch(Pcm(whole, ch, old.sampleRate), new, oldAt - lead, newAt, from, until, fadeFrames)
        }
        val a = (from - oldAt).coerceAtLeast(0L)
        val b = (until - oldAt).coerceAtLeast(a)
        // Room for the fade out after the stretch, when the new take has it.
        val end = maxOf(old.frames.toLong(), minOf(b + fadeFrames, newAt + new.frames - oldAt))
        val frames = end.coerceAtMost(Int.MAX_VALUE.toLong() / ch).toInt()
        val out = FloatArray(frames * ch)
        System.arraycopy(old.data, 0, out, 0, minOf(old.data.size, out.size))
        fun newAt(frame: Long, c: Int): Float {
            val f = frame + oldAt - newAt
            if (f < 0 || f >= new.frames) return 0f
            val i = f.toInt()
            return when {
                new.channels == ch -> new.data[i * ch + c]
                new.channels == 1 -> new.data[i]
                else -> 0.5f * (new.data[i * new.channels] + new.data[i * new.channels + 1])
            }
        }
        val fade = fadeFrames.coerceAtLeast(1)
        val first = (a - fade / 2).coerceAtLeast(0L)
        val last = minOf(b + fade / 2, frames.toLong())
        for (f in first until last) {
            // 0 outside, 1 inside, an equal-power slope across each edge.
            val inEdge = ((f - (a - fade / 2)).toFloat() / fade).coerceIn(0f, 1f)
            val outEdge = (((b + fade / 2) - f).toFloat() / fade).coerceIn(0f, 1f)
            val w = minOf(inEdge, outEdge)
            val gNew = kotlin.math.sin(w * Math.PI.toFloat() / 2f)
            val gOld = kotlin.math.cos(w * Math.PI.toFloat() / 2f)
            val i = f.toInt()
            for (c in 0 until ch) out[i * ch + c] = out[i * ch + c] * gOld + newAt(f, c) * gNew
        }
        return Pcm(out, ch, old.sampleRate)
    }

    /** A voice with a passage sung again in it, which begins [leadSeconds] before the voice did. */
    class Passage(val pcm: Pcm, val leadSeconds: Double)

    /**
     * The bars of [punch], sung in [take] (its clip on step [takeStart], at [bpm]), put into [voice], the sound of
     * its clip. A take left before the last of them (the app closed, C18-remix-196) goes in up to where it was sung, the
     * voice goes on from there; null when it never reached the first one. [level]: the take that much louder.
     */
    fun passage(voice: Pcm, punch: com.pocketstudio.model.PunchIn, take: Pcm, takeStart: Int, bpm: Double, level: Float = 1f): Passage? {
        val rate = take.sampleRate
        val perStep = 15.0 / bpm * rate
        val oldAt = punchOldAt(punch.clip, perStep, rate)
        val newAt = punchNewAt(punch.clip, takeStart, perStep, rate)
        // Before the first sound of both there is nothing to write: a voice heard late gets no silence in front (C18T-74).
        val from = maxOf(Math.round(punch.from * perStep), minOf(oldAt, newAt))
        val fade = rate / 100
        val bars = Math.round(punch.until * perStep)
        // C18T-74: the step the whole ends on. A step past its bar line, a voice played once per part would miss
        // every other pass: what is sung stops on the line. A voice sung again up to its last step counts no step more.
        val clip = punch.clip
        val perPart = clip.once && !clip.song
        val lastStep = clip.start + kotlin.math.ceil(voice.frames.toDouble() / voice.sampleRate * bpm / 15.0 - 1e-6).toInt()
        val endStep = if (perPart) maxOf(punch.until, lastStep) else lastStep
        val begin = if (from < oldAt) punch.from else clip.start
        val end = minOf(oldAt, from) + ((endStep - begin) * perStep + 1e-6).toLong()
        // More than a rounding too long, a voice that loops by its own length, or not at all, keeps its last word whole.
        val takeEnd = if (!perPart && bars - end > 2) bars else end
        @Suppress("NAME_SHADOWING")
        val take = if (punch.until > endStep || newAt + take.frames <= takeEnd) take
        else Pcm(take.data.copyOf((takeEnd - newAt).coerceAtLeast(0L).toInt() * take.channels), take.channels, rate)
        // The old voice only gives up what rounding added to it.
        @Suppress("NAME_SHADOWING")
        val voice = resample(voice, rate).let { whole ->
            val over = oldAt + whole.frames - end
            if (over in 1..2 && over < whole.frames) Pcm(whole.data.copyOf((whole.frames - over).toInt() * whole.channels), whole.channels, rate) else whole
        }
        val sung = newAt + take.frames
        // The slope back to the voice ends with the last word (it is centred on the edge).
        val until = minOf(sung - fade / 2, bars)
        if (until - from < fade) return null
        val pcm = punch(voice, if (level == 1f) take else louder(take, level), oldAt = oldAt, newAt = newAt, from = from, until = until, fadeFrames = fade)
        return Passage(pcm, (oldAt - from).coerceAtLeast(0L).toDouble() / rate)
    }

    /** [pcm] at [rate], same length in time and same pitch (a Hann-windowed sinc, 16 zero crossings a side). */
    fun resample(pcm: Pcm, rate: Int): Pcm {
        if (pcm.sampleRate == rate || pcm.frames == 0) return Pcm(pcm.data, pcm.channels, rate)
        val ch = pcm.channels
        val step = pcm.sampleRate.toDouble() / rate
        // Going down, the filter closes with the rate (no aliasing).
        val cut = minOf(1.0, 1.0 / step)
        val half = 16
        val fine = 256
        // The kernel's right half, [fine] points per zero crossing, read between two points.
        val kernel = FloatArray(half * fine + 2) { i ->
            val x = i.toDouble() / fine
            when {
                x >= half -> 0f
                i == 0 -> 1f
                else -> (kotlin.math.sin(Math.PI * x) / (Math.PI * x) * (0.5 + 0.5 * kotlin.math.cos(Math.PI * x / half))).toFloat()
            }
        }
        val reach = half / cut
        val out = FloatArray(Math.round(pcm.frames / step).toInt().coerceAtLeast(1) * ch)
        for (f in 0 until out.size / ch) {
            val at = f * step
            val first = kotlin.math.ceil(at - reach).toInt().coerceAtLeast(0)
            val last = kotlin.math.floor(at + reach).toInt().coerceAtMost(pcm.frames - 1)
            for (i in first..last) {
                val x = abs(at - i) * cut * fine
                val k = x.toInt()
                val g = ((kernel[k] + (kernel[k + 1] - kernel[k]) * (x - k).toFloat()) * cut).toFloat()
                for (c in 0 until ch) out[f * ch + c] += pcm.data[i * ch + c] * g
            }
        }
        return Pcm(out, ch, rate)
    }
}
