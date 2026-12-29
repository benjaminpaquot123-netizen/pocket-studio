package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

/** How long « Fait : … » stays. */
private const val DONE_MS = 2500L

/**
 * The time the line stays, [DONE_MS] in the app. Gesture tests that drive a sheet (a bench touch settles a second, so
 * closing the sheet that made the line takes longer than the line lasts) hold it longer; they reset it after.
 */
internal var doneBarMs = DONE_MS

/** From this width the top bar holds ↶ ↷ itself (no thumb bar). */
private const val WIDE_DP = 600

/**
 * « Fait : un fill à la fin de C · Drop » with « Annuler » beside it, after an intention (the
 * part sheet, a kit): what was done is said, and undone in one touch. It goes by itself.
 * It floats over the page's lower edge for two and a half seconds (lot BARRE-1, DIALOG-79: gone quickly) and the page never changes height for it (audit ultra round 6,
 * N15: a line of its own in the bottom bar was tried and moved the page under the finger). Its host hides it while a
 * take runs and lets its message go.
 * Its card takes no finger, only its « Annuler » does: a touch on the card reaches the page under it (tour 7, replay
 * t4-26: at 200 % it came over « Enregistrer ma mélodie », a Surface ate the touch and no take started).
 * Lot C09 (CMA-29, SEA-04: over the keys, « Mes fichiers », the blocks): [overTopBar] lays it over the top bar instead,
 * the page left whole; there a touch on the card lets it go and reaches nothing of the hidden bar. On a wide screen it
 * covers the bar's left half only, never its ↶ ↷ (lot CŒUR-R3).
 * T18-01 (V2-016, V1-030): over the top bar « Annuler » is at the left, away from ▶ and from the « Fermer » of the page
 * just left (both at the right, where the finger still is); and a touch where ▶ is reaches ▶.
 */
@Composable
fun DoneBar(text: String?, undo: () -> Unit, dismiss: () -> Unit, modifier: Modifier = Modifier, overTopBar: Boolean = false) {
    if (text == null) return
    LaunchedEffect(text) {
        delay(doneBarMs)
        dismiss()
    }
    val shape = RoundedCornerShape(12.dp)
    // Lot CŒUR-R3: a wide screen has ↶ ↷ (and ●, ▶) on the top bar itself, at its right: over the bar the line keeps to
    // its left half, over the song's name, so those stay in reach (a phone keeps them on the thumb bar).
    val wide = overTopBar && LocalConfiguration.current.screenWidthDp >= WIDE_DP
    if (overTopBar) return OverTopBar(text, undo, dismiss, modifier.padding(horizontal = 12.dp).fillMaxWidth(if (wide) 0.5f else 1f), shape)
    // Not a Surface: a Surface consumes every touch on its bounds, and the line floats over the page's buttons.
    Row(
        modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth().testTag("done_bar")
            .shadow(6.dp, shape).clip(shape).background(Neon.SurfaceHigh)
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DoneWords(text, lines = 3)
        DoneUndo(undo)
    }
}

/** The card over the top bar: [undo] first, and nothing of it takes the touch meant for ▶ under it. */
@Composable
private fun OverTopBar(text: String, undo: () -> Unit, dismiss: () -> Unit, modifier: Modifier, shape: Shape) {
    val spots = LocalSpots.current
    // Where ▶ (« cette partie », « le morceau ») is under the card, from its left edge, in pixels.
    var play by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    val catch = Modifier.fillMaxHeight().pointerInput(dismiss) { detectTapGestures { dismiss() } }
    Box(
        modifier.testTag("done_bar").semantics { onClick(label = tr("Fermer")) { dismiss(); true } }.onGloballyPositioned { c ->
            val card = Rect(c.positionInWindow(), c.size.toSize())
            val under = PLAYS.mapNotNull { spots?.find(it) }.filter { it.overlaps(card) }
            play = if (under.isEmpty()) null else (under.minOf { it.left } - card.left).coerceAtLeast(0f) to (under.maxOf { it.right } - card.left).coerceAtMost(card.width)
        },
    ) {
        // The card hides the bar's buttons, so a touch on it only lets it go; ▶ alone is reached.
        BoxWithConstraints(Modifier.matchParentSize()) {
            val (from, to) = play ?: (constraints.maxWidth.toFloat() to constraints.maxWidth.toFloat())
            with(LocalDensity.current) {
                Box(catch.width(from.toDp()))
                Box(catch.align(Alignment.TopEnd).width((constraints.maxWidth - to).coerceAtLeast(0f).toDp()))
            }
        }
        Row(
            Modifier.fillMaxWidth().shadow(6.dp, shape).clip(shape).background(Neon.SurfaceHigh).heightIn(min = 56.dp)
                .padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DoneUndo(undo)
            // Two lines at most, so the card stays on the bar's row and off the status bar.
            DoneWords(text, lines = 2)
        }
    }
}

/** ▶ in the top bar: « cette partie », « le morceau » (their names in [LocalSpots]). */
private val PLAYS = listOf("top_play", "top_song")

@Composable
private fun RowScope.DoneWords(text: String, lines: Int) {
    Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, maxLines = lines, overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(horizontal = 10.dp).testTag("done_text"))
}

@Composable
private fun DoneUndo(undo: () -> Unit) {
    TextButton(onClick = undo, modifier = Modifier.testTag("done_undo")) { Text(tr("Annuler (défaire)")) }
}

/**
 * Tour 9, F111 (« Le message « nouvelle longueur » disparaît après quelques secondes ou au geste suivant. »): the next
 * touch or swipe on the page lets « Fait : … » go, at the finger's release. Read last (final pass), so « Annuler » has
 * had its click; and only the message shown when the finger came down goes: one that this very touch said stays.
 * [done] is read as it is now, not as composed: a click's new message is not composed yet at the release.
 */
fun Modifier.letDoneGoAtNextTouch(done: StateFlow<String?>, dismiss: () -> Unit): Modifier = pointerInput(done, dismiss) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        val shown = done.value
        do {
            val event = awaitPointerEvent(PointerEventPass.Final)
        } while (event.changes.any { it.pressed })
        if (shown != null && done.value == shown) dismiss()
    }
}
