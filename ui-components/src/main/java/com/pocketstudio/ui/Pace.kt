package com.pocketstudio.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay

/**
 * Report 0.22.1 (« images lentes »: Sons 58 %, Mix 76 % of frames over 16 ms, 120 frames a second even on Live):
 * what moves between the engine's readings (the beat's breath, a falling peak, a pad's light, the finger's ripple)
 * moves about 30 times a second, never at every frame a 120 Hz screen offers: the window draws at that pace.
 */
const val MOVING_WAIT_MS = 30L

/** Waits for the next frame of what moves (about [MOVING_WAIT_MS] later, on any screen rate); its time in ns. */
suspend fun awaitMovingFrame(): Long {
    delay(MOVING_WAIT_MS)
    return withFrameNanos { it }
}

/**
 * [target] reached in [inMs] when it rises, [outMs] when it falls (0: at once), in steps of [awaitMovingFrame]: the
 * fade of a light, where animateFloatAsState would ask for every frame.
 */
@Composable
fun rememberMovingFade(target: Float, inMs: Int, outMs: Int): State<Float> {
    val state = remember { mutableFloatStateOf(target) }
    LaunchedEffect(target) {
        val from = state.floatValue
        if (from == target) return@LaunchedEffect
        val ms = if (target > from) inMs else outMs
        if (ms <= 0) {
            state.floatValue = target
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        while (true) {
            val f = ((awaitMovingFrame() - start) / 1e6f / ms).coerceIn(0f, 1f)
            state.floatValue = from + (target - from) * FastOutSlowInEasing.transform(f)
            if (f >= 1f) break
        }
    }
    return state
}
