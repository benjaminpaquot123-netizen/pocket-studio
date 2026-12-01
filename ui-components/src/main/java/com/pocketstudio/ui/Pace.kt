package com.pocketstudio.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

/**
 * Report 0.22.1 (« images lentes »: Sons 58 %, Mix 76 % of frames over 16 ms, 120 frames a second even on Live):
 * what moves between the engine's readings (the beat's breath, a falling peak, a pad's light, the finger's ripple)
 * moves about 30 times a second, never at every frame a 120 Hz screen offers: the window draws at that pace.
 *
 * Report 3, BenStudio Test 0.22.1 (Sons still 59 %, Mix 75 % of slow frames): each light counted its 30 ms from the
 * frame it started on, so lights started a frame apart moved on alternate frames and the window was drawn again at
 * nearly every frame. What moves now steps on ONE grid shared by the whole app: the first frame of each period of
 * [MOVING_PERIOD_NS] on the frame clock (the vsync time, System.nanoTime's base). Every light, peak, breath and ripple
 * moves on that same frame, and the engine's readings are published on it too ([nanosToMovingStep]).
 */
const val MOVING_PERIOD_NS = 33_333_333L

/** The step of the shared grid that the frame time [frameNanos] falls in. */
fun movingStepOf(frameNanos: Long): Long = Math.floorDiv(frameNanos, MOVING_PERIOD_NS)

/**
 * Nanoseconds from [now] (System.nanoTime) to the start of the next step of the shared grid whose index is a multiple
 * of [every] (1: the very next step): a poll of the engine that waits this long publishes its reading just before the
 * frame on which the lights move, never on a frame of its own.
 */
fun nanosToMovingStep(now: Long = System.nanoTime(), every: Int = 1): Long {
    val n = every.coerceAtLeast(1).toLong()
    val next = (Math.floorDiv(now, MOVING_PERIOD_NS) / n + 1) * n
    return next * MOVING_PERIOD_NS - now
}

/** Waits for the next frame of what moves (the next step of the shared grid); its time in ns. */
suspend fun awaitMovingFrame(): Long = withMovingFrame { it }

/**
 * [onFrame] run inside the next frame of what moves, with its time in ns: the first frame of the next step of the
 * shared grid ([MOVING_PERIOD_NS]). The frames between are skipped without changing anything; what [onFrame] changes is
 * applied with that frame, together with every other light of the app (they all wait for the same frame). Counted in
 * frames, not with a delay, so it follows the frame clock (a test's clock too).
 */
suspend fun <R> withMovingFrame(onFrame: (Long) -> R): R = onMovingGrid({ withFrameNanos(it) }, onFrame)

/** [withMovingFrame] for what moves without end while the song plays (the breath): a test's idle does not wait for it. */
suspend fun <R> withInfiniteMovingFrame(onFrame: (Long) -> R): R = onMovingGrid({ withInfiniteAnimationFrameNanos(it) }, onFrame)

private suspend inline fun <R> onMovingGrid(frame: suspend ((Long) -> Unit) -> Unit, crossinline onFrame: (Long) -> R): R {
    var step = Long.MIN_VALUE
    while (true) {
        var out: Result<R>? = null
        frame { t ->
            val s = movingStepOf(t)
            if (step == Long.MIN_VALUE) step = s else if (s != step) out = Result.success(onFrame(t))
        }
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

/**
 * Tour 10, ANIM-1 to ANIM-6 (lights that beat without end, each on an infinite transition: a new value at every vsync,
 * 120 a second on the phone): the milliseconds since the loop started, given to [onMs] on the shared grid of what
 * moves ([withInfiniteMovingFrame]) until it is cancelled. A light computes its value from them.
 */
suspend fun movingMillisLoop(onMs: (Long) -> Unit): Nothing {
    var start = Long.MIN_VALUE
    while (true) {
        withInfiniteMovingFrame { t ->
            if (start == Long.MIN_VALUE) start = t
            onMs((t - start) / 1_000_000L)
        }
    }
}

/**
 * The milliseconds of a light that beats without end, on the shared grid of what moves ([movingMillisLoop]); nothing
 * runs (and it stays 0) unless [active]. Read it where it is drawn: only the drawing follows.
 */
@Composable
fun rememberMovingMillis(active: Boolean = true): State<Long> {
    val ms = remember { mutableLongStateOf(0L) }
    LaunchedEffect(active) {
        if (active) movingMillisLoop { ms.longValue = it }
    }
    return ms
}

/**
 * A breath between [low] and [high] at [ms]: from [low] up to [high] in [halfMs], then back down, eased as a tween's
 * default (the infinite transitions in reverse it replaces started at their initial value [low]: so does this).
 */
fun movingBreath(ms: Long, halfMs: Int, low: Float, high: Float): Float {
    val half = halfMs.coerceAtLeast(1).toLong()
    val leg = Math.floorMod(ms, 2 * half)
    val up = if (leg < half) leg.toFloat() / half else (2 * half - leg).toFloat() / half
    return low + (high - low) * FastOutSlowInEasing.transform(up)
}
