package com.pocketstudio.app.synth

import com.pocketstudio.ui.named
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.layout.positionInWindow
import com.pocketstudio.model.i18n.inSentence
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown

import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.ui.WithHelp
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.Help
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.model.ArpMode
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Performance
import com.pocketstudio.model.Progression
import com.pocketstudio.model.labelIn
import com.pocketstudio.model.Scale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.material3.Switch
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteEdits
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

data class PianoRollActions(
    val add: (Note) -> Unit = {},
    val remove: (Note) -> Unit = {},
    val change: (old: Note, new: Note) -> Unit = { _, _ -> },
    val quantize: (gridTicks: Int, strength: Float) -> Unit = { _, _ -> },
    /** « Comme joué »: every note put in time goes back where it was played. */
    val asPlayed: () -> Unit = {},
    val setSteps: (Int) -> Unit = {},
    val clear: () -> Unit = {},
    val addChord: (start: Int, length: Int, pitch: Int) -> Unit = { _, _, _ -> },
    val setHarmony: (Harmony) -> Unit = {},
    val applyProgression: (Progression) -> Unit = {},
    val applyBassLine: (Progression) -> Unit = {},
    val applyArpeggio: (Progression) -> Unit = {},
    val setPerformance: (Performance) -> Unit = {},
    /** A whole-clip edit (selection tools); [key] merges a quick burst into one undo step. */
    val replaceClip: (NoteClip, key: String?) -> Unit = { _, _ -> },
    /** Phase 37: notes copied, kept by the app for every track and part (see [PianoRoll]'s clipboard). */
    val copyNotes: (com.pocketstudio.model.NoteClipboard) -> Unit = {},
)

/**
 * Writes the tutorial's dotted notes a touch asked for ([dottedTouch]): one note as any note, a whole chord in one
 * edit. Tour 11, N22: that edit plays nothing, so the chord is given to [hear] (a chord written off the tutorial sounds).
 */
internal fun writeDotted(chord: List<Note>, clip: NoteClip, actions: PianoRollActions, hear: ((List<Int>) -> Unit)?) {
    if (chord.size > 1) {
        actions.replaceClip(chord.fold(clip) { c, n -> c.add(n) }, null)
        hear?.invoke(chord.map { it.pitch })
    } else actions.add(chord.first())
}

/** A bar of the piano roll (its lines are drawn every 16 sixteenths). */

/**
 * L-T8: the tutorial's dotted notes still to write, by its step's own rule ([com.pocketstudio.model.tuto.TutoChecks]):
 * a dotted sixteenth waits for a note of any length, a longer one for a note as long, give or take half a sixteenth.
 * A note drawn too short on a long dotted one leaves the dots there: they show how far to stretch it.
 */
internal fun dottedLeft(hints: List<Note>, notes: List<Note>): List<Note> = hints.filter { h ->
    notes.none { n ->
        n.pitch == h.pitch && n.start == h.start &&
            (h.length <= NoteClip.TICKS_PER_STEP || n.length >= h.length - NoteClip.TICKS_PER_STEP / 2)
    }
}

/**
 * The notes a touch on the tutorial's dotted note [dotted] writes: itself, or with « Accords » on its
 * whole dotted chord, the dotted notes at its start not written yet (testers, lot « tuto 5 »: « toucher
 * la note du bas pose les 3 », and it wrote one).
 */
internal fun dottedTouch(dotted: Note, hints: List<Note>, clip: NoteClip, chordMode: Boolean): List<Note> =
    if (!chordMode) listOf(dotted)
    else dottedLeft(hints, clip.notes).filter { it.start == dotted.start }.ifEmpty { listOf(dotted) }

/**
 * Tour 9 (F118, seat t9-27): the bar a paste goes on. While playing, the bar playing; else the bar chosen (or the one
 * after a copy) while it is in sight between [left] and [right] (pixels of the roll, [barPx] a bar) or just after it
 * (the last bar in sight copied, pasted beside it, a short loop growing), else the bar at the middle of the roll: after the tutorial's copy of bars 1 to 5, the roll on bar 2 offered « Coller mes. 6 ».
 */
internal fun pasteBarFor(playBar: Int, targetBar: Int, left: Float, right: Float, barPx: Float, lastBar: Int): Int {
    if (playBar >= 0) return playBar
    if (right <= left || barPx <= 0f) return targetBar.coerceIn(0, lastBar)
    val inSight = targetBar * barPx < right + barPx && (targetBar + 1) * barPx > left
    return (if (inSight) targetBar else ((left + right) / 2f / barPx).toInt()).coerceIn(0, lastBar)
}

/**
 * Lot F17 (SONS-44): the bar a paste of [board] goes on, from [bar] ([pasteBarFor]'s): the first one from there where
 * no pasted note lands on a note already written (same start, same pitch: the clean-up merged them, 5 notes pasted on
 * the bar playing gave none more). No such bar up to [lastBar]: [bar] itself.
 */
internal fun freePasteBar(clip: NoteClip, board: com.pocketstudio.model.NoteClipboard, bar: Int, barTicks: Int, lastBar: Int): Int {
    if (barTicks <= 0 || board.notes.isEmpty()) return bar
    val taken = (clip.notes + clip.hidden).mapTo(HashSet()) { it.start to it.pitch }
    fun free(b: Int) = board.notes.none { (b * barTicks + it.start to it.pitch) in taken }
    return (bar..maxOf(bar, lastBar - board.bars + 1)).firstOrNull(::free) ?: bar
}

/** Lot F47: a note of [board] pasted on [bar] would overlap a note of the same pitch already in [clip]. */
private fun landsOnNotes(clip: NoteClip, board: com.pocketstudio.model.NoteClipboard, bar: Int, barTicks: Int): Boolean {
    val at = bar * barTicks
    return board.notes.any { p -> (clip.notes + clip.hidden).any { n ->
        n.pitch == p.pitch && n.start < at + p.start + p.length && at + p.start < n.end } }
}

/**
 * Lot F47 (SONS-42, SONS-43): the bar a paste goes on while the roll stands still, from [bar] ([pasteBarFor]'s, in
 * sight): itself when the pasted notes land on none there, else the first such bar in sight ([left] to [right] pixels,
 * [barPx] a bar), else [bar] all the same ([pasteReplacing] then takes the place of the notes there). Never a free bar
 * far out of sight: at bar 2, the edit bar offered « Coller mes. 6 » (seat t9-27), and the ruler lit another bar.
 */
internal fun pasteBarInSight(clip: NoteClip, board: com.pocketstudio.model.NoteClipboard, bar: Int, left: Float, right: Float,
    barPx: Float, barTicks: Int, lastBar: Int): Int {
    if (barTicks <= 0 || board.notes.isEmpty() || right <= left || barPx <= 0f) return bar
    val first = (left / barPx).toInt().coerceIn(0, lastBar)
    val last = (kotlin.math.ceil(right / barPx).toInt() - 1).coerceIn(first, lastBar)
    return (sequenceOf(bar) + (bar + 1..last).asSequence() + (first until bar).asSequence())
        .firstOrNull { !landsOnNotes(clip, board, it, barTicks) } ?: bar
}

/**
 * Lot REP-RVM (SONS-31): [r], a group of notes dropped, copied or lengthened in [clip], without two notes of one pitch
 * overlapping ([NoteClip.laidOver]); the chosen notes stay chosen, cut or not. Not for ◀ ▶ and ▲ ▼: a group walks over
 * the notes on its way a step at a time, and would cut each one it passes.
 */
internal fun laidDown(clip: NoteClip, r: NoteEdits.Result): NoteEdits.Result {
    val laid = r.clip.laidOver(clip)
    val spots = r.selection.mapTo(HashSet()) { it.start to it.pitch }
    return NoteEdits.Result(laid, laid.notes.filter { (it.start to it.pitch) in spots }.toSet(), r.dropped)
}

/**
 * Lot REP-RVM (SONS-31): [group] of [clip] dragged by [ticks] and [semitones] in ONE move ([NoteEdits.shift]'s and
 * [NoteEdits.transpose]'s limits). One after the other, a note crossing another's place on the way was merged with it.
 */
internal fun carried(clip: NoteClip, group: Set<Note>, ticks: Int, semitones: Int): NoteEdits.Result {
    val by = ticks.coerceIn(NoteEdits.shiftRange(clip, group))
    val up = if (semitones in NoteEdits.transposeRange(group)) semitones else 0
    val spots = group.mapTo(HashSet()) { (it.start + by) to (it.pitch + up) }
    if (by == 0) return stillChosen(NoteEdits.transpose(clip, group, up), spots)
    if (up == 0) return stillChosen(NoteEdits.shift(clip, group, by), spots)
    val moved = group.associateWith { it.copy(start = it.start + by, pitch = it.pitch + up, played = null) }
    // The whole clip chosen: its notes past a shortened loop's end change key too, as [NoteEdits.transpose] does.
    val past = if (group.containsAll(clip.notes)) clip.hidden.map { if (it.pitch + up in 0..127) it.copy(pitch = it.pitch + up) else it } else clip.hidden
    return stillChosen(NoteEdits.Result(clip.copy(notes = clip.notes.map { moved[it] ?: it }, hidden = past).sanitized(), moved.values.toSet()), spots)
}

/**
 * Lot REP-SYNTHE (SONS-31-SUITE): [r] with every note standing on [spots] (start, pitch) chosen. A note moved onto
 * another one is made one with it, the longer and louder of the two: not the note that was moved, it left the choice.
 */
internal fun stillChosen(r: NoteEdits.Result, spots: Set<Pair<Int, Int>>): NoteEdits.Result =
    r.copy(selection = r.clip.notes.filter { (it.start to it.pitch) in spots }.toSet())

/** Where [edit] puts each note of [group] when it is alone in the clip: the spots [stillChosen] asks for. */
internal fun spotsOf(group: Set<Note>, edit: (Note) -> NoteEdits.Result): Set<Pair<Int, Int>> =
    group.flatMapTo(HashSet()) { n -> edit(n).selection.map { it.start to it.pitch } }

/**
 * Lot F47 (SONS-43): [board] pasted on [bar], in the place of the notes there it would overlap (same pitch): never one
 * on top of the other (the tester got overlapping notes). Undone in one touch like any paste. Lot REP-RESTES-NOTES
 * (S-61-1): a note held from before the bar stays whole, it is not one of the bar's (the pasted one takes over in it).
 */
internal fun pasteReplacing(clip: NoteClip, board: com.pocketstudio.model.NoteClipboard, bar: Int, barTicks: Int): NoteEdits.Result {
    val at = bar.coerceAtLeast(0) * barTicks
    val kept = clip.notes.filterNot { n -> board.notes.any { p ->
        n.pitch == p.pitch && n.start >= at && n.start < at + p.start + p.length && at + p.start < n.end } }
    return NoteEdits.pasteOnBar(if (kept.size == clip.notes.size) clip else clip.copy(notes = kept), board, bar, barTicks)
}

/**
 * Lot F17 (SONS-15): a finger at [x] is on the right edge of a note drawn from [startPx] to [endPx]: within [edgePx] of
 * its end, inside it (at most its half: a short note's start still moves it) or just past it, where the end is a line.
 */
internal fun onRightEdge(x: Float, startPx: Float, endPx: Float, edgePx: Float): Boolean {
    val inner = minOf(edgePx, (endPx - startPx) / 2f)
    return x >= endPx - inner && x <= endPx + edgePx
}

/** Lot F17 (SONS-15): the note of [pitch] whose end is just left of [x] (within [edgePx]), the finger past its edge. */
internal fun edgeNoteAt(notes: List<Note>, x: Float, pitch: Int, stepPx: Float, edgePx: Float): Note? =
    notes.filter { it.pitch == pitch }.firstOrNull { n ->
        val end = n.end / TICK.toFloat() * stepPx
        x >= end && x <= end + edgePx
    }

/**
 * Lot F17 (SONS-33): a note drawn in Draw mode from [startTick] (on the grid) to the finger's [fingerTick]: whole
 * [grid] steps, the one under the finger included, a step at the shortest, never past [maxTicks].
 */
internal fun drawnLength(startTick: Int, fingerTick: Int, grid: Int, maxTicks: Int): Int {
    val g = grid.coerceAtLeast(1)
    val steps = maxOf(0, Math.floorDiv(fingerTick - startTick, g)) + 1
    return (steps * g).coerceAtMost(maxTicks - startTick).coerceAtLeast(minOf(g, maxOf(1, maxTicks - startTick)))
}

/**
 * Tour 9 (F113, seats 11, 15, 66): the dotted notes a touch is asked for. In the chords' mode a touch on a chord's
 * bottom note writes the whole chord, and the step says « the bottom dotted note of each chord »: only those are
 * aimed at (lit, brought into view); the roll lit the chord's top one. Otherwise every note of [left].
 */
internal fun aimedNotes(left: List<Note>, chordMode: Boolean): List<Note> =
    if (!chordMode) left else left.filter { n -> left.none { it.start == n.start && it.pitch < n.pitch } }

/**
 * The dotted note a tap means while the tutorial shows some: the one under the tap ([tick] in its span, same row),
 * or — when the tap just missed it — the nearest one still to write, within one step in time and one row in pitch.
 * A tutorial's dotted note drawn as a sliver at the view's edge (control seat, tuto Facile, chapter 7: the last
 * dotted note half off the right edge) is a tiny target; a tap a hair off it must still write the note the tutorial
 * asked for, not a parasite one beside it (six gestures to undo). Null: no dotted note near enough (a free tap).
 * [left]: the dotted notes not written yet.
 */
internal fun tutoTapTarget(tick: Int, pitch: Int, left: List<Note>): Note? {
    left.firstOrNull { it.pitch == pitch && tick in it.start until it.end }?.let { return it }
    fun timeGap(n: Note) = when { tick < n.start -> n.start - tick; tick >= n.end -> tick - n.end + 1; else -> 0 }
    return left.filter { kotlin.math.abs(it.pitch - pitch) <= 1 && timeGap(it) <= TICK }
        .minByOrNull { timeGap(it) + kotlin.math.abs(it.pitch - pitch) * TICK }
}

private const val LOW = 24   // C1
private const val HIGH = 108 // C8: the top of a piano, where the keyboard's highest octaves still write
/** P-g5: a bass track's roll opens with La3 at the top, the Do2-Do3 octave in sight below. */
private const val BASS_TOP = 57
/** The rows a grid opens on (Ré3 to Mi4, or lower for a bass). */
private const val USUAL_ROWS = 15
/** A row (a semitone) on a phone, and on a tablet where fingers aim at a single row. */
private val ROW = 20.dp
private val TABLET_ROW = 28.dp
/** The keys column on the left: the C's named on a phone, every note on a tablet. */
private val KEYS = 36.dp
private val TABLET_KEYS = 56.dp
private val TICK = NoteClip.TICKS_PER_STEP
private val NEW_LENGTHS = listOf(1 to "1/16", 2 to "1/8", 4 to "1/4", 8 to "1/2")
private val BLACK = setOf(1, 3, 6, 8, 10)
/** Width of a sixteenth for each zoom level of « − » and « + » (a pinch goes anywhere between [MIN_STEP] and [MAX_STEP]). */
private val ZOOMS = listOf(18.dp, 30.dp, 46.dp)
/** A sixteenth at its widest (zoomed in), and at its narrowest a few dp: 16 bars still fit on a phone (« Tout voir »). */
private const val MAX_STEP = 64f
/** The narrowest sixteenth a bar fitted to the screen's width gets by itself (a 320 dp phone: 16 dp and a little more). */
private const val FIT_STEP = 14f
private const val MIN_STEP = 1.2f
/** A row (a semitone) at its tallest and at its smallest (« Tout voir »: a whole bass and lead fit; still seen, still touched). */
private const val MAX_ROW = 40f
private const val MIN_ROW = 5f
/** A note's length until one is chosen, in steps: 1/8. */
private const val SHORT_LENGTH = 2

/**
 * Lot T18-10 (V2-143): the rows' height (dp) that shows every one of [pitches], a row free above and under them, in the
 * part of the grid in sight ([from] to [to], dp from its top, the grid [tall] high); null when there is none: the rows
 * would be too thin, or the grid cannot scroll them there.
 */
internal fun rowToFrame(pitches: List<Int>, from: Float, to: Float, tall: Float): Float? {
    val top = pitches.maxOrNull() ?: 84
    val bottom = pitches.minOrNull() ?: 63
    val row = ((to - from) / (top - bottom + 3)).coerceAtMost(MAX_ROW)
    if (row < MIN_ROW) return null
    val high = maxOf(HIGH, top)
    val rows = high - minOf(LOW, bottom) + 1
    val scroll = ((high - top - 1) * row - from).coerceIn(0f, (rows * row - tall).coerceAtLeast(0f))
    return row.takeIf { (high - top) * row - scroll >= from - 0.5f && (high - bottom + 1) * row - scroll <= to + 0.5f }
}
/** Tour 9, D06: fewer rows than this in sight above the tutorial's panel, the page brings the grid up. */
private const val FEW_ROWS = 4
/** Below this row height the keys are not named (their text would not fit): the C's lines stay. */
private const val NAMED_ROW = 12f
/** Grid for placing and moving notes, in ticks: 1/8, 1/16, 1/16 triplet, 1/32. */
private val GRIDS = listOf(48 to "1/8", 24 to "1/16", 16 to "1/16 t", 12 to "1/32")

/**
 * The loop one bar longer ([by] 1) or shorter (-1) in bars of [barSteps]: a loop that is not whole
 * bars yet (made in another time signature) first goes to its nearest whole bars.
 */
fun loopBars(steps: Int, barSteps: Int, by: Int): Int {
    val bar = barSteps.coerceAtLeast(1)
    val bars = if (by > 0) steps / bar + by else (steps + bar - 1) / bar + by
    return (bars.coerceAtLeast(1) * bar).coerceIn(bar.coerceAtMost(NoteClip.MAX_STEPS), NoteClip.MAX_STEPS)
}

/** The loop's usual lengths in bars, one touch each (SONS-39); « − » and « + » give the others. */
private val LOOP_LENGTHS = listOf(1, 2, 4, 8, 16)

/** Velocity steps a long press cycles through (same as the drum grid). */
fun nextVelocity(v: Float) = when {
    v > 0.75f -> 0.5f
    v > 0.35f -> 0.2f
    else -> 1f
}

/**
 * Piano roll for the synth. Draw mode: tap an empty cell to add a note, tap a note to delete it,
 * drag it to move, drag its right end to lengthen, long press for its menu (strength first). Select
 * mode: tap notes or draw a box, then move, copy, transpose… the selection. The velocity lane
 * under the grid sets strengths with a finger. Ghost notes show the acid bass line.
 */
@Composable
fun PianoRoll(
    clip: NoteClip,
    ghosts: List<Note>,
    playStep: Int,
    actions: PianoRollActions,
    modifier: Modifier = Modifier,
    gridHeight: androidx.compose.ui.unit.Dp = 380.dp,
    harmony: Harmony = Harmony(),
    initialSelection: Set<Note> = emptySet(),
    /** The keys on the left play their note (heard, and recorded while ● records); null: silent names. */
    keyOn: ((Int, Float) -> Unit)? = null,
    keyOff: ((Int) -> Unit)? = null,
    /** Tour 11, N22: a chord written in one edit (the tutorial's dotted chord), heard; null: silent. */
    hear: ((List<Int>) -> Unit)? = null,
    /**
     * Phase 37: the notes copied in any track or part (kept by the app); null: none. A local copy is
     * used when the screen is shown without the app (previews).
     */
    clipboard: com.pocketstudio.model.NoteClipboard? = null,
    /** Phase 37: a frozen track's notes cannot be changed (« Dégeler »): said, not drawn on. */
    frozen: Boolean = false,
    /** Sixteenths in a bar of the time signature (12 in 3/4): copies, pastes and the ruler count in its bars. */
    stepsPerBar: Int = 16,
    /** « Tuto de A à Z »: the notes a step asks for, dotted until written (a touch on one writes it). */
    hints: List<Note> = emptyList(),
    /** On the grid itself (the tutorial brings it into view). */
    gridModifier: Modifier = Modifier,
    /** The play position read where it is drawn (audit 16: the grid is not redrawn at each step); null: [playStep]. */
    playStepOf: (() -> Int)? = null,
    /** The track's name, said on the tutorial's line with the bar in sight (testers, lot « tuto 5 »). */
    trackName: String? = null,
    /**
     * « Tuto de A à Z » (testers, lot « tuto 5 »): the notes to write by hand are all written, « Copier sur
     * les mesures suivantes » does the rest: offered right on the tutorial's line over the grid (null: not now).
     */
    copyMotif: (() -> Unit)? = null,
    /**
     * Tour 6, seat A b (P1): « Notes » just touched: every note played framed at once, as « Tout voir » (the user's own
     * touch: nothing zooms by itself), then [framed] says it is done (the grid coming back later keeps the user's zoom).
     * False: not asked (the tutorial, the screens that open on the grid).
     */
    frameAllAsked: Boolean = false,
    framed: () -> Unit = {},
    /** Lot C18T-48 (C18-notes-08): which track is shown (two may have one name): another one, nothing is chosen. */
    trackKey: Any? = null,
) = com.pocketstudio.ui.LeftToRight {
    val barSteps = stepsPerBar.coerceIn(1, NoteClip.MAX_STEPS)
    val givenStep by androidx.compose.runtime.rememberUpdatedState(playStep)
    val stepOf: () -> Int = remember(playStepOf) { playStepOf ?: { givenStep } }
    // The bar playing, followed only when it changes (a paste goes on it), not at each step.
    val playBar by remember(stepOf, clip.steps, barSteps) {
        androidx.compose.runtime.derivedStateOf { stepOf().let { if (it >= 0) (it % clip.steps) / barSteps else -1 } }
    }
    val barTicks = barSteps * NoteClip.TICKS_PER_STEP
    // Lot T18-10 (V2-121: « Je passe à une autre piste et ma première note a la durée courte de départ. »): one length a
    // track, short until chosen on it (half a bar chosen on one track was written on the next, and the touch after took the
    // long note away); kept while another track or the keyboard is shown.
    var lengths by rememberSaveable { mutableStateOf(mapOf<String, Int>()) }
    val lengthOf = "$trackKey/$trackName"
    val newSteps = lengths[lengthOf] ?: SHORT_LENGTH
    var chordMode by rememberSaveable { mutableStateOf(false) }
    // Lot SESSION-SYNTH, P-g5: a bass track writes single notes, low. Its roll begins with « Accords » off (it stayed on
    // from the chords' track shown before); once per track shown, so the user's own « Accords » on it stays.
    val bassTrack = trackName?.let { com.pocketstudio.model.TrackRoles.isBassName(it) } == true
    var singleFor by rememberSaveable { mutableStateOf<String?>(null) }
    // Audit ultra round 12, T12-73 (seat Dc: « Accords » differed from track to track): one « Accords » for the bass
    // tracks, one for the others, each kept while the other kind is shown: leaving a bass gives the chords back.
    // (Not during the tutorial: its steps set « Accords » themselves.)
    var chordsOther by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var kindShown by rememberSaveable { mutableStateOf<Boolean?>(null) }
    if (kindShown != bassTrack) {
        if (kindShown != null && hints.isEmpty()) { val left = chordMode; chordMode = chordsOther ?: false; chordsOther = left }
        kindShown = bassTrack
    }
    bassSingleNotes(bassTrack, trackName, singleFor, tutoOn = hints.isNotEmpty())?.let { (consumed, single) ->
        singleFor = consumed
        if (single) chordMode = false
    }
    // Tour 9 (F114): off until asked: ticked on a melody or a chords track, the bass shown under it puzzled testers.
    var showGhosts by rememberSaveable { mutableStateOf(false) }
    // Lot « tuto-flèches » (seats H a and D a, the riff after the chords): a step of the tutorial whose dotted notes come one
    // at a time begins with « Accords » off (it stayed on from the chords' step: a touch beside a dotted note wrote a chord,
    // and nothing said why). Once a step: turned on again by the user, it stays.
    // Tour 6 (review of lot « tuto-flèches »): turned off once per step; the roll coming back on the same step turned
    // off the « Accords » the user had turned on.
    // Tour 7, D4 (seat 1a, the chords' step): the other way round, a step whose dotted notes are chords begins with
    // « Accords » on, so the Facile consigne no longer spends a gesture on « Allume « Accords » ». Once a step too.
    val tutoStep = com.pocketstudio.app.tuto.TutoHints.step
    val byStart = hints.groupBy { it.start }.values
    val singleNotes = hints.isNotEmpty() && byStart.all { it.size == 1 }
    val chordHints = hints.isNotEmpty() && byStart.all { it.size >= 2 }
    var chordSetFor by rememberSaveable { mutableStateOf<String?>(null) }
    // Whether « Accords » is on by the tuto's hand: the user's own touch on the chip makes it theirs.
    var chordByTuto by rememberSaveable { mutableStateOf(false) }
    val tutoOn = com.pocketstudio.app.tuto.TutoHints.active
    LaunchedEffect(tutoStep, singleNotes, chordHints, tutoOn) {
        // The tuto is over: « Accords » it turned on goes back off (the free piano starts with single notes).
        // Only that one: « Accords » the user turned on is theirs and stays (it went off behind their back).
        if (!tutoOn) { if (chordByTuto) chordMode = false; chordByTuto = false; chordSetFor = null; return@LaunchedEffect }
        if ((singleNotes || chordHints) && com.pocketstudio.app.tuto.TutoHints.active && tutoStep != null && chordSetFor != tutoStep) {
            chordMode = chordHints
            chordByTuto = chordHints
            chordSetFor = tutoStep
        }
    }
    var selectMode by rememberSaveable { mutableStateOf(initialSelection.isNotEmpty()) }
    // Owner (lot « tuto 5 », É8): a pinch zooms the time and the notes, « Tout voir » frames every note; the zoom
    // stays the user's (0: not chosen yet, a bar fits the width). Nothing scrolls nor zooms by itself.
    var stepDp by rememberSaveable { mutableFloatStateOf(0f) }
    var rowDp by rememberSaveable { mutableFloatStateOf(0f) }
    /** « Tout voir » touched (each touch frames again). */
    var fitAll by rememberSaveable { mutableIntStateOf(0) }
    var grid by rememberSaveable { mutableIntStateOf(TICK) }
    var selection by remember { mutableStateOf(initialSelection) }
    // Lot C18T-48 (C18-notes-08: « en changeant de piste, rien n'est choisi. »): a note equal to the one chosen on the
    // track left was chosen on this one too; the tools stay as they are.
    var selectionOf by remember { mutableStateOf(trackKey) }
    if (selectionOf != trackKey) { selectionOf = trackKey; selection = emptySet() }
    // Lot C18T-48: « Sélectionner » is kept over « Clavier »; a tutorial's step with dotted notes to touch begins with
    // « Dessiner » all the same, once per step (the user's own choice during the step stays).
    var pencilSetFor by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(tutoStep, tutoOn, hints.isNotEmpty()) {
        if (!tutoOn) pencilSetFor = null
        else if (hints.isNotEmpty() && tutoStep != null && pencilSetFor != tutoStep) {
            pencilSetFor = tutoStep
            selectMode = false
            selection = emptySet()
        }
    }
    // The bar a paste goes on (« Coller sur la mes. N »): the one chosen above the grid, or the one after a copy.
    var targetBar by rememberSaveable { mutableIntStateOf(0) }
    // Lot C18T-18 (V1-014): the bar touched above the grid (-1: none since the last copy or paste): « Coller » goes there
    // while it is in sight, even with notes on it, even while playing. Another track: asked again.
    var askedBar by rememberSaveable(trackName) { mutableIntStateOf(-1) }
    var localBoard by remember { mutableStateOf<com.pocketstudio.model.NoteClipboard?>(null) }
    val board = clipboard ?: localBoard
    // Lot REP-RESTES-NOTES (S-18-4): two tracks may have the same name. The bar touched is this track's own; the one after
    // the notes copied stays offered on the next track.
    val shownTrack = "$trackKey|$trackName"
    // Lot C18T-48: also when the track changed while « Clavier » was shown (the grid's state is kept over it).
    var askedOn by rememberSaveable { mutableStateOf(shownTrack) }
    if (askedOn != shownTrack) { askedOn = shownTrack; askedBar = -1; targetBar = board?.let { it.fromBar + it.bars } ?: 0 }
    val copyNotes: (com.pocketstudio.model.NoteClipboard) -> Unit = { b ->
        localBoard = b
        actions.copyNotes(b)
        targetBar = b.fromBar + b.bars
        askedBar = -1
    }
    // Notes edited elsewhere (undo, another tool) leave the selection.
    val live = selection.filter { it in clip.notes }.toSet()
    if (live != selection) selection = live
    val clipNow by rememberUpdatedState(clip)
    val apply: (NoteEdits.Result, String?) -> Unit = { r, key -> actions.replaceClip(r.clip, key); selection = r.selection }
    // Lot C18T-18 (V1-208): the notes « Mettre les notes dans la gamme » just moved are chosen (lit).
    val fitted = JustFitted.last
    LaunchedEffect(clip, fitted) {
        if (fitted == null || clip.notes != fitted.clip.notes) return@LaunchedEffect
        selection = stillChosen(NoteEdits.Result(clip, emptySet()), fitted.spots).selection
        JustFitted.last = null
    }
    // Lot C18T-18 (V1-013, C18-notes-06, C18-notes-07): what a paste or a copy did, said over the grid's top until the
    // notes or the loop change again.
    var said by remember(trackKey, trackName) { mutableStateOf<RollSaid?>(null) }
    val sayPlace: (NoteEdits.Result) -> Unit = { r ->
        val now = (if (r.selection.isEmpty()) clip else r.clip).sanitized()
        said = when {
            r.dropped > 0 && now.room == 0 -> RollSaid(tr("Plus de place : cette piste a déjà toutes les notes qu'elle peut contenir."), now)
            r.dropped > 0 && now.steps + barSteps > NoteClip.MAX_STEPS -> RollSaid(tr("Plus de place : la boucle est déjà à sa longueur maximale."), now)
            r.dropped > 0 -> RollSaid(tr("Plus de place : allonge la boucle pour que tout y tienne."), now, longer = true)
            now.steps > clip.steps -> RollSaid(tr("La boucle s'est allongée pour que tout y tienne : %s.",
                trCount((now.steps + barSteps - 1) / barSteps, "1 mesure", "%d mesures")), now, news = true)
            else -> null
        }
    }
    // Lot P-01 (V2-376): a shorter loop says the notes it hides, « + » beside the words; a longer one, those still waiting.
    val resize: (Int) -> Unit = { steps ->
        val now = clip.withSteps(steps)
        if (now.hidden.size > clip.hidden.size || (now.steps > clip.steps && now.hidden.isNotEmpty())) said = RollSaid(
            trCount(now.hidden.size, "1 note cachée : elle revient avec « + ».", "%d notes cachées : elles reviennent avec « + »."), now, longer = true, news = true,
        )
        actions.setSteps(steps)
    }
    LaunchedEffect(clip, said) {
        val words = said ?: return@LaunchedEffect
        if (words.isAbout(clip)) words.shown = true else if (words.shown) said = null
        // Only news: it leaves the notes under it after the time to read it.
        if (words.news) { kotlinx.coroutines.delay(8_000); said = null }
    }
    // Lot REP-RESTES-NOTES (p01a-D1): the scale locked, a note touched out of it lands beside the finger: said, with the way
    // to have it there, once the note is written (at once when it was there already). Held for the touch's own time only.
    val english = com.pocketstudio.app.settings.englishNotes()
    val awaited = remember(trackKey, trackName) { arrayOfNulls<Pair<String, (Note) -> Boolean>>(1) }
    val awaitedScope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(clip) {
        val (words, isIt) = awaited[0] ?: return@LaunchedEffect
        awaited[0] = null
        if (clip.notes.any(isIt)) said = RollSaid(words, clip, news = true)
    }
    val writtenAt: (Int, Int, Int) -> Unit = { start, touched, put ->
        val isIt: (Note) -> Boolean = { it.start == start && it.pitch == put }
        val words = if (touched == put) null else tr(
            "%1\$s n'est pas dans la gamme : ta note est posée sur %2\$s. « Verrouiller la gamme » éteint, elle reste où tu touches.",
            keyedName(touched, english, harmony), keyedName(put, english, harmony),
        ) to isIt
        awaited[0] = words
        if (words != null) {
            if (clip.notes.any(isIt)) said = RollSaid(words.first, clip, news = true)
            awaitedScope.launch { kotlinx.coroutines.delay(500); if (awaited[0] === words) awaited[0] = null }
        }
    }
    // p01a-D5: a touch beside the tutorial's dotted notes that writes nothing (« Accords » on, SONS-29; a written note) is answered.
    val besideDotted: () -> Unit = { said = RollSaid(tr("Rien à poser ici : touche les notes en pointillé."), clip, news = true) }
    // The notes last chosen by a bar's number (V2-072: that bar is copied as a whole one).
    var barNotes by remember(trackKey, trackName) { mutableStateOf(emptySet<Note>()) }
    val duplicate: (Set<Note>) -> Unit = { chosen ->
        // What is said is about the notes as they are laid down (a copy may shorten a note of its pitch, or be shortened).
        val wholeBar = chosen.isNotEmpty() && chosen == barNotes
        val asked = NoteEdits.duplicate(clip, chosen, barTicks, wholeBar)
        val copied = if (asked.selection.isEmpty()) asked else laidDown(clip, asked)
        sayPlace(copied)
        // Lot REP-RESTES-NOTES (p01a-D3): a bar, or several notes, copied onto others: both stay, and it is said, after what
        // [sayPlace] says of the loop, if anything. One note alone is seen at once, as if written there (C18T-61); a copy that
        // falls on the very same notes adds nothing. The notes a longer loop shows again count as well, and those that cut the copy short.
        val shown = clip.copy(steps = copied.clip.steps, notes = clip.notes + clip.hidden.filter { it.start < copied.clip.ticks }).sanitized()
        if ((wholeBar || chosen.size > 1) && copied.clip.sanitized().notes != shown.notes && landsOnOthers(shown, chosen, asked.selection, barTicks)) {
            val (before, bars) = clip to barNotes
            val place = said
            said = RollSaid(listOfNotNull(place?.words, tr("Il y avait déjà des notes ici : la copie s'y ajoute.")).joinToString(" "),
                copied.clip.sanitized(), longer = place?.longer == true, news = place?.news != false,
                undo = {
                    // The notes and the loop as they were; what else was set since (the arpeggio) stays.
                    apply(NoteEdits.Result(clipNow.copy(steps = before.steps, notes = before.notes, hidden = before.hidden), chosen), null)
                    barNotes = bars
                })
        }
        if (copied.selection.isNotEmpty()) apply(copied, null)
        // The copy of a whole bar is one too: « Dupliquer » again goes on to the bar after.
        if (wholeBar && copied.selection.isNotEmpty()) barNotes = copied.selection
    }
    val chipColors = pillColors()
    val hScroll = rememberScrollState()
    // n° 34: the grid's vertical scroll, read by the tutorial's line too (« plus haut ↑ »).
    val rollV = rememberScrollState()
    // Tour 6 lot 1 (T4, N4): the rows really in sight, from the roll's top (pixels): what is not scrolled away by
    // the page and not under the tutorial's panel (a 360 dp phone at 130 % kept about 130 px of rows above it).
    val rollSight = remember { mutableStateOf<ClosedFloatingPointRange<Float>?>(null) }
    // The line, the bar numbers and the grid together, for the page to bring them up.
    val rollBring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var rollBoxTall by remember { mutableIntStateOf(0) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    // The place a zoom keeps where it is (a pinch: under the fingers; « − » and « + »: the middle), put back by the grid.
    val zoomAnchor = remember { mutableStateOf<FloatArray?>(null) }
    // A tablet: taller rows for the fingers, every note named, tools that wrap instead of being cut.
    val tablet = isTablet()
    val keysWidth = if (tablet) TABLET_KEYS else KEYS
    // Short loops fill the width on a big screen (tablet) instead of leaving the right half empty.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        val viewWidth = (maxWidth - keysWidth).value.coerceAtLeast(1f)
        // Not chosen yet: a whole bar in sight on a phone (testers, lot « tuto 5 »: half a bar was shown, no bar number in it),
        // a short loop filling a tablet's width.
        // Lot « tuto-flèches » (seat H a): down to [FIT_STEP] so that the bar really fits a 360 dp phone (18 dp a sixteenth
        // left its last one cut at the edge: the bar's last dotted note half out of the frame, a wrong note put beside it).
        val defaultStep = (viewWidth / barSteps).coerceIn(FIT_STEP, ZOOMS[1].value)
        val stepWidth = maxOf(if (stepDp > 0f) stepDp else defaultStep, viewWidth / clip.steps).coerceAtMost(MAX_STEP).dp
        // A whole number of pixels a row: the keys (one box a row) and the grid's rows (drawn) stay in line at any zoom.
        val rowHeight = with(LocalDensity.current) {
            (if (rowDp > 0f) rowDp else (if (tablet) TABLET_ROW else ROW).value).dp.toPx().roundToInt().coerceAtLeast(1).toDp()
        }
        val baseRow = (if (tablet) TABLET_ROW else ROW).value
        val zoomBy: (Float, Float) -> Unit = { fx, fy ->
            // From the zoom as it is now (the states, read at each call: a pinch calls this many times between two frames).
            val step = maxOf(if (stepDp > 0f) stepDp else defaultStep, viewWidth / clip.steps)
            val row = if (rowDp > 0f) rowDp else baseRow
            stepDp = (step * fx).coerceIn(minOf(MIN_STEP, viewWidth / clip.steps), MAX_STEP)
            rowDp = (row * fy).coerceIn(MIN_ROW, MAX_ROW)
        }
        val stepPxNow = with(LocalDensity.current) { stepWidth.toPx() }
        val rowPxNow = with(LocalDensity.current) { rowHeight.toPx() }
        // Lot C18T-18 (C18-notes-04): « − » and « + » keep the middle of what is in sight, as a pinch keeps what is under it
        // (bar 5 looked at, one touch on « + » showed bar 3).
        val zoomTime: (Float) -> Unit = { by ->
            val half = hScroll.viewportSize / 2f
            zoomAnchor.value = zoomAnchor.value ?: floatArrayOf((hScroll.value + half) / stepPxNow, half, rollV.value / rowPxNow, 0f)
            zoomBy(by, 1f)
            // The width drawn did not change (the whole loop was already in sight): nothing will put the place back, it is
            // forgotten, or a later zoom would bring the grid back to it.
            if (maxOf(stepDp, viewWidth / clip.steps).coerceAtMost(MAX_STEP) == stepWidth.value) zoomAnchor.value = null
        }
        // Lot C18T-18 (V1-207): ▲ and ▼ touched: the grid scrolls just enough to keep the chosen notes in sight.
        var raised by remember { mutableIntStateOf(0) }
        val raise: (Int) -> Unit = { by -> apply(carried(clip, selection, 0, by), "sel-pitch"); raised += if (by > 0) 1 else -1 }
        val raisedSeen = remember { intArrayOf(0) }
        LaunchedEffect(raised) {
            val up = raised > raisedSeen[0]
            if (raised == raisedSeen[0]) return@LaunchedEffect
            raisedSeen[0] = raised
            // The rows of a note past the usual ones are laid out first.
            androidx.compose.runtime.withFrameNanos { }
            if (selection.isEmpty()) return@LaunchedEffect
            val high = maxOf(HIGH, clipNow.notes.maxOfOrNull { it.pitch } ?: HIGH)
            val top = (high - selection.maxOf { it.pitch }) * rowPxNow
            val bottom = (high - selection.minOf { it.pitch } + 1) * rowPxNow
            val seen = rollSight.value?.takeIf { it.endInclusive - it.start >= 3 * rowPxNow } ?: 0f..rollV.viewportSize.toFloat()
            rollV.scrollTo(scrollToSee(rollV.value.toFloat(), top, bottom, seen, up).roundToInt())
        }
        Column(Modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ToolRow(tablet) {
                FilterChip(selected = !selectMode, onClick = { selectMode = false; selection = emptySet() }, label = { Text(tr("✏ Dessiner")) }, colors = chipColors,
                    modifier = Modifier.testTag("mode_draw"))
                FilterChip(selected = selectMode, onClick = { selectMode = true }, label = { Text(tr("⬚ Sélectionner")) }, colors = chipColors,
                    modifier = Modifier.testTag("mode_select"))
                // « Tout voir » (owner, lot « tuto 5 »): every bar, from the lowest note to the highest, in one touch.
                val density = LocalDensity.current
                var openedFit by remember { mutableIntStateOf(-1) }
                val frameAll: (Boolean) -> Unit = { bring ->
                    val pitches = (clip.notes + hints).map { it.pitch }
                    stepDp = (viewWidth / clip.steps).coerceAtMost(MAX_STEP)
                    val span = if (pitches.isEmpty()) 24 else pitches.max() - pitches.min() + 3
                    // Lot T18-10 (V2-143: « Je touche « Tout voir » : toutes mes notes tiennent à l'écran. »): in the rows the page
                    // shows now, not in the whole grid's height (its bottom under the page's edge). Too few of them, the page
                    // brings the whole grid up instead, and the notes are framed again once it stands still. Never by itself when
                    // « Notes » opens (the tools left the screen: Coquille3SeatTest): only when « Tout voir » is touched.
                    // A whole number of pixels, never rounded up: many rows would pass the edge.
                    val whole: (Float) -> Float = { dp -> with(density) { maxOf(MIN_ROW, kotlin.math.floor(dp.dp.toPx() + 0.01f).toDp().value) } }
                    val row = rollSight.value?.let { with(density) { rowToFrame(pitches, it.start.toDp().value, it.endInclusive.toDp().value, gridHeight.value) } }?.let(whole)
                    // Lot P-01 (R-10-toutvoir): rows too thin to be named in the part in sight too: the whole grid comes up.
                    val lift = bring && !tutoOn && (row == null || row < NAMED_ROW)
                    rowDp = row.takeUnless { lift } ?: whole((gridHeight.value / span).coerceIn(MIN_ROW, MAX_ROW))
                    if (lift) scope.launch { rollBring.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 1f, rollBoxTall.toFloat())) }
                    zoomAnchor.value = null
                    fitAll++
                }
                // P1: « Notes » asked for every note played: framed when some are past the first bar (one bar is the default).
                LaunchedEffect(frameAllAsked) {
                    if (!frameAllAsked) return@LaunchedEffect
                    if (clip.notes.any { it.start + it.length > barTicks }) { frameAll(false); openedFit = fitAll }
                    framed()
                }
                // Lot T18-10 (V2-131, V2-143): framed before the page came to rest (the notes just opened, the grid brought
                // up): once more when it has, only if notes are left out and nothing was zoomed since.
                LaunchedEffect(openedFit) {
                    if (openedFit < 0) return@LaunchedEffect
                    val put = rowDp
                    val putStep = stepDp
                    var seen: ClosedFloatingPointRange<Float>? = null
                    for (look in 0 until 8) {
                        seen = rollSight.value
                        kotlinx.coroutines.delay(250)
                        if (seen != null && seen == rollSight.value) break
                    }
                    val now = seen ?: return@LaunchedEffect
                    if (rowDp != put || stepDp != putStep || fitAll != openedFit) return@LaunchedEffect
                    val pitches = clipNow.notes.map { it.pitch }
                    val needed = if (pitches.isEmpty()) 0f else (pitches.max() - pitches.min() + 2) * with(density) { put.dp.toPx() }
                    if (needed > now.endInclusive - now.start + 1f) frameAll(false)
                }
                FilterChip(
                    selected = false,
                    onClick = { frameAll(true); openedFit = fitAll },
                    label = { Text(tr("Tout voir"), maxLines = 1, softWrap = false) }, colors = chipColors,
                    modifier = Modifier.testTag("roll_fit"),
                )
                // The word with its buttons (a tablet's row wraps them together).
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("  Zoom"), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { zoomTime(1 / 1.5f) }, enabled = stepWidth.value > minOf(MIN_STEP, viewWidth / clip.steps) + 0.01f, modifier = Modifier.testTag("zoom_out").named(tr("Dézoomer"))) { Text("−") }
                    // The level between − and +, so the gap between them means something.
                    if (tablet) Text(com.pocketstudio.model.i18n.percent((stepWidth.value / ZOOMS[1].value * 100).roundToInt()), style = MaterialTheme.typography.labelLarge,
                        color = Neon.TextSecondary, modifier = Modifier.testTag("zoom_level"))
                    TextButton(onClick = { zoomTime(1.5f) }, enabled = stepWidth.value < MAX_STEP - 0.01f, modifier = Modifier.testTag("zoom_in").named(tr("Zoomer"))) { Text("+") }
                }
            }
            val loop: @Composable () -> Unit = {
                // Phase 37: any number of whole bars, 1 to 16. Audit final: bars of the time signature (12 steps in 3/4).
                Text(tr("Boucle"), style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { resize(loopBars(clip.steps, barSteps, -1)) }, enabled = clip.steps > barSteps, modifier = Modifier.testTag("loop_minus").named(tr("Boucle plus courte"))) { Text("−") }
                    // SONS-39: from 1 to 16 bars was fifteen touches on « + »: the number itself opens the usual lengths.
                    var lengths by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { lengths = true }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)) {
                            Text(com.pocketstudio.app.ui.barsShort(((clip.steps + barSteps - 1) / barSteps).coerceAtLeast(1)), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan, maxLines = 1, softWrap = false,
                                modifier = Modifier.testTag("loop_bars"))
                            androidx.compose.material3.Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
                        }
                        com.pocketstudio.ui.ScaledDropdownMenu(expanded = lengths, onDismissRequest = { lengths = false }) {
                            LOOP_LENGTHS.filter { it * barSteps <= NoteClip.MAX_STEPS }.forEach { bars ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(trCount(bars, "1 mesure", "%d mesures"), color = if (bars * barSteps == clip.steps) Neon.Cyan else Color.Unspecified) },
                                    onClick = { lengths = false; resize(bars * barSteps) },
                                    modifier = Modifier.testTag("loop_bars_$bars"),
                                )
                            }
                        }
                    }
                    TextButton(onClick = { resize(loopBars(clip.steps, barSteps, 1)) }, enabled = clip.steps + barSteps <= NoteClip.MAX_STEPS, modifier = Modifier.testTag("loop_plus").named(tr("Boucle plus longue"))) { Text("+") }
                }
            }
            val noteLengths: @Composable () -> Unit = {
                Text(tr("  Note"), style = MaterialTheme.typography.bodySmall)
                NEW_LENGTHS.forEach { (steps, label) ->
                    FilterChip(selected = newSteps == steps, onClick = { lengths = lengths + (lengthOf to steps) }, label = { Text(label) }, colors = chipColors)
                }
            }
            val grids: @Composable () -> Unit = {
                Text(tr("  Grille"), style = MaterialTheme.typography.bodySmall)
                GRIDS.forEach { (ticks, label) ->
                    FilterChip(selected = grid == ticks, onClick = { grid = ticks }, label = { Text(label) }, colors = chipColors,
                        modifier = Modifier.testTag("grid_$ticks"))
                }
            }
            // Read through a derived state: a scroll recomposes the roll only when the bar it names changes.
            val pasteBar by remember(stepPxNow, barSteps, clip, board, trackName) {
                androidx.compose.runtime.derivedStateOf {
                    val lastBar = NoteClip.MAX_STEPS / barSteps - 1
                    val left = hScroll.value.toFloat()
                    val right = left + hScroll.viewportSize
                    val barPx = stepPxNow * barSteps
                    // Lot C18T-18 (V1-014): the bar touched above the grid, while it is in sight.
                    if (board != null && askedBar in 0..lastBar && askedBar * barPx < right && (askedBar + 1) * barPx > left) return@derivedStateOf askedBar
                    val bar = pasteBarFor(playBar, targetBar, left, right, barPx, lastBar)
                    // F17 (SONS-44): while playing, never on the notes already there (merged, they were lost): the
                    // next free bar. F47 (SONS-42, SONS-43): the roll standing still, a bar in sight, the ruler lights it.
                    board?.let {
                        if (playBar >= 0) freePasteBar(clip, it, bar, barTicks, lastBar)
                        else pasteBarInSight(clip, it, bar, left, right, barPx, barTicks, lastBar)
                    } ?: bar
                }
            }
            val paste: () -> Unit = {
                board?.let { b ->
                    val bar = pasteBar
                    val r = if (playBar >= 0 && bar != askedBar) NoteEdits.pasteOnBar(clip, b, bar, barTicks) else pasteReplacing(clip, b, bar, barTicks)
                    sayPlace(r)
                    if (r.selection.isNotEmpty()) apply(r, null)
                    targetBar = bar + b.bars
                    askedBar = -1
                }
            }
            val pasteButton: @Composable () -> Unit = {
                TextButton(onClick = paste, enabled = board != null, modifier = Modifier.testTag("sel_paste")) { Text(tr("Coller mes. %d", pasteBar + 1), maxLines = 1, softWrap = false) }
            }
            // Lot C18T-18 (V1-145: « La barre d'outils apparaît : la grille reste en place et la ligne « Force » reste visible. »):
            // the chosen notes' tools take the place of the other ones, as many rows and at least as tall: the grid stays
            // under the finger. The heights are the ones without a choice, read again when the width or the letters change.
            val choosing = selectMode || selection.isNotEmpty()
            val density = LocalDensity.current
            var toolsTall by remember(viewWidth, density) { mutableIntStateOf(0) }
            var groupsTall by remember(viewWidth, density) { mutableIntStateOf(0) }
            // Lot REP-RESTES-NOTES (S-18-3): opened or turned with a choice, those heights were never read and the grid jumped
            // when the choice ended: the other tools are laid out first, for one frame.
            val choiceTools = choosing && toolsTall > 0
            androidx.compose.runtime.key(viewWidth, density) { Column(
                Modifier.heightIn(min = if (choiceTools) with(density) { toolsTall.toDp() } else 0.dp).onSizeChanged { if (!choiceTools) toolsTall = it.height },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // A tablet's groups on two lines leave room for them on one line, beside the chosen notes' own.
                val groupsStay = tablet && with(density) { groupsTall.toDp() } >= 80.dp
                if (choiceTools) {
                    // As close together as the groups' two lines (S-18-3: 4 dp more, the grid moved when the choice ended).
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (groupsStay) ToolRow(false) { loop(); noteLengths(); grids() }
                        ToolRow(false, spacing = 2.dp) {
                            SelectionMoves(clip, selection, grid, select = { selection = it }, raise = raise, apply = apply)
                            if (!groupsStay) { grids(); noteLengths() }
                        }
                    }
                } else if (tablet) {
                    // A tablet: whole groups wrap (never a lone « 1/32 » on its line).
                    Box(Modifier.onSizeChanged { groupsTall = it.height }) {
                        ToolRow(true) {
                            listOf(loop, noteLengths, grids).forEach { group ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { group() }
                            }
                        }
                    }
                } else {
                    ToolRow(false) { loop(); noteLengths(); grids() }
                }
                if (frozen) {
                    Text(tr("Piste gelée : elle joue son rendu audio dans le morceau. « Dégeler » (menu de la piste) pour modifier ses notes."),
                        style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("roll_frozen"))
                }
                // Lot C18T-18 (V1-247): « Supprimer » (or « Coller ») stays whole at the row's end, the other tools scroll beside it.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (choiceTools) ToolRow(false, spacing = 2.dp) {
                            SelectionEdits(clip, selection, grid, copy = { NoteEdits.toClipboard(selection, barTicks)?.let(copyNotes) },
                                paste = pasteButton, duplicate = { duplicate(selection) }, apply = apply)
                            if (!groupsStay) loop()
                        } else {
                            // Tour 6 lot 1 (T16), v2: « Basse en fantôme » second, in sight whole (it was the end of a row scrolled sideways,
                            // « Bas… » under the fading edge). The row still scrolls: wrapped, its extra line pushed the grid out of a
                            // phone's screen (the portal's self-test, BenchTour1Test).
                            ToolRow(tablet, spacing = 2.dp) {
                                // Testers (lot « tuto 5 »): « Accords » first, in sight (it was the last of a row cut at the edge).
                                FilterChip(selected = chordMode, onClick = { chordMode = !chordMode; chordByTuto = false }, label = { Text(tr("Accords")) }, colors = chipColors,
                                    modifier = Modifier.testTag("chord_mode"))
                                FilterChip(selected = showGhosts, onClick = { showGhosts = !showGhosts }, label = { Text(tr("Basse en fantôme")) }, colors = chipColors)
                                // « Remettre en rythme » from where the notes were played: « Comme joué » undoes it any time.
                                TextButton(onClick = { actions.quantize(grid, 0.5f) }, modifier = Modifier.testTag("quantize_50")) { Text(tr("En rythme 50 %")) }
                                TextButton(onClick = { actions.quantize(grid, 1f) }, modifier = Modifier.testTag("quantize_100")) { Text(com.pocketstudio.model.i18n.percent(100)) }
                                // SYNTH-6 (SONS-37): what « En rythme » does, one touch away.
                                HelpDot(Glossary.QUANTIZE)
                                if (clip.anyMovedInTime) {
                                    TextButton(onClick = actions.asPlayed, modifier = Modifier.testTag("notes_as_played")) { Text(tr("Comme joué")) }
                                }
                                TextButton(onClick = actions.clear, enabled = clip.notes.isNotEmpty()) { Text(tr("Effacer")) }
                                if (board != null) Copied(board)
                            }
                        }
                    }
                    if (choiceTools) {
                        // It scrolls by itself only if very big letters make it wider than the screen.
                        Box(Modifier.horizontalScroll(rememberScrollState())) {
                            TextButton(onClick = { apply(NoteEdits.delete(clip, selection), null) }, enabled = selection.isNotEmpty(), modifier = Modifier.testTag("sel_delete")) {
                                Text(tr("Supprimer"), color = if (selection.isNotEmpty()) Neon.Red else Color.Unspecified, maxLines = 1, softWrap = false)
                            }
                        }
                    } else if (board != null) pasteButton()
                }
            } }
            // « Tuto de A à Z » (testers, lot « tuto 3 »): how many dotted notes are left, and which way when none is in sight;
            // one line the whole step (the grid never moves under a finger), a touch shows the next one.
            // Testers (lot « tuto 5 »): the tutorial's line, the bar numbers and the grid brought into view together
            // (the line and the bar number were left above the screen).
            // Tour 9, D06 (seats 62, 29: big letters, Mode simple): the page's head and the tutorial's panel left the grid
            // a few pixels in sight (or none), the page never brought it up above the panel: no dotted note to touch, a
            // touch on the line did nothing (it waits for rows in sight). Each step, and each touch on the line while
            // fewer than [FEW_ROWS] rows are in sight, the line, the bar numbers and the grid come up above the panel.
            val spotsHere = com.pocketstudio.app.learn.LocalSpots.current
            val lineAsks = com.pocketstudio.app.tuto.TutoHints.focus
            // Tour 11, G1: the panel opened again (or its room changed) is a new look: the rows come up above it too.
            val panelAt = com.pocketstudio.app.tuto.TutoHints.panelTop.let { if (it == Float.MAX_VALUE) -1 else (it / 16f).toInt() }
            LaunchedEffect(tutoStep, tutoOn, hints.isNotEmpty(), lineAsks, panelAt) {
                if (!tutoOn || hints.isEmpty() || tutoStep == null) return@LaunchedEffect
                // After the page's own bringing (« Créer la piste » sends to the notes: 120 ms).
                kotlinx.coroutines.delay(200)
                val rows = rollSight.value
                if (rows != null && rows.endInclusive - rows.start >= FEW_ROWS * rowPxNow) return@LaunchedEffect
                val below = spotsHere?.roomBelow(0f) ?: 0f
                rollBring.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 1f, rollBoxTall + below))
            }
            // Tour 11, G1 (seat Bd, 360 dp at 130 %): the panel opened again covered the whole roll. While the roll with dotted
            // notes is composed, the panel keeps their rows room, as it does for the drum grid's cells.
            if (tutoOn && hints.isNotEmpty()) androidx.compose.runtime.DisposableEffect(Unit) {
                com.pocketstudio.app.tuto.TutoHints.rollInSight = true
                onDispose { com.pocketstudio.app.tuto.TutoHints.rollInSight = false }
            }
            Column(
                gridModifier.bringIntoViewRequester(rollBring)
                    .onSizeChanged { rollBoxTall = it.height },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (hints.isNotEmpty()) {
                    // Tour 11, B1: the wrong notes beside the dotted ones, read on the notes drawn (« Copier » waits for them to go).
                    val strayKeys = com.pocketstudio.app.tuto.TutoHints.strays?.second.orEmpty().map { it.pitch to it.start }.toSet()
                    val strays = if (strayKeys.isEmpty()) 0 else clip.notes.count { (it.pitch to it.start) in strayKeys }
                    TutoNotesLeft(
                        dottedLeft(hints, clip.notes), hScroll, stepWidth, barSteps, strays = strays,
                        crosses = clip.notes.filter { (it.pitch to it.start) in strayKeys }.sortedBy { it.start },
                        bars = ((clip.steps + barSteps - 1) / barSteps).coerceAtLeast(1), trackName = trackName, copy = copyMotif,
                        vScroll = rollV, rowHeight = rowHeight, high = maxOf(HIGH, clip.notes.maxOfOrNull { it.pitch } ?: HIGH),
                        low = minOf(LOW, clip.notes.minOfOrNull { it.pitch } ?: LOW),
                        sight = rollSight.value, chords = chordMode,
                    )
                }
                // F47 (SONS-43): with notes to paste, the bar lit is the one « Coller » names.
                BarRuler(clip, hScroll, stepWidth, keysWidth,
                    if (board != null) pasteBar else if (choosing) targetBar else -1, barSteps) { bar ->
                    // Tour 9, T8: while the tutorial waits for dotted notes, a bar touched does not choose its notes (the
                    // selection's tools would push the line and the grid down under the finger).
                    if (tutoOn && !selectMode && selection.isEmpty() && dottedLeft(hints, clip.notes).isNotEmpty()) return@BarRuler
                    // A bar touched: its notes chosen (Copier, Supprimer…), and the bar a paste goes on.
                    targetBar = bar
                    askedBar = bar
                    selection = NoteEdits.inBar(clip, bar, barTicks)
                    barNotes = selection
                }
                Box {
                    Grid(
                        clip, if (showGhosts) ghosts else emptyList(), stepOf, newSteps * TICK, actions, gridHeight, harmony, chordMode,
                        hScroll, stepWidth, grid, selectMode, selection, select = { selection = it }, apply = apply,
                        rowHeight = rowHeight, keysWidth = keysWidth, allNames = tablet, keyOn = keyOn, keyOff = keyOff,
                        locked = frozen, barSteps = barSteps, hints = hints, zoomBy = zoomBy, fitAll = fitAll, vScroll = rollV, sight = rollSight,
                        copyNotes = { chosen -> NoteEdits.toClipboard(chosen, barTicks)?.let(copyNotes) }, duplicate = duplicate, hear = hear,
                        trackName = trackName, zoomAnchor = zoomAnchor, writtenAt = writtenAt, besideDotted = besideDotted,
                    )
                    // Over the grid's first rows, never pushing it; a finger on the words reaches the grid under them.
                    said?.takeIf { it.isAbout(clip) }?.let { words ->
                        SaidOverRoll(words, Modifier.align(Alignment.TopEnd).padding(start = keysWidth),
                            undone = { said = null }, longer = { resize(loopBars(clip.steps, barSteps, 1)) })
                    }
                }
            }
            androidx.compose.runtime.key(trackKey, trackName) { VelocityLane(clip, selection, hScroll, stepWidth, apply, keysWidth) }
            Text(
                if (selectMode) tr("Touche des notes ou trace un cadre pour les choisir (cadre : tiens d'abord le doigt sur une case vide, puis glisse) ; glisse une note choisie pour tout déplacer. Couloir du bas : la force de chaque note.")
                else tr("Touche une case : ajoute une note. Touche une note : l'enlève ; si elle est choisie, il faut deux touches : « Aucune », puis la note. Appui long : son menu (force, copier, supprimer…). Glisse : déplace, le bout : allonge. Numéros en haut : toute une mesure. Couloir du bas : glisse pour régler la force."),
                style = MaterialTheme.typography.bodySmall,
                color = Neon.TextSecondary,
            )
            // Lot C18T-18 (V1-014): how to choose the bar « Coller » names.
            if (board != null) Text(tr("Pour coller ailleurs : touche un numéro de mesure."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    }
}

/** What a paste or a copy did, said while the roll shows the notes it left ([clip]). [longer]: a longer loop makes room; [news]: gone by itself. */
private class RollSaid(
    val words: String, private val clip: NoteClip, val longer: Boolean = false, val news: Boolean = false,
    /** What « Annuler (défaire) » beside the words does (null: no such button). */
    val undo: (() -> Unit)? = null,
) {
    /** Its notes were on the screen once: other notes after them, the words are over. */
    var shown = false
    fun isAbout(now: NoteClip) = now.steps == clip.steps && now.notes == clip.notes
}

/**
 * Lot REP-RESTES-NOTES (p01a-D3): [copy], the copy of [chosen], lies where [clip] had other notes: from its first note to its
 * last one's end, and over the whole of its bars ([barTicks] long), silences too, when it is bars copied a number of bars
 * later. A note begun before the place and still held there counts.
 */
internal fun landsOnOthers(clip: NoteClip, chosen: Set<Note>, copy: Set<Note>, barTicks: Int): Boolean {
    if (copy.isEmpty() || chosen.isEmpty()) return false
    val first = chosen.minOf { it.start }
    var from = copy.minOf { it.start }
    var to = copy.maxOf { it.end }
    // Bars for bars: not when the copy starts again in a bar the notes copied are in (across a bar line, or a short one).
    if ((from - first) % barTicks == 0 && from / barTicks > chosen.maxOf { it.start } / barTicks) {
        from = from / barTicks * barTicks
        to = maxOf(to, (copy.maxOf { it.start } / barTicks + 1) * barTicks)
    }
    return clip.notes.any { it !in chosen && it.start < to && it.end > from }
}

/** Lot C18T-18 (V1-208): the last « Mettre les notes dans la gamme » of [HarmonyPanel], for the roll above it to light the notes moved. */
private object JustFitted {
    class Fit(val clip: NoteClip, val spots: Set<Pair<Int, Int>>)
    var last by mutableStateOf<Fit?>(null)
}

/**
 * Lot C18T-18 (V1-207): the scroll nearest [now] that shows the rows from [top] to [bottom] (pixels) in [seen], the part of
 * the roll in sight; taller than it, the edge the notes went to ([up]).
 */
internal fun scrollToSee(now: Float, top: Float, bottom: Float, seen: ClosedFloatingPointRange<Float>, up: Boolean): Float {
    val most = top - seen.start
    val least = bottom - seen.endInclusive
    return (if (least > most) (if (up) most else least) else now.coerceIn(least, most)).coerceAtLeast(0f)
}

/** [said] over the top of the roll, with « + » for the loop when that makes room. */
@Composable
private fun SaidOverRoll(said: RollSaid, modifier: Modifier, undone: () -> Unit, longer: () -> Unit) {
    Row(
        modifier.padding(4.dp).background(Neon.SurfaceHigh, androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(said.words, Modifier.weight(1f, fill = false).testTag("paste_no_room").semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodySmall, color = Neon.Amber)
        if (said.longer) TextButton(onClick = longer, modifier = Modifier.testTag("said_loop_plus").named(tr("Boucle plus longue"))) { Text(tr("Boucle") + " +", maxLines = 1, softWrap = false) }
        said.undo?.let { undo -> TextButton(onClick = { undo(); undone() }, modifier = Modifier.testTag("said_undo")) { Text(tr("Annuler (défaire)"), maxLines = 1, softWrap = false) } }
    }
}

/** The chosen notes' first row (FL Studio Mobile's selection menu, as buttons): how many, all or none, and where they go. */
@Composable
private fun SelectionMoves(
    clip: NoteClip,
    selection: Set<Note>,
    grid: Int,
    select: (Set<Note>) -> Unit,
    raise: (Int) -> Unit,
    apply: (NoteEdits.Result, String?) -> Unit,
) {
    val any = selection.isNotEmpty()
    Text(if (!any) tr("Rien de choisi") else trCount(selection.size, "%d note", "%d notes"),
        style = MaterialTheme.typography.bodySmall, color = Neon.Cyan, modifier = Modifier.testTag("selection_count"))
    TextButton(onClick = { select(clip.notes.toSet()) }, modifier = Modifier.testTag("select_all")) { Text(tr("Tout")) }
    TextButton(onClick = { select(emptySet()) }, enabled = any) { Text(tr("Aucune")) }
    TextButton(onClick = { raise(1) }, enabled = any, modifier = Modifier.testTag("sel_up")) { Text(tr("▲ ½ ton")) }
    TextButton(onClick = { raise(-1) }, enabled = any) { Text(tr("▼ ½ ton")) }
    TextButton(onClick = { raise(12) }, enabled = any) { Text(tr("▲ octave")) }
    TextButton(onClick = { raise(-12) }, enabled = any, modifier = Modifier.testTag("sel_down_octave")) { Text(tr("▼ octave")) }
    // C18-langues-26: said by the screen reader, not only drawn.
    TextButton(onClick = { apply(carried(clip, selection, -grid, 0), "sel-move") }, enabled = any, modifier = Modifier.named(tr("Déplacer les notes plus tôt"))) { Text("◀") }
    TextButton(onClick = { apply(carried(clip, selection, grid, 0), "sel-move") }, enabled = any, modifier = Modifier.named(tr("Déplacer les notes plus tard"))) { Text("▶") }
}

/** The chosen notes' second row: copied, pasted, put in time. « Supprimer » is beside it, never scrolled away. */
@Composable
private fun SelectionEdits(
    clip: NoteClip,
    selection: Set<Note>,
    grid: Int,
    copy: () -> Unit,
    paste: @Composable () -> Unit,
    duplicate: () -> Unit,
    apply: (NoteEdits.Result, String?) -> Unit,
) {
    val any = selection.isNotEmpty()
    TextButton(onClick = copy, enabled = any, modifier = Modifier.testTag("sel_copy")) { Text(tr("Copier")) }
    // On the bar touched, else on the bar playing while it plays, else on the one after a copy.
    paste()
    TextButton(onClick = duplicate, enabled = any, modifier = Modifier.testTag("sel_duplicate")) { Text(tr("Dupliquer")) }
    TextButton(onClick = { apply(stillChosen(NoteEdits.quantize(clip, selection, grid), spotsOf(selection) { NoteEdits.quantize(clip.copy(notes = listOf(it)), setOf(it), grid) }), null) }, enabled = any) { Text(tr("Remettre en rythme")) }
    if (selection.any { it.played != null }) {
        TextButton(onClick = { apply(stillChosen(NoteEdits.asPlayed(clip, selection), spotsOf(selection) { NoteEdits.asPlayed(clip.copy(notes = listOf(it)), setOf(it)) }), null) }) { Text(tr("Comme joué")) }
    }
    TextButton(onClick = { apply(laidDown(clip, NoteEdits.legato(clip, selection)), null) }, enabled = any) { Text(tr("Legato (notes liées)")) }
    TextButton(onClick = { apply(NoteEdits.humanize(clip, selection), null) }, enabled = any) { Text(tr("Humaniser (temps moins raide)")) }
}

/** Phase 37: the notes copied (in this track or another, this part or another), when nothing is chosen. */
@Composable
private fun Copied(board: com.pocketstudio.model.NoteClipboard) {
    val what = trCount(board.notes.size, "%d note", "%d notes")
    Text(
        if (board.from.isNotBlank()) tr("Copié : %1\$s (%2\$s)", what, board.from) else tr("Copié : %s", what),
        Modifier.padding(horizontal = 8.dp).testTag("paste_row"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1,
    )
}

/** Phase 37: the bars' numbers over the grid; a touch picks a bar's notes and where a paste goes. */
@Composable
private fun BarRuler(
    clip: NoteClip,
    hScroll: androidx.compose.foundation.ScrollState,
    stepWidth: androidx.compose.ui.unit.Dp,
    keysWidth: androidx.compose.ui.unit.Dp,
    chosen: Int,
    barSteps: Int,
    pick: (Int) -> Unit,
) {
    Row(Modifier.fillMaxWidth().height(32.dp)) {
        Box(Modifier.width(keysWidth).padding(horizontal = 1.dp), contentAlignment = Alignment.Center) {
            // F115 (t9-20, de 200 %: « Takt » lines dropped): shrunk to the keys' width, as « Force » under them.
            val label = MaterialTheme.typography.labelSmall
            androidx.compose.foundation.text.BasicText(
                tr("mes."), style = label.copy(color = Neon.TextSecondary, letterSpacing = 0.sp), maxLines = 1,
                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(5.sp, label.fontSize),
            )
        }
        Box(Modifier.weight(1f).horizontalScroll(hScroll)) {
            Row {
                // The time signature's bars (the last one cut where the loop ends in 3/4).
                val density = LocalDensity.current
                val stepPx = with(density) { stepWidth.toPx() }
                val labelPx = with(density) { 30.dp.toPx() }
                for (b in 0 until ((clip.steps + barSteps - 1) / barSteps).coerceAtLeast(1)) {
                    val on = b == chosen
                    val barPx = stepPx * minOf(barSteps, clip.steps - b * barSteps).coerceAtLeast(1)
                    Box(
                        Modifier.width(stepWidth * minOf(barSteps, clip.steps - b * barSteps).coerceAtLeast(1)).height(32.dp).padding(horizontal = 1.dp)
                            .background(if (on) Neon.Acid.copy(alpha = 0.25f) else Neon.SurfaceHigh, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                            .clickable { pick(b) }
                            .testTag("roll_bar_$b"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        // Testers (lot « tuto 5 »): the number stays in sight while its bar is (it was at the bar's start,
                        // out of the screen with half a bar shown). Read at layout: a scroll does not recompose.
                        Text("${b + 1}", style = MaterialTheme.typography.labelLarge, color = if (on) Neon.Acid else Neon.TextSecondary, maxLines = 1, softWrap = false,
                            modifier = Modifier.offset {
                                androidx.compose.ui.unit.IntOffset((hScroll.value - b * barSteps * stepPx).coerceIn(0f, (barPx - labelPx).coerceAtLeast(0f)).roundToInt(), 0)
                            }.padding(start = 6.dp))
                    }
                }
            }
        }
    }
}

/** One bar per note, as tall as it is strong: drag a finger along it to set the strengths. */
@Composable
private fun VelocityLane(
    clip: NoteClip,
    selection: Set<Note>,
    hScroll: androidx.compose.foundation.ScrollState,
    stepWidth: androidx.compose.ui.unit.Dp,
    apply: (NoteEdits.Result, String?) -> Unit,
    keysWidth: androidx.compose.ui.unit.Dp,
) {
    val density = LocalDensity.current
    val stepPx = with(density) { stepWidth.toPx() }
    val barColor = Neon.Cyan
    val selColor = Neon.Acid
    val lineColor = Neon.Outline.copy(alpha = 0.55f)
    // Latest values for the gesture without restarting it on every edit.
    val current by androidx.compose.runtime.rememberUpdatedState(clip to selection)
    // Lot P-01 (V2-400): the strength just set, read under « Force », away from the finger; gone a little after it.
    var set by remember { mutableStateOf<Float?>(null) }
    var held by remember { mutableStateOf(false) }
    LaunchedEffect(set, held) {
        if (set == null || held) return@LaunchedEffect
        kotlinx.coroutines.delay(4_000)
        set = null
    }
    Row(Modifier.fillMaxWidth().height(56.dp)) {
        // The same word as the Rhythm tool and the glossary ("Force", "Velocity", "Kracht"), shrunk to fit the keys' width.
        Column(Modifier.width(keysWidth).padding(horizontal = 1.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val label = MaterialTheme.typography.labelSmall
            androidx.compose.foundation.text.BasicText(
                tr("Force"), style = label.copy(color = Neon.TextSecondary, letterSpacing = 0.sp), maxLines = 1,
                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(5.sp, label.fontSize),
            )
            set?.let { v ->
                androidx.compose.foundation.text.BasicText(
                    com.pocketstudio.model.i18n.percent((v * 100).roundToInt()),
                    Modifier.testTag("velocity_value").semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
                    style = label.copy(color = Neon.TextPrimary, letterSpacing = 0.sp), maxLines = 1,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(5.sp, label.fontSize),
                )
            }
        }
        Box(Modifier.weight(1f).horizontalScroll(hScroll)) {
            Canvas(
                Modifier.size(stepWidth * clip.steps, 56.dp).testTag("velocity_lane").pointerInput(stepPx) {
                    awaitEachGesture {
                        var change = awaitFirstDown()
                        // Lot P-01 (V2-426): the first note met says whose strengths this finger sets: the chosen ones', or the others'.
                        var ofChosen: Boolean? = null
                        try {
                            while (true) {
                                val (c, sel) = current
                                val tick = (change.position.x / stepPx * TICK).toInt()
                                val v = (1f - change.position.y / size.height).coerceIn(0.05f, 1f)
                                // Notes starting in the touched sixteenth.
                                val here = c.notes.filter { tick / TICK == it.start / TICK }
                                if (ofChosen == null && here.isNotEmpty()) ofChosen = here.any { it in sel }
                                val targets = here.filter { (it in sel) == ofChosen }.toSet()
                                if (targets.isNotEmpty()) {
                                    set = v
                                    held = true
                                    val r = NoteEdits.setVelocity(c, targets, v)
                                    apply(NoteEdits.Result(r.clip, if (ofChosen == true) (sel - targets) + r.selection else sel), "vel-lane")
                                }
                                change.consume()
                                val event = awaitPointerEvent()
                                change = event.changes.firstOrNull { it.pressed } ?: break
                            }
                        } finally {
                            held = false
                        }
                    }
                },
            ) {
                drawLine(lineColor, Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), 1f)
                clip.notes.forEach { n ->
                    val x = n.start / TICK.toFloat() * stepPx
                    val h = n.velocity * (size.height - 4f)
                    drawRect(if (n in selection) selColor else barColor, Offset(x + 1f, size.height - h), Size((stepPx * 0.4f).coerceAtLeast(3f), h))
                }
            }
        }
    }
}

@Composable
private fun Grid(
    clip: NoteClip,
    ghosts: List<Note>,
    playStep: () -> Int,
    newLength: Int,
    actions: PianoRollActions,
    height: androidx.compose.ui.unit.Dp,
    harmony: Harmony,
    chordMode: Boolean,
    hScroll: androidx.compose.foundation.ScrollState,
    stepWidth: androidx.compose.ui.unit.Dp,
    grid: Int,
    selectMode: Boolean,
    selection: Set<Note>,
    select: (Set<Note>) -> Unit,
    apply: (NoteEdits.Result, String?) -> Unit,
    rowHeight: androidx.compose.ui.unit.Dp,
    keysWidth: androidx.compose.ui.unit.Dp,
    allNames: Boolean,
    keyOn: ((Int, Float) -> Unit)?,
    keyOff: ((Int) -> Unit)?,
    locked: Boolean = false,
    barSteps: Int = 16,
    hints: List<Note> = emptyList(),
    /** A pinch: the time (x) and the notes (y) zoomed by these factors. */
    zoomBy: (Float, Float) -> Unit = { _, _ -> },
    /** « Tout voir » touched: the lowest to the highest note framed, from the first bar. */
    fitAll: Int = 0,
    vScroll: androidx.compose.foundation.ScrollState = rememberScrollState(),
    /** Tour 6 lot 1: written here, the rows in sight from the roll's top (pixels), above the tutorial's panel. */
    sight: androidx.compose.runtime.MutableState<ClosedFloatingPointRange<Float>?>? = null,
    /** The notes given copied (« Copier » of a note's long press). */
    copyNotes: (Set<Note>) -> Unit = {},
    /** « Dupliquer » of the same menu: as the chosen notes' own, it says when there is no room. */
    duplicate: (Set<Note>) -> Unit = {},
    /** The place the next zoom keeps where it is: step, its x in sight, row, its y in sight (pixels). */
    zoomAnchor: androidx.compose.runtime.MutableState<FloatArray?> = remember { mutableStateOf(null) },
    /** Before a note is written by a touch: its start, the pitch touched, the pitch the locked scale gives (p01a-D1). */
    writtenAt: (Int, Int, Int) -> Unit = { _, _, _ -> },
    /** A touch beside the tutorial's dotted notes that writes nothing (p01a-D5). */
    besideDotted: () -> Unit = {},
    /** The track shown (P-g5: a bass opens low, another track shown is placed again). */
    trackName: String? = null,
    /** Tour 11, N22: a chord written in one edit, heard (null: silent). */
    hear: ((List<Int>) -> Unit)? = null,
) {
    val hearNow by androidx.compose.runtime.rememberUpdatedState(hear)
    val pageScroll = remember { androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher() }
    val headerFirst = remember(pageScroll) { KeepHeaderInSight(pageScroll) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    // Audit ultra round 2, n° 27 (seat B c): a long press on a note deleted it without a word (a reflex from other
    // apps is a menu there): it chooses the note and opens its menu, « Supprimer » in it said in words.
    var menu by remember(trackName) { mutableStateOf<Pair<Note, Offset>?>(null) }
    val english = com.pocketstudio.app.settings.englishNotes()
    val density = LocalDensity.current
    val rowPx = with(density) { rowHeight.toPx() }
    val stepPx = with(density) { stepWidth.toPx() }
    val slop = LocalViewConfiguration.current.touchSlop
    // Do1 to Do8, wider when notes lie past it (an import, a transposed track): every note can be seen and touched.
    val low = minOf(LOW, clip.notes.minOfOrNull { it.pitch } ?: LOW)
    val high = maxOf(HIGH, clip.notes.maxOfOrNull { it.pitch } ?: HIGH)
    val rows = high - low + 1
    // Start around C4-C5; the tutorial's dotted notes in view when it shows some (a bass is low).
    // (around the line's middle: a few high notes of a bass must not take the low ones out of sight)
    val hintTop = hints.map { it.pitch }.sorted().takeIf { it.isNotEmpty() }?.let { p -> (p[p.size / 2] + 7).coerceIn(low, high) }
    // Testers (lot « tuto 5 »): placed once when the roll opens and once when a step begins (the user's own
    // « Étape suivante »), never again by itself: the notes written by hand turning into the whole line (the
    // copy) moved the view and its « Do3 » became « Do2 » under the finger.
    // P-g5: another track shown in the same roll is placed again (a bass low, the others around Do4-Do5).
    val bassTrack = trackName?.let { com.pocketstudio.model.TrackRoles.isBassName(it) } == true
    // F48 (SONS-53): a take played low or high opens on its own notes, not on Do4-Do5 with the melody out of sight.
    // A take with half its notes or more in the usual rows keeps them; a narrow one opens with its highest note near
    // the top, a wide one around its middle.
    // Audit ultra round 12, T12-31 (seat Ab: the roll's top note cut): a line kept in the usual rows whose highest
    // notes pass their top opens one row above its highest note, when the whole line fits the rows in sight.
    // Lot T18-10 (V2-131: « Je reviens sur « Grille des notes » : mes notes sont visibles sans défiler. »): with fewer rows
    // in sight than the usual ones (« Tout voir » made them tall, or the page cuts the grid), only those count: notes on
    // the usual rows further down were taken for in sight, and the grid opened empty.
    val openTop: (Float) -> Int = { seenPx ->
        val usual = if (bassTrack) BASS_TOP else 76
        val fits = (seenPx / rowPx).toInt().coerceAtLeast(1)
        val shown = minOf(fits, USUAL_ROWS)
        val p = clip.notes.map { it.pitch }.sorted()
        // Moved as little as needed for the whole line to be in sight, when it fits: no low note left under the edge.
        val whole = { top: Int -> if (p.last() - p.first() < fits) top.coerceIn(p.last(), p.first() + fits - 1) else top }
        when {
            p.isEmpty() || (shown < USUAL_ROWS && p.first() > usual - shown && p.last() <= usual) -> usual
            // Few rows: the whole line when it fits, else around its middle.
            shown < USUAL_ROWS && p.last() - p.first() < shown -> p.last() + if (p.last() - p.first() + 1 < shown) 1 else 0
            shown < USUAL_ROWS -> p[p.size / 2] + shown / 2
            p.count { it in usual - USUAL_ROWS + 1..usual } * 2 < p.size -> if (p.last() - p.first() <= 12) p.last() + 2 else whole(p[p.size / 2] + 7)
            p.last() + 1 > usual && p.last() + 1 - p.first() < fits -> p.last() + 1
            else -> whole(usual)
        }.coerceIn(low, high)
    }
    val step = com.pocketstudio.app.tuto.TutoHints.step
    var placedFor by rememberSaveable { mutableStateOf<String?>(null) }
    var placed by remember { mutableStateOf(false) }
    var placedTrack by remember { mutableStateOf(trackName) }
    if (placedTrack != trackName) { placedTrack = trackName; placed = false }
    val tutoHint = Neon.Amber
    val crossRed = Neon.Red
    // « Tuto de A à Z » (testers, lot « tuto 3 »): the dotted notes still to touch. Lot « tuto 5 »: the roll goes to the
    // next one only when asked (a touch on « Encore 3 notes… » or « Je le fais »), lit a moment; never after a note, but the last one of a bar (V1-266, below).
    val left = remember(hints, clip.notes) {
        dottedLeft(hints, clip.notes).filter { it.pitch in low..high }.sortedWith(compareBy({ it.start }, { -it.pitch }))
    }
    val inSight = sight?.value
    // Tour 6 repairs: the rows in sight once they have stopped moving (0.2 s; null while the roll has not one row in
    // sight). The page brings the roll up from under the tutorial's panel after « Je le fais »: it was placed, and its
    // next note asked for, with no row in sight yet.
    var steady by remember { mutableStateOf<ClosedFloatingPointRange<Float>?>(null) }
    LaunchedEffect(sight, rowPx) {
        val rows = sight ?: return@LaunchedEffect
        androidx.compose.runtime.snapshotFlow { rows.value }.collectLatest { now ->
            if (now == null || now.endInclusive - now.start < rowPx) steady = null
            else {
                kotlinx.coroutines.delay(200)
                steady = now
            }
        }
    }
    // Tour 7 (D1): a placement leaves no dotted note of the bar cut by the rows' edges (half under the tutorial's panel).
    val placeRows: (Float, ClosedFloatingPointRange<Float>) -> Int = { at, rows ->
        val top = at.coerceAtLeast(0f)
        val first = left.firstOrNull()
        val shown = if (first != null && barSteps > 0) {
            val barPx = barSteps * stepPx
            val x = ((first.start / TICK) / barSteps) * barPx
            com.pocketstudio.model.tuto.TutoRollView(x, x + barPx, top + rows.start, top + rows.endInclusive, stepPx, rowPx, high)
        } else null
        (top + (shown?.let { com.pocketstudio.model.tuto.TutoRollHint.whole(left, it) } ?: 0f)).roundToInt().coerceAtLeast(0)
    }
    // Where the placement below left the roll before its rows in sight were steady (null: nothing to place again).
    var placedEarly by remember { mutableStateOf<Int?>(null) }
    var view by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    // Lot P-01 (R-10-bas): room under the lowest row (pixels), when the page hides the grid's bottom and the lowest notes
    // could not be scrolled above its edge.
    var under by remember { mutableFloatStateOf(0f) }
    val placeOpen: suspend (ClosedFloatingPointRange<Float>) -> Unit = { rows ->
        val to = ((high - openTop(rows.endInclusive - rows.start)) * rowPx - rows.start).roundToInt().coerceAtLeast(0)
        val most = vScroll.maxValue
        if (most != Int.MAX_VALUE && to > most && view.height > 0) {
            under = (under + to - most).coerceIn(0f, (view.height - rows.endInclusive).coerceAtLeast(0f))
            // Laid out with that room first.
            androidx.compose.runtime.withFrameNanos { }
            androidx.compose.runtime.withFrameNanos { }
        }
        vScroll.scrollTo(to)
    }
    // Lot REP-RESTES-NOTES (p01a-D6: « La vue ne descend pas vers des notes très graves en laissant sortir celles que je
    // regarde. »): the scroll that shows every row of the dotted notes when they fit in [seen], else their middle one.
    val placeHints: (ClosedFloatingPointRange<Float>) -> Int = { seen ->
        val pitches = hints.map { it.pitch }.sorted()
        val fits = (pitches.last() - pitches.first() + 1) * rowPx <= seen.endInclusive - seen.start
        val middle = if (fits) (pitches.first() + pitches.last()) / 2f else pitches[pitches.size / 2].coerceIn(low, high).toFloat()
        placeRows(((high - middle) * rowPx + rowPx / 2 - (seen.start + seen.endInclusive) / 2), seen)
    }
    val hintsInSight: (ClosedFloatingPointRange<Float>) -> Boolean = { seen ->
        hints.all { (high - it.pitch) * rowPx - vScroll.value >= seen.start && (high - it.pitch + 1) * rowPx - vScroll.value <= seen.endInclusive }
    }
    LaunchedEffect(step, hintTop != null, inSight != null, steady != null, placedTrack) {
        val key = if (hintTop != null) step ?: "" else null
        val rows = steady
        val early = placedEarly
        if (placed && key == placedFor && hintTop != null && rows != null && early != null) {
            // Placed with rows still moving: once more with the steady ones, unless the user has scrolled the roll since.
            placedEarly = null
            if (vScroll.value == early && !hintsInSight(rows)) {
                vScroll.scrollTo(placeHints(rows))
            }
        }
        // Lot T18-10 (V2-131): the same without dotted notes: placed by the grid's height, then by the rows the page shows.
        if (placed && key == null && rows != null && early != null) {
            if (vScroll.value == early) placeOpen(rows)
            placedEarly = null
        }
        if (!placed || (key != null && key != placedFor)) {
            // Tour 6 lot 1 (T4): the dotted notes' middle row in the middle of the rows really in sight (above the
            // tutorial's panel), once that is known; and (T11) a step that begins opens on the bar of its first one.
            val seen = sight?.value
            if (hintTop != null && sight != null && seen == null) return@LaunchedEffect
            if (hintTop != null && seen != null) {
                // Lot REP-RESTES-NOTES (p01a-D6): already all in sight, or all written (« Copier » is asked for, with a taller
                // panel under the grid): the rows looked at do not move.
                val still = placed && (left.isEmpty() || hintsInSight(seen))
                if (!still) vScroll.scrollTo(placeHints(seen))
                if (step != null && com.pocketstudio.app.tuto.TutoHints.active) left.firstOrNull()?.let { first ->
                    val barPx = barSteps * stepPx
                    hScroll.scrollTo(((first.start / TICK) / barSteps * barPx).roundToInt().coerceAtLeast(0))
                }
                placedEarly = if (steady == null && !(still && left.isEmpty())) vScroll.value else null
            } else {
                val span = seen?.let { it.endInclusive - it.start } ?: with(density) { height.toPx() }
                vScroll.scrollTo(((high - (hintTop ?: openTop(span))) * rowPx - (seen?.start ?: 0f)).roundToInt().coerceAtLeast(0))
                placedEarly = if (steady == null && hintTop == null) vScroll.value else null
                // Another track's notes, the rows in sight known already: their lowest ones get their room too.
                if (steady != null && hintTop == null && seen != null) placeOpen(seen)
            }
        }
        if (key != null) placedFor = key
        placed = true
    }
    // C18T-53, V1-266: the last dotted note of a bar just written, the next one in another bar out of sight: that bar
    // comes (along the time only, the rows stay). After any other note the grid does not move under the finger.
    var leftBefore by remember(step, placedTrack) { mutableStateOf(left) }
    LaunchedEffect(left) {
        val before = leftBefore
        leftBefore = left
        val next = left.firstOrNull() ?: return@LaunchedEffect
        if (!com.pocketstudio.app.tuto.TutoHints.active || barSteps <= 0 || view.width <= 0 || left.size >= before.size || !before.containsAll(left)) return@LaunchedEffect
        fun barOf(n: Note) = (n.start / TICK) / barSteps
        if (barOf(before.first()) == barOf(next)) return@LaunchedEffect
        val from = next.start / TICK * stepPx
        val inSight = from >= hScroll.value && from + minOf(next.length / TICK * stepPx, view.width.toFloat()) <= hScroll.value + view.width
        if (!inSight) hScroll.animateScrollTo((barOf(next) * barSteps * stepPx).roundToInt().coerceIn(0, hScroll.maxValue))
    }
    var lit by remember { mutableStateOf<Note?>(null) }
    val focus = com.pocketstudio.app.tuto.TutoHints.focus
    // Tour 8, T0a: the rows folding (null: no fold under way), with the note the touch went to (lit once framed).
    // Lot P01, SONS-58: a fold with no note aside (the dotted chord out of the rows in sight) is still framed after.
    var folding by remember { mutableStateOf<Fold?>(null) }
    // Tour 9, T4: the step the rows' fold was checked for (once when a step begins, as a touch on the line checks it).
    var foldedFor by rememberSaveable { mutableStateOf<String?>(null) }
    // Lot P01, SONS-58: the step the folded rows were framed for (framed again when the rows in sight shrink).
    var framedFor by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(focus, view, steady != null, left.isEmpty(), step, placed) {
        if (view.width <= 0 || view.height <= 0) return@LaunchedEffect
        // Tour 6 repairs: « Je le fais » asks for the note while the roll is still under the tutorial's panel (no row in
        // sight: the note went to the roll's top edge, cut, under « plus haut ↑ »): the asking waits for rows in sight.
        if (sight != null && steady == null) return@LaunchedEffect
        // Lot « tuto-flèches »: asked right after « Copier », the notes to write next not shown yet: the asking waits for them.
        if (left.isEmpty() && com.pocketstudio.app.tuto.TutoHints.active) return@LaunchedEffect
        val asked = focus != com.pocketstudio.app.tuto.TutoHints.focusSeen
        com.pocketstudio.app.tuto.TutoHints.focusSeen = focus
        // Tour 9, T4: a step begins with the dotted notes of the time in sight too far apart for the rows (techno bass,
        // its « Fa » an octave over the « Fa# »): the rows fold once, as at a touch on the line, before any « Touche ici ».
        val begun = step != null && placed && foldedFor != step && left.isNotEmpty()
        if (begun) foldedFor = step
        if (!asked && !begun) return@LaunchedEffect
        // Tour 9, T4: every asking is the user's (a touch on the line, « Je le fais », « Copier »): each one shows every
        // dotted note of the time it goes to, as a touch on the line does (after « Copier » the « Fa » of bar 4 stayed
        // above the rows, « Touche ici » once more).
        val touched = true
        // Tour 6 lot 1 (N4): within the rows really in sight (the tutorial's panel covers the roll's bottom).
        val seen = sight?.value ?: (0f..view.height.toFloat())
        fun shownNow() = com.pocketstudio.model.tuto.TutoRollView(
            left = hScroll.value.toFloat(), right = hScroll.value.toFloat() + view.width, top = vScroll.value + seen.start, bottom = vScroll.value + seen.endInclusive,
            stepPx = stepPx, rowPx = rowPx, high = high,
        )
        val aimed = aimedNotes(left, chordMode)
        // Gone along the time (another bar), the rows are framed for the notes of the time reached: a second pass.
        for (pass in 0 until 2) {
            val shown = shownNow()
            com.pocketstudio.model.tuto.TutoRollHint.next(aimed, shown, barSteps) ?: return@LaunchedEffect
            // Tour 8, T0a: the dotted notes of the time in sight too far apart for the rows (house bass, its two « La »): the
            // rows fold so that they all fit, then the notes are framed (below), instead of going from one to the other.
            val fold = com.pocketstudio.model.tuto.TutoRollHint.folded(left, shown, barSteps, with(density) { MIN_ROW.dp.toPx() })
            if (fold != null) {
                folding = Fold(com.pocketstudio.model.tuto.TutoRollHint.aside(aimed, shown, barSteps))
                // A whole number of pixels a row ([rowHeight] rounds): a little under, never over the row that fits.
                zoomBy(1f, (fold - 0.45f) / rowPx)
                return@LaunchedEffect
            }
            // The step only beginning: its fold checked, the placement of the step is kept.
            if (!asked) return@LaunchedEffect
            val (dx, dy) = com.pocketstudio.model.tuto.TutoRollHint.brought(aimed, shown, barSteps, touched)
            // The note the touch brings from out of the rows is the one lit (control « tuto2 », seat a), once in sight.
            lit = com.pocketstudio.model.tuto.TutoRollHint.lit(aimed, shown, barSteps, touched, vScroll.value.toFloat(), (vScroll.maxValue - vScroll.value).toFloat())
            if (dx != 0f) hScroll.animateScrollTo((hScroll.value + dx).roundToInt().coerceIn(0, hScroll.maxValue))
            if (dy != 0f) vScroll.animateScrollTo((vScroll.value + dy).roundToInt().coerceIn(0, vScroll.maxValue))
            if (dx == 0f) break
        }
    }
    // Tour 8, T0a: the rows folded, every dotted note of the time in sight framed, the one gone to lit.
    LaunchedEffect(rowPx, folding) {
        val gone = folding ?: return@LaunchedEffect
        androidx.compose.runtime.withFrameNanos { }
        val seen = sight?.value ?: (0f..view.height.toFloat())
        // Where the frame is, from the roll's top (the scroll kept from the taller rows means nothing at the new size).
        val shown = com.pocketstudio.model.tuto.TutoRollView(
            left = hScroll.value.toFloat(), right = hScroll.value.toFloat() + view.width, top = seen.start, bottom = seen.endInclusive,
            stepPx = stepPx, rowPx = rowPx, high = high,
        )
        // Lot P01-C: framed on the notes a touch aims at (a chord's bottom notes, « Accords » on), not every dotted note:
        // the chords' top notes may stay above the rows (tour 9, T16: no arrow on the line for them).
        val aimed = aimedNotes(left, chordMode)
        // Lot P01, SONS-58: the rows in sight shrank meanwhile (the panel grew, 200 %): the rows fold again so that the notes fit.
        val again = com.pocketstudio.model.tuto.TutoRollHint.refold(aimed, shown, barSteps, with(density) { MIN_ROW.dp.toPx() })
        if (again != null) {
            zoomBy(1f, (again - 0.45f) / rowPx)
            return@LaunchedEffect
        }
        val to = com.pocketstudio.model.tuto.TutoRollHint.framed(aimed, shown, barSteps).roundToInt().coerceAtLeast(0)
        // The roll's new height is laid out a frame or two after its rows: the scroll can reach the frame then.
        repeat(3) { if (vScroll.maxValue < to) androidx.compose.runtime.withFrameNanos { } }
        lit = gone.lit
        // Cleared last: it is a key of this effect, cleared first it cancelled the scroll above. Cleared also when a drag
        // cuts the scroll short, or the fold would stay pending and frame the notes again at the next zoom.
        try {
            vScroll.animateScrollTo(to.coerceIn(0, vScroll.maxValue))
            framedFor = step
        } finally {
            if (folding === gone) folding = null
        }
    }
    // Lot P01, SONS-58: the rows folded for this step, then the rows in sight shrank (the panel grew): the notes of the
    // time in sight cut or out of the rows are folded and framed again, as at the fold.
    val sightRows = sight?.value?.let { ((it.endInclusive - it.start) / 8f).roundToInt() }
    LaunchedEffect(sightRows) {
        if (framedFor == null || framedFor != step || folding != null || left.isEmpty()) return@LaunchedEffect
        val seen = sight?.value ?: return@LaunchedEffect
        val now = com.pocketstudio.model.tuto.TutoRollView(
            left = hScroll.value.toFloat(), right = hScroll.value.toFloat() + view.width, top = vScroll.value + seen.start, bottom = vScroll.value + seen.endInclusive,
            stepPx = stepPx, rowPx = rowPx, high = high,
        )
        if (!com.pocketstudio.model.tuto.TutoRollHint.framedNow(aimedNotes(left, chordMode), now, barSteps)) folding = Fold(null)
    }
    // The gesture lives across zooms: it reads the latest sizes and zoom (each step multiplies the size it has now).
    val latestZoom = rememberUpdatedState(zoomBy)
    val latestSizes = rememberUpdatedState(stepPx to rowPx)
    // A pinch keeps what is under the fingers where it is: the place (in steps and rows) put back once the new size is laid out.
    var anchor by zoomAnchor
    LaunchedEffect(stepPx, rowPx) {
        val a = anchor ?: return@LaunchedEffect
        anchor = null
        androidx.compose.runtime.withFrameNanos { }
        hScroll.scrollTo((a[0] * stepPx - a[1]).roundToInt().coerceAtLeast(0))
        vScroll.scrollTo((a[2] * rowPx - a[3]).roundToInt().coerceAtLeast(0))
    }
    // « Tout voir »: the first bar on the left, the highest note (a row above it) at the top.
    // Only a new touch frames (the roll shown again keeps the user's place).
    val fitSeen = remember { intArrayOf(fitAll) }
    LaunchedEffect(fitAll) {
        if (fitAll == fitSeen[0]) return@LaunchedEffect
        fitSeen[0] = fitAll
        androidx.compose.runtime.withFrameNanos { }
        hScroll.scrollTo(0)
        val top = (clip.notes + hints).maxOfOrNull { it.pitch }
        vScroll.scrollTo(if (top == null) ((high - 76) * rowPx).roundToInt() else ((high - top - 1) * rowPx - (sight?.value?.start ?: 0f)).roundToInt().coerceAtLeast(0))
    }
    LaunchedEffect(lit) { if (lit != null) { kotlinx.coroutines.delay(2600); lit = null } }
    // ANIM-8: the lit note's ring beats from a loop of its own, drawn on a layer of its own (below).
    val litPulse = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    LaunchedEffect(lit) {
        litPulse.floatValue = 0f
        if (lit != null) rollPulseLoop(litPulse)
    }
    var drag by remember { mutableStateOf<Pair<Note, Note>?>(null) }
    var box by remember { mutableStateOf<Pair<Offset, Offset>?>(null) }
    var groupMove by remember { mutableStateOf<Pair<Int, Int>?>(null) }  // (ticks, semitones) while dragging a selection
    val snap: (Int) -> Int = { t -> (t.toFloat() / grid).roundToInt() * grid }

    val colors = GridColors(
        bg = Neon.Surface, black = Neon.Background, line = Neon.Outline.copy(alpha = 0.35f),
        beat = Neon.Outline.copy(alpha = 0.55f), bar = Neon.TextSecondary, note = Neon.Cyan, ghost = Neon.Magenta.copy(alpha = 0.28f),
        play = Neon.TextPrimary, outside = Color.Black.copy(alpha = 0.35f), rootRow = Neon.Cyan.copy(alpha = 0.10f),
    )
    val selColor = Neon.Acid
    // Testers (lot « tuto 4 »): the keys and the grid each scrolled with the same state, and the keys' labels
    // (« Do3 / Do2 ») jumped an octave while the grid stayed: one vertical scroll now carries both.
    val keysPx = with(density) { keysWidth.roundToPx() }
    val covered = if (com.pocketstudio.app.tuto.TutoHints.active && hints.isNotEmpty() && inSight != null && view.height > 0) (view.height - inSight.endInclusive).coerceAtLeast(0f)
        // Never more than what the page hides: none once the whole grid is in sight.
        else if (inSight != null && view.height > 0) under.coerceAtMost((view.height - inSight.endInclusive).coerceAtLeast(0f)) else under
    val spots = com.pocketstudio.app.learn.LocalSpots.current
    Row(
        Modifier.fillMaxWidth().height(height)
            .onSizeChanged { view = androidx.compose.ui.unit.IntSize((it.width - keysPx).coerceAtLeast(0), it.height) }
            // Tour 6 lot 1 (T4, N4): the rows in sight, from the roll's top: not cut by the page, not under the tutorial's panel.
            .onGloballyPositioned { c ->
                val target = sight ?: return@onGloballyPositioned
                val top = c.positionInWindow().y
                val shown = c.boundsInWindow()
                val from = (shown.top - top).coerceAtLeast(0f)
                val to = (minOf(shown.bottom, spots?.coverTop ?: Float.MAX_VALUE) - top).coerceAtLeast(from)
                if (target.value?.let { it.start == from && it.endInclusive == to } != true) target.value = from..to
            }
            .testTag("roll_view")
            // Two fingers (owner, lot « tuto 5 », É8): spread or pinch, across for the time, up and down for the notes.
            // Taken before the grid and the scrolls see them: a note never lands under a pinch.
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    var last: Offset? = null
                    while (true) {
                        val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        val fingers = event.changes.filter { it.pressed }
                        if (fingers.isEmpty()) break
                        if (fingers.size < 2) { last = null; continue }
                        val a = fingers[0].position
                        val b = fingers[1].position
                        val spread = Offset(abs(a.x - b.x), abs(a.y - b.y))
                        val center = Offset((a.x + b.x) / 2 - keysPx, (a.y + b.y) / 2)
                        last?.let { before ->
                            // An axis counts once the fingers are apart along it (a pinch along the time leaves the rows as they are).
                            val min = 24.dp.toPx()
                            val fx = if (before.x > min && spread.x > min) spread.x / before.x else 1f
                            val fy = if (before.y > min && spread.y > min) spread.y / before.y else 1f
                            if (fx != 1f || fy != 1f) {
                                val (sp, rp) = latestSizes.value
                                anchor = floatArrayOf((hScroll.value + center.x) / sp, center.x, (vScroll.value + center.y) / rp, center.y)
                                latestZoom.value(fx, fy)
                            }
                        }
                        last = spread
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            // F112 (t9-20: a drag up past the lowest row scrolled the page, the roll's header with it): what the roll leaves of
            // an upward drag stays with it; a drag down still gives the page back.
            .nestedScroll(headerFirst, pageScroll)
            .verticalScroll(vScroll)
            // Lot « tuto-flèches »: as much room under the lowest row as the tutorial's panel covers of the roll, so that
            // the lowest notes can come above it (trap's 808 at 130 %: « plus bas ↓ » and no way to scroll that far).
            .padding(bottom = with(density) { covered.toDp() }),
    ) {
        Column(Modifier.width(keysWidth).testTag("roll_keys")) {
            // Zoomed far out the rows are too small to carry a name: the C's lines stay.
            for (p in high downTo low) RollKey(p, rowHeight, keysWidth, english, named = rowHeight.value >= NAMED_ROW && (allNames || p % 12 == 0), keyOn, keyOff, harmony)
        }
        Box(Modifier.weight(1f).horizontalScroll(hScroll)) {
            Canvas(
                Modifier
                    .size(stepWidth * clip.steps, rowHeight * rows)
                    .testTag("piano_roll")
                    // Audit final (22): the notes within TalkBack's reach (the grid is drawn).
                    .semantics {
                        contentDescription = tr("Grille des notes : %s", trCount(clip.notes.size, "1 note", "%d notes"))
                        if (!locked) customActions = rollAccessibleActions(clip.notes, english, actions, harmony)
                    }
                    .pointerInput(clip, newLength, harmony, chordMode, selectMode, selection, grid, stepPx, rowPx, locked, hints) {
                        fun pitchAt(y: Float) = (high - (y / rowPx).toInt()).coerceIn(low, high)
                        fun tickAt(x: Float) = (x / stepPx * TICK).toInt().coerceIn(0, clip.ticks - 1)
                        // F17 (SONS-15): a note's right edge is a finger's width wide, inside it and just past its end.
                        val edgePx = maxOf(stepPx * 0.35f, 14.dp.toPx())
                        // Lot REP-RESTES-NOTES (S-18-2): a grid step (or a row) thinner than the finger's usual reach: a held
                        // finger drags the note from under a step on (at the usual reach it had left by several at once, and a
                        // shorter drag, taken for a touch, erased the note). A brief touch keeps the usual reach, and so does
                        // the way the finger only drifts: a note drawn straight up keeps its exact time.
                        val gridPx = grid / TICK.toFloat() * stepPx
                        fun reach(step: Float) = if (step >= slop) slop else maxOf(2.dp.toPx(), step * 0.75f)
                        fun past(d: Float, step: Float) = if (step >= slop) d else d - d.coerceIn(-slop, slop)
                        // The finger's way along the notes, or across the rows: whole in the way it draws the note (and still so
                        // when it turns: [drawn], kept for the gesture), less the usual reach where it only drifts.
                        fun way(d: Float, other: Float, step: Float, otherStep: Float, drawn: Boolean) =
                            if (drawn || abs(d) >= abs(other) || abs(other) <= reach(otherStep)) d else past(d, step)
                        fun leaves(dx: Float, dy: Float, heldMs: Long) = abs(dx) > slop || abs(dy) > slop ||
                            (heldMs >= 200 && (abs(dx) > reach(gridPx) || abs(dy) > reach(rowPx)))
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (locked) return@awaitEachGesture  // a frozen track: scrolls only
                            val found = clip.noteAt(tickAt(down.position.x), pitchAt(down.position.y))
                            // Phase 37: a note of the selection dragged moves the whole selection (in both modes).
                            if (selectMode || (found != null && found in selection && selection.size > 1)) {
                                if (found == null) {
                                    // A box: the first move decides between a box and a scroll (long press first = box).
                                    var moved = false
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) break
                                        if (!moved && (change.position - down.position).getDistance() > slop) {
                                            if (change.uptimeMillis - down.uptimeMillis < 300) return@awaitEachGesture  // a quick swipe scrolls
                                            moved = true
                                        }
                                        if (moved) {
                                            box = down.position to change.position
                                            change.consume()
                                        }
                                    }
                                    val b = box
                                    box = null
                                    if (b == null) {
                                        if (!moved) select(emptySet())  // a tap on nothing clears
                                        return@awaitEachGesture
                                    }
                                    val (a, c) = b
                                    select(NoteEdits.inBox(clip, tickAt(minOf(a.x, c.x)), tickAt(maxOf(a.x, c.x)) + 1, pitchAt(maxOf(a.y, c.y)), pitchAt(minOf(a.y, c.y))))
                                    return@awaitEachGesture
                                }
                                down.consume()
                                var moved = false
                                var drawnAside = false
                                var drawnUp = false
                                var dx = 0f
                                var dy = 0f
                                var delta = 0 to 0
                                // The block stops at the loop's ends and the keyboard's: its notes keep their gaps.
                                val moving = if (found in selection) selection else setOf(found)
                                val aside = NoteEdits.shiftRange(clip, moving)
                                val upDown = NoteEdits.transposeRange(moving)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    // A second finger: a pinch (É8), the selection stays where it was.
                                    if (event.changes.count { it.pressed } > 1) { groupMove = null; return@awaitEachGesture }
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (change.pressed) { dx = change.position.x - down.position.x; dy = change.position.y - down.position.y }
                                    // Read when the finger lifts too (moved quickly, then held still, it sends nothing more), from
                                    // where it last moved: the view may have scrolled under it since.
                                    if (!moved && leaves(dx, dy, change.uptimeMillis - down.uptimeMillis)) moved = true
                                    if (moved) {
                                        if (abs(dx) > slop && abs(dx) >= abs(dy)) drawnAside = true
                                        if (abs(dy) > slop && abs(dy) >= abs(dx)) drawnUp = true
                                        delta = snap((way(dx, dy, gridPx, rowPx, drawnAside) / stepPx * TICK).roundToInt()).coerceIn(aside) to (-(way(dy, dx, rowPx, gridPx, drawnUp) / rowPx).roundToInt()).coerceIn(upDown)
                                        groupMove = delta
                                    }
                                    if (!change.pressed) break
                                    change.consume()
                                }
                                groupMove = null
                                if (!moved) {
                                    val held = currentEvent.changes.firstOrNull()?.uptimeMillis?.minus(down.uptimeMillis) ?: 0L
                                    if (held > 450) {
                                        // n° 27: a long press opens the note's menu (it deleted it in silence).
                                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        select(selection + found)
                                        menu = found to down.position
                                    } else {
                                        select(if (found in selection) selection - found else selection + found)
                                    }
                                } else {
                                    apply(laidDown(clip, carried(clip, moving, delta.first, delta.second)), null)
                                }
                                return@awaitEachGesture
                            }
                            // Tour 9, S17 (seat 17): a finger drawn along a dotted note of the tutorial (a long one, a wide target)
                            // scrolled the roll, no note written. Started right on it, the gesture is the grid's: the dotted note
                            // is written whole when the finger lifts, as a touch writes it; the roll does not scroll. « On it » is
                            // a touch's own reach (tutoTapTarget: a step aside, a row off), or a finger landing just beside the
                            // drawn note scrolled where a touch there writes it (bench replay of S17).
                            val drawn = if (found == null && selection.isEmpty() && com.pocketstudio.app.tuto.TutoHints.active && hints.isNotEmpty()) {
                                tutoTapTarget(tickAt(down.position.x), pitchAt(down.position.y), dottedLeft(hints, clip.notes))
                            } else null
                            if (drawn != null) {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    // A second finger: a pinch (É8), nothing written.
                                    if (event.changes.count { it.pressed } > 1) return@awaitEachGesture
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                                    if (!change.pressed) break
                                    change.consume()
                                }
                                val chord = dottedTouch(drawn, hints, clip, chordMode)
                                writeDotted(chord, clip, actions, hearNow)
                                return@awaitEachGesture
                            }
                            // F17 (SONS-15, SONS-33): in Draw mode, out of the tutorial, a finger drawn sideways from an empty
                            // cell writes a note as long as the drag (heard, as a touch's), or, started just past a note's
                            // end (its edge), lengthens that note. Drawn up or down, the roll scrolls; the ruler above, the
                            // strengths' lane below and « Sélectionner » still scroll it sideways.
                            if (found == null && selection.isEmpty() && hints.isEmpty() && !com.pocketstudio.app.tuto.TutoHints.active) {
                                val edge = edgeNoteAt(clip.notes, down.position.x, pitchAt(down.position.y), stepPx, edgePx)
                                val startTick = tickAt(down.position.x) / grid * grid
                                val pitch = harmony.snap(pitchAt(down.position.y))
                                var how = 0  // 0: not moved yet, 1: an edge drawn, 2: a note drawn
                                var result: Note? = null
                                while (true) {
                                    val event = awaitPointerEvent()
                                    // A second finger: a pinch (É8), nothing written.
                                    if (event.changes.count { it.pressed } > 1) { drag = null; return@awaitEachGesture }
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || change.isConsumed) { drag = null; return@awaitEachGesture }
                                    if (!change.pressed) break
                                    val dx = change.position.x - down.position.x
                                    val dy = change.position.y - down.position.y
                                    if (how == 0 && (abs(dx) > slop || abs(dy) > slop)) {
                                        if (abs(dy) > abs(dx)) return@awaitEachGesture  // up or down: the roll scrolls
                                        how = if (edge != null) 1 else 2
                                    }
                                    if (how == 0) continue
                                    val next = if (edge != null && how == 1) {
                                        val len = snap((edge.end + past(dx, gridPx) / stepPx * TICK).roundToInt()) - edge.start
                                        edge.copy(length = len.coerceIn(minOf(grid, edge.length), NoteClip.MAX_TICKS))
                                    } else Note(startTick, drawnLength(startTick, tickAt(change.position.x), grid, clip.ticks), pitch)
                                    result = next
                                    drag = (if (how == 1) edge!! else next) to next
                                    change.consume()
                                }
                                drag = null
                                val done = result
                                if (how != 0) {
                                    if (how == 1 && edge != null) { if (done != null && done != edge) actions.change(edge, done) }
                                    else if (done != null) {
                                        writtenAt(done.start, pitchAt(down.position.y), pitch)
                                        if (chordMode) actions.addChord(done.start, done.length, done.pitch) else actions.add(done)
                                    }
                                    return@awaitEachGesture
                                }
                                // Not moved: a touch, as below.
                                val up = currentEvent.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                                if ((up.position - down.position).getDistance() < slop) {
                                    writtenAt(startTick, pitchAt(down.position.y), pitch)
                                    if (chordMode) actions.addChord(startTick, newLength, pitch) else actions.add(Note(startTick, newLength, pitch))
                                }
                                return@awaitEachGesture
                            }
                            if (found == null) {
                                val up = waitForUpOrCancellation() ?: return@awaitEachGesture  // a scroll took it
                                if ((up.position - down.position).getDistance() < slop && selection.isNotEmpty()) {
                                    // Something chosen: a touch on nothing lets it go (FL Studio Mobile's way).
                                    select(emptySet())
                                } else if ((up.position - down.position).getDistance() < slop) {
                                    val tick = tickAt(down.position.x)
                                    // While the tutorial shows dotted notes, a tap snaps to the one it means even if the finger
                                    // was a hair off a note drawn as a sliver at the edge; else the exact note under the tap.
                                    val waiting = if (com.pocketstudio.app.tuto.TutoHints.active) dottedLeft(hints, clip.notes) else emptyList()
                                    val dotted = if (com.pocketstudio.app.tuto.TutoHints.active && hints.isNotEmpty())
                                        tutoTapTarget(tick, pitchAt(down.position.y), waiting)
                                    else hints.firstOrNull { it.pitch == pitchAt(down.position.y) && tick in it.start until it.end }
                                    // SONS-29 (seat t9-27): while the tutorial still waits for dotted notes and « Accords » is on,
                                    // a touch far from all of them writes no stray chord. Without « Accords », the touch is the
                                    // user's own single note and still reaches the grid (HumanLucasBugsTest, double tap).
                                    if (dotted == null && waiting.isNotEmpty() && chordMode) { besideDotted(); return@awaitEachGesture }
                                    val start = tick / grid * grid
                                    val pitch = harmony.snap(pitchAt(down.position.y))
                                    // A dotted note of the tutorial touched: written as it is (its length, its place); with
                                    // « Accords » on, its whole dotted chord at once, one undo step (testers, lot « tuto 5 »: one note).
                                    val chord = dotted?.let { dottedTouch(it, hints, clip, chordMode) }.orEmpty()
                                    if (dotted == null) writtenAt(start, pitchAt(down.position.y), pitch)
                                    if (chord.size > 1) actions.replaceClip(chord.fold(clip) { c, n -> c.add(n) }, null)
                                    else if (dotted != null) actions.add(dotted)
                                    else if (chordMode) actions.addChord(start, newLength, pitch) else actions.add(Note(start, newLength, pitch))
                                }
                                return@awaitEachGesture
                            }
                            val note: Note = found
                            // Tour 9, T8 (blocker): while the tutorial waits for dotted notes, a written note is not chosen
                            // by a touch: the selection's tools (two rows, three on a tablet) took the one-row tool line's
                            // place and the line, the bar numbers and the grid jumped down; the next taps missed the dotted
                            // notes. A tap writes the dotted note in its reach (if any); a long press opens the note's menu.
                            val tutoLeft = if (selection.isEmpty() && com.pocketstudio.app.tuto.TutoHints.active && hints.isNotEmpty())
                                dottedLeft(hints, clip.notes) else emptyList()
                            val keepStill = tutoLeft.isNotEmpty()
                            down.consume()
                            val nearEnd = onRightEdge(down.position.x, note.start / TICK.toFloat() * stepPx, note.end / TICK.toFloat() * stepPx, edgePx)
                            var moved = false
                            // Steps thinner than the reach: once gone aside, the note follows back to the first step too.
                            var wentAside = false
                            var drawnAside = false
                            var drawnUp = false
                            var dx = 0f
                            var dy = 0f
                            var result = note
                            while (true) {
                                val event = awaitPointerEvent()
                                // A second finger: a pinch (É8), the note stays where it was.
                                if (event.changes.count { it.pressed } > 1) { drag = null; return@awaitEachGesture }
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (change.pressed) { dx = change.position.x - down.position.x; dy = change.position.y - down.position.y }
                                // The tutorial waits for a dotted note: the usual reach, a touch there is for writing it. The
                                // end of a note only goes aside. Read when the finger lifts too (moved quickly, then held still),
                                // from where it last moved: the view may have scrolled under it since.
                                val heldMs = if (keepStill) 0L else change.uptimeMillis - down.uptimeMillis
                                if (!moved && (leaves(dx, dy, 0L) || leaves(dx, if (nearEnd) 0f else dy, heldMs))) moved = true
                                if (moved) {
                                    result = if (nearEnd) {
                                        // The end goes onto the grid chosen (« Grille »), a grid step at the shortest.
                                        val len = snap((note.end + (if (keepStill) past(dx, gridPx) else dx) / stepPx * TICK).roundToInt()) - note.start
                                        note.copy(length = len.coerceIn(minOf(grid, note.length), NoteClip.MAX_TICKS))
                                    } else {
                                        // Lot C18T-18 (C18-notes-02, C18-notes-03): straight up, the note keeps its exact time (played a
                                        // hair late, it jumped onto the grid); straight aside, its pitch (out of the scale, it changed key).
                                        if (abs(dx) > slop && abs(dx) >= abs(dy)) drawnAside = true
                                        if (abs(dy) > slop && abs(dy) >= abs(dx)) drawnUp = true
                                        val wayX = if (keepStill) past(dx, gridPx) else way(dx, dy, gridPx, rowPx, drawnAside)
                                        val wayY = if (keepStill) past(dy, rowPx) else way(dy, dx, rowPx, gridPx, drawnUp)
                                        if (abs(dx) >= reach(gridPx)) wentAside = true
                                        val aside = (abs(dx) >= reach(gridPx) || (wentAside && gridPx < slop)) && abs(wayX) >= gridPx / 2f
                                        val up = -(wayY / rowPx).roundToInt()
                                        note.copy(
                                            start = if (aside) snap((note.start + wayX / stepPx * TICK).roundToInt()).coerceIn(0, clip.ticks - grid) else note.start,
                                            pitch = if (up != 0) harmony.snap((note.pitch + up).coerceIn(low, high)) else note.pitch,
                                        )
                                    }
                                    drag = note to result
                                }
                                if (!change.pressed) break
                                change.consume()
                            }
                            drag = null
                            val held = currentEvent.changes.firstOrNull()?.uptimeMillis?.minus(down.uptimeMillis) ?: 0L
                            // Phase 37: a touch chooses the note; round 2 (n° 27): a long press chooses it and opens its menu
                            // (Copier, Dupliquer, Supprimer), it never deletes it without a word.
                            when {
                                moved -> {
                                    if (result != note) actions.change(note, result)
                                    // The note as it was laid: cut short by the next one of its pitch, it stays chosen.
                                    val laid = clip.replace(note, if (result.start != note.start) result.copy(played = null) else result)
                                        .notes.firstOrNull { it.start == result.start && it.pitch == result.pitch } ?: result
                                    if (note in selection) select(selection - note + laid)
                                }
                                held > 450 -> {
                                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    if (!keepStill) select(selection + note)
                                    menu = note to down.position
                                }
                                keepStill -> tutoTapTarget(tickAt(down.position.x), pitchAt(down.position.y), tutoLeft)?.let { dotted ->
                                    val chord = dottedTouch(dotted, hints, clip, chordMode)
                                    writeDotted(chord, clip, actions, hearNow)
                                } ?: besideDotted()
                                // T16-05 (lot PIANO-TOUCHER): with the pencil and nothing chosen, a touch takes the note
                                // away (FL Studio Mobile's way; « Annuler » brings it back). Notes already chosen (a long
                                // press): a touch still adds or drops a note from the choice.
                                selection.isEmpty() -> actions.remove(note)
                                else -> select(if (note in selection) selection - note else selection + note)
                            }
                        }
                    },
            ) {
                val w = size.width
                // Rows: black keys darker.
                for (p in low..high) {
                    val y = (high - p) * rowPx
                    drawRect(if (p % 12 in BLACK) colors.black else colors.bg, Offset(0f, y), Size(w, rowPx))
                    // Locked scale: notes outside it are darkened, the root row is tinted.
                    if (harmony.scale != Scale.Off) {
                        if (!harmony.inScale(p)) drawRect(colors.outside, Offset(0f, y), Size(w, rowPx))
                        else if (Math.floorMod(p - harmony.root, 12) == 0) drawRect(colors.rootRow, Offset(0f, y), Size(w, rowPx))
                    }
                    if (p % 12 == 0) drawLine(colors.beat, Offset(0f, y + rowPx), Offset(w, y + rowPx), 1f)
                }
                // Grid lines: every grid step, stronger on beats and bars.
                var t = 0
                while (t <= clip.ticks) {
                    val x = t / TICK.toFloat() * stepPx
                    val c = when {
                        t % (barSteps * TICK) == 0 -> colors.bar
                        t % (4 * TICK) == 0 -> colors.beat
                        else -> colors.line
                    }
                    drawLine(c, Offset(x, 0f), Offset(x, size.height), if (t % (4 * TICK) == 0) 2f else 1f)
                    t += grid
                }
                fun noteRect(n: Note) = Offset(n.start / TICK.toFloat() * stepPx, (high - n.pitch) * rowPx + 1f) to
                    Size((n.length / TICK.toFloat() * stepPx).coerceAtLeast(4f), rowPx - 2f)
                ghosts.filter { it.pitch in low..high }.forEach { g ->
                    val (o, sz) = noteRect(g)
                    drawRoundRect(colors.ghost, o, sz, CornerRadius(4f))
                }
                // The tutorial's notes still to write: a soft fill and a dashed outline that stand out on the grid.
                val dash = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))
                dottedLeft(hints, clip.notes).filter { it.pitch in low..high }.forEach { h ->
                    val (o, sz) = noteRect(h)
                    drawRoundRect(tutoHint.copy(alpha = 0.22f), o, sz, CornerRadius(4f))
                    drawRoundRect(tutoHint, o, sz, CornerRadius(4f), style = Stroke(2.dp.toPx(), pathEffect = dash))
                }
                val dragging = drag
                val group = groupMove
                clip.notes.forEach { n ->
                    val selected = n in selection
                    val shown = when {
                        dragging != null && dragging.first == n -> dragging.second
                        group != null && selected -> n.copy(start = (n.start + group.first).coerceIn(0, clip.ticks - 1), pitch = (n.pitch + group.second).coerceIn(0, 127))
                        else -> n
                    }
                    val (o, sz) = noteRect(shown)
                    val c = if (selected) selColor else colors.note
                    drawRoundRect(c.copy(alpha = 0.35f + 0.65f * shown.velocity), o, sz, CornerRadius(4f))
                    drawRoundRect(c, o, sz, CornerRadius(4f), style = Stroke(if (selected) 3f else 1.5f))
                }
                // F17 (SONS-33): the note a finger is drawing, before it lifts.
                if (dragging != null && dragging.first !in clip.notes) {
                    val (o, sz) = noteRect(dragging.second)
                    drawRoundRect(colors.note.copy(alpha = 0.35f + 0.65f * dragging.second.velocity), o, sz, CornerRadius(4f))
                    drawRoundRect(colors.note, o, sz, CornerRadius(4f), style = Stroke(1.5f))
                }
                // Tour 11, B1: a note written beside the tutorial's dotted ones keeps its step undone: crossed out, as the
                // drum grid crosses out its hits to take away (the line over the grid counts them).
                val strayKeys = if (hints.isEmpty()) emptySet() else com.pocketstudio.app.tuto.TutoHints.strays?.second.orEmpty().map { it.pitch to it.start }.toSet()
                // C18T-53, V1-258: in the red the words name (« croix rouge »), as on the drum grid, not the dotted notes' amber.
                if (strayKeys.isNotEmpty()) clip.notes.filter { (it.pitch to it.start) in strayKeys && it.pitch in low..high }.forEach { n ->
                    val (o, sz) = noteRect(n)
                    drawLine(crossRed, o, Offset(o.x + sz.width, o.y + sz.height), 2.dp.toPx())
                    drawLine(crossRed, Offset(o.x, o.y + sz.height), Offset(o.x + sz.width, o.y), 2.dp.toPx())
                }
                box?.let { (a, c) ->
                    val tl = Offset(minOf(a.x, c.x), minOf(a.y, c.y))
                    val sz = Size(abs(a.x - c.x), abs(a.y - c.y))
                    drawRect(selColor.copy(alpha = 0.15f), tl, sz)
                    drawRect(selColor, tl, sz, style = Stroke(2f))
                }
            }
            // « Je le fais »: the next one to touch, lit (a ring that beats). ANIM-8: on a layer of its own, its beat read
            // as it is drawn: the grid under it is not drawn again at each step of the beat.
            lit?.let { h ->
                androidx.compose.foundation.layout.Spacer(
                    Modifier.matchParentSize().testTag("roll_lit").graphicsLayer().drawBehind {
                        val k = litPulse.floatValue
                        val o = Offset(h.start / TICK.toFloat() * stepPx, (high - h.pitch) * rowPx + 1f)
                        val sz = Size((h.length / TICK.toFloat() * stepPx).coerceAtLeast(4f), rowPx - 2f)
                        val grow = 3.dp.toPx() + 3.dp.toPx() * k
                        drawRoundRect(tutoHint.copy(alpha = 0.95f - 0.4f * k), Offset(o.x - grow, o.y - grow), Size(sz.width + 2 * grow, sz.height + 2 * grow),
                            CornerRadius(6.dp.toPx()), style = Stroke(3.dp.toPx()))
                    },
                )
            }
            // The play line on a layer of its own, read as it is drawn: the grid under it is not
            // drawn again at each step (audit 16).
            androidx.compose.foundation.layout.Spacer(
                Modifier.matchParentSize().graphicsLayer().drawBehind {
                    val step = playStep()
                    if (step >= 0) {
                        val x = (step % clip.steps) * stepPx
                        drawLine(colors.play, Offset(x, 0f), Offset(x, size.height), 2f)
                    }
                },
            )
            // n° 27: the long-pressed note's menu, at the finger.
            menu?.let { (n, at) ->
                val chosen = if (n in selection) selection else setOf(n)
                Box(Modifier.offset { androidx.compose.ui.unit.IntOffset(at.x.roundToInt(), at.y.roundToInt()) }.size(1.dp)) {
                    com.pocketstudio.ui.ScaledDropdownMenu(expanded = true, onDismissRequest = { menu = null }, modifier = Modifier.testTag("roll_note_menu")) {
                        // Lot C18T-48 (V1-025, V1-016): the note's strength first, as the visit says of a long press; in the
                        // menu's own window, over the tutorial's card, the lane under the grid may stay out of sight.
                        val force = com.pocketstudio.model.i18n.percent((n.velocity * 100).roundToInt())
                        val forceName = if (chosen.size > 1) tr("Force de cette note") else tr("Force")
                        Row(Modifier.width(244.dp).padding(horizontal = 12.dp)) {
                            // Lot REP-RESTES-NOTES (N-48-1): several notes chosen, the strength is this one's alone: said.
                            Text(forceName, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary)
                            Text(force, style = com.pocketstudio.ui.MonoStyle, color = Neon.Cyan)
                        }
                        com.pocketstudio.ui.ProSlider(
                            value = n.velocity, valueRange = 0.05f..1f,
                            onValueChange = { v ->
                                // The note held alone: one held before stays chosen, its strength is not this one's.
                                val r = NoteEdits.setVelocity(clip, setOf(n), v)
                                // The notes chosen stay so; the menu stays on the note it was opened on.
                                apply(NoteEdits.Result(r.clip, if (n in selection) selection - n + r.selection else selection), "force-${n.start}-${n.pitch}")
                                menu = n.copy(velocity = v.coerceIn(0.05f, 1f)) to at
                            },
                            label = forceName, valueText = force,
                            modifier = Modifier.padding(horizontal = 12.dp).width(220.dp).testTag("roll_note_force"),
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(if (chosen.size > 1) tr("Copier ces %d notes", chosen.size) else tr("Copier la note")) },
                            onClick = { menu = null; copyNotes(chosen) }, modifier = Modifier.testTag("roll_note_copy"),
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(tr("Dupliquer")) },
                            onClick = { menu = null; duplicate(chosen) },
                            modifier = Modifier.testTag("roll_note_duplicate"),
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(if (chosen.size > 1) tr("Supprimer ces %d notes", chosen.size) else tr("Supprimer la note"), color = Neon.Red) },
                            onClick = { menu = null; apply(NoteEdits.delete(clip, chosen), null) }, modifier = Modifier.testTag("roll_note_delete"),
                        )
                    }
                }
            }
        }
    }
}

private class GridColors(
    val bg: Color, val black: Color, val line: Color, val beat: Color, val bar: Color,
    val note: Color, val ghost: Color, val play: Color, val outside: Color, val rootRow: Color,
)

private val ARP_RATES = listOf(48 to "1/8", 24 to "1/16", 12 to "1/32")
private val STRUMS: List<Pair<Int, String>>
    get() = listOf(0 to tr("Non"), 3 to tr("Léger"), 8 to tr("Moyen"), 16 to tr("Lent"))

@Composable
private fun ChipRow(label: String, help: Help? = null, content: @Composable () -> Unit) {
    // The labels line up at 78 dp; a longer one (Dutch « Akkoordenschema ») takes what it needs, never cut.
    val title: @Composable () -> Unit = {
        Row(Modifier.widthIn(min = 78.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodySmall, maxLines = 1, softWrap = false)
            if (help != null) HelpDot(help)
        }
    }
    if (isTablet()) {
        // A tablet: the choices wrap under each other instead of running off the card's edge.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            title()
            androidx.compose.foundation.layout.FlowRow(
                Modifier.weight(1f), itemVerticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
            ) { content() }
        }
    } else {
        // The label stays put (never scrolled out of sight, never cut): only the choices scroll.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            title()
            Row(Modifier.weight(1f).fadingHorizontalScroll(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                content()
            }
        }
    }
}

/** A tablet (its smaller side at least 600 dp, upright or lying down), not a phone lying down. */
@Composable
internal fun isTablet(): Boolean = androidx.compose.ui.platform.LocalConfiguration.current.smallestScreenWidthDp >= 600

/** A row of tools: one line that scrolls on a phone, wrapped lines on a tablet ([wrap]). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ToolRow(wrap: Boolean, spacing: androidx.compose.ui.unit.Dp = 6.dp, content: @Composable () -> Unit) {
    if (wrap) {
        androidx.compose.foundation.layout.FlowRow(
            itemVerticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing), verticalArrangement = Arrangement.spacedBy(2.dp),
        ) { content() }
    } else {
        Row(Modifier.fadingHorizontalScroll(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing)) { content() }
    }
}

/**
 * One key of the piano roll's keyboard on the left, the height of its row: white or black like a
 * piano's, [named] with its note, and played while touched when [keyOn] is given.
 */
@Composable
private fun RollKey(
    pitch: Int,
    height: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp,
    english: Boolean,
    named: Boolean,
    keyOn: ((Int, Float) -> Unit)?,
    keyOff: ((Int) -> Unit)?,
    harmony: Harmony = Harmony(),
) {
    val black = pitch % 12 in BLACK
    var down by remember { mutableStateOf(false) }
    val white = Color(0xFFE6E6E1)
    val ebony = Color(0xFF1E2023)
    // The latest pair (chord keys toggled meanwhile), without restarting a gesture under the finger.
    val currentOn by rememberUpdatedState(keyOn)
    val currentOff by rememberUpdatedState(keyOff)
    Box(
        Modifier.size(width, height)
            .then(
                if (keyOn == null) Modifier
                else Modifier.playable(
                    if (harmony.scale != Scale.Off) harmony.noteName(pitch, english) + com.pocketstudio.model.NoteNames.octave(pitch, english)
                    else com.pocketstudio.model.NoteNames.withOctave(pitch, english),
                    start = { currentOn?.invoke(pitch, 0.8f) }, stop = { currentOff?.invoke(pitch) },
                ).pointerInput(pitch) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        // The note stops with the pair that started it (a chord stops as a chord).
                        val on = currentOn ?: return@awaitEachGesture
                        val off = currentOff
                        down = true
                        on(pitch, 0.8f)
                        try {
                            // Released, or the column scrolled under the finger: the note stops.
                            waitForUpOrCancellation()
                        } finally {
                            // Also when the gesture is cancelled (tab switch, rotation): no stuck note.
                            down = false
                            off?.invoke(pitch)
                        }
                    }
                },
            )
            .testTag("roll_key_$pitch"),
        contentAlignment = Alignment.CenterEnd,
    ) {
        val lit = Neon.Cyan
        Canvas(Modifier.matchParentSize()) {
            drawRect(if (down && !black) lit else white)
            // A thin line between white keys; a C's line a little stronger (the octave starts there).
            drawLine(Color.Black.copy(alpha = if (pitch % 12 == 0) 0.45f else 0.15f), Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f), 1f)
            if (black) drawRect(if (down) lit else ebony, Offset.Zero, Size(size.width * 0.6f, size.height))
        }
        if (named) {
            // The C's carry their octave (where am I?); the others just their name, a black key's on it.
            // Audit ultra round 1, n° 34 (seat B d): spelt as the key is (Sol♭ in a flat key, as the tutorial and the
            // chords say), not always with sharps; no key set: sharps as before.
            val name = if (pitch % 12 == 0) com.pocketstudio.model.NoteNames.withOctave(pitch, english)
            else if (harmony.scale != Scale.Off) harmony.noteName(pitch, english)
            else com.pocketstudio.model.NoteNames.pitchClass(pitch, english, sharp = "♯")
            // F115 (t9-11, t9-23 at 200 %: each name higher than its row, over its neighbours'): the name shrinks to its row,
            // with a line as high as its letters, and a black key's to the black part of the key.
            val label = MaterialTheme.typography.labelSmall
            val ink = when {
                black -> Color(0xFFB9BCC2)
                pitch % 12 == 0 -> Color(0xFF1E2023)
                else -> Color(0xFF5A5D63)
            }
            androidx.compose.foundation.text.BasicText(
                name,
                style = label.copy(color = ink, letterSpacing = 0.sp, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
                maxLines = 1,
                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(5.sp, label.fontSize),
                modifier = if (black) Modifier.align(Alignment.CenterStart).padding(start = 3.dp).widthIn(max = (width * 0.6f - 4.dp).coerceAtLeast(1.dp))
                else Modifier.padding(start = 2.dp, end = 3.dp),
            )
        }
    }
}

/**
 * Key, scale, progressions and how chords are played (arpeggio, strum). [toSound]: takes the user
 * to the track's sound, which these settings do not change.
 */
@Composable
fun HarmonyPanel(harmony: Harmony, clip: NoteClip, actions: PianoRollActions, toSound: (() -> Unit)? = null) {
    val performance = clip.performance
    val notes = clip.notes
    val chipColors = pillColors()
    val english = com.pocketstudio.app.settings.englishNotes()
    val guesses = NoteEdits.guessScales(notes)
    if (guesses.isNotEmpty()) {
        ChipRow(tr("Deviner")) {
            guesses.forEach { g ->
                TextButton(onClick = { actions.setHarmony(g.copy(lock = harmony.lock)) }, modifier = Modifier.testTag("guess_${g.root}_${g.scale.name}")) {
                    Text("${g.keyName(english)} ${tr(g.scale.label).inSentence()}")
                }
            }
        }
    }
    ChipRow(tr("Gamme")) {
        Scale.entries.forEach { sc ->
            FilterChip(selected = harmony.scale == sc, onClick = { actions.setHarmony(harmony.copy(scale = sc)) },
                label = { Text(scaleName(sc)) }, colors = chipColors, modifier = Modifier.testTag("scale_${sc.name}"))
        }
    }
    if (harmony.scale != Scale.Off) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                WithHelp(Glossary.SCALE_LOCK) { Text(tr("Verrouiller la gamme"), style = MaterialTheme.typography.bodyMedium) }
                // Lot C18T-48 (V1-005: « Je choisis une gamme : le clavier ne joue que ses notes, ou le verrou visible à côté
                // dit qu'il est éteint. »): right under the scales, and off it says so (it said the same on and off).
                Text(if (harmony.lock) tr("Le clavier, les pads d'accords et le MIDI ne jouent que les notes de la gamme : pas de fausse note.")
                    else tr("Verrou éteint : le clavier joue aussi les notes hors de la gamme."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
            Switch(checked = harmony.lock, onCheckedChange = { actions.setHarmony(harmony.copy(lock = it)) }, modifier = Modifier.testTag("scale_lock").named(tr("Verrouiller la gamme")))
        }
        ChipRow(tr("Tonique")) {
            (0..11).forEach { i ->
                val name = com.pocketstudio.model.NoteNames.key(i, english)
                FilterChip(selected = harmony.root == i, onClick = { actions.setHarmony(harmony.copy(root = i)) }, label = { Text(name) }, colors = chipColors)
            }
        }
        // A scale guides, it does not rewrite: the notes already placed stay where they are, unless asked.
        Text(tr("Changer de gamme ne déplace pas les notes déjà posées."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("scale_keeps_notes"))
        val outside = NoteEdits.outOfScale(notes, harmony)
        // Lot C18T-18 (V1-208: « Je ramène les notes dans la gamme : les notes déplacées s'allument et la page reste en place. »):
        // the roll lights them, and the button's place stays (said done) until these notes or the scale change.
        var fit by remember(harmony) { mutableStateOf<NoteClip?>(null) }
        // Lot P-01 (V2-410): which notes, and where each went (« Do♯4 → Ré4 »).
        var moved by remember(harmony) { mutableStateOf<List<Pair<Int, Int>>>(emptyList()) }
        var tall by remember(harmony) { mutableIntStateOf(0) }
        androidx.compose.runtime.DisposableEffect(Unit) { onDispose { JustFitted.last = null } }
        if (outside == 0 && fit != null && fit?.notes == notes) {
            TextButton(onClick = {}, enabled = false, modifier = Modifier.testTag("fit_done").heightIn(min = with(LocalDensity.current) { tall.toDp() })) {
                val named = moved.take(3).joinToString(", ") { (from, to) -> "${keyedName(from, english, harmony)} → ${keyedName(to, english, harmony)}" }
                Text(tr("Notes mises dans la gamme.") + " " + named + if (moved.size > 3) "…" else "", color = Neon.TextPrimary,
                    modifier = Modifier.semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite })
            }
        }
        if (outside > 0) {
            TextButton(
                onClick = {
                    val done = NoteEdits.fitToScale(clip, harmony)
                    fit = done
                    moved = notes.filterNot { harmony.inScale(it.pitch) }.sortedBy { it.start }.map { it.pitch to harmony.snap(it.pitch) }.distinct()
                    JustFitted.last = JustFitted.Fit(done, notes.filterNot { harmony.inScale(it.pitch) }.mapTo(HashSet()) { it.start to harmony.snap(it.pitch) })
                    actions.replaceClip(done, null)
                },
                modifier = Modifier.testTag("fit_to_scale").onSizeChanged { tall = it.height },
            ) {
                Text(trCount(outside, "Mettre la note hors gamme dans la gamme", "Mettre les %d notes hors gamme dans la gamme"))
            }
        }
    }
    // Pick a progression, then what to make of it: chords, a bass line or an arpeggio.
    var chosen by rememberSaveable { mutableStateOf(Progression.Pop) }
    ChipRow(tr("Progression"), Glossary.PROGRESSION) {
        Progression.entries.forEach { pr ->
            // The numerals of the chords this key really gives (minor ones in lower case).
            FilterChip(selected = chosen == pr, onClick = { chosen = pr }, label = { Text(pr.labelIn(harmony)) }, colors = chipColors,
                modifier = Modifier.testTag("progression_${pr.name}"))
        }
    }
    ChipRow(tr("Créer")) {
        TextButton(onClick = { actions.applyProgression(chosen) }, modifier = Modifier.testTag("make_chords")) { Text(tr("Accords")) }
        TextButton(onClick = { actions.applyBassLine(chosen) }, modifier = Modifier.testTag("make_bass")) { Text(tr("Ligne de basse")) }
        TextButton(onClick = { actions.applyArpeggio(chosen) }, modifier = Modifier.testTag("make_arp")) { Text(tr("Arpège")) }
    }
    Text(tr("Remplace les notes de la piste choisie (Annuler les rend). Une piste par rôle : basse, accords, arpège."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    // Arpeggio and strum only play chords (notes starting together): without one they have nothing to do.
    val chords = NoteEdits.hasChords(notes)
    Text(tr("Jeu des accords"), style = MaterialTheme.typography.titleSmall, color = Neon.TextPrimary,
        modifier = Modifier.padding(top = 6.dp).testTag("chord_play_title"))
    Text(tr("Agit sur les accords (plusieurs notes en même temps)."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    ChipRow(tr("Arpège"), Glossary.ARPEGGIO) {
        ArpMode.entries.forEach { m ->
            // « Off » stays at hand: an arpeggio left on must be able to go, chord or not.
            FilterChip(selected = performance.arp == m, onClick = { actions.setPerformance(performance.copy(arp = m)) }, enabled = chords || m == ArpMode.Off,
                label = { Text(tr(m.label)) }, colors = chipColors, modifier = Modifier.testTag("arp_${m.name}").then(arpSaid(m)?.let { Modifier.named(it) } ?: Modifier))
        }
    }
    if (performance.arp != ArpMode.Off) {
        ChipRow(tr("Vitesse")) {
            ARP_RATES.forEach { (ticks, label) ->
                FilterChip(selected = performance.arpRate == ticks, onClick = { actions.setPerformance(performance.copy(arpRate = ticks)) }, enabled = chords,
                    label = { Text(label) }, colors = chipColors)
            }
        }
    }
    ChipRow(tr("Strum")) {
        STRUMS.forEach { (ticks, label) ->
            FilterChip(selected = performance.strum == ticks, onClick = { actions.setPerformance(performance.copy(strum = ticks)) }, enabled = chords || ticks == 0,
                label = { Text(label) }, colors = chipColors, modifier = Modifier.testTag("strum_$ticks"))
        }
    }
    if (!chords) {
        // The usual mix-up: a note chosen, its sound looked for here. The sound is the track's.
        Text(
            tr("Pas d'accord dans ces notes : rien à changer ici. Le son, lui, est le même pour toute la piste et se règle plus bas."),
            style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("chord_play_none"),
        )
        if (toSound != null) {
            TextButton(onClick = toSound, modifier = Modifier.testTag("go_to_sound")) { Text(tr("Régler le son de la piste")) }
        }
    }
}

/** The arpeggio's directions drawn as arrows, in words for the screen reader (null: already words). */
private fun arpSaid(mode: ArpMode): String? = when (mode) {
    ArpMode.Up -> tr("Montant")
    ArpMode.Down -> tr("Descendant")
    ArpMode.UpDown -> tr("Montant") + ", " + tr("Descendant")
    else -> null
}

/** At most this many notes get TalkBack actions (three each), the first in time. */
private const val ACCESSIBLE_NOTES = 40

/** CMA-34: [pitch] and its octave, named as the roll's keys are: as the song's key writes it (« Mi♭2 » in Do mineur, never « Ré#2 »). */
internal fun keyedName(pitch: Int, english: Boolean, harmony: Harmony): String =
    if (harmony.scale == Scale.Off) com.pocketstudio.model.NoteNames.withOctave(pitch, english)
    else harmony.noteName(pitch, english) + com.pocketstudio.model.NoteNames.octave(pitch, english)

/** For TalkBack, each note (the first [ACCESSIBLE_NOTES]): remove it, a semitone up, a semitone down. */
internal fun rollAccessibleActions(notes: List<Note>, english: Boolean, actions: PianoRollActions, harmony: Harmony = Harmony()): List<androidx.compose.ui.semantics.CustomAccessibilityAction> =
    notes.sortedWith(compareBy({ it.start }, { it.pitch })).take(ACCESSIBLE_NOTES).flatMap { n ->
        val name = tr("%1\$s au pas %2\$d", keyedName(n.pitch, english, harmony), n.start / NoteClip.TICKS_PER_STEP + 1)
        listOf(
            androidx.compose.ui.semantics.CustomAccessibilityAction(tr("Supprimer %s", name)) { actions.remove(n); true },
            androidx.compose.ui.semantics.CustomAccessibilityAction(tr("%s : un demi-ton plus haut", name)) {
                if (n.pitch < HIGH) actions.change(n, n.copy(pitch = n.pitch + 1)); true
            },
            androidx.compose.ui.semantics.CustomAccessibilityAction(tr("%s : un demi-ton plus bas", name)) {
                if (n.pitch > LOW) actions.change(n, n.copy(pitch = n.pitch - 1)); true
            },
        )
    }

/**
 * The tutorial's line over the grid (testers, lot « tuto 5 »): the track and the bar in sight
 * (« Basse · mesure 2/8 »), then « Encore 3 notes en pointillé » (the tutorial's notes [left] to
 * touch), « plus loin → » or « ← plus tôt » when none of them is in sight; a touch brings the next
 * one into view. The notes to write by hand all written ([copy]): « Motif posé ! » and the
 * « Copier » button right here. One line the whole step: the grid never moves under a finger.
 */
@Composable
private fun TutoNotesLeft(
    left: List<Note>, hScroll: androidx.compose.foundation.ScrollState, stepWidth: androidx.compose.ui.unit.Dp, barSteps: Int, bars: Int,
    trackName: String?, copy: (() -> Unit)?,
    vScroll: androidx.compose.foundation.ScrollState? = null, rowHeight: androidx.compose.ui.unit.Dp = 0.dp, high: Int = HIGH,
    /** The roll's lowest row (with [high], the rows drawn). */
    low: Int = LOW,
    /** Tour 6 lot 1: the rows in sight from the roll's top (pixels; null: all of its height). */
    sight: ClosedFloatingPointRange<Float>? = null,
    /** « Accords » on: one touch writes a dotted chord (N8: the line counts touches, not notes). */
    chords: Boolean = false,
    /** Tour 11, B1: the wrong notes written beside the dotted ones (said once they are all written, « Copier » held back). */
    strays: Int = 0,
    /** Those wrong notes (drawn with a cross), in time. */
    crosses: List<Note> = emptyList(),
) {
    val copy = copy.takeIf { strays == 0 }
    val stepPx = with(LocalDensity.current) { stepWidth.toPx() }
    val rowPx = with(LocalDensity.current) { rowHeight.toPx() }
    // Audit ultra round 1, n° 34 (seat B d): the notes left above or below the rows in sight said so, as « plus loin → » is.
    // Tour 6 lot 1 (T4, N4): « in sight » is drawn whole in the rows above the tutorial's panel. One rule for the bar
    // and the rows ([com.pocketstudio.model.tuto.TutoRollHint]), read where it is drawn: a scroll recomposes this line only.
    // Control « tuto2 », seat a: [also], a dotted note of the time in sight out of the rows while others are in sight.
    // Tour 9, T16: read off the notes a touch aims at, as the grid does ([aimedNotes]: with « Accords » on, each dotted
    // chord's bottom note; the upper ones above the rows said « ↑ » with every chord's bottom note in sight), in the rows drawn.
    val aimed = remember(left, chords, low, high) { aimedNotes(left, chords).filter { it.pitch in low..high } }
    val ways by remember(aimed, rowPx, high, vScroll, sight, stepPx, barSteps) {
        androidx.compose.runtime.derivedStateOf {
            val v = vScroll
            val rows = v != null && v.viewportSize != 0
            val shown = com.pocketstudio.model.tuto.TutoRollView(
                left = hScroll.value.toFloat(), right = hScroll.value.toFloat() + hScroll.viewportSize,
                top = (v?.value ?: 0) + (sight?.start ?: 0f), bottom = (v?.value ?: 0) + (sight?.endInclusive ?: (v?.viewportSize ?: 0).toFloat()),
                stepPx = stepPx, rowPx = if (rows) rowPx else 0f, high = high,
            )
            val way = com.pocketstudio.model.tuto.TutoRollHint.way(aimed, shown, barSteps)
            // TUTOB-24 (tour 9, t9-20): one more note out of the time in sight, said on the line (« → »), never touched
            // to (a touch keeps lighting the notes in sight: no back and forth).
            val also = com.pocketstudio.model.tuto.TutoRollHint.also(aimed, shown, barSteps)
            Triple(way, also, com.pocketstudio.model.tuto.TutoRollHint.further(aimed, shown, barSteps))
        }
    }
    val way = ways.first
    val also = ways.second
    val further = ways.third
    // Tour 9 T5: every dotted note left, wherever the roll is (it said « Encore 9 » then « Encore 2 » as the roll was
    // scrolled, nothing written); the arrows of [way] and [also] still say where the ones out of sight are.
    val count = left.size
    // The bar at the middle of the screen (the one the eye is on); Tour 6 lot 1 (N5): the bar of the next dotted note when it
    // is in sight (« Je le fais » put the last note of bar 2 near the left edge, the line said « mesure 3/8 »).
    // Lot P-01 (V1-258): every dotted note written, the bar of the cross in sight, its row too.
    val bar by remember(stepPx, barSteps, bars, left, crosses, rowPx, high, vScroll, sight) {
        androidx.compose.runtime.derivedStateOf {
            fun x(n: Note) = n.start / TICK.toFloat() * stepPx
            fun inTime(n: Note) = x(n) >= hScroll.value && x(n) < hScroll.value + hScroll.viewportSize
            val next = left.firstOrNull(::inTime) ?: if (left.isNotEmpty()) null else {
                val top = (vScroll?.value ?: 0) + (sight?.start ?: 0f)
                val bottom = (vScroll?.value ?: 0) + (sight?.endInclusive ?: (vScroll?.viewportSize ?: 0).toFloat())
                val near = crosses.filter(::inTime)
                near.firstOrNull { (high - it.pitch + 0.5f) * rowPx in top..bottom } ?: near.firstOrNull()
            }
            if (next != null && barSteps > 0) (next.start / TICK / barSteps).coerceIn(0, bars - 1) + 1
            else ((hScroll.value + hScroll.viewportSize / 2f) / (stepPx * barSteps)).toInt().coerceIn(0, bars - 1) + 1
        }
    }
    val where = com.pocketstudio.app.tuto.tutoRollWhere(trackName, bar, bars)
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .background((if (copy != null) Neon.Acid else Neon.Amber).copy(alpha = 0.12f))
            .then(if (copy == null) Modifier.clickable { com.pocketstudio.app.tuto.TutoHints.focusTouched = ++com.pocketstudio.app.tuto.TutoHints.focus } else Modifier)
            .padding(horizontal = 10.dp).testTag("tuto_notes_left"),
        contentAlignment = Alignment.CenterStart,
    ) {
        val stacked = LocalDensity.current.fontScale >= 1.3f
        // P-65, S-48-1: the line never moves under the finger, in any language and at any text size. The room of the count at
        // its tallest (two lines, an arrow, « Touche ici ») and that of « Motif posé ! » with its button, under the
        // widest bar of the loop (« 9/16 » may take one line less than « 10/16 »), are always kept, unseen.
        Column(Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {}) {
            Row(Modifier.then(if (stacked) Modifier.heightIn(min = 34.dp) else Modifier), verticalAlignment = Alignment.CenterVertically) {
                Text(com.pocketstudio.app.tuto.tutoMotifDone().take(1), style = MaterialTheme.typography.labelSmall, maxLines = 1, modifier = Modifier.weight(1f))
                if (stacked) TutoTouchHere(Modifier)
            }
            val tall = "↑↓←→ " + com.pocketstudio.app.tuto.tutoMotifDone()
            // « minLines » as on the count itself: two lines kept that way measure taller than two lines written.
            Text("$tall\n$tall", style = MaterialTheme.typography.labelLarge, minLines = 2, maxLines = 2)
        }
        val name = com.pocketstudio.app.tuto.tutoRollWhere(trackName, bars, bars).removeSuffix(com.pocketstudio.app.tuto.tutoRollWhere(null, bars, bars))
        val widest = name + com.pocketstudio.app.tuto.tutoRollWhere(null, bars, bars).replace(Regex("\\d"), "0")
        TutoMotifDone(widest, null, Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {})
        if (copy != null) TutoMotifDone(where, copy)
        else Row(verticalAlignment = Alignment.CenterVertically) {
            // Tour 9 (D06): at a large font « Touche ici » beside the line cut it to « ↑ Encor… », the count unread. There it
            // goes up beside the bar, and the count gets the whole width. Tour 9 T2: from 130 % on (it was « > 1.3 », and 130 %
            // went « Encore 4 notes en p… »), and the count takes a second line when the width is not enough.
            val go = (way != null || also != null) && left.isNotEmpty()
            Column(Modifier.weight(1f)) {
                Row(Modifier.then(if (stacked) Modifier.heightIn(min = 34.dp) else Modifier), verticalAlignment = Alignment.CenterVertically) {
                    Text(where, style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f).testTag("tuto_roll_where"))
                    if (stacked && go) TutoTouchHere(Modifier.testTag("tuto_notes_left_go"))
                }
                Text(
                    if (left.isEmpty() && strays > 0) com.pocketstudio.app.tuto.tutoNotesStray(strays)
                    else if (chords) com.pocketstudio.app.tuto.tutoChordsLeft(chordsLeft(left), way, also ?: further)
                    else com.pocketstudio.app.tuto.tutoNotesLeft(count, way, also ?: further),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (left.isEmpty() && strays == 0) Neon.Acid else Neon.Amber, maxLines = 2,
                    // Tour 11 (G2): at 130 % the count took one line, then two (« ↑ Encore 4… »), then one again: the grid moved
                    // under the finger as notes went in. Two lines kept from the start, the line never changes height.
                    minLines = if (stacked) 2 else 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("tuto_notes_left_text"),
                )
            }
            if (!stacked && go) TutoTouchHere(Modifier.testTag("tuto_notes_left_go"))
        }
    }
}

/**
 * Control seat Da-5 (tour 6): the line pointed away and the seat swiped ten times, never knowing a touch on the line brings
 * the note into view: said on the line while it points away.
 */
@Composable
private fun TutoTouchHere(modifier: Modifier) = Text(
    tr("Touche ici"), style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
    color = Neon.OnAccent, maxLines = 1, softWrap = false,
    modifier = Modifier.padding(start = 6.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).background(Neon.Amber)
        .padding(horizontal = 8.dp, vertical = 4.dp).then(modifier),
)

/**
 * P-65, S-48-1: the motif is in: where it is, « Motif posé ! », and the button under the name the step and the drum grid
 * give it. The bar takes up to three lines (« Baixo · compasso 10/16 »
 * lost its number on two), the words grow up to 130 % only, so the grid keeps its room. Without [copy], it is only
 * the room it takes at its tallest.
 */
@Composable
private fun TutoMotifDone(where: String, copy: (() -> Unit)?, modifier: Modifier = Modifier) {
    val size = LocalDensity.current
    androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides androidx.compose.ui.unit.Density(size.density, minOf(size.fontScale, 1.3f))) {
        Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(where, style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = if (copy != null) Modifier.testTag("tuto_roll_where") else Modifier)
                Text(com.pocketstudio.app.tuto.tutoMotifDone(), style = MaterialTheme.typography.labelLarge, color = Neon.Acid, maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = if (copy != null) Modifier.testTag("tuto_notes_left_text") else Modifier)
            }
            val room = Modifier.weight(1.4f, fill = false).padding(start = 6.dp)
            val inside = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp)
            val name: @Composable () -> Unit = {
                Text(tr("Copier sur les mesures suivantes"), style = MaterialTheme.typography.labelLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            // The room alone is no button, not even a greyed one: that would swallow the touch on « Touche ici ».
            if (copy == null) Box(room.heightIn(min = 48.dp).padding(inside), contentAlignment = Alignment.Center) { name() }
            else androidx.compose.material3.Button(
                onClick = copy, modifier = room.heightIn(min = 40.dp).testTag("tuto_roll_copy").then(com.pocketstudio.app.tuto.copyInSight()),
                contentPadding = inside,
            ) { name() }
        }
    }
}

/**
 * F112: the part of an upward drag or fling the roll cannot take is not handed to the page under it (whose top is the
 * roll's header). F47 (SONS-14): a drag down goes to the page first, through [page] (the page scrolled past the tools
 * comes back to them, as from the left margin), the grid taking what is left.
 */
private class KeepHeaderInSight(private val page: androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher) : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y > 0f && source == NestedScrollSource.UserInput) {
            val took = page.dispatchPostScroll(Offset.Zero, Offset(0f, available.y), source)
            Offset(0f, took.y.coerceIn(0f, available.y))
        } else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0f) Offset(0f, available.y) else Offset.Zero

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
        if (available.y < 0f) Velocity(0f, available.y) else Velocity.Zero
}

/** The lit note's beat [ms] into it: from 0 up to 1 and back down in [periodMs] each way (a triangle). */
internal fun rollPulseValue(ms: Float, periodMs: Int = 450): Float {
    val phase = (ms / periodMs).mod(2f)
    return if (phase <= 1f) phase else 2f - phase
}

/** Runs the lit note's beat into [out] until cancelled. */
internal suspend fun rollPulseLoop(out: androidx.compose.runtime.MutableFloatState, periodMs: Int = 450) {
    var start = Long.MIN_VALUE
    while (true) {
        com.pocketstudio.ui.withInfiniteMovingFrame { t ->
            if (start == Long.MIN_VALUE) start = t
            out.floatValue = rollPulseValue((t - start) / 1e6f, periodMs)
        }
    }
}

/** REV-253 (L25): the chords still to touch among the tutorial's [left] notes: one per start, whatever its notes. */
internal fun chordsLeft(left: List<Note>): Int = left.map { it.start }.distinct().size

/**
 * LOT-SESSION-SYNTH-6 (L25): a bass track opened in the roll goes to single notes once per track
 * ([singleFor] remembers it). Null: nothing to do; else the track now remembered and whether to
 * leave the chords.
 */
internal fun bassSingleNotes(bassTrack: Boolean, trackName: String?, singleFor: String?, tutoOn: Boolean): Pair<String?, Boolean>? =
    // During the tutorial the chords stay and the track is not marked: once it is over, the bass goes to single notes.
    if (bassTrack && !tutoOn && singleFor != trackName) trackName to true else null

/** Lot P01, SONS-58: a fold of the rows under way, framed once laid out; [lit] the note the touch went to, if any. */
private class Fold(val lit: Note?)

/** A scale's name in the user's language (Scale's labels are checked by ModelTextsTest). */
internal fun scaleName(sc: Scale): String = tr(sc.label)
