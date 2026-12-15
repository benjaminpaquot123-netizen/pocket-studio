package com.pocketstudio.app.remix

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Lot remix-1214, B3: while the model separates the song, its four stems (drums, bass, vocals, other) appear one
 * after the other as the work goes on, each as a moving row of bars in its colour, so the long wait shows what it
 * is making. Drawn on a Canvas from heights computed once: nothing is allocated per frame.
 */
object SeparationAnim {
    /** The stems in the order they appear, with their engine index (for [stemColor]). */
    val STEMS = listOf("drums" to 0, "bass" to 1, "vocals" to 3, "other" to 2)

    /** How many stems are shown at [progress] (0..1): one at the start, all four from three quarters on. */
    fun shown(progress: Float): Int = (1 + floor(progress.coerceIn(0f, 1f) * 4f).toInt()).coerceIn(1, STEMS.size)

    internal const val BARS = 40
}

@Composable
fun SeparationAnim(progress: Float, modifier: Modifier = Modifier) {
    val count = SeparationAnim.shown(progress)
    val atOpen = remember { count }
    val wave = rememberInfiniteTransition(label = "separation")
    val phase = wave.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart), label = "phase",
    )
    Column(
        modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("remix_separation_anim"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SeparationAnim.STEMS.forEachIndexed { row, (stem, engine) ->
            if (row < count) {
                // A stem that appears fades in; the ones already there when the screen opens just show.
                val appear = remember(stem) { MutableTransitionState(row < atOpen).apply { targetState = true } }
                AnimatedVisibility(appear, enter = fadeIn() + expandVertically()) {
                    StemRow(stem, stemColor(engine), row, phase)
                }
            }
        }
    }
}

@Composable
private fun StemRow(stem: String, color: Color, row: Int, phase: State<Float>) {
    // Each stem its own shape, computed once (the draw only reads it).
    val heights = remember(row) {
        FloatArray(SeparationAnim.BARS) { i ->
            val x = i / SeparationAnim.BARS.toFloat()
            (0.35f + 0.35f * sin(2f * PI.toFloat() * (x * (row + 2) + row * 0.37f)) +
                0.3f * sin(2f * PI.toFloat() * x * (7 + row * 3))).coerceIn(0.12f, 1f)
        }
    }
    Row(Modifier.fillMaxWidth().height(22.dp).testTag("remix_anim_$stem"), verticalAlignment = Alignment.CenterVertically) {
        // The stem colour goes on a dot and the bars; the name stays in the text colour so it reads (contrast 4.5:1).
        Canvas(Modifier.width(8.dp).height(8.dp)) { drawCircle(color) }
        Text(
            StemStore.label(stem), color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 6.dp).width(66.dp),
        )
        Canvas(Modifier.weight(1f).height(22.dp)) {
            val step = size.width / SeparationAnim.BARS
            val barW = step * 0.6f
            val mid = size.height / 2f
            val p = phase.value
            for (i in 0 until SeparationAnim.BARS) {
                val pulse = 0.65f + 0.35f * sin(2f * PI.toFloat() * (p + i / SeparationAnim.BARS.toFloat() * 2f))
                val h = heights[i] * pulse * size.height
                drawRect(color, Offset(i * step, mid - h / 2f), Size(barW, h))
            }
        }
    }
}
