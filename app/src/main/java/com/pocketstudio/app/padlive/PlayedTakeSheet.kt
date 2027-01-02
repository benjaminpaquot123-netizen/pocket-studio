package com.pocketstudio.app.padlive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledBottomSheet
import kotlinx.coroutines.delay

/** « Enregistrer ce que je joue » (lot B2), as the mockup's red button: its words say where the take is. [tight]: a small phone or a big font, its words take the margins. */
@Composable
internal fun PlayedButton(state: PlayedTakeUi, press: () -> Unit, modifier: Modifier, tight: Boolean = false, narrow: Boolean = false) {
    val words = when (state) {
        PlayedTakeUi.Ready, is PlayedTakeUi.Done -> tr("Enregistrer ce que je joue")
        PlayedTakeUi.Armed -> tr("Touche un pad, ça part à la mesure")
        is PlayedTakeUi.Recording -> com.pocketstudio.model.i18n.trCount(state.bars, "1 mesure · touche pour finir", "%d mesures · touche pour finir")
        PlayedTakeUi.Ending -> tr("Ça finit à la mesure…")
    }
    val on = state is PlayedTakeUi.Recording || state == PlayedTakeUi.Ending
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.heightIn(min = 52.dp).clip(shape)
            .background(if (on) Neon.Red.copy(alpha = 0.30f) else Neon.Red.copy(alpha = 0.12f))
            .border(1.dp, Neon.Red.copy(alpha = if (on || state == PlayedTakeUi.Armed) 0.9f else 0.45f), shape)
            .clickable(role = Role.Button, onClick = press)
            .padding(horizontal = if (tight) 8.dp else 14.dp)
            .testTag("padlive_played"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (tight) 6.dp else 10.dp),
    ) {
        Box(Modifier.size(if (tight) 12.dp else 14.dp).clip(CircleShape).background(if (state == PlayedTakeUi.Armed) Neon.Red.copy(alpha = 0.5f) else Neon.Red))
        // Next to « Moins » and « Tout couper » (G8) on a small phone: two lines, smaller before it is cut.
        val style = MaterialTheme.typography.titleMedium.let { if (tight) it.copy(letterSpacing = 0.sp) else it }
        // C18-langues-04: in the narrow column of a phone lying down, « 12 mesures · touche pour finir » lost its end: a third
        // line there, in the height the button has already.
        val most = if (narrow) 48.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f) else androidx.compose.ui.unit.Dp.Unspecified
        Text(
            words, style = style.copy(lineHeight = 1.15.em), color = Neon.TextPrimary, maxLines = if (narrow) 3 else 2, overflow = TextOverflow.Ellipsis,
            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(10.sp, style.fontSize),
            modifier = Modifier.weight(1f).heightIn(max = most).testTag("padlive_played_words"),
        )
    }
}

/** The take waiting could not be placed, and why ([PlayedTake.unwritten]): given by the page around [PlayedTakeSheet]. */
internal val LocalTakeUnwritten = staticCompositionLocalOf<String?> { null }

/** The take recorded: on an empty pad ([emptyPad], « A12 »; null: none free), in a brick of the Live, or thrown away.
 * T17-01: back, a touch beside or a swipe down never throws it away: the sheet stays and asks.
 * T18-01, V2-081: « Jeter la prise » asks the same question; only « Jeter la prise » under it throws it away. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayedTakeSheet(bars: Int, emptyPad: String?, actions: PadLiveActions) {
    var asking by remember { mutableStateOf(false) }
    val state = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        // The veil touched or the sheet swiped down: it stays, on its question.
        confirmValueChange = { to -> (to != SheetValue.Hidden).also { if (!it) asking = true } },
    )
    ScaledBottomSheet(onDismissRequest = { asking = true }, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("padlive_take_sheet"), scrolls = true) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                whole(com.pocketstudio.model.i18n.trCount(bars, "Ta prise : 1 mesure", "Ta prise : %d mesures")),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary,
            )
            if (asking) {
                KeepTheTake(stay = { asking = false }, drop = actions.dropTake)
                return@Column
            }
            // Over the page's own messages, the sheet hides them: said here too.
            LocalTakeUnwritten.current?.let {
                Text(whole(it), style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = Modifier.testTag("padlive_take_unwritten"))
            }
            Text(whole(tr("Où la mettre ? Elle tourne en boucle au tempo du morceau.")), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
            Button(onClick = actions.placeOnPad, enabled = emptyPad != null, modifier = Modifier.fillMaxWidth().testTag("padlive_take_pad")) {
                Text(whole(if (emptyPad != null) tr("Sur le pad vide %s", emptyPad) else tr("Aucun pad vide")))
            }
            OutlinedButton(onClick = actions.placeInBrick, modifier = Modifier.fillMaxWidth().testTag("padlive_take_brick")) {
                Text(whole(tr("Dans une brique du Live")))
            }
            TextButton(onClick = { asking = true }, modifier = Modifier.fillMaxWidth().testTag("padlive_take_drop")) {
                Text(whole(tr("Jeter la prise")), color = Neon.TextSecondary)
            }
        }
    }
}

/** Closing the sheet, or « Jeter la prise »: the take is nowhere yet, so it asks before losing it. */
@Composable
private fun KeepTheTake(stay: () -> Unit, drop: () -> Unit) {
    Text(
        whole(tr("Garder ta prise ?")), style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary,
        modifier = Modifier.testTag("padlive_take_ask"),
    )
    Text(whole(tr("Elle n'est encore nulle part : sans place, elle est perdue.")), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
    Button(onClick = stay, modifier = Modifier.fillMaxWidth().testTag("padlive_take_stay")) { Text(whole(tr("Garder la prise"))) }
    TextButton(onClick = drop, modifier = Modifier.fillMaxWidth().testTag("padlive_take_drop")) {
        Text(whole(tr("Jeter la prise")), color = Neon.TextSecondary)
    }
}

/**
 * V2-167 (lot P-06): Korean words are written with spaces between them, yet a line may break between any two of their
 * syllables: a word joiner between the letters of a word keeps each one in one piece. Other languages: [text] as it is.
 */
private fun whole(text: String): String {
    fun hangul(c: Char) = c in '\uAC00'..'\uD7A3'
    return buildString {
        text.forEachIndexed { i, c ->
            if (i > 0 && !c.isWhitespace() && !text[i - 1].isWhitespace() && (hangul(c) || hangul(text[i - 1]))) append('\u2060')
            append(c)
        }
    }
}

/** A word shown for a few seconds under the pages (a take placed, too short…), where « Préparation du pack… » shows. */
@Composable
internal fun PadLiveMessage(text: String, shown: () -> Unit, modifier: Modifier = Modifier, fitted: Boolean = false) {
    LaunchedEffect(text) {
        delay(MESSAGE_MS)
        shown()
    }
    val tagged = modifier.testTag("padlive_message")
    // [fitted]: in the kept take's band, three lines at most that get smaller before any cut.
    if (fitted) com.pocketstudio.ui.FitText(text, tagged, MaterialTheme.typography.bodyMedium.copy(lineHeight = 1.15.em), color = Neon.Amber, maxLines = 3)
    else Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = tagged)
}

private const val MESSAGE_MS = 3_500L
