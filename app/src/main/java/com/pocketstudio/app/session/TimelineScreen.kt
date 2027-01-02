@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.session

import com.pocketstudio.app.rhythm.partIntentRefused
import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.ScaledDropdownMenu

import com.pocketstudio.app.learn.spot
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.pocketstudio.model.ClipPreview
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.PartIntents
import com.pocketstudio.model.PartSpan
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.channelOfKey
import com.pocketstudio.model.Remix
import com.pocketstudio.model.piecesOf
import com.pocketstudio.model.pieceAt
import com.pocketstudio.model.remixSecondsPerStep
import com.pocketstudio.model.remixStepAtTime
import com.pocketstudio.model.remixTimeAtStep
import com.pocketstudio.model.clipPreview
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.partAtStep
import com.pocketstudio.model.partBar
import com.pocketstudio.model.partBars
import com.pocketstudio.model.partSpans
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songLoopOf
import com.pocketstudio.model.songSections
import com.pocketstudio.model.splitBar
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.fadingHorizontalScroll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/** A song curve drawn under its track: lane [index] of the project's automation, [key] its track (null: the whole mix), [label] in words. */
class TimelineLane(val index: Int, val key: String?, val label: String)

/** What the timeline shows: the project, its rows and song curves, and where the song is. */
class TimelineUi(
    val project: Project,
    /** One row per track (see [timelineRows] in AppRoot): its key, name, colour, an audio track's spans. */
    val rows: List<TimelineRow>,
    /** Song curves with points (« Morceau » mode), each under its track or with the whole mix. */
    val lanes: List<TimelineLane> = emptyList(),
    val playing: Boolean = false,
    /** The part playing (-1: none). */
    val songIndex: Int = -1,
    /** The part that comes next (-1: none). */
    val upcoming: Int = -1,
    /** The song step playing (-1 outside the song): read only when drawn. */
    val songStep: () -> Int = { -1 },
    /** The parts looped over (« Boucle »), null: none. */
    val loop: IntRange? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
)

/** Every gesture of the timeline, to the ViewModel (each edit one undo step). */
class TimelineActions(
    val back: () -> Unit = {},
    /** ▶ the song (from the loop's first part when looping), ■ stops. */
    val togglePlay: () -> Unit = {},
    /** The song plays from part (index), or it comes next while playing. */
    val playPart: (Int) -> Unit = {},
    val togglePartTrack: (Int, String) -> Unit = { _, _ -> },
    /** In part (first), track (second) plays scene (third). */
    val setPartScene: (Int, String, Int) -> Unit = { _, _, _ -> },
    val duplicatePart: (Int) -> Unit = {},
    val removePart: (Int) -> Unit = {},
    /** Part (first) moved to place (second). */
    val movePart: (Int, Int) -> Unit = { _, _ -> },
    val setRepeats: (Int, Int) -> Unit = { _, _ -> },
    /** Part (first) cut in two, (second) bars from its start. */
    val splitPart: (Int, Int) -> Unit = { _, _ -> },
    /** A part playing scene (second) inserted at place (first). */
    val insertPart: (Int, Int) -> Unit = { _, _ -> },
    /** The editor of track (second) on its scene in part (first): Rythme, Acide, Notes, Audio. */
    val openEditor: (Int, String) -> Unit = { _, _ -> },
    /** M and S of a mixer channel. */
    val toggleMute: (Int) -> Unit = {},
    val toggleSolo: (Int) -> Unit = {},
    /** Step 5a: M and S of one of the song's stems (engine order). */
    val toggleStemMute: (Int) -> Unit = {},
    val toggleStemSolo: (Int) -> Unit = {},
    /** Step 5b: stem (first) edited on song step (second, a bar's start): cut, moved by bars (third), faded, taken away, reset. */
    val cutStem: (Int, Int) -> Unit = { _, _ -> },
    val moveStemPiece: (Int, Int, Int) -> Unit = { _, _, _ -> },
    /** Third: the fade at the piece's start (else its end). */
    val fadeStemPiece: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    val removeStemPiece: (Int, Int) -> Unit = { _, _ -> },
    val resetStem: (Int) -> Unit = {},
    val setLoop: (IntRange?) -> Unit = {},
    /** Song curve (lane index) in Mixeur › Automation. */
    val openLane: (Int) -> Unit = {},
    val undo: () -> Unit = {},
    val redo: () -> Unit = {},
    /** The part sheet's intentions (Variation, Fill, Break…) on part (index): one undo step each. */
    val partIntent: (Int, PartIntent) -> Unit = { _, _ -> },
    /** Phase 36: a touch on a track's name, « Changer le son » of that track (key); null: the name is not a button. */
    val trackSound: ((String) -> Unit)? = null,
    /** Phase 36: « Ce qui joue » in scene (index), from the part sheet a long press on a flag opens. */
    val whatPlays: (Int) -> Unit = {},
    /**
     * Lot SESSION-SYNTH (P-g10): brick (first, a scene) named (second, its stored label: a section key or a typed name),
     * from a part's sheet, as on the Session screen; null: the sheet has no « Renommer ».
     */
    val renameScene: ((Int, String) -> Unit)? = null,
)

/**
 * F38-B, DIALOG-39: « Toutes les N » of part [i] opens an editor of its part (every part playing it changes with it):
 * the track [key] touched, else the first track it plays, else the drums.
 */
internal fun editAllOf(ui: TimelineUi, i: Int, actions: TimelineActions, key: String? = null) {
    val part = ui.project.song.getOrNull(i) ?: return
    val track = key?.takeIf { it != SongPart.REMIX } ?: ui.rows.firstOrNull { it.key != SongPart.REMIX && part.plays(it.key) }?.key ?: SongPart.DRUMS
    actions.openEditor(i, track)
}

/** V2-147: a block of the grid was slid: where a part is moved is said over the grid. */
internal val LocalTimelineSlid = androidx.compose.runtime.staticCompositionLocalOf<() -> Unit> { {} }

/** V2-422: the way the app's language reads: the time runs from left to right, the sheets over it do not. */
private val LocalTimelineDirection = androidx.compose.runtime.staticCompositionLocalOf { androidx.compose.ui.unit.LayoutDirection.Ltr }

/** What opens over the grid (a sheet, a menu, a question), read the way the app's language reads. */
@Composable
private fun InReadingDirection(content: @Composable () -> Unit) =
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides LocalTimelineDirection.current, content = content)

/** A short word over the grid, said for a while (V2-421, V2-439). */
internal val LocalTimelineSay = androidx.compose.runtime.staticCompositionLocalOf<(String) -> Unit> { {} }

/** V2-201: the part asked for by a touch on the bars while the song plays. */
internal val LocalTimelineAsked = androidx.compose.runtime.staticCompositionLocalOf<(Int) -> Unit> { {} }

/** V2-147: sliding a block of a long song scrolls it, as it should: where to move a part is said the first time only. */
internal var timelineScrollSaid = false

/** How long the line about the timeline's two gestures stays. */
private const val GESTURE_SAID_MS = 8_000L

/** F38-B, TL-DUP: part (index) is being duplicated on the timeline: its copy is said over the grid. */
internal val LocalTimelineCopied = androidx.compose.runtime.staticCompositionLocalOf<(Int) -> Unit> { {} }

/** The timeline part sheet's other actions on part [i] of [p]; [rename] opens the naming of its brick (null: none). */
internal fun timelinePartMore(p: Project, i: Int, actions: TimelineActions, rename: (() -> Unit)?, copied: (Int) -> Unit = {}, insertAfter: (() -> Unit)? = null, moves: Boolean = true, moved: (Int) -> Unit = {}): PartMoreActions {
    val full = p.song.size >= SongPart.MAX_PARTS
    // V1-054: past its whole neighbour, as from the Morceau list; [moved] is where the part went (the sheet follows it).
    fun move(up: Boolean): (() -> Unit)? = if (!moves) null else songMoves(p.song, p.allScenes.map { it.label }, i, whole = false, up = up)
        ?.let { m -> { m.moves.forEach { (from, to) -> actions.movePart(from, to) }; moved(m.at) } }
    return PartMoreActions(
        whatPlays = { p.song.getOrNull(i)?.let { actions.whatPlays(it.scene) } },
        moveUp = move(up = true),
        moveDown = move(up = false),
        duplicate = if (!full) ({ copied(i); actions.duplicatePart(i) }) else null,
        // F41-B (SEA-50): the same sheet as the Morceau list's: insert after, and a greyed action says why.
        insertAfter = if (!full) insertAfter else null,
        remove = { actions.removePart(i) },
        rename = if (actions.renameScene != null) rename else null,
        greyedWhy = if (full) tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS) else null,
    )
}

private val BAND_H = 30.dp
private val BARS_H = 24.dp
private val RULER_H = BAND_H + BARS_H
internal val ROW_MIN = 56.dp
/** The floating zoom, lying along the grid's bottom, with its margins. */
private val ZOOM_ROOM = 74.dp

/** The width the floating zoom takes, its margins included. */
private val ZOOM_WIDTH = 180.dp
internal val ROW_MAX = 132.dp
internal val ROW_TALL_MIN = 96.dp
internal val ROW_TALL_MAX = 200.dp
/** « Pistes hautes » on an unfolded phone, where the usual rows already reach [ROW_TALL_MAX] (L-M1). */
internal val ROW_ROOMY_TALL_MAX = 320.dp
internal val LANE_H = 60.dp
private val MIN_BAR = 6.dp
private val MIN_FIT_BAR = 1.dp
private val MAX_BAR = 220.dp

/** The playhead past this share of the screen turns the page (as FL Studio and Ableton follow). */
internal const val FOLLOW_EDGE = 0.85f

/** After a page turn the playhead sits this far into the screen. */
internal const val FOLLOW_LEAD = 0.08f

/** Clip geometry, shared by the clips and the glow drawn over the one playing. */
private val CLIP_PAD_V = 3.dp
private val CLIP_GAP = 1.dp
private val CLIP_RADIUS = 5.dp

/** A line of the grid: a track's row, or one of its song curves under it. */
internal class TimelineLine(val row: TimelineRow?, val lane: TimelineLane?) {
    fun height(rowHeight: Dp): Dp = if (row != null) rowHeight else LANE_H
}

/** The rows, each followed by its curves when [lanes] are shown; the whole mix's curves last. */
internal fun timelineLines(rows: List<TimelineRow>, lanes: List<TimelineLane>, showLanes: Boolean): List<TimelineLine> {
    val out = ArrayList<TimelineLine>()
    rows.forEach { r ->
        out += TimelineLine(r, null)
        if (showLanes) lanes.filter { it.key == r.key }.forEach { out += TimelineLine(null, it) }
    }
    if (showLanes) lanes.filter { l -> l.key == null || rows.none { it.key == l.key } }.forEach { out += TimelineLine(null, it) }
    return out
}

/** How many curves are open above the third track's end (under the first two, V2-153). */
private fun curvesInFirstTracks(lines: List<TimelineLine>): Int {
    val third = lines.indices.filter { lines[it].row != null }.getOrNull(2) ?: lines.size
    return lines.take(third).count { it.lane != null }
}

/**
 * The opening zoom (dp a bar): the whole song on the screen when it fits at a readable size (14 dp), else 20 dp a bar.
 * F04 (SEA-52): on an unfolded phone ([roomy]) the readable size drops to [MIN_BAR], so the room gained shows more
 * of the song instead of the same 20 dp bars.
 */
internal fun timelineStartBar(gridWidth: Dp, bars: Int, roomy: Boolean): Dp {
    val fit = (gridWidth - 16.dp) / bars.coerceAtLeast(1)
    val readable = if (roomy) MIN_BAR else 14.dp
    return if (fit >= readable) fit.coerceAtMost(48.dp) else 20.dp
}

/**
 * A track row's height: the rows share the [available] height left by the [lanes] curves, so a
 * short song fills the screen, never thinner than [ROW_MIN] (they scroll then) nor taller than
 * [ROW_MAX]. [tall]: « Pistes hautes », for a closer look at the clips.
 */
internal fun timelineRowHeight(available: Dp, rows: Int, lanes: Int, tall: Boolean, roomy: Boolean = false): Dp {
    if (rows <= 0) return ROW_MIN
    val fit = (available - LANE_H * lanes) / rows
    // F04 (SEA-52): an unfolded phone ([roomy]) lets the rows grow up to the tall bound, no empty band under them.
    val normal = fit.coerceIn(ROW_MIN, if (roomy) ROW_TALL_MAX else ROW_MAX)
    return if (tall) (normal * 1.6f).coerceIn(ROW_TALL_MIN, if (roomy) ROW_ROOMY_TALL_MAX else ROW_TALL_MAX) else normal
}

/**
 * Following the playhead, page by page: where the grid should scroll to when the playhead at
 * [headX] (pixels from the song's start) has passed [FOLLOW_EDGE] of the [viewport] or is before
 * its left edge (the song started again, a loop went back); null while it is well in view. The
 * new page puts the playhead [FOLLOW_LEAD] into the screen.
 */
internal fun followScroll(headX: Float, scrollX: Float, viewport: Float, maxScroll: Float): Float? {
    if (viewport <= 0f || !headX.isFinite()) return null
    if (headX >= scrollX && headX <= scrollX + viewport * FOLLOW_EDGE) return null
    val to = (headX - viewport * FOLLOW_LEAD).coerceIn(0f, maxScroll.coerceAtLeast(0f))
    // At the song's end the page cannot turn further: nothing to do.
    return to.takeIf { abs(it - scrollX) >= 1f }
}

/** Hue (degrees), saturation and lightness of [c], 0..1. */
private fun hsl(c: Color): FloatArray {
    val max = maxOf(c.red, c.green, c.blue)
    val min = minOf(c.red, c.green, c.blue)
    val l = (max + min) / 2f
    val d = max - min
    if (d < 1e-4f) return floatArrayOf(0f, 0f, l)
    val s = d / (1f - abs(2f * l - 1f)).coerceAtLeast(1e-4f)
    val h = when (max) {
        c.red -> 60f * (((c.green - c.blue) / d) % 6f)
        c.green -> 60f * ((c.blue - c.red) / d + 2f)
        else -> 60f * ((c.red - c.green) / d + 4f)
    }
    return floatArrayOf((h + 360f) % 360f, s, l)
}

/** How far apart two colours look: hue degrees for colours, lightness for greys (0: the same). */
internal fun colorDistance(a: Color, b: Color): Float {
    val x = hsl(a)
    val y = hsl(b)
    val light = abs(x[2] - y[2]) * 180f
    if (x[1] < 0.15f || y[1] < 0.15f) return light + abs(x[1] - y[1]) * 180f
    val dh = abs(x[0] - y[0]).let { minOf(it, 360f - it) }
    return dh + light * 0.5f
}

/** Spare colours for the timeline, taken in this order when a track's colour is too close to another's. */
private val SPARE_COLORS = listOf(
    Color(0xFFF06292), Color(0xFF4DB6AC), Color(0xFFFFB74D), Color(0xFF9575CD), Color(0xFFAED581),
    Color(0xFF4DD0E1), Color(0xFFE57373), Color(0xFFFFF176), Color(0xFF90A4AE), Color(0xFFBCAAA4),
)

/** Under this distance two tracks would read as one on the timeline. */
internal const val COLOR_CLASH = 24f

/**
 * The tracks' colours on the timeline, each kept unless it looks like an earlier track's (two
 * greens, Basse acide and a green instrument): then the first spare colour far from all the
 * others (or the farthest one). The tracks keep their own colours everywhere else.
 */
internal fun timelineColors(colors: List<Color>): List<Color> {
    val out = ArrayList<Color>(colors.size)
    colors.forEachIndexed { i, c ->
        if (out.none { colorDistance(it, c) < COLOR_CLASH }) {
            out += c
            return@forEachIndexed
        }
        // The colours to keep away from: the ones given so far and the ones still to come.
        val taken = out + colors.drop(i + 1)
        fun gap(s: Color) = taken.minOfOrNull { colorDistance(it, s) } ?: 360f
        out += SPARE_COLORS.firstOrNull { gap(it) >= 30f } ?: SPARE_COLORS.maxBy(::gap)
    }
    return out
}

/** The parts' flags on the ruler: a colour per scene (A, B, C…). */
private val SCENE_COLORS = listOf(
    Color(0xFFFFB86B), Color(0xFF7FB2FF), Color(0xFFFF7A90), Color(0xFF7EE0B5),
    Color(0xFFC59BFF), Color(0xFFFFE07A), Color(0xFF6FD3E8), Color(0xFFFF9FD6),
)

/** F38-B, SEA-31: also the parts' mark in the editors' part choice ([com.pocketstudio.app.ui.PartHeader]). */
internal fun sceneColor(scene: Int): Color = SCENE_COLORS[Math.floorMod(scene, SCENE_COLORS.size)]

/** Zoom (pixels per bar) and horizontal scroll of the timeline, shared by its ruler and its grid. */
@Stable
internal class TimelineView(barPx: Float, scrollX: Float = 0f) {
    var barPx by mutableFloatStateOf(barPx)
    var scrollX by mutableFloatStateOf(scrollX)
    /** The grid's visible width in pixels. */
    var viewport by mutableFloatStateOf(0f)
    /** The song's length in bars (plus room after its end). */
    var bars by mutableIntStateOf(1)
    /** Steps in a bar now (the time signature can change while the screen is open). */
    var stepsPerBar by mutableIntStateOf(16)
    /** Two fingers on the grid: the follow waits. */
    var pinching = false

    fun maxScroll(): Float = (bars * barPx + barPx * 2 - viewport).coerceAtLeast(0f)

    fun scrollTo(x: Float) {
        scrollX = x.coerceIn(0f, maxScroll())
    }

    /** Zoom by [factor] keeping the point at [anchor] (pixels from the grid's left) where it is. */
    fun zoomAround(anchor: Float, factor: Float, min: Float, max: Float) {
        if (!factor.isFinite() || factor <= 0f) return
        val bar = (scrollX + anchor) / barPx
        barPx = (barPx * factor).coerceIn(min, max)
        scrollTo(bar * barPx - anchor)
    }

    companion object {
        val Saver = listSaver<TimelineView, Float>(save = { listOf(it.barPx, it.scrollX) }, restore = { TimelineView(it[0], it[1]) })
    }
}

/**
 * V1-111: how the timeline was last left (its zoom, its place), for the next time it opens; one for a project, in the
 * song's page and full screen alike. A timeline nobody zoomed nor moved opens as ever, the whole song in view.
 */
@Stable
internal class TimelineKeep(private var left: List<Float>? = null) {
    private var opened: List<Float>? = null
    private var view: TimelineView? = null

    /** What is on the screen now, or was when it closed; null: left as it opened. */
    private fun now(): List<Float>? = view?.let { v -> listOf(v.barPx, v.scrollX).takeIf { left != null || it != opened } } ?: left

    /** [fresh], just made with its opening zoom, is put back as the last one was left. */
    fun bringBack(fresh: TimelineView, min: Float, max: Float) {
        left = now()
        view = null
        opened = listOf(fresh.barPx, fresh.scrollX)
        val (bar, x) = left ?: return
        fresh.barPx = bar.coerceIn(min, max)
        fresh.scrollTo(x)
    }

    fun follow(shown: TimelineView) {
        view = shown
    }

    companion object {
        val Saver = listSaver<TimelineKeep, Float>(save = { it.now().orEmpty() }, restore = { TimelineKeep(it) })
    }
}

/** Where the timeline keeps how it was left; null (a screen alone): it opens afresh. */
internal val LocalTimelineKeep = androidx.compose.runtime.staticCompositionLocalOf<TimelineKeep?> { null }

/**
 * The one owner of the timeline's scroll. A finger drag, a fling, the zoom, « Tout voir » and the
 * follow all go through [state]'s mutex: only one moves the grid at a time, a finger always wins
 * over the follow (which then stops), and a new zoom replaces the one still running.
 */
@Stable
internal class TimelineScroller(private val view: TimelineView, private val scope: CoroutineScope) {
    /** Tells a finger drag (the follow stops) from the screen's own moves. */
    val interactions = MutableInteractionSource()

    val state = ScrollableState { delta ->
        val before = view.scrollX
        view.scrollTo(before - delta)
        before - view.scrollX
    }

    /** Where the zoom running now goes, so a second press zooms on from there (NaN: none). */
    private var zoomGoal = Float.NaN

    /** Zoom by [factor] (animated), keeping the point at [anchor] where it is. */
    fun zoomBy(factor: Float, min: Float, max: Float, anchor: () -> Float) {
        val goal = ((if (zoomGoal.isNaN()) view.barPx else zoomGoal) * factor).coerceIn(min, max)
        zoomGoal = goal
        scope.launch {
            try {
                state.scroll(MutatePriority.UserInput) {
                    var last = view.barPx
                    animate(view.barPx, goal, animationSpec = tween(200)) { v, _ ->
                        view.zoomAround(anchor(), v / last, min, max)
                        last = view.barPx
                    }
                }
            } finally {
                if (zoomGoal == goal) zoomGoal = Float.NaN
            }
        }
    }

    /** The whole song on the screen (animated). */
    fun fit(target: Float) {
        zoomGoal = Float.NaN
        scope.launch {
            state.scroll(MutatePriority.UserInput) {
                val from = view.barPx
                val fromX = view.scrollX
                animate(0f, 1f, animationSpec = tween(250)) { f, _ ->
                    view.barPx = from + (target - from) * f
                    view.scrollTo(fromX * (1f - f))
                }
            }
        }
    }

    /** A gesture the screen does not animate (a pinch) takes over: whatever moves the grid stops. */
    fun stop() {
        scope.launch { state.stopScroll(MutatePriority.UserInput) }
    }

    /** The follow's page turn: gives way to any finger or zoom. */
    suspend fun glideTo(x: Float) {
        state.scroll(MutatePriority.Default) {
            animate(view.scrollX, x, animationSpec = tween(260, easing = FastOutSlowInEasing)) { v, _ -> scrollBy(view.scrollX - v) }
        }
    }
}

/** Where a touch on the grid landed: part [part], on a track ([key]) or a curve ([lane]), [bar] bars into the part. */
/** For TalkBack, every clip of the grid: turn it on or off, open it (the touches the grid takes). */
internal fun timelineActions(rows: List<TimelineRow>, p: Project, actions: TimelineActions): List<androidx.compose.ui.semantics.CustomAccessibilityAction> {
    val numbers = soleNumbers(p)
    return rows.flatMap { r ->
        p.song.indices.flatMap { part ->
            val n = numbers[part]
            val toggle = if (n != null) tr("%1\$s, partie %2\$d : allumer ou éteindre", r.name, n) else tr("%1\$s, %2\$s : allumer ou éteindre", r.name, partSaid(p, part))
            val open = if (n != null) tr("%1\$s, partie %2\$d : ouvrir", r.name, n) else tr("%1\$s, %2\$s : ouvrir", r.name, partSaid(p, part))
            listOf(
                androidx.compose.ui.semantics.CustomAccessibilityAction(toggle) { actions.togglePartTrack(part, r.key); true },
                androidx.compose.ui.semantics.CustomAccessibilityAction(open) { actions.openEditor(part, r.key); true },
            )
        }
    }
}

/**
 * S-n7-3: the number each part's sheet says, or null where it says none or where another part of the song bears the same
 * (an unnamed part laid twice): [partSaid] then tells them apart.
 */
private fun soleNumbers(p: Project): List<Int?> {
    val all = p.song.indices.map { partNumber(it, p.song, p::sceneLabel) }
    return all.map { n -> n.takeIf { all.count { it == n } == 1 } }
}

internal data class TimelineHit(val part: Int, val key: String?, val lane: Int?, val bar: Int)

/**
 * The part and line under ([x], [y]) on the grid, [x] from its visible left edge, [y] from its
 * top; null past the song's end or below the last line. Pure: the screen's touches and its tests.
 */
internal fun timelineHit(
    x: Float, y: Float, scrollX: Float, stepPx: Float, stepsPerBar: Int,
    spans: List<PartSpan>, lines: List<TimelineLine>, lineTops: FloatArray, lineHeights: FloatArray,
): TimelineHit? {
    if (stepPx <= 0f) return null
    val step = ((scrollX + x) / stepPx).toInt()
    val span = spans.firstOrNull { step >= it.start && step < it.end } ?: return null
    val i = lines.indices.firstOrNull { y >= lineTops[it] && y < lineTops[it] + lineHeights[it] } ?: return null
    val line = lines[i]
    return TimelineHit(span.index, line.row?.key, line.lane?.index, (step - span.start) / stepsPerBar.coerceAtLeast(1))
}

/** A clip's long press: its actions, shown where the finger is ([x], [y] on the grid). */
private data class ClipMenu(val part: Int, val key: String?, val lane: Int?, val bar: Int, val x: Float, val y: Float)

/** The editor a track opens in, in words. */
private fun editorName(key: String): String = when {
    key == SongPart.DRUMS -> tr("Ouvrir dans Rythme")
    key == SongPart.ACID -> tr("Ouvrir dans Acide")
    key.startsWith("audio:") -> tr("Ouvrir dans Pistes audio")
    key == SongPart.REMIX -> tr("Ouvrir %s", tr("Remix"))
    else -> tr("Ouvrir dans Notes")
}

/**
 * « Ligne du temps »: the whole song, every track, on one screen. A ruler of bars with the song's
 * parts as coloured flags; one row per track (its colour, name, M and S, a fixed column) with a
 * clip per part, drawn with what it plays; the song curves under their track. The rows share the
 * screen's height. Scroll sideways, pinch or ± to zoom; the playhead moves as the song plays
 * (drawn, never recomposed) and the screen follows it page by page until a finger scrolls.
 *
 * Gestures: a touch on a clip switches the track off or on in that part, a long press opens its
 * actions (open in its editor, choose its scene, repeats, cut, copy, remove). On the ruler: a
 * touch plays from that part; on the parts' flags a long press then a slide moves a part; on the
 * bars a long press then a slide loops over parts (the engine moves on at part boundaries).
 */
@Composable
fun TimelineScreen(
    ui: TimelineUi, actions: TimelineActions, barDp: Dp? = null,
    /** Under the timeline's bar: the position strip (tempo, « mes. x/y »), given by the app. */
    under: (@Composable () -> Unit)? = null,
    /**
     * Phase 36: inside the Structure space, under the app's own top bar and play strip: no bar of
     * its own (▶, undo and the position are the app's), only its tools, [lead] first (the
     * « Ligne du temps / Parties » switch), and [expand] to see it on the whole screen.
     */
    embedded: Boolean = false,
    lead: (@Composable () -> Unit)? = null,
    expand: (() -> Unit)? = null,
) {
    val p = ui.project
    val simple = com.pocketstudio.app.settings.observedSettings().simpleMode
    var immersive by rememberSaveable { mutableStateOf(false) }
    com.pocketstudio.app.live.HideSystemBars(immersive)
    var showLanes by rememberSaveable { mutableStateOf(true) }
    var tallRows by rememberSaveable { mutableStateOf(false) }
    var help by remember { mutableStateOf(false) }
    val follow = rememberSaveable { mutableStateOf(true) }
    // F38-B, TL-DUP: what a « Dupliquer » made, said over the grid (as on the Morceau tab), until the song changes again.
    var copySaid by remember { mutableStateOf<Pair<Int, String>?>(null) }
    val songNow by androidx.compose.runtime.rememberUpdatedState(p)
    val copied: (Int) -> Unit = remember { { i -> songNow.song.getOrNull(i)?.let { copySaid = (songNow.song.size + 1) to copySaidText(songNow.sceneTitle(it.scene)) } } }
    LaunchedEffect(p.song.size) { if (copySaid?.first != p.song.size) copySaid = null }
    // A copy the app refused never grows the song: drop its message so a later add cannot show it.
    LaunchedEffect(copySaid) { if (copySaid != null && copySaid?.first != songNow.song.size) { kotlinx.coroutines.delay(1500); if (copySaid?.first != songNow.song.size) copySaid = null } }
    // V2-031, V2-147: how the bars to loop are chosen and how a part is moved, said over the grid for a while.
    var gestureSaid by remember { mutableStateOf(0) }
    LaunchedEffect(gestureSaid) { if (gestureSaid > 0) { kotlinx.coroutines.delay(GESTURE_SAID_MS); gestureSaid = 0 } }
    // V2-201, V2-420: the part asked for while the song plays, named until it starts, as in the plain view.
    var asked by remember { mutableStateOf(-1) }
    LaunchedEffect(ui.playing, ui.upcoming) { if (!ui.playing || ui.upcoming != asked) asked = -1 }
    // Looped alone, it is still the one that comes next once it plays: its start drops the word all the same.
    LaunchedEffect(ui.songIndex) { if (ui.songIndex == asked) asked = -1 }
    // The part playing asked again may be all the song: the word then goes by itself.
    LaunchedEffect(asked) { if (asked >= 0 && asked == ui.songIndex) { kotlinx.coroutines.delay(GESTURE_SAID_MS); asked = -1 } }
    // The word said after a touch, with its turn: the same word said again stays as long as a new one.
    var said by remember { mutableStateOf<Pair<Int, String>?>(null) }
    LaunchedEffect(said) { if (said != null) { kotlinx.coroutines.delay(GESTURE_SAID_MS); said = null } }
    val say: (String) -> Unit = remember { { w -> gestureSaid = 0; said = ((said?.first ?: 0) + 1) to w } }
    val ask: (Int) -> Unit = remember { { i -> gestureSaid = 0; said = null; asked = i } }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalTimelineCopied provides copied, LocalTimelineSlid provides { gestureSaid++ }, LocalTimelineAsked provides ask, LocalTimelineSay provides say,
        LocalTimelineDirection provides androidx.compose.ui.platform.LocalLayoutDirection.current,
    ) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Neon.Background).testTag("timeline_screen")) {
        val density = LocalDensity.current
        val landscape = maxWidth > maxHeight && maxWidth >= 600.dp
        val headerW = if (maxWidth >= 600.dp) 188.dp else 116.dp
        // L-M1: an unfolded phone, told once for the opening zoom and the rows, so both grow together.
        // S-morceau-1: from 532 dp high, as its rows always were.
        val roomy = maxWidth >= 600.dp && maxHeight >= 532.dp
        val gridWidth = maxWidth - headerW
        val bars = p.songBars.coerceAtLeast(1)
        // F41-B (SEA-51): a long song still fits on a phone (« Voir tout le morceau », the zoom out): under 6 dp a bar
        // when it must, never under 1 dp.
        val minPx = with(density) { minOf(MIN_BAR, (gridWidth / (bars + 1)).coerceAtLeast(MIN_FIT_BAR)).toPx() }
        val maxPx = with(density) { MAX_BAR.toPx() }
        val keep = if (barDp == null) LocalTimelineKeep.current else null
        val viewportPx = with(density) { gridWidth.toPx() }
        val view = rememberSaveable(saver = TimelineView.Saver) {
            // The whole song on the screen when it fits at a readable size, else 20 dp a bar.
            val start = with(density) { (barDp ?: timelineStartBar(gridWidth, bars, roomy)).toPx() }
            TimelineView(start).also { v ->
                v.bars = bars
                v.viewport = viewportPx
                keep?.bringBack(v, minPx, maxPx)
            }
        }
        view.bars = bars
        view.viewport = viewportPx
        if (keep != null) androidx.compose.runtime.SideEffect { keep.follow(view) }
        view.stepsPerBar = p.stepsPerBar.coerceAtLeast(1)
        val scope = rememberCoroutineScope()
        val scroller = remember(view) { TimelineScroller(view, scope) }
        val latestStep by rememberUpdatedState(ui.songStep)
        // A finger drag (never the screen's own moves) stops the follow.
        LaunchedEffect(scroller) {
            scroller.interactions.interactions.collect { if (it is DragInteraction.Start) follow.value = false }
        }
        // ▶ always brings the playhead back into view.
        LaunchedEffect(ui.playing) { if (ui.playing) follow.value = true }
        LaunchedEffect(follow.value, ui.playing, scroller) {
            if (!follow.value || !ui.playing) return@LaunchedEffect
            // A fling left over stops: from now on the playhead leads.
            scroller.state.stopScroll(MutatePriority.UserInput)
            var job: Job? = null
            var goal = Float.NaN
            snapshotFlow {
                val s = latestStep()
                if (s < 0) Float.NaN else followScroll(s * view.barPx / view.stepsPerBar, view.scrollX, view.viewport, view.maxScroll()) ?: Float.NaN
            }.collect { to ->
                if (to.isNaN() || view.pinching) return@collect
                // Already going there: let the glide finish.
                if (job?.isActive == true && abs(to - goal) < view.viewport * 0.25f) return@collect
                job?.cancel()
                goal = to
                job = launch { scroller.glideTo(to) }
            }
        }
        // Zoom around the playhead when it is on the screen, else around the middle.
        val zoomAnchor = {
            val s = latestStep()
            val x = s * view.barPx / view.stepsPerBar - view.scrollX
            if (s >= 0 && x in 0f..view.viewport) x else view.viewport / 2f
        }
        // V2-153: upright, the zoom lies along the grid's bottom; a grid cut short (the Guide open) has no line to
        // spare for it, so it goes on the tool line.
        val floatingRoom = com.pocketstudio.app.remix.LocalFloatingRoom.current
        var underH by remember { mutableStateOf(0.dp) }
        val chrome = if (embedded) 52.dp else 108.dp + (if (immersive) 0.dp else underH)
        val firstTracksMin = remember(ui.rows, ui.lanes, showLanes, tallRows) {
            (if (tallRows) ROW_TALL_MIN else ROW_MIN) * 3 + LANE_H * curvesInFirstTracks(timelineLines(ui.rows, ui.lanes, showLanes))
        }
        val zoomOnLine = !landscape && maxHeight < chrome + RULER_H + firstTracksMin + ZOOM_ROOM + floatingRoom
        val zoomFloats = !landscape && !zoomOnLine
        val setLoop: (IntRange?) -> Unit = { gestureSaid = if (it != null) gestureSaid + 1 else 0; actions.setLoop(it) }
        val zoom: @Composable () -> Unit = { ZoomIcons(view, scroller, p.songBars, minPx, maxPx, zoomAnchor) }
        val tools: @Composable (Modifier, Boolean) -> Unit = { m, withHelp ->
            TimelineTools(
                ui, view, follow.value, setFollow = { follow.value = it }, showLanes, setLanes = { showLanes = it },
                tallRows, setTall = { tallRows = it }, openHelp = if (withHelp) ({ help = true }) else null, setLoop = setLoop, modifier = m,
                zoom = if (zoomOnLine) zoom else null,
            )
        }
        Column(Modifier.fillMaxSize()) {
            if (embedded) {
                // One line: the switch, the tools (Suivre, Boucle, courbes, hauteur), the zoom when wide, ⛶.
                Row(
                    Modifier.fillMaxWidth().background(lerp(Neon.Surface, Color.Black, 0.18f)).padding(start = 4.dp).testTag("timeline_tools_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    lead?.invoke()
                    tools(Modifier.weight(1f), !landscape)
                    if (landscape) {
                        zoom()
                        HelpIcon { help = true }
                    }
                    if (expand != null) ToolIcon(Icons.Filled.Fullscreen, tr("Plein écran"), "timeline_expand", onClick = expand)
                }
            } else if (landscape) {
                // Wide: one bar, the zoom with the tools.
                TimelineTopBar(ui, actions, immersive, toggleFull = { immersive = !immersive }) {
                    tools(Modifier.weight(1f), false)
                    zoom()
                    HelpIcon { help = true }
                }
            } else {
                TimelineTopBar(ui, actions, immersive, toggleFull = { immersive = !immersive }, middle = null)
                tools(Modifier.fillMaxWidth().background(lerp(Neon.Surface, Color.Black, 0.18f)), true)
            }
            // Full screen is for the clips: the strip gives way there.
            if (under != null && !immersive && !embedded) {
                val density = LocalDensity.current
                Column(Modifier.onSizeChanged { underH = with(density) { it.height.toDp() } }) { under() }
            }
            copySaid?.takeIf { it.first == p.song.size }?.let { (_, text) ->
                Text(
                    text, style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).testTag("tl_copy_said"),
                )
            }
            if (gestureSaid > 0 && p.song.isNotEmpty()) Text(
                tr("Appui long puis glisser : sur un drapeau, déplacer la partie ; sur les mesures, boucler."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).testTag("tl_gesture_said"),
            )
            if (p.song.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        // V1-246: Simple mode has no « Structure » tab: the one it names is « Mon morceau ».
                        if (simple) tr("Le morceau est vide : ajoute des parties dans « Mon morceau ».")
                        else tr("Le morceau est vide : ajoute des parties (Structure › Parties) pour les voir ici, piste par piste."),
                        color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.back, colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary), modifier = Modifier.testTag("timeline_empty_back")) { Text(if (embedded) tr("Voir les parties") else tr("Revenir au morceau")) }
                }
                return@Column
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                TimelineBody(ui, actions, view, scroller, showLanes, tallRows, headerW, minPx, maxPx, roomy, if (zoomFloats) ZOOM_ROOM + floatingRoom else 0.dp, Modifier.fillMaxSize())
                if (zoomFloats) {
                    // Narrow: the zoom floats over the grid's corner, always in reach (on its right in
                    // Arabic too: the grid stays left to right, its track names on the left), lying down over
                    // one line (upright it hid three tracks, V2-153).
                    Row(
                        // X3: above « Mes bouts » when the song shows it in this corner.
                        Modifier.align(androidx.compose.ui.AbsoluteAlignment.BottomRight)
                            .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 12.dp + floatingRoom)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Neon.Surface.copy(alpha = 0.92f)).padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) { zoom() }
                }
                // Beside the floating zoom, or over the bars far from the speakers: the word moves nothing under the
                // finger that made it come.
                val next = if (ui.playing && asked in p.song.indices && ui.upcoming == asked) tr("Ensuite : %s", p.sceneTitle(p.song[asked].scene)) else null
                (said?.second ?: next)?.let { word ->
                    Box(
                        Modifier.align(androidx.compose.ui.AbsoluteAlignment.run { if (zoomFloats) BottomLeft else BottomRight })
                            .absolutePadding(left = 12.dp, right = if (zoomFloats) ZOOM_WIDTH else 12.dp, bottom = 12.dp + floatingRoom)
                            .heightIn(min = 48.dp).clip(RoundedCornerShape(24.dp))
                            .background(Neon.Surface.copy(alpha = 0.92f)).padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            word, style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag(if (said != null) "tl_said" else "tl_next_said"),
                        )
                    }
                }
            }
        }
    }
    }
    if (help) TimelineHelp(close = { help = false })
}

/** ← Morceau, ▶/■, the clock (time and bar), [middle] (the tools, side by side when wide), ↶ ↷, ⛶. */
@Composable
private fun TimelineTopBar(
    ui: TimelineUi, actions: TimelineActions, immersive: Boolean, toggleFull: () -> Unit,
    middle: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).background(Neon.Surface).padding(horizontal = 4.dp).testTag("timeline_top_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        IconButton(onClick = actions.back, modifier = Modifier.testTag("timeline_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Revenir au morceau"))
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(onClick = actions.togglePlay).testTag("timeline_play")
                .semantics { contentDescription = if (ui.playing) tr("Arrêter") else tr("Jouer le morceau") },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(if (ui.playing) Neon.Magenta else Neon.Cyan), contentAlignment = Alignment.Center) {
                Icon(if (ui.playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.OnAccent)
            }
        }
        if (middle != null) {
            TimelineClock(ui, Modifier.padding(start = 4.dp).width(90.dp))
            middle()
        } else {
            TimelineClock(ui, Modifier.padding(start = 6.dp).weight(1f))
        }
        IconButton(onClick = actions.undo, enabled = ui.canUndo, modifier = Modifier.testTag("timeline_undo")) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = tr("Annuler (défaire)"))
        }
        IconButton(onClick = actions.redo, enabled = ui.canRedo, modifier = Modifier.testTag("timeline_redo")) {
            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = tr("Rétablir"))
        }
        IconButton(onClick = toggleFull, modifier = Modifier.testTag("timeline_fullscreen")) {
            Icon(
                if (immersive) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                contentDescription = if (immersive) tr("Quitter le plein écran") else tr("Plein écran"),
                tint = if (immersive) Neon.Cyan else Neon.TextPrimary,
            )
        }
    }
}

/** "1:05" from seconds. */
private fun clockText(seconds: Int) = "%d:%02d".format(seconds / 60, seconds % 60)

/** The time gone and the song's length, the bar and beat: the words change once a beat at most. */
@Composable
private fun TimelineClock(ui: TimelineUi, modifier: Modifier) {
    val p = ui.project
    val beatSeconds = 60.0 / p.tempoBpm
    val totalSteps = p.partSpans.lastOrNull()?.end ?: 0
    // V2-272: rounded as on the song's clock and the home, so one song has one length everywhere.
    val total = com.pocketstudio.model.SongLength.seconds(totalSteps.coerceAtLeast(1).toLong(), p.tempoBpm)
    val songStep by rememberUpdatedState(ui.songStep)
    // V1-228: a part looping past the song's end is heard at its place again: the time never passes the length.
    val beat by remember(totalSteps) { derivedStateOf { stepInSong(songStep(), totalSteps).let { if (it < 0) -1 else it / 4 } } }
    val beatsPerBar = p.beatsPerBar.coerceAtLeast(1)
    Column(modifier.testTag("timeline_clock"), verticalArrangement = Arrangement.Center) {
        Text(
            (if (beat >= 0) clockText((beat * beatSeconds).toInt()) else "0:00") + " / " + clockText(total),
            style = MonoStyle, fontSize = 16.sp, color = if (beat >= 0) Neon.TextPrimary else Neon.TextSecondary, maxLines = 1,
        )
        com.pocketstudio.ui.FitText(
            if (beat >= 0) tr("mes. %1\$d.%2\$d", beat / beatsPerBar + 1, beat % beatsPerBar + 1) + " / " + p.songBars
            else trCount(p.songBars, "1 mesure", "%d mesures"),
            style = MonoStyle, color = if (beat >= 0) Neon.Magenta else Neon.TextSecondary,
        )
    }
}

/** Suivre, Boucle, then the view's buttons: the curves, the tracks' height, help. */
@Composable
private fun TimelineTools(
    ui: TimelineUi, view: TimelineView, follow: Boolean, setFollow: (Boolean) -> Unit,
    showLanes: Boolean, setLanes: (Boolean) -> Unit, tall: Boolean, setTall: (Boolean) -> Unit, openHelp: (() -> Unit)?,
    setLoop: (IntRange?) -> Unit, modifier: Modifier, zoom: (@Composable () -> Unit)? = null,
) {
    val p = ui.project
    val loop = ui.loop
    val followLabel = tr("Suivre")
    val loopLabel = when {
        loop == null -> tr("Boucle")
        loop.first == loop.last -> tr("Boucle %d", loop.first + 1)
        else -> tr("Boucle %1\$d–%2\$d", loop.first + 1, loop.last + 1)
    }
    // V2-397: aloud, what it loops, by the names the parts' sheets say.
    val loopSpoken = when {
        loop == null -> tr("Boucler une partie du morceau")
        loop.first == loop.last -> tr("Boucle sur %s", partSaid(p, loop.first))
        else -> tr("Boucle de %1\$s à %2\$s", partSaid(p, loop.first), partSaid(p, loop.last))
    }
    // ECRANS-RESTES E2: when the line with its words would run under the fade (« Boucl› »), the two switches show
    // their icon alone (the word stays their spoken name): no word is ever half hidden by the fade.
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    BoxWithConstraints(modifier) {
        val words = with(density) {
            // The loop's longest form counts, so a touch on « Boucle » never flips the line to icons under the finger.
            val longestLoop = tr("Boucle %1\$d–%2\$d", p.song.size.coerceAtLeast(1), p.song.size.coerceAtLeast(1))
            listOf(followLabel, longestLoop).sumOf { measurer.measure(it, style, maxLines = 1).size.width.toDp().value.toDouble() + 44.0 }
        }
        val count = 1 + (if (ui.lanes.isNotEmpty()) 1 else 0) + (if (openHelp != null) 1 else 0) + (if (zoom != null) 3 else 0)
        val icons = 48.0 * count
        val gaps = 4.0 * (count + 1)
        val compact = words + icons + gaps + 8.0 > maxWidth.value
        Row(
            Modifier.fillMaxWidth().height(52.dp).fadingHorizontalScroll().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ToolPill(followLabel, follow, "timeline_follow", Icons.Filled.KeyboardDoubleArrowRight, compact) { setFollow(!follow) }
            ToolPill(loopLabel, loop != null, "timeline_loop", Icons.Filled.Repeat, compact, spoken = loopSpoken) {
                if (loop != null) {
                    setLoop(null)
                } else {
                    // The part playing, or the first one on the screen.
                    val part = ui.songIndex.takeIf { it >= 0 }
                        ?: p.partAtStep((view.scrollX / (view.barPx / view.stepsPerBar)).toInt()).takeIf { it >= 0 } ?: 0
                    setLoop(songLoopOf(part, part, p.song.size))
                }
            }
            zoom?.invoke()
            if (ui.lanes.isNotEmpty()) {
                ToolIcon(
                    Icons.AutoMirrored.Filled.ShowChart, if (showLanes) tr("Cacher les courbes") else tr("Montrer les courbes"), "timeline_lanes", on = showLanes,
                ) { setLanes(!showLanes) }
            }
            ToolIcon(
                if (tall) Icons.Filled.UnfoldLess else Icons.Filled.UnfoldMore,
                if (tall) tr("Pistes moins hautes") else tr("Pistes plus hautes"), "timeline_height", on = tall,
            ) { setTall(!tall) }
            if (openHelp != null) HelpIcon(openHelp)
        }
    }
}

/** Zoom + − and « Tout voir ». */
@Composable
private fun ZoomIcons(view: TimelineView, scroller: TimelineScroller, songBars: Int, minPx: Float, maxPx: Float, zoomAnchor: () -> Float) {
    ToolIcon(Icons.Filled.ZoomIn, tr("Zoomer"), "timeline_zoom_in") { scroller.zoomBy(1.6f, minPx, maxPx, zoomAnchor) }
    ToolIcon(Icons.Filled.ZoomOut, tr("Dézoomer"), "timeline_zoom_out") { scroller.zoomBy(1f / 1.6f, minPx, maxPx, zoomAnchor) }
    // Lit while the whole song is already on the screen (P-g9: a touch then changes nothing, and says so).
    ToolIcon(Icons.Filled.ZoomOutMap, tr("Voir tout le morceau"), "timeline_fit", on = songOnScreen(view, songBars)) {
        scroller.fit((view.viewport / (songBars.coerceAtLeast(1) + 1)).coerceIn(minPx, maxPx))
    }
}

@Composable
private fun HelpIcon(open: () -> Unit) = ToolIcon(Icons.AutoMirrored.Filled.HelpOutline, tr("Aide de la ligne du temps"), "timeline_help", onClick = open)

/** A switch of the tool line: an icon and a word, lit in the accent when on; [spoken] is its name aloud when the word is too short. */
@Composable
private fun ToolPill(label: String, on: Boolean, tag: String, icon: ImageVector, iconOnly: Boolean = false, spoken: String? = null, toggle: () -> Unit) {
    Row(
        Modifier.heightIn(min = 40.dp).then(if (iconOnly) Modifier.widthIn(min = 44.dp) else Modifier).clip(RoundedCornerShape(20.dp))
            .background(if (on) Neon.Cyan.copy(alpha = 0.22f) else Neon.SurfaceHigh.copy(alpha = 0.55f))
            .clickable(onClick = toggle).semantics { selected = on; if (spoken != null || iconOnly) contentDescription = spoken ?: label }
            .padding(start = if (iconOnly) 0.dp else 8.dp, end = if (iconOnly) 0.dp else 12.dp).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (iconOnly) Arrangement.Center else Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (on) Neon.Cyan else Neon.TextSecondary, modifier = Modifier.size(if (iconOnly) 22.dp else 18.dp))
        if (!iconOnly) Text(label, style = MaterialTheme.typography.labelLarge, color = Neon.TextPrimary, maxLines = 1)
    }
}

/**
 * A part's flag names, longest first: « A · Refrain ×4 », « A · Refrain », « Refrain », « A » (F41-B, SEA-51: the
 * flag draws the first that fits, so a zoomed-out song still reads its parts).
 */
internal fun flagTitleChoices(title: String): List<String> {
    val base = title.substringBefore(" ×").substringBefore(" ≈").trim()
    val letter = base.substringBefore(" · ", base)
    val label = base.substringAfter(" · ", "")
    return listOf(title, base, label, letter).filter { it.isNotEmpty() }.distinct()
}

/** The whole song is on the screen: no scroll, and its bars fit in the grid's width. */
internal fun songOnScreen(view: TimelineView, songBars: Int): Boolean =
    view.viewport > 0f && view.scrollX < 1f && songBars.coerceAtLeast(1) * view.barPx <= view.viewport + 1f

/** A button of the tool line: an icon alone, 48 dp, lit (and said selected) when [on]; null: never lit. */
@Composable
private fun ToolIcon(icon: ImageVector, description: String, tag: String, on: Boolean? = null, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.testTag(tag).then(if (on != null) Modifier.semantics { selected = on } else Modifier)) {
        Icon(icon, contentDescription = description, tint = if (on == true) Neon.Cyan else Neon.TextPrimary)
    }
}

/** The gestures, in a few short lines (the « ? » of the tool line). */
@Composable
private fun TimelineHelp(close: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = close,
        title = { Text(tr("Ligne du temps")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState()).testTag("timeline_help_text")) {
                listOf(
                    tr("Toucher une case : couper ou remettre la piste dans cette partie."),
                    tr("Deux touches sur une case : l'ouvrir dans son éditeur, sur cette partie."),
                    tr("Toucher le nom d'une piste : changer son son (le kit pour la batterie)."),
                    tr("Toucher un drapeau de partie : sa feuille s'ouvre (Fill, Break, Montée…)."),
                    tr("Appui long sur une case : l'ouvrir, changer de partie, répéter, couper, dupliquer."),
                    tr("Toucher la règle : jouer depuis le début de cette partie."),
                    tr("Appui long puis glisser : sur un drapeau, déplacer la partie ; sur les mesures, boucler."),
                    tr("Deux doigts : zoomer. Un doigt qui fait défiler arrête « Suivre », Lecture le remet."),
                ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text(tr("Compris"), color = Neon.TextPrimary) } },
    )
}

/** The colours the timeline draws with, read once from the theme. */
private class TimelinePalette(
    val grid: Color, val rowA: Color, val rowB: Color, val lane: Color, val ruler: Color, val band: Color,
    val barLine: Color, val beatLine: Color, val partLine: Color, val separator: Color,
    val playing: Color, val next: Color, val loop: Color, val text: Color, val textDim: Color, val head: Color, val mix: Color,
    val header: Color, val ink: Color,
)

@Composable
private fun timelinePalette(): TimelinePalette {
    val bg = Neon.Background
    return TimelinePalette(
        grid = lerp(bg, Color.Black, 0.30f),
        rowA = lerp(bg, Color.Black, 0.20f),
        rowB = lerp(bg, Color.Black, 0.27f),
        lane = lerp(bg, Color.Black, 0.40f),
        ruler = lerp(Neon.Surface, Color.Black, 0.28f),
        band = lerp(Neon.Surface, Color.Black, 0.40f),
        barLine = Color.White.copy(alpha = 0.09f),
        beatLine = Color.White.copy(alpha = 0.035f),
        partLine = Color.White.copy(alpha = 0.20f),
        separator = Color.Black.copy(alpha = 0.35f),
        playing = Neon.Magenta,
        next = Neon.Amber,
        loop = Neon.Amber,
        text = Neon.TextPrimary,
        textDim = Neon.TextSecondary,
        head = Color.White,
        mix = Neon.Cyan,
        header = lerp(Neon.Surface, Color.Black, 0.12f),
        ink = Color(0xFF16181C),
    )
}

/**
 * The ruler and the rows. The header column stays put and opaque on the left; the ruler and the
 * grid scroll sideways together and each clips its drawing to its own bounds.
 */
@Composable
private fun TimelineBody(
    ui: TimelineUi, actions: TimelineActions, view: TimelineView, scroller: TimelineScroller, showLanes: Boolean, tall: Boolean,
    headerW: Dp, minPx: Float, maxPx: Float, roomy: Boolean, zoomRoom: Dp, modifier: Modifier,
) = com.pocketstudio.ui.LeftToRight {
    val p = ui.project
    val spans = remember(p) { p.partSpans }
    // Step 5a: the song's folder folds its four stems away.
    var songFolded by rememberSaveable { mutableStateOf(false) }
    val rows = remember(ui.rows, songFolded) { if (songFolded) ui.rows.filter { Remix.stemOfKey(it.key) == null } else ui.rows }
    val lines = remember(rows, ui.lanes, showLanes) { timelineLines(rows, ui.lanes, showLanes) }
    // The song and its stems keep their own colours (told apart already), the other tracks are kept apart from them.
    val trackColors = remember(ui.rows) {
        val own = ui.rows.filter { it.key == SongPart.REMIX || Remix.stemOfKey(it.key) != null }
        val rest = ui.rows - own.toSet()
        rest.map { it.key }.zip(timelineColors(rest.map { it.color })).toMap() + own.associate { it.key to it.color }
    }
    val colors = timelinePalette()
    val density = LocalDensity.current
    BoxWithConstraints(modifier) {
        val tracks = lines.count { it.row != null }
        val available = maxHeight - RULER_H - 2.dp
        // V2-153: the first three tracks stop above the floating zoom, they do not stretch under it.
        val clear = (available - zoomRoom - LANE_H * curvesInFirstTracks(lines)) / tracks.coerceIn(1, 3)
        val rowH = timelineRowHeight(available, tracks, lines.count { it.lane != null }, tall, roomy)
            .let { if (zoomRoom > 0.dp) it.coerceAtMost(maxOf(clear, if (tall) ROW_TALL_MIN else ROW_MIN)) else it }
        val lineHeights = remember(lines, rowH, density) { FloatArray(lines.size) { with(density) { lines[it].height(rowH).toPx() } } }
        val lineTops = remember(lineHeights) { FloatArray(lineHeights.size).also { t -> for (i in 1 until t.size) t[i] = t[i - 1] + lineHeights[i - 1] } }
        val totalHeight = lines.fold(0.dp) { a, l -> a + l.height(rowH) }
        val pinch = Modifier.pointerInput(view) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                try {
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.count { it.pressed } >= 2) {
                            if (!view.pinching) {
                                // Two fingers take the grid: the follow and any glide or fling stop.
                                view.pinching = true
                                scroller.stop()
                            }
                            val zoom = event.calculateZoom()
                            if (zoom != 1f) {
                                view.zoomAround(event.calculateCentroid(useCurrent = true).x, zoom, minPx, maxPx)
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                } finally {
                    view.pinching = false
                }
            }
        }
        val scrolls = Modifier.scrollable(scroller.state, Orientation.Horizontal, interactionSource = scroller.interactions)
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(RULER_H)) {
                RulerCorner(headerW, colors)
                TimelineRuler(ui, actions, view, spans, colors, Modifier.weight(1f).fillMaxHeight().clipToBounds().then(scrolls), pinch)
            }
            // V2-173: the zoom's place is kept outside what scrolls, so its buttons never lie over a track.
            Row(Modifier.fillMaxWidth().weight(1f).padding(bottom = zoomRoom).verticalScroll(rememberScrollState())) {
                Column(Modifier.width(headerW).zIndex(1f).background(colors.header)) {
                    lines.forEach { line ->
                        when {
                            line.row != null -> TrackHeader(
                                p, line.row, trackColors[line.row.key] ?: line.row.color, rowH, headerW >= 150.dp, colors, actions,
                                folded = songFolded, fold = { songFolded = !songFolded },
                            )
                            line.lane != null -> LaneHeader(line.lane, trackColors[line.lane.key] ?: Neon.Cyan, colors, actions)
                        }
                    }
                }
                TimelineGrid(
                    ui, actions, view, spans, lines, lineTops, lineHeights, trackColors, colors,
                    Modifier.weight(1f).height(totalHeight).clipToBounds().then(scrolls), pinch,
                )
            }
        }
    }
}

/** The ruler's corner, over the track names: what its two lines are. */
@Composable
private fun RulerCorner(width: Dp, colors: TimelinePalette) {
    Column(
        Modifier.width(width).fillMaxHeight().background(colors.header).drawBehind {
            drawLine(colors.separator, Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f), 1.dp.toPx())
        }.padding(start = 12.dp),
    ) {
        Box(Modifier.height(BAND_H), contentAlignment = Alignment.CenterStart) {
            RulerLabel(tr("Parties"), BAND_H)
        }
        Box(Modifier.height(BARS_H), contentAlignment = Alignment.CenterStart) {
            RulerLabel(tr("Mesures"), BARS_H)
        }
    }
}

/**
 * REV-248 (L35): the ruler's bands keep their height (the canvas draws the parts and the bars in them), so a large
 * font, or a script with taller lines (Arabic, Chinese), shrinks the corner's label just enough to stay in its band.
 */
@Composable
private fun RulerLabel(text: String, band: Dp) {
    val style = MaterialTheme.typography.labelSmall
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val bandPx = with(LocalDensity.current) { band.toPx() }
    val tall = remember(text, style, measurer) { measurer.measure(text, style, maxLines = 1).size.height.toFloat() }
    // A hair under the band: the line's height is not exactly linear in the font's size.
    val room = (bandPx / tall.coerceAtLeast(1f)) * 0.97f
    val fitted = if (room >= 1f) style else style.copy(
        fontSize = style.fontSize * room,
        lineHeight = if (style.lineHeight.isSp) style.lineHeight * room else style.lineHeight,
    )
    Text(text, style = fitted, color = Neon.TextSecondary, maxLines = 1)
}

/** V1-047, V1-157: a line under a menu's words, read as well when the item is greyed. */
@Composable
private fun MenuNote(text: String, tag: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.widthIn(max = 220.dp).padding(bottom = 6.dp).testTag(tag))
}

/** V1-157: why [part] can't be cut, and what to do ([full]: the song has all its parts); null: nothing to say. */
private fun whyNoCut(part: SongPart, full: Boolean): String? = when {
    full -> tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
    part.bars != null -> tr("Elle ne dure qu'une mesure : rallonge-la d'abord.").takeIf { part.bars == 1 }
    part.repeats < 2 -> tr("Elle joue une seule fois. Ajoute une fois, puis coupe.")
    else -> null
}

/** A track's header: its colour, its name, M and S (its mixer channel); on one line when [wide] and low. */
@Composable
private fun TrackHeader(
    p: Project, row: TimelineRow, color: Color, height: Dp, wide: Boolean, colors: TimelinePalette, actions: TimelineActions,
    folded: Boolean = false, fold: () -> Unit = {},
) {
    val folder = row.key == SongPart.REMIX
    val stem = Remix.stemOfKey(row.key)
    // The song's folder: its group strip's M and S.
    val ch = channelOfKey(row.key) ?: Remix.STRIP.takeIf { folder }
    val channel = ch?.let { p.mixer.channels.getOrNull(it) }
    val name = if (folder) row.name else DefaultNames.shown(row.name)
    val compact = height < 72.dp && wide
    // V1-182: a low line of a narrow header: its M and S keep a height that reads, its name takes what is left.
    val low = height < 72.dp && !wide
    Row(
        Modifier.fillMaxWidth().height(height)
            .background(lerp(colors.header, color, 0.07f))
            .drawBehind { drawLine(colors.separator, Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f), 1.dp.toPx()) }
            .testTag("timeline_header_${row.key}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A stem sits in its song's folder: a step in.
        if (stem != null) Spacer(Modifier.width(10.dp))
        Box(Modifier.padding(start = 5.dp, top = 6.dp, bottom = 6.dp).width(4.dp).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(color))
        val sound = actions.trackSound.takeIf { !folder && stem == null }
        val title: @Composable (Modifier) -> Unit = if (folder) ({ m ->
            // « ▾ Boys · chanson · 4 pistes »: a touch folds its four lines away or back.
            androidx.compose.foundation.layout.Column(
                m.clip(RoundedCornerShape(6.dp))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = if (folded) tr("Déplier %s", name) else tr("Replier %s", name), onClick = fold)
                    .heightIn(min = 32.dp).wrapContentHeight(Alignment.CenterVertically)
                    .testTag("timeline_fold_${row.key}"),
            ) {
                Text(
                    (if (folded) "▸ " else "▾ ") + name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, color = color,
                )
                if (!low) Text(tr("chanson · 4 pistes"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }) else ({ m ->
            Text(
                name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis, color = Neon.TextPrimary,
                // Phase 36: the track's name opens « Changer le son » (the kit for the drums).
                modifier = if (sound == null) m else m.clip(RoundedCornerShape(6.dp))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Changer le son de %s", name)) { sound(row.key) }
                    .heightIn(min = 32.dp).wrapContentHeight(Alignment.CenterVertically)
                    .spot("timeline_name_${row.key}", if (row.key == com.pocketstudio.model.SongPart.DRUMS) tr("Changer le son") else null)
                    .testTag("timeline_name_${row.key}"),
            )
        })
        // V2-439: this loudspeaker cuts the track in the whole song, a clip's touch in its part only.
        val say = LocalTimelineSay.current
        val buttons: @Composable () -> Unit = {
            val stemMix = stem?.let { p.remix.stems.getOrNull(it) }
            if (stem != null && stemMix != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuteSolo(true, stemMix.mute, Neon.Red, name, "timeline_mute_${row.key}", low) { say(if (stemMix.mute) tr("%s : piste remise dans tout le morceau.", name) else tr("%s : piste coupée dans tout le morceau.", name)); actions.toggleStemMute(stem) }
                    MuteSolo(false, stemMix.solo, Neon.Cyan, name, "timeline_solo_${row.key}", low) { actions.toggleStemSolo(stem) }
                }
            } else if (ch != null && channel != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuteSolo(true, channel.mute, Neon.Red, name, "timeline_mute_${row.key}", low) { say(if (channel.mute) tr("%s : piste remise dans tout le morceau.", name) else tr("%s : piste coupée dans tout le morceau.", name)); actions.toggleMute(ch) }
                    MuteSolo(false, channel.solo, Neon.Cyan, name, "timeline_solo_${row.key}", low) { actions.toggleSolo(ch) }
                }
            }
        }
        if (compact) {
            Row(Modifier.weight(1f).padding(start = 8.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                title(Modifier.weight(1f).padding(end = 4.dp))
                buttons()
            }
        } else {
            Column(Modifier.weight(1f).padding(start = 8.dp, end = 4.dp), verticalArrangement = Arrangement.spacedBy(if (height < 72.dp) 2.dp else 6.dp)) {
                title(if (low) Modifier.weight(1f, fill = false) else Modifier)
                buttons()
            }
        }
    }
}

@Composable
private fun MuteSolo(mute: Boolean, on: Boolean, color: Color, name: String, tag: String, low: Boolean, toggle: () -> Unit) {
    // Audit final (20 M5, 22): Compose widens the touch to 48 dp around it; n° 21: icons, never M / S.
    val size = androidx.compose.ui.unit.DpSize(40.dp, if (low) 28.dp else 32.dp)
    if (mute) com.pocketstudio.app.ui.MuteToggle(on, name, tag, color = color, size = size, caption = false, toggle = toggle)
    else com.pocketstudio.app.ui.SoloToggle(on, name, tag, color = color, size = size, caption = false, toggle = toggle)
}

/** A song curve's header: what it moves; a touch opens it in the Mixeur. */
@Composable
private fun LaneHeader(lane: TimelineLane, color: Color, colors: TimelinePalette, actions: TimelineActions) {
    Row(
        Modifier.fillMaxWidth().height(LANE_H).background(lerp(colors.header, Color.Black, 0.22f))
            .drawBehind { drawLine(colors.separator, Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f), 1.dp.toPx()) }
            .clickable(onClickLabel = tr("Modifier la courbe dans Mix")) { actions.openLane(lane.index) }
            .padding(start = 14.dp, end = 4.dp).testTag("timeline_lane_${lane.index}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        // One line, read whole: a long curve name (« 303 Coupure » at 130 %) gets smaller, down to 7 sp, before it is cut.
        com.pocketstudio.ui.FitText(lane.label, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary, min = 7.sp)
    }
}

/** Measured texts kept between frames (the same few labels are drawn again and again). */
private class LabelCache(private val measure: (String) -> TextLayoutResult) {
    private val cache = HashMap<String, TextLayoutResult>()
    fun get(text: String): TextLayoutResult = cache.getOrPut(text) { if (cache.size > 400) cache.clear(); measure(text) }
}

/** Bars between two numbers on the ruler so they never crowd: 1, 2, 4, 8… */
internal fun numberEvery(barPx: Float, minGap: Float): Int {
    var n = 1
    while (n * barPx < minGap && n < 256) n *= 2
    return n
}

/**
 * The ruler: the song's parts as flags in their scene's colour (the one playing bright with a
 * green line, the next one outlined, the loop in amber) over the bar numbers, and the playhead's head.
 */
@Composable
private fun TimelineRuler(
    ui: TimelineUi, actions: TimelineActions, view: TimelineView, spans: List<PartSpan>, colors: TimelinePalette,
    modifier: Modifier, pinch: Modifier,
) {
    val asked = LocalTimelineAsked.current
    val say = LocalTimelineSay.current
    val p = ui.project
    val measurer = rememberTextMeasurer()
    val flagStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp)
    val numberStyle = MonoStyle.copy(fontSize = 11.sp)
    val flagLabels = remember(measurer, flagStyle) { LabelCache { measurer.measure(it, flagStyle, maxLines = 1) } }
    val numbers = remember(measurer, numberStyle) { LabelCache { measurer.measure(it, numberStyle, maxLines = 1) } }
    val haptic = LocalHapticFeedback.current
    val latestUi by rememberUpdatedState(ui)
    val latestActions by rememberUpdatedState(actions)
    // A slide after a long press: moving part [dragFrom] (on the flags) or looping from [loopFrom] (on the bars).
    var dragFrom by remember { mutableIntStateOf(-1) }
    var loopFrom by remember { mutableIntStateOf(-1) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragStartX by remember { mutableFloatStateOf(0f) }
    // Phase 36: a long press on a part's flag, released without sliding, opens its sheet.
    var sheetFor by remember { mutableStateOf<Int?>(null) }
    var renaming by remember { mutableStateOf<Int?>(null) }
    var insertingAfter by remember { mutableStateOf<Int?>(null) }
    val slop = with(LocalDensity.current) { 12.dp.toPx() }
    val bandPx = with(LocalDensity.current) { BAND_H.toPx() }
    fun partAt(x: Float): Int {
        val stepPx = view.barPx / view.stepsPerBar
        val step = ((view.scrollX + x) / stepPx).toInt()
        val sp = latestUi.project.partSpans
        return when {
            sp.isEmpty() -> -1
            step >= sp.last().end -> sp.last().index
            else -> latestUi.project.partAtStep(step.coerceAtLeast(0))
        }
    }
    Canvas(
        modifier
            // One detector for the three gestures, so they never race: a touch on a flag opens its
            // part's sheet, on the bars plays from the part there; a long press then a slide moves a part (on the flags) or loops over parts (on
            // the bars); a long press let go where it was opens the part's sheet (on the flags).
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val long = awaitLongPressOrCancellation(down.id)
                    if (long == null) {
                        val up = currentEvent.changes.firstOrNull { it.id == down.id }
                        if (up != null && up.changedToUp() && !up.isConsumed) {
                            // A touch on a part's flag selects it (its sheet opens, nothing plays: P-g8); on the
                            // bars, it plays from the part there (the song moves on at part boundaries).
                            val stepPx = view.barPx / view.stepsPerBar
                            val i = latestUi.project.partAtStep(((view.scrollX + down.position.x) / stepPx).toInt())
                            if (i >= 0 && down.position.y < bandPx) sheetFor = i
                            else if (i >= 0) {
                                // V2-421: the song starts at the part's first bar (decided on 2026-10-23); a touch further in it says so.
                                val bar = ((view.scrollX + down.position.x) / view.barPx).toInt()
                                if (latestUi.playing) asked(i) else if (bar > latestUi.project.partBar(i)) say(tr("La lecture part du début de la partie."))
                                latestActions.playPart(i)
                            }
                        }
                        return@awaitEachGesture
                    }
                    val at = long.position
                    val i = partAt(at.x)
                    if (i < 0) return@awaitEachGesture
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    dragX = at.x
                    dragStartX = at.x
                    if (at.y < bandPx) dragFrom = i else loopFrom = i
                    val ended = drag(long.id) { change ->
                        dragX += change.positionChange().x
                        change.consume()
                    }
                    if (ended) {
                        val to = partAt(dragX)
                        if (dragFrom >= 0 && abs(dragX - dragStartX) < slop) sheetFor = dragFrom
                        else if (dragFrom >= 0 && to >= 0 && to != dragFrom) latestActions.movePart(dragFrom, dropPlace(latestUi.project, dragFrom, to))
                        if (loopFrom >= 0 && to >= 0) latestActions.setLoop(songLoopOf(loopFrom, to, latestUi.project.song.size))
                    }
                    dragFrom = -1
                    loopFrom = -1
                }
            }
            .then(pinch)
            .spot("timeline_ruler", tr("Jouer · appui long : Fill"))
            .testTag("timeline_ruler")
            .semantics {
                contentDescription = tr("Règle des mesures : touche pour jouer depuis le début d'une partie")
                customActions = soleNumbers(p).mapIndexed { i, n ->
                    androidx.compose.ui.semantics.CustomAccessibilityAction(if (n != null) tr("Jouer depuis la partie %d", n) else tr("Jouer depuis %s", partSaid(p, i))) { if (latestUi.playing) asked(i); latestActions.playPart(i); true }
                }
            },
    ) {
        val stepPx = view.barPx / view.stepsPerBar
        val x0 = view.scrollX
        val w = size.width
        val h = size.height
        val bandH = bandPx
        drawRect(colors.ruler)
        drawRect(colors.band, size = Size(w, bandH))
        // The bars: a number every few bars (as many as fit), a tick each bar, small ones on the beats.
        val beats = p.beatsPerBar.coerceAtLeast(1)
        val beatPx = view.barPx / beats
        val every = numberEvery(view.barPx, 34.dp.toPx())
        val first = (x0 / view.barPx).toInt().coerceAtLeast(0)
        val last = minOf(((x0 + w) / view.barPx).toInt() + 1, view.bars)
        for (b in first..last) {
            val x = b * view.barPx - x0
            val numbered = b % every == 0
            if (beatPx >= 8.dp.toPx() && b < view.bars) {
                for (k in 1 until beats) drawLine(colors.barLine, Offset(x + k * beatPx, h - 4.dp.toPx()), Offset(x + k * beatPx, h), 1f)
            }
            if (numbered) {
                drawLine(colors.textDim.copy(alpha = 0.55f), Offset(x, bandH), Offset(x, h), 1.dp.toPx())
                if (b < view.bars) drawText(numbers.get("${b + 1}"), color = colors.textDim, topLeft = Offset(x + 4.dp.toPx(), bandH + (BARS_H.toPx() - 14.sp.toPx()) / 2f))
            } else {
                drawLine(colors.textDim.copy(alpha = 0.30f), Offset(x, h - 7.dp.toPx()), Offset(x, h), 1.dp.toPx())
            }
        }
        // The loop (or the loop being chosen): amber over the bars, brackets at its ends.
        val chosen = if (loopFrom >= 0) songLoopOf(loopFrom, partAt(dragX), p.song.size) else ui.loop
        if (chosen != null && chosen.last < spans.size) {
            val l = spans[chosen.first].start * stepPx - x0
            val r = spans[chosen.last].end * stepPx - x0
            drawRect(colors.loop.copy(alpha = 0.16f), Offset(l, bandH), Size(r - l, h - bandH))
            drawRect(colors.loop, Offset(l, h - 3.dp.toPx()), Size(r - l, 3.dp.toPx()))
            drawRect(colors.loop, Offset(l, bandH), Size(2.dp.toPx(), h - bandH))
            drawRect(colors.loop, Offset(r - 2.dp.toPx(), bandH), Size(2.dp.toPx(), h - bandH))
        }
        // The parts: a pole at each start, a flag with its name (kept in view while the part is), a line under its length.
        val flagTop = 4.dp.toPx()
        val flagH = bandH - 10.dp.toPx()
        val r4 = CornerRadius(4.dp.toPx())
        spans.forEach { sp ->
            val left = sp.start * stepPx - x0
            val right = sp.end * stepPx - x0
            if (right < 0f || left > w) return@forEach
            val i = sp.index
            val part = p.song[i]
            val playing = i == ui.songIndex
            val base = sceneColor(part.scene)
            val c = when {
                i == dragFrom -> base.copy(alpha = 0.35f)
                playing -> base
                else -> lerp(base, colors.band, 0.25f)
            }
            // Its length, under the flag.
            drawRect(if (playing) colors.playing else c.copy(alpha = 0.55f), Offset(left, bandH - 3.dp.toPx()), Size(right - left, 3.dp.toPx()))
            // The pole down through the bars.
            drawLine(c.copy(alpha = 0.85f), Offset(left + 0.75.dp.toPx(), flagTop), Offset(left + 0.75.dp.toPx(), h), 1.5.dp.toPx())
            val title = p.sceneTitle(part.scene) + (if (part.bars == null && part.repeats > 1) " ×${part.repeats}" else "") + (if (part.mixed) " ≈" else "")
            val room = right - left - 3.dp.toPx()
            // F41-B (SEA-51): zoomed out, the flag says the longest of its names that fits (« Refrain », then « A »).
            val pad = 14.dp.toPx()
            val choices = flagTitleChoices(title)
            val layout = choices.firstNotNullOfOrNull { t -> flagLabels.get(t).takeIf { it.size.width + pad <= room } } ?: flagLabels.get(choices.last())
            val flagW = minOf(layout.size.width + 14.dp.toPx(), room)
            if (flagW >= 10.dp.toPx()) {
                // Sticky: while the part is on the screen its flag stays at the left edge.
                val fx = maxOf(left, 0f).coerceAtMost(right - flagW - 2.dp.toPx()).coerceAtLeast(left)
                drawRoundRect(c, Offset(fx, flagTop), Size(flagW, flagH), r4)
                if (i == ui.upcoming) drawRoundRect(colors.next, Offset(fx, flagTop), Size(flagW, flagH), r4, style = Stroke(2.dp.toPx()))
                clipRect(left = fx, top = flagTop, right = fx + flagW - 3.dp.toPx(), bottom = flagTop + flagH) {
                    drawText(layout, color = colors.ink, topLeft = Offset(fx + 7.dp.toPx(), flagTop + (flagH - layout.size.height) / 2f))
                }
            }
        }
        // Where a part being moved goes.
        if (dragFrom >= 0) {
            val over = partAt(dragX)
            if (over >= 0 && over != dragFrom) {
                val to = dropPlace(p, dragFrom, over)
                val x = (if (to > dragFrom) spans[to].end else spans[to].start) * stepPx - x0
                drawRect(colors.next, Offset(x - 1.5.dp.toPx(), 0f), Size(3.dp.toPx(), h))
            }
        }
        drawLine(colors.separator, Offset(0f, h - 0.5f), Offset(w, h - 0.5f), 1.dp.toPx())
        // The playhead's head: a bright marker on the bars, pointing down at the grid.
        val s = ui.songStep()
        if (s >= 0) {
            val x = s * stepPx - x0
            val hw = 6.dp.toPx()
            val top = bandH + 2.dp.toPx()
            val tip = h
            val head = Path().apply {
                moveTo(x - hw, top)
                lineTo(x + hw, top)
                lineTo(x + hw, tip - 8.dp.toPx())
                lineTo(x, tip)
                lineTo(x - hw, tip - 8.dp.toPx())
                close()
            }
            drawPath(head, Color.Black.copy(alpha = 0.45f), style = Stroke(2.dp.toPx()))
            drawPath(head, colors.head)
        }
    }
    InReadingDirection {
        sheetFor?.let { i ->
            val sheet = partSheetUi(p, i)
            if (sheet == null) {
                LaunchedEffect(Unit) { sheetFor = null }
            } else {
                PartSheet(
                    sheet, onIntent = { val after = it.sheetIndexAfter(p, i); actions.partIntent(i, it); val next = if (partIntentRefused == null) after else i; sheetFor = if (it == PartIntent.EditAll) null else next; if (it == PartIntent.EditAll) editAllOf(ui, i, actions) }, close = { sheetFor = null },
                    more = timelinePartMore(
                        p, i, actions, rename = { renaming = p.song.getOrNull(i)?.scene }, copied = LocalTimelineCopied.current,
                        insertAfter = { sheetFor = null; insertingAfter = i }, moved = { sheetFor = it },
                    ),
                    project = p,
                )
            }
        }
        insertingAfter?.let { i ->
            TimelineScenePicker(
                title = insertTitle(p, i), p = p, current = -1,
                onPick = { scene -> actions.insertPart(i + 1, scene); insertingAfter = null },
                onDismiss = { insertingAfter = null },
            )
        }
        renaming?.let { scene ->
            RenameSceneDialog(
                scene, p.scenes.getOrNull(scene)?.label.orEmpty(),
                onDone = { label -> actions.renameScene?.invoke(scene, label); renaming = null },
                onDismiss = { renaming = null }, pieceOf = pieceOfPart(p, scene),
            )
        }
    }
}

/** « Insérer après la partie 3 », the number its sheet and its row say (V1-209), or « Insérer après » when it says none. */
private fun insertTitle(p: Project, index: Int): String =
    partNumber(index, p.song, p::sceneLabel)?.let { tr("Insérer après la partie %d", it) } ?: tr("Insérer après")

private fun pieceOfPart(p: Project, scene: Int): String? = pieceOfPart(p.song, p.allScenes.map { it.label }, scene)?.let(p::sceneTitle)

/**
 * V1-054: where the flag of part [from], let go over part [over], goes: before the whole part [over] is a piece of
 * (dragged left) or after it (dragged right), never between two of its pieces. Inside its own part: right there.
 */
internal fun dropPlace(p: Project, from: Int, over: Int): Int {
    val section = p.songSections().firstOrNull { over in it } ?: return over
    return if (from in section) over else if (over < from) section.first else section.last
}

/**
 * A fade heard on a block, in song steps; [rises]: at its start, else at its end (silent then up to [silentTo]).
 * It shows on the blocks lying within [within] only (a take's own stretch, the part it was set on).
 */
private class StemFade(
    val from: Float, val to: Float, val rises: Boolean,
    val within: ClosedFloatingPointRange<Float> = Float.NEGATIVE_INFINITY..Float.POSITIVE_INFINITY, val silentTo: Float = to,
)

/**
 * V1-173: the fades of a block drawn from [left] to [right] and lying around the song step [middle], cut out of its body
 * ([top] to [bottom]): the sound rises from its start, falls to its end. [origin]: the song step at x = 0.
 */
private fun DrawScope.drawFades(
    fades: List<StemFade>, origin: Float, middle: Float, stepPx: Float, left: Float, right: Float, top: Float, bottom: Float, colors: TimelinePalette,
) = fades.forEach { f ->
    val x0 = (f.from - origin) * stepPx
    val x1 = (f.to - origin) * stepPx
    val end = maxOf(x1, (f.silentTo - origin) * stepPx)
    if (middle in f.within && end > left && x0 < right) clipRect(left = left, top = top, right = right, bottom = bottom) {
        val low = Offset(if (f.rises) x0 else x1, bottom)
        val high = Offset(if (f.rises) x1 else x0, top)
        drawPath(
            Path().apply {
                moveTo(low.x, low.y)
                if (end > x1) lineTo(end, bottom)
                lineTo(if (end > x1) end else low.x, top)
                lineTo(high.x, high.y)
                close()
            },
            colors.rowA.copy(alpha = 0.75f),
        )
        drawLine(colors.text, low, high, 1.5.dp.toPx())
    }
}

/**
 * V1-173: the fades set in the parts' sheets (« Fondu d'entrée », « Fondu de sortie »), read back from the song curve they
 * write on the whole mix (see [com.pocketstudio.model.fadeIn]): every track of the part is heard through them.
 */
private fun partFades(p: Project): List<StemFade> {
    val lane = p.automation.firstOrNull { it.target == AutoTarget.masterVolume() && it.mode == AutomationLane.SONG } ?: return emptyList()
    val perBar = lane.pointsPerBar(p.beatsPerBar)
    val step = p.stepsPerBar.toFloat() / perBar
    // What is heard at each point: one wiped or moved by a finger still leaves the line between the others.
    val curve = lane.songCurve(p.songBars * perBar)
    return p.song.indices.mapNotNull { i ->
        val start = p.partBar(i)
        val end = start + p.partBars(i)
        val first = start * perBar
        // The point the fade ends on: the part's last bar, or the last beat of a part of one bar.
        val last = if (end - start > 1) (end - 1) * perBar else maxOf(first, end * perBar - 1)
        if (last <= first || last > curve.lastIndex) return@mapNotNull null
        val a = curve[first]
        val b = curve[last]
        val rises = b > a
        val low = minOf(a, b)
        val high = maxOf(a, b)
        // S-n7-6: a fade goes from nearly nothing to the sound (or back), whatever its points became on the way.
        if (low > high * FADE_LOW || high < FADE_HIGH || (first..last).any { curve[it] < low - FADE_OVER || curve[it] > high + FADE_OVER }) return@mapNotNull null
        val stop = end * p.stepsPerBar.toFloat()
        StemFade(first * step, last * step, rises, within = start * p.stepsPerBar.toFloat()..stop, silentTo = if (rises) last * step else stop)
    }
}

/** A part's curve is a fade when its quiet end is under this share of its loud one, itself at least [FADE_HIGH]. */
private const val FADE_LOW = 0.45f
private const val FADE_HIGH = 0.4f

/** How far past its ends a fade's points may stand once one end alone was moved. */
private const val FADE_OVER = 0.21f

/** Under this (seconds) a take's fade only keeps it from clicking: nothing to show. */
private const val SHOWN_FADE = 0.05f

/** V1-173: the fades of the audio track [key]'s take, at each place it is heard (the stretches of [com.pocketstudio.model.audioSpans]). */
private fun clipFades(p: Project, key: String): List<StemFade> {
    val track = p.audioTracks.firstOrNull { SongPart.audio(it.id) == key } ?: return emptyList()
    val clip = track.clip?.takeIf { it.fadeIn > SHOWN_FADE || it.fadeOut > SHOWN_FADE } ?: return emptyList()
    fun steps(seconds: Float) = (seconds * p.tempoBpm / 15.0).toFloat()
    val late = steps(clip.offsetMs / 1000f)
    val length = clip.steps(p.tempoBpm) + late.roundToInt()
    fun fades(at: Int, end: Int, whole: Boolean, within: ClosedFloatingPointRange<Float>) = listOfNotNull(
        StemFade(at + late, at + late + steps(clip.fadeIn), true, within).takeIf { clip.fadeIn > SHOWN_FADE },
        // A take cut by its own loop before its fade out never comes to it ([whole]: it does).
        StemFade(end - steps(clip.fadeOut), end.toFloat(), false, within).takeIf { clip.fadeOut > SHOWN_FADE && whole },
    )
    if (clip.song) return fades(clip.start, clip.start + length, true, Float.NEGATIVE_INFINITY..Float.POSITIVE_INFINITY)
    return p.partSpans.flatMap { sp ->
        val part = p.song[sp.index]
        // Where the take's own bar 1 falls: before the part, when it carries on from the one before.
        val origin = sp.start - part.fromBars(key) * p.stepsPerBar
        if (clip.once) return@flatMap fades(origin + clip.start, origin + clip.start + length, true, sp.start.toFloat()..sp.end.toFloat())
        val loop = clip.loopSteps.coerceAtLeast(1)
        val first = origin + clip.start + ((sp.start - origin - clip.start) / loop).coerceAtLeast(0) * loop
        (first until sp.end step loop).take(256).flatMap { at ->
            // S-n7-6: a take longer than its loop is cut by it, its fade out heard as far as the cut when it has begun.
            fades(at, at + length, length - steps(clip.fadeOut) < loop, maxOf(at, sp.start).toFloat()..minOf(at + loop, sp.end).toFloat())
        }
    }
}

/** V1-173: the fades of the track [key]'s pieces, when it is one of the song's stems. */
private fun stemFades(p: Project, key: String): List<StemFade> {
    val stem = Remix.stemOfKey(key) ?: return emptyList()
    fun step(t: Double) = p.remixStepAtTime(t).toFloat()
    return p.remix.stems.getOrNull(stem)?.clips.orEmpty().flatMap { c ->
        listOfNotNull(
            StemFade(step(c.at), step(c.at + c.fadeIn), true).takeIf { c.fadeIn > 0 },
            StemFade(step(c.end - c.fadeOut), step(c.end), false).takeIf { c.fadeOut > 0 },
        )
    }
}

/**
 * The grid: lines of bars and beats, a clip per part and track (a darker body in its colour, a
 * strip with its name, what it plays drawn small, a divider at each repeat; a muted one dashed),
 * the song curves; over it, drawn from the playing step alone, the playhead and the clips playing
 * now in a soft glow.
 */
@Composable
private fun TimelineGrid(
    ui: TimelineUi, actions: TimelineActions, view: TimelineView, spans: List<PartSpan>, lines: List<TimelineLine>,
    lineTops: FloatArray, lineHeights: FloatArray, trackColors: Map<String, Color>, colors: TimelinePalette, modifier: Modifier, pinch: Modifier,
) {
    val p = ui.project
    val measurer = rememberTextMeasurer()
    val clipStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold)
    val clipLabels = remember(measurer) { LabelCache { measurer.measure(it, clipStyle, maxLines = 1) } }
    // What each track plays in each scene, worked out once per version of the project.
    val previews = remember(p) { HashMap<Pair<Int, String>, ClipPreview>() }
    val fades = remember(p, ui.rows) { partFades(p).let { parts -> ui.rows.associate { it.key to stemFades(p, it.key) + clipFades(p, it.key) + parts } } }
    // The song curves as the engine plays them, a value per point.
    val curves = remember(p.automation, p.songBars, p.beatsPerBar, ui.lanes) {
        ui.lanes.associate { l ->
            val lane = p.automation.getOrNull(l.index)
            val points = if (lane?.songPerBeat == true) p.songBars * p.beatsPerBar else p.songBars
            l.index to (lane?.songCurve(points.coerceAtLeast(1)) ?: emptyList())
        }
    }
    val latestUi by rememberUpdatedState(ui)
    val latestActions by rememberUpdatedState(actions)
    val latestLines by rememberUpdatedState(lines)
    val latestTops by rememberUpdatedState(lineTops)
    val latestHeights by rememberUpdatedState(lineHeights)
    var menu by remember { mutableStateOf<ClipMenu?>(null) }
    val haptic = LocalHapticFeedback.current
    val slid by rememberUpdatedState(LocalTimelineSlid.current)
    fun hit(at: Offset): TimelineHit? {
        val pr = latestUi.project
        return timelineHit(at.x, at.y, view.scrollX, view.barPx / view.stepsPerBar, view.stepsPerBar, pr.partSpans, latestLines, latestTops, latestHeights)
    }
    Box(modifier) {
        Canvas(
            Modifier.matchParentSize()
                // Its own layer: the playhead moving over it never redraws the clips.
                .graphicsLayer {}
                // V2-147: a block held then slid, or slid with nothing to scroll, does not move: said where it does.
                // Only watched: the touches, the scroll and the pinch keep the finger.
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        if (hit(down.position)?.key == null) return@awaitEachGesture
                        var last = down
                        var heldAt: Offset? = null
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.size > 1) return@awaitEachGesture
                            last = event.changes.first()
                            // Still under the finger past the long press: what comes next slides a block held.
                            if (heldAt == null && last.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis &&
                                (last.previousPosition - down.position).getDistance() < viewConfiguration.touchSlop
                            ) heldAt = down.position
                            if (!last.pressed) break
                        }
                        val by = last.position - down.position
                        if (heldAt != null) {
                            if (by.getDistance() > 24.dp.toPx()) {
                                menu = null
                                slid()
                            }
                        } else if (abs(by.x) > viewConfiguration.touchSlop * 2 && abs(by.x) > abs(by.y)) {
                            if (view.maxScroll() <= 0f || !timelineScrollSaid) slid()
                            timelineScrollSaid = true
                        }
                    }
                }
                .pointerInput(Unit) {
                    // A stem's line: the song in that part (its four stems go together).
                    fun track(h: TimelineHit?): String? = h?.key?.let { if (Remix.stemOfKey(it) != null) SongPart.REMIX else it }
                    fun touch(h: TimelineHit) {
                        when {
                            h.key != null -> latestActions.togglePartTrack(h.part, track(h)!!)
                            h.lane != null -> latestActions.openLane(h.lane)
                        }
                    }
                    // C18-morceau-30: where the last two touches began.
                    var before: Offset? = null
                    var last: Offset? = null
                    detectTapGestures(
                        onPress = { at -> before = last; last = at },
                        onTap = { at -> hit(at)?.let(::touch) },
                        // Phase 36 (FL Studio Mobile's gesture): two touches on a clip open it in its editor, on that part.
                        onDoubleTap = { at ->
                            val h = hit(at)
                            // C18-morceau-30: two clips touched fast are two touches, each on its own clip.
                            val first = before?.let(::hit)
                            if (first?.part != h?.part || track(first) != track(h) || first?.lane != h?.lane) {
                                first?.let(::touch)
                                h?.let(::touch)
                            } else if (h?.key != null) latestActions.openEditor(h.part, h.key)
                        },
                        onLongPress = { at ->
                            val h = hit(at) ?: return@detectTapGestures
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menu = ClipMenu(h.part, h.key, h.lane, h.bar, at.x, at.y)
                        },
                    )
                }
                .then(pinch)
                .spot("timeline_grid", tr("2 touches : ouvrir"))
                .testTag("timeline_grid")
                .semantics {
                    contentDescription = tr("Ligne du temps : %1\$s, %2\$s", songCountWords(p.song), trCount(ui.rows.size, "1 piste", "%d pistes"))
                    // Audit final (22): each clip within TalkBack's reach (the grid is drawn, not made of nodes).
                    customActions = timelineActions(ui.rows.filter { Remix.stemOfKey(it.key) == null }, p, latestActions)
                },
        ) {
            val stepPx = view.barPx / view.stepsPerBar
            val x0 = view.scrollX
            val w = size.width
            drawRect(colors.grid)
            // Line backgrounds and the separators between them.
            var trackRow = 0
            lines.forEachIndexed { li, line ->
                val c = if (line.row != null) (if (trackRow++ % 2 == 0) colors.rowA else colors.rowB) else colors.lane
                drawRect(c, Offset(0f, lineTops[li]), Size(w, lineHeights[li]))
                val y = lineTops[li] + lineHeights[li] - 0.5f
                drawLine(colors.separator, Offset(0f, y), Offset(w, y), 1.dp.toPx())
            }
            // Beats, bars (stronger every 4), part boundaries.
            val beats = p.beatsPerBar.coerceAtLeast(1)
            val beatPx = view.barPx / beats
            val first = (x0 / view.barPx).toInt().coerceAtLeast(0)
            val last = ((x0 + w) / view.barPx).toInt() + 1
            for (b in first..last) {
                val x = b * view.barPx - x0
                if (beatPx >= 10.dp.toPx()) {
                    for (k in 1 until beats) {
                        val bx = x + k * beatPx
                        drawLine(colors.beatLine, Offset(bx, 0f), Offset(bx, size.height), 1f)
                    }
                }
                drawLine(if (b % 4 == 0) colors.partLine.copy(alpha = 0.13f) else colors.barLine, Offset(x, 0f), Offset(x, size.height), 1f)
            }
            spans.forEach { sp ->
                val x = sp.start * stepPx - x0
                if (x in -2f..w + 2f) drawLine(colors.partLine, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            }
            // Clips.
            val padV = CLIP_PAD_V.toPx()
            val gap = CLIP_GAP.toPx()
            val radius = CornerRadius(CLIP_RADIUS.toPx())
            val dashed = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
            spans.forEach { sp ->
                val left = sp.start * stepPx - x0
                val right = sp.end * stepPx - x0
                if (right < 0f || left > w) return@forEach
                val part = p.song[sp.index]
                // A part repeating its scene: a divider at each new pass.
                val passSteps = if (part.bars == null && part.repeats > 1) sp.steps / part.repeats else 0
                lines.forEachIndexed { li, line ->
                    val row = line.row ?: return@forEachIndexed
                    val top = lineTops[li] + padV
                    val h = lineHeights[li] - 2 * padV
                    val cl = left + gap
                    val cw = (right - left - 2 * gap).coerceAtLeast(1f)
                    val color = trackColors[row.key] ?: row.color
                    if (!part.shows(row.key)) {
                        // Silent here: a dashed outline, the empty slot it would fill.
                        drawRoundRect(color.copy(alpha = 0.05f), Offset(cl, top), Size(cw, h), radius)
                        drawRoundRect(color.copy(alpha = 0.32f), Offset(cl, top), Size(cw, h), radius, style = dashed)
                        return@forEachIndexed
                    }
                    val body = lerp(color, colors.ink, 0.58f)
                    val ink = lerp(color, Color.White, 0.30f)
                    val strip = (h * 0.24f).coerceIn(13.dp.toPx(), 17.dp.toPx())
                    val spans01 = row.spans?.getOrNull(sp.index)
                    if (spans01 != null) {
                        // An audio track: the part's slot pale, each stretch where its take is heard as a clip with its waveform.
                        drawRoundRect(color.copy(alpha = 0.07f), Offset(cl, top), Size(cw, h), radius)
                        val clip = p.audioTracks.firstOrNull { SongPart.audio(it.id) == row.key }?.clip
                        val carried = part.fromBars(row.key) * p.stepsPerBar
                        spans01.forEach { r ->
                            val a = cl + cw * r.start
                            val b = cl + cw * r.endInclusive
                            val bw = (b - a).coerceAtLeast(1f)
                            if (b < 0f || a > w) return@forEach
                            drawRoundRect(body, Offset(a, top), Size(bw, h), radius)
                            clipRect(left = a, top = top, right = a + bw, bottom = top + strip) { drawRoundRect(color, Offset(a, top), Size(bw, h), radius) }
                            val peaks = row.peaks
                            val bodyTop = top + strip
                            val bodyH = h - strip
                            if (peaks != null && peaks.isNotEmpty() && row.takeSteps > 0 && sp.index !in row.noWave) {
                                // The take from where this stretch starts in it.
                                val from = if (row.takeStart >= 0) sp.start + r.start * sp.steps - row.takeStart
                                else (clip?.playedBefore(carried + Math.round(r.start * sp.steps)) ?: 0).toFloat()
                                drawWave(peaks, row.takeSteps, from, a, bw, stepPx, bodyTop, bodyH, w, ink)
                            } else {
                                drawRect(ink.copy(alpha = 0.35f), Offset(maxOf(a, 0f), bodyTop + bodyH * 0.42f), Size((minOf(b, w) - maxOf(a, 0f)).coerceAtLeast(0f), bodyH * 0.16f))
                            }
                            // V1-173: a fade cut out of the block's body: the sound rises from its start, falls to its end.
                            drawFades(fades[row.key].orEmpty(), sp.start - cl / stepPx, sp.start + (r.start + r.endInclusive) / 2f * sp.steps, stepPx, a, b, bodyTop, top + h, colors)
                            drawRoundRect(lerp(color, Color.White, 0.2f).copy(alpha = 0.55f), Offset(a, top), Size(bw, h), radius, style = Stroke(1.dp.toPx()))
                        }
                        return@forEachIndexed
                    }
                    // The clip: a darker body in the track's colour, a strip in full colour along its top.
                    drawRoundRect(body, Offset(cl, top), Size(cw, h), radius)
                    clipRect(left = cl, top = top, right = cl + cw, bottom = top + strip) { drawRoundRect(color, Offset(cl, top), Size(cw, h), radius) }
                    // Its name, once, at its start: the scene it plays (« ↪ » when it carries on).
                    val scene = part.sceneFor(row.key)
                    if (cw > 18.dp.toPx()) {
                        val title = (if (part.fromBars(row.key) > 0) "↪ " else "") + p.sceneTitle(scene)
                        val layout = clipLabels.get(title)
                        clipRect(left = cl, top = top, right = cl + cw - 3.dp.toPx(), bottom = top + strip) {
                            drawText(layout, color = colors.ink, topLeft = Offset(cl + 5.dp.toPx(), top + (strip - layout.size.height) / 2f))
                        }
                    }
                    // What it plays, drawn small, repeated over the part (from where it carries on).
                    val bodyTop = top + strip + 3.dp.toPx()
                    val bodyH = (h - strip - 6.dp.toPx()).coerceAtLeast(2f)
                    // T17-97: at any zoom (a long song drew nothing at all), the smallest ones a band.
                    val preview = previews.getOrPut(scene to row.key) { p.clipPreview(scene, row.key) }
                    if (!preview.isEmpty) {
                        clipRect(left = cl, top = top, right = cl + cw, bottom = top + h) {
                            drawPreview(preview, part.fromBars(row.key) * view.stepsPerBar, sp.steps, left, stepPx, bodyTop, bodyH, w, ink)
                        }
                    }
                    // The repeats: soft dividers through the body.
                    if (passSteps > 0 && passSteps * stepPx >= 6.dp.toPx()) {
                        var k = passSteps
                        while (k < sp.steps) {
                            val x = left + k * stepPx
                            if (x in 0f..w) drawLine(colors.ink.copy(alpha = 0.55f), Offset(x, top + strip), Offset(x, top + h - 1.dp.toPx()), 1.dp.toPx())
                            k += passSteps
                        }
                    }
                    drawFades(fades[row.key].orEmpty(), sp.start - cl / stepPx, (sp.start + sp.end) / 2f, stepPx, cl, cl + cw, top + strip, top + h, colors)
                    drawRoundRect(lerp(color, Color.White, 0.2f).copy(alpha = 0.45f), Offset(cl, top), Size(cw, h), radius, style = Stroke(1.dp.toPx()))
                }
            }
            // The song curves: a filled area under a line, a dot on each point written.
            lines.forEachIndexed { li, line ->
                val lane = line.lane ?: return@forEachIndexed
                val curve = curves[lane.index] ?: return@forEachIndexed
                if (curve.isEmpty()) return@forEachIndexed
                val laneObj = p.automation.getOrNull(lane.index) ?: return@forEachIndexed
                val unit = if (laneObj.songPerBeat) beatPx else view.barPx
                val color = lane.key?.let { trackColors[it] } ?: colors.mix
                val top = lineTops[li] + 7.dp.toPx()
                val h = lineHeights[li] - 14.dp.toPx()
                // The middle, as a guide.
                drawLine(Color.White.copy(alpha = 0.06f), Offset(0f, top + h / 2f), Offset(w, top + h / 2f), 1f)
                val from = ((x0 / unit).toInt() - 1).coerceAtLeast(0)
                val to = minOf(curve.size - 1, ((x0 + w) / unit).toInt() + 1)
                if (from > to) return@forEachIndexed
                val line0 = Path()
                val fill = Path()
                for (k in from..to) {
                    val x = k * unit - x0
                    val y = top + h * (1f - curve[k].coerceIn(0f, 1f))
                    if (k == from) { line0.moveTo(x, y); fill.moveTo(x, top + h); fill.lineTo(x, y) } else { line0.lineTo(x, y); fill.lineTo(x, y) }
                }
                // After the last point the curve holds its value to the song's end.
                val endX = if (to == curve.size - 1) minOf(view.bars * view.barPx - x0, w) else to * unit - x0
                val endY = top + h * (1f - curve[to].coerceIn(0f, 1f))
                line0.lineTo(endX, endY)
                fill.lineTo(endX, endY)
                fill.lineTo(endX, top + h)
                fill.close()
                drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.50f), color.copy(alpha = 0.06f)), startY = top, endY = top + h))
                drawPath(line0, color, style = Stroke(2.dp.toPx()))
                if (unit >= 6.dp.toPx()) {
                    val written = laneObj.songValues
                    for (k in from..minOf(to, written.size - 1)) {
                        if (written[k] == null) continue
                        val c = Offset(k * unit - x0, top + h * (1f - curve[k].coerceIn(0f, 1f)))
                        drawCircle(colors.ink, 4.dp.toPx(), c)
                        drawCircle(color, 2.8.dp.toPx(), c)
                    }
                }
            }
            // Past the song's end: shaded.
            val end = view.bars * view.barPx - x0
            if (end < w) drawRect(Color.Black.copy(alpha = 0.35f), Offset(end.coerceAtLeast(0f), 0f), Size(w - end.coerceAtLeast(0f), size.height))
        }
        // The playhead and the glow of what plays: read at each step, drawn alone on top.
        Spacer(
            Modifier.matchParentSize().graphicsLayer {}.drawBehind {
                val s = ui.songStep()
                if (s < 0) return@drawBehind
                val stepPx = view.barPx / view.stepsPerBar
                val x0 = view.scrollX
                val active = ui.songIndex.takeIf { it in spans.indices }
                if (active != null) {
                    val sp = spans[active]
                    val part = p.song[active]
                    val left = sp.start * stepPx - x0
                    val right = sp.end * stepPx - x0
                    // What has played of the part: lightly washed.
                    val head = (s * stepPx - x0).coerceIn(left, right)
                    drawRect(Color.White.copy(alpha = 0.05f), Offset(left, 0f), Size((head - left).coerceAtLeast(0f), size.height))
                    // A beat pulse in the glow (strong on the beat, settling till the next one).
                    val pulse = 1f - (s % 4) / 4f * 0.55f
                    val padV = CLIP_PAD_V.toPx()
                    val gap = CLIP_GAP.toPx()
                    val r = CLIP_RADIUS.toPx()
                    lines.forEachIndexed { li, line ->
                        val row = line.row ?: return@forEachIndexed
                        if (!part.shows(row.key)) return@forEachIndexed
                        val color = trackColors[row.key] ?: row.color
                        val top = lineTops[li] + padV
                        val h = lineHeights[li] - 2 * padV
                        val o = Offset(left + gap, top)
                        val z = Size((right - left - 2 * gap).coerceAtLeast(1f), h)
                        drawRoundRect(color.copy(alpha = 0.25f * pulse), o - Offset(2.dp.toPx(), 2.dp.toPx()), Size(z.width + 4.dp.toPx(), z.height + 4.dp.toPx()), CornerRadius(r + 2.dp.toPx()), style = Stroke(3.dp.toPx()))
                        drawRoundRect(Color.White.copy(alpha = 0.50f * pulse), o, z, CornerRadius(r), style = Stroke(1.5.dp.toPx()))
                    }
                }
                val x = s * stepPx - x0
                if (x in -6f..size.width + 6f) {
                    drawLine(colors.head.copy(alpha = 0.10f), Offset(x, 0f), Offset(x, size.height), 9.dp.toPx())
                    drawLine(Color.Black.copy(alpha = 0.45f), Offset(x, 0f), Offset(x, size.height), 4.dp.toPx())
                    drawLine(colors.head, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                }
            },
        )
        menu?.let { m -> ClipMenuAt(m, ui, actions, close = { menu = null }) }
    }
}

/**
 * [preview] repeated over a part of [partSteps] steps whose clip starts at [left], the track
 * [fromSteps] into its loop, in [ink]: drum hits as ticks on their pad's row, notes as bars at
 * their pitch, the 303 as bars joined by its line.
 */
private fun DrawScope.drawPreview(
    preview: ClipPreview, fromSteps: Int, partSteps: Int, left: Float, stepPx: Float, top: Float, height: Float, width: Float, ink: Color,
) {
    val loop = preview.steps.coerceAtLeast(1)
    // Zoomed far out the marks would be too small to read (and thousands to draw): one soft band instead.
    if (loop * stepPx < 12.dp.toPx()) {
        val x = left.coerceAtLeast(0f)
        val end = minOf(left + partSteps * stepPx, width)
        if (end > x) drawRect(ink.copy(alpha = 0.28f), Offset(x, top + height * 0.36f), Size(end - x, height * 0.28f))
        return
    }
    val drums = preview.kind == ClipPreview.DRUMS
    val acid = preview.kind == ClipPreview.ACID
    val rowGap = height / preview.rows.coerceAtLeast(1)
    val tickW = (stepPx * 0.5f).coerceIn(1.5.dp.toPx(), 3.dp.toPx())
    val tickH = (rowGap * 0.72f).coerceIn(2.dp.toPx(), 12.dp.toPx())
    val bar = (height / 9f).coerceIn(2.dp.toPx(), 5.dp.toPx())
    for (base in previewPasses(fromSteps, partSteps, loop, left, stepPx, width)) {
        val loopLeft = left + base * stepPx
        // Loops wholly off the screen are skipped.
        if (loopLeft + loop * stepPx >= 0f && loopLeft <= width) {
            var line: Path? = null
            for (m in preview.marks) {
                val s = base + m.start
                if (s >= partSteps) continue
                val from = base + m.at
                val x = left + from.coerceAtLeast(0f) * stepPx
                // Cut where the next note of its pitch starts: two notes in a row never melt into one (the 303's slides do).
                val long = if (acid) m.span else minOf(m.span, m.room)
                val end = left + minOf(from + long, partSteps.toFloat()) * stepPx
                if (end <= x || end < 0f || x > width) continue
                val y = top + m.y * height
                val a = 0.45f + 0.55f * m.strength
                if (drums) {
                    // Zoomed out, a tight roll keeps a gap between its hits.
                    val wide = minOf(tickW, m.room * stepPx * 0.6f)
                    drawRoundRect(ink.copy(alpha = a), Offset(x + 0.5f, y - tickH / 2f), Size(wide, tickH), CornerRadius(wide / 2f))
                } else {
                    val wide = (end - x - minOf(1.dp.toPx(), (end - x) * 0.4f)).coerceAtLeast(minOf(1.5f, m.room * stepPx * 0.6f))
                    if (acid && stepPx >= 2.5.dp.toPx()) {
                        val cx = (x + end) / 2f
                        line = (line ?: Path().apply { moveTo(cx, y) }).apply { lineTo(cx, y) }
                    }
                    drawRoundRect(ink.copy(alpha = a), Offset(x + 0.5f, y - bar / 2f), Size(wide, bar), CornerRadius(minOf(bar, wide) / 2f))
                }
            }
            line?.let { drawPath(it, ink.copy(alpha = 0.35f), style = Stroke(1.dp.toPx())) }
        }
    }
}

/**
 * The passes of a [loop] of steps over a part of [partSteps] steps whose clip starts at [left], the track
 * [fromSteps] into its loop: each pass's first step (negative for the one it carries on into).
 */
internal fun previewPasses(fromSteps: Int, partSteps: Int, loop: Int, left: Float, stepPx: Float, width: Float): IntProgression {
    val start = -(fromSteps % loop)
    var first = start
    var last = minOf(partSteps - 1, start + 4095 * loop)
    if (stepPx > 0f && left.isFinite() && width.isFinite()) {
        // Only the passes on screen (phase 32, REVIEW: a long loop zoomed in walked them all), one
        // spare pass on each side for the rounding.
        val skip = floor((-left / stepPx - start) / loop.toDouble()).toLong() - 1
        val upTo = floor(((width - left) / stepPx - start) / loop.toDouble()).toLong() + 1
        if (skip > 0) first = (start + minOf(skip, Int.MAX_VALUE.toLong() / loop) * loop).toInt().coerceAtMost(partSteps)
        last = minOf(partSteps.toLong() - 1, start + upTo.coerceAtLeast(-1) * loop).toInt()
    }
    return IntProgression.fromClosedRange(first, maxOf(last, first - 1), loop)
}

/**
 * An audio take's waveform over a stretch [a]..[a]+[bw] of the grid: [peaks] cover [takeSteps]
 * steps, the stretch starts [fromStep] steps into the take; mirrored around the middle.
 */
private fun DrawScope.drawWave(
    peaks: FloatArray, takeSteps: Int, fromStep: Float, a: Float, bw: Float, stepPx: Float, top: Float, height: Float, width: Float, ink: Color,
) {
    val mid = top + height / 2f
    val half = height / 2f - 1.dp.toPx()
    val col = 2.dp.toPx()
    var x = maxOf(a, 0f)
    val end = minOf(a + bw, width)
    while (x < end) {
        val step = fromStep + (x - a) / stepPx
        val i = (step / takeSteps * peaks.size).toInt()
        if (i >= 0 && i < peaks.size) {
            val amp = peaks[i].coerceIn(0f, 1f) * half
            if (amp > 0.5f) drawLine(ink.copy(alpha = 0.8f), Offset(x, mid - amp), Offset(x, mid + amp), col * 0.7f)
        }
        x += col
    }
}

/** A clip's (or a curve's) actions, at the finger. */
@Composable
private fun ClipMenuAt(m: ClipMenu, ui: TimelineUi, actions: TimelineActions, close: () -> Unit) {
    val p = ui.project
    val part = p.song.getOrNull(m.part)
    if (part == null) {
        // The part went (Annuler, an edit elsewhere): the menu closes.
        LaunchedEffect(Unit) { close() }
        return
    }
    var picking by remember { mutableStateOf<String?>(null) }
    var inserting by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Int?>(null) }
    val copied = LocalTimelineCopied.current
    val sheetUi = partSheetUi(p, m.part)
    // A stem's line stands for its song (on or off in a part, opened on its card).
    val key = m.key?.let { if (Remix.stemOfKey(it) != null) SongPart.REMIX else it }
    val full = p.song.size >= SongPart.MAX_PARTS
    val songBar = (p.partSpans.getOrNull(m.part)?.start ?: 0) / p.stepsPerBar
    val cutAt = p.splitBar(m.part, m.bar.coerceAtLeast(1))
    // V1-209: the number its sheet and its row say.
    val number = partNumber(m.part, p.song, p::sceneLabel)
    Box(Modifier.offset { IntOffset(m.x.roundToInt(), m.y.roundToInt()) }.size(1.dp)) {
        InReadingDirection {
            ScaledDropdownMenu(expanded = picking == null && !inserting && !sheet && renaming == null, onDismissRequest = close) {
                val trackName = ui.rows.firstOrNull { it.key == key }?.name?.let(DefaultNames::shown)
                Text(
                    (number?.let { tr("Partie %d", it) + " · " } ?: "") + p.sceneTitle(part.scene) + (trackName?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                val stem = m.key?.let(Remix::stemOfKey)
                if (stem != null) StemEditItems(p, stem, (p.partSpans.getOrNull(m.part)?.start ?: 0) + m.bar * p.stepsPerBar, actions, close)
                if (key != null) {
                    DropdownMenuItem(
                        text = { Text(editorName(key)) }, leadingIcon = { Icon(Icons.Filled.Edit, null) },
                        onClick = { close(); actions.openEditor(m.part, key) }, modifier = Modifier.testTag("tl_open"),
                    )
                    val on = part.plays(key)
                    DropdownMenuItem(
                        text = { Text(if (on) tr("Couper la piste dans cette partie") else tr("Remettre la piste dans cette partie")) },
                        leadingIcon = { Icon(if (on) Icons.Filled.Remove else Icons.Filled.Add, null) },
                        onClick = { close(); actions.togglePartTrack(m.part, key) }, modifier = Modifier.testTag("tl_toggle"),
                    )
                    if (!key.startsWith("audio:") && key != SongPart.REMIX) {
                        DropdownMenuItem(
                            // V1-047: only this track plays the part chosen: said before the choice.
                            text = {
                                Column {
                                    Text(tr("Changer de partie…"))
                                    if (trackName != null) MenuNote(tr("%s seulement", trackName), "tl_scene_only")
                                }
                            }, leadingIcon = { Icon(Icons.Filled.SwapVert, null) },
                            onClick = { picking = key }, modifier = Modifier.testTag("tl_scene"),
                        )
                    }
                    HorizontalDivider()
                }
                if (part.bars == null) {
                    DropdownMenuItem(
                        text = { Text(tr("Une fois de plus (× %d)", part.repeats + 1)) }, leadingIcon = { Icon(Icons.Filled.Add, null) },
                        enabled = part.repeats < SongPart.MAX_REPEATS,
                        onClick = { close(); actions.setRepeats(m.part, part.repeats + 1) }, modifier = Modifier.testTag("tl_more"),
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Une fois de moins (× %d)", (part.repeats - 1).coerceAtLeast(1))) }, leadingIcon = { Icon(Icons.Filled.Remove, null) },
                        enabled = part.repeats > 1,
                        onClick = { close(); actions.setRepeats(m.part, part.repeats - 1) }, modifier = Modifier.testTag("tl_less"),
                    )
                }
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(if (cutAt != null) tr("Couper la partie à la mesure %d", songBar + cutAt + 1) else tr("Couper la partie"))
                            if (cutAt == null) whyNoCut(part, full)?.let { MenuNote(it, "tl_split_why") }
                        }
                    },
                    leadingIcon = { Icon(Icons.Filled.ContentCut, null) }, enabled = cutAt != null,
                    onClick = { close(); if (cutAt != null) actions.splitPart(m.part, cutAt) }, modifier = Modifier.testTag("tl_split"),
                )
                DropdownMenuItem(
                    text = { Text(tr("Dupliquer la partie")) }, leadingIcon = { Icon(Icons.Filled.ContentCopy, null) }, enabled = !full,
                    onClick = { close(); copied(m.part); actions.duplicatePart(m.part) }, modifier = Modifier.testTag("tl_duplicate"),
                )
                DropdownMenuItem(
                    text = { Text(tr("Insérer une partie après…")) }, leadingIcon = { Icon(Icons.Filled.Add, null) }, enabled = !full,
                    onClick = { inserting = true }, modifier = Modifier.testTag("tl_insert"),
                )
                // The part sheet's intentions, the same list as in the Morceau tab's sheet.
                if (sheetUi != null) {
                    HorizontalDivider()
                    Text(
                        tr("Transformer la partie"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    partChoices(sheetUi).filter { it.inMenu }.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.label) }, leadingIcon = { Icon(c.icon, null) }, enabled = c.enabled,
                            onClick = { close(); actions.partIntent(m.part, c.intent) }, modifier = Modifier.testTag("tl_${c.tag}"),
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(tr("Énergie, longueur, plus…")) }, leadingIcon = { Icon(Icons.Filled.Tune, null) },
                        onClick = { sheet = true }, modifier = Modifier.testTag("tl_part_sheet"),
                    )
                    HorizontalDivider()
                }
                DropdownMenuItem(
                    text = { Text(tr("Boucler sur cette partie")) }, leadingIcon = { Icon(Icons.Filled.Repeat, null) },
                    onClick = { close(); actions.setLoop(m.part..m.part) }, modifier = Modifier.testTag("tl_loop"),
                )
                if (m.lane != null) {
                    DropdownMenuItem(
                        text = { Text(tr("Modifier la courbe dans Mix")) }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.ShowChart, null) },
                        onClick = { close(); actions.openLane(m.lane) }, modifier = Modifier.testTag("tl_lane"),
                    )
                }
                DropdownMenuItem(
                    text = { Text(tr("Retirer la partie du morceau")) }, leadingIcon = { Icon(Icons.Filled.Delete, null) },
                    onClick = { close(); actions.removePart(m.part) }, modifier = Modifier.testTag("tl_remove"),
                )
            }
        }
    }
    InReadingDirection {
        picking?.let { k ->
            TimelineScenePicker(
                title = tr("Partie %1\$d : ce que joue %2\$s", number, ui.rows.firstOrNull { it.key == k }?.name?.let(DefaultNames::shown) ?: k),
                p = p,
                current = part.sceneFor(k),
                onPick = { scene -> actions.setPartScene(m.part, k, scene); close() },
                onDismiss = close,
            )
        }
        if (sheet && sheetUi != null) {
            // F41-B (SEA-50): a long press gives the Morceau list's sheet, Renommer and Insérer après included.
            PartSheet(
                sheetUi, onIntent = { actions.partIntent(m.part, it); if (it == PartIntent.EditAll) { close(); editAllOf(ui, m.part, actions, key) } },
                close = { sheet = false; if (renaming == null && !inserting) close() },
                more = timelinePartMore(
                    p, m.part, actions, rename = { sheet = false; renaming = part.scene }, copied = copied,
                    insertAfter = { sheet = false; inserting = true },
                    // The menu stays on the part it was opened on: a move there would leave the sheet on its neighbour.
                    moves = false,
                ),
                project = p,
            )
        }
        renaming?.let { scene ->
            RenameSceneDialog(
                scene, p.scenes.getOrNull(scene)?.label.orEmpty(),
                onDone = { label -> actions.renameScene?.invoke(scene, label); renaming = null; close() },
                onDismiss = { renaming = null; close() }, pieceOf = pieceOfPart(p, scene),
            )
        }
        if (inserting) {
            TimelineScenePicker(
                title = insertTitle(p, m.part), p = p, current = -1,
                onPick = { scene -> actions.insertPart(m.part + 1, scene); close() },
                onDismiss = close,
            )
        }
    }
}

/**
 * Step 5b: a long press on one of the song's stem lines edits that stem on the bar touched
 * ([step], a song step): cut there, move the piece a bar either way, fade it in or out over a
 * bar, take it away, or put the stem back as separated. Each an undo step, the file untouched.
 */
@Composable
private fun StemEditItems(p: Project, stem: Int, step: Int, actions: TimelineActions, close: () -> Unit) {
    val seconds = p.remix.seconds
    val t = p.remixTimeAtStep(step) + 1e-6
    val piece = p.remix.piecesOf(stem, seconds).getOrNull(p.remix.pieceAt(stem, t, seconds))
    val name = com.pocketstudio.app.remix.StemRouting.stemLabel(stem)
    val bar = step / p.stepsPerBar.coerceAtLeast(1) + 1
    Text(
        tr("Retoucher %s", name), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
    DropdownMenuItem(
        text = { Text(tr("Couper %1\$s à la mesure %2\$d", name, bar)) }, leadingIcon = { Icon(Icons.Filled.ContentCut, null) },
        enabled = piece != null && t - piece.at > 0.01,
        onClick = { close(); actions.cutStem(stem, step) }, modifier = Modifier.testTag("tl_stem_cut"),
    )
    if (piece != null) {
        DropdownMenuItem(
            text = { Text(tr("Déplacer ce bout d'une mesure plus tard")) }, leadingIcon = { Icon(Icons.Filled.Add, null) },
            onClick = { close(); actions.moveStemPiece(stem, step, 1) }, modifier = Modifier.testTag("tl_stem_later"),
        )
        DropdownMenuItem(
            text = { Text(tr("Déplacer ce bout d'une mesure plus tôt")) }, leadingIcon = { Icon(Icons.Filled.Remove, null) },
            // C18-rythme-200: only by a whole bar.
            enabled = piece.at + 1e-6 >= p.stepsPerBar * p.remixSecondsPerStep(),
            onClick = { close(); actions.moveStemPiece(stem, step, -1) }, modifier = Modifier.testTag("tl_stem_earlier"),
        )
        DropdownMenuItem(
            text = { Text(if (piece.fadeIn > 0) tr("Sans fondu au début") else tr("Fondu au début")) },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ShowChart, null) },
            onClick = { close(); actions.fadeStemPiece(stem, step, true) }, modifier = Modifier.testTag("tl_stem_fade_in"),
        )
        DropdownMenuItem(
            text = { Text(if (piece.fadeOut > 0) tr("Sans fondu à la fin") else tr("Fondu à la fin")) },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ShowChart, null) },
            onClick = { close(); actions.fadeStemPiece(stem, step, false) }, modifier = Modifier.testTag("tl_stem_fade_out"),
        )
        DropdownMenuItem(
            text = { Text(tr("Enlever ce bout")) }, leadingIcon = { Icon(Icons.Filled.Delete, null) },
            onClick = { close(); actions.removeStemPiece(stem, step) }, modifier = Modifier.testTag("tl_stem_remove"),
        )
    }
    if (p.remix.stems.getOrNull(stem)?.clips != null) {
        DropdownMenuItem(
            text = { Text(tr("Remettre %s comme au départ", name)) }, leadingIcon = { Icon(Icons.Filled.Repeat, null) },
            onClick = { close(); actions.resetStem(stem) }, modifier = Modifier.testTag("tl_stem_reset"),
        )
    }
    HorizontalDivider()
}

/** One of the scenes in use, picked (the one [current] marked). */
@Composable
private fun TimelineScenePicker(title: String, p: Project, current: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                p.allScenes.indices.forEach { i ->
                    OutlinedButton(
                        onClick = { onPick(i) },
                        border = if (i == current) androidx.compose.foundation.BorderStroke(2.dp, Neon.Cyan) else androidx.compose.foundation.BorderStroke(1.dp, Neon.Outline),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("tl_pick_$i"),
                    ) {
                        Text(p.sceneTitle(i), color = Neon.TextPrimary, maxLines = 1, softWrap = false)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler"), color = Neon.TextPrimary) } },
    )
}

/**
 * SEA-12 (MORCEAU-7): how many parts a song has, in the share sheet's words (CS-8): « 19 passages · 9 parties
 * différentes » when parts come back, « 3 parties » otherwise, so every screen gives the same count.
 */
internal fun songCountWords(song: List<SongPart>): String {
    val parts = song.map { it.scene }.distinct().size
    return if (song.size > parts) {
        trCount(song.size, "1 passage", "%d passages") + " · " + trCount(parts, "1 partie différente", "%d parties différentes")
    } else {
        trCount(parts, "1 partie", "%d parties")
    }
}
