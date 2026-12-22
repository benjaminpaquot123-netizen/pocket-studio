package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    // Not a Surface: a Surface consumes every touch on its bounds, and the line floats over the page's buttons.
    Row(
        modifier.padding(horizontal = 12.dp, vertical = if (overTopBar) 0.dp else 8.dp).fillMaxWidth(if (wide) 0.5f else 1f).testTag("done_bar")
            .shadow(6.dp, shape).clip(shape).background(Neon.SurfaceHigh)
            // Over the top bar: the card hides its buttons, so a touch on it only lets it go (« Annuler » has its own).
            .then(if (overTopBar) Modifier.pointerInput(dismiss) { detectTapGestures { dismiss() } }
                .semantics { onClick(label = tr("Fermer")) { dismiss(); true } }.heightIn(min = 56.dp) else Modifier)
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
            // Over the top bar: two lines at most, so the card stays on the bar's row and off the status bar.
            maxLines = if (overTopBar) 2 else 3, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp).testTag("done_text"))
        TextButton(onClick = undo, modifier = Modifier.testTag("done_undo")) { Text(tr("Annuler (défaire)")) }
    }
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
