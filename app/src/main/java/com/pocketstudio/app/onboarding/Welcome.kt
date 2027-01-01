package com.pocketstudio.app.onboarding

import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.ScaledDialog

import com.pocketstudio.model.i18n.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.scrollHintItem
import com.pocketstudio.app.ui.IconMedallion
import com.pocketstudio.app.ui.showcasePanel

/** The three ways to start offered at the first launch, and "later" (stay on the first project). */
class WelcomeActions(
    val guided: () -> Unit = {},
    /** « J'apprends »: the tutorial's chooser (Facile or Pro, then the style). */
    val learn: () -> Unit = {},
    val demo: () -> Unit = {},
    val empty: () -> Unit = {},
    val later: () -> Unit = {},
    /** Remix testers (Sarah): « Extraire la voix d'une chanson », the Remix on a project of its own. */
    val remix: () -> Unit = {},
    /** The mode of the project about to start: Simple (true) or Pro (false), chosen at « Simple ou Pro ? ». */
    val chooseMode: (Boolean) -> Unit = {},
    /** Pad Live (lot B3: the child persona installed the app and found no Pad Live): the pads ready to play, straight away. */
    val padLive: () -> Unit = {},
    /** Audit ultra round 2, zone 1, n° 3: « Défis » (three stars): Pad Live opened on its challenges, straight away. */
    val challenges: () -> Unit = {},
    /**
     * Audit ultra round 2, n° 21 (seat B b, a guitarist: nothing here to record a voice or a guitar):
     * the first project's beat, on the microphone's page (no « Simple ou Pro ? », as « Plus tard »).
     */
    val voice: () -> Unit = {},
)

/** V2-015: the style of the empty song asked for at the welcome; AppRoot makes that song. */
internal object StyledEmptySong { var asked by mutableStateOf<String?>(null) }

/**
 * The first launch: one welcome line and three big choices (the guided song, a demo to listen
 * to, an empty project) instead of pages of text. Shown while [show]; once a demo is chosen and
 * opened (the activity rebuilds), a short dialog offers to play it ([playDemo]). [refused] goes up each
 * time the project asked for could not be made (a full phone): the cards answer again (C18-tuto-10).
 */
@Composable
fun FirstLaunch(show: Boolean, actions: WelcomeActions, playDemo: () -> Unit, simple: Boolean = false, inline: Boolean = false, refused: Int = 0) {
    // Kept through the rebuild that opening the demo does.
    var demoReady by rememberSaveable(key = "demo_ready") { mutableStateOf(false) }
    // A project is being opened (the activity rebuilds then): the choices stay until it is.
    var leaving by remember { mutableStateOf(false) }
    // S-07-4: Pad Live or the challenges being opened: said on the page, and no other card starts a second song meanwhile.
    var opening by remember { mutableStateOf(false) }
    // Owner (2026-10-29): each way to start (but « Plus tard ») asks « Simple ou Pro ? » first; its
    // Retour comes back to the choices. The way touched waits here (kept through a rotation).
    var asking by rememberSaveable(key = "welcome_asking") { mutableStateOf<String?>(null) }
    var emptyStyle by rememberSaveable(key = "welcome_empty_style") { mutableStateOf<String?>(null) }
    LaunchedEffect(refused) { if (refused > 0) { leaving = false; opening = false; demoReady = false } }
    LaunchedEffect(show) { if (!show) opening = false }
    if (show || leaving) {
        val dismiss = { if (asking != null) asking = null else { leaving = false; opening = false; demoReady = false; actions.later() } }
        // [inline]: drawn in the app's own window, over the studio, as « Que veux-tu faire ? » is (Benjamin's video,
        // 2026-11-21: as a window of its own it waited for the opening's logo to end, the studio flashing in between).
        val frame: @Composable (@Composable () -> Unit) -> Unit = if (inline) { body ->
            androidx.activity.compose.BackHandler(onBack = dismiss)
            // Takes every touch (the studio under it never gets one); clear of the status and navigation bars.
            Surface(color = Neon.Background, modifier = Modifier.fillMaxSize().testTag("welcome_page")) {
                Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) { body() }
            }
        } else { body ->
            ScaledDialog(
                onDismissRequest = dismiss,
                properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
            ) { body() }
        }
        frame {
            Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                val start: (String) -> Unit = { way ->
                    when (way) {
                        "guided" -> actions.guided()
                        "learn" -> actions.learn()
                        // A second quick touch while the first project opens makes no second one.
                        "demo" -> if (!leaving) { demoReady = true; leaving = true; actions.demo() }
                        "empty" -> if (!leaving) { leaving = true; emptyStyle?.let { StyledEmptySong.asked = it } ?: actions.empty() }
                        "remix" -> if (!leaving) { leaving = true; actions.remix() }
                    }
                }
                val busy = leaving || opening
                val way = asking
                if (way != null) Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        com.pocketstudio.app.ui.ModeStep(
                            choose = { v -> asking = null; actions.chooseMode(v); start(way) },
                            back = { asking = null },
                            tuto = way == "learn",
                        )
                    }
                    // V2-015: the empty song's style, seen and changed before it is made.
                    if (way == "empty") com.pocketstudio.app.projects.EmptyStyle(emptyStyle, !busy, Modifier) { emptyStyle = it }
                } else WelcomeScreen(
                    WelcomeActions(
                        guided = { if (!busy) asking = "guided" },
                        learn = { if (!busy) asking = "learn" },
                        demo = { if (!busy) asking = "demo" },
                        empty = { if (!busy) asking = "empty" },
                        remix = { if (!busy) asking = "remix" },
                        // No « Simple ou Pro ? » for Pad Live: it has its own simple level.
                        padLive = { if (!busy) { opening = true; actions.padLive() } },
                        challenges = { if (!busy) { opening = true; actions.challenges() } },
                        voice = { if (!busy) { demoReady = false; actions.voice() } },
                        later = { leaving = false; opening = false; demoReady = false; actions.later() },
                    ),
                    simple = simple,
                )
                if (busy) Opening()
            }
        }
    } else if (demoReady) {
        ScaledAlertDialog(
            onDismissRequest = { demoReady = false },
            title = { Text(tr("Ta démo est prête")) },
            text = {
                Text(
                    if (simple) tr("Écoute-la en entier, puis va voir dans Mon morceau comment elle est construite : tu peux tout changer.")
                    else tr("Écoute-la en entier, puis va voir dans Structure comment elle est construite : tu peux tout changer."),
                )
            },
            confirmButton = {
                Button(onClick = { demoReady = false; playDemo() }, modifier = Modifier.testTag("demo_play")) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text(" " + tr("Écouter"))
                }
            },
            dismissButton = { TextButton(onClick = { demoReady = false }) { Text(tr("Plus tard")) } },
            modifier = Modifier.testTag("demo_ready"),
        )
    }
}

/** « Ouverture du morceau… » over the middle of the page, wherever it is scrolled; the cards under it stay readable. */
@Composable
private fun Opening() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(
            color = Neon.SurfaceHigh, shape = RoundedCornerShape(16.dp), shadowElevation = 8.dp,
            modifier = Modifier.padding(24.dp).testTag("welcome_busy"),
        ) {
            Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                CircularProgressIndicator(Modifier.size(36.dp), color = Neon.Cyan)
                Text(tr("Ouverture du morceau…"), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** The choice screen itself: the guided song first and biggest, then the demo, then the empty project. */
@Composable
fun WelcomeScreen(actions: WelcomeActions, simple: Boolean = true) {
    // Steps to read: centred at a comfortable width on a tablet. Audit ultra round 1, n° 41 (seat D b, a tablet lying
    // down): a narrow column with « Pad Live » under the fold and the sides empty; there the choices go two by two.
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    val wide = maxWidth >= com.pocketstudio.ui.EXPANDED_FROM && maxWidth > maxHeight
    com.pocketstudio.ui.ReadingWidth(maxWidth = if (wide) 1040.dp else 600.dp) {
        // Rule 17 (hands-on audit G9; Benjamin, 2026-11-06): the cards below the fold are said (a fade, « ↓ 4 autres »).
        val hint = com.pocketstudio.ui.rememberScrollHint()
        com.pocketstudio.ui.ScrollHintBox(hint, Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(hint.scroll).padding(horizontal = 20.dp, vertical = 28.dp).testTag("welcome"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // The language on top (the phone's is already chosen), one touch away.
            com.pocketstudio.app.settings.LanguagePicker(Modifier.align(Alignment.End))
            // Who we are: the mark, the name, one line.
            Row(Modifier.fillMaxWidth().testTag("welcome_brand"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // The pads take half of the mark's box: the box overflows a smaller slot.
                Box(Modifier.size(60.dp), contentAlignment = Alignment.Center) { BenStudioMark(120.dp, Modifier.requiredSize(120.dp)) }
                Column(Modifier.weight(1f)) {
                    BenStudioWordmark(sizeSp = 28)
                    Text(tr("Crée ta musique sur ton téléphone ou ta tablette."), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
                }
            }
            // Tour 11, A4-L9: two lines at most up to 130 % (three in Dutch): the words shrink a little, never cut; past
            // that, room for four lines (whole words before small ones).
            val bigText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
            com.pocketstudio.ui.WholeWordsText(tr("Bienvenue ! Fais ta musique sur ton appareil. Par quoi on commence ?"), style = MaterialTheme.typography.bodyLarge,
                maxLines = if (bigText) 4 else 2, modifier = Modifier.fillMaxWidth().testTag("welcome_title"))
            val choices = listOf<@Composable () -> Unit>(
            { Choice(
                Icons.Filled.AutoAwesome, tr("Fais-moi un morceau"),
                tr("L'appli compose, tu écoutes et tu changes."),
                Neon.Cyan, primary = true, onClick = actions.guided, tag = "welcome_guided",
            ) },
            { Choice(
                Icons.Filled.School, tr("J'apprends"),
                tr("Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie."),
                Neon.Acid, onClick = actions.learn, tag = "welcome_learn",
            ) },
            { Choice(
                Icons.Filled.Headphones, tr("Écouter une démo"),
                tr("Un morceau déjà prêt, pour découvrir ce qu'on peut faire."),
                Neon.Cyan, onClick = actions.demo, tag = "welcome_demo",  // Tour 11, mo3: orange, no blue (DESIGN rule 15)
            ) },
            { Choice(
                Icons.Filled.Add, tr("Partir de zéro"),
                tr("Aucune note : une batterie et un synthé attendent les tiennes."),
                Neon.TextSecondary, onClick = actions.empty, tag = "welcome_empty",
            ) },
            // Remix testers (Sarah installed the app for this and found it nowhere): one way in, under the others.
            { Choice(
                Icons.Filled.RecordVoiceOver, tr("Extraire la voix d'une chanson"),
                tr("Choisis une chanson de l'appareil : l'appli la sépare en batterie, basse, voix et le reste."),
                Neon.Cyan, onClick = actions.remix, tag = "welcome_remix",
            ) },
            // Lot B3 (persona Léo, 8): Pad Live was only on « Que veux-tu faire ? », never on the first launch.
            { PadLiveCard(actions.padLive) },
            // Audit ultra round 2, n° 21 (seat B b, a guitarist: « aucune carte ne parle d'enregistrer »).
            { Choice(
                Icons.Filled.Mic, tr("Enregistrer ma voix ou ma guitare"),
                // Lot F24, DIALOG-109 (« incompris »: a verse seemed to need the song built first).
                tr("Le micro enregistre par-dessus ta musique, pile en rythme.") + " " +
                    tr("Un couplet entier d'un coup, sans construire le morceau avant."),
                Neon.Cyan, onClick = actions.voice, tag = "welcome_voice",
            ) },
            // Audit ultra round 2, zone 1, n° 3: the challenges as a picture (a child who cannot read looks for a star).
            { ChallengeCard(actions.challenges) },
            )
            val counted = choices.map { card -> @Composable { Box(Modifier.scrollHintItem(hint)) { card() } } }
            if (wide) com.pocketstudio.ui.AdaptiveColumns(counted, minCellWidth = 380.dp, maxColumns = 2, spacing = 16.dp)
            else counted.forEach { it() }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onClick = actions.later, modifier = Modifier.heightIn(min = 48.dp).testTag("welcome_later")) {
                    Text(tr("Plus tard : voir le rythme de départ"), color = Neon.TextSecondary)
                }
            }
            Text(if (simple) tr("Dans l'appli, la visite rapide reste dans ⋮ › Aide.") else tr("Dans l'appli, la visite rapide reste dans Plus › Aide."), style = MaterialTheme.typography.bodySmall,
                color = Neon.TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        }
    }
    }
}

/** A big choice: a round icon, a title and one line; [primary] filled with its colour. */
@Composable
private fun Choice(icon: ImageVector, title: String, line: String, color: Color, primary: Boolean = false, onClick: () -> Unit, tag: String) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (primary) 104.dp else 84.dp)
            .showcasePanel(shape, accent = color.takeIf { primary }, edge = if (primary) 2.dp else 1.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IconMedallion(icon, color, 52.dp, 28.dp, filled = primary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (primary) color else Neon.TextPrimary)
            Text(line, style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
        }
    }
}
