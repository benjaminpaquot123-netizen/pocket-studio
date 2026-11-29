package com.pocketstudio.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

/**
 * Report 0.22.1 (« images lentes »: Sons 58 %, Mix 76 % of frames over 16 ms, 120 frames a second even on Live):
 * what moves between the engine's readings (the beat's breath, a falling peak, a pad's light, the finger's ripple)
 * moves about 30 times a second, never at every frame a 120 Hz screen offers: the window draws at that pace.
 */
const val MOVING_WAIT_MS = 30L

/** The shared grid of what moves (rouge: not used yet). */
const val MOVING_PERIOD_NS = 33_333_333L

/** The first frame awaited is already one step on: 60 Hz and 90 Hz move every 33 ms, 120 Hz every 25 ms. */
private const val MOVING_SLACK_NS = 15_000_000L

/**
 * Waits for the next frame of what moves (about [MOVING_WAIT_MS] later, on any screen rate); its time in ns. The frames
 * between are skipped without changing anything, so nothing is drawn again for them; counted in frames, not with a
 * delay, so a fade follows the frame clock (a test's clock too: a delay stood still under waitForIdle, the pad unlit).
 */
suspend fun awaitMovingFrame(): Long = withMovingFrame { it }

/**
 * [onFrame] run inside the next frame of what moves ([awaitMovingFrame]), with its time in ns: what it changes is
 * applied with that frame, once, together with every other light changed in the same frame (a pad's light and its veil).
 */
suspend fun <R> withMovingFrame(onFrame: (Long) -> R): R {
    val first = withFrameNanos { it }
    while (true) {
        var out: Result<R>? = null
        withFrameNanos { t -> if (t - first >= MOVING_WAIT_MS * 1_000_000L - MOVING_SLACK_NS) out = Result.success(onFrame(t)) }
        out?.let { return it.getOrThrow() }
    }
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
            val f = withMovingFrame { t ->
                ((t - start) / 1e6f / ms).coerceIn(0f, 1f).also { state.floatValue = from + (target - from) * FastOutSlowInEasing.transform(it) }
            }
            if (f >= 1f) break
        }
    }
    return state
}
