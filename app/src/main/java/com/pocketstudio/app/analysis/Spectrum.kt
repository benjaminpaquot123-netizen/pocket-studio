package com.pocketstudio.app.analysis

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Spectrum of a block of sound: [bands] levels in dB, log-spaced from 30 Hz to 18 kHz. */
object Spectrum {
    const val MIN_DB = -72f

    fun bands(samples: FloatArray, sampleRate: Int, bands: Int = 40, size: Int = 2048): FloatArray {
        val n = minOf(size, Integer.highestOneBit(samples.size))
        val re = DoubleArray(n)
        val im = DoubleArray(n)
        val from = samples.size - n
        for (i in 0 until n) re[i] = samples[from + i] * (0.5 - 0.5 * cos(2 * PI * i / (n - 1)))  // Hann
        fft(re, im)
        val mags = DoubleArray(n / 2) { k -> sqrt(re[k] * re[k] + im[k] * im[k]) * 4.0 / n }
        val out = FloatArray(bands)
        val lo = ln(30.0)
        val hi = ln(18000.0)
        for (b in 0 until bands) {
            val f0 = kotlin.math.exp(lo + (hi - lo) * b / bands)
            val f1 = kotlin.math.exp(lo + (hi - lo) * (b + 1) / bands)
            val k0 = (f0 * n / sampleRate).toInt().coerceIn(1, n / 2 - 1)
            val k1 = max(k0 + 1, (f1 * n / sampleRate).toInt()).coerceAtMost(n / 2)
            var peak = 0.0
            for (k in k0 until k1) peak = max(peak, mags[k])
            out[b] = (20 * log10(peak + 1e-9)).toFloat().coerceAtLeast(MIN_DB)
        }
        return out
    }

    /** In-place radix-2 FFT (size a power of two). */
    fun fft(re: DoubleArray, im: DoubleArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) {
                var t = re[i]; re[i] = re[j]; re[j] = t
                t = im[i]; im[i] = im[j]; im[j] = t
            }
        }
        var len = 2
        while (len <= n) {
            val ang = -2 * PI / len
            for (i in 0 until n step len) {
                for (k in 0 until len / 2) {
                    val wr = cos(ang * k); val wi = sin(ang * k)
                    val ur = re[i + k]; val ui = im[i + k]
                    val vr = re[i + k + len / 2] * wr - im[i + k + len / 2] * wi
                    val vi = re[i + k + len / 2] * wi + im[i + k + len / 2] * wr
                    re[i + k] = ur + vr; im[i + k] = ui + vi
                    re[i + k + len / 2] = ur - vr; im[i + k + len / 2] = ui - vi
                }
            }
            len = len shl 1
        }
    }
}

/** What the tuner shows: the nearest note, how far off in cents, the frequency. */
data class TunerReading(val hz: Double, val midi: Int, val cents: Double)

/** Pitch of a sung or played note (YIN difference function, 36 Hz .. 1.5 kHz). */
object PitchDetector {
    fun detect(samples: FloatArray, sampleRate: Int, a4: Double = 440.0): TunerReading? {
        val window = minOf(samples.size / 2, 2048)
        val from = samples.size - 2 * window
        var energy = 0.0
        for (i in 0 until window) energy += samples[from + i].toDouble().pow(2)
        if (sqrt(energy / window) < 0.003) return null  // too quiet
        val minLag = sampleRate / 1500
        // Lot C18T-10, C18-remix-32: down to a bass's low E (41 Hz), slack by a tone; it stopped at 60 Hz, silent on E and A.
        val maxLag = minOf(window - 1, sampleRate / 36)
        val d = DoubleArray(maxLag + 1)
        for (lag in 1..maxLag) {
            var s = 0.0
            for (i in 0 until window) {
                val x = samples[from + i] - samples[from + i + lag]
                s += x * x
            }
            d[lag] = s
        }
        // Cumulative mean normalised difference; first dip under the threshold.
        var running = 0.0
        val cmnd = DoubleArray(maxLag + 1) { 1.0 }
        for (lag in 1..maxLag) {
            running += d[lag]
            cmnd[lag] = if (running > 0) d[lag] * lag / running else 1.0
        }
        var best = -1
        for (lag in minLag..maxLag) {
            if (cmnd[lag] < 0.15) {
                var l = lag
                while (l + 1 <= maxLag && cmnd[l + 1] < cmnd[l]) l++
                best = l
                break
            }
        }
        if (best < 0) return null
        // C18T-N2, point 60f: a loud second partial makes a first dip at half the period, but not a full one; the real
        // period's is far deeper. A plain note's first dip is deep already, a little hum or noise included: it stays.
        // S-n2-2: nearly as deep a dip at twice the period also comes from a stray sound under the note; what is left
        // once the note is taken away tells them apart: its own low partial is at half its frequency exactly.
        while (true) {
            val twice = deepest(cmnd, 2 * best) ?: break
            val here = bottom(cmnd, best)
            if (here < 0.004 || bottom(cmnd, twice) > here / 4) break
            if (!isOwnLowPartial(samples, from, best, sampleRate)) break
            best = twice
        }
        // Parabolic refinement.
        val a = cmnd.getOrElse(best - 1) { cmnd[best] }
        val b = cmnd[best]
        val c = cmnd.getOrElse(best + 1) { cmnd[best] }
        val shift = if (a - 2 * b + c != 0.0) 0.5 * (a - c) / (a - 2 * b + c) else 0.0
        val hz = sampleRate / (best + shift)
        // S-10-3: a faint sound right on the mains or its double is a hum in the room, not a G or a B.
        if (sqrt(energy / window) < HUM_RMS && MAINS.any { abs(hz - it) < it * 0.005 }) return null
        val note = 69 + 12 * ln(hz / a4) / ln(2.0)
        val midi = kotlin.math.round(note).toInt()
        return TunerReading(hz, midi, (note - midi) * 100)
    }

    /** The mains of Europe and America, and what their rectifiers sing. */
    private val MAINS = listOf(50.0, 60.0, 100.0, 120.0)

    /** A note played near the microphone is louder than this; a hum in the room is not. */
    private const val HUM_RMS = 0.02

    /**
     * Whether what is under the note of period [lag] is its own first partial, the note being an octave lower: the sound
     * less itself one period later keeps only what is not the note, and that is loudest at half its frequency exactly.
     * On the mains' frequency it is a hum, unless its own third partial is there too.
     */
    private fun isOwnLowPartial(samples: FloatArray, from: Int, lag: Int, sampleRate: Int): Boolean {
        val rest = DoubleArray(samples.size - from - lag) { (samples[from + it] - samples[from + it + lag]).toDouble() }
        val half = sampleRate / 2.0 / lag
        // From well under the half to well over it, then closer: a stray sound elsewhere is the loudest there, not at the half.
        val near = (0..24).map { half * (0.5 + it * 0.05) }.maxByOrNull { levelAt(rest, it, sampleRate) } ?: return false
        val hz = (-20..20).map { near + it * half * 0.0025 }.maxByOrNull { levelAt(rest, it, sampleRate) } ?: return false
        if (abs(hz - half) > half * 0.02 + 0.3) return false
        return MAINS.none { abs(hz - it) < 0.4 } || levelAt(rest, 3 * half, sampleRate) > levelAt(rest, hz, sampleRate) / 10
    }

    /** How loud [x] is at [hz] (one bin of a Hann-windowed Fourier transform). */
    private fun levelAt(x: DoubleArray, hz: Double, sampleRate: Int): Double {
        // Both turn by a fixed angle at each sample: no sine worked out per sample.
        val c = cos(2 * PI * hz / sampleRate)
        val s = sin(2 * PI * hz / sampleRate)
        val wc = cos(2 * PI / (x.size - 1))
        val ws = sin(2 * PI / (x.size - 1))
        var a = 1.0
        var b = 0.0
        var wa = 1.0
        var wb = 0.0
        var re = 0.0
        var im = 0.0
        for (value in x) {
            val v = value * (0.5 - 0.5 * wa)
            re += v * a
            im += v * b
            val na = a * c - b * s
            b = a * s + b * c
            a = na
            val nwa = wa * wc - wb * ws
            wb = wa * ws + wb * wc
            wa = nwa
        }
        return sqrt(re * re + im * im)
    }

    /** The lowest lag next to [lag], null when it runs past the end of what is measured. */
    private fun deepest(cmnd: DoubleArray, lag: Int): Int? {
        val slack = maxOf(2, lag / 50)
        if (lag + slack >= cmnd.size) return null
        return (lag - slack..lag + slack).minByOrNull { cmnd[it] }
    }

    /** How deep the dip at [lag] goes between two samples (a high note's falls between them). */
    private fun bottom(cmnd: DoubleArray, lag: Int): Double {
        val a = cmnd.getOrElse(lag - 1) { cmnd[lag] }
        val b = cmnd[lag]
        val c = cmnd.getOrElse(lag + 1) { cmnd[lag] }
        val bend = a - 2 * b + c
        return if (bend > 0) (b - (a - c) * (a - c) / (8 * bend)).coerceAtLeast(0.0) else b
    }
}
