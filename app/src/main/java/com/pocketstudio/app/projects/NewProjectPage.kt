package com.pocketstudio.app.projects

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.app.ui.showcasePanel
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.scrollHintItem
import kotlin.math.roundToInt

/**
 * « Nouveau projet »: three big choices, one sentence each (Benjamin, 2026-10-27): « J'apprends »
 * (the tutorial, Facile or Pro, then the style), « Fais-moi un morceau » (the assistant, then the
 * Guide), « Je pars de zéro » (an empty project), and (hands-on audit G11) « Un style en une touche »: five styles, a
 * touch on one makes its song. Everything else (every style, the starting beat, the demos, the Remix, an import) waits
 * folded under « Autres façons de commencer » (open while a song is being prepared, its summary says what it holds).
 *
 * Owner (2026-10-29): no new project without « Simple ou Pro ? ». Each way to start goes through
 * [com.pocketstudio.app.ui.ModeStep] first (Retour comes back here); for « J'apprends » the mode
 * is also the tutorial's level (Simple: Facile), asked once. A demo's ▶ only plays it; touching the
 * demo itself opens it as a song (lot F25, DIALOG-33), through the same step.
 * Benjamin's answer 3A (tour 5, chantier 5): only until a mode was chosen once; then a new song
 * takes the last choice (« J'apprends » still asks, for its level).
 */
@Composable
internal fun NewProjectPage(
    starters: List<ProjectStarter>, quick: QuickUi, actions: ProjectsActions, close: () -> Unit,
    /** Before a starter or the assistant: the page closes (back on the list), or stays under it when it is the whole screen. */
    leave: () -> Unit = close,
) {
    // T17-98: a page opened from the home starts afresh, unscrolled: its kept state came back after a song made from it.
    // A turn of the screen is not an opening ([DemoShortcut.opening] is null then): the page stays as it was.
    val opened = androidx.compose.runtime.remember { DemoShortcut.opening() }
    var visit by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }
    androidx.compose.runtime.remember { if (opened != null) visit++; visit }
    androidx.compose.runtime.key(visit) { NewProjectVisit(opened == true, starters, quick, actions, close, leave) }
}

/** One opening of [NewProjectPage]; [onDemos]: asked by « Écouter une démo ». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewProjectVisit(
    onDemos: Boolean, starters: List<ProjectStarter>, quick: QuickUi, actions: ProjectsActions, close: () -> Unit, leave: () -> Unit,
) {
    // While a song is being prepared, every other choice waits.
    val busy = quick.creating != null
    // Leaving the page ends a demo still playing.
    DisposableEffect(Unit) { onDispose { actions.stopDemo() } }
    // Tour 11, T5-DEMO-VIDE: with no project the page is the whole screen and stays after « Retour »: the demo stops anyway.
    val closing = { actions.stopDemo(); close() }
    androidx.activity.compose.BackHandler(enabled = !busy) { closing() }
    val context = androidx.compose.ui.platform.LocalContext.current
    // The way to start touched, waiting for « Simple ou Pro ? » (kept through a rotation): see [startOf].
    var pending by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var learning by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    // Lot F25, DIALOG-31: a way to start touched leaves the list (« Simple ou Pro ? », the tutorial's choice, the song
    // itself): a demo being listened to stops there, not only when the page closes.
    androidx.compose.runtime.LaunchedEffect(pending != null) { if (pending != null) actions.stopDemo() }
    // Before the steps below: « Autres façons de commencer » stays open on the way back from them.
    // Lot F07, SEA-28: the home's « Écouter une démo » opens the page on its demos.
    // T17-98: and those demos come first on the page, in view without a scroll.
    val demosFirst = androidx.compose.runtime.saveable.rememberSaveable { onDemos }
    var others by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(demosFirst) }
    // CS-G2: the style of the empty project (null: none, as before).
    var emptyStyle by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    // Lot TUTO-ECRANS, P-g12: the new song's name, the next free one written in already (see [NameField]).
    // Saved with the name: after a restart (language changed), the untouched default is still recognised as such.
    var defaultName by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(com.pocketstudio.model.DefaultNames.shown(NewProjectName.suggested)) }
    var name by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(defaultName) }
    // V1-083: the page may open before the songs are read (« Mon projet 1 » until then, the song before's own name): the
    // name written in follows the list for the time it can take to be read; a name typed stays.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        repeat(LIST_READ_MS / NAME_LOOK_MS) {
            val free = com.pocketstudio.model.DefaultNames.shown(NewProjectName.suggested)
            if (name == defaultName) name = free
            defaultName = free
            kotlinx.coroutines.delay(NAME_LOOK_MS.toLong())
        }
    }
    if (learning) {
        // Retour: back on « Simple ou Pro ? », one step at a time.
        androidx.activity.compose.BackHandler { learning = false }
        val simple = com.pocketstudio.app.settings.observedSettings().simpleMode
        com.pocketstudio.app.tuto.TutoChooser(
            start = { style, level -> learning = false; pending = null; NewProjectName.ask(typedName(name, defaultName)); leave(); actions.learn(style, level) },
            close = { learning = false },
            simple = simple,
            fixedLevel = if (simple) com.pocketstudio.model.tuto.TutoLevel.Facile else com.pocketstudio.model.tuto.TutoLevel.Pro,
        )
        return
    }
    // The step lies over the page, which stays as it was under it (its families open or folded).
    val asking = pending
    Box(Modifier.fillMaxSize().pageTouchesStayOnThePage(covered = asking != null)) {
    Column(Modifier.fillMaxSize().then(if (asking != null) Modifier.clearAndSetSemantics {} else Modifier).padding(horizontal = 12.dp, vertical = 8.dp).testTag("new_project"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = closing, enabled = !busy, modifier = Modifier.testTag("new_project_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"))
            }
            Text(tr("Nouveau morceau"), style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }
        // Rule 17 (hands-on audit G9): the page says when more waits below (a fade, « ↓ 2 autres »).
        val hint = com.pocketstudio.ui.rememberScrollHint()
        // V1-048: « Autres façons de commencer » opened by a touch comes up to the top, its choices in view (they opened
        // under the screen).
        var unfolded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
        var foldTop by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
        val still = com.pocketstudio.ui.LocalReducedMotion.current
        val above = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.toPx() }
        androidx.compose.runtime.LaunchedEffect(unfolded) {
            if (unfolded == 0) return@LaunchedEffect
            // Once the choices are measured: the page could not scroll that far before.
            repeat(2) { androidx.compose.runtime.withFrameNanos { } }
            val to = (foldTop - above).toInt().coerceIn(0, hint.scroll.maxValue)
            if (still) hint.scroll.scrollTo(to) else hint.scroll.animateScrollTo(to)
        }
        com.pocketstudio.ui.ScrollHintBox(hint, Modifier.weight(1f)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(hint.scroll).testTag("new_project_list"),
            // T12-16: tight enough for « J'apprends » to be whole in view on a short phone (360 x 640 dp) in Korean.
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (demosFirst) Column(Modifier.scrollHintItem(hint), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Demos(starters, quick, actions, busy) { pending = it }
            }
            // Hands-on audit G11: the home screen's promise « Un style en une touche » kept here, one touch on a style.
            // Lot ACCUEIL-1, SEA-77: first on the page, so a large font keeps them in view as it opens (they were under
            // « J'apprends » and « Fais-moi un morceau », below the fold).
            OneTouchStyles(quick, busy, Modifier.scrollHintItem(hint)) { pending = START_QUICK + it }
            // Paquet 9 red (Tour7Guide2LookTest#pro130): « Fais-moi un morceau » right under the styles, so a large font
            // keeps it in view too (the styles first had pushed it below the fold).
            BigChoice(Icons.Filled.Bolt, tr("Fais-moi un morceau"), tr("Choisis un style : l'appli fait le morceau, le Guide t'aide à le finir."),
                Neon.Cyan, !busy, "starter_wizard", Modifier.scrollHintItem(hint)) { pending = START_WIZARD }
            NameField(name, name == defaultName, !busy, Modifier.scrollHintItem(hint)) { name = it }
            BigChoice(Icons.Filled.School, tr("J'apprends"), tr("Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie."),
                Neon.Acid, !busy, "start_learn", Modifier.scrollHintItem(hint)) { pending = START_LEARN }
            // Lot UI-RESTES, CS-G2 (tour 13: « Partir de zéro » made a project without a style, its level target and
            // tempo left to chance): a style chosen before the touch, « Sans style » as before by default.
            // V2-015: above the button, which makes the song at once: under it, the style was read after the touch.
            if (actions.createEmpty != null) EmptyStyle(emptyStyle, !busy, Modifier.scrollHintItem(hint)) { emptyStyle = it }
            BigChoice(Icons.Filled.Edit, tr("Je pars de zéro"), tr("Aucune note : une batterie et un synthé attendent les tiennes."),
                Neon.TextSecondary, !busy, "start_empty", Modifier.scrollHintItem(hint)) {
                if (actions.createEmpty != null) pending = START_EMPTY + emptyStyle.orEmpty()
                else starters.indexOfFirst { it.group == StarterGroup.Empty }.takeIf { it >= 0 }?.let { pending = START_STARTER + it }
            }
            val open = others || busy || quick.error != null
            // Rule 13: a fold says what it hides.
            com.pocketstudio.ui.Disclosure(
                tr("Autres façons de commencer"),
                listOfNotNull(
                    com.pocketstudio.ui.Hidden(tr("Tous les styles")),
                    com.pocketstudio.ui.Hidden(tr("Rythme de départ")),
                    com.pocketstudio.ui.Hidden(tr("Démos")).takeIf { !demosFirst },
                    actions.remix?.let { com.pocketstudio.ui.Hidden(tr("Remix")) },
                    com.pocketstudio.ui.Hidden(tr("Importer un morceau")),
                ),
                open = open,
                onToggle = {
                    if (!busy) {
                        others = !others
                        unfolded = if (others) unfolded + 1 else 0
                    }
                },
                modifier = Modifier.scrollHintItem(hint).onGloballyPositioned { foldTop = it.positionInParent().y }.testTag("start_others"),
            )
            if (open) OtherStarts(starters, quick, actions, busy, !demosFirst, leave) { pending = it }
        }
        }
    }
    if (asking != null) {
        val choose: (Boolean) -> Unit = { simple ->
            com.pocketstudio.app.settings.ProjectModes.choose(context, simple)
            if (asking == START_LEARN) learning = true
            else {
                pending = null
                // LOT-TUTO-ECRANS-3: a name typed here names every way's song (the wizard's after its steps); « Mon style »
                // names its style in its own step. Left as written in, the song keeps its own (a style's, a beat's).
                val typed = typedName(name, defaultName)?.takeIf { !asking.startsWith(START_CUSTOM) }
                if (asking == START_WIZARD) NewProjectName.ask(typed, NewProjectName.WIZARD_KEEP_MS) else NewProjectName.ask(typed)
                startOf(asking, starters, actions, leave)
            }
        }
        // Benjamin's answer 3A (tour 5, chantier 5): a mode already chosen on this phone, the song takes it without
        // asking (the assistant says it, with « Changer »). « J'apprends » still asks: the mode is the tutorial's level.
        val known = androidx.compose.runtime.remember(asking) { if (asking == START_LEARN) null else com.pocketstudio.app.settings.ProjectModes.last(context) }
        if (known != null) {
            androidx.compose.runtime.LaunchedEffect(asking) { choose(known) }
        } else {
            androidx.activity.compose.BackHandler { pending = null }
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                com.pocketstudio.app.ui.ModeStep(choose = choose, back = { pending = null }, tuto = asking == START_LEARN)
            }
        }
    }
    }
}

/** V1-060: how long, and how near, a second touch counts as the first one's double; later there, it is a choice. */
private const val SAME_TOUCH_MS = 500L
private val SAME_TOUCH_SLOP = 24.dp

/**
 * V1-060: « Simple ou Pro ? » lies over the page the moment a way to start is touched: the second touch of a double
 * touch, and a finger put down on the page before, choose nothing there. Any other touch goes through at once.
 */
@Composable
private fun Modifier.pageTouchesStayOnThePage(covered: Boolean): Modifier {
    val over by androidx.compose.runtime.rememberUpdatedState(covered)
    return pointerInput(Unit) {
        val slop = SAME_TOUCH_SLOP.toPx()
        // As Android counts a double touch: never quicker than a finger can.
        val double = viewConfiguration.doubleTapMinTimeMillis..SAME_TOUCH_MS
        val ofThePage = mutableSetOf<PointerId>()
        var last: PointerInputChange? = null  // the last finger put down on the page
        awaitPointerEventScope {
            while (true) {
                for (c in awaitPointerEvent(PointerEventPass.Initial).changes) {
                    if (c.changedToDownIgnoreConsumed()) {
                        val before = last
                        if (!over) {
                            ofThePage += c.id
                            last = c
                        } else if (before != null && c.uptimeMillis - before.uptimeMillis in double && (c.position - before.position).getDistance() <= slop) {
                            ofThePage += c.id
                            last = null  // once: a third touch is meant
                        }
                    }
                    if (over && c.id in ofThePage) c.consume()
                    if (!c.pressed) ofThePage -= c.id
                }
            }
        }
    }
}

/**
 * Lot F07, SEA-28: the home's « Écouter une démo » asks the next « Nouveau morceau » page to open on its demos
 * (« Autres façons de commencer » unfolded): once, taken by the page. The home's « Nouveau morceau » says [plain].
 */
internal object DemoShortcut {
    private val next = java.util.concurrent.atomic.AtomicReference<Boolean?>(null)
    fun ask() = next.set(true)
    fun plain() = next.set(false)

    /** How the home opened the page: on its demos (true), plainly (false); null: not from the home, or taken already. */
    fun opening(): Boolean? = next.getAndSet(null)
    fun take(): Boolean = opening() == true
}

private const val START_LEARN = "learn"
private const val START_WIZARD = "wizard"
private const val START_STARTER = "starter:"
private const val START_QUICK = "quick:"
private const val START_CUSTOM = "custom:"
private const val START_EMPTY = "empty:"
private const val START_REMIX = "remix"

/** V1-086: a new song asked for the Remix; AppRoot makes it and opens its Remix. */
internal object NewRemix { var asked by mutableStateOf(false) }

/** V1-083: how long the name written in follows the list of songs being read (its clean-up waits up to 2 x 10 s), and how often. */
private const val LIST_READ_MS = 30_000
private const val NAME_LOOK_MS = 250

/** P-g12: the name typed in « Nom du morceau », null when left as written in (the catalog's own free name then). */
private fun typedName(name: String, defaultName: String) = name.trim().takeIf { it != defaultName }

/**
 * Lot TUTO-ECRANS, P-g12 (every new song was « Mon projet 3 », renamed afterwards in « Mes projets »): « Nom du
 * morceau » at the top of the page, the next free name written in already; the song made by « Je pars de zéro », a
 * starting beat or a style in one touch takes it. No step more: one touch still makes the song.
 */
@Composable
private fun NameField(name: String, untouched: Boolean, enabled: Boolean, modifier: Modifier, change: (String) -> Unit) {
    // A row that opens a small window, as « Renommer » in « Mes projets »: no text field inside the scrolling list (its
    // focus scrolls the list by an animation, and a stray touch would bring up the keyboard).
    var editing by androidx.compose.runtime.remember { mutableStateOf(false) }
    // T17-47: what is typed outlives the window closed by « Retour » or a touch beside it; « Annuler » drops it.
    var draft by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    // T17-85: a style's song takes its style's name, only the others take the name written in.
    val line = if (untouched) tr("Nom du morceau : celui du style, ou « %s »", name) else tr("Nom du morceau : %s", name)
    TextButton(onClick = { editing = true }, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("new_project_name")) {
        Text(line + "  ✎", style = MaterialTheme.typography.bodyLarge, color = Neon.TextPrimary,
            modifier = Modifier.fillMaxWidth())
    }
    if (editing) {
        val typed = draft ?: name
        com.pocketstudio.ui.ScaledAlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(tr("Nom du morceau")) },
            text = {
                com.pocketstudio.app.ui.NameField(typed, { draft = it }, com.pocketstudio.model.ProjectCatalog.MAX_NAME, tr("Nom du morceau"),
                    modifier = Modifier.testTag("new_project_name_field"), autoFocus = true)
            },
            confirmButton = {
                TextButton(onClick = { change(typed.trim()); draft = null; editing = false }, enabled = typed.isNotBlank(),
                    modifier = Modifier.testTag("new_project_name_ok")) { Text(tr("OK")) }
            },
            dismissButton = { TextButton(onClick = { draft = null; editing = false }) { Text(tr("Annuler")) } },
        )
    }
}

/** Runs the way to start [key] stands for, once its mode is chosen. */
private fun startOf(key: String, starters: List<ProjectStarter>, actions: ProjectsActions, leave: () -> Unit) {
    when {
        key == START_WIZARD -> { leave(); actions.wizard() }
        key == START_REMIX -> { leave(); NewRemix.asked = true }
        key.startsWith(START_STARTER) -> key.removePrefix(START_STARTER).toIntOrNull()?.takeIf { it in starters.indices }?.let { leave(); actions.create(it) }
        key.startsWith(START_QUICK) -> actions.quickStyle(key.removePrefix(START_QUICK))
        key.startsWith(START_CUSTOM) -> actions.customStyle(key.removePrefix(START_CUSTOM))
        key.startsWith(START_EMPTY) -> actions.createEmpty?.let { leave(); it(key.removePrefix(START_EMPTY).ifEmpty { null }) }
    }
}

/**
 * CS-G2: « Style : Sans style ▾ » above « Je pars de zéro » (V2-015), a menu of the assistant's styles: the empty project takes
 * its tempo and its level target ([com.pocketstudio.model.Project.style]).
 */
@Composable
internal fun EmptyStyle(style: String?, enabled: Boolean, modifier: Modifier, pick: (String?) -> Unit) {
    var open by androidx.compose.runtime.remember { mutableStateOf(false) }
    val name = style?.let(com.pocketstudio.model.StarterWizard::style)?.let { s -> tr(s.name) } ?: tr("Sans style")
    Box(modifier.fillMaxWidth().padding(start = 12.dp)) {
        TextButton(onClick = { open = true }, enabled = enabled, modifier = Modifier.heightIn(min = 48.dp).testTag("start_empty_style")) {
            Text(tr("Style du morceau vide : %s ▾", name), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
        }
        com.pocketstudio.ui.ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(tr("Sans style")) }, onClick = { open = false; pick(null) }, modifier = Modifier.testTag("start_empty_style_none"),
            )
            com.pocketstudio.model.StarterWizard.STYLES.forEach { s ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(tr(s.name)) }, onClick = { open = false; pick(s.id) }, modifier = Modifier.testTag("start_empty_style_${s.id}"),
                )
            }
        }
    }
}

/** A big choice of the page: a round icon, a title and one sentence. */
@Composable
private fun BigChoice(icon: ImageVector, title: String, line: String, accent: androidx.compose.ui.graphics.Color, enabled: Boolean, tag: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier.fillMaxWidth().heightIn(min = 96.dp)
            .showcasePanel(shape, accent = accent.copy(alpha = 0.8f), edge = 1.5.dp, wash = 0.17f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        com.pocketstudio.app.ui.IconMedallion(icon, accent, 52.dp, 30.dp, filled = true)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
            Text(line, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary.copy(alpha = 0.8f))
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = accent)
    }
}

/** The six styles of [OneTouchStyles], one per family a beginner knows by name. */
// Tour 12, CS-G2: Dubstep among them (it was six touches away, under « Autres façons de commencer » › Bass music).
internal val ONE_TOUCH_STYLES = listOf("techno", "house", "trap", "pop", "lofi", "dubstep")

/**
 * Hands-on audit G11 (« Un style en une touche » promised on the home screen took 5 touches): a card of its own, the
 * three others' look, with five styles under its words. One touch on a style makes its whole song (the assistant's
 * advised choices), which opens on « Mon morceau » and plays; « Simple ou Pro ? » comes first only until a mode was
 * chosen once on this phone (Benjamin's answer 3A). Every other style is under « Autres façons de commencer ».
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OneTouchStyles(quick: QuickUi, busy: Boolean, modifier: Modifier, pick: (String) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    // Tour 11, mo3 (T12): the accent orange, no violet (DESIGN rule 15).
    val accent = Neon.Cyan
    Column(
        modifier.fillMaxWidth()
            .showcasePanel(shape, accent = accent.copy(alpha = 0.8f), edge = 1.5.dp, wash = 0.17f)
            .padding(16.dp).testTag("one_touch_styles"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            com.pocketstudio.app.ui.IconMedallion(Icons.Filled.MusicNote, accent, 52.dp, 30.dp, filled = true)
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(tr("Un style en une touche"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
                Text(tr("Touche un style : un morceau complet, prêt à écouter."), style = MaterialTheme.typography.bodyMedium,
                    color = Neon.TextPrimary.copy(alpha = 0.8f))
            }
        }
        androidx.compose.foundation.layout.FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ONE_TOUCH_STYLES.mapNotNull { id -> StarterWizard.STYLES.find { it.id == id } }.forEach { s ->
                OneTouchChip(s, preparing = quick.creating == s.id, enabled = !busy) { pick(s.id) }
            }
        }
    }
}


/** One style of [OneTouchStyles]: its name in a pill of its family's colour; a wheel in it while its song is prepared. */
@Composable
private fun OneTouchChip(s: StarterWizard.Style, preparing: Boolean, enabled: Boolean, onClick: () -> Unit) {
    // Tour 11, mo3 (T12): every style in the accent orange (the families' colours were blue, violet and yellow).
    val color = Neon.Cyan
    val pill = RoundedCornerShape(50)
    Row(
        Modifier.heightIn(min = 48.dp).clip(pill).background(color.copy(alpha = if (preparing) 0.32f else 0.16f))
            .border(1.5.dp, color.copy(alpha = if (enabled || preparing) 0.9f else 0.35f), pill)
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Créer le morceau"), onClick = onClick)
            .padding(horizontal = 16.dp).testTag("one_touch_${s.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (preparing) {
            CircularProgressIndicator(
                Modifier.padding(end = 8.dp).size(16.dp).semantics { contentDescription = tr("Préparation du morceau…") },
                strokeWidth = 2.dp, color = Neon.TextPrimary,
            )
        }
        Text(tr(s.name), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
            color = if (enabled || preparing) Neon.TextPrimary else Neon.TextSecondary)
    }
}

/** The demos under their heading, in the order of Demos.ALL: their position in the group is their index there. */
@Composable
private fun Demos(starters: List<ProjectStarter>, quick: QuickUi, actions: ProjectsActions, busy: Boolean, ask: (String) -> Unit) {
    val demos = starters.withIndex().filter { it.value.group == StarterGroup.Demo }
    if (demos.isEmpty()) return
    SectionLabel(StarterGroup.Demo.title, Modifier.padding(top = 12.dp))
    demos.forEachIndexed { demo, (i, s) -> DemoRow(s, demo, quick, actions, !busy) { ask(START_STARTER + i) } }
}

/**
 * « Autres façons de commencer »: the assistant's styles (the same list, families and order;
 * every family folded at first) made whole in one touch or opened step by step, the starting
 * beat, the demos (a play button each), the Remix and an import.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OtherStarts(starters: List<ProjectStarter>, quick: QuickUi, actions: ProjectsActions, busy: Boolean, demos: Boolean, leave: () -> Unit, ask: (String) -> Unit) {
    SectionLabel(StarterGroup.Style.title, Modifier.padding(top = 4.dp))
    Text(
        // Lot 2: the real lengths (a Techno lasts 5 to 6 minutes), each style says its own.
        com.pocketstudio.app.library.StyleLengths.range().let { (from, to) -> tr("Une touche, un morceau complet de %1\$d à %2\$d minutes selon le style, prêt à écouter.", from, to) },
        style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
    )
    quick.error?.let {
        Text(it, color = Neon.Amber, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().clickable(onClick = actions.dismissQuickError).testTag("quick_error"))
    }
    // The assistant's families, all folded at first (but the one of a song being prepared): one touch on a style makes its song.
    com.pocketstudio.app.library.StyleFamilies("quick", style = { QuickStyleCard(it, quick, ask) },
        open = setOfNotNull(StarterWizard.STYLES.find { it.id == quick.creating }?.family),
        calm = com.pocketstudio.app.settings.observedSettings().simpleMode)
    // The other starters under their headings (the starting beat closes the styles' group; the empty project is above).
    StarterGroup.entries.filter { it != StarterGroup.Empty }.forEach { group ->
        if (group == StarterGroup.Demo) {
            if (demos) Demos(starters, quick, actions, busy, ask)
            return@forEach
        }
        val inGroup = starters.withIndex().filter { it.value.group == group }
        if (inGroup.isEmpty()) return@forEach
        if (group != StarterGroup.Style) SectionLabel(group.title, Modifier.padding(top = 12.dp))
        inGroup.forEach { (i, s) -> StarterRow(s, Icons.Filled.GraphicEq, !busy) { ask(START_STARTER + i) } }
    }
    if (actions.remix != null) {
        StarterRow(tr("Extraire la voix d'une chanson"), tr("L'appli sépare une chanson en batterie, basse, voix et le reste : rejoue-la à ta façon."), "remix",
            // V1-086 (docs/decisions/p-26.md): a song of its own, as every way of this page; the open one is kept.
            Icons.Filled.Album, !busy) { ask(START_REMIX) }
    }
    StarterRow(tr("Importer un morceau (.zip)"), tr("Un morceau envoyé depuis un autre téléphone."), "import", Icons.Filled.FolderOpen, !busy) { actions.importZip() }
}

/** A simple starter (the starting beat, the empty project): an icon, its name, a line, a chevron. */
@Composable
private fun StarterRow(s: ProjectStarter, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) =
    StarterRow(tr(s.title), tr(s.description), s.tag, icon, enabled, onClick)

@Composable
private fun StarterRow(title: String, description: String, tag: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Neon.SurfaceHigh),
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).testTag("starter_$tag"),
    ) {
        Row(Modifier.padding(12.dp).heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Neon.Cyan.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                // Tour 11, A4-L5b: the whole line, whatever the text size (was cut on « … » at 200 %).
                Text(description, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Neon.TextSecondary)
        }
    }
}

/**
 * A demo: a play button on its left that only plays it (no project is created or opened), its
 * name and a line. ▶ plays, ■ stops, a wheel while it is prepared; green is for what plays.
 * Lot F25, DIALOG-33: the rest of the card opens the demo as a song ([open]), its chevron says so.
 */
@Composable
private fun DemoRow(s: ProjectStarter, index: Int, quick: QuickUi, actions: ProjectsActions, enabled: Boolean, open: () -> Unit) {
    val playing = quick.demoPlaying == index
    val preparing = quick.demoPreparing == index
    val ink = if (playing) Neon.Acid else Neon.Cyan
    Card(
        colors = CardDefaults.cardColors(containerColor = Neon.SurfaceHigh),
        border = if (playing) BorderStroke(1.5.dp, Neon.Acid) else null,
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = open).testTag("starter_${s.tag}"),
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { actions.previewDemo(index) },
                modifier = Modifier.size(52.dp).clip(CircleShape).background(ink.copy(alpha = if (playing) 0.28f else 0.16f)).testTag("demo_play_$index"),
            ) {
                when {
                    preparing -> CircularProgressIndicator(
                        Modifier.size(22.dp).semantics { contentDescription = tr("Préparation de l'écoute") }, strokeWidth = 2.dp, color = ink,
                    )
                    playing -> Icon(Icons.Filled.Stop, contentDescription = tr("Arrêter l'écoute"), tint = ink)
                    else -> Icon(Icons.Filled.PlayArrow, contentDescription = tr("Écouter"), tint = ink, modifier = Modifier.size(30.dp))
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
                Text(tr(s.title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(tr(s.description), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.padding(end = 4.dp))
        }
    }
}

/**
 * One style: a touch makes its whole song with the advised choices; « Régler avant de créer » opens the
 * assistant on it. The family's colour runs down its left edge. While its song is prepared, a
 * wheel says so in place of its description.
 */
@Composable
private fun QuickStyleCard(s: StarterWizard.Style, quick: QuickUi, ask: (String) -> Unit) {
    val preparing = quick.creating == s.id
    val busy = quick.creating != null
    // Tour 11, mo3 (T12): every style in the accent orange (the families' colours were blue, violet and yellow).
    val color = Neon.Cyan
    Card(
        colors = CardDefaults.cardColors(containerColor = Neon.SurfaceHigh),
        border = if (preparing) BorderStroke(1.5.dp, Neon.Cyan) else null,
        modifier = Modifier.fillMaxWidth().clickable(enabled = !busy) { ask(START_QUICK + s.id) }.testTag("quick_style_${s.id}"),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(color))
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 2.dp)) {
                Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(s.name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (preparing) Neon.Cyan else Neon.TextPrimary,
                        modifier = Modifier.weight(1f))
                    Text("${s.bpm.roundToInt()} BPM · ${com.pocketstudio.app.library.StyleLengths.label(s)}", style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1,
                        modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 2.dp))
                }
                if (preparing) {
                    Row(Modifier.padding(vertical = 4.dp).testTag("quick_preparing"), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Neon.Cyan)
                        Text("  " + tr("Préparation du morceau…"), style = MaterialTheme.typography.bodyMedium, color = Neon.Cyan)
                    }
                } else {
                    Text(tr(s.description), style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary.copy(alpha = 0.72f),
                        modifier = Modifier.padding(end = 8.dp))
                }
                // The touch on the card makes the song; the assistant is the second, quieter way.
                // Two lines, not one row: neither is ever cut, whatever the language or the text size.
                Column(Modifier.fillMaxWidth()) {
                  Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    val ink = if (busy) Neon.TextSecondary.copy(alpha = 0.5f) else Neon.Cyan
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ink, modifier = Modifier.size(16.dp))
                    Text(" " + tr("Créer le morceau"), style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1,
                        modifier = Modifier.testTag("quick_create_text_${s.id}"))
                  }
                    TextButton(onClick = { ask(START_CUSTOM + s.id) }, enabled = !busy, modifier = Modifier.testTag("quick_custom_${s.id}")) {
                        val quiet = if (busy) Neon.TextSecondary.copy(alpha = 0.5f) else Neon.TextPrimary.copy(alpha = 0.8f)
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp), tint = quiet)
                        // What it does that a touch on the card does not: the sounds and parts are set first (« Fais-moi un morceau » opens on this style).
                        Text(tr("Régler avant de créer"), color = quiet, maxLines = 1, modifier = Modifier.padding(start = 4.dp).testTag("quick_custom_text_${s.id}"))
                    }
                }
            }
        }
    }
}
