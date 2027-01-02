@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.acid

import com.pocketstudio.ui.pressScale
import kotlinx.coroutines.launch
import com.pocketstudio.app.learn.spot
import com.pocketstudio.model.i18n.tr

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.FlowRow
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.app.help.Glossary
import android.content.Context
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.TextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import com.pocketstudio.ui.aspectRatioAtMost
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.app.sounds.SoundBrowser
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.AcidSound
import com.pocketstudio.ui.Knob
import com.pocketstudio.ui.holding
import com.pocketstudio.ui.KnobColors
import com.pocketstudio.model.AcidStep
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.roundToInt

/** French (Do Ré Mi) or English (C D E) name, no octave, as most tabs found online use. */
fun noteName(midi: Int, english: Boolean): String = com.pocketstudio.model.NoteNames.pitchClass(midi, english)

/** The note naming the user picked, remembered on the phone. */
/** Note names follow Réglages › Notation (also switchable from the acid grid). */
private object Notation {
    fun isEnglish(context: Context) = com.pocketstudio.app.settings.SettingsStore.load(context).englishNotes
    fun setEnglish(context: Context, on: Boolean) = com.pocketstudio.app.settings.SettingsStore.update(context) { it.copy(englishNotes = on) }
}

private val SOUND_LABELS: List<String>
    get() = listOf(tr("Coupure"), tr("Résonance"), tr("Enveloppe"), tr("Déclin"), tr("Accent"), tr("Accordage"), tr("Onde (scie → carré)"), tr("Saturation"), tr("Volume"))

data class AcidActions(
    val togglePlay: () -> Unit = {},
    val generate: () -> Unit = {},
    val selectStep: (Int) -> Unit = {},
    val editStep: ((AcidStep) -> AcidStep) -> Unit = {},
    val toggleLock: () -> Unit = {},
    val setSound: (Int, Float) -> Unit = { _, _ -> },
    val shiftRoot: (Int) -> Unit = {},
    val setDensity: (Float) -> Unit = {},
    val setBars: (Int) -> Unit = {},
    val copyPage: (from: Int, to: Int) -> Unit = { _, _ -> },
    /** Automation recording on or off (the knobs turned while playing go into lanes). */
    val toggleRecord: () -> Unit = {},
    /** A finger on knob (or slider) [index] or off it: while held, its automation lane leaves it to the finger. */
    val holdSound: (Int, Boolean) -> Unit = { _, _ -> },
)

@Composable
fun AcidScreen(
    acid: AcidPattern,
    playing: Boolean,
    currentStep: Int,
    selected: Int,
    actions: AcidActions,
    modifier: Modifier = Modifier,
    /** Steps in a bar of the song (16 in 4/4): « 1 mesure » and the pages are the song's bars. */
    stepsPerBar: Int = AcidPattern.STEPS_PER_PAGE,
    browser: SoundBrowserUi? = null,
    /** The acid line's effects, in a card under its sound (null: none shown). */
    effects: com.pocketstudio.app.mixer.EffectsUi? = null,
    /** Knob gestures are being recorded into automation lanes. */
    recording: Boolean = false,
    /** The knobs ([AcidSound.values] indices) an automation lane moves: a line under them says so. */
    automated: Set<Int> = emptySet(),
    /** « Voir le potard » from an automation lane: this knob is shown and lit for a moment, then [onFocused]. */
    focusKnob: Int? = null,
    onFocused: () -> Unit = {},
    /** « ● Enregistrer » the knobs' moves, right above them (the record bar, given by the app). */
    record: (@Composable () -> Unit)? = null,
    /** The Mode simple: its everyday words (« Écris-moi une ligne », « Case 3 », « Plus fort », « Glisse »), no automation chip. */
    simple: Boolean = false,
) {
    val context = LocalContext.current
    val settings by com.pocketstudio.app.settings.SettingsStore.state.collectAsState()
    val english = settings.englishNotes
    val setEnglish: (Boolean) -> Unit = { Notation.setEnglish(context, it) }
    // Lot écrans-1214, A1: a new line written, the page goes down to the grid by itself (the notes seen, no scroll).
    val gridBring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // P-11, V2-398: where the card is taller than the page, its cells come before its title.
    val cellsBring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val generate: () -> Unit = {
        // C18T-N11: while the tutorial asks for a line, this button writes that one (an invented one was refused).
        val lesson = com.pocketstudio.app.tuto.TutoAcidLine.takeIf { com.pocketstudio.app.tuto.TutoHints.active }
        // P-11, S-n11-4: the step done, the line it replaces is said first.
        val again = lesson?.again
        lesson?.write?.invoke() ?: if (again != null) again(actions.generate) else actions.generate()
        scope.launch { kotlinx.coroutines.delay(150); gridBring.bringIntoView(); cellsBring.bringIntoView() }
    }
    // C18T-29, V1-119: a 303 step of the tutorial has its cells to write by hand: « Y aller » rings them (not the
    // generator over the page) and brings them in sight.
    val toWrite = com.pocketstudio.app.tuto.TutoHints.active && !com.pocketstudio.app.tuto.TutoHints.acid.isNullOrEmpty()
    // P-11, S-n11-2: while the button writes the line asked, the lesson's ring is on it; on the cells once it does not.
    val ringGrid = toWrite && com.pocketstudio.app.tuto.TutoAcidLine.write == null
    androidx.compose.runtime.LaunchedEffect(toWrite, com.pocketstudio.app.tuto.TutoHints.arrivals) {
        if (toWrite) { kotlinx.coroutines.delay(150); gridBring.bringIntoView(); cellsBring.bringIntoView() }
    }
    // T17-04: the touched step's « Accent », « Slide » and « Note » opened under the screen's edge: the page comes to them.
    // Never while the tutorial waits for steps on the grid (it would move under the finger).
    val marksBring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // V2-112: once the finger has left the page alone for a moment, and once a visit; never under a finger put back.
    val rest = remember(scope) { FingerRest(scope, GRID_REST_MS) }
    var marksShown by remember { mutableStateOf(false) }
    val gridActions = actions.copy(selectStep = { step ->
        actions.selectStep(step)
        if (!toWrite && !marksShown) rest.then {
            marksShown = true
            marksBring.bringIntoView()
        }
    })
    Column(modifier.fillMaxSize().testTag("acid").restWatched(rest)) {
    // Lot C18T-48 (V1-092: « « Génère-moi un pattern » reste visible en entier à l'écran pendant que je règle la 303. »):
    // over the page that scrolls, not in it. At the top: the tutorial's card stands at the bottom.
    // At least 56 dp, taller when the words need two lines (a big interface size): never « pattern » cut.
    // ▶ is the top bar's (one transport for the whole app): here, the generator alone.
    Button(
        onClick = generate,
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp).pressScale().fillMaxWidth().heightIn(min = 56.dp).then(if (ringGrid) Modifier else Modifier.spot("acid_generate", tr("Nouvelle ligne"))).testTag("acid_generate"),
        shape = RoundedCornerShape(10.dp),
    ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
        com.pocketstudio.ui.WholeWordsText(
            if (simple) tr("Écris-moi une ligne") else tr("Génère-moi un pattern"), Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.titleSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2,
        )
    }
    // On a tablet the line (generator and steps) on the left; the chosen step and the sound on the right.
    com.pocketstudio.ui.AdaptivePanes(Modifier.weight(1f), first = {
        AcidTitle(simple)
        NeonCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (simple) tr("Nombre de notes") else tr("Densité"), Modifier.weight(1f))
                // Bold: the first line of its card now, on the lightest of its shade (4.37:1; AA asks 3:1 of bold words this size).
                Text(com.pocketstudio.model.i18n.percent((acid.density * 100).roundToInt()), style = MonoStyle.copy(fontWeight = FontWeight.Bold), color = Neon.Cyan)
            }
            ProSlider(value = acid.density, onValueChange = actions.setDensity, label = if (simple) tr("Nombre de notes") else tr("Densité"), valueText = com.pocketstudio.model.i18n.percent((acid.density * 100).roundToInt()),
                modifier = Modifier.touchedTwice { actions.setDensity(AcidPattern().density) })
        }
        StepGrid(acid, playing, currentStep, selected, gridActions, english, setEnglish, simple, stepsPerBar = stepsPerBar, rows = Modifier.bringIntoViewRequester(cellsBring), modifier =
            Modifier.bringIntoViewRequester(gridBring).then(if (ringGrid) Modifier.spot("acid_generate", tr("Nouvelle ligne")) else Modifier))
    }, second = {
        StepEditor(acid, selected, actions, english, simple, Modifier.bringIntoViewRequester(marksBring), stepsPerBar)
        record?.invoke()
        SoundCard(acid, actions, browser, recording, automated, focusKnob, onFocused, simple, playing)
        effects?.let { com.pocketstudio.app.mixer.EffectsCard(it) }
    })
    }
}

@Composable
private fun StepGrid(
    acid: AcidPattern,
    playing: Boolean,
    currentStep: Int,
    selected: Int,
    actions: AcidActions,
    english: Boolean,
    setEnglish: (Boolean) -> Unit,
    simple: Boolean = false,
    /** Steps in a bar of the song: 12 in 3/4, 16 in 4/4, 20 in 5/4. */
    stepsPerBar: Int = AcidPattern.STEPS_PER_PAGE,
    /** On each row of cells (what comes into sight first). */
    rows: Modifier = Modifier,
    modifier: Modifier = Modifier,
) = com.pocketstudio.ui.LeftToRight {
    val playStep = if (currentStep >= 0) currentStep % acid.length else -1
    val pages = (acid.length + stepsPerBar - 1) / stepsPerBar
    var page by rememberSaveable { mutableIntStateOf(0) }
    var follow by rememberSaveable { mutableStateOf(true) }
    if (page >= pages) page = 0
    // While playing, the grid shows the bar being heard (unless the user picked one).
    val shown = if (playing && follow && playStep >= 0) playStep / stepsPerBar else page
    // C18T-N11: what is left to empty is in another bar only, this one is as asked: that bar is shown (its cross seen).
    val erase = if (com.pocketstudio.app.tuto.TutoHints.active) com.pocketstudio.app.tuto.TutoAcidLine.erase.filter { it < acid.length && acid.steps[it].gate } else emptyList()
    val hints = com.pocketstudio.app.tuto.TutoHints.acid.orEmpty()
    androidx.compose.runtime.LaunchedEffect(erase, acid.steps, hints) {
        val bar = shown * stepsPerBar until (shown + 1) * stepsPerBar
        if (erase.isEmpty() || erase.any { it in bar } || hints.any { (i, h) -> i in bar && toWriteAt(acid.steps[i], h) }) return@LaunchedEffect
        page = erase.min() / stepsPerBar
        follow = false
    }
    val chipColors = pillColors()
    NeonCard(modifier) {
        // Tour 11, mo20 (« LIGNE DE / BASSE · BASE / DO » beside the chip at Taille 130 %): the title stays on one line.
        // Where it and the notation chip cannot share one, the title keeps the line (cut at its « · » when even alone
        // it would wrap) and the root's name goes below, beside the chip.
        val title = tr("Ligne de basse · base %s", noteName(acid.root, english))
        val notation: @Composable () -> Unit = {
            FilterChip(
                selected = english, onClick = { setEnglish(!english) },
                label = { Text(if (english) "C D E" else tr("Do Ré Mi")) },
                colors = chipColors,
                modifier = Modifier.testTag("acid_notation"),
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val chipText = if (english) "C D E" else tr("Do Ré Mi")
            val titleRoom = maxWidth - titleExtras()
            when {
                titleFits(title, titleRoom - (textWidth(chipText, MaterialTheme.typography.labelLarge) + CHIP_EXTRAS)) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel(title, Modifier.weight(1f), help = Glossary.ACID, foldKey = "Ligne de basse")
                        notation()
                    }
                else -> Column {
                    val cut = title.indexOf(" · ")
                    val whole = cut < 0 || titleFits(title, titleRoom)
                    SectionLabel(if (whole) title else title.substring(0, cut), help = Glossary.ACID, foldKey = "Ligne de basse")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (whole) "" else title.substring(cut + 3), Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                        )
                        notation()
                    }
                }
            }
        }
        // P-11, V2-398: the whole line's base note, near the line's title (it was under the step's own settings).
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Note de base"), Modifier.weight(1f))
            IconButton(enabled = acid.root > AcidPattern.ROOTS.first, onClick = { actions.shiftRoot(-1) }) { Icon(Icons.Filled.Remove, contentDescription = tr("Base plus grave")) }
            Text(noteName(acid.root, english), Modifier.testTag("acid_root"), style = MonoStyle, color = Neon.Cyan)
            IconButton(enabled = acid.root < AcidPattern.ROOTS.last, onClick = { actions.shiftRoot(1) }) { Icon(Icons.Filled.Add, contentDescription = tr("Base plus aiguë")) }
        }
        // mo20: the lengths and the bars wrap to a second line rather than hide past the card's edge.
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Longueur"), style = MaterialTheme.typography.bodySmall)
            // The lengths the line can hold (128 steps): no 8 bars in 5/4.
            AcidPattern.LENGTHS_IN_BARS.filter { it * stepsPerBar <= AcidPattern.MAX_STEPS }.forEach { bars ->
                FilterChip(
                    selected = acid.length == bars * stepsPerBar,
                    onClick = { actions.setBars(bars) },
                    label = { Text(if (bars == 1) tr("1 mesure") else "$bars") },
                    colors = chipColors,
                    modifier = Modifier.testTag("acid_bars_$bars"),
                )
            }
        }
        if (pages > 1) {
            FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Mesure"), style = MaterialTheme.typography.bodySmall)
                for (p in 0 until pages) {
                    FilterChip(
                        selected = shown == p,
                        onClick = { page = p; follow = false },
                        label = { Text("${p + 1}") },
                        colors = chipColors,
                        modifier = Modifier.testTag("acid_page_$p"),
                    )
                }
                FilterChip(selected = follow, onClick = { follow = !follow }, label = { Text(tr("Suivre")) }, colors = chipColors)
                // V1-154: the bar copied to is the one shown next.
                val target = (shown + 1) % pages
                TextButton(onClick = { actions.copyPage(shown, target); page = target; follow = false }, modifier = Modifier.testTag("acid_copy_page")) {
                    Text(tr("Copier → %d", target + 1))
                }
            }
        }
        for (row in 0 until (stepsPerBar + 7) / 8) {
            Row(rows, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (col in 0 until 8) {
                    val i = shown * stepsPerBar + row * 8 + col
                    // Past the bar, or past the line: an empty place, the cells keep their width.
                    if (row * 8 + col >= stepsPerBar || i >= acid.length) {
                        Spacer(Modifier.weight(1f))
                        continue
                    }
                    val hint = com.pocketstudio.app.tuto.TutoHints.acid?.get(i)
                    // C18T-N11: a note the tutorial's line leaves silent: crossed out as in Rythme, a touch empties its cell.
                    val crossed = com.pocketstudio.app.tuto.TutoHints.active && i in com.pocketstudio.app.tuto.TutoAcidLine.erase && acid.steps[i].gate
                    // P-11, V2-282: and a note to write is said so.
                    val marked = if (crossed) tr("barré : à enlever") else if (hint != null && toWriteAt(acid.steps[i], hint)) tr("en pointillé : à écrire") else null
                    AcidStepCell(
                        acid, i, english, selected = i == selected, playing = i == playStep,
                        hint = hint, crossed = crossed,
                        modifier = Modifier.weight(1f).then(if (marked != null) Modifier.semantics { stateDescription = marked } else Modifier).combinedClickable(
                            // Lot C18T-48 (V1-026): the visit's « Appui long sur un pas : plus fort ou plus doux », its note kept.
                            onLongClickLabel = if (simple) tr("Plus fort") else tr("Accent"),
                            onLongClick = {
                                actions.selectStep(i)
                                // V2-017: a silence kept (« Verrou ») does not start to play.
                                if (acid.steps[i].gate || hint != null || i !in acid.locked) actions.editStep(::accentSwitched)
                            },
                        ) {
                            actions.selectStep(i)
                            if (crossed) actions.editStep { it.copy(gate = false) }
                            // V2-017: a step kept (« Verrou ») is only chosen by a touch; the tutorial's own step still gets its note.
                            else if (hint != null || i !in acid.locked) acidCellTap(acid.steps[i], hint)?.let { now -> actions.editStep { now } }
                        }.testTag("acid_step_$i"),
                    )
                }
            }
        }
        Text(
            // P-11, S-n11-8: a crossed cell is emptied by a touch, not changed: said while the lesson crosses some.
            (if (simple && erase.isNotEmpty()) tr("Touche une case barrée pour la vider, une autre pour la changer. Couleur pleine = plus fort, ⌒ = la note glisse vers la suivante, – = silence.")
            else if (simple) tr("Touche une case pour la changer. Couleur pleine = plus fort, ⌒ = la note glisse vers la suivante, – = silence.")
            else (if (erase.isEmpty()) "" else tr("Touche une case barrée pour la vider.") + " ") + tr("Touche un pas pour le modifier. Couleur pleine = accent, ⌒ = slide, ↑ = octave au-dessus (Up), ↓ = en dessous (Down), – = silence, 🔒 = gardé par le générateur.")) + " " + tr("Appui long : plus fort ou plus doux.") + " " +
                // P-11, V2-174: « ↑ » and « ↑↑ » stood in the cells without a word.
                if (simple) tr("↑ = la même note plus aiguë (une octave), ↑↑ = encore plus aiguë (deux octaves), ↓ = plus grave.")
                else tr("↑↑ = deux octaves au-dessus."),
            style = MaterialTheme.typography.bodySmall,
            color = Neon.TextSecondary,
        )
    }
}

/**
 * Tour 9, F040 (t9-01): what a touch on 303 cell [step] makes of it (null: kept, only selected).
 * A cell the tutorial points at ([hint]) gets its note, then keeps it; a silent cell gets a note
 * (the one the keys below last gave it); a note goes to the next one up, back to the root after
 * the octave (CMA-27: « Quand je touche une case de la 303, sa note change. »). Silence is the
 * editor's « Note » below.
 */
internal fun acidCellTap(step: AcidStep, hint: AcidStep?): AcidStep? = when {
    hint != null -> hint.takeIf { step != it }
    !step.gate -> step.copy(gate = true)
    else -> step.copy(note = if (step.note >= 12) 0 else step.note + 1)
}

/**
 * Lot C18T-48: the accent switched, by a long press or its chip. Put on a silent step it makes it play; taken off, a
 * silent step stays silent (C18-notes-10: « enlever l'accent ou le slide d'un pas muet le laisse muet. »).
 */
internal fun accentSwitched(step: AcidStep): AcidStep = step.copy(accent = !step.accent, gate = step.gate || !step.accent)

/** The slide switched, as [accentSwitched]. */
internal fun slideSwitched(step: AcidStep): AcidStep = step.copy(slide = !step.slide, gate = step.gate || !step.slide)

/** The dashed edge of a cell the tutorial asks (P-11, V2-282), inside its rounded corners. */
private fun Modifier.dashedEdge(color: Color): Modifier = drawWithContent {
    drawContent()
    val wide = 2.dp.toPx()
    val dash = 4.dp.toPx()
    drawRoundRect(
        color,
        topLeft = androidx.compose.ui.geometry.Offset(wide / 2, wide / 2),
        size = androidx.compose.ui.geometry.Size(size.width - wide, size.height - wide),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(wide, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
    )
}

/** Whether step [s] is not yet the one the tutorial asks there ([hint]). */
private fun toWriteAt(s: AcidStep, hint: AcidStep): Boolean =
    !s.gate || s.note + 12 * s.octave != hint.note + 12 * hint.octave || s.accent != hint.accent || s.slide != hint.slide

/**
 * One step of the 303 line, as the Acide tab and the assistant draw it: its note's name (– for a
 * rest), full colour for an accent, ↑ ↓ for its octave, ⌒ for a slide, 🔒 when the generator keeps
 * it; a thicker edge when [selected] or [playing]; [crossed]: a note the tutorial asks to take away. [modifier] carries its size and its touches.
 */
@Composable
fun AcidStepCell(acid: AcidPattern, index: Int, english: Boolean, modifier: Modifier = Modifier, selected: Boolean = false, playing: Boolean = false, hint: com.pocketstudio.model.AcidStep? = null, crossed: Boolean = false) {
    val s = acid.steps[index]
    // The tutorial's step to write here (its note, accent, slide), while it is not written so: dashed in amber, its note shown.
    val todo = hint?.takeIf { toWriteAt(s, it) }
    val fill = when {
        !s.gate -> Neon.Surface
        s.accent -> Neon.Cyan
        else -> Neon.Cyan.copy(alpha = 0.45f)
    }
    Box(
        modifier = Modifier
            // Capped on a wide pane (tablet): the two rows of steps stay compact.
            .aspectRatioAtMost(0.7f, 76.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(fill)
            .then(
                // P-11, V2-282: a note to write is dashed, told at a glance from those written (chosen or played, its dashes stay).
                if (todo != null) Modifier.dashedEdge(if (playing) Neon.TextPrimary else if (selected) Neon.Magenta else Neon.Amber)
                else Modifier.border(
                    width = if (selected || playing) 2.dp else 1.dp,
                    color = when {
                        playing -> Neon.TextPrimary
                        selected -> Neon.Magenta
                        else -> Neon.Outline
                    },
                    shape = RoundedCornerShape(6.dp),
                ),
            )
            .then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        // Lot C18T-48 (V1-134: « Dans la grille Acid 303, chaque texte tient dans sa case, sur une seule ligne. »): each
        // text on one line, smaller when its share of the cell is short (« ↑↑⌒🔒 » took two lines, big letters left the cell).
        Column(Modifier.padding(horizontal = 1.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val line = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp, lineHeight = 1.2.em, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            @Composable
            fun CellText(text: String, size: androidx.compose.ui.unit.TextUnit, color: androidx.compose.ui.graphics.Color, m: Modifier = Modifier, weight: FontWeight? = null) =
                androidx.compose.foundation.text.BasicText(
                    text, m.weight(1f, fill = false), style = line.copy(color = color, fontSize = size, fontWeight = weight), maxLines = 1, softWrap = false,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(5.sp, size),
                )
            if (todo != null && !s.gate) CellText(
                noteName(acid.root + todo.note, english) + (if (todo.accent) "!" else "") + (if (todo.slide) "⌒" else "") +
                    (if (todo.octave > 0) "↑".repeat(todo.octave) else if (todo.octave < 0) "↓" else ""),
                11.sp, Neon.Amber, Modifier.testTag("tuto_acid_hint"),
            ) else CellText(
                if (s.gate) noteName(acid.root + s.note, english) else "–",
                12.sp, if (s.gate && s.accent) Neon.Background else Neon.TextPrimary, weight = FontWeight.Bold,
            )
            val marks = buildString {
                if (s.gate && s.octave > 0) append("↑".repeat(s.octave))
                if (s.gate && s.octave < 0) append("↓")
                if (s.gate && s.slide) append("⌒")
                if (index in acid.locked) append("🔒")
            }
            if (marks.isNotEmpty()) CellText(marks, 11.sp, if (s.gate && s.accent) Neon.Background else Neon.TextSecondary)
        }
        if (crossed) Box(Modifier.matchParentSize()) { com.pocketstudio.app.tuto.TutoEraseCell() }
    }
}

/** How long the grid is left alone after a touch before the page may come to the step's buttons (V2-112). */
private const val GRID_REST_MS = 500L

/**
 * V2-112: what the page does by itself once the finger has left it alone for [restMs]. A finger put down again
 * anywhere on the page gives it up: the page never moves under it, nor after it went elsewhere.
 */
internal class FingerRest(private val scope: kotlinx.coroutines.CoroutineScope, private val restMs: Long) {
    private var held = false
    private var next: (suspend () -> Unit)? = null
    private var job: kotlinx.coroutines.Job? = null

    /** [act] once at rest; null: nothing more to do. */
    fun then(act: (suspend () -> Unit)?) {
        next = act
        restart()
    }

    fun down() {
        held = true
        then(null)
    }

    fun up() {
        held = false
        restart()
    }

    private fun restart() {
        job?.cancel()
        val act = next ?: return
        if (!held) job = scope.launch {
            kotlinx.coroutines.delay(restMs)
            next = null
            act()
        }
    }
}

/** Tells [rest] of every finger on this page, taking no touch from it. */
internal fun Modifier.restWatched(rest: FingerRest): Modifier = pointerInput(rest) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        rest.down()
        try {
            do { val event = awaitPointerEvent(PointerEventPass.Final) } while (event.changes.any { it.pressed })
        } finally {
            rest.up()
        }
    }
}

/**
 * V2-023: two quick touches at the same place on a slider put its setting back ([back]), as on the Panel's knobs.
 * Read after the slider itself (final pass), whose own touch would set the value again.
 */
private fun Modifier.touchedTwice(back: () -> Unit): Modifier = composed {
    val latest by androidx.compose.runtime.rememberUpdatedState(back)
    pointerInput(Unit) {
        var lastUp = 0L
        var lastAt: androidx.compose.ui.geometry.Offset? = null
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
            val before = lastAt
            lastAt = null
            val second = before != null && down.uptimeMillis - lastUp <= viewConfiguration.doubleTapTimeoutMillis &&
                (down.position - before).getDistance() <= 24.dp.toPx()
            var still = true
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Final)
                if (event.changes.size > 1 || (event.changes[0].position - down.position).getDistance() > viewConfiguration.touchSlop) still = false
                if (event.changes.none { it.pressed }) {
                    val up = event.changes[0]
                    if (still && up.uptimeMillis - down.uptimeMillis < viewConfiguration.longPressTimeoutMillis) {
                        if (second) latest() else { lastUp = up.uptimeMillis; lastAt = down.position }
                    }
                    break
                }
            }
        }
    }
}

@Composable
private fun StepEditor(acid: AcidPattern, index: Int, actions: AcidActions, english: Boolean, simple: Boolean = false, marksModifier: Modifier = Modifier, stepsPerBar: Int = AcidPattern.STEPS_PER_PAGE) {
    val s = acid.steps[index]
    val chipColors = pillColors()
    NeonCard(accent = Neon.Magenta) {
        // T18-12: these buttons wrap: in big text on a small screen « Verrou » and « Slide » broke letter by letter.
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // P-11, V2-214: « Pas 19 » is nowhere on a grid of sixteen: its bar, and its number there.
            val (bar, step) = index / stepsPerBar + 1 to index % stepsPerBar + 1
            SectionLabel(
                if (simple) tr("Mesure %1\$d · case %2\$d", bar, step) else tr("Mesure %1\$d · pas %2\$d", bar, step), Modifier.weight(1f),
                color = Neon.Magenta, help = Glossary.ACID_STEP, foldKey = "Pas de la basse acide",
            )
            FilterChip(
                selected = index in acid.locked,
                onClick = actions.toggleLock,
                label = { Text(if (simple) tr("Garder") else tr("Verrou")) },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                colors = chipColors,
            )
        }
        Text(
            if (s.gate) noteName(acid.root + s.note, english) + octaveMark(s.octave) else tr("Silence"),
            style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            color = if (s.gate) Neon.Cyan else Neon.TextSecondary,
        )
        // Any of the 12 notes in one tap; the octave (Up / Down) is set below.
        NoteKeys(
            selected = if (s.gate) Math.floorMod(acid.root + s.note, 12) else -1,
            english = english,
            onPick = { pc -> actions.editStep { it.copy(note = Math.floorMod(pc - acid.root, 12), gate = true) } },
        )
        FlowRow(marksModifier.testTag("acid_step_marks"), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = s.gate, onClick = { actions.editStep { it.copy(gate = !it.gate) } }, label = { Text(tr("Note")) }, colors = chipColors)
            FilterChip(selected = s.accent, onClick = { actions.editStep(::accentSwitched) }, label = { Text(if (simple) tr("Plus fort") else tr("Accent")) }, colors = chipColors)
            FilterChip(selected = s.slide, onClick = { actions.editStep(::slideSwitched) }, label = { Text(if (simple) tr("Glisse") else tr("Slide")) }, colors = chipColors)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (simple) tr("Octave") else tr("Octave (Down ↓ / Up ↑)"), Modifier.weight(1f))
            // Lot C18T-48 (C18-notes-09 and 11): at its end, a button that would do nothing is grey.
            IconButton(enabled = s.octave > AcidStep.OCTAVES.first, onClick = { actions.editStep { it.copy(octave = (it.octave - 1).coerceIn(AcidStep.OCTAVES), gate = true) } }) {
                Icon(Icons.Filled.Remove, contentDescription = tr("Octave plus bas"))
            }
            Text(if (s.octave > 0) "+${s.octave}" else "${s.octave}", style = MonoStyle, color = Neon.Cyan)
            IconButton(enabled = s.octave < AcidStep.OCTAVES.last, onClick = { actions.editStep { it.copy(octave = (it.octave + 1).coerceIn(AcidStep.OCTAVES), gate = true) } }) {
                Icon(Icons.Filled.Add, contentDescription = tr("Octave plus haut"))
            }
        }
    }
}

@Composable
private fun SoundCard(
    acid: AcidPattern, actions: AcidActions, browser: SoundBrowserUi?, recording: Boolean = false, automated: Set<Int> = emptySet(),
    focus: Int? = null, onFocused: () -> Unit = {}, simple: Boolean = false, playing: Boolean = false,
) {
    val values = acid.sound.values()
    val context = LocalContext.current
    var sliders by remember { mutableStateOf(SoundView.sliders(context)) }
    // Sent here to see a knob: the card opens, comes into view, the knob lights up for a while.
    val glow = rememberFocusPulse(focus != null)
    val amber = Neon.Amber
    val bring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val folds = com.pocketstudio.ui.LocalFoldStore.current
    val done by androidx.compose.runtime.rememberUpdatedState(onFocused)
    androidx.compose.runtime.LaunchedEffect(focus) {
        if (focus == null) return@LaunchedEffect
        folds.setFolded(SOUND_FOLD, false)
        kotlinx.coroutines.delay(150)
        bring.bringIntoView()
        kotlinx.coroutines.delay(FOCUS_MS)
        done()
    }
    NeonCard(Modifier.bringIntoViewRequester(bring)) {
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionLabel(tr("Son"), Modifier.weight(1f), help = Glossary.FILTER, foldKey = SOUND_FOLD)
            listOf(false to tr("Panneau"), true to tr("Curseurs")).forEach { (mode, label) ->
                FilterChip(
                    selected = sliders == mode,
                    onClick = { sliders = mode; SoundView.setSliders(context, mode) },
                    label = { Text(label) },
                    modifier = Modifier.testTag(if (mode) "acid_view_sliders" else "acid_view_panel"),
                )
            }
        }
        // C18T-75 (C18-rythme-381): a knob turned is no ready-made sound any more: the list keeps its folder, the knobs their place.
        browser?.let { SoundBrowser(com.pocketstudio.app.synth.steadyFamily(it)) }
        // The knobs' moves recorded into automation lanes (the Mixer's Automation card shows them): the full mode's.
        // P-11, V2-181: the chip says what it records (the bar's ● records the playing); its words take the whole width.
        if (!simple) Column {
            FilterChip(
                selected = recording, onClick = actions.toggleRecord,
                label = { Text(tr("Enregistrer les mouvements de réglage")) },
                leadingIcon = { Icon(Icons.Filled.FiberManualRecord, contentDescription = null, tint = if (recording) Neon.Red else Neon.TextSecondary) },
                colors = com.pocketstudio.ui.pillColors(Neon.Red),
                modifier = Modifier.testTag("acid_record"),
            )
            Text(
                when {
                    // P-11, V2-178: it plays already: only the knob is left to turn.
                    recording && playing -> tr("Tourne un bouton : son mouvement s'enregistre (Mix › Courbes).")
                    recording -> tr("Lance la lecture et tourne un bouton : son mouvement s'enregistre (Mix › Courbes).")
                    else -> tr("Enregistre tes mouvements de bouton pendant la lecture.")
                },
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
        }
        if (!sliders) {
            Panel303(values, actions.setSound, actions.holdSound, focus)
            AutomatedHint(automated)
            return@NeonCard
        }
        // Two columns of sliders when the card is wide (tablet).
        com.pocketstudio.ui.AdaptiveColumns(SOUND_LABELS.mapIndexed { i, label ->
            @Composable {
                Row(Modifier.fillMaxWidth().then(if (i == focus) Modifier.focusGlow(glow, amber) else Modifier), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (i == focus) Neon.Amber else Neon.TextPrimary)
                    // P-11, V2-177: as on the panel (the tuning in semitones, the wave by its name).
                    Text(knobText(i, values[i]), style = MonoStyle, color = Neon.Cyan)
                }
                ProSlider(
                    value = values[i],
                    onValueChange = { actions.setSound(i, it) },
                    label = label, valueText = knobText(i, values[i]),
                    modifier = Modifier.holding { actions.holdSound(i, it) }.touchedTwice { actions.setSound(i, AcidSound().values()[i]) }.testTag("acid_sound_$i"),
                )
            }
        }, minCellWidth = 240.dp)
        // P-11, V2-179: two touches put the factory's value back, not the sound's: said, as under the panel.
        Text(tr("Deux touchers sur un curseur : réglage d'usine."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        AutomatedHint(automated)
    }
}

/**
 * Under the 303's controls when an automation lane moves some of them: why they move on their
 * own during the song, and how to take one back (a finger on it).
 */
@Composable
private fun AutomatedHint(automated: Set<Int>) {
    if (automated.isEmpty()) return
    val names = automated.sorted().mapNotNull { SOUND_LABELS.getOrNull(it) }.joinToString(", ")
    Text(
        tr("Bouge tout seul (courbe) : %s. Garde le doigt dessus pour le reprendre.", names),
        style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("acid_automated"),
    )
}

/** Remembers whether the 303's sound shows as the knob panel (default) or as sliders. */
private object SoundView {
    private const val KEY = "acid_sliders"
    fun sliders(context: Context) = context.getSharedPreferences("ui", Context.MODE_PRIVATE).getBoolean(KEY, false)
    fun setSliders(context: Context, on: Boolean) =
        context.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putBoolean(KEY, on).apply()
}

// Knob layout of the panel, in rows (AcidSound value indices): the filter first, then the rest.
private val PANEL_ROWS = listOf(listOf(0, 1, 2, 3, 4), listOf(5, 6, 7, 8))
private val PANEL_LABELS: List<String>
    get() = listOf(tr("Coupure"), tr("Réso."), tr("Env."), tr("Déclin"), tr("Accent"), tr("Accordage"), tr("Onde"), tr("Satur."), tr("Volume"))

/** The Acide tab's sound card, folded and opened by its title. */
private const val SOUND_FOLD = "Son acide"

/** How long a knob shown from an automation lane stays lit. */
private const val FOCUS_MS = 4000L

/** The breathing of a knob shown from an automation lane (read when drawn); nothing runs unless [active]. */
@Composable
internal fun rememberFocusPulse(active: Boolean): androidx.compose.runtime.State<Float> {
    if (!active) return remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    // Tour 10, ANIM-5: the breath steps on the shared grid of what moves (an infinite transition asked for every frame).
    val ms = com.pocketstudio.ui.rememberMovingMillis()
    return remember { androidx.compose.runtime.derivedStateOf { com.pocketstudio.ui.movingBreath(ms.value, 600, 0.35f, 1f) } }
}

/** A knob (or slider) shown from an automation lane: an amber ring that breathes ([pulse]) around it. */
private fun Modifier.focusGlow(pulse: androidx.compose.runtime.State<Float>, amber: androidx.compose.ui.graphics.Color): Modifier =
    drawWithContent {
        drawContent()
        val w = 2.5.dp.toPx()
        drawRoundRect(
            amber.copy(alpha = pulse.value), topLeft = androidx.compose.ui.geometry.Offset(w / 2, w / 2),
            size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(w),
        )
    }

/** The 303's sound as two compact rows of knobs; [focus]: the one shown from an automation lane, lit. */
@Composable
internal fun Panel303(values: List<Float>, setSound: (Int, Float) -> Unit, hold: (Int, Boolean) -> Unit = { _, _ -> }, focus: Int? = null) {
    val glow = rememberFocusPulse(focus != null)
    val amber = Neon.Amber
    val defaults = AcidSound().values()
    val knobColors = KnobColors(
        cap = Neon.SurfaceHigh, capEdge = Neon.Outline, pointer = Neon.TextPrimary,
        track = Neon.Outline, value = Neon.Cyan, label = Neon.TextSecondary,
    )
    Column(Modifier.fillMaxWidth().testTag("acid_panel"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PANEL_ROWS.forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { i ->
                    Knob(
                        value = values[i],
                        onValueChange = { setSound(i, it) },
                        label = PANEL_LABELS[i],
                        default = defaults[i],
                        size = 44.dp,
                        colors = knobColors,
                        valueText = knobText(i, values[i]),
                        onHold = { hold(i, it) },
                        modifier = Modifier.weight(1f).then(if (i == focus) Modifier.focusGlow(glow, amber) else Modifier).testTag("acid_knob_$i"),
                    )
                }
                // Same knob width on both rows.
                repeat(PANEL_ROWS[0].size - row.size) { Box(Modifier.weight(1f)) }
            }
        }
        Text(tr("Glisse vers le haut ou le bas pour tourner ; deux touchers : réglage d'usine."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

private fun knobText(index: Int, v: Float): String = when (index) {
    5 -> tr("%+.1f", (v - 0.5f) * 24f)  // tuning: ±12 semitones, decimal mark of the language
    6 -> when {
        v < 0.15f -> tr("scie")
        v > 0.85f -> tr("carré")
        else -> tr("mélange")
    }
    else -> "${(v * 100).roundToInt()}"
}

private fun octaveMark(octave: Int) = when {
    octave > 0 -> " " + "↑".repeat(octave)
    octave < 0 -> " ↓"
    else -> ""
}

/** A one-octave mini keyboard: white keys below, sharps above, the chosen note lit. */
@Composable
private fun NoteKeys(selected: Int, english: Boolean, onPick: (Int) -> Unit) {
    val whites = listOf(0, 2, 4, 5, 7, 9, 11)
    val blacks = listOf(1 to 0, 3 to 1, 6 to 3, 8 to 4, 10 to 5)  // pitch class to the white key it follows
    BoxWithConstraints(Modifier.fillMaxWidth().height(96.dp).testTag("acid_note_keys")) {
        val keyWidth = maxWidth / 7
        whites.forEachIndexed { i, pc ->
            Box(
                Modifier
                    .offset(x = keyWidth * i)
                    .width(keyWidth)
                    .fillMaxHeight()
                    .padding(1.dp)
                    .background(if (pc == selected) Neon.Magenta else Color(0xFFF2F3F5), RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                    .clickable { onPick(pc) }
                    .testTag("acid_key_$pc"),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(noteName(pc, english), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF23262B), modifier = Modifier.padding(bottom = 4.dp))
            }
        }
        blacks.forEach { (pc, after) ->
            Box(
                Modifier
                    .offset(x = keyWidth * (after + 1) - keyWidth * 0.3f)
                    .width(keyWidth * 0.6f)
                    .height(56.dp)
                    .background(if (pc == selected) Neon.Magenta else Color(0xFF23262B), RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                    .clickable { onPick(pc) }
                    .testTag("acid_key_$pc"),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(noteName(pc, english), fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}

/**
 * The room a [SectionLabel] takes beside its words: its bar (3 dp), two gaps (8 dp each), its chevron (12 dp), its
 * « ? » (28 dp), a hair of air, and what the « ? »'s ring grows by with the phone's font (HelpDot: 15 sp across, never
 * under 18 dp). Counted short, a title a few dp too long was thought to fit and wrapped (Korean at 200 %).
 */
@Composable
private fun titleExtras(): androidx.compose.ui.unit.Dp {
    val ring = with(androidx.compose.ui.platform.LocalDensity.current) { 12.sp.toDp() } * 1.25f
    return 60.dp + (ring - 18.dp).coerceAtLeast(0.dp)
}

/** A filter chip's padding beside its label's words (32 dp) and a hair of air. */
private val CHIP_EXTRAS = 34.dp

@Composable
private fun textWidth(text: String, style: androidx.compose.ui.text.TextStyle): androidx.compose.ui.unit.Dp {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    return remember(text, style, density, measurer) {
        with(density) { measurer.measure(text, style, maxLines = 1, softWrap = false).size.width.toDp() }
    }
}

/** Whether a section title, in its small capitals, stands on one line in [room]. */
@Composable
private fun titleFits(text: String, room: androidx.compose.ui.unit.Dp): Boolean =
    textWidth(text.uppercase(com.pocketstudio.model.i18n.I18n.lang.locale), MaterialTheme.typography.labelSmall.merge(
        androidx.compose.ui.text.TextStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, letterSpacing = 1.1.sp),
    )) <= room
