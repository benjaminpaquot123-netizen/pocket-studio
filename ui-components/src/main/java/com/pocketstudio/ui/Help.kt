package com.pocketstudio.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.i18n.tr

/** A word of the app explained in one or two plain sentences. */
data class Help(val term: String, val text: String)

/**
 * For a help, what « Écouter un exemple » does (null: the word has no sound example). Given by the
 * app around its screens (the glossary's sound examples, phase 39); nothing by default.
 */
val LocalHelpListen = androidx.compose.runtime.staticCompositionLocalOf<(Help) -> (() -> Unit)?> { { null } }

/**
 * DIALOG-09 (lot RESTES-4): whether the example of a help is playing now (or being prepared), read while its
 * dialog is open so its button says « ■ Arrêter l'écoute »; never playing by default.
 */
val LocalHelpPlaying = androidx.compose.runtime.staticCompositionLocalOf<@Composable (Help) -> Boolean> { { false } }

/**
 * L-C4: stops the example of a help as its dialog closes, whether it plays, is being prepared or has just been asked
 * for (the dialog may not have been drawn again since the touch). Null: the « listen » button's own toggle stops it.
 */
val LocalHelpStop = androidx.compose.runtime.staticCompositionLocalOf<((Help) -> Unit)?> { null }

/** L-C11: the help as it reads now, while its dialog is open: one whose words follow a setting (the mode) changes with it. */
val LocalHelpNow = androidx.compose.runtime.staticCompositionLocalOf<@Composable (Help) -> Help> { { it } }

/**
 * The controls (their test tags) a help dot explains. Read by the guard test of the screens that
 * must explain every control that is not obvious (HelpCoverageTest): nothing else reads it.
 * Lot coquille4: a sentence on the screen that says what a button beside it is for (a notice's text and its
 * « Allonger le morceau ») carries it too: the explanation is already written there, no « ? » needed.
 */
val HelpAbout = androidx.compose.ui.semantics.SemanticsPropertyKey<List<String>>("HelpAbout") { parent, child -> parent.orEmpty() + child }

/**
 * A small faded "?" in a circle next to a term; a tap explains it. Discreet on purpose: it is
 * there for whoever wonders, not to draw the eye. [about]: the test tags of the controls it explains.
 */
@Composable
fun HelpDot(help: Help, modifier: Modifier = Modifier, color: Color = Neon.TextSecondary, about: List<String> = emptyList()) {
    // Kept when the screen turns (a dialog that vanished on rotation would look like a bug).
    var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    // Audit final (22): readable (4.5:1 on the panels; 0.55 gave 3:1) and a little larger. The touch
    // target is larger than the drawn circle: Compose widens a small target's touch to 48 dp.
    val ink = color.copy(alpha = 0.85f)
    Box(
        modifier
            .clip(CircleShape)
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { open = true }
            .padding(5.dp)
            .semantics {
                contentDescription = tr("Qu'est-ce que « %s » ?", help.term)
                if (about.isNotEmpty()) set(HelpAbout, about)
            }
            .testTag("help_${help.term}"),
        contentAlignment = Alignment.Center,
    ) {
        // Tour 9 L11 (N3, Arabic at 200 %: the « ? » 29 dp tall in an 18 dp ring, cut top and bottom; 19 dp at 130 %): the
        // ring is as tall as the « ? »'s line (1.25 times its size), never under 18 dp (pixel for pixel the old ring up to 115 %).
        val side = (with(LocalDensity.current) { 12.sp.toDp() } * 1.25f).coerceAtLeast(18.dp)
        Box(
            Modifier.size(side).border(1.dp, ink, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("?", color = ink, fontSize = 12.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
    if (open) HelpDialog(help) { open = false }
}

@Composable
fun HelpDialog(help: Help, onDismiss: () -> Unit) {
    val now = LocalHelpNow.current(help)
    val stop = LocalHelpStop.current
    val listen = LocalHelpListen.current(help)
    // DIALOG-09: the example plays here, the help staying open; its button says it plays and stops it.
    val playing = listen != null && LocalHelpPlaying.current(help)
    // The help closed while its example plays: the example stops with it.
    val close = {
        if (stop != null) stop(help) else if (playing) listen?.invoke()
        onDismiss()
    }
    ScaledAlertDialog(
        onDismissRequest = close,
        confirmButton = { TextButton(onClick = close) { Text(tr("Compris")) } },
        dismissButton = listen?.let { toggle ->
            {
                TextButton(onClick = toggle, modifier = Modifier.testTag("help_listen")) {
                    Text(if (playing) "■ " + tr("Arrêter l'écoute") else tr("▶ Écouter un exemple"))
                }
            }
        },
        title = { Text(now.term) },
        text = { Text(now.text, style = MaterialTheme.typography.bodyMedium) },
        containerColor = Neon.Surface,
    )
}

/** A term followed by its help dot, on one line. */
@Composable
fun WithHelp(help: Help?, modifier: Modifier = Modifier, about: List<String> = emptyList(), content: @Composable RowScope.() -> Unit) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        content()
        if (help != null) HelpDot(help, about = about)
    }
}
