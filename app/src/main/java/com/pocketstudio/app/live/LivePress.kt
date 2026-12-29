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
 *
 * C18-live-132: once every finger has slid, what waits is what waited before them. The grid undoes its
 * presses the last one first ([undo]: takes back the last press left on a key), so a finger that slides
 * under a later launch leaves its own to be undone when that later one goes ([Press.slid]).
 */
internal class PressLedger(
    /** Whether the launch on a key still waits for its line (else it has played: it stays, and is not sent again). */
    private val waits: (key: String?) -> Boolean = { true },
    private val undo: (key: String?) -> Unit = {},
) {
    private class Press(val button: String, val key: String?, val launch: () -> Boolean) {
        /** Its finger slid away while a later launch hid its own. */
        var slid = false

        /** Whether this launch replaced all of [other]'s. */
        fun covers(other: Press) = key == null || key == other.key
    }

    /** The presses not lifted, in order. */
    private val presses = ArrayList<Press>()

    /** Pass a press on; true when it launched (what the grid's press returned). */
    fun press(button: String, key: String?, launch: () -> Boolean): Boolean {
        if (!launch()) {
            release(button, lifted = false)
            return false
        }
        presses += Press(button, key, launch)
        return true
    }

    /**
     * The finger on [button] slid on: [take] takes its launch back. It stays while a later finger's launch
     * hides it. A row's launch always goes (it reached every column), and the fingers pressed after it and
     * still down are pressed again, so their launches stay (review of REV-130).
     */
    fun retract(button: String, key: String?, take: () -> Unit) {
        val at = held(button)
        if (at < 0) return
        val press = presses[at]
        val later = presses.drop(at + 1)
        if (later.any { it.covers(press) }) {
            press.slid = true
            return
        }
        // Only a row has other columns' presses to undo first.
        val over = if (key == null) later else emptyList()
        val again = over.filter { !it.slid && waits(it.key) }
        over.asReversed().forEach { undo(it.key) }
        presses.removeAll(over.toSet() + press)
        take()
        // The launches it hid come back, but for those whose finger has slid.
        while (true) {
            val under = presses.indices.lastOrNull { i -> presses[i].slid && presses.drop(i + 1).none { it.covers(presses[i]) } } ?: break
            undo(presses.removeAt(under).key)
        }
        for (p in again) if (p.launch()) presses += p
    }

    /** The finger on [button] lifted (or TalkBack's click ended): nothing of it is left to take back. */
    fun release(button: String) = release(button, lifted = true)

    private fun release(button: String, lifted: Boolean) {
        val at = held(button)
        if (at < 0) return
        val press = presses.removeAt(at)
        // Its launch is wanted: those it replaced are gone for good.
        if (lifted) presses.subList(0, at).removeAll { press.covers(it) }
    }

    private fun held(button: String) = presses.indexOfLast { it.button == button && !it.slid }
}
