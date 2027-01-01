package com.pocketstudio.app.rhythm

import com.pocketstudio.model.i18n.tr

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.takeWhole
import kotlin.math.abs

enum class SliceMode {
    Attacks, Grid;

    val label: String get() = when (this) {
        Attacks -> tr("Attaques")
        Grid -> tr("Grille")
    }
}

/** The slicing panel: cut positions (fractions of the whole sound, the first is always 0). */
data class SlicerUi(
    val file: String,
    val markers: List<Float> = listOf(0f),
    val mode: SliceMode = SliceMode.Attacks,
    val sensitivity: Float = 0.5f,
    val grid: Int = 8,
    val busy: Boolean = false,
    /** The cuts put by hand: another sensitivity looks for the attacks again and leaves them (S14). */
    val placed: List<Float> = emptyList(),
)

/** Pure slicing rules, shared by the screen and the tests. */
object Slicer {
    val GRIDS = listOf(2, 4, 8, 16)

    /** How near a cut a touch takes it away, as a part of the width shown. */
    const val TOLERANCE = 0.015f

    fun grid(n: Int): List<Float> = List(n.coerceIn(1, DrumPattern.PAD_COUNT)) { it.toFloat() / n }

    /** Adds a cut at [at], or removes the cut within [tolerance] of it (never the first). */
    fun toggle(markers: List<Float>, at: Float, tolerance: Float = TOLERANCE): List<Float> {
        val near = markers.drop(1).minByOrNull { abs(it - at) }
        return if (near != null && abs(near - at) <= tolerance) {
            markers - near
        } else if (at > tolerance && at < 1f - tolerance && markers.size < DrumPattern.PAD_COUNT) {
            (markers + at).sorted()
        } else {
            markers
        }
    }

    /** The attacks [found] with the cuts [placed] by hand, [max] at most: an attack on a placed cut (nearer than [same]) is that cut. The cuts by hand all stay, only attacks give way. */
    fun withPlaced(found: List<Float>, placed: List<Float>, max: Int, same: Float = SAME): List<Float> {
        return (notPlaced(found, placed, same).take((max - placed.size).coerceAtLeast(1)) + placed).sorted()
    }

    /**
     * The attacks to put beside the cuts [placed] by hand, [max] in all; [find]: the detector, given
     * how many at most (the start included): it keeps the strongest, so fewer are asked until they fit.
     */
    fun attacksBeside(placed: List<Float>, max: Int, same: Float, find: (Int) -> List<Float>): List<Float> {
        val room = (max - placed.size).coerceAtLeast(1)
        var asked = max
        while (true) {
            val found = find(asked)
            val over = notPlaced(found, placed, same).size - room
            if (over <= 0 || asked <= 1) return found
            asked = (minOf(asked, found.size) - over).coerceAtLeast(1)
        }
    }

    fun attacksBeside(placed: List<Float>, max: Int, find: (Int) -> List<Float>): List<Float> = attacksBeside(placed, max, SAME, find)

    /** The attacks [found] that no cut [placed] by hand is on (the start always counts). */
    private fun notPlaced(found: List<Float>, placed: List<Float>, same: Float) = found.filter { f -> f <= 0f || placed.none { abs(it - f) < same } }

    /** How near two cuts are the same one in a sound of [seconds]: 20 ms at most (S-88-3: a share alone is 120 ms of a minute). */
    fun sameFor(seconds: Double): Float = if (seconds > 0) minOf(SAME, (SAME_SECONDS / seconds).toFloat()) else SAME

    /** Two cuts nearer than this share of the sound are the same one, in a short sound. */
    private const val SAME = 0.002f
    private const val SAME_SECONDS = 0.02

    /** Pads [firstPad]… each get one slice of [source]'s file; slices past the last pad are dropped. */
    fun toPads(source: PadSample, markers: List<Float>, firstPad: Int): List<Pair<Int, PadSample>> {
        val cuts = (markers.filter { it in 0f..1f } + 0f).distinct().sorted()
        return cuts.mapIndexedNotNull { i, start ->
            val pad = firstPad + i
            if (pad >= DrumPattern.PAD_COUNT) return@mapIndexedNotNull null
            val end = cuts.getOrElse(i + 1) { 1f }
            pad to PadSample(file = source.file, name = "${source.name.takeWhole(34)} ${i + 1}", start = start, end = end, gain = source.gain)
        }
    }

    fun apply(drums: DrumPattern, slices: List<Pair<Int, PadSample>>): DrumPattern =
        slices.fold(drums) { d, (pad, s) -> d.withSample(pad, s) }
}
