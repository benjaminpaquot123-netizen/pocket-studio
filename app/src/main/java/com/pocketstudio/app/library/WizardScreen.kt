package com.pocketstudio.app.library

import com.pocketstudio.ui.named
import com.pocketstudio.ui.pressScale
import com.pocketstudio.model.i18n.inSentence
import androidx.compose.foundation.layout.heightIn
import com.pocketstudio.ui.ScaledAlertDialog

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.focus.focusRequester
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import com.pocketstudio.ui.TileGrid
import com.pocketstudio.ui.SoundTile
import com.pocketstudio.ui.FamilyChip
import com.pocketstudio.ui.FoldSection
import com.pocketstudio.app.sounds.SoundLooks
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.rhythm.DrumKitInfo
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StarterWizard.Role
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

class WizardActions(
    val close: () -> Unit = {},
    val chooseStyle: (String) -> Unit = {},
    /**
     * Audit ultra round 2 (n° 12, seats B a and A c: ten steps, about sixteen screens before a sound): the style's song made
     * at once with the advised choices, and it plays as soon as it opens (null: not offered).
     */
    val playNow: ((String) -> Unit)? = null,
    val next: () -> Unit = {},
    val back: () -> Unit = {},
    val setEnabled: (Role, Boolean) -> Unit = { _, _ -> },
    val setCategory: (Role, String) -> Unit = { _, _ -> },
    val choose: (Role, SoundOption) -> Unit = { _, _ -> },
    val setMood: (StarterWizard.Mood?) -> Unit = {},
    /** n° 33: the short version (true) or the whole song. */
    val setShort: (Boolean) -> Unit = {},
    /** CS-G1: the middle length (about 3 minutes), offered where the whole song lasts 5 to 6. */
    val setMedium: () -> Unit = {},
    val setPartEnabled: (StarterWizard.Part, Boolean) -> Unit = { _, _ -> },
    val setAcidEnabled: (Boolean) -> Unit = {},
    /** The 303's step editor: a touch (next note), a long touch (accent, slide). */
    val acidTap: (Int) -> Unit = {},
    val acidHold: (Int) -> Unit = {},
    val generateAcid: () -> Unit = {},
    val setAcidDensity: (Float) -> Unit = {},
    val setAcidBars: (Int) -> Unit = {},
    val acidFromStyle: () -> Unit = {},
    val chooseAcidSound: (String) -> Unit = {},
    val setAcidKnob: (Int, Float) -> Unit = { _, _ -> },
    val choosePartSound: (StarterWizard.Part, StarterWizard.PartSound) -> Unit = { _, _ -> },
    /** « Motifs de basse »: the bass's grid (null: the style's own line). */
    val chooseBassGrid: (String?) -> Unit = {},
    val preview: (SoundRef) -> Unit = {},
    val download: (String) -> Unit = {},
    val cancelDownload: (String) -> Unit = {},
    val deletePack: (String) -> Unit = {},
    val create: () -> Unit = {},
    /**
     * Tour 5, chantier 5 (Benjamin's answer 3A): « Simple ou Pro ? » is not asked again for a new song, it takes the last
     * choice; the assistant says it ([mode]: true Simple) with « Changer » ([changeMode]). Null: not shown.
     */
    val mode: Boolean? = null,
    val changeMode: (() -> Unit)? = null,
)

/**
 * The beginner's assistant for a new song: the style, then one step per line of the beat (what
 * it does, which sound from the library), then a summary that creates the song.
 */
@Composable
fun WizardScreen(ui: WizardUi, packs: PacksUi, playing: SoundRef?, actions: WizardActions, preparing: SoundRef? = null) {
    // Cards fold here as everywhere (a long step's explanation, the sound choice), remembered by title.
    CompositionLocalProvider(LocalListening provides Listening(playing, preparing)) {
        WizardBody(ui, packs, playing, actions)
    }
}

/** What is heard now, and what is being prepared to be heard. */
private class Listening(val playing: SoundRef?, val preparing: SoundRef?)

private val LocalListening = staticCompositionLocalOf { Listening(null, null) }

/** V1-181: [name] without the quotes it may come with (« Guitare « Nuit » » said twice): the button puts its own. */
internal fun bareName(name: String): String {
    // A lone straight quote is an inch mark (« Kick 12" »); curly single ones are apostrophes, unless they hold the whole name.
    val straight = name.count { it == '"' } >= 2
    val bare = name.filterNot { it in "«»“”„‟「」『』" || (straight && it == '"') }
        .replace(Regex("[\\s\\u00A0\\u202F]+"), " ").trim()
    val held = bare.length > 2 && bare.first() in "‹‘‚" && bare.last() in "›’"
    return (if (held) bare.substring(1, bare.length - 1).trim() else bare).ifEmpty { name }
}

/** ▶ to hear [ref], ■ while it plays, a small wheel while it is prepared; with [label], a button. */
@Composable
private fun ListenButton(ref: SoundRef, onClick: () -> Unit, modifier: Modifier = Modifier, label: String? = null, name: String? = null) {
    val listening = LocalListening.current
    val icon: @Composable () -> Unit = {
        when (ref) {
            listening.preparing -> CircularProgressIndicator(
                Modifier.size(18.dp).semantics { contentDescription = tr("Préparation de l'écoute") }, strokeWidth = 2.dp, color = Neon.Cyan,
            )
            // L-C2: [name] is the bare name of what it plays; the ■ says it too (« Arrêter « Techno » »).
            listening.playing -> Icon(Icons.Filled.Stop, contentDescription = name?.let { tr("Arrêter « %s »", bareName(it)) } ?: tr("Arrêter l'écoute"), tint = Neon.Cyan)
            // RESTES-3, DIALOG-19: [name] says what it plays (« Écouter « Techno » »), never a bare « Écouter » on every card.
            else -> Icon(Icons.Filled.PlayArrow, contentDescription = name?.let { tr("Écouter « %s »", bareName(it)) } ?: tr("Écouter"), tint = Neon.Cyan)
        }
    }
    if (label == null) IconButton(onClick = onClick, modifier = modifier) { icon() }
    else OutlinedButton(onClick = onClick, modifier = modifier) {
        icon()
        Text("  $label")
    }
}

/** T12-27a: letters big enough (130 %) for a card's title and what stands beside it to need a line each. */
@Composable
private fun bigLetters(): Boolean = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.15f

/**
 * A card's [title] with its [button] at the end of the row; in big letters, when a word of the title would be cut in
 * two there, the button takes the line above it: never under it, where a folded card (cut under its title) hid it (SONS-LETTRES).
 */
@Composable
private fun TitleWithButton(title: @Composable (Modifier) -> Unit, button: @Composable () -> Unit) {
    if (bigLetters()) {
        androidx.compose.ui.layout.Layout(contents = listOf({ title(Modifier) }, button), modifier = Modifier.fillMaxWidth()) { (titles, buttons), constraints ->
            val width = constraints.maxWidth
            val end = buttons.map { it.measure(androidx.compose.ui.unit.Constraints(maxWidth = width)) }
            val endWidth = end.maxOfOrNull { it.width } ?: 0
            val endHeight = end.maxOfOrNull { it.height } ?: 0
            val left = width - endWidth - 8.dp.roundToPx()
            val beside = endWidth == 0 || titles.all { it.minIntrinsicWidth(constraints.maxHeight) <= left }
            val titleWidth = if (beside && endWidth > 0) left else width
            val start = titles.map { it.measure(androidx.compose.ui.unit.Constraints(minWidth = titleWidth, maxWidth = titleWidth, minHeight = if (beside) endHeight else 0)) }
            val startHeight = start.maxOfOrNull { it.height } ?: 0
            layout(width, if (beside) maxOf(startHeight, endHeight) else endHeight + startHeight) {
                end.forEach { it.placeRelative(width - it.width, if (beside) (startHeight - it.height).coerceAtLeast(0) / 2 else 0) }
                start.forEach { it.placeRelative(0, if (beside) 0 else endHeight) }
            }
        }
    } else Row(verticalAlignment = Alignment.CenterVertically) {
        title(Modifier.weight(1f))
        button()
    }
}

/** V2-319: whether the song being made is « Mon premier morceau », made with the Guide (kept by AppRoot). */
internal object WizardWithGuide { var on by mutableStateOf(false) }

/** V2-319: « Mon premier morceau » was chosen with the Guide. */
@Composable
private fun WithGuideWords() {
    if (WizardWithGuide.on) Text(
        tr("Le Guide t'accompagne : il t'attend dès que ton morceau est prêt."),
        style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("wizard_with_guide"),
    )
}

@Composable
private fun WizardBody(ui: WizardUi, packs: PacksUi, playing: SoundRef?, actions: WizardActions) {
    val style = ui.style
    // Steps to read: centred at a comfortable width on a tablet.
    com.pocketstudio.ui.ReadingWidth {
        Column(Modifier.fillMaxSize().background(Neon.Background).testTag("wizard")) {
            // Once a style is chosen, closing loses real choices: asked first (V2-026).
            var confirmClose by rememberSaveable { mutableStateOf(false) }
            val total = wizardStepCount(ui)
            // V1-106: the styles are searched from a button above the families; in larger text, from a magnifier beside the ✕,
            // which takes no height (the button pushed the first families off the screen).
            val searchAtTop = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.1f
            var searching by rememberSaveable(ui.step) { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Fais-moi un morceau"), style = MaterialTheme.typography.titleLarge)
                    // Lot 2: no « sur 13 » before a style is chosen (the count is the style's: 10 in Lo-fi).
                    Text(
                        if (style == null) tr("Étape 1 : choisis un style") else tr("Étape %d sur %d", ui.step + 1, total) + " · ${tr(style.name)}",
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_step"),
                    )
                    if (!searchAtTop) WithGuideWords()
                }
                if (searchAtTop && ui.current == StarterWizard.Step.Style) {
                    IconButton(
                        onClick = { searching = !searching },
                        modifier = Modifier.testTag("wizard_style_search_open").semantics { stateDescription = if (searching) tr("ouvert") else tr("fermé") },
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = tr("Champ pour chercher un style"), tint = if (searching) Neon.Cyan else Neon.TextPrimary)
                    }
                }
                IconButton(
                    onClick = { if (style != null) confirmClose = true else actions.close() },
                    modifier = Modifier.testTag("wizard_close"),
                ) { Icon(Icons.Filled.Close, contentDescription = tr("Fermer")) }
            }
            // Under the title's row (the ✕ stays where it was): the song's mode, « Changer » (3A).
            val mode = actions.mode
            val changeMode = actions.changeMode
            if (mode != null && changeMode != null) {
                Row(Modifier.padding(start = 16.dp, end = 16.dp).testTag("wizard_mode"), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        tr("Ce morceau sera en mode %s.", com.pocketstudio.app.ui.modeName(mode)),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.weight(1f, fill = false),
                    )
                    // DIALOG-112: an outline, so it is seen as a button.
                    OutlinedButton(onClick = changeMode, modifier = Modifier.padding(start = 4.dp).heightIn(min = 48.dp).testTag("wizard_mode_change")) {
                        Text(tr("Changer"))
                    }
                }
            }
            if (style != null) StepProgress(ui.step + 1, total)
            if (confirmClose) {
                ScaledAlertDialog(
                    onDismissRequest = { confirmClose = false },
                    title = { Text(tr("Quitter sans créer le morceau ?")) },
                    text = { Text(tr("Tes choix seront perdus. Tu pourras le relancer depuis Mes projets › « Fais-moi un morceau ».")) },
                    confirmButton = {
                        OutlinedButton(onClick = { confirmClose = false; actions.close() }, modifier = Modifier.testTag("wizard_close_confirm")) { Text(tr("Quitter")) }
                    },
                    dismissButton = { OutlinedButton(onClick = { confirmClose = false }, modifier = Modifier.testTag("wizard_close_stay")) { Text(tr("Continuer")) } },
                )
            }
            // Lot « tuto 5 » (Lucas): what went wrong is said at the top, never under the step's
            // long content, with the way out next to it.
            WizardError(ui.error, retry = if (style != null && ui.step > 0) actions.create else null, busy = ui.creating)
            // Audit ultra round 2 (n° 13, seat B a): each step opens at its top (its title, « Créer tout de suite »), never
            // scrolled as far as the step before was.
            val stepScroll = rememberScrollState()
            val styleStep = ui.current == StarterWizard.Step.Style
            // V1-142: back on the styles, the one chosen is on the screen, in the family it was chosen in.
            val chosenCard = remember { BringIntoViewRequester() }
            var chosenIn by rememberSaveable { mutableStateOf<String?>(null) }
            androidx.compose.runtime.LaunchedEffect(ui.step, style?.id) {
                stepScroll.scrollTo(0)
                if (styleStep && style != null) {
                    androidx.compose.runtime.withFrameNanos {}
                    chosenCard.bringIntoView()
                }
            }
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f)) {
            // The tallest the page has been: a message or the keyboard that takes some of it moves nothing in it.
            var viewport by remember(maxWidth) { mutableStateOf(maxHeight) }
            if (maxHeight > viewport) viewport = maxHeight
            Column(
                Modifier.fillMaxSize().verticalScroll(stepScroll).then(if (styleStep) Modifier.heightIn(min = viewport) else Modifier)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // REP-PAQUET-57: in larger text they scroll with the page, on its whole width: in the header that stays,
                // they pushed the styles off the screen.
                if (searchAtTop) WithGuideWords()
                // The details are for whoever wants them: the advised choices are already made.
                // Lot 2: a real button (a thin orange link was missed by every beginner). Benjamin
                // (2026-11-04): at the top of the step, far from « Suivant » (once just above it, one
                // slip made the whole song at once).
                if (style != null && ui.step > 0 && ui.step < ui.lastStep) {
                    androidx.compose.material3.FilledTonalButton(
                        onClick = actions.create, enabled = !ui.creating,
                        colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(containerColor = Neon.Cyan.copy(alpha = 0.2f), contentColor = Neon.Cyan),
                        modifier = Modifier.pressScale(enabled = !ui.creating).fillMaxWidth().heightIn(min = 48.dp).testTag("wizard_create_now"),
                    ) { Text(if (ui.creating) tr("Préparation…") else tr("Créer tout de suite avec les choix conseillés"), textAlign = TextAlign.Center) }
                }
                when (val current = ui.current) {
                    StarterWizard.Step.Style -> StyleStep(ui.styleId, chosenIn, { chosenIn = it }, chosenCard, packs, actions, searching, { searching = it }, searchAtTop, stepScroll.interactionSource, room = Modifier.weight(1f, fill = false))
                    StarterWizard.Step.Mood -> {
                        LengthChoice(ui, style!!, actions)
                        MoodStep(style, ui.mood, packs, actions)
                    }
                    is StarterWizard.Step.Drum -> LineStep(style!!, current.line, ui.rows[current.line.role], ui.plan, packs, playing, actions)
                    StarterWizard.Step.Acid -> AcidStep(style!!, ui, actions)
                    is StarterWizard.Step.Melodic -> PartStep(style!!, ui, packs, current.part, playing, actions)
                    StarterWizard.Step.Summary -> SummaryStep(ui, style!!, packs.installed)
                }
                // F11 (DIALOG-114): the phone's « Retour » goes to the step before, also when a line's sound
                // folder is open (its own back handler, composed inside the step, used to take it). Composed
                // after the step's content and keyed on the step and its lines (a line switched on brings its folder back),
                // so it is registered last and wins.
                androidx.compose.runtime.key(ui.step, ui.rows) {
                    androidx.activity.compose.BackHandler(enabled = style != null && ui.step > 0) { actions.back() }
                    // V1-106: the search open, « Retour » closes it, not the assistant and its choices.
                    androidx.activity.compose.BackHandler(enabled = searching && ui.current == StarterWizard.Step.Style) { searching = false }
                }
            }
            }
            // V1-163: a download or a ▶ that failed, said at once on the page where it was touched, wherever it is scrolled.
            WizardMessage(packs.message, ui.current)
            if (style != null && ui.step > 0) {
                Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = actions.back, modifier = Modifier.weight(1f).testTag("wizard_back")) { Text(tr("Retour")) }
                    if (ui.step >= ui.lastStep) {
                        Button(onClick = actions.create, enabled = !ui.creating, modifier = Modifier.pressScale(enabled = !ui.creating).weight(1f).testTag("wizard_create")) {
                            Text(if (ui.creating) tr("Préparation…") else tr("Créer le morceau"))
                        }
                    } else {
                        Button(onClick = actions.next, modifier = Modifier.pressScale().weight(1f).testTag("wizard_next")) { Text(tr("Suivant")) }
                    }
                }
            }
        }
    }
}

/**
 * C18T-N6: a live region speaks when its words change, not when it appears: the assistant's two are always there, and while
 * they have nothing to say they take no room and show nothing (one pixel high all the same: Android tells TalkBack nothing of
 * a node without a size).
 */
private fun Modifier.silentRegion(): Modifier = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minHeight = 1, maxHeight = 1))
    layout(p.width, 0) { p.place(0, 0) }
}

/** Above « Retour » and « Suivant », out of the page that scrolls: nothing moves under the finger (V1-033, V1-163). Null: nothing to say. */
@Composable
private fun WizardMessage(message: String?, step: StarterWizard.Step) {
    val tag = when (step) {
        StarterWizard.Step.Style -> "wizard_style_message"
        StarterWizard.Step.Mood -> "wizard_mood_message"
        else -> "wizard_message"
    }
    val box = if (message == null) Modifier.fillMaxWidth().silentRegion() else Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clip(RoundedCornerShape(10.dp))
        .background(Neon.Amber.copy(alpha = 0.15f)).heightIn(max = 140.dp).verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 8.dp).testTag(tag)
    Text(message.orEmpty(), color = Neon.Amber, style = MaterialTheme.typography.bodyMedium, modifier = box.semantics { liveRegion = LiveRegionMode.Polite })
}

/** What the first words and the space under them take together, when the page has it to spare. */
private val THUMB_ROOM = 150.dp

/** The styles whose name, family or references hold [query]; those whose name starts with it first (V1-106). */
internal fun stylesFor(query: String): List<StarterWizard.Style> {
    val q = com.pocketstudio.model.PackSearch.fold(query)
    if (q.isEmpty()) return emptyList()
    fun has(s: String) = q in com.pocketstudio.model.PackSearch.fold(s)
    fun starts(s: String) = com.pocketstudio.model.PackSearch.fold(s).startsWith(q)
    return StarterWizard.STYLES.filter { s -> has(tr(s.name)) || has(s.name) || s.family.let { has(tr(it)) } || s.references.any(::has) }
        .sortedBy { s -> if (starts(tr(s.name)) || starts(s.name)) 0 else if (has(tr(s.name)) || has(s.name)) 1 else 2 }
}

/** The assistant's error, at its top: the words, and « Réessayer » when the song can be made again. Null: nothing to say ([silentRegion]). */
@Composable
private fun WizardError(message: String?, retry: (() -> Unit)?, busy: Boolean) {
    val box = if (message == null) Modifier.fillMaxWidth().silentRegion() else Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clip(RoundedCornerShape(10.dp))
        .background(Neon.Amber.copy(alpha = 0.15f)).padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
    Row(box, verticalAlignment = Alignment.CenterVertically) {
        val words = if (message == null) Modifier.weight(1f) else Modifier.weight(1f).testTag("wizard_error")
        Text(message.orEmpty(), color = Neon.Amber, style = MaterialTheme.typography.bodyMedium, modifier = words.semantics { liveRegion = LiveRegionMode.Polite })
        if (message != null && retry != null) {
            androidx.compose.material3.TextButton(onClick = retry, enabled = !busy, modifier = Modifier.testTag("wizard_retry")) { Text(tr("Réessayer")) }
        }
    }
}

/** Steps of the assistant: before a style is chosen, those of the first style (most have as many). */
internal fun wizardStepCount(ui: WizardUi): Int =
    if (ui.style != null) ui.lastStep + 1 else StarterWizard.steps(StarterWizard.STYLES.first()).size

/** How far the assistant is: the steps done in the accent colour on a plain track, nothing else. */
@Composable
private fun StepProgress(step: Int, total: Int) {
    val fraction = (step.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).height(6.dp)
            .clip(RoundedCornerShape(3.dp)).background(Neon.SurfaceHigh).testTag("wizard_progress"),
    ) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(Neon.Cyan))
    }
}

/**
 * Brings [content] whole on the screen once the fold it stands in has finished opening (it slides until then). Given up as
 * soon as [takenOver] returns: the finger that moves the page, or opens a card, decides where the page is.
 */
@Composable
private fun RevealOnceOpen(takenOver: suspend () -> Unit, content: @Composable () -> Unit) {
    val whole = remember { BringIntoViewRequester() }
    var top by remember { mutableStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val reveal = launch {
            var last = Float.NaN
            var since = 0L
            var still = false
            while (!still) androidx.compose.runtime.withFrameNanos { now ->
                if (top != last) { last = top; since = now } else still = now - since > 100_000_000
            }
            whole.bringIntoView()
        }
        takenOver()
        reveal.cancel()
    }
    Box(Modifier.bringIntoViewRequester(whole).onGloballyPositioned { top = it.positionInRoot().y }) { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StyleStep(
    chosen: String?, chosenIn: String?, setChosenIn: (String?) -> Unit, chosenCard: BringIntoViewRequester,
    packs: PacksUi, actions: WizardActions, searching: Boolean, setSearching: (Boolean) -> Unit, searchAtTop: Boolean,
    page: androidx.compose.foundation.interaction.InteractionSource, room: Modifier,
) {
    // V1-106: a style found by its name, whatever its family. The field takes the place of the first words.
    var query by rememberSaveable(searching) { mutableStateOf("") }
    if (searching) {
        val focus = remember { androidx.compose.ui.focus.FocusRequester() }
        androidx.compose.runtime.LaunchedEffect(Unit) { focus.requestFocus() }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true,
            placeholder = { Text(tr("Chercher un style")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { setSearching(false) }, modifier = Modifier.testTag("wizard_style_search_clear")) {
                    Icon(Icons.Filled.Close, contentDescription = tr("Fermer la recherche"))
                }
            },
            modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("wizard_style_search"),
        )
    } else {
        var said by remember { mutableStateOf(0) }
        Text(
            tr("Choisis un style : je prépare la batterie, puis les parties du morceau. Tu pourras tout changer.") + " " +
                tr("Touche une carte pour lire sa description, ▶ pour l'écouter."),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.onSizeChanged { said = it.height },
        )
        // Every card says « 174 BPM »: the word explained once, above them (Mode simple).
        PlainWordsLines("BPM")
        // F11 (DIALOG-123): the families lower, within the thumb's reach of a phone held in one hand; the words stay under
        // the title (V1-141), and the space goes when the page, or a longer text, leaves none.
        val left = THUMB_ROOM - with(androidx.compose.ui.platform.LocalDensity.current) { said.toDp() }
        if (left > 0.dp) androidx.compose.foundation.layout.Spacer(room.height(left))
        if (!searchAtTop) OutlinedButton(
            onClick = { setSearching(true) }, shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("wizard_style_search_open"),
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text(tr("Chercher un style"), modifier = Modifier.weight(1f))
        }
    }
    // The card opened to be read (the chosen style's when coming back).
    var open by rememberSaveable { mutableStateOf(chosen) }
    // V2-221: the card a touch just opened, in the family it was touched in (the same style may stand in two).
    var touched by remember { mutableStateOf<Pair<String, String?>?>(null) }
    // [family]: where the card stands (null: among the results of the search).
    val card: @Composable (StarterWizard.Style, String?) -> Unit = { s, family ->
        val chosenHere = s.id == chosen && (family == null || family == chosenIn || chosenIn == null || s !in stylesIn(chosenIn))
        Box(if (chosenHere) Modifier.bringIntoViewRequester(chosenCard) else Modifier) {
            StyleCard(s, s.id == chosen, s.id == open, packs.installed.any { it.id == s.id && it.version > 0 }, toggle = {
                touched = if (open == s.id) null else s.id to family
                open = if (open == s.id) null else s.id
            }, actions, show = touched == s.id to family) {
                setChosenIn(family)
                actions.chooseStyle(s.id)
            }
        }
    }
    val listening = LocalListening.current
    if (query.isBlank()) {
        val style = chosen?.let { StarterWizard.style(it) }
        val family = style?.let { s -> chosenIn?.takeIf { f -> stylesIn(f).any { it.id == s.id } } ?: s.family }
        // REP-PAQUET-57: in larger text, a family opened by a touch shows its first style whole (it opened under the screen's
        // edge). Not the one already open when the page comes.
        var here by remember { mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(Unit) { androidx.compose.runtime.withFrameNanos {}; here = true }
        val shownCard: @Composable (StarterWizard.Style, String) -> Unit = { s, f ->
            val reveal = remember { searchAtTop && here && s.id == stylesIn(f).first().id }
            if (reveal) RevealOnceOpen({ merge(page.interactions.filter { it is DragInteraction.Start }, snapshotFlow { touched }.drop(1)).first() }) { card(s, f) } else card(s, f)
        }
        StyleFamiliesIn("wizard", shownCard, open = setOfNotNull(family), calm = com.pocketstudio.app.settings.observedSettings().simpleMode) { gone ->
            // V2-122: the excerpt of a style folded away stops, its ■ is out of sight. Asked again, it stops, and what
            // was playing or being prepared beside it too: one call only, a second would start the other one.
            listOfNotNull(listening.playing, listening.preparing)
                .firstOrNull { ref -> ref is SoundRef.StyleDemo && gone.any { it.id == ref.styleId } }?.let(actions.preview)
        }
    } else {
        val found = remember(query, com.pocketstudio.model.i18n.I18n.lang) { stylesFor(query) }
        if (found.isEmpty()) Text(tr("Aucun style ne correspond."), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
        found.forEach { card(it, null) }
    }
    InstalledPacks(packs, actions)
}

/**
 * One style, compact so that five or six fit on a phone: ▶ to hear it, its name and tempo, two
 * lines of description, its best known reference. A touch opens it ([expanded]): the whole
 * description, every reference, and "Choisir ce style". [show]: opened by a touch just now, its
 * buttons come whole on the screen (V2-221).
 */
@Composable
private fun StyleCard(s: StarterWizard.Style, chosen: Boolean, expanded: Boolean, installed: Boolean, toggle: () -> Unit, actions: WizardActions, show: Boolean, choose: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(Neon.Surface)
            .border(if (chosen || expanded) 1.5.dp else 1.dp, if (chosen || expanded) Neon.Cyan else Neon.Outline, shape)
            .clickable(onClick = toggle)
            .padding(start = 2.dp, end = 12.dp, top = 6.dp, bottom = 8.dp)
            .testTag("wizard_style_${s.id}"),
        verticalAlignment = Alignment.Top,
    ) {
        val demo = SoundRef.StyleDemo(s.id)
        ListenButton(demo, { actions.preview(demo) }, Modifier.testTag("wizard_style_listen_${s.id}"), name = tr(s.name))
        Column(Modifier.weight(1f).padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            // V2-225: the name whole; the tempo goes under it when the row has no room for both (big letters, a long name).
            androidx.compose.foundation.layout.FlowRow(
                Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr(s.name), style = MaterialTheme.typography.titleMedium, color = if (chosen || expanded) Neon.Cyan else Neon.TextPrimary,
                    modifier = Modifier.padding(end = 8.dp))
                // Its family when it says something ("Techno" under Techno, "Autres" do not).
                val family = s.family.takeIf { it != s.name && it != StarterWizard.FAMILIES.last() }
                Text(listOfNotNull(family?.let { tr(it) }, "${s.bpm.roundToInt()} BPM").joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                    color = Neon.TextSecondary)
            }
            // V2-326: in words, in the colour of the notes: a green tick read as « this style is chosen ».
            if (installed) Text(tr("Pack de sons téléchargé"), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_style_installed_${s.id}"))
            Text(tr(s.description), style = MaterialTheme.typography.bodySmall, color = if (expanded) Neon.TextPrimary else Neon.TextSecondary,
                maxLines = if (expanded) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis)
            if (expanded) {
                // Audit ultra round 2 (n° 12, n° 13, seat B a): the choice right under the description (the references
                // pushed it below the fold), and first the song made and played at once; the steps for whoever wants them.
                val buttons = remember { BringIntoViewRequester() }
                if (show) androidx.compose.runtime.LaunchedEffect(Unit) {
                    // Once the card is laid out open (and the one open before it closed).
                    androidx.compose.runtime.withFrameNanos {}
                    buttons.bringIntoView()
                }
                Column(Modifier.bringIntoViewRequester(buttons), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                actions.playNow?.let { playNow ->
                    Button(onClick = { playNow(s.id) }, modifier = Modifier.pressScale().fillMaxWidth().heightIn(min = 52.dp).padding(top = 6.dp).testTag("wizard_style_play_${s.id}")) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(" " + tr("Créer et écouter"), textAlign = TextAlign.Center)
                    }
                }
                val chooseWords: @Composable () -> Unit = { Text(if (actions.playNow != null) tr("Choisir ce style et continuer") else tr("Choisir ce style"), textAlign = TextAlign.Center) }
                val chooseModifier = Modifier.pressScale().fillMaxWidth().padding(top = 6.dp).testTag("wizard_style_choose_${s.id}")
                if (actions.playNow != null) OutlinedButton(onClick = choose, modifier = chooseModifier) { chooseWords() }
                else Button(onClick = choose, modifier = chooseModifier) { chooseWords() }
                }
            }
            if (s.references.isNotEmpty() && !expanded) {
                Text(tr("Pour l'idée :") + " " + s.references.first(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                    color = Neon.TextSecondary.copy(alpha = 0.8f), fontStyle = FontStyle.Italic, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (expanded) {
                if (s.references.isNotEmpty()) {
                    Text(tr("Pour l'idée :"), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary, modifier = Modifier.padding(top = 4.dp))
                    // Every reference, the best known first (the recipe's order).
                    s.references.forEach { r ->
                        Text("• $r", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }
    }
}

/** « Supprimer » of the pack [id], asked first as in the library, « morceaux » here (V2-151: one touch deleted it). */
@Composable
private fun DeletePack(id: String, name: String, tag: String, actions: WizardActions) {
    var asking by rememberSaveable(id) { mutableStateOf(false) }
    TextButton(onClick = { asking = true }, modifier = Modifier.testTag(tag)) { Text(tr("Supprimer")) }
    if (asking) ScaledAlertDialog(
        onDismissRequest = { asking = false },
        title = { Text(tr("Supprimer le pack ?")) },
        text = {
            Text(tr("Les sons de « %s » quittent l'appareil. Tes morceaux gardent ceux qu'ils utilisent ; pour les autres, il faudra retélécharger le pack.", name),
                modifier = Modifier.testTag("wizard_delete_ask"))
        },
        confirmButton = {
            TextButton(onClick = { asking = false; actions.deletePack(id) }, modifier = Modifier.testTag("wizard_delete_confirm")) {
                Text(tr("Supprimer"), color = Neon.RedText)
            }
        },
        dismissButton = { TextButton(onClick = { asking = false }, modifier = Modifier.testTag("wizard_delete_stay")) { Text(tr("Annuler")) } },
    )
}

/** The packs on the phone, each with what it takes and a way to delete it. */
@Composable
private fun InstalledPacks(packs: PacksUi, actions: WizardActions) {
    if (packs.installed.isEmpty()) return
    NeonCard(modifier = Modifier.testTag("wizard_installed_packs")) {
        SectionLabel(tr("Packs téléchargés"), help = Glossary.SOUND_PACK)
        packs.installed.forEach { m ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${packShown(m.name)} · ${trCount(m.sounds.size, "1 son", "%d sons")}", modifier = Modifier.weight(1f))
                DeletePack(m.id, packShown(m.name), "wizard_delete_${m.id}", actions)
            }
        }
        Text(tr("Supprimer un pack libère la place ; tes morceaux gardent les sons qu'ils utilisent."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LineStep(
    style: StarterWizard.Style, line: StarterWizard.Line, row: WizardRow?, plan: StarterWizard.ScenePlan,
    packs: PacksUi, playing: SoundRef?, actions: WizardActions,
) {
    val role = line.role
    val color = DrumKitInfo.colors[role.lane]
    NeonCard(modifier = Modifier.testTag("wizard_line_${role.id}")) {
        // REV-68: the switch on the title's row, so a folded card (its title row only) can still turn the line on or off.
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(tr(role.title), Modifier.weight(1f).fillMaxHeight(), color = color)
            if (!bigLetters()) Text(tr("Utiliser cette ligne"), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End,
                modifier = Modifier.weight(1f, fill = false).padding(horizontal = 8.dp))
            Switch(checked = row?.enabled ?: false, onCheckedChange = { actions.setEnabled(role, it) }, modifier = Modifier.testTag("wizard_enabled").named(tr("Utiliser cette ligne")))
        }
        // T12-27a: in big letters the switch's words go under it, the title keeps the row (« GESCHLOSSENE » was cut in two).
        if (bigLetters()) Text(tr("Utiliser cette ligne"), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
        Text(tr(role.explanation), style = MaterialTheme.typography.bodyLarge)
        Text(styleTip(style, line.tip), style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = Neon.TextSecondary)
        PlainWordsLines(role.explanation, line.tip, role = role)
        PatternPreview(line.pattern, color)
        plan.lines[role]?.let { SceneBadge(it, plan, style) { c -> role in c.lines } }
    }
    if (row == null || !row.enabled) {
        Text(tr("Cette ligne restera vide : tu pourras l'ajouter plus tard en touchant les cases de la grille."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        return
    }
    val categories = soundCategories(role, style.id, packs.installed)
    val look = SoundLooks.of(role.id)
    NeonCard {
        TitleWithButton(
            // Folded or not for this line only (the same title in every step).
            title = { m -> SectionLabel(tr("Choisis le son"), m, foldKey = "Choisis le son : ${role.id}") },
            button = {
                row.sound?.let { option ->
                    val demo = SoundRef.LineDemo(role, option)
                    ListenButton(demo, { actions.preview(demo) }, Modifier.testTag("wizard_line_listen"), label = tr("Avec le rythme"),
                        name = tr(option.name.substringBefore(" · ")))
                }
            },
        )
        // The shared sound browser (Benjamin's list n° 13–14), opened on the chosen sound's folder;
        // a touch chooses the line's sound and plays it, as before.
        val shelves = androidx.compose.runtime.remember(role, style.id, packs.installed) { shelvesOf(categories, packs.installed, style.id) }
        val listening = LocalListening.current
        val marks = LocalSoundMarks.current
        ShelfBrowser(
            ShelfBrowserUi(
                shelves, role.id, recents = marks.recents, favorites = marks.favorites, chosen = row.sound?.ref, tag = "wizard",
                pickOnTap = true, start = row.sound?.let { com.pocketstudio.model.SoundShelves.pathOf(shelves, it).lastOrNull() },
                search = { q -> shelfSearch(shelves, q) }, stateKey = "wizard_${role.id}",
                heard = { tileHeard(listening.playing, role, it) },
            ),
            ShelfBrowserActions(choose = { actions.choose(role, it) }, toggleFavorite = { marks.toggle(it.ref) }),
        )
        Text(tr("Touche un son pour l'écouter et le choisir ; « Avec le rythme » le fait entendre avec les lignes déjà choisies."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        builtInReason(style, role, row, categories, packs.installed)?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_line_builtin_why"))
        }
    }
    // Benjamin's list n° 7: the style's packs offered right where its sounds are chosen (the
    // Acidcore kick's Gabber first), not only on the mood's step. Audit ultra round 2 (n° 13, seat B a: the same card
    // at the top of every step pushed the step's choice down): under the sounds.
    StylePacks(style, packs, actions, first = role)
    PackOffer(style, packs, actions, offer = false)
}

/**
 * The packs that make the style sound right (its machines, its own sounds) not yet on the phone:
 * one button gets them all, and the assistant then takes its sounds from them.
 */
@Composable
private fun StylePacks(style: StarterWizard.Style, packs: PacksUi, actions: WizardActions, first: StarterWizard.Role? = null) {
    val index = (packs.index as? IndexState.Ready)?.index ?: return
    val missing = missingStylePacks(style, index.packs, packs.installed, first)
    // V1-139: the place it took stays, whatever it says next (stopped, on the phone): nothing else comes up under a finger on « Annuler ».
    var tallest by remember(style.id) { mutableStateOf(0) }
    if (missing.isEmpty() && tallest == 0 && packs.readyNote == null) return
    // D2: they come on their own the first time the style shows them; meanwhile the style plays its default sounds.
    androidx.compose.runtime.LaunchedEffect(style.id, missing.isEmpty()) {
        AutoStylePacks.take(style, missing, packs.downloading.keys).forEach { actions.download(it.id) }
    }
    val place = with(androidx.compose.ui.platform.LocalDensity.current) { tallest.toDp() }
    Box(Modifier.fillMaxWidth().heightIn(min = place).onSizeChanged { if (missing.isNotEmpty() && it.height > tallest) tallest = it.height }) {
        if (missing.isEmpty()) {
            // Remix testers: the card no longer vanishes in silence once the sounds are here.
            packs.readyNote?.let { ReadyLine(it, Modifier.testTag("wizard_style_packs_ready")) }
            return@Box
        }
        val downloading = missing.mapNotNull { packs.downloading[it.id] }
        NeonCard(accent = Neon.Cyan, modifier = Modifier.testTag("wizard_style_packs")) {
            SectionLabel(tr("Les vrais sons du style"))
            Text(
                tr("Pour que ça sonne vraiment %s : %s (%s). « Fais-moi un morceau » prendra ses sons dedans.", tr(style.name), missing.joinToString(com.pocketstudio.model.i18n.listComma()) { packShown(it.name) }, mb(missing.sumOf { it.sizeBytes })),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (downloading.isNotEmpty()) {
                val fraction = downloading.average().toFloat()
                // As tall as « Télécharger », which takes this place once stopped: it never lands under the finger (V1-139).
                Column(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
                    Text(tr("Téléchargement… %d %%", (fraction * 100).roundToInt()), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                        modifier = Modifier.testTag("wizard_style_packs_progress"))
                    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan, trackColor = Neon.SurfaceHigh)
                }
                // F11 (DIALOG-120): a download that does not move can be stopped (it once stayed at 0 % with no way out).
                TextButton(
                    onClick = { missing.filter { it.id in packs.downloading }.forEach { actions.cancelDownload(it.id) } },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("wizard_style_packs_cancel"),
                ) { Text(tr("Annuler")) }
            } else {
                Button(onClick = { missing.forEach { actions.download(it.id) } }, modifier = Modifier.pressScale().fillMaxWidth().testTag("wizard_style_packs_download")) {
                    Text(tr("Télécharger les sons du style"))
                }
            }
        }
    }
}

/** Lot SONS-D-OFFICE, D2: the style's missing packs fetched on their own when the style is chosen. */
internal object AutoStylePacks {
    /** Off in JVM tests (no network there, steady captures) unless a test turns it on. */
    val default = android.os.Build.FINGERPRINT != "robolectric"
    @Volatile var on = default
    /** The styles already tried in this run: one try each, so no loop with no network (the card and its button stay). */
    private val tried = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    fun reset() = tried.clear()

    /** The packs to fetch now for [style]: its [missing] ones not [downloading], the first time only. */
    fun take(style: StarterWizard.Style, missing: List<PackEntry>, downloading: Set<String>): List<PackEntry> =
        if (!on || missing.isEmpty() || !tried.add(style.id)) emptyList() else missing.filter { it.id !in downloading }
}

/**
 * V2-189: why [role]'s line keeps the built-in sound advised to it while the style's pack is there: that sound is the
 * style's own choice, or the pack has none for the line. Null: no such pack, or a sound chosen by hand.
 */
private fun builtInReason(
    style: StarterWizard.Style, role: StarterWizard.Role, row: WizardRow, categories: List<SoundCategory>, installed: List<PackManifest>,
): String? {
    if (row.chosen || row.sound?.ref !is SoundRef.Kit) return null
    val own = installed.filter { it.version > 0 && (it.id == style.id || it.id == style.kit[role]) }
    return when {
        own.isEmpty() -> null
        own.none { it.ofKind(role.packKind).isNotEmpty() } -> tr("Le pack de ce style n'a pas de son pour cette ligne : elle garde un son intégré.")
        categories.firstOrNull()?.id == KIT_CATEGORY ->
            tr("Le pack de ce style est téléchargé, mais cette étape garde un son intégré, choisi exprès pour ce style. Touche un son du pack pour le prendre à la place.")
        else -> null
    }
}

/**
 * [style]'s packs (its machines, its melodic sources, its own pack) in the catalogue and not on the
 * phone; the machine of line [first] first (the Acidcore kick's Gabber, then the TR-909).
 */
internal fun missingStylePacks(style: StarterWizard.Style, catalogue: List<PackEntry>, installed: List<PackManifest>, first: StarterWizard.Role? = null): List<PackEntry> {
    val machine = first?.let { style.kit[it] }
    return style.packs.sortedBy { if (it == machine) 0 else 1 }
        .mapNotNull { id -> catalogue.firstOrNull { it.id == id } }
        // The app's default sounds (version 0) are a slice of a pack: the whole pack is still to fetch.
        .filter { e -> installed.none { it.id == e.id && it.version >= e.version } }
}

private fun mb(bytes: Long) =
    if (bytes < 1_000_000) tr("%d ko", (bytes / 1000).coerceAtLeast(1)) else tr("%.1f Mo", bytes / 1e6)

/** The style's own pack: to download (with its size), downloading, or there (and deletable). */
@Composable
private fun PackOffer(style: StarterWizard.Style, packs: PacksUi, actions: WizardActions, offer: Boolean = true) {
    // The app's default sounds (version 0) do not count: the whole pack is still offered.
    val installed = packs.installed.firstOrNull { it.id == style.id && it.version > 0 }
    val entry: PackEntry? = (packs.index as? IndexState.Ready)?.index?.packs?.firstOrNull { it.id == style.id }
    val progress = packs.downloading[style.id]
    when {
        installed != null -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Pack %1\$s : %2\$s sur l'appareil.", packShown(installed.name), trCount(installed.sounds.size, "1 son", "%d sons")), style = MaterialTheme.typography.bodySmall,
                color = Neon.TextSecondary, modifier = Modifier.weight(1f))
            DeletePack(style.id, packShown(installed.name), "wizard_delete_pack", actions)
        }
        // Not offered twice: the style's packs above already do it ([StylePacks]).
        !offer -> Unit
        progress != null -> NeonCard {
            Text(tr("Téléchargement du pack %s… %d %%", tr(style.name), (progress * 100).roundToInt()))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan, trackColor = Neon.SurfaceHigh)
            TextButton(onClick = { actions.cancelDownload(style.id) }) { Text(tr("Annuler")) }
        }
        entry != null -> NeonCard(modifier = Modifier.testTag("wizard_pack_offer")) {
            Text(tr("Plus de sons %1\$s : un pack de %2\$s (%3\$s), à télécharger seulement si tu veux.", tr(style.name), trCount(entry.sounds, "1 son", "%d sons"), entry.sizeLabel),
                style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = { actions.download(style.id) }, modifier = Modifier.fillMaxWidth().testTag("wizard_download")) {
                Text(tr("Télécharger le pack %s (%s)", tr(style.name), entry.sizeLabel))
            }
        }
        else -> Unit
    }
    // Said once: by the style's packs above when none of them is missing any more ([StylePacks]).
    val index = (packs.index as? IndexState.Ready)?.index
    val saidAbove = index != null && missingStylePacks(style, index.packs, packs.installed).isEmpty()
    if (!saidAbove) packs.readyNote?.let { ReadyLine(it) }
}

/** « ✓ C'est prêt : … », in the « ça marche » green: what was downloaded is on the phone. */
@Composable
internal fun ReadyLine(text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(18.dp))
        Text(text, color = Neon.Acid, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 6.dp))
    }
}

/** The line's groove, one square per step, filled as strong as the hit; the beats numbered, a gap between bars. */
@Composable
private fun PatternPreview(pattern: String, color: androidx.compose.ui.graphics.Color, caption: Boolean = true) {
    // Tour 5, lot « langues » (t5-Bd-2): music reads left to right in every language, this grid as the Rythme tab's.
    com.pocketstudio.ui.LeftToRight { PatternGrid(pattern, color) }
    // DIALOG-113 (lot RESTES-4): its squares look touchable but are not: said under it, in the language read.
    if (caption) PreviewCaption()
}

@Composable
private fun PreviewCaption() {
    Text(tr("Aperçu : tu pourras changer ces cases plus tard dans la grille."), style = MaterialTheme.typography.bodySmall,
        color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_pattern_preview"))
}

@Composable
private fun PatternGrid(pattern: String, color: androidx.compose.ui.graphics.Color) {
    val hits = StarterWizard.hits(pattern)
    val bars = pattern.indices.chunked(16)
    Column(Modifier.fillMaxWidth().testTag("wizard_pattern"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            bars.forEach { bar ->
                Row(Modifier.weight(bar.size.toFloat()), horizontalArrangement = Arrangement.spacedBy(if (pattern.length > 16) 2.dp else 3.dp)) {
                    bar.forEach { step ->
                        val hit = hits[step]
                        Box(
                            Modifier.weight(1f).aspectRatio(0.7f).clip(RoundedCornerShape(3.dp))
                                .background(if (hit != null) color.copy(alpha = 0.3f + 0.7f * hit.velocity) else if (step % 4 == 0) Neon.SurfaceHigh else Neon.Surface)
                                .border(1.dp, if (step % 4 == 0) Neon.TextSecondary.copy(alpha = 0.5f) else Neon.Outline, RoundedCornerShape(3.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            // A roll: its number of hits in the square.
                            if (hit != null && hit.repeats > 1) Text("${hit.repeats}", style = MaterialTheme.typography.labelSmall, color = Neon.Background)
                        }
                    }
                }
            }
        }
        // The beats' numbers under their first square: "1 2 3 4", and again for a second bar.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            bars.forEach { bar ->
                Row(Modifier.weight(bar.size.toFloat())) {
                    bar.chunked(4).forEachIndexed { beat, steps ->
                        Text("${beat + 1}", style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, modifier = Modifier.weight(steps.size.toFloat()))
                    }
                }
            }
        }
    }
}

/** "En House : un coup…": the style's own word on a line or a part (its first letter in lower case after the colon). */
private fun styleTip(style: StarterWizard.Style, tip: String): String {
    val text = tr(tip)
    val lower = if (text.length > 1 && text[1].isLowerCase()) text.take(1).inSentence() + text.drop(1) else text
    return tr("En %s : %s", tr(style.name), lower)
}

/**
 * The style's 303 line, to make one's own: heard over the beat in a loop, its steps touched one by
 * one (the next note of the scale; a long touch for the accent and the slide), a new line from the
 * generator or the style's back, one or two bars, and its sound (four quick choices, two knobs).
 */
@Composable
private fun AcidStep(style: StarterWizard.Style, ui: WizardUi, actions: WizardActions) {
    NeonCard(modifier = Modifier.testTag("wizard_acid")) {
        SectionLabel(tr("Ligne acide (Acid 303)"), color = Neon.Acid)
        Text(tr("La ligne qui couine et qui gronde, jouée par l'Acid 303 : c'est la star du style. Elle est déjà écrite pour toi : change-la comme tu veux."),
            style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Utiliser la ligne acide"), modifier = Modifier.weight(1f))
            Switch(checked = ui.acid, onCheckedChange = actions.setAcidEnabled, modifier = Modifier.testTag("wizard_acid_enabled").named(tr("Utiliser la ligne acide")))
        }
        if (!ui.acid) {
            Text(tr("Pas de ligne acide : l'Acid 303 restera libre pour la tienne."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            return@NeonCard
        }
        if (ui.acidPlays) ui.style?.let { style -> SceneBadge(ui.plan.acid, ui.plan, style) { it.acid } }
        else Text(tr("La ligne n'a plus aucune note : elle ne jouera pas."), style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
            modifier = Modifier.testTag("wizard_acid_silent"))
    }
    val line = ui.acidPattern ?: return
    if (!ui.acid) return
    AcidLineCard(line, ui, actions)
    AcidSoundCard(line, ui, actions)
}

/** The 303 line on its steps, one bar per two rows of eight, with « Avec le rythme », its length and the generator. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun AcidLineCard(line: com.pocketstudio.model.AcidPattern, ui: WizardUi, actions: WizardActions) {
    val settings by com.pocketstudio.app.settings.SettingsStore.state.collectAsState()
    val english = settings.englishNotes
    val chipColors = pillColors()
    NeonCard(modifier = Modifier.testTag("wizard_acid_line")) {
        TitleWithButton(
            title = { m -> SectionLabel(tr("Les notes"), m, foldKey = "Les notes de la 303") },
            button = {
                ListenButton(SoundRef.AcidDemo, { actions.preview(SoundRef.AcidDemo) }, Modifier.testTag("wizard_acid_listen"), label = tr("Avec le rythme"), name = "Acid 303")
            },
        )
        // T12-27a: a length that does not fit goes to the next line, whole (« 2 mesur/es »).
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            Text(tr("Longueur"), style = MaterialTheme.typography.bodySmall)
            com.pocketstudio.model.WizardAcid.BARS.forEach { bars ->
                androidx.compose.material3.FilterChip(
                    selected = line.length == bars * com.pocketstudio.model.AcidPattern.STEPS_PER_PAGE,
                    onClick = { actions.setAcidBars(bars) },
                    label = { Text(trCount(bars, "1 mesure", "%d mesures"), maxLines = 1, softWrap = false) },
                    colors = chipColors,
                    modifier = Modifier.testTag("wizard_acid_bars_$bars"),
                )
            }
        }
        val bars = (line.length + 15) / 16
        for (bar in 0 until bars) {
            if (bars > 1) Text(tr("Mesure %d", bar + 1), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary)
            for (row in 0 until 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (col in 0 until 8) {
                        val i = bar * 16 + row * 8 + col
                        com.pocketstudio.app.acid.AcidStepCell(
                            line, i, english,
                            modifier = Modifier.weight(1f)
                                .combinedClickable(onClick = { actions.acidTap(i) }, onLongClick = { actions.acidHold(i) })
                                .testTag("wizard_acid_step_$i"),
                        )
                    }
                }
            }
        }
        Text(
            tr("Touche un pas : la note suivante de la gamme (après la plus haute, un silence –). Appui long : accent (couleur pleine), puis slide ⌒, puis les deux."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        Button(onClick = actions.generateAcid, modifier = Modifier.pressScale().fillMaxWidth().testTag("wizard_acid_generate")) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
            Text("  " + tr("Génère-moi une ligne"))
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Densité"), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(com.pocketstudio.model.i18n.percent((ui.acidDensity * 100).roundToInt()), style = com.pocketstudio.ui.MonoStyle, color = Neon.Cyan)
        }
        com.pocketstudio.ui.ProSlider(value = ui.acidDensity, onValueChange = actions.setAcidDensity, label = tr("Densité"), valueText = com.pocketstudio.model.i18n.percent((ui.acidDensity * 100).roundToInt()), modifier = Modifier.testTag("wizard_acid_density"))
        OutlinedButton(onClick = actions.acidFromStyle, enabled = ui.acidNotes != null, modifier = Modifier.fillMaxWidth().testTag("wizard_acid_style")) {
            Text(tr("Celle du style"))
        }
    }
}

/** The 303's sound: four quick choices and the two knobs that make it cry. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AcidSoundCard(line: com.pocketstudio.model.AcidPattern, ui: WizardUi, actions: WizardActions) {
    NeonCard(modifier = Modifier.testTag("wizard_acid_sound")) {
        // V2-405: the listening beside the knobs too, the line's own card is off the screen by then.
        TitleWithButton(
            title = { m -> SectionLabel(tr("Le son de la 303"), m, foldKey = "Le son de la 303") },
            button = {
                ListenButton(SoundRef.AcidDemo, { actions.preview(SoundRef.AcidDemo) }, Modifier.testTag("wizard_acid_sound_listen"),
                    label = tr("Avec le rythme"), name = "Acid 303")
            },
        )
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            com.pocketstudio.model.WizardAcid.SOUNDS.forEach { (acidSoundLabel, _) ->
                // Tour 11, mo2: a chosen chip is the accent, never the « good » green.
                FamilyChip(
                    tr(acidSoundLabel), Icons.Filled.GraphicEq, Neon.Cyan, selected = ui.acidSoundName == acidSoundLabel,
                    onClick = { actions.chooseAcidSound(acidSoundLabel) }, modifier = Modifier.testTag("wizard_acid_sound_$acidSoundLabel"),
                )
            }
        }
        val knobColors = com.pocketstudio.ui.KnobColors(
            cap = Neon.SurfaceHigh, capEdge = Neon.Outline, pointer = Neon.TextPrimary,
            track = Neon.Outline, value = Neon.Acid, label = Neon.TextSecondary,
        )
        val defaults = com.pocketstudio.model.AcidSound().values()
        val values = line.sound.values()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(0 to tr("Coupure"), 1 to tr("Résonance")).forEach { (i, label) ->
                com.pocketstudio.ui.Knob(
                    value = values[i], onValueChange = { actions.setAcidKnob(i, it) }, label = label, default = defaults[i],
                    size = 64.dp, colors = knobColors, valueText = "${(values[i] * 100).roundToInt()}",
                    modifier = Modifier.testTag("wizard_acid_knob_$i"),
                )
            }
        }
        Text(tr("Tourne « Coupure » vers le haut pour la faire crier ; « Résonance » la fait siffler. Le reste se règle plus tard, sur sa piste."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

@Composable
private fun SummaryStep(ui: WizardUi, style: StarterWizard.Style, installed: List<PackManifest>) {
    // V2-409: every track of the song is named: the shaker the style's body adds, and what is played beside the steps' parts.
    val lines = StarterWizard.withBody(style).lines
    val added = remember(ui, style, installed) { addedTracks(ui, style, installed) }
    // The three sections first: what the beginner will find in the song.
    ScenesCard(ui.plan, style)
    NeonCard(modifier = Modifier.testTag("wizard_summary")) {
        SectionLabel(tr("Ton morceau %s", tr(style.name)), foldKey = "Ton morceau")
        Text(if (style.swing > 0) tr("Tempo %d BPM, avec du swing.", style.bpm.roundToInt()) else tr("Tempo %d BPM.", style.bpm.roundToInt()), style = MaterialTheme.typography.bodyMedium)
        lines.forEach { line ->
            val row = ui.rows[line.role]
            val used = row?.enabled == true && row.sound != null
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(if (used) DrumKitInfo.colors[line.role.lane] else Neon.Outline))
                Text(tr(line.role.title), modifier = Modifier.weight(1f))
                Text(if (used) tr(row!!.sound!!.name.substringBefore(" · ")) else tr("pas utilisée"), color = if (used) Neon.TextPrimary else Neon.TextSecondary,
                    style = MaterialTheme.typography.bodySmall)
            }
            if (used) PatternPreview(line.pattern, DrumKitInfo.colors[line.role.lane], caption = false)
        }
        // DIALOG-113: the summary's grids say they are a preview once, not under each line.
        if (lines.any { ui.rows[it.role]?.let { r -> r.enabled && r.sound != null } == true }) PreviewCaption()
        val mood = ui.mood
        if (mood == null) {
            Text(tr("Mélodie : aucune pour l'instant (la batterie seule)."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            NoAcidLine(style)
        } else {
            Text(tr("Ambiance : %s. Le clavier ne joue que des notes qui vont ensemble.", tr(mood.label)), style = MaterialTheme.typography.bodyMedium)
            if (style.melody.acid != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(StarterWizard.ScenePlan.ACID_TITLE), modifier = Modifier.weight(1f))
                    Text(acidSummary(ui), style = MaterialTheme.typography.bodySmall, color = if (ui.acidPlays) Neon.TextPrimary else Neon.TextSecondary,
                        modifier = Modifier.testTag("wizard_summary_acid"))
                }
            }
            StarterWizard.Part.entries.forEach { part ->
                val row = ui.parts[part]
                val used = row?.enabled == true
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(StarterWizard.partName(part, row?.sound, style)), modifier = Modifier.weight(1f))
                    Text(if (used) tr(row!!.sound.name) else tr("pas utilisée"), style = MaterialTheme.typography.bodySmall,
                        color = if (used) Neon.TextPrimary else Neon.TextSecondary)
                }
                // V2-187: the pattern chosen for the bass, under it.
                val grid = if (part == StarterWizard.Part.Bass && used) com.pocketstudio.model.BassPatterns.byId(ui.bassGrid) else null
                if (grid != null) Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Motif"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.weight(1f))
                    Text(tr(grid.name), style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("wizard_summary_bass_grid"))
                }
            }
        }
        if (added.isNotEmpty()) Column(Modifier.testTag("wizard_summary_added")) {
            Text(tr("Pistes ajoutées pour ce style"))
            Text(added.joinToString(com.pocketstudio.model.i18n.listComma()), style = MaterialTheme.typography.bodySmall)
        }
    }
    Text(
        tr("« Créer le morceau » le crée : chaque son est sur son pad et le rythme est dans la grille.") + " " +
            tr("Le Guide s'ouvre ensuite sur « Ton morceau est prêt » : tu peux y écouter tout le morceau et voir ce que joue chaque partie."),
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** V2-409: the names, as shown, of the tracks the song will have beside the drums, the 303 and the parts of the steps. */
private fun addedTracks(ui: WizardUi, style: StarterWizard.Style, installed: List<PackManifest>): List<String> {
    val roles = ui.rows.filterValues { it.enabled && it.sound != null }.keys
    val parts = if (ui.mood == null) emptyMap() else ui.parts.filterValues { it.enabled }.mapValues { it.value.sound }
    val loop = style.loop?.takeIf { com.pocketstudio.model.PackRefs.resolve("${it.pack}:${it.sound}", installed) != null }
    return StarterWizard.addedTracks(songStyle(ui, style), roles, ui.mood, parts, ui.acidPlays, ui.acidPattern, withLoop = loop != null)
        .map { com.pocketstudio.model.DefaultNames.shown(it) }
}

/** The sections the song will have (Intro, Couplet, Refrain; or Intro, Groove, Drop, Break), what each holds, and the song that chains them. */
@Composable
private fun ScenesCard(plan: StarterWizard.ScenePlan, style: StarterWizard.Style) {
    NeonCard(accent = Neon.Magenta, modifier = Modifier.testTag("wizard_scenes")) {
        SectionLabel(if (plan.count == 4) tr("Quatre briques") else tr("Trois briques"), color = Neon.Magenta, help = Glossary.BRICK)
        Text(sectionsIntro(plan), style = MaterialTheme.typography.bodyMedium)
        (0 until plan.count).forEach { index ->
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SceneLetter(index)
                Column(Modifier.weight(1f)) {
                    Text("${plan.title(index)} · ${plan.role(index)}", style = MaterialTheme.typography.titleSmall)
                    val what = plan.contents(index).joinToString(com.pocketstudio.model.i18n.listComma()) { it.substringBefore(" (").substringBefore(" / ") }
                    Text(what.ifEmpty { tr("rien pour l'instant") }, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
            }
        }
        Text(tr("Le morceau : %s", songSummary(style, plan)), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("wizard_song"))
    }
}

/** The 303 in the summary: "Acid 303 · Saturée · 2 mesures", "ta ligne" when written on its step, or "pas utilisée". */
internal fun acidSummary(ui: WizardUi): String {
    val line = ui.acidPattern
    if (!ui.acidPlays || line == null) return tr("pas utilisée")
    val bars = (line.length + 15) / 16
    return listOfNotNull(
        com.pocketstudio.model.DefaultNames.ACID,
        ui.acidSoundName?.let { tr(it) },
        trCount(bars, "1 mesure", "%d mesures"),
        tr("ta ligne").takeIf { ui.acidNotes != null },
    ).joinToString(" · ")
}

/** How the sections build up: one after the other, then (club music) a Break before the last Drop; or a Montée before each Drop. */
internal fun sectionsIntro(plan: StarterWizard.ScenePlan): String = when {
    plan.form == StarterWizard.SongForm.Build && plan.hasBreak ->
        tr("Comme un vrai morceau de club : la Montée retire le kick et fait rouler la caisse claire, puis tout tombe d'un coup au Drop. Le Break fait une pause avant la dernière Montée.")
    plan.form == StarterWizard.SongForm.Build ->
        tr("Comme un vrai morceau de club : la Montée retire le kick et fait rouler la caisse claire, puis tout tombe d'un coup au Drop.")
    plan.form.sung && plan.hasBreak -> tr("Comme une vraie chanson : chaque partie ajoute des sons à celle d'avant, puis le Pont fait une pause sans kick ni basse avant le dernier Refrain.")
    plan.hasBreak && 3 in plan.parts[StarterWizard.Part.Bass].orEmpty() ->
        tr("Comme un vrai morceau de club : les sons s'empilent, puis le Break fait une pause sans kick avant le dernier Drop.")
    plan.hasBreak -> tr("Comme un vrai morceau de club : les sons s'empilent, puis le Break fait une pause sans kick ni basse avant le dernier Drop.")
    else -> tr("Comme une vraie chanson : chaque partie ajoute des sons à celle d'avant.")
}

/** "Joue dans Couplet et Refrain", after the letters of those sections: only sections [style]'s song has (T17-123). */
@Composable
private fun SceneBadge(scenes: Set<Int>, plan: StarterWizard.ScenePlan, style: StarterWizard.Style, inVariant: (com.pocketstudio.model.SongShape.Content) -> Boolean) {
    val played = StarterWizard.sectionsPlayed(style, plan, scenes, inVariant)
    if (played.isEmpty()) return
    // V2-408: the « Fin » is written over one of these sections, not one a line is put in.
    val all = scenes.size == plan.count || played.size == StarterWizard.songSectionTitles(style, plan).distinct().count { it != com.pocketstudio.model.Scene.sectionName("Fin") }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("wizard_scene_badge")) {
        // Remix testers (Sarah): « A C » meant nothing in the Mode simple; the line says the parts' names.
        if (!com.pocketstudio.app.settings.observedSettings().simpleMode) scenes.sorted().filter { plan.title(it) in played }.forEach { SceneLetter(it) }
        Text(
            if (all) tr("Joue dans toutes les parties") else tr("Joue dans %s", plan.sections(played)),
            style = MaterialTheme.typography.bodyMedium, color = sceneColor(scenes.min()), modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun sceneColor(index: Int) = when (index) {
    0 -> Neon.Cyan
    1 -> androidx.compose.ui.graphics.Color(0xFF5BB8F5)  // sky blue, apart from the accent and the "playing" green
    2 -> Neon.Magenta
    else -> Neon.Amber  // the Break
}

/** The scene's letter in a small square of its colour, as on the Morceau tab. */
@Composable
private fun SceneLetter(index: Int) {
    Box(Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(sceneColor(index).copy(alpha = 0.22f)).border(1.dp, sceneColor(index), RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center) {
        Text(StarterWizard.ScenePlan.NAMES[index], style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = sceneColor(index))
    }
}


/** The key's name, Do Ré Mi or C D E as the settings say. */
private fun keyName(root: Int) =
    com.pocketstudio.model.NoteNames.key(root, com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes)

/** V2-038: without a melody, an acid style loses its 303 line too, and its step: said where the choice is made and on the summary. */
@Composable
private fun NoAcidLine(style: StarterWizard.Style) {
    if (style.melody.acid != null) {
        Text(tr("Pas de ligne acide : l'Acid 303 restera libre pour la tienne."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

/** The feeling of the song: it picks the scale and the chords, so nothing can sound wrong. */
@Composable
private fun MoodStep(style: StarterWizard.Style, mood: StarterWizard.Mood?, packs: PacksUi, actions: WizardActions) {
    Text(
        tr("Quelle ambiance pour la mélodie ? Je choisis la gamme et les accords qui vont avec, et je verrouille le clavier sur cette gamme : impossible de jouer une fausse note, pas besoin de solfège."),
        style = MaterialTheme.typography.bodyMedium,
    )
    Text(tr("Touche une ambiance pour l'entendre : ses quatre accords, joués sur le rythme du style."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    var details by rememberSaveable { mutableStateOf(false) }
    StarterWizard.Mood.entries.forEach { m ->
        val selected = m == mood
        // Audit ultra tour 0 (seat a, « choix sans nom »): the card is the choice (named by its words), its
        // radio only shows it; a radio of its own was a second, nameless control for TalkBack.
        NeonCard(accent = if (selected) Neon.Cyan else Neon.Outline, modifier = Modifier.selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton) { actions.setMood(m) }.testTag("wizard_mood_${m.id}")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ListenButton(SoundRef.MoodDemo(m), { actions.preview(SoundRef.MoodDemo(m)) }, Modifier.testTag("wizard_mood_listen_${m.id}"), name = tr(m.label))
                Column(Modifier.weight(1f)) {
                    Text(tr(m.label), style = MaterialTheme.typography.titleMedium, color = if (selected) Neon.Cyan else Neon.TextPrimary)
                    Text(tr(m.description), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    // Lot 2: the scale and the chords' numerals only for whoever asks (« Gamme Fa phrygienne · accords i–i–i–II » scared beginners).
                    if (selected && details) {
                        Text(tr("Gamme %s %s · accords %s", keyName(style.melody.root), tr(StarterWizard.progressionOf(style, m).first.label).inSentence(), StarterWizard.chordsNamed(style, m, com.pocketstudio.app.settings.observedSettings().englishNotes)),
                            style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_mood_theory"))
                    }
                }
                RadioButton(selected = selected, onClick = null)
            }
        }
    }
    NeonCard(modifier = Modifier.selectable(mood == null, role = androidx.compose.ui.semantics.Role.RadioButton) { actions.setMood(null) }.testTag("wizard_mood_none")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("Pas de mélodie pour l'instant"), style = MaterialTheme.typography.titleMedium, color = if (mood == null) Neon.Cyan else Neon.TextPrimary)
                Text(tr("Juste la batterie : tu ajouteras les notes plus tard."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                NoAcidLine(style)
            }
            RadioButton(selected = mood == null, onClick = null)
        }
    }
    if (style.melody.mood == mood) Text(tr("C'est l'ambiance conseillée pour %s.", tr(style.name)), style = MaterialTheme.typography.bodySmall, color = Neon.Acid)
    if (mood != null) {
        TextButton(onClick = { details = !details }, modifier = Modifier.testTag("wizard_mood_details")) {
            Text(if (details) tr("Cacher la gamme et les accords") else tr("Pour les curieux : la gamme et les accords"))
        }
    }
    // V1-033: last, so that the card that comes with the list of packs pushes no mood away from the finger.
    StylePacks(style, packs, actions)
}

/**
 * Audit ultra round 1, n° 33 (seats C a, D b: « je voulais 30 s », the song made 3 min 12): the song's
 * length, chosen at the start, each choice with its duration at the style's tempo.
 */
@Composable
private fun LengthChoice(ui: WizardUi, style: StarterWizard.Style, actions: WizardActions) {
    NeonCard(modifier = Modifier.testTag("wizard_length")) {
        SectionLabel(tr("Durée du morceau"))
        // Lot UI-RESTES, CS-G1 (tour 13: « Court ~50 s / Complet ~5 min », nothing about 3 minutes): in techno and
        // bass music, whose whole song lasts 5 to 6 minutes, a middle « Moyen » of about 3.
        val lengths = if (com.pocketstudio.model.SongShape.isLong(style)) listOf(Length.Short, Length.Medium, Length.Full) else listOf(Length.Short, Length.Full)
        val chosen = when {
            ui.short -> Length.Short
            ui.medium && Length.Medium in lengths -> Length.Medium
            else -> Length.Full
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            lengths.forEach { length ->
                val selected = chosen == length
                val words = when (length) {
                    Length.Short -> tr("Court")
                    Length.Medium -> tr("Moyen")
                    Length.Full -> tr("Complet")
                }
                val time = ui.copy(short = length == Length.Short, medium = length == Length.Medium)
                    .let { u -> duration(StarterWizard.songSeconds(u.style ?: style, u.plan)) }
                NeonCard(
                    accent = if (selected) Neon.Cyan else Neon.Outline,
                    modifier = Modifier.weight(1f)
                        .selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton) {
                            if (length == Length.Medium) actions.setMedium() else actions.setShort(length == Length.Short)
                        }
                        .testTag(
                            when (length) {
                                Length.Short -> "wizard_length_short"
                                Length.Medium -> "wizard_length_medium"
                                Length.Full -> "wizard_length_full"
                            },
                        ),
                ) {
                    // T12-27a: a little smaller in big letters rather than « Comple/t ».
                    com.pocketstudio.ui.WholeWordsText(words, style = MaterialTheme.typography.titleMedium, color = if (selected) Neon.Cyan else Neon.TextPrimary, maxLines = 1)
                    Text(tr("environ %s", time), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
            }
        }
        // The club wording stays where it is true (intro, build, drop: the club form's short song), over its parts.
        if (chosen == Length.Short && style.form == StarterWizard.SongForm.Club) {
            Text(tr("Une intro, la montée et le moment fort : de quoi faire une vidéo ou essayer vite."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
        Text(
            when (chosen) {
                // ACID-ASSIST-1, DIALOG-118: « Court » names the very parts the short song will have, in the user's
                // language (the same summary as the song card), not one fixed club wording that rap or pop forms lack.
                Length.Short -> ui.copy(short = true, medium = false)
                    .let { u -> tr("Le morceau : %s", songSummary(u.style ?: style, u.plan)) }
                Length.Medium -> tr("Toutes les parties, sans les longues reprises.")
                Length.Full -> tr("Le morceau entier, avec ses parties qui reviennent, comme un vrai titre.")
            },
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
    }
}

/** The song lengths [LengthChoice] offers. */
private enum class Length { Short, Medium, Full }

/** What a part's [sound] is starred by: the kit's voice, the pack's file or the ready-made sound; null: a sound without a key. */
private fun partMark(sound: StarterWizard.PartSound, installed: List<com.pocketstudio.model.PackManifest>): SoundRef? {
    if (sound.multi != null) return null
    sound.kitVoice?.let { return SoundRef.Kit(it) }
    sound.packFile?.let { (id, file) -> return installed.firstOrNull { it.id == id }?.sounds?.firstOrNull { it.file == file }?.let { SoundRef.Pack(id, it) } }
    val ready = if (sound.plaits != null) com.pocketstudio.model.SoundLibrary.PLAITS else com.pocketstudio.model.SoundLibrary.SYNTH
    val name = sound.name.removeSuffix(" (Plaits)")
    return ready.firstOrNull { it.name == name }?.let { com.pocketstudio.app.sounds.presetMark(it) }
}

/** One melodic part: what it does, use it or not, and its sound from the library (heard on its first bar). */
@Composable
private fun PartStep(style: StarterWizard.Style, ui: WizardUi, packs: PacksUi, part: StarterWizard.Part, playing: SoundRef?, actions: WizardActions) {
    val row = ui.parts[part]
    if (ui.mood == null) {
        NeonCard {
            SectionLabel(tr(part.title))
            Text(tr("Tu as choisi « pas de mélodie » : cette piste ne sera pas créée. Reviens à l'étape Ambiance pour l'ajouter."),
                style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    NeonCard(modifier = Modifier.testTag("wizard_part_${part.id}")) {
        SectionLabel(tr(part.title), color = Neon.Magenta)
        Text(tr(part.explanation), style = MaterialTheme.typography.bodyLarge)
        partNotes(style, part, ui.plan).forEach { note ->
            Text(note, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = Neon.TextSecondary)
        }
        PlainWordsLines(part.explanation, style.melody.tips[part])
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Créer cette piste"), modifier = Modifier.weight(1f))
            Switch(checked = row?.enabled ?: false, onCheckedChange = { actions.setPartEnabled(part, it) }, modifier = Modifier.testTag("wizard_part_enabled").named(tr("Créer cette piste")))
        }
        ui.plan.parts[part]?.let { SceneBadge(it, ui.plan, style) { c -> part in c.parts } }
        // V2-186: a part of the style turned off: what it does to the song, said where it is turned off.
        if (row != null && !row.enabled && part in StarterWizard.defaultParts(style)) {
            Text(tr("Coupée : le morceau se fera sans cette piste."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_part_off"))
        }
        if (row != null && !row.enabled && part !in StarterWizard.defaultParts(style)) {
            Text(tr("Ne fait pas partie du style au départ : active-la si tu veux l'essayer."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("wizard_part_not_in_recipe"))
        }
    }
    if (row == null || !row.enabled) return
    val look = SoundLooks.of(part.categories.first())
    NeonCard {
        SectionLabel(tr("Choisis le son"), foldKey = "Choisis le son : ${part.id}")
        val sounds = StarterWizard.soundsFor(part, style, packs.installed)
        val listening = LocalListening.current
        val marks = LocalSoundMarks.current
        // As wide as the browsers' starred tiles: in two columns on a phone the ☆ left its line no room.
        TileGrid(sounds.size, minTileWidth = 260.dp) { i, m ->
            val sound = sounds[i]
            val ref = SoundRef.Melodic(part, sound)
            // T12-35: its ☆, the same mark as in the sound browsers (a multizone instrument has none there either).
            val mark = androidx.compose.runtime.remember(sound, packs.installed) { partMark(sound, packs.installed) }
            SoundTile(
                title = StarterWizard.shownLabel(sound.name), icon = if (listening.playing == ref) Icons.Filled.GraphicEq else look.icon, accent = look.color,
                selected = sound == row.sound, onClick = { actions.choosePartSound(part, sound) },
                subtitle = when {
                    listening.preparing == ref -> tr("Préparation…")
                    listening.playing == ref -> tr("En écoute…")
                    i == 0 && sound.name == style.melody.sound(part) -> tr("Conseillé")
                    sound.sampled != null -> tr("Sample d'un pack")
                    sound.plaits != null -> SoundLooks.describe(sound.plaits!!)
                    // Remix testers (Sarah): « Scie · 5 voix · te… » in the Mode simple; two everyday words instead.
                    com.pocketstudio.app.settings.observedSettings().simpleMode -> SoundLooks.describePlain(sound.synth)
                    else -> SoundLooks.describe(sound.synth)
                },
                wave = if (sound.sampled == null && sound.plaits == null) SoundLooks.waveOf(sound.synth) else null,
                modifier = m.testTag("wizard_part_sound_$i"),
                trailing = mark?.let {
                    {
                        val fav = keyOf(mark) in marks.favorites
                        IconButton(onClick = { marks.toggle(mark) }, modifier = Modifier.testTag("wizard_part_fav_$i")
                            .semantics { set(com.pocketstudio.ui.HelpAbout, listOf("wizard_part_fav_$i")) }) {
                            Icon(if (fav) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = if (fav) tr("Retirer des favoris") else tr("Ajouter aux favoris"),
                                tint = if (fav) androidx.compose.ui.graphics.Color(0xFFFFD54F) else Neon.TextSecondary)
                        }
                    }
                },
            )
        }
        Text(
            tr("Touche un son pour l'entendre avec la batterie et les pistes déjà choisies.") + " " +
                tr("Les sons des packs téléchargés sont en bas de la liste."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
    }
    if (part == StarterWizard.Part.Bass) BassGridCard(style, ui, actions)
}

/**
 * « Motifs de basse » (docs/hits/basses-qui-tapent.md § 4): the rolling basslines the bass can play
 * instead of the style's own line, the style's own grids first (« Conseillé »), each heard at once.
 */
@Composable
private fun BassGridCard(style: StarterWizard.Style, ui: WizardUi, actions: WizardActions) {
    // Without the power chord where the bass glides (it would slide root -> octave).
    val grids = com.pocketstudio.model.BassPatterns.offered(style)
    val advised = com.pocketstudio.model.BassPatterns.advised(style.id)
    NeonCard(modifier = Modifier.testTag("wizard_bass_grids")) {
        SectionLabel(tr("Motifs de basse"), foldKey = "Motifs de basse")
        TileGrid(grids.size + 1) { i, m ->
            val grid = grids.getOrNull(i - 1)
            SoundTile(
                title = if (grid == null) tr("Celui du style") else tr(grid.name),
                icon = Icons.Filled.GraphicEq, accent = Neon.Magenta,
                selected = ui.bassGrid == grid?.id, onClick = { actions.chooseBassGrid(grid?.id) },
                // A few plain words (one line on a phone's two columns); the advised ones are named below.
                subtitle = if (grid == null) tr("La recette") else tr(grid.description),
                modifier = m.testTag("wizard_bass_grid_$i"),
            )
        }
        Text(
            tr("Des lignes de basse « roulantes » : des notes courtes entre les coups de kick, qui galopent. Touche un motif pour l'entendre."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        val first = grids.filter { it.id in advised }
        if (first.isNotEmpty()) {
            Text(
                tr("Conseillés pour ce style : %s.", first.joinToString(com.pocketstudio.model.i18n.listComma()) { tr(it.name) }),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
        }
    }
}

/**
 * What the part does in [style], under its general explanation: the recipe's own word, else how
 * the lead plays (an arpeggio, only when it is one; else a written riff); and whether it is the
 * style's signature, heard in every section.
 */
internal fun partNotes(style: StarterWizard.Style, part: StarterWizard.Part, plan: StarterWizard.ScenePlan? = null): List<String> {
    val own = style.melody.tips[part]?.takeIf { it.isNotBlank() }?.let { styleTip(style, it) }
    val general = when {
        own != null -> own
        part == StarterWizard.Part.Lead && style.melody.leadPattern.isBlank() ->
            tr("Ici, c'est l'arpégiateur qui joue les notes des accords une par une : tu pourras changer sa vitesse ou l'arrêter plus tard, sur sa piste.")
        part == StarterWizard.Part.Lead -> tr("Un petit riff écrit pour ce style : tu pourras changer ses notes plus tard, sur sa piste.")
        else -> null
    }
    // « Every section » only when the song's plan really says so (a signature bass waits for the Groove, or the Drop).
    val everywhere = plan?.parts?.get(part)?.let { it.size == plan.count }
        ?: (part != StarterWizard.Part.Bass && part !in style.drop.parts)
    val signature = when {
        style.melody.signature != part -> null
        everywhere -> tr("C'est le son qui fait le style : il joue dans toutes les parties.")
        else -> tr("C'est le son qui fait le style.")
    }
    return listOfNotNull(general, signature)
}
