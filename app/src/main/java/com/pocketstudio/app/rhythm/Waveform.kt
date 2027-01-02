package com.pocketstudio.app.rhythm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.drawText
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Visible part of a waveform: [start] and [width] are fractions of the whole sound. */
data class WaveWindow(val start: Float = 0f, val width: Float = 1f) {
    /** Pinch around [focus] (0..1 of the view) and pan by [pan] (fraction of the view). */
    fun transform(zoom: Float, focus: Float, pan: Float): WaveWindow {
        val newWidth = (width / zoom).coerceIn(MIN_WIDTH, 1f)
        val anchor = start + focus * width
        val newStart = (anchor - focus * newWidth - pan * newWidth).coerceIn(0f, 1f - newWidth)
        return WaveWindow(newStart, newWidth)
    }

    companion object {
        const val MIN_WIDTH = 1f / 64
    }
}

/**
 * Two fingers, or one that slides sideways: the wave's ([onMove]: centroid, pan, zoom). One that slides up or down
 * is left to the page, which scrolls (lot C18T-62: the wave took every slide). [slid] tells the tap of the same
 * finger that it was a slide, even where no page takes it.
 */
private suspend fun PointerInputScope.detectWaveGestures(slid: BooleanArray, onMove: (Offset, Offset, Float) -> Unit) = awaitEachGesture {
    awaitFirstDown(requireUnconsumed = false)
    slid[0] = false
    var moved = Offset.Zero
    var ours = false
    // N-1-62-2: once it scrolls the page, the gesture stays the page's to its end, a second finger or not.
    var page = false
    do {
        val event = awaitPointerEvent()
        val pan = event.calculatePan()
        if (!page && event.changes.count { it.pressed } > 1) {
            ours = true
            slid[0] = true
        } else if (!slid[0]) {
            moved += pan
            if (moved.getDistance() > viewConfiguration.touchSlop) {
                slid[0] = true
                ours = abs(moved.x) >= abs(moved.y)
                page = !ours
            }
        }
        if (ours) {
            val centroid = event.calculateCentroid(useCurrent = false)
            if (centroid != Offset.Unspecified) onMove(centroid, pan, event.calculateZoom())
            event.changes.forEach { if (it.positionChanged()) it.consume() }
        }
    } while (event.changes.any { it.pressed })
}

/** Min/max outline of a sound ([peaks] from [PadSamples.peaks]); pinch to zoom, drag sideways to move. */
@Composable
fun Waveform(
    peaks: FloatArray,
    color: Color,
    modifier: Modifier = Modifier,
    region: Pair<Float, Float> = 0f to 1f,
    markers: List<Float> = emptyList(),
    markerColor: Color = Color.White,
    onTap: ((Float) -> Unit)? = null,
    /** As [onTap], with the part of the sound shown (1: all of it, less when zoomed in). */
    onTapIn: ((at: Float, width: Float) -> Unit)? = null,
    /** Bar lines over the sound: (fraction of it, bar number), numbered where there is room. */
    bars: List<Pair<Float, Int>> = emptyList(),
) = com.pocketstudio.ui.LeftToRight {
    val barText = androidx.compose.ui.text.rememberTextMeasurer()
    val barStyle = androidx.compose.ui.text.TextStyle(color = Color.White.copy(alpha = 0.6f), fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp))
    var start by remember(peaks) { mutableFloatStateOf(0f) }
    var width by remember(peaks) { mutableFloatStateOf(1f) }
    val slid = remember { BooleanArray(1) }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(96.dp)
            .testTag("waveform")
            .pointerInput(peaks, onTap, onTapIn) {
                if (onTap != null || onTapIn != null) detectTapGestures { p ->
                    if (slid[0]) return@detectTapGestures
                    val at = start + width * p.x / size.width
                    onTap?.invoke(at)
                    onTapIn?.invoke(at, width)
                }
            }
            .pointerInput(peaks) {
                detectWaveGestures(slid) { centroid, pan, zoom ->
                    val w = WaveWindow(start, width).transform(zoom, centroid.x / size.width, pan.x / size.width)
                    start = w.start
                    width = w.width
                }
            },
    ) {
        val buckets = peaks.size / 2
        if (buckets == 0) return@Canvas
        val dim = color.copy(alpha = 0.3f)
        val mid = size.height / 2
        val columns = size.width.toInt().coerceAtLeast(1)
        for (x in 0 until columns) {
            val from = ((start + width * x / columns) * buckets).toInt().coerceIn(0, buckets - 1)
            val to = ((start + width * (x + 1) / columns) * buckets).toInt().coerceIn(from + 1, buckets)
            var lo = 0f
            var hi = 0f
            for (b in from until to) {
                lo = minOf(lo, peaks[b * 2])
                hi = maxOf(hi, peaks[b * 2 + 1])
            }
            val where = start + width * (x + 0.5f) / columns
            drawLine(
                if (where < region.first || where > region.second) dim else color,
                Offset(x.toFloat(), mid - hi.coerceIn(-1f, 1f) * mid),
                Offset(x.toFloat(), mid - lo.coerceIn(-1f, 1f) * mid + 1f),
                strokeWidth = 1f,
            )
        }
        var lastLabel = -1000f
        bars.forEach { (at, bar) ->
            val x = (at - start) / width * size.width
            if (x !in 0f..size.width) return@forEach
            drawLine(Color.White.copy(alpha = 0.22f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            // A number where it does not run into the one before.
            if (x - lastLabel >= 28f * density) {
                drawText(barText, "$bar", Offset(x + 2f * density, 1f * density), barStyle)
                lastLabel = x
            }
        }
        markers.forEach { m ->
            val x = (m - start) / width * size.width
            if (x in 0f..size.width) drawLine(markerColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 3f)
        }
    }
}
