package com.pocketstudio.app.tuto

import androidx.compose.animation.animateContentSize
import com.pocketstudio.ui.fadingVerticalEdges
import com.pocketstudio.ui.scrollHintItem
import com.pocketstudio.model.i18n.inSentence
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.app.guide.guideEdge
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import com.pocketstudio.app.learn.spot
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.getTextLayoutResult
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoMapBlock
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.Neon

/** A text of the course (tutos/<style>.json, checked by TutoCourseTest) or a style's name, in the interface's language. */
internal fun tutoText(fr: String): String = tr(fr)

/**
 * Audit ultra round 3, n° 29 (third time): a step names a pad by the kit's name (« Kick », shown « Grosse caisse 1 »
 * in the Mode simple, « Basdrum 1 » in Dutch) while the pad shows the sound on it (« Kick studio », a pack's
 * sound): the step says the pad's own name, as its pad shows it, in every language and mode.
 */
fun tutoPadNames(text: String, project: com.pocketstudio.model.Project): String {
    val kit = com.pocketstudio.app.rhythm.DrumKitInfo.names
    val names = kit.indices.associate { lane -> kit[lane] to com.pocketstudio.app.rhythm.padName(project, lane) }
    return com.pocketstudio.model.i18n.QuotedNames.rename(text, names)
}

/**
 * Tour 6 (T2): [shown], the translation of the course's French [fr], with each pad [fr] names between quotes said
 * by the kit's own name in this language, so that [tutoPadNames] finds it.
 */
internal fun tutoKitQuotes(fr: String, shown: String): String {
    if (fr == shown) return shown
    val quoted = Regex("[$TUTO_OPEN][\\s  ]?([^$TUTO_OPEN$TUTO_CLOSE]+?)[\\s  ]?[$TUTO_CLOSE]")
    val theirs = quoted.findAll(fr).map { it.groupValues[1] }.toList()
    val ours = quoted.findAll(shown).toList()
    // Only when each sentence quotes one thing: a language orders its words its own way, so with several quotes the k-th of the
    // translation is not the k-th of the French (fresh review, grave: « Envoi réverbe » became « Clap » in Chinese).
    if (theirs.size != 1 || ours.size != 1) return shown
    val kit = com.pocketstudio.app.rhythm.DrumKitInfo.names.toSet()
    val out = StringBuilder(shown)
    // From the end, so that the places still to change stay where they are.
    for (k in ours.indices.reversed()) {
        // A pad of the kit the French names (« Kick »), as this language names it (its pad's name: [tutoPadNames]).
        val name = tr(theirs[k]).takeIf { it in kit } ?: continue
        val g = ours[k].groups[1] ?: continue
        if (g.value != name) out.replace(g.range.first, g.range.last + 1, name)
    }
    return out.toString()
}

/** The quotes a course's words use, in every language (as [com.pocketstudio.model.i18n.QuotedNames]). */
private const val TUTO_OPEN = "«“„「『\"‘"
private const val TUTO_CLOSE = "»”“」』\"’"

/** A step's words ([fr], the course's French) as the panel shows them: translated, each pad by its name on the screen ([names]). */
private fun tutoWords(fr: String, names: (String) -> String): String = names(tutoKitQuotes(fr, tutoText(fr)))

/**
 * What the tutorial draws on the screens: dotted cells of a drum step (pad, steps), dotted notes of
 * a melodic step (track, notes), the cells « Montre-moi » lit fading away (pad, steps, how much they
 * show), the send it asks for in an effects box (channel, bus); [focus] goes up when « Je le fais »
 * asks to see the next dotted note; [demo]: « Montre-moi » under way (its frames follow each other).
 */
object TutoHints {
    var cells by mutableStateOf<Pair<Int, Set<Int>>?>(null)
    /** Tour 9, F093: the dotted [cells] a tap does not make ([com.pocketstudio.model.tuto.TutoPlay.longPressCells]). */
    var longPress by mutableStateOf<Set<Int>>(emptySet())

    /** C18T-29, V1-021: the hits a step wants soft, still loud in the project given, and the one gesture that softens them; null: none. */
    var soften by mutableStateOf<((com.pocketstudio.model.Project) -> TutoSoften?)?>(null)

    /** What TalkBack says of an empty cell [step] of pad [lane]: null when it is not dotted. */
    fun dottedState(lane: Int, step: Int): String? =
        when {
            cells?.let { (l, c) -> l == lane && step in c } != true -> null
            step in longPress -> tr("vide, en pointillé : appui long")
            else -> tr("vide, en pointillé : à toucher")
        }
    var notes by mutableStateOf<Pair<Int, List<com.pocketstudio.model.Note>>?>(null)
    /** Tour 11, B1: the notes written beside the dotted ones that keep the step undone ([com.pocketstudio.model.tuto.TutoChecks.strays]). */
    var strays by mutableStateOf<Pair<Int, List<com.pocketstudio.model.Note>>?>(null)
    /** The 303 steps a step asks for, by index (the Acide tab draws them dashed until written). */
    var acid by mutableStateOf<Map<Int, com.pocketstudio.model.AcidStep>?>(null)
    var fading by mutableStateOf<Triple<Int, Set<Int>, Float>?>(null)
    var send by mutableStateOf<Pair<Int, Int>?>(null)
    var focus by mutableIntStateOf(0)
    /** The [focus] the piano roll last answered (not state: read and written there only). */
    var focusSeen = 0
    /** The [focus] a touch on the roll's line asked (it may go to a hidden note); any other one comes from the step. */
    var focusTouched = -1
    /** T18-14: how many times a step's fader was asked for (« Y aller »): the same one asked twice comes twice. */
    var stripAsked by mutableIntStateOf(0)
    var demo by mutableStateOf(false)
    /** T18-14, V2-098: the kit's card has stayed on the panel long enough to be seen (it may be left out for the cells). */
    var kitSeen by mutableStateOf(false)
    /** The hits a step asks to take away, by pad ([TutoChecks.toErase]): drawn crossed out. */
    var erase by mutableStateOf<Map<Int, Set<Int>>?>(null)
    /** The synth knobs a step names ([TutoGo.knobs]): dashed, the advanced ones unfolded. */
    var knobs by mutableStateOf<Set<Int>>(emptySet())
    /** The mixer strip a step points at ([TutoGo.strip]): the simple Mix opens its drums when it is a drum sound's. */
    var strip by mutableStateOf<Int?>(null)
    /** The strip « Je le fais » lights (mixer channel, its name as shown): the strips have no words of their own ([nameOf]). */
    var stripNamed by mutableStateOf<Pair<Int, String>?>(null)

    /** REP-TUTO-5, TUTOA-55: the name of a ringed control that gives the registry none (a synth knob, a strip); null: unknown. */
    fun nameOf(spot: String): String? = when {
        spot.startsWith("synth_knob_") -> spot.removePrefix("synth_knob_").toIntOrNull()?.let { com.pocketstudio.app.synth.synthKnobName(it) }?.takeIf { it != "?" }
        spot.startsWith("mix_strip_") || spot.startsWith("console_strip_") -> stripNamed?.takeIf { (ch, _) -> spot.substringAfterLast('_') == "$ch" }?.second
        else -> null
    }

    /**
     * L28 (SEA-09): a step giving the parts their length (« Touche une partie, puis sous « Longueur » »): the frame on
     * the song's first part goes on its name (a touch opens its sheet, « Longueur » in it), not on ▶ (a touch plays).
     */
    var partLength by mutableStateOf(false)

    /**
     * REP-TUTO-6: at the step that lays the song's parts out, the part to add next (its number); null: none. After an add its
     * « + » button is kept in sight over the panel: on a low screen the page went back up after each part.
     */
    var nextPart by mutableStateOf<Int?>(null)
    /** A send step's halves (« Accords ✓ · Caisse : à régler ici »), over its dashed send. */
    var sendNote by mutableStateOf<String?>(null)
    /**
     * Lot L28-TUTO-1, DIALOG-04: a send step's bus and strips (channel, name, sent), as [TutoController.sendNote] last
     * read them; any effects box the user opens on one of them dots its send and has its own note ([sendNoteFor]).
     */
    var sendParts by mutableStateOf<Pair<Int, List<Triple<Int, String, Boolean>>>?>(null)

    /** The bus a send step asks of strip [ch]'s box, null when the step does not name [ch]. */
    fun sendBusFor(ch: Int): Int? = sendParts?.takeIf { (_, s) -> active && s.any { it.first == ch } }?.first

    /** A send step's halves as strip [ch]'s box shows them: « here » is always [ch]; null for a one-strip step. */
    fun sendNoteFor(ch: Int): String? =
        sendParts?.second?.takeIf { s -> active && s.size > 1 && s.any { it.first == ch } }?.joinToString(" · ") { (c, name, done) ->
            when {
                done -> "$name ✓"
                c == ch -> tr("%s : à régler ici", name)
                else -> tr("%s : ensuite", name)
            }
        }
    /** The tutorial runs (its panel has the bottom of the screen). */
    var active by mutableStateOf(false)
    /** Goes up each time a step is ticked (a hit's menu closes). */
    var ticked by mutableIntStateOf(0)
    /**
     * What the screen just changed by itself for the tutorial (« Mesure 2 → », « → Charley »), said a
     * moment over the grid (testers, lot « tuto 4 »: the page turned without a word, the hits seemed gone).
     */
    var banner by mutableStateOf<String?>(null)
    /** A swing step's aim, in % as the Rythme slider shows it (Tour 9, F057): the slider says it. */
    var swing by mutableStateOf<Int?>(null)
    /**
     * The drum grid with its tutorial line is on the screen (RhythmScreen): with dotted cells to touch on it, the panel
     * leaves their rows room (replay t6-ha19-cases-panneau: at 100 % the first row was cut under the open panel).
     */
    var gridInSight by mutableStateOf(false)
    /**
     * Lot TUTO-RESTES (sweep, techno ch. 3): a step chosen again from « Chapitres » is an arrival on it; the panel
     * squeezed over its cells, then unfolded by « Déplier », squeezes again (counted by [TutoController.goTo]).
     */
    var arrivals by mutableIntStateOf(0)
    /** « Régler le son de la piste ↓ » is on the screen (the notes page): a step on the track's sound reveals it, the panel leaves it room. */
    var soundButtonInSight by mutableStateOf(false)
    /** Tour 11, G1: the piano roll with dotted notes to touch is on the screen: the panel leaves their rows room. */
    var rollInSight by mutableStateOf(false)
    /** The step shown (its id): a screen places its view once per step, never again by itself (lot « tuto 5 »). */
    var step by mutableStateOf<String?>(null)
    /**
     * « Copier sur les mesures suivantes » when it is the next thing to do (the motif written by hand), offered
     * where the user looks (the grid's line) as well as in the panel; null: not now.
     */
    var copy by mutableStateOf<(() -> Unit)?>(null)
    /** « Je le fais » asked the drum grid for a page: (pad, bar from 0, when). */
    var page by mutableStateOf<Triple<Int, Int, Long>?>(null)
    /** [copy] is the drum grid's (the hats' strengths), not the piano roll's. */
    var copyOnGrid by mutableStateOf(false)
    /**
     * Tour 11, N6 (seat t9-09: « Copier » touched twice): how many of the screen's own « Copier » for the copy step are
     * composed (the roll's, the grid line's). While one is, the panel leaves out its « Copier sur les mesures suivantes »:
     * one « Copier » on the screen, beside the motif it copies.
     */
    var copyInSight by mutableIntStateOf(0)
    /** The top of the tutorial's panel in the window (no panel: none). */
    var panelTop by androidx.compose.runtime.mutableFloatStateOf(Float.MAX_VALUE)
    /**
     * Lot TUTO-3, TUTOB-29 (Arabic at 200 % on a 360 dp phone): the bottom of the step grid's first row in the window
     * (none: NaN). The panel shed to the screen's least room still covered it; one stage more gives it back.
     */
    var cellsRowBottom by androidx.compose.runtime.mutableFloatStateOf(Float.NaN)
    /**
     * Lot TUTO-RESTES, S-g18: « Y aller » took the user to the piano roll and folds the panel; once the panel (and the
     * page under it) has settled, [TutoRefocusAfterFold] asks the roll for the dotted notes again ([focus]).
     */
    var refocusAfterFold by mutableStateOf(false)
    /**
     * Tour 14, N34: the step shown asks for an effect on the master (check "master"): the Mix's « Sortie générale »
     * unfolds its « Effets », where it is added (« Y aller » rang the card, its fold stayed shut under it).
     */
    var masterEffects by mutableStateOf(false)

    /** T14-TUTO-4: what each panel shown asks of [masterEffects]; one taken away keeps what the others ask. */
    private val masterAsks = HashMap<Any, Boolean>()

    fun askMaster(panel: Any, asks: Boolean) {
        masterAsks[panel] = asks
        masterEffects = masterAsks.values.any { it }
    }

    fun dropMaster(panel: Any) {
        masterAsks.remove(panel)
        masterEffects = masterAsks.values.any { it }
    }
    /** The panel's top when [armRefocus] armed [refocusAfterFold] (NaN: armed without it, waits for a move). */
    var refocusFrom = Float.NaN

    /**
     * Arms [refocusAfterFold] for « Y aller » to the roll. Lot L32 (LOT-TUTO-RESTES-2): a panel that then does not move
     * (nothing to fold) disarms it after a while, else a later move of the panel made the roll jump once more.
     */
    fun armRefocus() { refocusFrom = panelTop; refocusAfterFold = true }

    /**
     * Every field back to its default. A test that drove a real screen (the piano roll, the grid) leaves these set;
     * the next test must not read them (Tour 6: `Tour6TutoPanelAlreadyTest` turned red after `Tour6TutoFlechesRollTest`,
     * which had cleared only [cells] and [notes]). The app itself never calls this.
     */
    @androidx.annotation.VisibleForTesting
    fun reset() {
        partLength = false; nextPart = null
        swing = null; cells = null; longPress = emptySet(); soften = null; notes = null; acid = null; fading = null; send = null; focus = 0; focusSeen = 0; focusTouched = -1; demo = false
        erase = null; knobs = emptySet(); strip = null; stripNamed = null; sendNote = null; sendParts = null; active = false; ticked = 0; banner = null; gridInSight = false; soundButtonInSight = false; rollInSight = false
        step = null; copy = null; page = null; copyOnGrid = false; copyInSight = 0; panelTop = Float.MAX_VALUE; cellsRowBottom = Float.NaN; refocusAfterFold = false; refocusFrom = Float.NaN; masterEffects = false; masterAsks.clear()
    }
}

/** C18T-29, V1-021: the hits a step wants soft and still loud, by pad, and [all]: every one softened, one undo step. */
class TutoSoften(val cells: Map<Int, Set<Int>>, val all: () -> Unit)

/** T18-14, V1-023: the hits of [project] the step shown wants softer ([TutoHints.soften]), by pad; empty: none, or no tutorial. */
@Composable
internal fun tutoLoudHits(project: com.pocketstudio.model.Project): Map<Int, Set<Int>> {
    val soften = TutoHints.soften.takeIf { TutoHints.active }
    return androidx.compose.runtime.remember(project, soften, TutoHints.step) { soften?.invoke(project)?.cells.orEmpty() }
}

/**
 * T18-14, V1-023: a hit the step wants softer, dotted over the hit itself (its pad's colour fills the cell: dark dots under
 * white ones, seen on any of them). [ring]: the one to begin with, ringed as a cell to touch.
 */
@Composable
internal fun TutoSoftenCell(ring: Boolean = false) {
    Canvas(Modifier.fillMaxSize().padding(3.dp).testTag("tuto_soften")) {
        val r = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        val w = 2.5.dp.toPx()
        drawRoundRect(Color(0xFF1E2023), cornerRadius = r, style = Stroke(width = w + 1.5.dp.toPx()))
        drawRoundRect(
            Color.White, cornerRadius = r,
            style = Stroke(width = w, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
        )
    }
    if (ring) TutoCellRing()
}

/** Lot TUTO-RESTES, S-g18: armed by « Y aller » ([TutoHints.refocusAfterFold]); see [TutoHints.panelTop]. */
@Composable
fun TutoRefocusAfterFold() {
    val top = TutoHints.panelTop
    val armed = TutoHints.refocusAfterFold
    androidx.compose.runtime.LaunchedEffect(top, armed) {
        if (!armed) return@LaunchedEffect
        if (top == TutoHints.refocusFrom) {
            // Lot L32: the panel has not moved since « Y aller » (nothing folds): the roll is already placed; past the
            // fold's time, nothing stays armed for a later, unrelated move.
            kotlinx.coroutines.delay(REFOCUS_GIVE_UP_MS)
            TutoHints.refocusAfterFold = false
            return@LaunchedEffect
        }
        // Each move of the panel starts the wait again: the roll is asked once the fold (and the page) has settled.
        kotlinx.coroutines.delay(REFOCUS_SETTLE_MS)
        TutoHints.refocusAfterFold = false
        TutoHints.focus++
    }
}

private const val REFOCUS_SETTLE_MS = 350L
private const val REFOCUS_GIVE_UP_MS = 1500L

/**
 * Tour 11, N6: the modifier of a screen's own « Copier » for the copy step: counted in [TutoHints.copyInSight] while it
 * is really in sight, on the screen and above the tutorial's panel ([TutoHints.panelTop]). Scrolled away or under the
 * panel (jump up « pad_3 »: the roll's button out of the window), or partly cut by its page's edge (jump up Pro
 * « hat_vel »: the grid line's button half under the bar pages), it is not, and the panel keeps its own « Copier ».
 * Once counted, it stays so while above the panel's top; to be counted, it needs [COPY_SIGHT_MARGIN] more, the room the
 * panel's own button takes, so the panel growing back with that button does not hide it again (no back and forth).
 */
@Composable
fun copyInSight(): Modifier {
    var bounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var whole by remember { mutableStateOf(false) }
    var counted by remember { mutableStateOf(false) }
    val margin = with(LocalDensity.current) { COPY_SIGHT_MARGIN.toPx() }
    val b = bounds
    val top = TutoHints.panelTop
    val now = b != null && whole && b.top >= 0f && (if (counted) b.center.y < top else b.bottom < top - margin)
    androidx.compose.runtime.DisposableEffect(now) {
        counted = now
        if (now) TutoHints.copyInSight++
        onDispose { if (now) TutoHints.copyInSight = (TutoHints.copyInSight - 1).coerceAtLeast(0) }
    }
    return Modifier.onGloballyPositioned {
        val shown = it.boundsInWindow()
        bounds = shown
        whole = it.size.height > 0 && shown.height >= 0.9f * it.size.height && shown.width >= 0.9f * it.size.width
    }
}

/** The room the panel's own « Copier » takes (its button and the gap above it): see [copyInSight]. */
val COPY_SIGHT_MARGIN = 72.dp

/** The tutorial's line over the drum grid, as a spot (a reveal of the cells keeps it in sight). */
const val TUTO_GRID_LINE_SPOT = "tuto_grid_line"

/** How long a screen waits before turning by itself for the tutorial (the last touch seen first). */
const val TUTO_TURN_MS = 450L

/** The room of a step's words while its dotted cells are on the drum grid shown ([TutoHints.gridInSight]). */
private val GRID_WORDS_MAX = 120.dp

/** C18T-53, V1-129: the drum grid's second row under the first (a cell and the gap), a few dp over its edge. */
private val SECOND_ROW = 52.dp

/** C18T-53, V1-129: how long the grid's rows are still before the room they leave the panel is taken. */
private const val SPARE_WAIT_MS = 300L

/**
 * Tour 9 (D02, D13, D14; seats t9-44, t9-51, t9-65): the screen's least room above the tuto panel, under its top bar (a
 * part's header, the grid's line and a whole row of cells, a pad row, the piano roll's notes), at 100 %; it grows with the
 * font (up to 200 %), as what it holds does. The panel's ceiling is what leaves it: past it, the folded panel shows its
 * compact form (the chapter's title and line give their room to the screen).
 */
val TUTO_SCREEN_LEAST = 200.dp

/** Tour 11, G1: the piano roll's line and bar field, above its rows, kept on the screen with them. */
private val ROLL_HEAD_ROOM = 130.dp

/** How long [TutoHints.banner] stays. */
const val TUTO_BANNER_MS = 1800L

/** « Mesure 2 → »: the grid turned to bar [bar] (from 0) by itself. */
fun tutoBarBanner(bar: Int, forward: Boolean): String = if (forward) tr("Mesure %d →", bar + 1) else tr("← Mesure %d", bar + 1)

/** A short banner over the grid, a moment after the tutorial turned the screen ([TutoHints.banner]); touches go through. */
@Composable
fun TutoBanner(modifier: Modifier = Modifier) {
    val text = TutoHints.banner ?: return
    androidx.compose.runtime.LaunchedEffect(text) { kotlinx.coroutines.delay(TUTO_BANNER_MS); if (TutoHints.banner == text) TutoHints.banner = null }
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Neon.OnAccent,
            modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Neon.Amber).padding(horizontal = 16.dp, vertical = 8.dp).testTag("tuto_banner"),
        )
    }
}

/**
 * The tutorial's line over the drum grid (testers, lot « tuto 5 »), always there while the tutorial
 * runs: « Mesure 1/2 », then, on the line nearest the cells, « Caisse · encore 2 cases » on this page,
 * and « Mesure 2 · 3 cases → » when they are on another page (a touch goes there: the page never turns
 * by itself), what the screen just changed (« Caisse · → Charley »), and « Copier sur les mesures suivantes »
 * when it is the next thing to do. Its words wrap rather than being cut (tour 9, F048 and F050). [toPad]: the step's cells are on
 * another pad than the one shown: its name and « → », one touch shows it (tour 9, F054).
 * Nothing of it over the cells.
 */
@Composable
fun TutoGridLine(
    bar: Int, bars: Int, pad: String, here: Int, elsewhere: Pair<Int, Int>?, go: (Int) -> Unit, copy: (() -> Unit)?, erasing: Boolean = false,
    toPad: Pair<String, () -> Unit>? = null,
) {
    val said = TutoHints.banner
    androidx.compose.runtime.LaunchedEffect(said) { if (said != null) { kotlinx.coroutines.delay(TUTO_BANNER_MS); if (TutoHints.banner == said) TutoHints.banner = null } }
    val count = when {
        // n° 34: the hits to erase are said apart from the dotted cells to touch; L30, TUTOB-34: as the step's order,
        // « Efface … (croix rouges) », the crosses the cells show, not « en trop » like a fault.
        here > 0 && erasing -> tutoNotesStray(here)
        here > 0 -> trCount(here, "Encore %d case en pointillé ici", "Encore %d cases en pointillé ici")
        // REP-TUTO-2, T12-09: nothing left here, only a button said what comes next: said in words too, in the button's order.
        toPad != null -> tr("La suite est sur %s", toPad.first)
        // REP-TUTO-5, T12-15: the button beside it bears the step's own words: the line no longer quotes a shorter name.
        copy != null -> tr("Motif posé !")
        elsewhere != null -> tr("La suite est dans la mesure %d", elsewhere.first + 1)
        // P-65, S-tuto2-2: no cell to add or erase, the line held the pad's name alone. The step may still ask for a touch
        // on a hit already there (a long press, a roll): the line never says there is nothing to touch.
        else -> tr("Suis la consigne du tuto.")
    }
    // L28-TUTO-2, SONS-83: a message no longer takes the count's place for its few seconds: both are said.
    val status = listOfNotNull(said, count).joinToString(" · ")
    // F048 (tour 9): the pad is on the line right over the cells, with what to do there, so it stays in sight even
    // when the screen's fixed head covers the bar line above it, and while a message shows.
    val near = if (pad.isNotBlank() && said?.contains(pad) == true) status else listOf(pad, status).filter { it.isNotBlank() }.joinToString(" · ")
    val big = androidx.compose.ui.platform.LocalDensity.current.fontScale >= TUTO_LINE_BIG_FONT
    // Lot TUTO-ECRANS (360 dp at 200 %, fr and ja): without a button the line is no touch target; its 48 dp and its words
    // on two lines left the cells' row under the panel. Its words on one line (a size smaller) and its own height then.
    val hasButton = toPad != null || copy != null || elsewhere != null
    TutoLineBesideButton(
        Modifier.fillMaxWidth().heightIn(min = if (big && !hasButton) 0.dp else 48.dp).clip(RoundedCornerShape(10.dp)).background(Neon.Amber.copy(alpha = 0.10f)).padding(start = 10.dp, end = 4.dp)
            .spot(TUTO_GRID_LINE_SPOT).testTag("tuto_grid_line"),
        line = {
            // F050 (tour 9): every word reads in full at 200 %: the words wrap, never « … ». With a very big font, the
            // wrapped words a size smaller and no padding, so the line and the cells' two rows still fit between
            // « Partie : A » and the panel (TutoBigFontTest: the cells' second row went under the panel).
            Column(Modifier.padding(vertical = if (big) 0.dp else 4.dp)) {
                if (bars > 1) Text(
                    tr("Mesure %1\$d/%2\$d", bar + 1, bars),
                    style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("tuto_grid_where"),
                )
                if (near.isNotEmpty()) {
                    if (big) OneLineIfItFits(near, MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Neon.Amber), Modifier.testTag("tuto_grid_status"))
                    else Text(near, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Amber, modifier = Modifier.testTag("tuto_grid_status"))
                }
            }
        },
        button = {
            when {
                // F054 (tour 9, seat t9-57): the pad the step asks for, a touch away (it was to be found among the 16).
                toPad != null -> TextButton(onClick = toPad.second, modifier = Modifier.heightIn(min = 48.dp).testTag("tuto_pad_go")) {
                    Text(toPad.first + " →", color = Neon.Amber, fontWeight = FontWeight.Bold)
                }
                copy != null -> Button(onClick = copy, modifier = Modifier.heightIn(min = 40.dp).testTag("tuto_grid_copy").then(copyInSight())) {
                    // REP-TUTO-5, T12-15 (seat ja: « コピー » read beside « 次の小節にコピー » in the step): the name the step says.
                    Text(tr("Copier sur les mesures suivantes"), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                // Tour 9 F046: the other bars' cells said from the start, not only once this page is done.
                elsewhere != null -> TextButton(onClick = { go(elsewhere.first) }, modifier = Modifier.heightIn(min = 48.dp).testTag("tuto_bar_go")) {
                    Text(
                        trCount(elsewhere.second, "Mesure %2\$d · %1\$d case", "Mesure %2\$d · %1\$d cases", elsewhere.second, elsewhere.first + 1) +
                            // F052 (tour 9, seat t9-41): hits to take away there are said so, not as cells to add.
                            (if (erasing) " · " + tr("barré : à enlever") else "") + (if (elsewhere.first > bar) " →" else ""),
                        color = Neon.Amber, fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
    )
}

/**
 * REP-TUTO-2, T12-27b: the tutorial's words, never cut in two at a large font (« 第 | 2 小节 », a hangul word split at
 * 130 %): what must stay together is glued for the drawing alone ([glued]); the words read out stay the plain ones.
 */
@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: androidx.compose.foundation.text.TextAutoSize? = null,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((androidx.compose.ui.text.TextLayoutResult) -> Unit)? = null,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
) {
    val drawn = remember(text, com.pocketstudio.model.i18n.I18n.lang) { glued(text) }
    androidx.compose.material3.Text(
        drawn, if (drawn == text) modifier else modifier.semantics { this.text = androidx.compose.ui.text.AnnotatedString(text) },
        color = color, autoSize = autoSize, fontWeight = fontWeight, textAlign = textAlign, overflow = overflow, softWrap = softWrap,
        maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style,
    )
}

/** [com.pocketstudio.ui.WholeWordsText] with its words [glued], as [Text]. */
@Composable
private fun WholeWordsText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = 2,
) {
    val drawn = remember(text, com.pocketstudio.model.i18n.I18n.lang) { glued(text) }
    com.pocketstudio.ui.WholeWordsText(
        drawn, if (drawn == text) modifier else modifier.semantics { this.text = androidx.compose.ui.text.AnnotatedString(text) },
        style = style, fontWeight = fontWeight, textAlign = textAlign, maxLines = maxLines,
    )
}

/** Zero width, no line break on either side of it. */
private const val GLUE = "\uFEFF"

/** A number with its « 第 » and its counter (第 2 小节, 3 個, 2小節目, 8마디). */
private val COUNTED = Regex("第? ?\\d+ ?(?:小节|小節目?|[\\u3040-\\u30FF\\u4E00-\\u9FFF\\uAC00-\\uD7A3])")

/** Two hangul syllables of one word: Korean breaks its lines at the spaces. */
private val IN_HANGUL = Regex("(?<=[\\uAC00-\\uD7A3])(?=[\\uAC00-\\uD7A3])")

/**
 * A word in katakana, its long vowels with it (« シンプル », « オープンハイハット »), which the dictionary cuts anywhere.
 * « エフェクト… » (effect send, return, chain) is two words: together they are wider than the chooser's column at 130 %.
 */
private val KATAKANA = Regex("エフェクト(?=[\\u30A1-\\u30FA\\u30FC]{3})|[\\u30A1-\\u30FA\\u30FC]{2,}")

/** The course's own words the dictionary does not know (« dotted line », at each step that places notes). */
private val COURSE_WORDS = Regex("虚线")

/** [text] with what a line must not cut held together, in the languages whose lines break inside the words, or what must read in order. */
internal fun glued(text: String): String = when (com.pocketstudio.model.i18n.I18n.lang) {
    com.pocketstudio.model.i18n.Lang.ZH_CN, com.pocketstudio.model.i18n.Lang.JA -> held(text, wordsOf(text) + (KATAKANA.findAll(text) + COURSE_WORDS.findAll(text)).map { it.range })
    com.pocketstudio.model.i18n.Lang.KO -> held(text, emptyList()).replace(IN_HANGUL, GLUE)
    // P-65, N-5-partage-2: in an Arabic sentence, « 84 BPM » read « BPM 84 ».
    else -> com.pocketstudio.app.export.wholeFigures(text)
}

/** [text] with each of [words], and each number with its counter ([COUNTED]), in one piece. */
private fun held(text: String, words: List<IntRange>): String {
    val counted = COUNTED.findAll(text).map { m -> m.range.first + m.value.indexOfFirst { it != ' ' }..m.range.last }.toList()
    val inside = (words + counted).flatMapTo(HashSet()) { it.first + 1..it.last }
    val joined = counted.flatMapTo(HashSet<Int>()) { it }
    return buildString {
        text.forEachIndexed { i, c ->
            if (i in inside) append(GLUE)
            append(if (c == ' ' && i in joined) '\u00A0' else c)
        }
    }
}

/**
 * P-65, S-tuto2-3: the words of a Chinese or Japanese [text], which no space parts, as the phone's dictionary finds them
 * (« 打|开 », « 虚|线 » were cut at the end of a line).
 */
private fun wordsOf(text: String): List<IntRange> {
    val breaks = android.icu.text.BreakIterator.getWordInstance(
        if (com.pocketstudio.model.i18n.I18n.lang == com.pocketstudio.model.i18n.Lang.JA) java.util.Locale.JAPANESE else java.util.Locale.SIMPLIFIED_CHINESE,
    )
    breaks.setText(text)
    val words = ArrayList<IntRange>()
    var from = breaks.first()
    var to = breaks.next()
    while (to != android.icu.text.BreakIterator.DONE) {
        if (to - from > 1 && text[from].isLetter() && text[from] !in '\u30A1'..'\u30FC') words += from until to
        from = to
        to = breaks.next()
    }
    return words
}

/** As [com.pocketstudio.ui.splitsAWord], in a [glued] text: a word wider than its line is cut in spite of the glue. */
private fun cutsGluedWord(layout: androidx.compose.ui.text.TextLayoutResult, text: String): Boolean = (0 until layout.lineCount - 1).any { line ->
    val end = layout.getLineEnd(line).coerceIn(0, text.length)
    text.substring(0, end).trimEnd(GLUE[0]).lastOrNull()?.isLetterOrDigit() == true && text.substring(end).trimStart(GLUE[0]).firstOrNull()?.isLetterOrDigit() == true
}

/** The font scale from which the tutorial's grid line wraps its words a size smaller (as the spotlight's big font). */
internal const val TUTO_LINE_BIG_FONT = 1.5f

/** The main buttons beside which the step's two arrows stand at a very big font ([ActionBar]). */
private val ARROWS_BESIDE = setOf(Primary.DO, Primary.MARK, Primary.MINE, Primary.LISTEN)

/** Width of an arrow with its word beside the main button at a very big font ([ArrowWithWord]). */
private val ARROW_WORD_WIDTH = 52.dp

/** The same in the steps' row with the head shed (S2-3): the longest words (« Hoofdstukken », « Sebelumnya ») whole. */
private val ARROW_WORD_ROW = 60.dp

/**
 * An arrow of the step with its word under it (« Précédent », « Suivant »), as the « Chapitres » button: the word is
 * capped at 130 % and made smaller to hold the arrow's width, never « … » (lot L32, LOT-TUTO-ECRANS-4).
 */
@Composable
private fun ArrowWithWord(icon: androidx.compose.ui.graphics.vector.ImageVector, word: String, tag: String, enabled: Boolean, onClick: () -> Unit, color: androidx.compose.ui.graphics.Color = Neon.Amber, width: androidx.compose.ui.unit.Dp = ARROW_WORD_WIDTH) {
    val cap = minOf(1f, 1.3f / LocalDensity.current.fontScale)
    val base = MaterialTheme.typography.labelSmall
    val tint = if (enabled) color else color.copy(alpha = 0.38f)
    Column(
        Modifier
            .width(width)
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .testTag(tag)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // S2-3: a row short of height takes it from the arrow, never from the word's foot.
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.weight(1f, fill = false).size(18.dp))
        // S2-3: the space between letters (in sp) grew with the phone's font and did not shrink with the word: « Chapitre » had
        // lost its « s ». None here.
        OneLineIfItFits(word, base.copy(letterSpacing = 0.sp, fontSize = base.fontSize * cap, lineHeight = base.lineHeight * cap, color = tint, textAlign = TextAlign.Center))
    }
}

/**
 * Lot REP-FILTRE, S2-3: an arrow of the step beside its word ([after]: past it), the three sharing the row's width: a panel
 * short of height (640 dp at 200 %) left the word under its arrow no room, its foot was cut. The word as [ArrowWithWord]'s.
 */
@Composable
private fun ArrowBesideWord(icon: androidx.compose.ui.graphics.vector.ImageVector, word: String, tag: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier, color: androidx.compose.ui.graphics.Color = Neon.Amber, after: Boolean = false) {
    val cap = minOf(1f, 1.3f / LocalDensity.current.fontScale)
    val base = MaterialTheme.typography.labelSmall
    val tint = if (enabled) color else color.copy(alpha = 0.38f)
    // As tall as the text buttons it stands for: a shorter row let the panel think its words had room over the grid's cells,
    // and cut them (T14, TUTO-4: Arabic at 200 % on a foldable).
    val tall = maxOf(48.dp, with(LocalDensity.current) { MaterialTheme.typography.labelLarge.lineHeight.toDp() } + 16.dp)
    Row(
        modifier
            .height(tall)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .testTag(tag),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!after) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        OneLineIfItFits(word, base.copy(letterSpacing = 0.sp, fontSize = base.fontSize * cap, lineHeight = base.lineHeight * cap, color = tint), Modifier.weight(1f, fill = false))
        if (after) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

/** How small the line's words may get to stay on one line (still bigger than at 100 %); under it they wrap (F050). */
private const val TUTO_LINE_LEAST_SCALE = 0.55f

/**
 * [text] in [style], made smaller step by step (down to [TUTO_LINE_LEAST_SCALE]) until it holds on one line; past that it
 * wraps, never « … » (F050). Plain text: its intrinsic sizes stay readable by [TutoLineBesideButton].
 */
@Composable
private fun OneLineIfItFits(text: String, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier) {
    // Measured in one layout pass (no state ping-pong between frames): the size is picked from the width it is given.
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val laid = androidx.compose.runtime.remember { arrayOfNulls<androidx.compose.ui.text.TextLayoutResult>(1) }
    val drawn = remember(text, com.pocketstudio.model.i18n.I18n.lang) { glued(text) }
    androidx.compose.ui.layout.Layout(
        modifier = modifier
            .semantics {
                this.text = androidx.compose.ui.text.AnnotatedString(text)
                getTextLayoutResult { out -> laid[0]?.let(out::add) ?: false }
            }
            .drawBehind { laid[0]?.let { r -> drawText(r) } },
    ) { _, constraints ->
        fun at(scale: Float) = measurer.measure(
            drawn, style.copy(fontSize = style.fontSize * scale, lineHeight = style.lineHeight * scale),
            constraints = androidx.compose.ui.unit.Constraints(maxWidth = constraints.maxWidth),
        )
        var scale = 1f
        var r = at(scale)
        while (r.lineCount > 1 && scale > TUTO_LINE_LEAST_SCALE + 0.001f) { scale = maxOf(TUTO_LINE_LEAST_SCALE, scale - 0.05f); r = at(scale) }
        laid[0] = r
        layout(r.size.width.coerceIn(constraints.minWidth, constraints.maxWidth), r.size.height.coerceIn(constraints.minHeight, constraints.maxHeight)) {}
    }
}

/**
 * The tutorial line's words with its button at the end when both fit side by side, else the button under the words
 * (at the end): the words are never squeezed into a sliver beside the button (F050, tour 9).
 */
@Composable
private fun TutoLineBesideButton(modifier: Modifier, line: @Composable () -> Unit, button: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(contents = listOf(line, button), modifier = modifier) { (lines, buttons), constraints ->
        val gap = 8.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val buttonPlaced = buttons.firstOrNull()?.measure(loose)
        val bw = buttonPlaced?.width ?: 0
        val lineMeasurable = lines.first()
        val beside = buttonPlaced == null || lineMeasurable.maxIntrinsicWidth(androidx.compose.ui.unit.Constraints.Infinity) + gap + bw <= constraints.maxWidth
        val lineWidth = if (beside && buttonPlaced != null) (constraints.maxWidth - gap - bw).coerceAtLeast(0) else constraints.maxWidth
        val linePlaced = lineMeasurable.measure(loose.copy(minWidth = 0, maxWidth = lineWidth))
        val bh = buttonPlaced?.height ?: 0
        val height = (if (beside) maxOf(linePlaced.height, bh) else linePlaced.height + bh).coerceIn(constraints.minHeight, constraints.maxHeight)
        val width = constraints.maxWidth
        layout(width, height) {
            if (beside) {
                linePlaced.placeRelative(0, (height - linePlaced.height) / 2)
                buttonPlaced?.placeRelative(width - bw, (height - bh) / 2)
            } else {
                linePlaced.placeRelative(0, 0)
                buttonPlaced?.placeRelative(width - bw, linePlaced.height)
            }
        }
    }
}

/** Over the piano roll: the track and the bar in sight (« Basse · mesure 2/8 »). */
fun tutoRollWhere(track: String?, bar: Int, bars: Int): String =
    listOfNotNull(track?.takeIf { it.isNotBlank() }, tr("mesure %1\$d/%2\$d", bar, bars)).joinToString(" · ")

/**
 * Tour 11, B1: over the piano roll, the dotted notes all written but [n] wrong ones beside them, crossed out on the grid
 * (the drum grid's words for its hits to take away). L30, TUTOB-34: said as what to do, in the words of the step
 * (« touche chaque croix rouge »).
 */
fun tutoNotesStray(n: Int): String = trCount(n, "Efface %d coup ici (croix rouge)", "Efface %d coups ici (croix rouges)")

/** Over the piano roll, the notes to write by hand all written: the button beside it, which bears the step's words, does the rest. */
fun tutoMotifDone(): String = tr("Motif posé !")

/**
 * With « Accords » on, one touch writes a whole dotted chord: the line counts chords, said as such (control seats:
 * « Encore 9 notes » over three chords), the arrow of [way] around it.
 */
fun tutoChordsLeft(left: Int, way: com.pocketstudio.model.tuto.TutoWay?, also: com.pocketstudio.model.tuto.TutoWay? = null): String {
    if (left <= 0) return tutoNotesLeft(0, way)
    val said = tr("Accords en pointillé à toucher : %d", left)
    // The arrow of [also] leads the line: at its end « Touche ici » cut it off on a 360 dp phone (tour 7, end checks).
    if (way == null) return when (also) {
        com.pocketstudio.model.tuto.TutoWay.Higher -> "↑ $said"
        com.pocketstudio.model.tuto.TutoWay.Lower -> "↓ $said"
        com.pocketstudio.model.tuto.TutoWay.Later -> "→ $said"
        com.pocketstudio.model.tuto.TutoWay.Earlier -> "← $said"
        null -> said
    }
    return when (way) {
        com.pocketstudio.model.tuto.TutoWay.Higher -> "$said ↑"
        com.pocketstudio.model.tuto.TutoWay.Lower -> "$said ↓"
        com.pocketstudio.model.tuto.TutoWay.Later -> "$said →"
        com.pocketstudio.model.tuto.TutoWay.Earlier -> "← $said"
        null -> said
    }
}

/** « Encore 3 notes en pointillé » over the piano roll ([way]: none of them in sight, the next one is that way; [also]: one more out of the rows). */
fun tutoNotesLeft(left: Int, way: com.pocketstudio.model.tuto.TutoWay?, also: com.pocketstudio.model.tuto.TutoWay? = null): String = when {
    left <= 0 -> tr("Toutes les notes en pointillé sont posées")
    way == com.pocketstudio.model.tuto.TutoWay.Higher -> trCount(left, "Encore %d note en pointillé, plus haut ↑", "Encore %d notes en pointillé, plus haut ↑")
    way == com.pocketstudio.model.tuto.TutoWay.Lower -> trCount(left, "Encore %d note en pointillé, plus bas ↓", "Encore %d notes en pointillé, plus bas ↓")
    way == com.pocketstudio.model.tuto.TutoWay.Later -> trCount(left, "Encore %d note en pointillé, plus loin →", "Encore %d notes en pointillé, plus loin →")
    way == com.pocketstudio.model.tuto.TutoWay.Earlier -> trCount(left, "← Encore %d note en pointillé, plus tôt", "← Encore %d notes en pointillé, plus tôt")
    // [also]: some are in sight, one more is over or under the rows in sight (control « tuto2 », seat a): the arrow alone,
    // at the head of the line (at its end « Touche ici » cut it off on a 360 dp phone).
    // TUTOB-24: or one more out of the time in sight (« → », « ← »).
    else -> when (also) {
        com.pocketstudio.model.tuto.TutoWay.Higher -> "↑ "; com.pocketstudio.model.tuto.TutoWay.Lower -> "↓ "
        com.pocketstudio.model.tuto.TutoWay.Later -> "→ "; com.pocketstudio.model.tuto.TutoWay.Earlier -> "← "; null -> ""
    } +
        trCount(left, "Encore %d note en pointillé à toucher", "Encore %d notes en pointillé à toucher")
}

/** What the panel's buttons do ([TutoController]'s). */
class TutoActions(
    val listen: () -> Unit = {},
    val doIt: () -> Unit = {},
    val showMe: () -> Unit = {},
    val stopDemo: () -> Unit = {},
    val need: () -> Unit = {},
    val markDone: () -> Unit = {},
    val toggle: () -> Unit = {},
    val next: () -> Unit = {},
    val previous: () -> Unit = {},
    val chapters: () -> Unit = {},
    val quit: () -> Unit = {},
    /** « Recommencer le tuto »: a new empty project, the same style and level. */
    val restart: () -> Unit = {},
    /** « ▶ Écouter ton résultat » on a step done: the project's own music (again: it stops). */
    val playMine: () -> Unit = {},
    /** The end's list of what is left: that step, in one touch (chapter, step). */
    val goTo: (Int, Int) -> Unit = { _, _ -> },
    /** « Il te reste… » closed: back to the step it was on. */
    val leaveEnd: () -> Unit = {},
) {
    /** The same actions, its fold's touch replaced (Tour 11: the panel squeezed over the cells unfolds itself). */
    fun withToggle(t: () -> Unit) = TutoActions(listen, doIt, showMe, stopDemo, need, markDone, t, next, previous, chapters, quit, restart, playMine, goTo, leaveEnd)
}

/**
 * Socle 2 (owner: every tutorial on its style's box of sounds): at the tutorial's start, when the
 * style's pack is not on the phone, « Télécharger le kit <style> (taille) » in one touch, or
 * « Plus tard » to go on with the built-in sounds. Audit ultra round 3, n° 28 (third time): it is a
 * block at the end of the step's words in [TutoPanel] ([TutoPanel]'s `kit`), never the panel's
 * stand-in: it came with the catalogue while the user read, and the touch meant for « Lire la suite »
 * or « Écouter l'exemple » seconds later landed on it. [progress]: the download under way (0..1),
 * [error]: why it did not come (the built-in sounds stay).
 */
@Composable
fun TutoKitCard(
    style: String, size: String, progress: Float?, error: String?, download: () -> Unit, later: () -> Unit, modifier: Modifier = Modifier,
    /** The kit is on the phone already, the course under way: « Mettre ces sons » ([download]) rather than a download. */
    onPhone: Boolean = false,
) {
    // L28-TUTO-2, TUTOA-23: « Plus tard » closes the card at once. After a failed load it only cleared the error, and the
    // offer behind it showed the card again: a second touch was needed.
    var put by androidx.compose.runtime.saveable.rememberSaveable(style) { androidx.compose.runtime.mutableStateOf(false) }
    if (put) return
    val later: () -> Unit = { put = true; later() }
    val shape = RoundedCornerShape(12.dp)
    val pinned = LocalKitPinned.current
    // Tour 9 F016 (t9-28): the size never breaks between its figure and its unit.
    val label = if (onPhone) tr("Mettre les sons du kit %s sur les pads", style) else tr("Télécharger le kit %1\$s (%2\$s)", style, size.replace(' ', '\u00A0'))
    // Round 3, n° 28: inside the panel, never in its place. Tour 7 D3 end: pinned under the words, one row, nothing more
    // (the long sentence pushed its buttons below « Lire la suite »).
    if (pinned) {
        // Fresh review of « fable-repar » (A): its words grow up to 130 % only (as « Chapitres » does): at 200 % the row
        // was three lines high and took the room of the step's instruction.
        val by = minOf(1f, 1.3f / LocalDensity.current.fontScale.coerceAtLeast(0.1f))
        val compact = MaterialTheme.typography.labelLarge.let { it.copy(fontSize = it.fontSize * by, lineHeight = it.lineHeight * by) }
        Column(
            modifier.fillMaxWidth().padding(top = 4.dp).clip(shape).background(Neon.Amber.copy(alpha = 0.08f)).border(1.dp, Neon.Amber, shape)
                .padding(horizontal = 6.dp, vertical = 4.dp).testTag("tuto_kit"),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Red, maxLines = 2, modifier = Modifier.testTag("tuto_kit_error")) }
            if (progress != null) {
                Text(tr("Téléchargement du kit… %d %%", (progress * 100).toInt()), style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("tuto_kit_progress"))
                LinearProgressIndicator(progress = { progress }, color = Neon.Amber, trackColor = Neon.SurfaceHigh, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (progress == null) {
                    Button(
                        onClick = download, colors = ButtonDefaults.buttonColors(containerColor = Neon.Amber, contentColor = Neon.Background),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuto_kit_download"),
                    ) { Text(label, textAlign = TextAlign.Center, style = compact) }
                } else Spacer(Modifier.weight(1f))
                // Tour 9 (F017): the download under way, only its progress (« Plus tard » went on beside it).
                if (progress == null) TextButton(
                    onClick = later, contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tuto_kit_later"),
                ) { Text(tr("Plus tard"), color = Neon.TextSecondary, maxLines = 2, textAlign = TextAlign.Center, style = compact) }
            }
        }
        return
    }
    Column(
        modifier.fillMaxWidth().padding(top = 4.dp).clip(shape).background(Neon.Amber.copy(alpha = 0.08f)).border(1.dp, Neon.Amber, shape)
            .padding(10.dp).testTag("tuto_kit"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(tr("Le kit %s", style), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(
            if (onPhone) tr("Le kit est sur ton téléphone. Ses sons remplaceront ceux de tes pads (« Annuler » les remet).")
            else tr("Les vrais sons de batterie du style, pour ton morceau et pour les exemples. Sans eux, le tuto marche avec les sons intégrés."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Red, modifier = Modifier.testTag("tuto_kit_error")) }
        if (progress != null) {
            Text(tr("Téléchargement du kit… %d %%", (progress * 100).toInt()), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("tuto_kit_progress"))
            LinearProgressIndicator(progress = { progress }, color = Neon.Amber, trackColor = Neon.SurfaceHigh, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
        } else {
            Button(
                onClick = download, colors = ButtonDefaults.buttonColors(containerColor = Neon.Amber, contentColor = Neon.Background),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_kit_download"),
            ) { Text(label, textAlign = TextAlign.Center) }
        }
        if (progress == null) TextButton(onClick = later, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).testTag("tuto_kit_later")) { Text(tr("Plus tard"), color = Neon.TextSecondary) }
    }
}

/** « Écouter mon morceau » at the course's end (round 3, n° 30). */
@Composable
private fun PlayMineButton(actions: TutoActions, playing: Boolean) {
    Button(onClick = actions.playMine, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_end_play")) {
        Icon(if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        // P-11, S-n11-3: on two lines rather than cut in big text.
        WholeWordsText(" " + if (playing) tr("Arrêter") else tr("Écouter mon morceau"), textAlign = TextAlign.Center)
    }
}

/** « Recommencer le tuto ». */
fun restartTutoLabel(): String = tr("Recommencer le tuto")

/** Tour 9 F019: every step of [p]'s course settled (done, or in Pro an example): nothing left to resume, only to restart. */
fun tutoCourseFinished(p: com.pocketstudio.model.tuto.TutoProgress?): Boolean =
    p != null && TutoCourse.of(p.style) != null && TutoResume.finished(p)

/** The words of a need's button, as the step's text names it. */
fun needLabel(need: TutoNeed, style: String? = null): String = when (need) {
    is TutoNeed.Bars -> tr("Passer à %d mesures", need.bars)
    is TutoNeed.Track -> when (need.role) {
        // Trap, drill…: the bass is an 808 track (« + Piste › Basse 808 »).
        "bass" -> if (style?.let { com.pocketstudio.model.tuto.TutoTarget.of(it)?.bass808 } == true) tr("Créer la piste 808") else tr("Créer la piste Basse")
        "pad" -> tr("Créer la piste Accords")
        "lead" -> tr("Créer la piste Mélodie")
        com.pocketstudio.model.tuto.TutoTarget.PAD2 -> tr("Créer la piste Nappe")
        com.pocketstudio.model.tuto.TutoTarget.COUNTER -> tr("Créer la piste Contre-chant")
        // Lot « tuto 4 »: the Sub is the bass an octave down, written by the same touch.
        else -> tr("Copier la basse une octave plus bas")
    }
    is TutoNeed.Part -> tr("Créer la partie « %s »", Scene.shownLabel(need.label))
    is TutoNeed.Name -> tr("Nommer la partie « %s »", Scene.shownLabel(need.label))
    TutoNeed.Lengths -> tr("Donner les durées conseillées")
    is TutoNeed.Scene -> tr("Aller dans la partie « %s »", Scene.shownLabel(need.label))
    is TutoNeed.Copy -> tr("Copier sur les mesures suivantes")
    is TutoNeed.Course -> tr("Poser ce qui manque")
    is TutoNeed.PerPart -> tr("Par partie")
    is TutoNeed.InSong -> tr("Mettre « %s » dans le morceau", Scene.shownLabel(need.label))
}

/**
 * Tour 7, P7 (plan § 2): one moment on screen. In Facile, while the engine asks for a preparation button first (the
 * step's first unmet need), the words say that button alone; the step's own text comes once it is done. Null: the
 * step's text. Pro keeps its whole text (its buttons are named in it).
 */
internal fun momentWords(ui: TutoUi): String? {
    val need = ui.need ?: return null
    if (ui.progress.level != com.pocketstudio.model.tuto.TutoLevel.Facile) return null
    // Tour 9, F058: the button's own quotes (« Créer la partie « Intro » ») dropped inside the line's quotes.
    val label = needLabel(need, ui.progress.style).filterNot { it in TUTO_OPEN || it in TUTO_CLOSE }.replace(Regex("\\s{2,}"), " ").trim()
    return tr("À toi : touche « %s ».", label)
}

/**
 * C18T-53, V1-257: the step's notes (or cells) written by hand, what is left is to copy: the words say it, in both
 * levels, by the one name its button has everywhere (P-65, S-48-1: the piano roll's was « Copier »). Null: nothing to copy.
 */
internal fun copyWords(need: TutoNeed?): String? =
    if (need !is TutoNeed.Copy) null else tr("À toi : touche « %s ».", needLabel(need))

/** The panel's background: the screen's, tinted with the tutorial's colour (never a page card's grey). */
@Composable
private fun panelColor(): Color = androidx.compose.ui.graphics.lerp(Neon.Background, Neon.Cyan, 0.07f)

/**
 * The tutorial over the bottom of the screen, apart from the page's cards (its own tint, an accent
 * edge that beats like the Guide's): the chapter's title, chapter X/N and step x/n with a progress
 * bar, then (unfolded) « À toi : … », its « Pourquoi ? », the song's map in the structure chapters,
 * then its action bar: the step's main action as a big filled button (what it needs first, « Je le
 * fais », « C'est fait »), « ▶ Écouter l'exemple » and « Montre-moi » under it, « ← Précédent » and
 * « Suivant → ». A step done stays (« Bravo, c'est réussi ! » in the text's place): « Étape
 * suivante » is the big button, « ▶ Écouter ton résultat » ([mine]: something to hear in the
 * project, [minePlaying]: it plays) beside the example; a listening step about the user's own music
 * ([mineFirst]) offers it first. Folded, one line of the same height whatever it says (the step,
 * « ✓ Réussi · Étape suivante → », « Montre-moi »'s caption): the screen stays free to work on.
 * Testers (lot « tuto 3 »): it never changes height by itself under a finger; unfolded, it keeps
 * its height while its step stays (only the user's own « Pourquoi ? » measures it again).
 */
@Composable
fun TutoPanel(
    ui: TutoUi, canShow: Boolean, actions: TutoActions, modifier: Modifier = Modifier, map: List<TutoMapBlock> = emptyList(),
    mine: Boolean = false, minePlaying: Boolean = false, mineFirst: Boolean = false,
    reducedMotion: Boolean = com.pocketstudio.app.onboarding.animationsOff(androidx.compose.ui.platform.LocalContext.current),
    /** The style's kit offer ([TutoKitCard]), at the end of the step's words (round 3, n° 28: never in the panel's place). */
    kit: (@Composable () -> Unit)? = null,
    /** Round 3, n° 29: the step's words with each pad named as it shows on the screen ([tutoPadNames]). */
    names: (String) -> String = { it },
    /**
     * Tour 9 (D02): the most height the panel may take and leave the screen its least room ([TUTO_SCREEN_LEAST]).
     * Folded over it, the chapter's head gives its room (a progress bar and one row: the folded line, « Déplier »).
     */
    ceiling: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Infinity,
    /**
     * Tour 9, T24 (seat lotT/e, German at 130 % and 200 % on 360 dp): the height between the panel's bottom and the app's
     * top bar. Unfolded (not « Lire la suite », not a reason opened), the panel stays under it: the « 120 BPM » chip the
     * step asks to touch was under the panel, its kit offer pinned.
     */
    room: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Infinity,
    /** Tour 11, P055: the style's kit left off the pads for good ([TutoKit.away]): the ready step does not say it is loaded. */
    kitAway: Boolean = false,
) {
    TutoRefocusAfterFold()
    // Tour 11, N6: the screen's own « Copier » is the one to touch; the panel shows no copy button beside it.
    val copyOnScreen = ui.need is TutoNeed.Copy && TutoHints.copyInSight > 0
    // C18T-53, V1-257: the notes written by hand all there, the words ask to copy, by the name the button shows.
    val copyWords = copyWords(ui.need)
    @Suppress("NAME_SHADOWING")
    val ui = if (copyOnScreen) ui.copy(need = null) else ui
    // REP-TUTO-2, TUTOB-58: the panel touched while « Montre-moi » shows (its buttons are off): the caption says why.
    var demoTouched by remember(ui.demo != null) { mutableStateOf(false) }
    val step = ui.current
    val chapter = ui.chapters[ui.chapter]
    val done = step.id in ui.progress.done
    val shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    val beat = com.pocketstudio.app.guide.rememberGuideBeat(animated = !reducedMotion)
    val density = LocalDensity.current
    // The unfolded panel's height, taken once for its step and then held (0: not taken yet).
    val end = ui.endShown
    // Replay t6-ha19-cases-panneau (100 %, panel open on the kick step): the cells to touch on the grid shown keep
    // their two rows above the panel; the words scroll (« Lire la suite ») in a lower room (the height taken again).
    // The same for a step on the track's sound (knobs named) with « Régler le son de la piste ↓ » on the screen (H5, H7).
    // The hits to cross out too (a gap step: « → <pad> » and its crosses were under the panel in a 4-bar Montée).
    // Control seat Da-10 (ch. 3, Japanese): in that lower room « Lire la suite » moved a long instruction by a line in
    // a window of two and a half: no effect to the eye. There, one touch on it gives the words their usual room back
    // (the whole instruction, as before the lower room), for this step, until the panel is folded.
    // T14-TUTO-4: each panel says its own ask (two panels on, the one taken away cleared the other's).
    val panel = remember { Any() }
    androidx.compose.runtime.SideEffect { TutoHints.askMaster(panel, step.check == "master" && !ui.bravo) }
    androidx.compose.runtime.DisposableEffect(panel) { onDispose { TutoHints.dropMaster(panel) } }
    var readAll by remember(step.id, ui.open, ui.progress.level) { mutableStateOf(false) }
    // The words' whole height, measured while « Lire la suite » unfolds them (0: not yet).
    var wholeWords by remember(step.id, ui.open, ui.progress.level, readAll, ui.tooSoon) { mutableIntStateOf(0) }
    val lowRoom = (TutoHints.gridInSight && (TutoHints.cells?.second?.isNotEmpty() == true || TutoHints.erase?.values?.any { it.isNotEmpty() } == true)) ||
        (TutoHints.soundButtonInSight && TutoHints.knobs.isNotEmpty()) ||
        (TutoHints.rollInSight && TutoHints.notes?.second?.isNotEmpty() == true)
    // Tour 9 F012 (t9-40, t9-52, t9-68): « Bravo » in the words' low room over the cells was cut under « Lire la suite »:
    // the step done has no cells left to touch, its banner takes its whole height (the panel's height taken again).
    // C18T-53, V1-255 and V1-262: « Suivant » touched too soon, its warning is what there is to read: whole, under the
    // step's title and its arrow; the cells wait under the panel until the next touch.
    // (T11, N15: with no cells to touch on the screen the instruction stays under its warning.)
    val warned = ui.tooSoon && lowRoom
    val cellsToTouch = lowRoom && !readAll && !ui.bravo && !warned
    // Tour 9 (D02; seat t9-65, 360 dp, 200 %, Japanese): folded, the chapter's title and line (three lines each) and two
    // lines of words made 262 dp: the rhythm grid kept 23 dp, no cell in sight. The panel's whole height, measured with its
    // head; folded over the ceiling it goes compact, for the step, until it is unfolded.
    val ceilingPx = if (ceiling == androidx.compose.ui.unit.Dp.Infinity) Int.MAX_VALUE else with(density) { ceiling.roundToPx() }
    var fullHeight by remember(step.id, ui.open, ui.progress.level, end, ui.demo != null, done) { mutableIntStateOf(0) }
    val compact = !ui.open && fullHeight > ceilingPx
    // Tour 9 (D14; seat t9-44, Dutch at 200 % on 392 dp: the step's instruction is 378 dp high, the open panel had 517 dp
    // with its head and four rows of buttons; unfolded with no bound, it went past the screen's top and its buttons out
    // of it). Unfolded by « Lire la suite » (upright), the panel reads: it may go up to the status bar, over the app's top
    // bar, the time to read (« Réduire » or another step gives it back); its buttons are measured before the words, never
    // cut. Where the whole instruction still does not fit, the panel lets go, one at a time ([shed]): its head (the
    // chapter's title, « Chapitres », the fold), then « Pourquoi ? » and the kit offer, then the row of the example and
    // « Montre-moi »; all come back with « Réduire ».
    var bottomPx by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val statusTop = androidx.compose.foundation.layout.WindowInsets.statusBars.getTop(density)
    val reading = readAll && ui.open && !end && ceiling != androidx.compose.ui.unit.Dp.Infinity && bottomPx > statusTop + 1f
    val reach = if (reading) with(density) { (bottomPx - statusTop).toDp() } else androidx.compose.ui.unit.Dp.Infinity
    var shed by remember(step.id, ui.open, ui.progress.level, readAll) { mutableIntStateOf(0) }
    // Tour 9 F009: « Pourquoi ? »'s reason opened where the panel is short (200 %, a phone on its side), the panel lets
    // go the same way (its head, the kit offer, then the row of the example) until the reason has two lines under its
    // button; all come back when it is closed (« ▾ Pourquoi ? » stays).
    var whyShed by remember(step.id, ui.open, ui.progress.level) { mutableIntStateOf(0) }
    // Tour 9 (portal, L13): the kit offer come late over a height held, taken again twice already, and the instruction
    // still without a whole line: the panel's head goes ([kitShed]), the panel staying where it is (TutoKitUnderFinger).
    var kitShed by remember(step.id, ui.open, ui.progress.level, kit != null, readAll) { mutableIntStateOf(0) }
    // T18-14, V2-157 (a phone on its side, large text): the map of parts had no room and was left out, on the very step that
    // says to look at it. The panel lets go for it the same way: its head, « Pourquoi ? » and the kit offer, then a row.
    var mapShed by remember(step.id, ui.open, ui.progress.level, readAll, room, density.fontScale) { mutableIntStateOf(0) }
    // The height the panel was offered when it let go for the map (px): offered more, it starts again whole, and the map
    // comes back (T9S3MapComesBackTest: « elle revient dès qu'il y a la place »; the height held stayed the small room's).
    val mapOffer = remember(step.id, ui.open, ui.progress.level, readAll, room, density.fontScale) { intArrayOf(0) }
    val shedHeld = if (reading) shed else maxOf(whyShed, mapShed)
    val shedAt = if (reading) shed else maxOf(whyShed, kitShed, mapShed)
    // Tour 11 (TUTO-G4, G5, V4, D06b; sweep: fr, de, ja on 360 dp at 100 and 130 %, a foldable at 200 %): with cells to
    // touch on the grid in sight, the open panel (406 dp at 100 % with the kit offer) covered every row of them. Measured
    // over the screen's least room ([TUTO_SCREEN_LEAST], unscaled: the cells keep their size), it lets go one stage at a
    // time ([cellShed]): 1, the kit offer and « Pourquoi ? »; 2, its head and the words to two lines (they scroll,
    // « Lire la suite »); 3, it shows its compact row, « Déplier » there gives it whole. Read on (« Lire la suite »), the
    // words unfold whole (Tour 7 D14) and what was shed for the cells stays shed (T14-TUTO-4).
    // « Déplier » ([cellLetOpen]) or another room (a rotation, a foldable opened) starts it again whole.
    var cellLetOpen by remember(step.id, ui.progress.level, TutoHints.arrivals) { mutableStateOf(false) }
    // Tour 14 (seat lotA/d #137, 130 %): the step done, « Bravo » has no cells left: the shed head and capped words come back.
    // T14-TUTO-4 (sweep, techno ch. 3: « Lire la suite » brought the head, the kit offer and « Pourquoi ? » back and the
    // panel covered every cell to touch): read on, what was shed for the cells stays shed; only the words unfold whole.
    var cellShed by remember(step.id, ui.open, ui.progress.level, cellLetOpen, room, ceiling, ui.bravo, warned) { mutableIntStateOf(0) }
    val wordsShed = if (readAll) 0 else cellShed
    // C18T-53, V1-129: px the panel may take without a cell to touch under it (0: not known), and the
    // height of all the panel holds but its words.
    var cellFree by remember(step.id, ui.open, ui.progress.level, cellLetOpen, room, ceiling, ui.bravo, warned) { mutableIntStateOf(0) }
    // C18T-56, V1-129: in very large text, the shed panel drops its margins and gaps too (over the grid's second row).
    var cellTight by remember(step.id, ui.open, ui.progress.level, cellLetOpen, room, ceiling, ui.bravo, warned) { mutableStateOf(false) }
    var aroundWords by remember(step.id, ui.open, ui.progress.level, cellShed) { mutableIntStateOf(0) }
    val wordsTall = remember { intArrayOf(0) }
    // Tour 9 (portal, L13): the kit offer pinned under the words raises the panel's cap on every step (F016: the map's
    // steps only), by its height and what the instruction's line and a half still lacks ([kitMissing]).
    val kitShown = step.id != READY_STEP && kit != null && ui.demo == null && !ui.bravo && !warned && shedAt < 2 && cellShed < 1
    // Lot rouges3 (TutoPanelFitsBigFontTest fr_5, 360 dp at 200 %): without the kit offer, a three-line chapter title and
    // the buttons left the instruction 0 px under the 60 % cap (« ▸ Pourquoi ? » or « Lire la suite » cut). The cap stays
    // (F003: the work in sight); the head gives the room instead: first the chapter's counter line and the progress, then
    // the title on two lines (a little smaller, never cut). Its arrow and « Chapitres » stay.
    var headShed by remember(step.id, ui.open, ui.progress.level, readAll) { mutableIntStateOf(0) }
    var held by remember(step.id, ui.open, ui.progress.level, end, cellsToTouch, readAll, shedHeld, cellShed, cellFree, cellTight, aroundWords) { mutableIntStateOf(0) }
    // Testers (lot « tuto 4 »): a height taken while « Montre-moi »'s one-line caption showed cut the step's
    // words once it ended; the end's card takes the room it needs.
    val holding = ui.open && held > 0 && !end
    // How many times the height held was taken again for the words' least room ([WordsRoom]).
    var regrown by remember(step.id, ui.open, ui.progress.level, end, cellsToTouch, readAll, shedHeld, cellShed) { mutableIntStateOf(0) }
    // Tour 6 (N31): « Lire la suite » lay over « ▸ Pourquoi ? » (a touch there read on). « Pourquoi ? » and « Lire la
    // suite » are under the scrolling words, never in them: neither under the other, « Pourquoi ? » never cut by the
    // words' room (Arabic at 130 %), the panel's height as before. The words' scroll is the step's own (the step
    // before's left its room in the height held for this one).
    // Tour 7 P6/P7 bloc 0b: the examples folded (below), the words are measured again from the start: « Lire la suite »'s
    // room, taken while the examples overflowed, is not kept under words that now fit.
    var examplesHeight by remember(step.id, ui.open, ui.progress.level) { mutableIntStateOf(0) }
    var examplesFolded by remember(step.id, ui.open, ui.progress.level) { mutableStateOf(false) }
    val words = remember(step.id, ui.open, examplesFolded, warned) { androidx.compose.foundation.ScrollState(0) }
    // Tour 7 D3 (seat lotA/a, ohat_do above the grid): the room's bottom fell inside a line of the words (half a line seen
    // above « Pourquoi ? »), and inside the kit offer's buttons. The step's lines and the offer's buttons (top, bottom), in
    // the scrolled content's own pixels: the room ends on a whole line, above a whole button.
    var rows by remember(step.id, ui.open, ui.bravo) { mutableStateOf<Map<String, List<Pair<Float, Float>>>>(emptyMap()) }
    val lines = rows.values.flatten().sortedBy { it.first }
    val content = remember(step.id, ui.open) { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }
    val laid = remember(step.id, ui.open) { arrayOfNulls<androidx.compose.ui.text.TextLayoutResult>(1) }
    val put: (String, androidx.compose.ui.layout.LayoutCoordinates, (Float) -> List<Pair<Float, Float>>) -> Unit = { key, c, of ->
        content[0]?.takeIf { it.isAttached && c.isAttached }?.localPositionOf(c, Offset.Zero)?.y?.let { base ->
            val now = of(base)
            if (rows[key] != now) rows = rows + (key to now)
        }
    }
    // C18T-53, V1-261: every text of the words gives its lines, « Bravo »'s too: the room never ends inside one.
    val lined: @Composable (String, TextStyle, Color, Modifier, FontWeight?) -> Unit = { text, style, color, m, weight ->
        val key = remember { Any().toString() }
        val drawn = remember { arrayOfNulls<androidx.compose.ui.text.TextLayoutResult>(1) }
        androidx.compose.runtime.DisposableEffect(key) { onDispose { rows = rows - key } }
        Text(text, style = style, color = color, fontWeight = weight, onTextLayout = { drawn[0] = it }, modifier = m.onGloballyPositioned { c ->
            val t = drawn[0] ?: return@onGloballyPositioned
            put(key, c) { base -> (0 until t.lineCount).map { base + t.getLineTop(it) to base + t.getLineBottom(it) } }
        })
    }
    // A new scroll's maxValue is Int.MAX_VALUE until its first measure: taken as « they scroll », « Lire la suite »'s room
    // went into the height held for the step, empty under words that fit. Only once they are measured longer than their room.
    val scrolls = words.maxValue in 1 until Int.MAX_VALUE
    // Tour 7 P6/P7 bloc 0b (docs/audits/ultra/tour-7-plan-p6-p7.md § 1.4): the blocks fold in [TutoReadability.layout]'s
    // order before the words are cut. The kit offer and « Pourquoi ? » are pinned under the words and stay (cut anyway,
    // folding them spares nothing; the kit offer is only there when the step needs it, « ▸ Pourquoi ? » is already its
    // folded form). The examples (Mode simple, under the words) fold first: words that scroll fold them, for the step.
    val lineHeight = wordsLineHeight()
    val gapPx = with(density) { 6.dp.roundToPx() }
    var moreHeight by remember { mutableIntStateOf(0) }
    if (scrolls && !examplesFolded && examplesHeight > 0) SideEffect {
        val more = if (moreHeight > 0) moreHeight else with(density) { TutoReadability.MORE_DP.dp.roundToPx() }
        val room = words.viewportSize + more + gapPx
        val rest = (words.maxValue + words.viewportSize - examplesHeight - gapPx).coerceAtLeast(0)
        val restLines = maxOf(1, kotlin.math.ceil(rest / lineHeight).toInt())
        val keep = TutoReadability.layout(room, rest.toFloat() / restLines, restLines, 0, 0, examplesHeight + gapPx, more)
        // T18-14, p01a-D13: whole or folded, never cut: [room] counts the button's place too, and kept them under words
        // that scroll (« Mesure : un tour du rythme… » cut by the fold). « Lire la suite » brings them back.
        if (!keep.examples || words.maxValue > 0) examplesFolded = true
    }
    // Tour 9 F009: kept at the step's validation (« Bravo »): a reason opened stays open until the user closes it.
    val why = (step.why ?: chapter.why.takeIf { it.isNotEmpty() }).takeIf { ui.demo == null && !warned }
    var whyOpen by rememberSaveable(why, step.id) { mutableStateOf(false) }
    // Tour 9 (F016 under F003): the kit offer's height (px) is added to the panel's cap; [kitMissing] (px): what the
    // words' least room still lacks with the offer pinned (portal, L13: at 200 % the offer, « Pourquoi ? » and the
    // buttons left the instruction 0 px), added too, taken three times at most.
    var kitTall by remember { mutableIntStateOf(0) }
    var kitMissing by remember(step.id, ui.open, ui.progress.level, kitShown, readAll, whyOpen) { mutableIntStateOf(0) }
    var kitGrown by remember(step.id, ui.open, ui.progress.level, kitShown, readAll, whyOpen) { mutableIntStateOf(0) }
    if (!whyOpen && whyShed > 0) SideEffect { whyShed = 0 }
    // Opened from the words (a phone on its side), the reason goes pinned under them with its button: the words go back
    // to their start, the instruction is read first (it was scrolled away to show the reason).
    LaunchedEffect(whyOpen, why) { if (whyOpen && why != null) words.scrollTo(0) }
    // Tour 11, G1 (seat Bd, 360 dp at 130 %): over the piano roll, its line and bar field (about 130 dp) come before its
    // rows: shed to the screen's least room, the panel left the chords 36 dp. Over the roll, it keeps their room too.
    val rollHead = if (TutoHints.rollInSight && TutoHints.notes?.second?.isNotEmpty() == true) ROLL_HEAD_ROOM else 0.dp
    val leastRoom = room - TUTO_SCREEN_LEAST - rollHead
    val cellGuard = lowRoom && ui.open && !end && !cellLetOpen && ceiling != androidx.compose.ui.unit.Dp.Infinity &&
        room != androidx.compose.ui.unit.Dp.Infinity && leastRoom > 0.dp && ui.demo == null && !ui.bravo && !warned && !(whyOpen && why != null)
    val cellPx = if (cellGuard) maxOf(with(density) { leastRoom.roundToPx() }, cellFree) else Int.MAX_VALUE
    // Lot TUTO-3, TUTOB-29: shed to the least room, the panel still lay over the grid's first row (a taller head, Arabic
    // at 200 %): one stage more (4: the squeezed row drops its bar and tightens), until a row of cells is whole above it.
    val rowBottom = TutoHints.cellsRowBottom
    // C18T-53, V1-129: what is free between the grid's two rows and the panel's least room, once the page is still, taken
    // once (the panel does not follow the page under the finger): the words are read whole in it.
    // In very large text the words stay a line or two over « Lire la suite » (T14, TUTO-4): there, the cells keep the room.
    val bigWords = density.fontScale >= TUTO_LINE_BIG_FONT
    val twoRows = with(density) { SECOND_ROW.toPx() }
    LaunchedEffect(cellGuard, TutoHints.gridInSight, rowBottom, bottomPx, room, cellShed) {
        if (!cellGuard || bigWords || cellFree > 0 || cellShed != 2 || !TutoHints.gridInSight || rowBottom.isNaN() || bottomPx <= 0f) return@LaunchedEffect
        kotlinx.coroutines.delay(SPARE_WAIT_MS)
        val screenTop = bottomPx - with(density) { room.toPx() }
        if (rowBottom - twoRows >= screenTop) cellFree = (bottomPx - rowBottom - twoRows).toInt().coerceAtLeast(0)
    }
    // Lot REP-FILTRE, S2-3: judged once the page is still, as the two below, and on the grid's two rows: judged while the page
    // still rose to the cells, the panel lost its bar and its margins for good, for rows that were whole above it.
    LaunchedEffect(cellGuard, readAll, TutoHints.gridInSight, rowBottom, TutoHints.panelTop, cellShed) {
        if (!cellGuard || readAll || cellShed != 3 || !TutoHints.gridInSight || rowBottom.isNaN()) return@LaunchedEffect
        kotlinx.coroutines.delay(SPARE_WAIT_MS)
        if (rowBottom + twoRows > TutoHints.panelTop + 1f) cellShed++
    }
    // C18T-56, V1-129: at 200 % the words keep their two lines and « Lire la suite », and the panel still lay over the
    // foot of the grid's second row: its margins and gaps go first, once the page is still, the first row whole above it.
    LaunchedEffect(cellGuard, TutoHints.gridInSight, rowBottom, TutoHints.panelTop, cellShed) {
        if (!cellGuard || !bigWords || cellTight || cellShed != 2 || !TutoHints.gridInSight || rowBottom.isNaN()) return@LaunchedEffect
        kotlinx.coroutines.delay(SPARE_WAIT_MS)
        if (rowBottom <= TutoHints.panelTop + 1f && rowBottom + twoRows > TutoHints.panelTop) cellTight = true
    }
    val tight = cellShed >= 4 || (cellTight && cellShed == 2 && !readAll)
    val squeezed = cellGuard && !readAll && cellShed >= 3
    Surface(
        color = panelColor(), shape = shape,
        // Tour 9 F003 (seats t9-11, t9-29, t9-41, t9-56): at 200 % the unfolded panel covered the whole work area (the
        // piano under it gone). Upright, it takes at most [PANEL_MAX_SHARE] of the screen's height; the words scroll in
        // what is left (their room is weighted below), the buttons stay whole.
        modifier = modifier.fillMaxWidth().then(if (readAll) Modifier else panelCap((whyOpen && why != null) || (chapter.map && map.isNotEmpty() && ui.demo == null && !ui.bravo),if (kitShown) with(LocalDensity.current) { (kitTall + kitMissing).toDp() + 6.dp } else 0.dp, room)).border(2.dp, Neon.Cyan.copy(alpha = 0.6f), shape).guideEdge(beat, Neon.Cyan).testTag("tuto_panel")
            // Tour 11 SWIPE: folded, a vertical swipe on the panel stays on it (the page behind did scroll).
            .then(if (!ui.open) Modifier.pointerInput(Unit) { detectVerticalDragGestures { change, _ -> change.consume() } } else Modifier)
            .then(if (ui.demo != null) Modifier.anyTap { demoTouched = true } else Modifier)
            .onGloballyPositioned { val b = it.boundsInWindow().bottom; if (b != bottomPx) bottomPx = b },
    ) {
        Column(
            // T14-TUTO-4 (sweep, techno ch. 3, German at 200 % on a foldable): the whole words read on rose over every
            // cell to touch. With cells in sight, reading stops at their least room: the panel sheds as it reads (D14).
            Modifier.then(if (reading) Modifier.heightIn(max = if (cellGuard) minOf(reach, with(density) { cellPx.toDp() }) else reach) else Modifier)
                .layout { m, c ->
                    if (c.hasBoundedHeight && c.maxHeight > mapOffer[0]) { if (mapShed > 0) mapShed = 0; mapOffer[0] = c.maxHeight }
                    val p = m.measure(c)
                    layout(p.width, p.height) { p.place(0, 0) }
                }
                .then(if (holding) Modifier.height(with(density) { held.toDp() }) else Modifier)
                .onSizeChanged {
                    if (!compact && it.height > 0) fullHeight = it.height
                    // The words are measured before the column that holds them.
                    if (cellGuard && cellShed == 2 && wordsTall[0] > 0) aroundWords = it.height - wordsTall[0]
                    // Reading (D14), the panel takes the words' height as it comes: it is held again once « Réduire »d.
                    if (ui.open && held == 0 && it.height > 0 && ui.demo == null && !end && !reading) held = it.height
                    if (cellGuard && !readAll && it.height > cellPx + 1 && cellShed < 3) cellShed++
                }
                .padding(horizontal = 14.dp, vertical = if (tight) 2.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (tight) 0.dp else 6.dp),
        ) {
            val fold: @Composable () -> Unit = {
                IconButton(onClick = { demoTouched = false; actions.toggle() }, modifier = Modifier.testTag("tuto_fold")) {
                    Icon(if (ui.open) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess, contentDescription = if (ui.open) tr("Replier") else tr("Déplier"))
                }
            }
            val progress: @Composable (Modifier) -> Unit = { m ->
                LinearProgressIndicator(
                    progress = { ui.doneCount / ui.total.coerceAtLeast(1).toFloat() }, color = Neon.Acid, trackColor = Neon.SurfaceHigh,
                    modifier = m.height(6.dp).clip(RoundedCornerShape(3.dp)).testTag("tuto_progress"),
                )
            }
            if ((compact && !ui.open) || squeezed) {
                // Compact and folded: the progress, then the folded line and « Déplier » in one row.
                // Squeezed over the cells (open): the same row; its « Déplier » gives the whole panel for the step.
                if (!(squeezed && tight)) progress(Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("tuto_compact")) {
                    Box(Modifier.weight(1f)) { FoldedLine(ui, done, if (squeezed) actions.withToggle { cellLetOpen = true } else actions, names, demoTouched = demoTouched, copyWords = copyWords) }
                    if (squeezed) {
                        IconButton(onClick = { cellLetOpen = true }, modifier = Modifier.testTag("tuto_fold")) {
                            Icon(Icons.Filled.ExpandLess, contentDescription = tr("Déplier"))
                        }
                        // L29, TUTOA-35: the arrow to fold the card away and free the work under it stays here too.
                        IconButton(onClick = actions.toggle, modifier = Modifier.testTag("tuto_fold_down")) {
                            Icon(Icons.Filled.ExpandMore, contentDescription = tr("Replier"))
                        }
                    } else fold()
                }
                // Squeezed, the step's buttons stay (« Je le fais » first): the user still acts from here.
                if (squeezed) ActionBar(ui, canShow, actions, mine, minePlaying, mineFirst, few = true, copyOnScreen = copyOnScreen, headGone = true)
                return@Column
            }
            if (shedAt < 1 && cellShed < 2) Row(verticalAlignment = Alignment.CenterVertically) {
                // Tour 6 (N22 fallout): the school icon (22 dp and 8 dp, decorative) gave its room to « Chapitres »: the title
                // and the chapter's line keep the room they had beside the bare list icon.
                Column(Modifier.weight(1f).clickable { demoTouched = false; actions.toggle() }.testTag("tuto_toggle")) {
                    // The chapter's whole title (testers: « Le tempo et la ton… »), on two lines when it needs them.
                    // n° 38 (200 %): three lines at most, a little smaller rather than cut.
                    // Tour 9 (T36, Spanish at 200 %): the counter's line shed for the room, a short « 8/15 » stays beside the
                    // title: one still knows which chapter this is.
                    // Only when the title still fits whole beside it (French at 200 %: « Les transitions : les passages entre
                    // les parties » was cut by the counter): the title first.
                    androidx.compose.foundation.layout.BoxWithConstraints {
                        val count = "${ui.chapter + 1}/${ui.chapters.size}"
                        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val titleStyle = MaterialTheme.typography.titleSmall
                        val countStyle = MaterialTheme.typography.bodySmall
                        val title = tutoText(chapter.title)
                        val width = constraints.maxWidth
                        // L29-TUTO-3, TUTOB-29 (320 dp at 130 %: « Les transitions : les passages entre les parties » ended
                        // « … »): the head sheds its third line only when the title still fits whole on two.
                        val titleLines = if (headShed >= 2 && remember(title, width, density, titleStyle) {
                                !measurer.measure(
                                    glued(title), titleStyle.copy(fontWeight = FontWeight.Bold), maxLines = 2,
                                    constraints = androidx.compose.ui.unit.Constraints(maxWidth = width),
                                ).hasVisualOverflow
                            }
                        ) 2 else 3
                        val withCount = headShed >= 1 && !end && remember(title, count, width, density, titleLines) {
                            countFits(measurer, density, glued(title), titleStyle, count, countStyle, width, titleLines)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WholeWordsText(
                                title, style = titleStyle, fontWeight = FontWeight.Bold, maxLines = titleLines,
                                modifier = Modifier.weight(1f, fill = false).testTag("tuto_chapter_title"),
                            )
                            if (withCount) Text(
                                count, style = countStyle, color = Neon.TextSecondary, maxLines = 1, softWrap = false,
                                modifier = Modifier.padding(start = COUNT_GAP).testTag("tuto_chapter_count"),
                            )
                        }
                    }
                    // Tour 6 (N23): the chapter's « Bravo » shown, « Chapitre 7/15 · Fait » (« Étape 1/2 » said a step left).
                    if (headShed < 1) Text(
                        // Tour 9 F019 (t9-10, t9-18): the end, no step counter (« Étape 3/3 » under a finished tutorial).
                        // P-65, N-5-53-1: steps left, their count is said once, under it ([EndCard], or the folded line).
                        listOfNotNull(
                            if (end) tr("Tuto fini : bravo !").takeIf { ui.finished }
                            else if (ui.chapterDoneNext() != null) tr("Chapitre %1\$d/%2\$d · %3\$s", ui.chapter + 1, ui.chapters.size, tr("Fait"))
                            else ui.stepCount(),
                            if (ui.progress.level == TutoLevel.Pro) tr("Pro") else tr("Facile"),
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                    )
                }
                // Tour 6 (N22): a bare list icon was not read as the chapters (seat ja took the ← arrow): its name under it,
                // whole on one line (never cut), folded or not. At most [CHAPTERS_WIDTH] wide (the list icon's 48 dp and the
                // school icon's 30): a longer word (« Hoofdstukken », 130 %) a little smaller, never wider. TUTOA-38, settled: the
                // same size as the other languages would take 18 to 50 dp from the chapter's title; the whole word and the title win.
                Column(
                    Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp, max = CHAPTERS_WIDTH).clip(RoundedCornerShape(10.dp))
                        // P-65, S-tuto2-1: off while « Montre-moi » shows (the chapters opened over it), as the panel's other buttons.
                        .clickable(enabled = ui.demo == null, onClickLabel = tr("Chapitres"), role = androidx.compose.ui.semantics.Role.Button, onClick = actions.chapters)
                        .alpha(if (ui.demo == null) 1f else 0.38f)
                        .padding(horizontal = 2.dp).testTag("tuto_chapters"),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(20.dp))
                    // Its words grow up to 130 % only: at 200 % the panel's head stays a finger high (the cells above it in sight).
                    val label = MaterialTheme.typography.labelSmall
                    val cap = minOf(1f, 1.3f / LocalDensity.current.fontScale.coerceAtLeast(0.1f))
                    val name = tr("Chapitres")
                    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                    val room = with(LocalDensity.current) { (CHAPTERS_WIDTH - 4.dp).toPx() }
                    var fit = label.copy(fontSize = label.fontSize * cap, lineHeight = label.lineHeight * cap)
                    for (k in 0 until 6) {
                        val w = measurer.measure(name, fit, maxLines = 1, softWrap = false).size.width
                        if (w <= room) break
                        val by = room / w * 0.97f
                        fit = fit.copy(fontSize = fit.fontSize * by, lineHeight = fit.lineHeight * by)
                    }
                    Text(name, style = fit, maxLines = 1, softWrap = false)
                }
                fold()
            }
            if (shedAt < 1 && headShed < 1 && cellShed < 2) progress(Modifier.fillMaxWidth())
            if (!ui.open) {
                FoldedLine(ui, done, actions, names, kitPending = kit != null || kitAway, demoTouched = demoTouched, copyWords = copyWords)
                return@Column
            }
            // Testers (lot « tuto 4 »): the end said nothing (or sent back to chapter 5): « Bravo » when all is
            // done, else the steps left, each one touch away; never « Je le fais » after the end.
            if (end) {
                EndCard(ui, actions, names, mine, minePlaying, Modifier.weight(1f, fill = false))
                return@Column
            }
            // The step's words, or in their place « Bravo » or « Montre-moi »'s caption: never one more block.
            // At least a line and a half of room (the « Bravo » banner fits where a one-line step was).
            // C18T-53, V1-129: over the cells, two lines at least, and all the room the cells leave (known once measured).
            val most = if (wordsShed >= 2) with(density) {
                val two = (MaterialTheme.typography.bodyLarge.lineHeight * 2).toPx()
                (if (wordsShed == 2 && aroundWords > 0 && cellFree > 0) maxOf(two, (cellFree - aroundWords).toFloat()) else two).toDp()
            } else if (cellsToTouch) GRID_WORDS_MAX else 240.dp
            // Audit ultra (« le panneau tient »): words longer than the room scroll, and say so at the bottom.
            // The words take the room « Pourquoi ? » and « Lire la suite » leave them (measured first, no frame late).
            // A phone on its side leaves the words a line or two: « Pourquoi ? » goes back in them there (« Lire la suite »
            // whole under them, not squeezed); on a screen high enough it is pinned under them.
            val pinned = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp >= WHY_PINNED_SCREEN
            // Fresh review of « fable-repar » (A): at 200 % the kit offer, « Pourquoi ? » and « Lire la suite » took the
            // whole room and the step's instruction had no height left. The words keep a line and a half at least: the
            // room grows by what is missing, and a height held too low for it is taken again (twice at most).
            // Only where « Pourquoi ? » is pinned: a phone on its side has its panel as before (its buttons were cut).
            // Tour 9 F009: « Pourquoi ? » opened is pinned too, its reason right under it (on a phone on its side as well).
            val whyPinned = pinned || (whyOpen && why != null)
            val lineAndHalf = if (whyPinned) with(density) { (MaterialTheme.typography.bodyLarge.lineHeight * 1.5f).roundToPx() }
                // T18-14 (seat a, screen 93): on its side, one whole line at least: « Lire la suite » left half of one, cut through its letters.
                else with(density) { MaterialTheme.typography.bodyLarge.lineHeight.roundToPx() }
            // Tour 7 P6/P7 bloc 0b (CI 353): « Lire la suite » over the cells to touch gives back the whole instruction, the
            // kit offer pinned under it or not (its card came once the packs' index was read and took the words' room):
            // there, the words' least room is their whole height, as far as the screen lets it.
            // Kept once measured (words that then fit scroll no more: their whole height is not read again).
            // Tour 9 (D14; seats t9-05, t9-44, t9-68, t9-69: at 200 % a touch moved the words by a line or three, or by
            // nothing to the eye): on every step, « Lire la suite » unfolds the whole instruction the same way.
            val whole = if ((readAll || warned) && words.maxValue in 1 until Int.MAX_VALUE) words.maxValue + words.viewportSize else 0
            if (whole > wholeWords) SideEffect { wholeWords = maxOf(wholeWords, whole) }
            val least = maxOf(lineAndHalf, if (readAll || warned) wholeWords else 0)
            // C18T-53, V1-129: whole in what the cells leave, the words need no « Lire la suite » (its row was the line missing).
            val fits = cellGuard && wordsShed == 2 && cellFree > 0 && aroundWords > 0 && words.maxValue < Int.MAX_VALUE &&
                words.maxValue + words.viewportSize <= cellFree - aroundWords
            WordsRoom(
                (if (holding) Modifier.weight(1f) else Modifier.weight(1f, fill = false)).onSizeChanged { wordsTall[0] = it.height }, holding, most, least,
                mapRoom = chapter.map && map.isNotEmpty(),
                starved = { if (regrown < 2) { regrown++; held = 0 } },
                // Only where the cap it raises applies (not unfolded by « Lire la suite », nor with the reason opened); the head goes
                // once the height held was taken again twice and failed (held again, read after [starved] in the same pass).
                // Without the offer, the head gives the room ([headShed]), twice at most, before a height is held (as the cap grows below);
                // with it, over a height held, a few px short, the head gives the same way first, then goes whole ([kitShed]).
                kitShort = if (!readAll && !(whyOpen && why != null)) { { m -> if (!kitShown) { if (!holding && headShed < 2) headShed++ } else if (holding) { if (regrown >= 2 && held > 0) { if (kitShed < 1 && (m * 3 > least || headShed >= 2)) kitShed = 1 else if (headShed < 2) headShed++ } } else if (kitGrown < 3) { kitGrown++; kitMissing += m } } } else null,
                short = if (reading) { { if (shed == shedAt && shed < 3) shed++ } } else null,
                // « Pourquoi ? » opened leaves the instruction a line at least (its first one, in sight over the reason).
                whyLeaves = if (whyOpen) with(density) { MaterialTheme.typography.bodyLarge.lineHeight.roundToPx() } else 0,
                whyMin = with(density) { MaterialTheme.typography.labelLarge.lineHeight.roundToPx() + (MaterialTheme.typography.bodyMedium.lineHeight * 2).roundToPx() },
                whyButton = with(density) { MaterialTheme.typography.labelLarge.lineHeight.roundToPx() },
                mapLeast = with(density) { (MaterialTheme.typography.bodyLarge.lineHeight * 1.5f).roundToPx() },
                moreRoom = if (moreHeight > 0) moreHeight else with(density) { TutoReadability.MORE_DP.dp.roundToPx() },
                mapShort = if (!reading && !(whyOpen && why != null)) { { if (mapShed == shedAt && mapShed < 3) mapShed++ } } else null,
                whyShort = if (!reading && whyOpen && why != null) { { if (whyShed < 3) whyShed++ } } else null,
            ) {
            Box {
            Column(
                Modifier.wholeLines(words) { rows.values.flatten() }.verticalScroll(words)
                    .onGloballyPositioned { content[0] = it },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when {
                    ui.demo != null -> DemoCaption(ui.demo, demoTouched, ui.demoTouched, tempo = ui.current.check == "tempo")
                    ui.bravo -> {
                        BravoBanner(mine, TutoController.shownMade(ui), nextChapter = ui.chapterDoneNext(), missing = ui.chapterLeft(), already = alreadyWords(ui), line = lined)
                        // C18T-53, V1-263: a part too many does not hold the step: it is said under « Bravo » too.
                        ui.note?.let { lined(it, MaterialTheme.typography.bodyMedium, Neon.Amber, Modifier.testTag("tuto_note"), null) }
                    }
                    else -> {
                        // Lot REP-FILTRE: a line that only reports (« Posé : … ») is said after the instruction.
                        val reports = TutoController.onlyReports(ui)
                        val madeLine: @Composable () -> Unit = { TutoController.shownMade(ui)?.let { lined(it, MaterialTheme.typography.bodyMedium, Neon.Acid, Modifier.testTag("tuto_made"), null) } }
                        if (!reports) madeLine()
                        if (ui.tempoLeft) lined(tr("À toi : règle-le maintenant."), MaterialTheme.typography.bodyMedium, Neon.Acid, Modifier.testTag("tuto_handed"), null)
                        // Tour 6 (N20): reached done, never touched: said, not left to look like a mistake.
                        val alreadySaid = alreadyWords(ui)
                        alreadySaid?.let { words ->
                            Column(Modifier.testTag("tuto_already")) {
                                Text(tr("Déjà fait !"), color = Neon.Acid, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(words, style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary)
                            }
                        }
                        // Control seat Da-5 (tour 6, chapter 12): « déjà fait » under « À toi : … efface » : a step the song held
                        // already asks for nothing, its words are not shown.
                        // REP-TUTO-6: where to draw, or the knob left, before the step's words, as on the folded line: lying down it was
                        // under « Lire la suite ».
                        if (!warned && noteLeads(ui)) ui.note?.let { lined(it, MaterialTheme.typography.bodyMedium, Neon.Amber, Modifier.testTag("tuto_note"), null) }
                        // C18T-53, V1-255: the warning alone while it shows; the next touch goes on.
                        if (alreadySaid == null && !warned) {
                            Row(verticalAlignment = Alignment.Top) {
                                if (done) Icon(Icons.Filled.CheckCircle, contentDescription = tr("Fait"), tint = Neon.Acid, modifier = Modifier.padding(end = 6.dp).size(20.dp).testTag("tuto_step_done"))
                                Text(copyWords ?: momentWords(ui) ?: (tutoWords(ui, kit != null || kitAway, names) + plainNotes(ui)), style = MaterialTheme.typography.bodyLarge, onTextLayout = { laid[0] = it },
                                    modifier = Modifier.testTag("tuto_text").onGloballyPositioned { c ->
                                        val t = laid[0] ?: return@onGloballyPositioned
                                        put("text", c) { base -> (0 until t.lineCount).map { base + t.getLineTop(it) to base + t.getLineBottom(it) } }
                                    })
                            }
                        }
                        if (reports) madeLine()
                        if (!warned && !noteLeads(ui)) ui.note?.let { lined(it, MaterialTheme.typography.bodyMedium, Neon.TextSecondary, Modifier.testTag("tuto_note"), null) }
                        // n° 37: in the Mode simple, each word of the trade of the step (kick, Drop, phrygienne…) said in plain words under it.
                        // Tour 9 T7: folded for room, they come back with the whole instruction (« Lire la suite »), unless the
                        // kit's card is pinned under it (they would shed the card: TutoBigFontTest, kit card at 200 %).
                        if (alreadySaid == null && !warned && copyWords == null && momentWords(ui) == null && (!examplesFolded || (readAll && kit == null))) PlainWordsOfStep(
                            shownText(ui, step.id, kit != null || kitAway), Modifier.onSizeChanged { if (it.height > 0) examplesHeight = it.height }, lined)
                        // Closed, on a phone on its side: « ▸ Pourquoi ? » in the words (opened, it is pinned under them).
                        if (why != null && !whyPinned) Why(why, false) { whyOpen = true; held = 0 }
                        if (ui.failed) Text(tr("L'exemple ne s'entend pas : monte le volume du téléphone, puis touche encore « Écouter l'exemple »."), color = Neon.Amber,
                            style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("tuto_failed"))
                    }
                }
            }
            // Control of « fable-repar » (seat c, V4; Korean at 130 %, Japanese unfolded): the words stopped at the end of
            // a line, in the middle of a sentence, with nothing to say they go on. « … » at the end of the last line in sight
            // while more is under it (silent: « Lire la suite » is what TalkBack reads).
            if (scrolls && words.canScrollForward) Text(
                "…", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan, maxLines = 1,
                modifier = Modifier.align(Alignment.BottomEnd).background(panelColor()).padding(start = 4.dp).clearAndSetSemantics { testTag = "tuto_text_cut" },
            )
            }
            // Tour 6 (T7): not on the step that says the kit is ready (« Tu n'as rien à régler » over « Télécharger le kit »).
            // Tour 7 D3 end (seats 1a #1, 2a #2, 2d #3): at the end of the words, its buttons came only after « Lire la suite ».
            // Pinned under the words, one row (« Télécharger le kit House (4 Mo) », « Plus tard »): always whole in sight.
            // It takes its room from the words above it, never from the buttons below (round 3, n° 28: an offer coming
            // late never moves the panel's buttons under a finger).
            // Tour 9, T9 (« Regarde la carte »): the map of parts pinned under the words, measured whole before them (it was the
            // last of the scrolling words and the panel's cap cut it under « Pourquoi ? »).
            if (chapter.map && map.isNotEmpty() && ui.demo == null && !ui.bravo) Box(Modifier.layoutId(MAP_ROOM)) { SongMap(map, focus = mapFocus(step, map.map { it.label })) }
            if (kitShown && kit != null) {
                LaunchedEffect(step.id) { kotlinx.coroutines.delay(KIT_SEEN_MS); TutoHints.kitSeen = true }
                androidx.compose.runtime.DisposableEffect(step.id) { onDispose { TutoHints.kitSeen = false } }
                // Tour 9 F016: one child, known to [WordsRoom] (on a map step it never takes the map's room).
                Box(Modifier.layoutId(KIT_ROOM).onSizeChanged { kitTall = it.height }) { CompositionLocalProvider(LocalKitPinned provides true) { kit() } }
            }
            // « Pourquoi ? » opened by the user: the panel takes its new height (the user's own touch, on the panel).
            // Tour 9 F009: its reason opens right under it (not up in the words), and stays at « Bravo » until closed.
            if (why != null && whyPinned && ((shedAt < 2 && cellShed < 1) || whyOpen) && (!ui.bravo || whyOpen)) Why(why, whyOpen, Modifier.layoutId(WHY_ROOM)) { whyOpen = !whyOpen; held = 0 }
            // Its room kept while the words scroll at all (shown or not, nothing moves when the end is reached).
            // Reading (D14), only once the panel has let all it could go and the words still do not fit: they page on.
            // T18-14, p01a-D13: the definitions folded, what is left may fit: the button stays, or nothing leads back to them.
            // Not where its row would cut the instruction over the cells ([fits], V1-129): there the instruction whole comes first.
            val folded = examplesFolded && !readAll && kit == null && ui.demo == null && !ui.bravo && alreadyWords(ui) == null && !warned && copyWords == null && momentWords(ui) == null
            if ((scrolls || folded) && !fits && (!reading || shedAt >= 3 || wordsShed >= 2)) WordsButtons(Modifier.layoutId(MORE_ROOM).onSizeChanged { moreHeight = it.height }, less = if (readAll) { { readAll = false } } else null, shown = words.canScrollForward || folded) {
                // The first touch unfolds the whole instruction; where the screen is too short for it, the next ones page on.
                if (!readAll) readAll = true
                else {
                    // A page on, from the first line not wholly seen (never half a line at the top).
                    val next = lines.firstOrNull { it.second > words.value + words.viewportSize + 0.5f }?.first?.toInt()
                    val to = next?.takeIf { it > words.value } ?: (words.value + words.viewportSize * 3 / 4)
                    words.animateScrollTo(minOf(words.maxValue, to))
                }
            }
            // Control « tuto2 »: unfolded by « Lire la suite », the panel covers the cells to touch: « Réduire » gives them back.
            else if (readAll) LessWords(Modifier.fillMaxWidth()) { readAll = false }
            }
            // T14-TUTO-4 (sweep, techno ch. 3: foldable at 200 %, ja at 100 %): the head shed for the cells took « Chapitres »
            // with it, and nothing led to the chapters any more: it comes back between the arrows.
            ActionBar(ui, canShow, actions, mine, minePlaying, mineFirst, few = shedAt >= 3 || (warned && headShed >= 2), copyOnScreen = copyOnScreen, headGone = !(shedAt < 1 && cellShed < 2))
        }
    }
}

/**
 * The room of the step's words (the first child of [content]) over what is pinned under them (the others: the kit offer,
 * « Pourquoi ? », « Lire la suite »), 6 dp apart. The pinned ones are measured first and whole; the words take what is
 * left of [most] (of the height given, when [holding]). [least] px (0: none) is the words' least room: the room grows
 * past [most] by what is missing, as far as the height given lets it; when [holding], [starved] is told (the height
 * held is too low).
 * Tour 9 F016 (t9-16, t9-22): on a step of the song's map ([mapRoom]) the kit offer ([KIT_ROOM]) adds its own height to
 * [most]: the map of parts, in the words, is no longer cut by the banner (as far as the height given lets it).
 */
@Composable
private fun WordsRoom(
    modifier: Modifier, holding: Boolean, most: androidx.compose.ui.unit.Dp, least: Int, mapRoom: Boolean = false, starved: () -> Unit,
    short: (() -> Unit)? = null, whyLeaves: Int = 0, whyMin: Int = 0, whyShort: (() -> Unit)? = null, kitShort: ((Int) -> Unit)? = null,
    whyButton: Int = 0, mapLeast: Int = 0, moreRoom: Int = 0, mapShort: (() -> Unit)? = null, content: @Composable () -> Unit,
) {
    androidx.compose.ui.layout.Layout(content, modifier) { ms, c ->
        val gap = 6.dp.roundToPx()
        val wide = androidx.compose.ui.unit.Constraints(maxWidth = c.maxWidth)
        // Each pinned one within what the height given leaves (as a column would), never past it.
        // Tour 9 F009: « Pourquoi ? » ([WHY_ROOM]) is measured last, in what the others and the words' least room leave
        // (its reason scrolls under its button there): opened, it never takes the instruction's line and a half.
        var fixed = 0
        val bounded = c.hasBoundedHeight
        val rest = ms.drop(1)
        val sized = arrayOfNulls<androidx.compose.ui.layout.Placeable>(rest.size)
        // Tour 9, T34 (seat lotT/a, French at 130 %; Spanish at 200 %): the map of parts, measured in a sliver, spilled over
        // « Pourquoi ? » and the words had no line left. It is measured after the others, in what they, the words' least room
        // and the « Pourquoi ? » button leave ([SongMap] is whole in it, or empty). Decided on each measure (nothing
        // remembered): the map comes back whole as soon as the room holds it again.
        val order = rest.indices.sortedBy { when (rest[it].layoutId) { WHY_ROOM -> 2; MAP_ROOM -> 1; else -> 0 } }
        val why = rest.any { it.layoutId == WHY_ROOM }
        val mapped = maxOf(least, mapLeast)
        // Closing lot (L13, French at 200 %, map_intro): « Lire la suite » counted in the map's room made a loop (the map shown,
        // the words scroll, « Lire la suite » comes, the map no longer fits and goes, the words fit, « Lire la suite » goes, the
        // map comes back): Compose never got idle. Its row is set aside for the map's measure whether it is there or not.
        var more = 0
        for (i in order) {
            if (rest[i].layoutId == MAP_ROOM && bounded) {
                // The map is whole in what it is given ([SongMap] leaves out what does not fit, all of it when its parts do not).
                val left = maxOf(c.maxHeight - (fixed - more) - maxOf(more, moreRoom + gap) - mapped - (if (why) whyButton + gap else 0), 0)
                sized[i] = rest[i].measure(wide.copy(maxHeight = left)).also { if (it.height > 0) fixed += it.height + gap else mapShort?.invoke() }
                continue
            }
            val left = if (bounded) maxOf(c.maxHeight - fixed - (if (rest[i].layoutId == WHY_ROOM && least > 0) minOf(least, whyLeaves) else 0), 0) else androidx.compose.ui.unit.Constraints.Infinity
            sized[i] = rest[i].measure(wide.copy(maxHeight = left)).also { fixed += it.height + gap }
            if (rest[i].layoutId == MORE_ROOM) more = sized[i]!!.height + gap
            if (rest[i].layoutId == WHY_ROOM && bounded && left < whyMin) whyShort?.invoke()
        }
        val kept = rest.indices.toList()
        val pinned = kept.map { sized[it]!! }
        // Tour 9, T9: the pinned map of parts ([MAP_ROOM]) adds its height to [most] too (the words keep their own room).
        val kitRoom = if (mapRoom) kept.filter { rest[it].layoutId == KIT_ROOM || rest[it].layoutId == MAP_ROOM }.sumOf { sized[it]!!.height + gap } else 0
        // Next to a map placed, the words keep [mapLeast] at least (a line and a half).
        val wordsLeast = if (rest.any { it.layoutId == MAP_ROOM } && bounded) mapped else least
        val cap = if (holding && c.hasBoundedHeight) c.maxHeight else minOf(c.maxHeight, maxOf(most.roundToPx() + kitRoom, if (wordsLeast > 0) fixed + wordsLeast else 0))
        if (holding && least > 0 && cap - fixed < least) starved()
        // Not held, the most the panel may take does not hold the words' least room: [short] is told.
        if (!holding && short != null && least > 0 && c.hasBoundedHeight && c.maxHeight - fixed < least) short()
        // The kit offer pinned and the words' least room not held: [kitShort] is told what is missing (px).
        if (kitShort != null && least > 0 && bounded && c.maxHeight - fixed < least) kitShort(least - (c.maxHeight - fixed))
        val room = maxOf(cap - fixed, 0)
        val words = ms.firstOrNull()?.measure(wide.copy(maxHeight = room))
        val height = ((words?.height ?: 0) + fixed).coerceIn(if (holding) c.minHeight else minOf(52.dp.roundToPx(), cap), maxOf(cap, c.minHeight))
        val width = (listOfNotNull(words) + pinned).maxOfOrNull { it.width }?.coerceIn(c.minWidth, c.maxWidth) ?: c.minWidth
        layout(width, height) {
            var y = 0
            words?.let { it.placeRelative(0, 0); y = it.height + gap }
            for (q in pinned) { q.placeRelative(0, y); y += q.height + gap }
        }
    }
}

/** Tour 9 F016: the kit offer's place among [WordsRoom]'s pinned children. */
private const val KIT_ROOM = "kit"

/** T18-14, V2-098: how long the kit's card stays on the panel to count as seen (left out for the cells, it goes at once). */
private const val KIT_SEEN_MS = 500L
private const val MAP_ROOM = "map"

/** « Lire la suite »'s place among [WordsRoom]'s pinned children (set aside in the map's room, there or not). */
private const val MORE_ROOM = "more"

/** Tour 9 F009: « Pourquoi ? »'s place among [WordsRoom]'s pinned children (measured last). */
private const val WHY_ROOM = "why"

/** Tour 7 D3 end: the kit offer pinned under the panel's words ([TutoKitCard] in one row); false outside the panel. */
private val LocalKitPinned = androidx.compose.runtime.staticCompositionLocalOf { false }

/**
 * Tour 7 D3: the words' room ends on a whole line. When the room's bottom ([words]' value plus its most) falls inside
 * one of [lines] (top, bottom in the scrolled content), the room stops at that line's top; the line is read on.
 */
private fun Modifier.wholeLines(words: androidx.compose.foundation.ScrollState, lines: () -> List<Pair<Float, Float>>): Modifier =
    this.layout { m, c ->
        var most = c.maxHeight
        if (c.hasBoundedHeight) {
            val s = words.value.toFloat()
            val bottom = s + most
            val cut = lines().firstOrNull { it.first < bottom - 0.5f && it.second > bottom + 0.5f }
            val room = cut?.let { (it.first - s).toInt() }
            if (room != null && room in maxOf(1, c.minHeight)..most) most = room
        }
        val p = m.measure(c.copy(maxHeight = most))
        layout(p.width, p.height) { p.place(0, 0) }
    }

/** The panel's way to the chapters, at its widest: the bare list icon's 48 dp and the school icon's 22 + 8 it replaced. */
private val CHAPTERS_WIDTH = 78.dp

/** The screen's height (dp) from which « Pourquoi ? » is pinned under the words (a phone upright, a tablet; not on its side). */
private const val WHY_PINNED_SCREEN = 480

/** L29-TUTO-2, TUTOA-50: in Facile, the trade words of the step's words explained, one plain line each, under them. */
private fun plainNotes(ui: TutoUi): String {
    val level = ui.progress.level
    fun of(s: com.pocketstudio.model.tuto.TutoStep) = TutoKit.plainNotes(s.textFor(level), level)
    // P-65, S-56-8: « 909, 808… : des machines… » was read at up to 17 steps of one course: at the first that names one.
    val machinesSaid by lazy { ui.chapters.asSequence().flatMap { it.steps }.firstOrNull { TutoKit.PLAIN_MACHINES in of(it) }?.id != ui.current.id }
    return of(ui.current).filterNot { it == TutoKit.PLAIN_MACHINES && machinesSaid }.joinToString("") { "\n" + tr(it) }
}

/** The courses' first step, « ton kit est déjà celui du style… Tu n'as rien à régler »: no kit offer under it. */
private const val READY_STEP = "ready"

/** The step's words as shown ([shownText]), translated, each pad by its name on the screen ([names]). */
internal fun tutoWords(ui: TutoUi, kitPending: Boolean, names: (String) -> String): String {
    val fr = shownText(ui, ui.current.id, kitPending)
    val words = tutoWords(fr, names)
    return if (ui.noEnding && ENDS_ON_FIN.containsMatchIn(fr)) endingOnIntro(words) else words
}

/** A song step's words ask for a part « Fin » at the end (the French source; « Intro (elle sert de Fin) » asks for none). */
private val ENDS_ON_FIN = Regex("""(?:et|,) Fin\b""")

/** Languages written without spaces between a name and what follows it. */
private val GLUED = setOf(Lang.JA, Lang.KO, Lang.ZH_CN)

/**
 * C18T-53, V1-259: [words] ask for the part « Fin » last, no button makes one in this song: it ends on its Intro played
 * again, so that button's name is said. Done on the words as translated (the course's French is their key): the last place the
 * part is named, a whole word (« am Ende » said before it is no part).
 */
private fun endingOnIntro(words: String): String {
    val intro = Scene.shownLabel("Intro")
    val lang = I18n.lang
    val at = listOfNotNull(Scene.shownLabel("Fin"), "结尾".takeIf { lang == Lang.ZH_CN }).firstNotNullOfOrNull { fin ->
        Regex(Regex.escape(fin) + if (lang == Lang.KO) "(?!나)" else if (lang in GLUED) "" else """(?![\p{L}\p{M}])""").findAll(words).lastOrNull()?.range
    } ?: return words
    var before = words.substring(0, at.first)
    var after = words.substring(at.last + 1)
    // The word before and the particle after follow the name's first and last sound.
    if (lang == Lang.ES && before.endsWith(" y ")) before = before.dropLast(2) + "e "
    if (lang == Lang.KO) after = if (after.startsWith("을")) "를" + after.drop(1) else if (after.startsWith("으로")) after.drop(1) else after
    return before + intro + after
}

/**
 * Tour 9, F061: the current step's words as shown. The ready step does not speak of the style's kit as on the
 * pads while its card offers it ([kitPending]): « le kit du disco est chargé » was said over the studio's sounds.
 */
private fun shownText(ui: TutoUi, stepId: String, kitPending: Boolean): String {
    val text = ui.current.textFor(ui.progress.level)
    return if (stepId == READY_STEP) TutoKit.readyText(text, kitPending) else text
}

/** Under the step's words: « Lire la suite », and once they are unfolded « Réduire » ([less]) beside it. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun WordsButtons(modifier: Modifier, less: (() -> Unit)?, shown: Boolean, more: suspend () -> Unit) {
    if (less == null) return MoreWords(shown, modifier.fillMaxWidth(), more)
    // T18-14, p01a-D13 (seat upright, screens 135 to 141): a row each, the two took the words' room (two lines left, the
    // definitions cut). Side by side; one over the other only where they are too wide (big font).
    androidx.compose.foundation.layout.FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        LessWords(Modifier, less)
        MoreWords(shown, Modifier, more)
    }
}

/** The Mode simple's definitions of the trade words in [french], under the step's words: [line] gives each line to the room's cut. */
@Composable
private fun PlainWordsOfStep(french: String, modifier: Modifier, line: @Composable (String, TextStyle, Color, Modifier, FontWeight?) -> Unit) {
    if (!com.pocketstudio.app.settings.observedSettings().simpleMode) return
    val said = com.pocketstudio.app.library.PlainWords.of(french)
    if (said.isEmpty()) return
    Column(modifier.testTag("wizard_plain_words"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        said.forEach { androidx.compose.runtime.key(it) { line("• $it", MaterialTheme.typography.bodySmall, Neon.TextSecondary, Modifier, null) } }
    }
}

/**
 * Under the step's words when they scroll: « Lire la suite », a touch scrolls down ([shown]; at their end the same room
 * stays, empty, so that nothing moves).
 */
@Composable
private fun MoreWords(shown: Boolean, modifier: Modifier = Modifier, more: suspend () -> Unit) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Row(
        modifier
            .then(if (shown) Modifier.clickable(onClickLabel = tr("Lire la suite"), role = androidx.compose.ui.semantics.Role.Button) { scope.launch { more() } }.testTag("tuto_text_more")
            // Its room kept, empty and silent: nothing left for TalkBack to read (fresh review, moyen).
            else Modifier.alpha(0f).clearAndSetSemantics {})
            .heightIn(min = 32.dp),
        horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(tr("Lire la suite"), style = MaterialTheme.typography.labelMedium, color = Neon.Cyan, fontWeight = FontWeight.Bold)
        Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
    }
}

/** Under the step's words unfolded over the cells to touch: « Réduire », a touch gives the words their low room back. */
@Composable
private fun LessWords(modifier: Modifier, less: () -> Unit) {
    Row(
        modifier.clickable(onClickLabel = tr("Réduire"), role = androidx.compose.ui.semantics.Role.Button, onClick = less)
            .testTag("tuto_text_less").heightIn(min = 32.dp),
        horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(tr("Réduire"), style = MaterialTheme.typography.labelMedium, color = Neon.Cyan, fontWeight = FontWeight.Bold)
        Icon(Icons.Filled.ExpandLess, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
    }
}

/** « Bravo, c'est réussi ! » in the step's text's place ([made]: what the step's button made, said instead of the hint). */
@Composable
private fun BravoBanner(mine: Boolean, made: String? = null, nextChapter: String? = null, missing: Int? = null, already: String? = null,
    line: @Composable (String, TextStyle, Color, Modifier, FontWeight?) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Neon.Acid.copy(alpha = 0.14f)).border(1.dp, Neon.Acid, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp).testTag("tuto_bravo"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(24.dp))
        Column(Modifier.padding(start = 10.dp)) {
            // n° 34 (seat A b): a chapter's last step went straight on to the next chapter; now « Bravo » for the chapter,
            // its music to hear, then the next chapter by its name.
            if (nextChapter != null) {
                line(tr("Bravo, chapitre fini !"), MaterialTheme.typography.titleSmall, Neon.Acid, Modifier.testTag("tuto_chapter_done"), FontWeight.Bold)
                already?.let { line(it, MaterialTheme.typography.bodySmall, Neon.TextPrimary, Modifier.testTag("tuto_already"), null) }
                line(
                    made ?: if (mine) tr("Écoute ton morceau tel qu'il est maintenant, puis passe au chapitre suivant : « %s ».", nextChapter)
                    else tr("Chapitre suivant : « %s ».", nextChapter),
                    MaterialTheme.typography.bodySmall, Neon.TextPrimary, if (made != null) Modifier.testTag("tuto_made") else Modifier, null,
                )
                return@Column
            }
            // N20: ticked with no gesture (the project held it): « Déjà fait ! » and why, not « Bravo » for a touch never made.
            line(if (already != null) tr("Déjà fait !") else tr("Bravo, c'est réussi !"), MaterialTheme.typography.titleSmall, Neon.Acid, Modifier, FontWeight.Bold)
            already?.let { line(it, MaterialTheme.typography.bodySmall, Neon.TextPrimary, Modifier.testTag("tuto_already"), null) }
            line(
                made ?: if (mine) tr("Écoute ton résultat, puis touche « Étape suivante » quand tu veux.") else tr("Touche « Étape suivante » quand tu veux."),
                MaterialTheme.typography.bodySmall, Neon.TextPrimary, if (made != null) Modifier.testTag("tuto_made") else Modifier, null,
            )
            // n° 30 (round 3): the chapter's last step done, an earlier one not: said, not « chapitre fini ».
            if (missing != null) line(
                tr("Ce chapitre n'est pas fini : il reste l'étape %d. Touche « Chapitres » pour y revenir.", missing),
                MaterialTheme.typography.bodySmall, Neon.Amber, Modifier.testTag("tuto_chapter_left"), null,
            )
        }
    }
}

/** N20: why the step shown is done already ([TutoUi.already]), null when it is not said. */
internal fun alreadyWords(ui: TutoUi): String? {
    if (!ui.already || ui.current.id !in ui.progress.done) return null
    return if (ui.current.manual || ui.current.listening || ui.byUser) tr("Tu as déjà fait cette étape.")
    else tr("Ton morceau avait déjà ce que demande cette étape : rien à toucher.")
}

/** The next chapter's title when the step shown is its chapter's last one and it is done (null: not a chapter's end). */
@Composable
private fun TutoUi.chapterDoneNext(): String? {
    val c = chapters[chapter]
    if (current.id !in progress.done || chapter >= chapters.lastIndex || endShown) return null
    // Tour 6 (N23): its « Bravo » on a step before the last one, the others done: the chapter's end all the same.
    if (step != c.steps.lastIndex && !chapterEndEarly) return null
    // Audit ultra round 3, n° 30 (seats A c, E b): « Bravo, chapitre fini ! » while the chapters' list said 2/3 (the
    // example left before it was heard): the chapter is finished only when each of its steps is.
    if (chapterLeft() != null) return null
    return tutoText(chapters[chapter + 1].title)
}

/** The first step of the shown chapter still to do (its number from 1), the last one shown done (null: none). */
internal fun TutoUi.chapterLeft(): Int? {
    val c = chapters[chapter]
    if (step != c.steps.lastIndex || current.id !in progress.done) return null
    val leftIds = left.map { it.id }.toSet()
    return c.steps.indexOfFirst { it.id in leftIds }.takeIf { it >= 0 }?.plus(1)
}

/** « Montre-moi »'s caption: it shows, then « à toi maintenant ». */
@Composable
private fun DemoCaption(phase: TutoDemoPhase, touched: Boolean, outside: Boolean, tempo: Boolean) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Neon.Amber.copy(alpha = 0.16f)).border(1.dp, Neon.Amber, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp).testTag("tuto_demo_caption"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Visibility, contentDescription = null, tint = Neon.Amber, modifier = Modifier.size(20.dp))
        Text(
            demoWords(phase, touched, outside, tempo), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, modifier = Modifier.padding(start = 8.dp).saidAlone(),
        )
    }
}

/** TalkBack says it by itself when it comes or changes. */
private fun Modifier.saidAlone(): Modifier = semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }

// Testers (lot « tuto 4 »): « Voilà ce qu'il fallait faire — à toi ma… » was cut on the folded line.
// Audit ultra round 1, n° 34 (seat B d): « À toi maintenant » was said while the shown value (174 BPM) was still set;
// now said once it is put back as it was, « Je remets comme avant » meanwhile.
// C18T-53, V1-199: on the tempo step, « À toi » says what there is to set.

private fun demoWords(phase: TutoDemoPhase, touched: Boolean, outside: Boolean, tempo: Boolean): String = when {
    phase == TutoDemoPhase.FADING && tempo -> tr("À toi : règle-le maintenant.")
    phase == TutoDemoPhase.FADING -> tr("Voilà ! À toi maintenant.")
    touched -> tr("La démo garde la main.")
    // P-65, S-tuto2-1: a cell touched outside the panel was taken without a word.
    outside -> tr("La démo joue encore.")
    phase == TutoDemoPhase.HOLDING -> tr("Voilà. Je remets comme avant…")
    else -> tr("Regarde, je le fais…")
}

/**
 * A tap anywhere on it, seen before what is under it: a button that is off keeps the touch to itself without a word. The
 * fold, which answers, takes the word back; « Arrêter » ends the demonstration and the word with it.
 */
private fun Modifier.anyTap(onTap: () -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        while (true) {
            val e = awaitPointerEvent(PointerEventPass.Initial)
            val c = e.changes.firstOrNull { it.id == down.id } ?: break
            if ((c.position - down.position).getDistance() > viewConfiguration.touchSlop) break
            if (!c.pressed) { onTap(); break }
        }
    }
}

/**
 * The folded panel's line, always [FOLDED_LINE] high: « Montre-moi »'s caption (« Arrêter » beside
 * it), a step done (« ✓ Réussi » and « Étape suivante → », one touch), else the step's words (a
 * touch unfolds them).
 */
@Composable
private fun FoldedLine(ui: TutoUi, done: Boolean, actions: TutoActions, names: (String) -> String = { it }, kitPending: Boolean = false, demoTouched: Boolean = false, copyWords: String? = null) {
    val shape = RoundedCornerShape(12.dp)
    val line = Modifier.fillMaxWidth().height(foldedLineHeight()).clip(shape)
    when {
        // Tour 9, F002 (seats t9-47, t9-60): « Voilà ! À toi maintenant. » and « Arrêter » were all the line said, the step's
        // button (« Créer la partie … ») unseen: once the demonstration hands over, its button is on the line.
        // Still the demonstration's line while it fades (« tuto_demo_caption »): its end is not taken as reached early.
        ui.demo == TutoDemoPhase.FADING && ui.need != null -> Box(Modifier.testTag("tuto_demo_caption")) {
            NeedLine(line, shape, ui.need, ui.progress.style) { actions.stopDemo(); actions.need() }
        }
        ui.demo != null -> Row(
            line.background(Neon.Amber.copy(alpha = 0.16f)).border(1.dp, Neon.Amber, shape).padding(start = 10.dp).testTag("tuto_demo_caption"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Visibility, contentDescription = null, tint = Neon.Amber, modifier = Modifier.size(20.dp))
            Text(demoWords(ui.demo, demoTouched, ui.demoTouched, tempo = ui.current.check == "tempo"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 8.dp).saidAlone())
            // Lot L28-TUTO-1, CMA-70: « À toi maintenant » hands over with the way to do it (the project is already back during FADING).
            if (ui.demo == TutoDemoPhase.FADING && ui.current.spot.isNotEmpty()) DoChip(actions.doIt)
            else TextButton(onClick = actions.stopDemo, modifier = Modifier.testTag("tuto_show")) { Text(tr("Arrêter"), maxLines = 1) }
        }
        ui.endShown -> Row(
            line.background(Neon.Acid.copy(alpha = 0.14f)).border(1.dp, Neon.Acid, shape).clickable(onClick = actions.toggle).padding(horizontal = 10.dp).testTag("tuto_end_folded"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
            Text(
                if (ui.finished) tr("Tuto fini : bravo !") else trCount(ui.left.size, "Il te reste %d étape", "Il te reste %d étapes"),
                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 6.dp),
            )
        }
        // n° 34: a chapter's end folded: « Bravo » first, unfolded by a touch (its music, then the next chapter), never skipped.
        // Tour 9, F002 (seat t9-11): it said no « Chapitre suivant »; now beside « Bravo », one touch.
        // C18T-53, V1-263: a part too many at the song's start is named here too, in the place of « Bravo ».
        done && (ui.chapterDoneNext() != null || ui.tooMany != null) -> Row(line.background(Neon.Acid.copy(alpha = 0.14f)).border(1.dp, Neon.Acid, shape).testTag("tuto_bravo"),
            verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).fillMaxHeight().clickable(onClickLabel = tr("Déplier"), onClick = actions.toggle).padding(start = 10.dp, end = 4.dp)
                    .testTag("tuto_chapter_end_folded"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (ui.chapterDoneNext() != null) Icons.Filled.EmojiEvents else Icons.Filled.CheckCircle, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
                Text(ui.tooMany?.let(::tooManyWords) ?: tr("Bravo, chapitre fini !"), color = Neon.Acid, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 6.dp))
            }
            Row(
                Modifier.fillMaxHeight().clickable(onClick = actions.next).padding(horizontal = 10.dp)
                    .testTag(if (ui.chapterDoneNext() != null) "tuto_chapter_next_folded" else "tuto_next_folded"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(if (ui.chapterDoneNext() != null) tr("Chapitre suivant") else tr("Étape suivante"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.End,
                    modifier = Modifier.widthIn(max = 120.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 4.dp).size(18.dp))
            }
        }
        done -> Box(line.background(Neon.Acid.copy(alpha = 0.14f)).border(1.dp, Neon.Acid, shape).testTag("tuto_bravo")) {
            Row(
                Modifier.fillMaxSize().clickable(onClick = actions.next).padding(horizontal = 10.dp).testTag("tuto_next_folded"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
                Text(if (ui.bravo) tr("Réussi") else tr("Fait"), color = Neon.Acid, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    maxLines = 1, modifier = Modifier.padding(start = 6.dp))
                Box(Modifier.weight(1f))
                Text(tr("Étape suivante"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 4.dp).size(18.dp))
            }
        }
        // Testers (lot « tuto 5 »): the step's next button (« Copier sur les mesures suivantes »…) on the folded line
        // itself, one touch; it was hidden until the panel was unfolded.
        ui.need != null -> NeedLine(line, shape, ui.need, ui.progress.style, actions.need)
        // Audit ultra round 1, n° 34 (seat A b, 200 %): « À toi : sur le pad « Clap », t… » said nothing; two lines of
        // the step, and « Lire » (a touch unfolds the rest).
        else -> Row(
            line.clickable(onClickLabel = tr("Lire la suite"), onClick = actions.toggle).testTag("tuto_folded_text"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Lot L01, TUTOA-29: what « Je le fais » left to do (« Glisse vers le bas le curseur entouré : … ») before the step's words.
            // C18T-53, V1-267: the strips done, counted (« 1 piste sur 2 »), come first: two lines hold little more.
            // V1-263: so does the part too many at the song's start; V1-199: the tempo « Montre-moi » left to set.
            val count = (ui.tooMany?.let(::tooManyWords) ?: ui.note?.takeIf { noteLeads(ui) })?.let { "$it · " }.orEmpty()
            Text(TutoController.shownMade(ui).takeUnless { TutoController.onlyReports(ui) } ?: tr("À toi : règle-le maintenant.").takeIf { ui.tempoLeft } ?: copyWords ?: (count + tutoWords(ui, kitPending, names)), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            // CMA-70: the demonstration seen, the step still to do: « Je le fais » rather than « Lire » (the line still unfolds).
            if (ui.shown == ui.current.id && ui.current.spot.isNotEmpty()) DoChip(actions.doIt)
            else Row(Modifier.padding(start = 6.dp).testTag("tuto_folded_more"), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Lire"), style = MaterialTheme.typography.labelMedium, color = Neon.Cyan, fontWeight = FontWeight.Bold, maxLines = 1)
                Icon(Icons.Filled.ExpandLess, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** C18T-53, V1-263: the part too many at the song's start, in a few words ([TutoUi.tooMany]). */
private fun tooManyWords(label: String): String = tr("« %s » en trop au début", Scene.shownLabel(label))

/** CMA-70: « Y aller » on the folded line after « Montre-moi », one touch (P-11, S-n11-3: « Je le fais » did not say that it only leads there). */
@Composable
private fun DoChip(onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp).testTag("tuto_demo_do")) {
        Icon(Icons.Filled.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(" " + tr("Y aller"), fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** The step's button on the folded line ([TutoUi.need]), one touch. */
@Composable
private fun NeedLine(line: Modifier, shape: androidx.compose.ui.graphics.Shape, need: TutoNeed, style: String, onClick: () -> Unit) {
    Row(
        line.background(Neon.Amber.copy(alpha = 0.14f)).border(1.dp, Neon.Amber, shape).clickable(onClick = onClick).padding(horizontal = 10.dp)
            .testTag("tuto_need_folded"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(needLabel(need, style), color = Neon.Amber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Neon.Amber, modifier = Modifier.size(18.dp))
    }
}

/** The folded panel's line: a finger's height at least, whatever it says. */
private val FOLDED_LINE = 48.dp

/**
 * The folded line's height: [FOLDED_LINE], or two lines of the step's words when the font is big (n° 34: at
 * 200 % one line held « À toi : sur le pad « Clap », t… »). The same for every state of the line.
 */
@Composable
internal fun foldedLineHeight(): androidx.compose.ui.unit.Dp {
    // Two lines as the text lays them out (its line height and the font's own room above and below), and a margin.
    // Tour 7, P6: measured on a character of the language's own script (a CJK, Devanagari or Arabic line is higher).
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyMedium
    val w = TutoReadability.witness(com.pocketstudio.model.i18n.I18n.lang)
    val two = with(LocalDensity.current) { measurer.measure("$w\n$w", style).size.height.toDp() } + 8.dp
    return maxOf(FOLDED_LINE, two)
}

/**
 * Tour 7, P6: the height (px) of one line of the words, what [TutoReadability.layout] counts in: the type's line height,
 * or more where a line of the language's own script ([TutoReadability.witness]) lays out higher (CJK, Devanagari, Arabic).
 */
@Composable
internal fun wordsLineHeight(): Float {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyLarge
    val w = TutoReadability.witness(com.pocketstudio.model.i18n.I18n.lang)
    val pitch = measurer.measure("$w\n$w", style).size.height - measurer.measure(w, style).size.height
    return maxOf(with(LocalDensity.current) { style.lineHeight.toPx() }, pitch.toFloat())
}

/** The part a structure step is about, lit on the map: « Écoute la Montée » → "Montée" (null: none). */
internal fun mapFocus(listen: String): String? = when {
    listen.startsWith("part:") -> listen.removePrefix("part:")
    listen.startsWith("vs:") -> listen.substringAfterLast(':')
    else -> null
}.takeIf { !it.isNullOrBlank() }

/**
 * P-65, S-parties-2: the part [step] is about among the map's [labels]. A step that plays chosen bricks (« parts:bass,hat »)
 * names its part in its words, in the course's own French: « Écoute l'Intro 2 : … » → "Intro 2".
 */
internal fun mapFocus(step: com.pocketstudio.model.tuto.TutoStep, labels: List<String>): String? = mapFocus(step.listen) ?: run {
    if (!step.listen.startsWith("parts:")) return null
    val named = step.text.removePrefix("Écoute ").replace(Regex("^(?:l'|la |le )"), "")
    labels.distinct().sortedByDescending { it.length }.firstOrNull { named.startsWith(it) && named.getOrNull(it.length)?.isLetterOrDigit() != true }
}

/** What the big button of a step does, and its words. */
private enum class Primary { NEXT, NEED, DO, MARK, MINE, LISTEN, NONE }

private fun primaryOf(ui: TutoUi, mineFirst: Boolean, asUndone: Boolean = false): Primary {
    val s = ui.current
    return when {
        // A step done that stays shown (an example heard to its end): on to the next one.
        !asUndone && s.id in ui.progress.done && !ui.endShown -> Primary.NEXT
        ui.need != null -> Primary.NEED
        s.spot.isNotEmpty() -> Primary.DO
        s.manual -> Primary.MARK
        // Testers (lot « tuto 3 »): « Écoute toute ta batterie » plays the user's own drums first, then the example.
        s.listening && mineFirst -> Primary.MINE
        s.listen.isNotEmpty() -> Primary.LISTEN
        else -> Primary.NONE
    }
}

/**
 * The action bar (owner, 2026-10-28: « plus professionnelle, qu'on voie où toucher »): the step's
 * main action as a big filled button, the example and « Montre-moi » as two clear buttons with
 * their icon and their words, then « ← Précédent » and « Suivant → » with their words. Each row
 * shares its width (two lines of text at 130 %), the arrows turn round in a right-to-left language.
 */
@Composable
internal fun ActionBar(ui: TutoUi, canShow: Boolean, actions: TutoActions, mine: Boolean, minePlaying: Boolean, mineFirst: Boolean, few: Boolean = false, copyOnScreen: Boolean = false, goInSight: Boolean = false, headGone: Boolean = false) {
    val step = ui.current
    // L29, TUTOA-32 (seats t9-06, t9-12): a listening step got done while shown (the example ended, the user's song
    // played): its big button stays in its place with its role (« Arrêter » stops, « Écouter l'exemple » replays), and
    // « Suivant → » keeps its own place (no taller « Étape suivante » pushing the rows up). A step already done on
    // arrival shows its way on alone; so does one with « Bravo » (a listening step never ticks with it).
    val arrivedDone = remember(step.id) { step.id in ui.progress.done }
    val kept = if (!copyOnScreen && !arrivedDone && !ui.endShown && !ui.bravo && step.id in ui.progress.done)
        primaryOf(ui, mineFirst, asUndone = true).takeIf { it == Primary.LISTEN || it == Primary.MINE } else null
    val primary = kept ?: if (copyOnScreen) Primary.NONE else primaryOf(ui, mineFirst).let { if (goInSight && it == Primary.DO && step.spot != TutoController.KEY_SPOT) Primary.NONE else it }
    val wayOnBig = primary == Primary.NEXT
    val busy = ui.preparing || ui.playing
    val big = Modifier.fillMaxWidth().heightIn(min = 52.dp)
    val filled = ButtonDefaults.buttonColors(containerColor = Neon.Cyan, contentColor = Neon.OnAccent)
    val chapterEnd = ui.chapterDoneNext() != null
    val lyingDown = androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenHeightDp < WHY_PINNED_SCREEN && it.screenWidthDp > it.screenHeightDp }
    val listenBeside = lyingDown && primary == Primary.NEED && ui.need is TutoNeed.Course && step.listen.isNotEmpty() && LocalDensity.current.fontScale < TUTO_LINE_BIG_FONT
    // Lot REP-FILTRE, S2-3: [snug]: in very large letters with the head shed, the row holds four: the arrows, « Chapitres »
    // and the main button, which gives its icon and its wide sides to its words. On a row of its own it stays as it was.
    val primaryButton: @Composable (Boolean) -> Unit = { snug ->
        val room = if (snug) SNUG_PADDING else ButtonDefaults.ContentPadding
        when (primary) {
        // Tour 9 F004/F005 (seats t9-12, t9-74, t9-39, t9-40): the step done has one way on, in « Suivant → »'s own place
        // (bottom, at the end): the finger aimed at « Suivant » when the example ended now finds « Étape suivante → »,
        // not « Écouter l'exemple » come up in its place; never two « suivant » at once.
        Primary.NEXT -> Unit
        Primary.NEED -> {
            // Tour 7 (audit « Fable », R-C): a chapter opened from the list on a project that lacks what the chapters
            // before make. One touch lays it; the other way is to go and make it.
            val course = ui.need as? TutoNeed.Course
            if (course != null) {
                Text(tr("Il te manque ce que font les chapitres d'avant."), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("tuto_need_course"))
            }
            // Tour 7 (seat d): a step that works in a part the song has no more (« Montée » renamed): the button alone
            // said nothing of why; the step that makes the part needs no such word.
            // Tour 8 (seat d, V2): a part that is there, empty, is not said missing; its button fills it.
            val part = (ui.need as? TutoNeed.Part)?.takeUnless { step.check.startsWith("part:") || ui.partEmpty }
            if (part != null) {
                Text(tr("Il n'y a pas de partie « %s » dans ton morceau : cette étape se fait dedans.", Scene.shownLabel(part.label)),
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("tuto_need_why"))
            }
            val lay: @Composable (Modifier) -> Unit = { m ->
                Button(onClick = actions.need, enabled = ui.demo == null, colors = filled, modifier = m.heightIn(min = 52.dp).testTag("tuto_need")) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  " + needLabel(ui.need!!, ui.progress.style), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
            val goThere: @Composable (Modifier) -> Unit = { m ->
                if (course != null) TextButton(onClick = { actions.goTo(course.chapter - 1, 0) }, modifier = m.heightIn(min = 48.dp).testTag("tuto_need_goto")) {
                    Text(tr("Aller au chapitre %d", course.chapter), textAlign = TextAlign.Center)
                }
            }
            // T18-14 (second seat a, screen 134): on a phone lying down the two ways share a row, the example with them, and
            // the instruction has the rows saved.
            if (course != null && lyingDown) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                lay(Modifier.weight(1f))
                goThere(Modifier.weight(1f))
                if (listenBeside && !few) OutlinedButton(onClick = actions.listen, contentPadding = SECONDARY_PADDING, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuto_listen")) { ListenContent(ui, busy) }
            } else {
                lay(Modifier.fillMaxWidth())
                goThere(Modifier.fillMaxWidth())
            }
        }
        Primary.DO -> Button(onClick = actions.doIt, enabled = ui.demo == null, colors = filled, contentPadding = room, modifier = big.testTag("tuto_do")) {
            if (!snug) Icon(Icons.Filled.TouchApp, contentDescription = null, modifier = Modifier.size(20.dp))
            // Tour 9, T26 (Pro): the key step's way to its sheet said only « Je le fais », and nothing else led to the key;
            // the button says where it goes.
            // Series 4, N11: the step's words name « Y aller »; the button says it too, its way under it.
            if (snug) SnugLabel(tr("Y aller"), if (step.spot == TutoController.KEY_SPOT) tr("Tonalité du morceau") else null)
            else if (step.spot == TutoController.KEY_SPOT) {
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("Y aller"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(tr("Tonalité du morceau"), style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center, modifier = Modifier.testTag("tuto_key_chip"))
                }
            } else Text("  " + tr("Y aller"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Primary.MARK -> Button(onClick = actions.markDone, colors = filled, contentPadding = room, modifier = big.testTag("tuto_mark")) {
            if (!snug) Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(20.dp))
            if (snug) SnugLabel(if (step.spot.isEmpty()) tr("J'ai compris") else tr("C'est fait"))
            else Text("  " + if (step.spot.isEmpty()) tr("J'ai compris") else tr("C'est fait"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Primary.MINE -> Button(onClick = actions.playMine, colors = filled, contentPadding = room, modifier = big.testTag("tuto_play_mine")) {
            if (!snug) Icon(if (minePlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
            if (snug) SnugLabel(if (minePlaying) tr("Arrêter") else tr("Écouter ton résultat"))
            else Text("  " + if (minePlaying) tr("Arrêter") else tr("Écouter ton résultat"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Primary.LISTEN -> Button(onClick = actions.listen, colors = filled, contentPadding = room, modifier = big.testTag("tuto_listen")) {
            // Being prepared, the wheel stays: nothing else says it.
            if (snug && !ui.preparing) SnugLabel(if (busy) tr("Arrêter l'écoute") else tr("Écouter l'exemple")) else ListenContent(ui, busy)
        }
        Primary.NONE -> Unit
    } }
    // The secondary buttons' words (what [besideFits] measures), each with its button.
    val words = ArrayList<String>()
    // Tour 9 (F014, t9-20, German at 200 %): « Dein Ergebnis anhören » shrank, « Beispiel anhören » beside it did not;
    // side by side, their words share one size (the smallest any of them needs).
    val shared = remember(step.id, primary, mine, chapterEnd, canShow, LocalDensity.current, androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp) { SharedLabelSize() }
    // [few]: the panel reads a long instruction (Tour 9, D14): the example's and « Montre-moi »'s row lets it the room.
    val secondaries = if (few) emptyList() else buildList<@Composable RowScope.() -> Unit> {
        // A step done: the user's own result first, then the example to compare.
        if (primary == Primary.NEXT && mine && (!step.listening || mineFirst || chapterEnd)) {
            val label = if (minePlaying) tr("Arrêter") else if (chapterEnd) tr("Écouter mon morceau") else tr("Écouter ton résultat")
            words += label
            add {
                OutlinedButton(onClick = actions.playMine, contentPadding = SECONDARY_PADDING, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuto_play_mine")) {
                    Icon(if (minePlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    SecondaryLabel(" $label", shared, 0)
                }
            }
        }
        if (step.listen.isNotEmpty() && primary != Primary.LISTEN && !listenBeside) {
            words += if (busy) tr("Arrêter l'écoute") else tr("Écouter l'exemple")
            add {
                OutlinedButton(onClick = actions.listen, contentPadding = SECONDARY_PADDING, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuto_listen")) { ListenContent(ui, busy, shared) }
            }
        }
        // F005: « C'est fait » on a step already done said nothing it does.
        if (step.manual && primary != Primary.MARK && primary != Primary.NEXT) {
            words += tr("C'est fait")
            add {
                OutlinedButton(onClick = actions.markDone, contentPadding = SECONDARY_PADDING, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuto_mark")) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    SecondaryLabel(" " + tr("C'est fait"), shared, 2)
                }
            }
        } else if (canShow && primary != Primary.NEXT) {
            val showing = ui.demo != null
            words += if (showing) tr("Arrêter") else tr("Montre-moi")
            add {
                OutlinedButton(
                    onClick = if (showing) actions.stopDemo else actions.showMe, contentPadding = SECONDARY_PADDING,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tuto_show"),
                ) {
                    Icon(if (showing) Icons.Filled.Stop else Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    SecondaryLabel(" " + if (showing) tr("Arrêter") else tr("Montre-moi"), shared, 2)
                }
            }
        }
    }
    val back = ui.chapter > 0 || ui.step > 0
    // Lot TUTO-ECRANS (360 dp at 200 %): the main button alone, « ← Précédent » and « Suivant → » under it took a row of
    // their own, and the grid's cells went under the panel. With a very big font and no other button, the two arrows
    // stand beside the main button, each with its word under it (lot L32, LOT-TUTO-ECRANS-4: icons alone said nothing).
    val arrowsBeside = secondaries.isEmpty() && primary in ARROWS_BESIDE &&
        LocalDensity.current.fontScale >= TUTO_LINE_BIG_FONT
    if (arrowsBeside) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            ArrowWithWord(Icons.AutoMirrored.Filled.ArrowBack, tr("Précédent"), "tuto_prev", back && ui.demo == null, actions.previous, width = ARROW_WORD_ROW)
            // Lot REP-FILTRE, S2-3: the head shed, the chapters are named here too, at the panel's shortest.
            if (headGone) ArrowWithWord(Icons.AutoMirrored.Filled.List, tr("Chapitres"), "tuto_chapters", ui.demo == null, actions.chapters, Neon.TextPrimary, ARROW_WORD_ROW)
            Box(Modifier.weight(1f)) { primaryButton(headGone) }
            ArrowWithWord(Icons.AutoMirrored.Filled.ArrowForward, tr("Suivant"), "tuto_next", ui.demo == null, actions.next, width = ARROW_WORD_ROW)
        }
        return
    }
    primaryButton(false)
    // Testers (lot « tuto 4 »): a step done had one more row of buttons than when it began, in the same held
    // height: its words went under the green button. Done, its other buttons share « Précédent »'s row…
    // Audit ultra round 2, n° 23 (seat A a, 200 %): … when their words fit there whole; else (a big font, a long
    // language) they get a row of their own, « ← Précédent » and « Suivant → » in words under them (it was « Éco… »
    // twice and an arrow).
    val nextWords = if (chapterEnd) tr("Chapitre suivant") else tr("Étape suivante")
    // FIX-T144 (CI 1013): with the head shed, the way to the chapters stands in the steps' row; the other buttons
    // then keep a row of their own, not to crowd it.
    val beside = primary == Primary.NEXT && !headGone && besideFits(words, nextWords)
    // In very large letters always: a panel short of height cut the foot of the words in the ordinary buttons.
    val tightRow = headGone && (LocalDensity.current.fontScale >= TUTO_LINE_BIG_FONT || !chaptersFit(if (wayOnBig) nextWords else null))
    // The step done's one way on, filled, at the row's end where « Suivant → » stands while the step is on.
    val nextBig: @Composable (Modifier) -> Unit = { m ->
        Button(
            onClick = actions.next, colors = ButtonDefaults.buttonColors(containerColor = Neon.Acid, contentColor = Neon.OnAccent),
            contentPadding = SECONDARY_PADDING, modifier = m.heightIn(min = 48.dp).testTag("tuto_next_big"),
        ) {
            WholeWordsText("$nextWords ", textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
    if (secondaries.isNotEmpty() && !beside) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        secondaries.forEach { it() }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (beside) 6.dp else 0.dp), verticalAlignment = Alignment.CenterVertically) {
        // Tour 9 (F013, t9-02): during « Montre-moi » the steps stay put: a finger aiming at « Arrêter » beside them
        // hit « Suivant » and got « Cette étape n'est pas encore faite ». They stay in their place, inert.
        val still = ui.demo == null
        if (beside && secondaries.isNotEmpty()) {
            // L28-TUTO-2, TUTOA-33: an arrow alone said nothing to the eye (« 上一步 » only for TalkBack): the arrow
            // with « Précédent » written under it, as at a very big font.
            ArrowWithWord(Icons.AutoMirrored.Filled.ArrowBack, tr("Précédent"), "tuto_prev", back && still, actions.previous)
            secondaries.forEach { it() }
            // Tour 7 (D7) and tour 9 F004/F005: one way on only, the filled one, where « Suivant → » stood.
            // Testers (lot « tuto 5 »): the way on stays where « Suivant → » was (a quick touch there replayed the example).
            nextBig(Modifier.weight(1f, fill = false))
            return@Row
        }
        // Lot REP-FILTRE, S2-3 (200 %, 360 dp): the two ways in words left « Chapitres » 5 dp between them; the three then
        // share the row, each arrow beside its word, smaller; the step done, the arrows have their word under them.
        if (tightRow && !wayOnBig) {
            val third = Modifier.weight(1f)
            ArrowBesideWord(Icons.AutoMirrored.Filled.ArrowBack, tr("Précédent"), "tuto_prev", back && still, actions.previous, third)
            ArrowBesideWord(Icons.AutoMirrored.Filled.List, tr("Chapitres"), "tuto_chapters", still, actions.chapters, third, Neon.TextPrimary)
            ArrowBesideWord(Icons.AutoMirrored.Filled.ArrowForward, tr("Suivant"), "tuto_next", still, actions.next, third, after = true)
            return@Row
        }
        if (tightRow) ArrowWithWord(Icons.AutoMirrored.Filled.ArrowBack, tr("Précédent"), "tuto_prev", back && still, actions.previous, width = ARROW_WORD_ROW)
        else TextButton(onClick = actions.previous, enabled = back && still, modifier = Modifier.heightIn(min = 44.dp).testTag("tuto_prev")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(" " + tr("Précédent"), maxLines = 1)
        }
        // Testers: two ways on (« Étape suivante » and « Suivant → ») puzzled them; the step done has only the filled one,
        // in « Suivant → »'s place (n° 23, F004).
        // FIX-T144 (CI 1013, fr pro): a step done with the head shed held only « Étape suivante → »: the chapters
        // stood nowhere. « Chapitres » stays between the steps, as while the step is on.
        if (wayOnBig) Row(Modifier.weight(1f).padding(start = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
            if (headGone) ArrowWithWord(Icons.AutoMirrored.Filled.List, tr("Chapitres"), "tuto_chapters", still, actions.chapters, Neon.TextPrimary, ARROW_WORD_ROW)
            nextBig(Modifier.weight(1f, fill = false))
        }
        else Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (headGone) ArrowWithWord(Icons.AutoMirrored.Filled.List, tr("Chapitres"), "tuto_chapters", still, actions.chapters, Neon.TextPrimary, ARROW_WORD_ROW)
        }
        if (!wayOnBig) TextButton(onClick = actions.next, enabled = still, modifier = Modifier.heightIn(min = 44.dp).testTag("tuto_next")) {
            Text(tr("Suivant") + " ", maxLines = 1)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * The end of the tutorial, in the step's place: « Bravo » and what to do now when every step is
 * done; else the steps left (in Pro an example not listened to is not one), each one touch away.
 */
@Composable
private fun EndCard(ui: TutoUi, actions: TutoActions, names: (String) -> String = { it }, mine: Boolean = false, minePlaying: Boolean = false, modifier: Modifier = Modifier) {
    val left = ui.left
    // Tour 9 F007 (seats t9-12, t9-28…30): « … et 6 autres » was words to read, not a way to them: one touch lists them all.
    var all by remember(left.size) { mutableStateOf(false) }
    // Tour 9 F006 (seats t9-05, t9-12, t9-42, t9-63): « Revenir à l'étape » at the bottom of the scrolling list was cut at
    // the panel's edge (200 %, a long list): pinned under the list, whole, the list scrolling above it.
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Column(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()).testTag("tuto_end"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (left.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(28.dp))
                Text(tr("Bravo, ton morceau est fini ! Tu peux tout réécouter et continuer à le changer."), color = Neon.Acid, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp).testTag("tuto_finished"))
            }
            if (mine) PlayMineButton(actions, minePlaying)
            return@Column
        }
        // n° 30 (round 3, seat A c): the last chapter's end had no way to hear the song made.
        if (mine) PlayMineButton(actions, minePlaying)
        Text(trCount(left.size, "Il te reste %d étape. Touche-la pour y aller :", "Il te reste %d étapes. Touche-en une pour y aller :"), color = Neon.Amber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("tuto_left_count"))
        // L29-TUTO-1, TUTOA-37 (t9-28): « … et 1 autre » took a touch for one row: one more than [END_LIST] is listed whole.
        val listAll = all || left.size <= END_LIST + 1
        left.take(if (listAll) left.size else END_LIST).forEach { s ->
            val (c, i) = ui.placeOf(s)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).background(Neon.SurfaceHigh)
                    .clickable { actions.goTo(c, i) }.padding(horizontal = 10.dp, vertical = 6.dp).testTag("tuto_left_${s.id}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Chapitre %1\$d/%2\$d · %3\$s", c + 1, ui.chapters.size, tutoText(ui.chapters[c].title)), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(tutoWords(s.textFor(ui.progress.level), names), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
            }
        }
        if (!listAll) TextButton(onClick = { all = true }, modifier = Modifier.heightIn(min = 48.dp).testTag("tuto_end_more")) {
            Text(trCount(left.size - END_LIST, "… et %d autre (liste ≡)", "… et %d autres (liste ≡)"), style = MaterialTheme.typography.bodyMedium, color = Neon.Cyan)
        }
    }
        // Tour 9, series 4, T2 (seat c: pt-BR, 200 %): « Fermer le tuto » at the bottom of the scrolling « Bravo » was cut at
        // the panel's edge: the end's two buttons are pinned under it, whole, like « Revenir à l'étape » (F006).
        if (left.isEmpty()) {
            OutlinedButton(onClick = actions.restart, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_restart_finished")) {
                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" " + restartTutoLabel(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // Tour 6 (N13): grey words with no frame under two framed buttons said nothing touchable: framed like them.
            OutlinedButton(onClick = actions.quit, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_end_close")) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" " + tr("Fermer le tuto"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        // N13: framed too (the end's card, one look for its buttons).
        if (ui.atEnd && left.isNotEmpty()) OutlinedButton(onClick = actions.leaveEnd, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_end_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            WholeWordsText(" " + tr("Revenir à l'étape"), textAlign = TextAlign.Center)
        }
    }
}

/**
 * Whether « ← », the secondary buttons ([words]) and the way on ([nextWords]) fit on one row with each button's
 * longest word whole at the smallest size [com.pocketstudio.ui.WholeWordsText] would shrink it to, and (P-11, S-n11-3)
 * the secondary buttons' words on two lines.
 */
@Composable
private fun besideFits(words: List<String>, nextWords: String): Boolean {
    if (words.isEmpty()) return true
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    val width = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
    return remember(words, nextWords, style, density, width) {
        // The words' floor: 72 % of their size, as far as they would shrink at 130 % (WholeWords).
        val floor = 0.72f * minOf(1f, 1.3f / density.fontScale.coerceAtLeast(0.1f))
        fun px(text: String) = measurer.measure(text, style).size.width.toFloat()
        fun longest(label: String) = label.split(' ', '\u00A0').filter { it.isNotBlank() }.maxOfOrNull { px(it) } ?: 0f
        with(density) {
            // Each label starts with a space (glued to its first word on its line): its icon, padding and border.
            val buttons = words.map { (longest(it) + px(" ")) * floor + (18.dp + 6.dp + 10.dp * 2 + 2.dp).toPx() }
            // The filled way on (F004): its longest word, its arrow, its padding.
            val next = longest(nextWords) * floor + (18.dp + 6.dp + 10.dp * 2).toPx()
            // The panel's padding (14 dp each side), « ← » with « Précédent » under it (ARROW_WORD_WIDTH), the gaps (6 dp).
            val room = (width - 28.dp - ARROW_WORD_WIDTH - 6.dp * (words.size + 1)).toPx()
            // Tour 9 (F014 under F004): the buttons and the way on share the row evenly (each weighs one): each fits its share.
            val share = room / (words.size + 1)
            // The lines a label takes at that size, its words going to the next one as the text does.
            fun lines(label: String): Int {
                val width = share - (18.dp + 6.dp + 10.dp * 2 + 2.dp).toPx()
                var line = ""
                var count = 1
                for (word in label.split(' ', '\u00A0').filter { it.isNotBlank() }) {
                    val longer = "$line $word"
                    if (line.isNotEmpty() && px(longer) * floor > width) { count++; line = word } else line = longer
                }
                return count
            }
            (buttons + next).all { it <= share } && words.all { lines(it) <= 2 }
        }
    }
}

/**
 * Lot REP-FILTRE, S2-3: whether « ← Précédent » and « Suivant → » in words (or the filled way on, [nextWords]) leave
 * « Chapitres » its whole width ([ARROW_WORD_ROW]) between them.
 */
@Composable
private fun chaptersFit(nextWords: String?): Boolean {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    val width = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
    val prev = tr("Précédent")
    val next = tr("Suivant")
    return remember(prev, next, nextWords, style, density, width) {
        fun px(text: String) = measurer.measure(text, style).size.width.toFloat()
        with(density) {
            // A text button: its words, its arrow (18 dp), its padding (12 dp each side); the filled one, its longest word.
            val sides = px(" $prev") + (nextWords?.let { w -> w.split(' ', '\u00A0').maxOf { px(it) } } ?: px("$next ")) + ((18.dp + 24.dp) * 2).toPx()
            // The panel's padding (14 dp each side); the gaps beside the filled way on (8 and 6 dp).
            sides <= (width - 28.dp - ARROW_WORD_ROW - if (nextWords != null) 14.dp else 0.dp).toPx()
        }
    }
}

/** The steps the end lists by name (the others: the chapters' list). */
private const val END_LIST = 4

/** Tour 9 F003: the most of the screen's height the unfolded panel takes, upright. */
internal const val PANEL_MAX_SHARE = 0.6f

/**
 * Tour 9 F009: « Pourquoi ? »'s reason opened by the user (upright), the panel may take this much of the screen's height,
 * until it is closed: at 200 % the reason, its button and the buttons left the instruction no room under [PANEL_MAX_SHARE].
 */
internal const val PANEL_REASON_SHARE = 0.85f

/**
 * The panel's height cap: [PANEL_MAX_SHARE] of an upright screen (on its side, the panel is as before), [PANEL_REASON_SHARE]
 * with « Pourquoi ? »'s reason opened, or on a step of the song's map (Tour 9 T9: the map whole is what the step asks to look at) (none once « Lire la suite » is touched: the whole instruction asked for, replay t9-d14).
 * [kit]: the kit offer pinned under the words adds its own height, its gap and what the instruction still lacks (F016, then
 * every step: the map keeps the height it has without the offer), within [PANEL_REASON_SHARE].
 */
@Composable
private fun panelCap(
    reasonOpen: Boolean = false, kit: androidx.compose.ui.unit.Dp = 0.dp, room: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Infinity,
): Modifier {
    val conf = androidx.compose.ui.platform.LocalConfiguration.current
    val most = conf.screenHeightDp * PANEL_REASON_SHARE
    // Tour 9, T24: [room], what lies under the app's top bar; the cap never takes the panel over it (the tempo chip).
    // Tour 9 (CI 626, Tour9TabsWholeTest tablet200, Indonesian, ch. 7 a map chapter): the reason's / map's cap ([most])
    // left the Structure screen 0 dp between the top bar and the panel. Unfolded too, the panel leaves the screen
    // [TUTO_SCREEN_LEAST] under the top bar ([room] less it); its words scroll in what is left. Not the font-grown least
    // of the folded [ceiling]: at 200 % on a 1006 dp tablet that left the panel no head (« Chapitres » shed).
    // CI 627: only a reason / map share on a wide screen (tablet, foldable): elsewhere that least hid a phone's map
    // chapter words (T9S3MapWholeTest) and the kit card (BenchAmeneeLateKitCardTest); the folded [ceiling] keeps them.
    val least = if (room == androidx.compose.ui.unit.Dp.Infinity) room else (room - TUTO_SCREEN_LEAST).coerceAtLeast(0.dp)
    val cap = if (reasonOpen) most.dp else minOf(minOf(conf.screenHeightDp * PANEL_MAX_SHARE + kit.value, most).dp, room)
    return if (conf.screenHeightDp >= conf.screenWidthDp) Modifier.heightIn(max = if (reasonOpen && conf.smallestScreenWidthDp >= 600) minOf(cap, least) else cap) else Modifier
}

/** The secondary buttons' inner room: their words on one line on a phone, two at 130 %. */
private val SECONDARY_PADDING = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)

/** The main button's inner room where four share the row ([SnugLabel]). */
private val SNUG_PADDING = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp)

/** Lot REP-FILTRE, S2-3: the main button's words beside the two arrows and « Chapitres »: at 130 % at most, no word cut. */
@Composable
private fun SnugLabel(text: String, under: String? = null) {
    val cap = minOf(1f, 1.3f / LocalDensity.current.fontScale)
    @Composable fun line(words: String, base: androidx.compose.ui.text.TextStyle, tag: String?) = WholeWordsText(
        words, if (tag != null) Modifier.testTag(tag) else Modifier,
        style = base.copy(fontSize = base.fontSize * cap, lineHeight = base.lineHeight * cap, letterSpacing = 0.sp),
        fontWeight = if (tag == null) FontWeight.Bold else null, textAlign = TextAlign.Center,
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        line(text, MaterialTheme.typography.titleSmall, null)
        if (under != null) line(under, MaterialTheme.typography.labelMedium, "tuto_key_chip")
    }
}

/** « ▶ Écouter l'exemple », a wheel while it is prepared, « ■ Arrêter l'écoute » while it plays. */
@Composable
private fun ListenContent(ui: TutoUi, busy: Boolean, shared: SharedLabelSize? = null) {
    when {
        ui.preparing -> CircularProgressIndicator(Modifier.size(16.dp).semantics { contentDescription = tr("Préparation de l'écoute") }, strokeWidth = 2.dp)
        busy -> Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
        else -> Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
    }
    val label = " " + if (busy) tr("Arrêter l'écoute") else tr("Écouter l'exemple")
    if (shared != null) SecondaryLabel(label, shared, 1) else WholeWordsText(label, textAlign = TextAlign.Center)
}

/** The sizes the secondary buttons' words were shrunk to, by button (0 its result, 1 the example, 2 the third). */
private class SharedLabelSize {
    val fitted = androidx.compose.runtime.mutableStateMapOf<Int, Float>()
}

/**
 * A secondary button's words, as [com.pocketstudio.ui.WholeWordsText] shrinks them (no word cut, two lines), never
 * larger than its neighbours' ([shared]): each reports the size it fits at, all take the smallest. The floor stays
 * the one of the words' own size.
 */
@Composable
private fun SecondaryLabel(text: String, shared: SharedLabelSize, slot: Int) {
    val merged = androidx.compose.material3.LocalTextStyle.current
    // As WholeWordsText: past 130 % a line height in sp would stay as tall when the words shrink.
    val big = LocalDensity.current.fontScale > 1.3f
    val style = if (big && merged.lineHeight.isSp && merged.fontSize.isSp && merged.fontSize.value > 0f) {
        merged.copy(lineHeight = (merged.lineHeight.value / merged.fontSize.value).em)
    } else merged
    if (!style.fontSize.isSp) {
        WholeWordsText(text, textAlign = TextAlign.Center)
        return
    }
    val own = style.fontSize.value
    val top = minOf(own, shared.fitted.values.minOrNull() ?: own)
    // A new ceiling is a new text node: the auto-size kept its first measure while the constraints stayed the same.
    androidx.compose.runtime.key(top) {
        Text(
            text, textAlign = TextAlign.Center, style = style, maxLines = 2, overflow = TextOverflow.Ellipsis,
            autoSize = SharedFit(top, MIN_SCALE * own) { size -> if (shared.fitted[slot] != size) shared.fitted[slot] = size },
        )
    }
}

/**
 * As [com.pocketstudio.ui.WholeWords] from [top] down by half points (no word cut, nothing past the lines), and no
 * first line of blanks either (F014: « Montre-moi » under an empty line, the space before it alone above), never
 * under [floor] (as far as at 130 % past it); each size chosen told to [report].
 */
private class SharedFit(private val top: Float, private val floor: Float, private val report: (Float) -> Unit) :
    androidx.compose.foundation.text.TextAutoSize {
    override fun androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope.getFontSize(
        constraints: androidx.compose.ui.unit.Constraints,
        text: androidx.compose.ui.text.AnnotatedString,
    ): androidx.compose.ui.unit.TextUnit {
        val min = floor / (fontScale / 1.3f).coerceAtLeast(1f)
        var size = top
        while (size > min) {
            val layout = performLayout(constraints, text, size.sp)
            val blankFirst = layout.lineCount > 1 && text.text.substring(0, layout.getLineEnd(0)).isBlank()
            if (!layout.hasVisualOverflow && !cutsGluedWord(layout, text.text) && !blankFirst) break
            size -= 0.5f
        }
        val chosen = size.coerceAtLeast(min)
        report(chosen)
        return chosen.sp
    }

    override fun equals(other: Any?) = other is SharedFit && other.top == top && other.floor == floor
    override fun hashCode() = top.hashCode() * 31 + floor.hashCode()
}

/** WholeWordsText's floor: 72 % of the words' size. */
private const val MIN_SCALE = 0.72f

/** « Pourquoi ? »: its reason ([why], one or two sentences, in the step's words) folded until touched ([toggle]), right under it. */
@Composable
private fun Why(why: String, open: Boolean, modifier: Modifier = Modifier, toggle: () -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = toggle).testTag("tuto_why")) {
            Text((if (open) "▾ " else "▸ ") + tr("Pourquoi ?"), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan)
        }
        // Where the panel is short (200 %, a phone on its side), the reason scrolls in the room left under its button.
        if (open) Box(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).testTag("tuto_why_room")) {
            Text(tutoText(why), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("tuto_why_text"))
        }
    }
}

/** The colour of a part on the map (by its section's name; the Intro and the Fin in a quiet grey-blue, not the accent). */
@Composable
private fun partColor(label: String): Color = when {
    label.startsWith("Drop") || label.startsWith("Refrain") -> Neon.Magenta
    label.startsWith("Montée") || label.startsWith("Pré-refrain") -> Neon.Amber
    label.startsWith("Break") || label.startsWith("Pont") -> Color(0xFF5BB8F5)
    else -> Color(0xFF9AA4B2)
}

/** Tour 9 F011: a colour for each part not yet coloured by its kind (« Drop 2 » after « Drop », « Groove » after « Intro »). */
private val MORE_PART_COLOURS = listOf(
    Color(0xFF7CD992), Color(0xFFB98CFF), Color(0xFFFF8A3D), Color(0xFF3FD0C9), Color(0xFFF2E25B), Color(0xFFE05C9E), Color(0xFF8C6E4F), Color(0xFFEDEDED),
)

/**
 * Each distinct part of [labels] its own colour (Tour 9 F011: the Intro, the Groove and the Fin, or the Drop and the Drop 2,
 * had one colour in the legend): its kind's colour ([partColor]) when no part before has one close to it, else the first
 * of [MORE_PART_COLOURS] apart from all the colours given.
 */
@Composable
private fun partColors(labels: List<String>): Map<String, Color> {
    val out = LinkedHashMap<String, Color>()
    fun apart(a: Color, b: Color) = kotlin.math.abs(a.red - b.red) + kotlin.math.abs(a.green - b.green) + kotlin.math.abs(a.blue - b.blue) >= 0.3f
    for (label in labels.distinct()) {
        val own = partColor(label)
        out[label] = if (out.values.all { apart(it, own) }) own
            else MORE_PART_COLOURS.firstOrNull { c -> out.values.all { apart(it, c) } } ?: own
    }
    return out
}

/**
 * The least width of each block of [SongMap] in [room]: its share of the bars. T18-14, V2-157 (a phone on its side): one
 * short part a little wider than its share (« Montée », 4 bars) sent « Fin » alone to a second line, and the map no longer
 * held in the panel. When the blocks' words all fit side by side, the longer parts give what the short ones lack.
 */
@Composable
private fun mapShares(blocks: List<TutoMapBlock>, room: androidx.compose.ui.unit.Dp, measurer: androidx.compose.ui.text.TextMeasurer): List<androidx.compose.ui.unit.Dp> {
    val style = MaterialTheme.typography.labelSmall
    val density = LocalDensity.current
    val names = blocks.map { Scene.shownLabel(it.label) }
    return remember(blocks, names, room, density, style) {
        val total = blocks.sumOf { it.bars }.coerceAtLeast(1)
        val plain = blocks.map { (room * (it.bars.toFloat() / total)).coerceAtLeast(0.dp) }
        // One dp more than the words and their padding: the widths are rounded to whole pixels, one by one.
        val needs = blocks.mapIndexed { i, b ->
            with(density) { listOf(names[i], "${b.bars}").maxOf { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }.toDp() } + 9.dp
        }
        val need = needs.fold(0.dp) { a, w -> a + w }
        if (need > room || needs.indices.all { needs[it] <= plain[it] }) return@remember plain
        val over = plain.indices.map { (plain[it] - needs[it]).coerceAtLeast(0.dp) }
        val spare = over.fold(0.dp) { a, w -> a + w }
        val part = if (spare > 0.dp) (room - need) / spare else 0f
        needs.indices.map { needs[it] + over[it] * part }
    }
}

/**
 * The song's map: one block per part, as wide as its bars (its name and bars in it when they fit,
 * never cut to « M » or « Br »), the energy curve above (how many of its bricks play), every part's
 * name under it. [focus]: the part the step is about, lit (the others dimmed); null: all alike.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongMap(blocks: List<TutoMapBlock>, modifier: Modifier = Modifier, focus: String? = null) {
    val total = blocks.sumOf { it.bars }.coerceAtLeast(1)
    val curve = Neon.Acid
    fun lit(b: TutoMapBlock) = focus == null || b.label == focus
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    // Tour 9, series 3, T34 (seat lotT/a, French at 130 %; Spanish at 200 %): given less height than it needs, the map
    // spilled its last lines over « Pourquoi ? » and the step's words. Now it is whole in what it is given: its parts first
    // (each block with its name and bars), then the energy curve, the caption, the names' legend, as far as they fit whole;
    // the rest is left out (never cut). Not even the parts fit: nothing is shown. Decided on each measure.
    androidx.compose.ui.layout.Layout(content = {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(tr("Énergie"), style = MaterialTheme.typography.labelSmall, color = curve)
        Canvas(Modifier.fillMaxWidth().height(36.dp).testTag("tuto_map_curve")) {
            val path = Path()
            var x = 0f
            blocks.forEachIndexed { i, b ->
                val w = size.width * b.bars / total
                val y = size.height * (1f - b.energy.coerceIn(0f, 1f) * 0.9f)
                if (i == 0) path.moveTo(0f, y) else path.lineTo(x, y)
                // The Montée climbs over its bars (lot « tuto 4 »).
                path.lineTo(x + w, size.height * (1f - b.energyEnd.coerceIn(0f, 1f) * 0.9f))
                x += w
            }
            // Tour 11 N13: right to left (Arabic) the blocks run from the right; the curve goes with them.
            val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
            scale(if (rtl) -1f else 1f, 1f) { drawPath(path, curve, style = Stroke(width = 3.dp.toPx())) }
            drawLine(curve.copy(alpha = 0.25f), Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
        }
      }
        // Tour 9 F011 (16 seats): every block shows its name and its bars whole, even at 200 % (a narrow block showed its
        // bars alone, or nothing). Each block is as wide as its bars at least, wider when its words need it; the blocks
        // go on to a next line, in the song's order, when they no longer fit on one.
        val colours = partColors(blocks.map { it.label })
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 2.dp
            val room = maxWidth
            val shares = mapShares(blocks, room - gap * (blocks.size - 1), measurer)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                blocks.forEachIndexed { i, b ->
                    val c = colours.getValue(b.label)
                    val on = lit(b)
                    val share = shares[i]
                    Column(
                        Modifier.widthIn(min = minOf(share, room), max = room).heightIn(min = 44.dp).clip(RoundedCornerShape(6.dp))
                            .background(c.copy(alpha = if (focus != null && on) 0.6f else if (on) 0.3f else 0.12f))
                            .border(if (focus != null && on) 2.5.dp else 1.dp, if (on) c else c.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .then(if (focus != null && on) Modifier.testTag("tuto_map_lit_$i") else Modifier)
                            .testTag("tuto_map_block_$i").padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        val style = MaterialTheme.typography.labelSmall
                        Text(Scene.shownLabel(b.label), style = style, textAlign = TextAlign.Center, color = if (on) Neon.TextPrimary else Neon.TextSecondary,
                            modifier = Modifier.testTag("tuto_map_name_$i"))
                        Text("${b.bars}", style = style, color = Neon.TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.testTag("tuto_map_bars_$i"))
                    }
                }
            }
        }
        // Every part's name in full, in the song's order, with its colour (the one the step is about in bold).
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.testTag("tuto_map_names")) {
            blocks.map { it.label }.distinct().forEach { label ->
                val c = colours.getValue(label)
                val on = focus == label
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(if (focus == null || on) c else c.copy(alpha = 0.4f)).testTag("tuto_map_swatch_$label"))
                    Text(" " + Scene.shownLabel(label), style = MaterialTheme.typography.labelMedium, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (focus == null || on) Neon.TextPrimary else Neon.TextSecondary)
                }
            }
        }
        Text(tr("Chaque nombre : la durée de la partie en mesures."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }, modifier = modifier.fillMaxWidth().testTag("tuto_map")) { ms, c ->
        val gap = 2.dp.roundToPx()
        val wide = androidx.compose.ui.unit.Constraints(maxWidth = c.maxWidth)
        val all = ms.map { it.measure(wide) }
        // 0 energy, 1 parts, 2 names' legend, 3 caption: kept in this order of need, each only when it fits whole.
        val kept = BooleanArray(all.size)
        var used = 0
        for (i in listOf(1, 0, 3, 2)) {
            val h = all[i].height + if (used > 0) gap else 0
            if (!c.hasBoundedHeight || used + h <= c.maxHeight) { kept[i] = true; used += h } else if (i == 1) break
        }
        val height = used.coerceIn(c.minHeight, if (c.hasBoundedHeight) c.maxHeight else Int.MAX_VALUE)
        layout(if (c.hasBoundedWidth) c.maxWidth else all.maxOf { it.width }, height) {
            var y = 0
            all.forEachIndexed { i, p -> if (kept[i]) { p.placeRelative(0, y); y += p.height + gap } }
        }
    }
}

/**
 * The chapters, each with its steps done; one touch goes there. « Passer en Pro », « Quitter le tuto ».
 * T18-14 (seat a, screen 154): opened on the chapter being played, its edges fading where more waits; on its side, a phone
 * has the buttons at the end of the list (they left the room of two chapters of sixteen).
 */
@Composable
fun TutoChapterList(ui: TutoUi, goTo: (Int) -> Unit, setLevel: (TutoLevel) -> Unit, quit: () -> Unit, close: () -> Unit, restart: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(16.dp).testTag("tuto_chapter_list"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Tuto de A à Z"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = close) { Icon(Icons.Filled.Close, contentDescription = tr("Fermer")) }
        }
        val lying = androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenHeightDp < WHY_PINNED_SCREEN && it.screenWidthDp > it.screenHeightDp }
        val scroll = rememberScrollState()
        // The played chapter's top and bottom in the list, then the room's height (px).
        var now by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        var room by remember { mutableIntStateOf(0) }
        LaunchedEffect(now != null && room > 0) {
            val (top, bottom) = now ?: return@LaunchedEffect
            // Past the room's bottom: brought to it, the chapter before it on top. A finished course has none: from the first one.
            if (!ui.finished && room > 0 && bottom > room) scroll.scrollTo(top - minOf(bottom - top, (room - (bottom - top)).coerceAtLeast(0)))
        }
        Column(
            Modifier.weight(1f).onSizeChanged { room = it.height }.fadingVerticalEdges(scroll, 16.dp).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ui.chapters.forEachIndexed { i, c ->
                // Tour 6 (T9): counted as the panel counts them (in Pro an example not heard holds nothing back).
                // C18T-29, V1-008: « settled » is what the end waits for: a chapter not begun (its Pro examples alone, not
                // heard) has nothing done and no tick until the course is over.
                val begun = ui.finished || c.steps.any { it.id in ui.progress.done }
                val count = if (begun) c.steps.count(ui::settled) else 0
                val whole = count == c.steps.size
                Row(
                    Modifier.fillMaxWidth()
                        .then(if (i == ui.chapter) Modifier.onPlaced { p -> val y = p.positionInParent().y.toInt(); now = y to y + p.size.height } else Modifier)
                        .clip(RoundedCornerShape(12.dp)).background(if (i == ui.chapter) Neon.Cyan.copy(alpha = 0.16f) else Neon.SurfaceHigh)
                        .clickable { goTo(i) }.padding(12.dp).testTag("tuto_chapter_$i"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = Neon.Cyan, modifier = Modifier.width(32.dp))
                    // L28-TUTO-2, TUTOA-11: the chapter being played says so, with the step that keeps it from its tick
                    // (an example passed with « Suivant » unheard), not a bare « 0/2 ».
                    val first = if (begun) c.steps.indexOfFirst { !ui.settled(it) } else 0
                    Column(Modifier.weight(1f)) {
                        Text(tutoText(c.title), style = MaterialTheme.typography.titleMedium)
                        if (i == ui.chapter && !whole) Text(
                            tr("En cours · il reste l'étape %d", first + 1), style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
                            modifier = Modifier.testTag("tuto_chapter_now"),
                        )
                    }
                    if (whole) Icon(Icons.Filled.CheckCircle, contentDescription = tr("Fait"), tint = Neon.Acid)
                    else Text("$count/${c.steps.size}", color = Neon.TextSecondary)
                }
            }
            if (lying) TutoListButtons(ui, setLevel, restart, quit)
        }
        if (!lying) TutoListButtons(ui, setLevel, restart, quit)
    }
}

/** The buttons of [TutoChapterList], in its column. */
@Composable
private fun TutoListButtons(ui: TutoUi, setLevel: (TutoLevel) -> Unit, restart: () -> Unit, quit: () -> Unit) {
    if (ui.progress.level == TutoLevel.Facile) {
        Button(onClick = { setLevel(TutoLevel.Pro) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_to_pro")) {
            Text(tr("Continuer en Pro (tous les outils)"))
        }
    } else {
        OutlinedButton(onClick = { setLevel(TutoLevel.Facile) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_to_easy")) {
            Text(tr("Revenir en Simple"))
        }
    }
    // Owner (2026-10-28, 2A): start again from an empty song, the same style and level (this one is kept).
    OutlinedButton(onClick = restart, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_restart")) {
        Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(" " + tr("Recommencer le tuto (nouveau morceau vide)"))
    }
    TextButton(onClick = quit, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tuto_quit")) {
        Text(tr("Quitter le tuto (tu pourras le reprendre)"), color = Neon.TextSecondary)
    }
}

/**
 * « J'apprends »: Facile or Pro, then the style. Jump up has its course; the other styles say
 * « Bientôt pour les autres styles ».
 */
@Composable
fun TutoChooser(
    start: (style: String, level: TutoLevel) -> Unit, close: () -> Unit, simple: Boolean = true, fixedLevel: TutoLevel? = null,
    /** TUTOA-61: the courses under way ([TutoResume.underWay]); null: read from the phone's projects. */
    others: List<TutoResume.UnderWay>? = null,
) {
    // [fixedLevel]: given by « Simple ou Pro ? » just before (owner, 2026-10-29): not asked twice.
    var level by rememberSaveable { mutableStateOf(fixedLevel ?: if (simple) TutoLevel.Facile else TutoLevel.Pro) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp).testTag("tuto_chooser"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = close, modifier = Modifier.testTag("tuto_chooser_back")) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour")) }
            Text(tr("J'apprends"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        // REP-TUTO-5, T17-77 (« je ne trouve pas Trap »): the list says how much is left below, and one touch on a family
        // (the « Nouveau morceau » page's own) leaves only its styles, brought under the families. All under the title scrolls
        // together: with big text and courses under way, what stood above the list left it no room.
        val (ready, soon) = StarterWizard.STYLES.partition { it.id in TutoCourse.STYLES }
        var family by rememberSaveable { mutableStateOf<String?>(null) }
        val hint = com.pocketstudio.ui.rememberScrollHint()
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        var familiesTop by remember { mutableIntStateOf(0) }
        // The scrolled column's top fades over 24 dp ([com.pocketstudio.ui.fadingVerticalEdges]): the families stop under it.
        val fadePx = with(androidx.compose.ui.platform.LocalDensity.current) { 24.dp.roundToPx() }
        // P-65, S-tuto5-4 (a small screen at 130 %, courses under way): no style was in sight on arrival. The list comes up
        // by what the first one lacks, no more, until the page is scrolled or a family touched by hand.
        var firstBottom by remember { mutableIntStateOf(0) }
        var arranged by rememberSaveable { mutableIntStateOf(0) }
        var byHand by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            androidx.compose.runtime.snapshotFlow { Triple(firstBottom, hint.scroll.viewportSize, hint.scroll.value) }.collect { (bottom, seen, at) ->
                if (at != arranged) byHand = true
                if (byHand || bottom == 0 || seen == 0 || bottom + fadePx - seen <= at) return@collect
                hint.scroll.scrollTo(bottom + fadePx - seen)
                arranged = hint.scroll.value
            }
        }
        com.pocketstudio.ui.ScrollHintBox(hint, Modifier.weight(1f)) { Column(Modifier.fillMaxWidth().verticalScroll(hint.scroll), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr("Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie."), style = MaterialTheme.typography.bodyLarge)
                if (fixedLevel == null) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    LevelCard(tr("Facile"), tr("Une quinzaine de chapitres, des mots simples, les écrans du Mode simple."), level == TutoLevel.Facile, "tuto_level_easy", Modifier.weight(1f)) { level = TutoLevel.Facile }
                    LevelCard(tr("Pro"), tr("Tout le vocabulaire : piano roll, synthé, courbes, envois d'effets, mix et master."), level == TutoLevel.Pro, "tuto_level_pro", Modifier.weight(1f)) { level = TutoLevel.Pro }
                }
                // TUTOA-61: a course under way elsewhere is said, with its project, before another one starts.
                val context = androidx.compose.ui.platform.LocalContext.current
                val under by androidx.compose.runtime.produceState(others.orEmpty(), others) {
                    if (others == null) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching { TutoResume.underWay(com.pocketstudio.app.projects.projectCatalog(context).list(), PrefsTutoStore(context)::load) }.getOrDefault(emptyList())
                    }
                }
                if (under.isNotEmpty()) Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Neon.Amber.copy(alpha = 0.14f)).border(1.dp, Neon.Amber, RoundedCornerShape(12.dp))
                        .padding(12.dp).testTag("tuto_under_way"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    under.take(3).forEach { Text(TutoResume.line(it), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold) }
                    if (under.size > 3) Text("+ ${under.size - 3}", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    Text(tr("Un autre style ou un autre niveau part dans un nouveau morceau : celui-là t'attend dans ta liste de morceaux."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
                Text(tr("Choisis ton style"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                // The sentence says what the families do: no « ? » to add (ScreenScanTest census, HELP).
                Text(
                    tr("Touche une famille pour ne voir que ses styles."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                    modifier = Modifier.semantics { set(com.pocketstudio.ui.HelpAbout, (listOf("all") + StarterWizard.FAMILIES).map { "tuto_family_$it" }) },
                )
            }
            FlowRow(Modifier.fillMaxWidth().onPlaced { familiesTop = it.positionInParent().y.toInt() }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf(null) + StarterWizard.FAMILIES.filter { f -> ready.any { it.family == f } }).forEach { f ->
                    androidx.compose.material3.FilterChip(
                        selected = family == f, onClick = { family = f; byHand = true; scope.launch { hint.scroll.scrollTo((familiesTop - fadePx).coerceAtLeast(0)) } }, label = { Text(if (f == null) tr("Tous") else tutoText(f)) },
                        modifier = Modifier.testTag("tuto_family_${f ?: "all"}"),
                    )
                }
            }
            ready.filter { family == null || it.family == family }.forEachIndexed { i, s ->
                Row(
                    Modifier.then(if (i == 0) Modifier.onPlaced { firstBottom = it.positionInParent().y.toInt() + it.size.height } else Modifier).scrollHintItem(hint).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Neon.Cyan.copy(alpha = 0.18f)).border(1.5.dp, Neon.Cyan, RoundedCornerShape(14.dp))
                        .clickable { start(s.id, level) }.padding(14.dp).testTag("tuto_style_${s.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tutoText(s.name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${s.bpm.toInt()} BPM", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Neon.Cyan)
                }
            }
            // Every style with its course: no « Bientôt » line.
            if (soon.isNotEmpty() && family == null) {
                Text(tr("Bientôt pour les autres styles"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary, modifier = Modifier.padding(top = 6.dp).testTag("tuto_soon"))
                Text(soon.joinToString(" · ") { tutoText(it.name) }, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary.copy(alpha = 0.7f))
            }
        } }
    }
}

@Composable
private fun LevelCard(title: String, line: String, chosen: Boolean, tag: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.clip(shape).background(if (chosen) Neon.Cyan.copy(alpha = 0.18f) else Neon.Surface)
            .border(if (chosen) 2.dp else 1.dp, if (chosen) Neon.Cyan else Neon.Outline, shape)
            .clickable(onClick = onClick).padding(12.dp).testTag(tag),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (chosen) Neon.Cyan else Neon.TextPrimary)
        Text(line, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

/** The map of [style]'s song (cached by the target). */
fun tutoMap(style: String): List<TutoMapBlock> = TutoTarget.of(style)?.let(TutoChecks::map).orEmpty()

/**
 * A step cell the tutorial asks for, still empty: a soft fill of the pad's [color] and a dashed
 * outline that stands out on the dark grid, there for the whole step (not only while lit).
 */
@Composable
fun TutoEraseCell() {
    val red = Neon.Red
    Canvas(Modifier.fillMaxSize().padding(3.dp).testTag("tuto_erase")) {
        val r = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        val w = 2.5.dp.toPx()
        drawRoundRect(red, cornerRadius = r, style = Stroke(width = w, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
        val m = size.minDimension * 0.28f
        val c = center
        drawLine(red, c - androidx.compose.ui.geometry.Offset(m, m), c + androidx.compose.ui.geometry.Offset(m, m), strokeWidth = w)
        drawLine(red, c + androidx.compose.ui.geometry.Offset(-m, m), c + androidx.compose.ui.geometry.Offset(m, -m), strokeWidth = w)
    }
}

/**
 * Tour 10, ANIM-7: the tuto's amber rings breathe from 0 to 1 and back each 1.8 s, stepped on the shared grid of what
 * moves (an infinite transition asked for a frame at every vsync while the tuto waited); read only when drawing.
 */
@Composable
fun rememberTutoRingPulse(): androidx.compose.runtime.State<Float> {
    val ms = com.pocketstudio.ui.rememberMovingMillis()
    return remember { androidx.compose.runtime.derivedStateOf { com.pocketstudio.ui.movingBreath(ms.value, 900, 0f, 1f) } }
}

/**
 * A cell of the step's target still empty, dotted. [ring]: the one to touch next, ringed with the pulsing amber of
 * « Touche ici » ([TutoSpotRing]; tour 8, seat a, ch.3: no cell said where to start).
 */
/**
 * « Chapitre 3/13 · Étape 1/6 »; a step that began with its button (« Créer la piste ») then asks its work adds which
 * of the two the words say (« · 1/2 », « · 2/2 »: tour 11, seat Cc, the counter stayed as the words went on).
 */
fun TutoUi.stepCount(): String =
    tr("Chapitre %1\$d/%2\$d · Étape %3\$d/%4\$d", chapter + 1, chapters.size, step + 1, chapters[chapter].steps.size) +
        if (firstPart) " · ${if (need != null) 1 else 2}/2" else ""

@Composable
fun TutoHintCell(color: Color, ring: Boolean = false) {
    Canvas(Modifier.fillMaxSize().padding(3.dp).testTag("tuto_hint")) {
        val r = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        drawRoundRect(color.copy(alpha = 0.28f), cornerRadius = r)
        drawRoundRect(
            Color.White.copy(alpha = 0.9f), cornerRadius = r,
            style = Stroke(width = 2.5.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
        )
    }
    if (ring) TutoCellRing()
}

/** The pulsing amber ring of the cell to touch next. */
@Composable
private fun TutoCellRing() {
    val pulse = rememberTutoRingPulse()
    val amber = Neon.Amber
    Canvas(Modifier.fillMaxSize().testTag("tuto_hint_ring")) {
        val w = 3.dp.toPx()
        val r = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx())
        drawRoundRect(amber.copy(alpha = 0.22f * (1f - pulse.value)), cornerRadius = r)
        drawRoundRect(
            amber.copy(alpha = 0.95f - 0.4f * pulse.value), Offset(w / 2, w / 2),
            androidx.compose.ui.geometry.Size(size.width - w, size.height - w), r, style = Stroke(w),
        )
    }
}

/**
 * The key step's own sheet: « Gamme » then « Tonique », the words the piano roll's « Gamme et
 * accords » uses; the ones the step asks for drawn dotted until chosen. A touch sets the song's key
 * (one undo step, the scale locked as the assistant does).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TutoKeySheetContent(
    harmony: com.pocketstudio.model.Harmony, wanted: com.pocketstudio.model.Harmony, set: (com.pocketstudio.model.Harmony) -> Unit, close: () -> Unit, demo: Boolean = false,
    /** False: « Revenir au tuto » stands under the content, pinned ([TutoKeySheet]). */
    withWayBack: Boolean = true,
) {
    val english = com.pocketstudio.app.settings.englishNotes()
    // Tour 9, F018 (t9-11: « G » touched first, « Dorian » was chosen by itself): on a song without a key, the scale and
    // the root are chosen one by one, each shown chosen at once, and the key is set only once both are.
    val off = harmony.scale == com.pocketstudio.model.Scale.Off
    // Tour 14, N8 (seat lotA/a #25): « Montre-moi » shows the scale first, on the song's old root: that root is not shown
    // chosen (nor named) until the demonstration reaches the one the card asks for, or the sheet reads « Do · Majeure ».
    val rootLater = demo && !off && harmony.root != wanted.root
    // L29-TUTO-2, TUTOA-54 (t9-11, t9-15: « Dorian était déjà choisi tout seul »): a song that already had another key
    // opened the sheet with that key chosen, and one touch changed it. Outside « Montre-moi », nothing is chosen at
    // opening unless the asked key is already there, and the picks are kept (not reset each time the key changes).
    val fresh = off || (!demo && (harmony.scale != wanted.scale || harmony.root != wanted.root))
    var scale by remember(if (demo) harmony else wanted) { mutableStateOf(if (fresh) null else harmony.scale) }
    var root by remember(if (demo) harmony else wanted) { mutableStateOf(if (fresh || rootLater) null else harmony.root) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp).testTag("tuto_key_sheet"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Tonalité du morceau"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = close, modifier = Modifier.testTag("tuto_key_close")) { Text(tr("Fermer")) }
        }
        // REP-TUTO-2, T12-17: one of the two picked, the header follows it at once (« Fa · ? »), the other still to pick.
        val pickedRoot = root
        val pickedScale = scale
        val now = when {
            !demo && pickedRoot != null && pickedScale == null -> "${com.pocketstudio.model.NoteNames.key(pickedRoot, english)} · ?"
            !demo && pickedRoot == null && pickedScale != null -> "? · ${pickedScale.let { sc -> tr(sc.label) }}"
            off || rootLater -> tr("aucune")
            else -> "${com.pocketstudio.model.NoteNames.key(harmony.root, english)} · ${tr(harmony.scale.label)}"
        }
        // Tour 9, T25: always two lines high, so « aucune » becoming « Fa · Phrygienne » does not move the chips below.
        Text(
            tr("Tonalité du morceau : %s", now), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, minLines = 2, maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.testTag("tuto_key_now"),
        )
        // Tour 11 (seat Ca, screen 18): the key « Montre-moi » shows is its own, put back after: not said done.
        val reached = keyReached(harmony, wanted, demo)
        // REP-TUTO-2, T17-76: another key than the step's is taken at once, and the one it asks for is said. Its place is
        // kept once reached (nothing to read), so no chip moves.
        val asks = !demo && !reached
        Text(
            keyAsked(wanted, english), style = MaterialTheme.typography.bodyMedium, color = Neon.Amber,
            modifier = if (asks) Modifier.testTag("tuto_key_wanted") else Modifier.alpha(0f).clearAndSetSemantics { testTag = "tuto_key_wanted" },
        )
        Text(tr("Gamme"), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            com.pocketstudio.model.Scale.entries.filter { it != com.pocketstudio.model.Scale.Off }.forEach { sc ->
                KeyChip(tr(sc.label), scale == sc, sc == wanted.scale, "tuto_scale_${sc.name}", current = !off && !demo && sc == harmony.scale) {
                    scale = sc
                    // REP-TUTO-2, T17-76: on a song that has a key, a scale touched alone is taken at once, on the song's root.
                    if (root == null && !off) root = harmony.root
                    root?.let { set(harmony.copy(root = it, scale = sc, lock = true)) }
                }
            }
        }
        Text(tr("Tonique"), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (0..11).forEach { i ->
                KeyChip(com.pocketstudio.model.NoteNames.key(i, english), root == i, i == wanted.root, "tuto_root_$i", current = !off && !demo && i == harmony.root) {
                    root = i
                    scale?.let { set(harmony.copy(root = i, scale = it, lock = true)) }
                }
            }
        }
        // Audit ultra round 2, n° 24 (seat A a, screen 22): « Phrygienne » then « Fa » touched, the sheet stayed as it was and
        // « Fermer » had to be guessed: the key asked for is said reached, and the way back to the course is one big button.
        // Tour 9, F018 (t9-11: « la feuille a sauté vers le haut après « G »): the place of « Réussi ! » is kept from the
        // start (drawn only once reached, nothing to read or touch before), so the chips stay under the finger.
        // REP-TUTO-5, TUTOB-39 (Korean, a low screen): the way back was drawn under the sheet's edge, nothing said so: once
        // reached it comes into sight whole. Already in sight: nothing moves.
        val wayBack = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        androidx.compose.runtime.LaunchedEffect(reached) {
            if (reached) { androidx.compose.runtime.withFrameNanos { }; wayBack.bringIntoView() }
        }
        Column(
            Modifier.fillMaxWidth().bringIntoViewRequester(wayBack).alpha(if (reached) 1f else 0f).then(if (reached) Modifier else Modifier.clearAndSetSemantics {}),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Neon.Acid.copy(alpha = 0.14f)).border(1.dp, Neon.Acid, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp).then(if (reached) Modifier.testTag("tuto_key_done") else Modifier),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(22.dp))
                Text(tr("Réussi ! La couleur du morceau est choisie."), color = Neon.Acid, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }
            if (withWayBack) KeyWayBack(reached, close)
        }
    }
}

/** The key the step asks for is the song's (the one « Montre-moi » shows is its own, put back after: not said done). */
private fun keyReached(harmony: com.pocketstudio.model.Harmony, wanted: com.pocketstudio.model.Harmony, demo: Boolean): Boolean =
    !demo && harmony.scale == wanted.scale && harmony.root == wanted.root

/** The way back to the course, one big button, off until the key asked for is there. */
@Composable
private fun KeyWayBack(reached: Boolean, close: () -> Unit, modifier: Modifier = Modifier) = Button(
    onClick = close, enabled = reached, colors = ButtonDefaults.buttonColors(containerColor = Neon.Acid, contentColor = Neon.OnAccent),
    modifier = modifier.fillMaxWidth().heightIn(min = 52.dp).then(if (reached) Modifier.testTag("tuto_key_continue") else Modifier),
) { Text(tr("Revenir au tuto"), fontWeight = FontWeight.Bold) }

/** The key a step asks for, by name. */
internal fun keyAsked(wanted: com.pocketstudio.model.Harmony, english: Boolean): String =
    tr("Le tuto demande : %1\$s · %2\$s.", com.pocketstudio.model.NoteNames.key(wanted.root, english), wanted.scale.let { sc -> tr(sc.label) })

/** [TutoKeySheetContent] in a sheet over the screen. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun TutoKeySheet(harmony: com.pocketstudio.model.Harmony, wanted: com.pocketstudio.model.Harmony, set: (com.pocketstudio.model.Harmony) -> Unit, close: () -> Unit, demo: Boolean = false) {
    com.pocketstudio.ui.ScaledBottomSheet(
        onDismissRequest = close, sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Neon.Surface,
    ) {
        // P-65, S-tuto5-3: the way back was under the sheet's edge until the key was right: pinned under the choices, which
        // scroll above it, it is there from the opening (off until then).
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())) { TutoKeySheetContent(harmony, wanted, set, close, demo, withWayBack = false) }
        KeyWayBack(keyReached(harmony, wanted, demo), close, Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp))
    }
}

/**
 * A choice of the key sheet: filled and ticked when chosen (and said « sélectionné »), dotted when it is the one the step
 * asks for. Tour 9, F018 (t9-15, t9-54: « rien de marqué sur les puces »): the asked one was tinted like a choice.
 * REP-TUTO-2, T12-17: [current], the song's own, not picked here yet: a cyan edge and dot, said « actuelle », never chosen.
 */
@Composable
private fun KeyChip(label: String, chosen: Boolean, wanted: Boolean, tag: String, current: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val now = current && !chosen
    val amber = Neon.Amber
    Box(
        Modifier.heightIn(min = 48.dp).widthIn(min = 52.dp).clip(shape)
            .background(if (chosen) Neon.Cyan else Neon.SurfaceHigh)
            .then(if (wanted && !chosen) Modifier.drawDashed(amber) else Modifier.border(1.dp, if (chosen || now) Neon.Cyan else Neon.Outline, shape))
            .then(if (now) { val said = tr("actuelle"); Modifier.semantics { stateDescription = said } } else Modifier)
            .selectable(selected = chosen, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onClick)
            .padding(horizontal = 18.dp).testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        // Tour 9, T25 (es 200 %: « Frigia » touched, « Fa » slid from under the finger): a chip keeps its size when chosen.
        // The check sits in the chip's own margin, and the bold label's width is held by an unseen copy, so nothing reflows.
        Text(label, fontWeight = FontWeight.Bold, modifier = Modifier.alpha(0f).clearAndSetSemantics {})
        Text(label, color = if (chosen) Neon.OnAccent else Neon.TextPrimary, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal)
        if (chosen) Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.align(Alignment.CenterStart).offset(x = (-15).dp).size(12.dp))
        if (now) Box(Modifier.align(Alignment.CenterStart).offset(x = (-12).dp).size(6.dp).background(Neon.Cyan, CircleShape))
    }
}

/** The tutorial's dashed amber outline around a control it asks to touch (an effects box's send). */
@Composable
fun tutoDashed(): Modifier = Modifier.drawDashed(Neon.Amber)

/** A dashed outline around a control (what the tutorial asks to touch). */
fun Modifier.drawDashed(color: Color): Modifier = drawBehind {
    val r = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
    drawRoundRect(color, cornerRadius = r, style = Stroke(width = 2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
}

/**
 * « Je le fais »: the control of the step ringed a moment (a ring that pulses, no card, nothing to
 * close), over the screen without taking its touches; it goes by itself ([TutoController]'s panel
 * stays as it is). [target]: the control's place in the window (null: not found, nothing drawn).
 */
@Composable
fun TutoSpotRing(target: androidx.compose.ui.geometry.Rect?, modifier: Modifier = Modifier) {
    if (target == null) return
    val pulse = rememberTutoRingPulse()
    val amber = Neon.Amber
    Canvas(modifier.fillMaxSize().testTag("tuto_spot_ring")) {
        val grow = 4.dp.toPx() + 6.dp.toPx() * pulse.value
        val r = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx())
        val tl = Offset(target.left - grow, target.top - grow)
        val sz = androidx.compose.ui.geometry.Size(target.width + 2 * grow, target.height + 2 * grow)
        drawRoundRect(amber.copy(alpha = 0.18f * (1f - pulse.value)), tl, sz, r)
        drawRoundRect(amber.copy(alpha = 0.95f - 0.4f * pulse.value), tl, sz, r, style = Stroke(3.dp.toPx()))
    }
}

/** n° 20: a gesture of « Montre-moi » that slides (a knob turned up, a fader lowered), not a touch. */
enum class TutoDrag { RIGHT, DOWN }

/**
 * n° 20 (« Montre-moi » that shows): a finger on the place of each gesture, a halo spreading from
 * it as it touches ([gesture] counts them: each new one plays again). On a pad's grid ([cell] of a
 * bar of [perBar] steps, two rows) the very cell, else the middle of [target]. A [drag] (a knob, a
 * fader): the finger presses, slides along [dragPath] leaving a trail, then lifts.
 */
@Composable
fun TutoFinger(target: androidx.compose.ui.geometry.Rect?, gesture: Int, cell: Int?, perBar: Int, modifier: Modifier = Modifier, drag: TutoDrag? = null) {
    if (target == null || gesture <= 0) return
    val touch = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(gesture, drag) {
        touch.snapTo(0f)
        touch.animateTo(1f, androidx.compose.animation.core.tween(if (drag != null) FINGER_DRAG_MS else FINGER_TOUCH_MS, easing = androidx.compose.animation.core.LinearEasing))
    }
    val path = drag?.let { dragPath(target, it) }
    val amber = Neon.Amber
    val finger = androidx.compose.ui.graphics.vector.rememberVectorPainter(androidx.compose.material.icons.Icons.Filled.TouchApp)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val size = with(density) { FINGER_SIZE.toPx() }
    // Where the finger is now (read in the draw and layout phases only: the animation recomposes nothing).
    fun tip(t: Float): Offset = path?.let { (a, b) -> androidx.compose.ui.geometry.lerp(a, b, dragProgress(t)) } ?: fingerAt(target, cell, perBar)
    Canvas(modifier.fillMaxSize().testTag("tuto_finger")) {
        val t = touch.value
        val at = tip(t)
        if (path != null) {
            // The way it went: a trail from where it pressed to where it is, a dot where it started.
            val (a, _) = path
            drawLine(amber.copy(alpha = 0.75f), a, at, strokeWidth = 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(amber.copy(alpha = 0.6f), 6.dp.toPx(), a)
            val held = if (t < DRAG_PRESS) t / DRAG_PRESS else if (t > 1f - DRAG_LIFT) (1f - t) / DRAG_LIFT else 1f
            drawCircle(amber.copy(alpha = 0.35f * held), 18.dp.toPx(), at)
            drawCircle(amber.copy(alpha = 0.9f * held), 18.dp.toPx(), at, style = Stroke(3.dp.toPx()))
        } else {
            val r = 10.dp.toPx() + 26.dp.toPx() * t
            drawCircle(amber.copy(alpha = 0.35f * (1f - t)), r, at)
            drawCircle(amber.copy(alpha = 0.9f * (1f - t)), r, at, style = Stroke(3.dp.toPx()))
        }
    }
    // The finger itself, its tip on the place (a little lower while it presses).
    Box(
        Modifier.offset {
            val t = touch.value
            val at = tip(t)
            // A drag's tip stays on its path (the halo says it presses); a touch dips a little.
            val press = if (path != null) 0f else (if (t < 0.3f) t / 0.3f else 1f - (t - 0.3f) / 0.7f) * 4.dp.toPx()
            androidx.compose.ui.unit.IntOffset((at.x - size * 0.35f).roundToInt(), (at.y - size * 0.08f + press).roundToInt())
        }.size(FINGER_SIZE).testTag("tuto_finger_tip"),
    ) {
        androidx.compose.foundation.Image(finger, contentDescription = null, colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White), modifier = Modifier.fillMaxSize())
    }
}

/** The way a [drag] goes over [target]: a knob's slider (in its lower half) to the right, a fader down. */
internal fun dragPath(target: androidx.compose.ui.geometry.Rect, drag: TutoDrag): Pair<Offset, Offset> = when (drag) {
    TutoDrag.RIGHT -> {
        val y = target.top + target.height * 0.7f
        Offset(target.left + target.width * 0.25f, y) to Offset(target.left + target.width * 0.75f, y)
    }
    TutoDrag.DOWN -> Offset(target.center.x, target.top + target.height * 0.3f) to Offset(target.center.x, target.top + target.height * 0.65f)
}

/** How far along its path a drag is at [t] (0..1 of its time): still while pressing, eased along, still while lifting. */
internal fun dragProgress(t: Float): Float =
    androidx.compose.animation.core.FastOutSlowInEasing.transform(((t - DRAG_PRESS) / (1f - DRAG_PRESS - DRAG_LIFT)).coerceIn(0f, 1f))

/** Where a gesture of « Montre-moi » lands in [target]: cell [cell] of a bar of [perBar] steps in two rows, else its middle. */
internal fun fingerAt(target: androidx.compose.ui.geometry.Rect, cell: Int?, perBar: Int): Offset {
    if (cell == null || perBar <= 0) return target.center
    val cols = (perBar / 2).coerceAtLeast(1)
    val k = cell % perBar
    return Offset(target.left + target.width * ((k % cols) + 0.5f) / cols, target.top + target.height * ((k / cols) + 0.5f) / 2f)
}

private const val FINGER_TOUCH_MS = 700
/** A drag of « Montre-moi »: under the gesture's second ([TutoController.FRAME_MS]), slow enough to follow. */
internal const val FINGER_DRAG_MS = 900
private const val DRAG_PRESS = 0.15f
private const val DRAG_LIFT = 0.15f
private val FINGER_SIZE = 40.dp

/**
 * Tour 9, F021 (t9-33: the echo send set in the effects window, « la feuille d'effets couvre la carte du tuto : aucune
 * confirmation visible »): a step ticked while a window covers the course's card is said a moment over that window,
 * in the card's own words. Drawn only inside a window (a dialog or a sheet): on the screen itself, the card says it.
 */
@Composable
fun TutoTickedOverWindow() {
    if (!TutoHints.active) return
    val view = androidx.compose.ui.platform.LocalView.current
    val windowed = remember(view) { generateSequence(view.parent) { it.parent }.any { it is androidx.compose.ui.window.DialogWindowProvider } }
    if (!windowed) return
    val ticked = TutoHints.ticked
    val start = remember { ticked }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(ticked) {
        if (ticked != start) {
            shown = true
            kotlinx.coroutines.delay(2_500)
            shown = false
        }
    }
    if (!shown) return
    com.pocketstudio.ui.ScaledPopup(
        popupPositionProvider = TopCenterPopup,
        properties = androidx.compose.ui.window.PopupProperties(focusable = false),
    ) {
        Row(
            Modifier.padding(top = 12.dp).background(Neon.SurfaceHigh, RoundedCornerShape(12.dp))
                .border(1.dp, Neon.Acid, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 10.dp)
                .semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }.testTag("tuto_ticked_toast"),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
            Text(tr("Bravo, c'est réussi !"), color = Neon.Acid, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

/** At the top of the window, across its middle. */
private object TopCenterPopup : androidx.compose.ui.window.PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: androidx.compose.ui.unit.IntRect, windowSize: androidx.compose.ui.unit.IntSize,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection, popupContentSize: androidx.compose.ui.unit.IntSize,
    ) = androidx.compose.ui.unit.IntOffset((windowSize.width - popupContentSize.width) / 2, 0)
}

private val COUNT_GAP = 6.dp

/**
 * Tour 9 (T36): the short « 8/15 » beside the chapter's [title] only when the title, at the smallest size
 * [com.pocketstudio.ui.WholeWordsText] would give it, still fits [lines] lines of [width] px less the counter, no word cut.
 */
private fun countFits(
    measurer: androidx.compose.ui.text.TextMeasurer, density: androidx.compose.ui.unit.Density, title: String,
    titleStyle: androidx.compose.ui.text.TextStyle, count: String, countStyle: androidx.compose.ui.text.TextStyle, width: Int, lines: Int,
): Boolean {
    if (width == androidx.compose.ui.unit.Constraints.Infinity) return true
    val countWidth = measurer.measure(count, countStyle, maxLines = 1, softWrap = false, density = density).size.width + with(density) { COUNT_GAP.roundToPx() }
    val room = width - countWidth
    if (room <= 0) return false
    val size = titleStyle.fontSize
    if (!size.isSp) return true
    // As WholeWords: down to 72 %, never smaller than at 130 % past it; the line height as a share of the size past 130 %.
    val small = (size.value * 0.72f / (density.fontScale / 1.3f).coerceAtLeast(1f))
    var style = titleStyle.copy(fontWeight = FontWeight.Bold, fontSize = androidx.compose.ui.unit.TextUnit(small, androidx.compose.ui.unit.TextUnitType.Sp))
    if (density.fontScale > 1.3f && titleStyle.lineHeight.isSp && size.value > 0f) style = style.copy(lineHeight = (titleStyle.lineHeight.value / size.value).em)
    val laid = measurer.measure(title, style, maxLines = lines, density = density, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room))
    return !laid.hasVisualOverflow && !com.pocketstudio.ui.splitsAWord(laid, title)
}

/**
 * Lot L28-TUTO-1, DIALOG-08 (tester: the effects box covered the tutorial's card while a send went up, nothing said
 * the step was done): the box is a window over the panel, so a send step's card is in the box of a strip it names
 * (« Monte « Envoi écho » : Mélodie »), and says « ✓ Étape réussie » once the sends are up or the step ticked, even
 * after the tutorial went on to the next step (its card then kept until the box closes).
 */
@Composable
fun TutoSendCard(ch: Int) {
    if (!TutoHints.active) return
    val parts = TutoHints.sendParts?.takeIf { (_, s) -> s.any { it.first == ch } }
    var last by remember(ch) { mutableStateOf(parts) }
    if (parts != null && parts != last) SideEffect { last = parts }
    val shown = parts ?: last ?: return
    // The tick count when THIS send step showed up: a card opened during an earlier step must not read « réussie ».
    val ticks = remember(ch, shown.first, shown.second.map { it.first }) { TutoHints.ticked }
    val (bus, strips) = shown
    val done = TutoHints.ticked > ticks || strips.all { it.third }
    val send = com.pocketstudio.app.mixer.sendLabel(bus)
    val names = strips.joinToString(" · ") { (_, name, sent) -> if (sent) "$name ✓" else name }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Neon.Amber.copy(alpha = 0.10f)).padding(10.dp)
            .semantics(mergeDescendants = true) { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }.testTag("tuto_box_card"),
    ) {
        Text(tr("Tuto de A à Z"), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neon.Amber)
        Text(
            if (done) tr("✓ Étape réussie : ferme cette fenêtre pour la suite.") else tr("Monte « %1\$s » : %2\$s", send, names),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** What is left of the step goes before its words, on the folded line and on the panel (REP-TUTO-6). */
private fun noteLeads(ui: TutoUi): Boolean = ui.noteFirst || ui.current.check.startsWith("send:") || ui.current.check.startsWith("automation")
