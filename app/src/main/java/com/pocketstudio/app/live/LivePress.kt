package com.pocketstudio.app.live

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/**
 * Whether the grid the buttons sit in is scrolling (a fling still running): a finger that lands
 * then only stops it, as on any list, and launches nothing (see [launchOnPress]).
 */
internal val LocalGridScrolling = staticCompositionLocalOf<() -> Boolean> { { false } }

/**
 * A grid button that plays like a controller's: [press] on the finger's down (true: it launched
 * there and then, so a launch lands on the line after the press, not after the let-go); a finger
 * that slides past the touch slop is the grid scrolling, and what its press armed is taken back
 * ([retract]). When [press] did nothing (stopped, the song followed), a plain tap does [tap] on the
 * let-go, as a click. TalkBack's double tap: press, else tap.
 *
 * The scroll containers above still get every move (nothing is consumed here): the grid scrolls
 * from a pad as before. A finger landing while the grid still flings ([LocalGridScrolling]) only
 * stops it: neither press nor tap.
 */
internal fun Modifier.launchOnPress(
    press: () -> Boolean,
    retract: () -> Unit,
    tap: () -> Unit,
    /** Lot D2: a finger held still past the long-press time: what its press armed is taken back, then this. */
    hold: (() -> Unit)? = null,
    /** TalkBack's name for [hold] (a custom action). */
    holdLabel: String = "",
    /** REV-130: the gesture ended (lifted, slid, held, or TalkBack's click): nothing of it is pressed any more. */
    release: () -> Unit = {},
): Modifier = composed {
    // The lambdas change as the grid recomposes (a pad waiting, then playing): the gesture in
    // progress keeps running and calls the latest ones.
    val onPress by rememberUpdatedState(press)
    val onRetract by rememberUpdatedState(retract)
    val onTap by rememberUpdatedState(tap)
    val onHold by rememberUpdatedState(hold)
    val onRelease by rememberUpdatedState(release)
    val scrolling = LocalGridScrolling.current
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            // Read before the scroll containers see the down (they are outside: their pass comes after).
            if (scrolling()) return@awaitEachGesture  // the rest of the gesture is the list's
            val launched = onPress()
            try {
            val slop = viewConfiguration.touchSlop
            val holdAt = down.uptimeMillis + viewConfiguration.longPressTimeoutMillis
            while (true) {
                // Final pass: after the scroll containers had their say (a move they took is consumed).
                val wait = holdAt - currentEvent.changes.first().uptimeMillis
                val event = if (onHold != null) {
                    withTimeoutOrNull(wait.coerceAtLeast(1L)) { awaitPointerEvent(PointerEventPass.Final) }
                } else {
                    awaitPointerEvent(PointerEventPass.Final)
                }
                if (event == null) {
                    // Held still: the menu, never a launch.
                    if (launched) onRetract()
                    onHold?.invoke()
                    // The rest of the gesture (the finger lifting) does nothing more.
                    while (awaitPointerEvent(PointerEventPass.Final).changes.any { it.pressed }) Unit
                    break
                }
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    if (!launched && !change.isConsumed) onTap()
                    break
                }
                if (change.isConsumed || (change.position - down.position).getDistance() > slop) {
                    if (launched) onRetract()
                    break
                }
            }
            } finally {
                onRelease()
            }
        }
    // One node for TalkBack with the words inside it (audit stage 1: a row's « A » and its name, « ■ Tout »,
    // were read as a nameless button).
    }.semantics(mergeDescendants = true) {
        role = Role.Button
        onClick {
            if (!onPress()) onTap()
            onRelease()
            true
        }
        if (hold != null) customActions = listOf(CustomAccessibilityAction(holdLabel) { onHold?.invoke(); true })
    }
}

/**
 * REV-130 (two fingers on one Live column): the grid's presses in order, so that a finger sliding
 * away takes back only its own launch. Each button ([button]: one gesture at a time) presses [key]
 * (a column's key, null for a row or « ■ Tout », which reach every column).
 */
internal class PressLedger {
    private class Held(val n: Long, val key: String?, val launch: () -> Boolean)

    private var count = 0L
    /** Each button whose finger is still down with a launch to take back. */
    private val byButton = HashMap<String, Held>()
    /** The last press on each column, and the last on a row or « ■ Tout » (every column). */
    private val byKey = HashMap<String, Long>()
    private var lastRow = 0L

    /** Pass a press on; true when it launched (what the grid's press returned). */
    fun press(button: String, key: String?, launch: () -> Boolean): Boolean {
        if (!launch()) {
            byButton.remove(button)
            return false
        }
        val n = ++count
        byButton[button] = Held(n, key, launch)
        if (key == null) lastRow = n else byKey[key] = n
        return true
    }

    /**
     * The finger on [button] slid on: [take] takes its launch back. A column's finger leaves it when a
     * finger pressed the same column (or a row) since: the grid holds that later launch, which stays.
     * A row's launch always goes (it reached every column), and the fingers pressed after it and still
     * down are pressed again, so their launches stay (review of REV-130).
     */
    fun retract(button: String, key: String?, take: () -> Unit) {
        val held = byButton.remove(button) ?: return
        val n = held.n
        if (key != null) {
            if ((byKey[key] ?: 0L) <= n && lastRow <= n) take()
            return
        }
        take()
        val later = byButton.entries.filter { it.value.n > n }.sortedBy { it.value.n }
        for ((b, h) in later) if (!h.launch()) byButton.remove(b)
    }

    /** The finger on [button] lifted (or TalkBack's click ended): nothing of it is left to take back. */
    fun release(button: String) {
        byButton.remove(button)
    }
}
