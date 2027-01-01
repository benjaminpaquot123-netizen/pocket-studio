@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.LeftToRight
import com.pocketstudio.ui.LocalFolding
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.ScrollHintBox
import com.pocketstudio.ui.ScrollHintState
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.rememberScrollHint
import com.pocketstudio.ui.scrollHintItem
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * What the stem board shows: the separated song [setId] (« [name] »), [frames] long at
 * [BOARD_RATE], its tempo ([bpm] 0: unknown, the ruler then counts seconds) and first beat
 * ([firstBeat], seconds), and where its peaks come from.
 */
class StemBoardUi(
    val setId: String,
    val name: String,
    val frames: Long,
    val bpm: Double,
    val firstBeat: Double,
    val peaks: StemPeakSource,
    /** Where the peaks are computed (never the main thread in the app; tests may compute them inline). */
    val peaksContext: CoroutineContext = Dispatchers.Default,
    /**
     * n° 18: where the project's ▶ is in the song (frames, -1: stopped), polled on the main thread
     * (RhythmViewModel.pollStemPosition): the board's play head follows it while the music plays.
     */
    val songFrame: kotlinx.coroutines.flow.StateFlow<Long>? = null,
)

/** The song's play head of the board ([StemBoardUi.songFrame]); read while drawing only. */
internal val LocalBoardSongFrame = androidx.compose.runtime.staticCompositionLocalOf<androidx.compose.runtime.State<Long>> { androidx.compose.runtime.mutableLongStateOf(-1L) }

/** The frame the play head shows: a stretch listened to alone first, else the song as the project plays it. */
internal fun boardHead(listened: Long, song: Long): Long = if (listened >= 0) listened else song

/** The actions of a board nothing is plugged into yet: every button does nothing. */
object NoStemBoardActions : StemBoardActions {
    override fun play(sel: StemSelection) = Unit
    override fun stop() = Unit
    override fun send(sel: StemSelection, dest: StemDestination) = Unit
    override fun chop(setId: String, stem: Int, max: Int) = Unit
}

/** Index of the voice among the stems, which « Découper la voix en phrases » cuts. */
val VOCALS_STEM: Int = Demucs.STEMS.indexOf("vocals")

/** The board's least height standing up: the ruler and four curves of 56 dp, with the card around them (SONS-06). */
private val BOARD_MIN_HEIGHT = 300.dp

/** How many pads « Découper la voix en phrases » fills at most. */
const val CHOP_MAX = 8

@Composable
fun rememberStemBoardView(ui: StemBoardUi): StemBoardView = remember(ui.setId, ui.frames) { StemBoardView(ui.frames) }

/**
 * « Tableau des pistes »: the four stems one under the other, each with its big curve, a ruler of
 * bars and beats on top. Pinch to zoom, long press then slide (or slide the ruler) to scroll; slide
 * a finger along a curve to choose a stretch, whose two handles snap to the beats (« Aimant »);
 * then listen to it, give it fades and send it to a pad, an instrument, a track or a live pad.
 */
@Composable
fun StemBoard(
    ui: StemBoardUi,
    actions: StemBoardActions,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    view: StemBoardView = rememberStemBoardView(ui),
    /** Remix audit 1215, P6: « Découper la chanson » on the track looked at (-1: none looked at); null: no button. */
    onCut: ((Int) -> Unit)? = null,
    /** Remix audit 1215, P8: « Voir » after « Sur une piste » (the song, where the piece went); null: no button. */
    onSee: (() -> Unit)? = null,
    /** T12-51: « Voir » after « → Pad » (the Live, where the piece went); null: no button. */
    onLive: (() -> Unit)? = null,
    /** V1-120: the kit's pads, after a sound put on one of them; null: no « Voir » there. */
    onDrums: (() -> Unit)? = null,
) {
    val state = view
    androidx.activity.compose.BackHandler(onBack = onClose)
    val levels = remember(ui.setId, ui.frames, ui.peaks) { BoardPeaks(Demucs.STEMS.size) }
    LaunchedEffect(levels) { levels.load(ui.peaks, ui.peaksContext) }
    val grid = remember(ui.bpm, ui.firstBeat) { BeatGrid.of(ui.bpm, ui.firstBeat, BOARD_RATE) }
    // What plays and what the actions said: read while drawing (the play head) or in the bar only.
    val work = actions.state.collectAsState()
    val fingers = remember { BoardFingers() }
    // C18-remix-70: « Arrêter » is the chosen stretch's; that one gone or moved, what plays has no stop left: it stops.
    LaunchedEffect(ui.setId, actions, state) {
        // Looked at once no finger is on the curves: a pinch gives the stretch back as it was, still playing.
        snapshotFlow { if (fingers.down) null else state.selection(ui.setId) to true }.collect { now ->
            val on = work.value.playing
            if (now != null && on != null && !on.sameStretch(now.first)) actions.stop()
        }
    }
    PadPickHost(work.value, actions)
    val song = (ui.songFrame ?: StemBoardState.NO_SONG).collectAsState()
    // Cards stay open here: the board's panels have no title to fold.
    CompositionLocalProvider(LocalFolding provides false, LocalBoardSongFrame provides song) {
        BoxWithConstraints(modifier.fillMaxSize().padding(12.dp).testTag("board")) {
            val place = remember { AnswerPlace() }
            val answering by remember(work) { derivedStateOf { work.value.let { it.busy != null || it.message != null } } }
            Spacer(Modifier.fillMaxSize().onGloballyPositioned { place.page = it })
            val board: @Composable (Modifier) -> Unit = { m ->
                NeonCard(m) {
                    LeftToRight {
                        Column(Modifier.fillMaxWidth().weight(1f).boardPinch(state, fingers), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BoardRuler(state, fingers, grid, work, Modifier.fillMaxWidth().height(28.dp))
                            Demucs.STEMS.forEachIndexed { i, stem ->
                                // S-42-8: muted elsewhere (the mixer, ↶) while the board is open: looked at again.
                                val muted by produceState(router(actions)?.stemCut(ui.setId, i) == true, actions, ui.setId) {
                                    while (router(actions) != null) {
                                        value = router(actions)?.stemCut(ui.setId, i) == true
                                        kotlinx.coroutines.delay(200)
                                    }
                                }
                                BoardTrack(
                                    stem = i,
                                    label = StemStore.label(stem),
                                    color = stemColor(stem),
                                    state = state,
                                    fingers = fingers,
                                    levels = levels,
                                    grid = grid,
                                    work = work,
                                    cut = muted,
                                    modifier = Modifier.fillMaxWidth().weight(1f).heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
            // T12-51, T12-57: the answer's text never takes more than this; a longer one scrolls in itself.
            val answerRoom = maxHeight * 0.4f
            if (maxWidth > maxHeight && maxWidth >= 600.dp) {
                // Lying down: the curves keep the height, the actions go on the side. V1-109: the header has the whole
                // width, its title and the song's name are read whole beside its buttons.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoardHeader(ui, state, grid, onClose)
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        board(Modifier.weight(1f).fillMaxHeight().onGloballyPositioned { place.zone = place.at(it) })
                        Column(Modifier.width(320.dp).fillMaxHeight().verticalScroll(rememberScrollState())) {
                            BoardActionsBar(ui, state, actions, work, null, onCut, {}) {}
                        }
                    }
                }
            } else {
                // F53-B, SONS-06: a chosen stretch fills the bar with actions; they never squeeze the four curves
                // under a readable height. Lot REMIX-RETOUCHES R1, R2 (retour 12-15): in Pro with the Guide open on a
                // 640 dp phone, the board and its actions share one scrolling page: the board takes what the actions
                // leave (never under BOARD_MIN_HEIGHT, so each name stays whole in its 48 dp track) and what is below
                // says so (rule 17: a fade and « ↓ N autres »), no action cut in half over the Guide.
                val hint = rememberScrollHint()
                var actionsHeight by remember { mutableIntStateOf(0) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoardHeader(ui, state, grid, onClose) { place.back = place.at(it) }
                    ScrollHintBox(hint, Modifier.weight(1f).fillMaxWidth().onGloballyPositioned { place.zone = place.at(it) }, bottom = 0.dp) {
                        BoxWithConstraints(Modifier.fillMaxSize()) {
                            val room = maxHeight - with(LocalDensity.current) { actionsHeight.toDp() } - 8.dp
                            Column(
                                Modifier.fillMaxSize().verticalScroll(hint.scroll),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                board(Modifier.height(room.coerceAtLeast(BOARD_MIN_HEIGHT)))
                                Box(Modifier.onSizeChanged { actionsHeight = it.height }.onGloballyPositioned { place.tools = place.at(it) }) {
                                    BoardActionsBar(ui, state, actions, work, hint, onCut, { place.fades = place.at(it) }) { place.places = place.at(it) }
                                }
                                if (answering && room < BOARD_MIN_HEIGHT) Spacer(Modifier.height(with(LocalDensity.current) { place.height.toDp().coerceAtLeast(answerLeast()) + 8.dp }))
                            }
                        }
                    }
                }
            }
            val beside = maxWidth > maxHeight && maxWidth >= 600.dp
            val chosen = state.selection(ui.setId) != null
            BoardAnswer(actions, work, answerRoom, onSee, onLive, onDrums, Modifier.layout { m, c ->
                val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
                val low = (if (whereToSee(actions, work.value, onSee, onLive, onDrums) == null) answerLow() else answerLeast()).roundToPx()
                val spot: AnswerPlace.Spot = if (beside) AnswerPlace.Spot(place.zone.top.toInt(), place.zone.bottom.toInt()) else place.spot(chosen, 8.dp.roundToPx(), answerLeast().roundToPx(), low, 48.dp.roundToPx())
                // Up in the header it is laid beside « Retour », never over it.
                val aside = if (!beside && spot.top < place.back.bottom) (if (rtl) c.maxWidth - place.back.left.toInt() else place.back.right.toInt()) + 4.dp.roundToPx() else 0
                val wide = if (beside && place.zone.width > 0) place.zone.width.toInt() else (c.maxWidth - aside).coerceAtLeast(0)
                val p = m.measure(androidx.compose.ui.unit.Constraints(minWidth = wide, maxWidth = wide, maxHeight = (spot.bottom - spot.top).coerceIn(0, c.maxHeight)))
                layout(c.maxWidth, c.maxHeight) { p.place(if (beside) place.zone.left.toInt() else if (rtl) 0 else aside, spot.bottom - p.height) }
            }.onSizeChanged { place.height = it.height })
        }
    }
}

private fun StemSelection.sameStretch(other: StemSelection?): Boolean =
    other != null && setId == other.setId && stem == other.stem && startFrame == other.startFrame && endFrame == other.endFrame

/** The project's own board behind [beforePlay]'s wrappers (null: a stand-in, that knows no mix). */
private tailrec fun router(actions: StemBoardActions): StemBoardRouter? = if (actions is PlayFirst) router(actions.base) else actions as? StemBoardRouter

/** The least height worth laying the board's answer in: a line of it, as tall as the phone's text asks, over its buttons. */
private fun Density.answerLeast(): Dp = 32.dp + maxOf(48.dp, 20.dp + 20.sp.toDp()) + 20.sp.toDp()

/** The same with « OK » alone, beside the text: two lines of it. */
private fun Density.answerLow(): Dp = minOf(answerLeast(), 32.dp + maxOf(48.dp, 40.sp.toDp()))

/**
 * V1-077: where the board's answer is laid, over the curves. On a page too short for that it goes up
 * over the header, beside « Retour »: the page has room under the actions ([height]) to slide each one clear of it (S-46-5).
 */
private class AnswerPlace {
    /** The room there; the answer is laid at its bottom. */
    class Spot(val top: Int, val bottom: Int)

    var page: LayoutCoordinates? = null
    /** What the page scrolls in; the actions' card and, in it, « Sur un pad » and its neighbours. */
    var zone by mutableStateOf(Rect.Zero)
    var tools by mutableStateOf(Rect.Zero)
    var places by mutableStateOf(Rect.Zero)
    /** The fades, just above them. */
    var fades by mutableStateOf(Rect.Zero)
    /** « Retour », in the header: never under the answer. */
    var back by mutableStateOf(Rect.Zero)
    /** How tall the answer is, once laid. */
    var height by mutableIntStateOf(0)

    fun at(c: LayoutCoordinates): Rect = page?.takeIf { it.isAttached && c.isAttached }?.localBoundingBoxOf(c, clipBounds = false) ?: Rect.Zero

    /**
     * Above the actions; with no room there (a short screen, or scrolled), at the bottom under « Sur un pad » ([chosen]:
     * it is there), then up over the header, the actions still clear, the fades at least; then above « Sur un pad ».
     * A page that shows little more than an action at a time (Pro with the Guide open) keeps the answer up in the header,
     * [low] tall or as far as the header goes, whatever is slid under it: « Sur un pad » too, on its way up, while there is not
     * yet [least] under it ([row]: how tall it is); then the answer goes there.
     */
    fun spot(chosen: Boolean, gap: Int, least: Int, low: Int, row: Int): Spot {
        val top = zone.top.toInt()
        val bottom = zone.bottom.toInt()
        val overTools = minOf(tools.top.toInt() - gap, bottom)
        if (overTools - top >= least) return Spot(top, overTools)
        val under = maxOf(places.bottom.toInt() + gap, top)
        if (bottom - top < least * 3) {
            val padThere = chosen && places.top < low && places.top + row > top
            return if (padThere && bottom - under >= least) Spot(under, bottom) else Spot(0, maxOf(low, top))
        }
        if (!chosen) return Spot(top, maxOf(overTools, top + least))
        if (bottom - under >= least) return Spot(under, bottom)
        if (overTools >= least) return Spot(0, overTools)
        val overFades = minOf(fades.top.toInt() - gap, bottom)
        if (overFades >= least) return Spot(0, overFades)
        val overPlaces = minOf(places.top.toInt() - gap, bottom)
        return Spot(if (overPlaces - top >= least) top else 0, maxOf(overPlaces, least))
    }
}

/** Each stem in its family's colour, as the sounds of that family are everywhere else. */
internal fun stemColor(stem: String): Color = when (stem) {
    "drums" -> SoundLooks.of("batterie").color
    "bass" -> SoundLooks.of("basse").color
    "vocals" -> SoundLooks.of("voix").color
    else -> SoundLooks.of("claviers").color
}

/** The smallest the board's title gets to stay whole between its buttons. */
private val TITLE_LEAST = 11.sp

@Composable
private fun BoardHeader(ui: StemBoardUi, state: StemBoardView, grid: BeatGrid?, onClose: () -> Unit, onBack: (LayoutCoordinates) -> Unit = {}) = Column {
    val details = listOfNotNull(ui.name, ui.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) }).joinToString(" · ")
    val small = MaterialTheme.typography.bodySmall
    // V1-109, V1-202: the song's name whole: under the title while it holds there on one line, else on its own, full width.
    var width by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    val beside = remember(details, small, width, measurer) { width == 0 || measurer.measure(details, small, softWrap = false, maxLines = 1).size.width <= width }
    // The largest letters leave the title no room for a whole word between the buttons: it goes under them.
    val name = tr("Tableau des pistes")
    val title = MaterialTheme.typography.titleMedium
    val titleBeside = remember(name, title, width, measurer) {
        val least = title.copy(fontSize = TITLE_LEAST)
        width == 0 || name.split(' ').all { measurer.measure(it, least, softWrap = false, maxLines = 1).size.width <= width } &&
            measurer.measure(name, least, constraints = androidx.compose.ui.unit.Constraints(maxWidth = width)).lineCount <= 2
    }
    val heading: @Composable (Modifier) -> Unit = { m ->
        Text(name, m, style = title, maxLines = 2, overflow = TextOverflow.Ellipsis, autoSize = com.pocketstudio.ui.WholeWordsAutoSize(TITLE_LEAST, title.fontSize))
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onClose, modifier = Modifier.onGloballyPositioned(onBack).testTag("board_close")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"))
        }
        Column(Modifier.weight(1f).onSizeChanged { width = it.width }) {
            if (titleBeside) heading(Modifier)
            if (beside && titleBeside) Text(details, style = small, color = Neon.TextSecondary)
        }
        TextButton(onClick = state::fit, enabled = state.zoomedIn, modifier = Modifier.testTag("board_fit")) { Text(tr("Tout voir")) }
        FilterChip(
            selected = state.magnet && grid != null,
            enabled = grid != null,
            onClick = { state.magnet = !state.magnet },
            label = { Text(tr("Aimant")) },
            colors = pillColors(),
            modifier = Modifier.testTag("board_magnet"),
        )
    }
    if (!titleBeside) heading(Modifier.padding(horizontal = 12.dp))
    if (!beside || !titleBeside) Text(details, style = small, color = Neon.TextSecondary, modifier = Modifier.padding(horizontal = 12.dp))
}

/** Bar numbers and beat ticks (seconds when the tempo is unknown); sliding it scrolls, pinching it zooms. */
@Composable
private fun BoardRuler(
    state: StemBoardView,
    fingers: BoardFingers,
    grid: BeatGrid?,
    work: State<StemBoardState>,
    modifier: Modifier,
) {
    val songHead = LocalBoardSongFrame.current
    val measurer = rememberTextMeasurer()
    val labelStyle = MonoStyle.copy(color = Neon.TextSecondary, fontSize = MaterialTheme.typography.labelSmall.fontSize)
    val tick = Neon.Outline
    val accent = Neon.Cyan
    val play = Neon.Acid
    val haptic = LocalHapticFeedback.current
    Spacer(
        modifier
            .testTag("board_ruler")
            .onSizeChanged { state.layout(it.width.toFloat()) }
            .boardGestures(state, fingers, stem = -1, snap = { null }, onLongPress = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) })
            .drawWithCache {
                // One measured label per bar (or second), made the first time it shows: none per frame.
                val count = if (grid != null) (state.frames / grid.bar).toInt() + 2 else (state.frames / BOARD_RATE).toInt() + 2
                val labels = arrayOfNulls<TextLayoutResult>(count.coerceIn(1, 100_000))
                fun label(i: Int, seconds: Boolean): TextLayoutResult? {
                    if (i !in labels.indices) return null
                    return labels[i] ?: measurer.measure(if (seconds) "%d:%02d".format(i / 60, i % 60) else i.toString(), labelStyle).also { labels[i] = it }
                }
                val minLabelPx = 36.dp.toPx()
                val minTickPx = 6.dp.toPx()
                val gap = 3.dp.toPx()
                onDrawBehind {
                    val fpp = state.framesPerPx
                    if (fpp <= 0.0) return@onDrawBehind
                    val h = size.height
                    if (grid != null) {
                        val barPx = (grid.bar / fpp).toFloat()
                        val beatPx = (grid.beat / fpp).toFloat()
                        val labelEvery = stepFor(barPx, minLabelPx)
                        if (beatPx >= minTickPx) {
                            var i = grid.firstBeatFrom(state.start)
                            while (true) {
                                val x = state.x(grid.beatFrame(i))
                                if (x > size.width) break
                                val bar = grid.barOpenedBy(i)
                                drawLine(tick, Offset(x, if (bar > 0) h * 0.35f else h * 0.7f), Offset(x, h), strokeWidth = 1.dp.toPx())
                                i++
                            }
                        }
                        val tickEvery = stepFor(barPx, minTickPx)
                        var b = Math.floorDiv(grid.firstBeatFrom(state.start), BeatGrid.BEATS_PER_BAR.toLong())
                        b = Math.floorDiv(b, tickEvery.toLong()) * tickEvery
                        while (true) {
                            val x = state.x(grid.beatFrame(b * BeatGrid.BEATS_PER_BAR))
                            if (x > size.width) break
                            if (x >= -1f && b >= 0) {
                                drawLine(tick, Offset(x, h * 0.35f), Offset(x, h), strokeWidth = 1.dp.toPx())
                                if (b % labelEvery == 0L) {
                                    label((b + 1).toInt(), seconds = false)?.let { drawText(it, topLeft = Offset(x + gap, 0f)) }
                                }
                            }
                            b += tickEvery
                        }
                    } else {
                        val secPx = (BOARD_RATE / fpp).toFloat()
                        val step = SECOND_STEPS.firstOrNull { it * secPx >= minLabelPx } ?: SECOND_STEPS.last()
                        var s = (state.start / BOARD_RATE).toLong() / step * step
                        while (true) {
                            val x = state.x(s.toDouble() * BOARD_RATE)
                            if (x > size.width) break
                            if (x >= -1f) {
                                drawLine(tick, Offset(x, h * 0.35f), Offset(x, h), strokeWidth = 1.dp.toPx())
                                label(s.toInt(), seconds = true)?.let { drawText(it, topLeft = Offset(x + gap, 0f)) }
                            }
                            s += step
                        }
                    }
                    if (state.hasSelection) {
                        val x0 = state.x(state.selStart).coerceAtLeast(0f)
                        val x1 = state.x(state.selEnd).coerceAtMost(size.width)
                        if (x1 > x0) drawRect(accent.copy(alpha = 0.55f), Offset(x0, h - 4.dp.toPx()), Size(x1 - x0, 4.dp.toPx()))
                    }
                    drawPlayHead(boardHead(work.value.playFrame, songHead.value), state, play)
                }
            },
    )
}

private val SECOND_STEPS = intArrayOf(1, 2, 5, 10, 15, 30, 60, 120, 300)

/** The smallest power of 2 of [unitPx] that is at least [minPx] wide. */
private fun stepFor(unitPx: Float, minPx: Float): Int {
    var k = 1
    while (k < (1 shl 20) && k * unitPx < minPx) k *= 2
    return k
}

/** The green line of what plays, with a soft glow, while a stretch is listened to. */
private fun DrawScope.drawPlayHead(frame: Long, state: StemBoardView, color: Color) {
    if (frame < 0) return
    val x = state.x(frame)
    if (x < 0f || x > size.width) return
    drawLine(color.copy(alpha = 0.25f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 6.dp.toPx())
    drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
}

/** A selection edge at [x]: a lit line and its handle, a pill with a soft glow. */
private fun DrawScope.drawHandle(x: Float, accent: Color, edgeWidth: Float, knobW: Float, knobH: Float) {
    if (x < -knobW || x > size.width + knobW) return
    val mid = size.height / 2
    drawLine(accent, Offset(x, 0f), Offset(x, size.height), strokeWidth = edgeWidth)
    drawCircle(accent.copy(alpha = 0.22f), radius = knobH * 0.62f, center = Offset(x, mid))
    drawRoundRect(accent, Offset(x - knobW / 2, mid - knobH / 2), Size(knobW, knobH), CornerRadius(knobW / 2))
    drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(x - 1f, mid - knobH * 0.3f), Size(2f, knobH * 0.6f), CornerRadius(1f))
}

/** One stem: its peaks as mountains in its colour, the beats behind, the selection and its handles on top. */
@Composable
private fun BoardTrack(
    stem: Int,
    label: String,
    color: Color,
    state: StemBoardView,
    fingers: BoardFingers,
    levels: BoardPeaks,
    grid: BeatGrid?,
    work: State<StemBoardState>,
    /** V1-226: silent in the mix (« Couper »): greyed, and said. */
    cut: Boolean,
    modifier: Modifier,
) {
    val curve = if (cut) Neon.TextSecondary.copy(alpha = 0.45f) else color
    val songHead = LocalBoardSongFrame.current
    val lane = Neon.SurfaceHigh.copy(alpha = 0.55f)
    val line = Neon.Outline
    val accent = Neon.Cyan
    val play = Neon.Acid
    val haptic = LocalHapticFeedback.current
    Box(modifier.semantics { contentDescription = label }) {
        Spacer(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .testTag("board_track_$stem")
                .boardGestures(
                    state, fingers, stem,
                    snap = { grid.takeIf { state.magnet } },
                    onLongPress = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                )
                .drawWithCache {
                    // Everything a frame needs is made here, once per size: drawing allocates nothing.
                    val column = max(1f, density)
                    val columns = (size.width / column).toInt() + 2
                    val heights = FloatArray(columns)
                    val path = Path()
                    val mountains = Brush.verticalGradient(0f to curve, 0.5f to curve.copy(alpha = curve.alpha * 0.28f), 1f to curve)
                    val veil = Brush.verticalGradient(listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.16f)))
                    val corner = CornerRadius(10.dp.toPx())
                    val margin = 6.dp.toPx()
                    val minBeatPx = 8.dp.toPx()
                    val minBarPx = 6.dp.toPx()
                    val edgeWidth = 2.dp.toPx()
                    val knobW = 10.dp.toPx()
                    val knobH = min(size.height * 0.5f, 34.dp.toPx())
                    val border = androidx.compose.ui.graphics.drawscope.Stroke(1f)
                    onDrawBehind {
                        drawRect(lane)
                        val fpp = state.framesPerPx
                        if (fpp <= 0.0) return@onDrawBehind
                        val mid = size.height / 2
                        // The beats behind (the bars brighter); only every few bars when zoomed out.
                        if (grid != null) {
                            val beatPx = (grid.beat / fpp).toFloat()
                            if (beatPx >= minBeatPx) {
                                var i = grid.firstBeatFrom(state.start)
                                while (true) {
                                    val x = state.x(grid.beatFrame(i))
                                    if (x > size.width) break
                                    val strong = grid.barOpenedBy(i) > 0
                                    drawLine(line.copy(alpha = if (strong) 0.45f else 0.16f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                                    i++
                                }
                            } else {
                                val every = stepFor(beatPx * BeatGrid.BEATS_PER_BAR, minBarPx)
                                var b = Math.floorDiv(grid.firstBeatFrom(state.start), BeatGrid.BEATS_PER_BAR.toLong())
                                b = Math.floorDiv(b, every.toLong()) * every
                                while (true) {
                                    val x = state.x(grid.beatFrame(b * BeatGrid.BEATS_PER_BAR))
                                    if (x > size.width) break
                                    if (x >= 0f) drawLine(line.copy(alpha = 0.30f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                                    b += every
                                }
                            }
                        }
                        // The selection's veil under the curve.
                        val selected = state.hasSelection && state.selStem == stem
                        val x0 = if (selected) state.x(state.selStart) else 0f
                        val x1 = if (selected) state.x(state.selEnd) else 0f
                        if (selected && x1 > 0f && x0 < size.width) {
                            drawRect(veil, Offset(max(0f, x0), 0f), Size(min(size.width, x1) - max(0f, x0), size.height))
                        }
                        // The mountains: the top edge from left to right, the bottom one back.
                        val peaks = if (levels.ready > stem) levels.of(stem) else null
                        if (peaks != null) {
                            val amp = (mid - margin) * levels.scale(stem)
                            val from = state.start.toLong()
                            peaks.fill(from, from + (columns * column * fpp).toLong(), heights)
                            path.rewind()
                            path.moveTo(0f, mid)
                            var c = 0
                            while (c < columns) {
                                val h = min(mid - margin, max(0.5f, heights[c] * amp))
                                heights[c] = h
                                path.lineTo(c * column, mid - h)
                                c++
                            }
                            c = columns - 1
                            while (c >= 0) {
                                path.lineTo(c * column, mid + heights[c])
                                c--
                            }
                            path.close()
                            drawPath(path, mountains)
                        } else {
                            drawLine(curve.copy(alpha = 0.4f), Offset(0f, mid), Offset(size.width, mid), strokeWidth = 1f)
                        }
                        // The edges and their two handles, lit.
                        if (selected) {
                            drawHandle(x0, accent, edgeWidth, knobW, knobH)
                            drawHandle(x1, accent, edgeWidth, knobW, knobH)
                        }
                        drawPlayHead(boardHead(work.value.playFrame, songHead.value), state, play)
                        drawRoundRect(line.copy(alpha = 0.35f), cornerRadius = corner, style = border)
                    }
                },
        )
        // V1-149: what loads is said beside the name, never over it.
        Row(
            Modifier.padding(start = 8.dp, top = 6.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.background(Neon.Surface.copy(alpha = 0.72f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(8.dp).background(curve, CircleShape))
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (cut) Neon.TextSecondary else Neon.TextPrimary)
                if (cut) Text(tr("coupée"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary, modifier = Modifier.testTag("board_cut_$stem"))
            }
            if (levels.ready <= stem) {
                val small = MaterialTheme.typography.bodySmall
                Text(
                    tr("Chargement des courbes…"), style = small, color = Neon.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(9.sp, small.fontSize), modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** What the finger is doing, decided from its first moves. */
private enum class Gesture { Tap, Slide, Page, TwoFingers, LongPress }

/** The fingers on the board as a whole: each curve only sees its own. */
private class BoardFingers {
    /** At least one is there. */
    var down by mutableStateOf(false)

    /** Two came: until every one lifts it is a pinch, and [boardPinch]'s alone. */
    var pinch = false
}

/**
 * Two fingers anywhere on the ruler and the curves, on the same one or not: pinch to zoom, move to scroll. Seen before
 * the curves see them; what the first finger had begun to choose goes back as it was (C18-remix-164). So it does when the
 * phone takes the gesture away (a call, its own edge gesture: S-42-7), which comes as every finger up, already consumed.
 */
private fun Modifier.boardPinch(state: StemBoardView, fingers: BoardFingers): Modifier =
    pointerInput(state, fingers) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            fingers.pinch = false
            fingers.down = true
            try {
                val stem = state.selStem
                val from = state.selStart
                val to = state.selEnd
                fun back() {
                    fingers.pinch = true
                    if (stem >= 0) state.select(stem, from, to) else state.clearSelection()
                }
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    if (!fingers.pinch && e.changes.count { it.pressed } > 1) back()
                    if (e.changes.none { it.pressed }) {
                        if (e.changes.any { it.isConsumed }) back()
                        break
                    }
                    if (fingers.pinch) transform(state, e)
                }
            } finally {
                fingers.down = false
            }
        }
    }

/**
 * The board's gestures. On a curve ([stem] >= 0): sliding chooses a stretch (or moves the handle
 * under the finger), a touch clears it, a long press then a slide scrolls; sliding up or down is
 * the page's, that scrolls (C18-remix-163), from the ruler too (S-42-6). On the ruler ([stem] -1): sliding sideways
 * scrolls the song. Two fingers: [boardPinch].
 */
private fun Modifier.boardGestures(state: StemBoardView, fingers: BoardFingers, stem: Int, snap: () -> BeatGrid?, onLongPress: () -> Unit): Modifier =
    pointerInput(state, fingers, stem) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            // The second finger, on another curve: no gesture of its own.
            if (fingers.pinch) return@awaitEachGesture
            val slop = viewConfiguration.touchSlop
            val edge = if (stem >= 0) state.edgeAt(stem, down.position.x, 24.dp.toPx()) else 0
            var lastX = down.position.x
            val gesture = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                var g: Gesture? = null
                while (g == null) {
                    val e = awaitPointerEvent()
                    val c = e.changes.firstOrNull { it.id == down.id }
                    if (c != null) lastX = c.position.x
                    g = when {
                        fingers.pinch -> Gesture.TwoFingers
                        c == null || !c.pressed -> Gesture.Tap
                        (c.position - down.position).getDistance() > slop -> {
                            val moved = c.position - down.position
                            // Left unconsumed, the page scrolls; sideways it is ours, the page never takes it.
                            if (abs(moved.y) > abs(moved.x)) Gesture.Page else Gesture.Slide.also { c.consume() }
                        }
                        else -> null
                    }
                }
                g
            } ?: Gesture.LongPress
            when {
                gesture == Gesture.TwoFingers || gesture == Gesture.Page -> Unit
                gesture == Gesture.Tap -> if (stem >= 0 && edge == 0) state.clearSelection()
                stem < 0 || (gesture == Gesture.LongPress && edge == 0) -> {
                    if (gesture == Gesture.LongPress) onLongPress()
                    pan(state, fingers, down.id)
                }
                edge != 0 -> {
                    val from = state.selStart
                    val to = state.selEnd
                    // C18-remix-175: a finger held still beside the handle has not moved it.
                    val still = if (gesture == Gesture.LongPress) slop else 0f
                    follow(fingers, down.id, lastX, down.position.x, still) { x ->
                        val r = BoardSelect.moveEdge(from, to, edge, state.frameAt(x), snap(), state.frames)
                        state.select(stem, r.first, r.last + 1)
                    }
                }
                else -> {
                    val anchor = state.frameAt(down.position.x)
                    follow(fingers, down.id, lastX, down.position.x, 0f) { x ->
                        val r = BoardSelect.drag(anchor, state.frameAt(x), snap(), state.frames)
                        state.select(stem, r.first, r.last + 1)
                    }
                }
            }
        }
    }

/**
 * Calls [move] with each position of pointer [id] (first with [x], or once it is [still] px away from [from]) until it
 * lifts or a second finger comes.
 */
private suspend fun AwaitPointerEventScope.follow(fingers: BoardFingers, id: PointerId, x: Float, from: Float, still: Float, move: (Float) -> Unit) {
    var moving = still <= 0f
    if (moving) move(x)
    while (true) {
        val e = awaitPointerEvent()
        if (fingers.pinch) return
        val c = e.changes.firstOrNull { it.id == id } ?: return
        if (!c.pressed) return
        if (!moving && abs(c.position.x - from) > still) moving = true
        if (moving && c.positionChanged()) move(c.position.x)
        c.consume()
    }
}

/** One finger scrolls the song until it lifts, or a second one comes. */
private suspend fun AwaitPointerEventScope.pan(state: StemBoardView, fingers: BoardFingers, id: PointerId) {
    while (true) {
        val e = awaitPointerEvent()
        if (fingers.pinch) return
        val c = e.changes.firstOrNull { it.id == id } ?: return
        if (!c.pressed) return
        val dx = c.position.x - c.previousPosition.x
        if (dx != 0f) state.scrollBy(dx)
        c.consume()
    }
}

/** Two fingers moved: pinching zooms around them, moving them scrolls. */
private fun transform(state: StemBoardView, e: PointerEvent) {
    val zoom = e.calculateZoom()
    val pan = e.calculatePan()
    val centroid = e.calculateCentroid(useCurrent = true)
    if (zoom != 1f && centroid.isSpecified) state.zoomBy(zoom, centroid.x)
    if (pan.x != 0f) state.scrollBy(pan.x)
    e.changes.forEach { if (it.positionChanged()) it.consume() }
}

/** Under the board: what to do with the chosen stretch, or how to choose one. */
@Composable
private fun BoardActionsBar(
    ui: StemBoardUi, state: StemBoardView, actions: StemBoardActions, work: State<StemBoardState>, hint: ScrollHintState?, onCut: ((Int) -> Unit)?,
    /** Where the fades are; then « Sur un pad » and its neighbours. */
    onFades: (LayoutCoordinates) -> Unit,
    onPlaces: (LayoutCoordinates) -> Unit,
) {
    // Each action is one of the things « ↓ N autres » counts, under the board on a phone.
    val item: @Composable (Modifier) -> Modifier = { m -> if (hint != null) m.scrollHintItem(hint) else m }
    val sel = state.selection(ui.setId)
    val playing by remember(work) { derivedStateOf { work.value.playing } }
    NeonCard(accent = if (sel != null) Neon.Cyan else Neon.Outline, modifier = Modifier.testTag("board_actions")) {
        if (sel == null) {
            // R8: one line while it fits at the smallest size (as HeldFx's title); two lines, words whole, past that.
            val gestures = tr("Glisse sur une courbe pour choisir. Deux doigts : zoom.")
            val style = MaterialTheme.typography.bodyMedium
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val measurer = rememberTextMeasurer()
                val oneLine = remember(gestures, style, constraints.maxWidth) {
                    measurer.measure(gestures, style.copy(fontSize = 11.sp), softWrap = false, maxLines = 1).size.width <= constraints.maxWidth
                }
                Text(
                    gestures, style = style, color = Neon.TextSecondary, maxLines = if (oneLine) 1 else 2, softWrap = !oneLine,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(11.sp, style.fontSize), overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("board_hint"),
                )
            }
        } else {
            val listening = playing?.sameStretch(sel) == true
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${StemStore.label(Demucs.STEMS[sel.stem])} · ${boardClock(sel.startFrame)} → ${boardClock(sel.endFrame)}",
                    style = MonoStyle, color = Neon.TextPrimary,
                    modifier = Modifier.weight(1f).testTag("board_selection"),
                )
                Button(
                    onClick = { if (listening) actions.stop() else actions.play(sel) },
                    modifier = item(Modifier).testTag("board_play"),
                ) {
                    Icon(if (listening) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                    Text(" " + if (listening) tr("Arrêter") else tr("Écouter"))
                }
            }
            FlowRow(
                Modifier.onGloballyPositioned(onFades),
                itemVerticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(tr("Fondu"), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
                listOf(BoardFade.Small to tr("Court"), BoardFade.Medium to tr("Moyen"), BoardFade.None to tr("Aucun")).forEach { (fade, name) ->
                    FilterChip(
                        selected = state.fade == fade, onClick = { state.fade = fade },
                        label = { Text(name) }, colors = pillColors(),
                        modifier = item(Modifier).testTag("board_fade_${fade.name.lowercase()}"),
                    )
                }
            }
            // V1-147: where in the song, asked first.
            var placing by remember { mutableStateOf<StemSelection?>(null) }
            placing?.let { chosen -> SongPlaceDialog(actions, listOf(chosen), onPick = { placing = null; actions.send(chosen, it) }, onDismiss = { placing = null }) }
            FlowRow(Modifier.onGloballyPositioned(onPlaces), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                // Audit remix 1215, W5: the cut screen's three words, in its order; then the two extra ways.
                // No « Garder dans ma bibliothèque »: every piece cut is already on the workshop's shelf.
                OutlinedButton(onClick = { actions.send(sel, StemDestination.Pad()) }, contentPadding = padding, modifier = item(Modifier).testTag("board_to_pad")) {
                    Text(tr("Sur un pad"))
                }
                OutlinedButton(onClick = { if (CutVisits.asksPlace(actions)) placing = sel else actions.send(sel, StemDestination.Track()) }, contentPadding = padding, modifier = item(Modifier).testTag("board_to_track")) {
                    Text(tr("Dans le morceau"))
                }
                OutlinedButton(onClick = { actions.send(sel, StemDestination.Live) }, contentPadding = padding, modifier = item(Modifier).testTag("board_to_live")) {
                    Text(tr("Dans le Live"))
                }
                // REV-196 (L23): « Sur un pad » takes the first free pad; this one lets the user choose it.
                OutlinedButton(onClick = { actions.send(sel, StemDestination.Pad(ask = true)) }, contentPadding = padding, modifier = item(Modifier).testTag("board_to_pad_pick")) {
                    Text(tr("Choisir le pad"))
                }
                OutlinedButton(onClick = { actions.send(sel, StemDestination.Instrument) }, contentPadding = padding, modifier = item(Modifier).testTag("board_to_instrument")) {
                    Text(tr("Instrument"))
                }
            }
        }
        if (sel == null || sel.stem == VOCALS_STEM) {
            OutlinedButton(onClick = { actions.chop(ui.setId, VOCALS_STEM, CHOP_MAX) }, modifier = item(Modifier.fillMaxWidth()).testTag("board_chop")) {
                Icon(Icons.Filled.ContentCut, contentDescription = null)
                Text(" " + tr("Découper la voix en phrases"))
            }
        }
        // Remix audit 1215, P6: the board and the cut screen were two doors off the Remix page, none between them.
        // The cut opens on the track looked at: the stretch chosen, else the one playing; Back comes back here.
        if (onCut != null) {
            OutlinedButton(
                onClick = { onCut(sel?.stem ?: playing?.takeIf { it.setId == ui.setId }?.stem ?: -1) },
                modifier = item(Modifier.fillMaxWidth()).testTag("board_cut"),
            ) {
                Icon(Icons.Filled.ContentCut, contentDescription = null)
                Text(" " + tr("Découper la chanson"))
            }
        }
    }
}

/**
 * T12-51, T12-57: what is being prepared, then what was done (or why not), until « OK ». Over the page that scrolls,
 * never in it: it was the last line under a dozen actions, out of sight on every phone (V1-077: where, [AnswerPlace]). « Voir » goes where the
 * piece went: the song's timeline ([onSee]) the Live ([onLive]) or the kit's pads ([onDrums]). A text over [room] scrolls, and
 * « ↓ » beside its buttons says it goes on and takes one there (S-planche-2); its buttons never leave.
 */
@Composable
private fun BoardAnswer(
    actions: StemBoardActions, work: State<StemBoardState>, room: androidx.compose.ui.unit.Dp, onSee: (() -> Unit)?, onLive: (() -> Unit)?, onDrums: (() -> Unit)?,
    modifier: Modifier,
) {
    val busy by remember(work) { derivedStateOf { work.value.busy } }
    val message by remember(work) { derivedStateOf { work.value.message } }
    // V1-120: the same « Voir » as the cut screen's.
    val go by remember(work, actions, onSee, onLive, onDrums) { derivedStateOf { whereToSee(actions, work.value, onSee, onLive, onDrums) } }
    if (busy == null && message == null) return
    // A touch on it does nothing to what it covers.
    NeonCard(accent = Neon.Cyan, modifier = modifier.testTag("board_answer").pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } }) {
        busy?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("board_busy")) }
        message?.let { said ->
            val scroll = remember(said) { androidx.compose.foundation.ScrollState(0) }
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val overflows by remember(scroll) { derivedStateOf { scroll.maxValue in 1 until Int.MAX_VALUE } }
            // Its place stays once the end is read: the words do not wrap anew under the eye.
            val more: @Composable () -> Unit = {
                if (overflows) Box(Modifier.width(40.dp)) {
                    if (scroll.canScrollForward) IconButton(
                        onClick = { scope.launch { scroll.animateScrollTo(scroll.value + (scroll.viewportSize * 3 / 4).coerceAtLeast(1)) } },
                        modifier = Modifier.testTag("board_message_more"),
                    ) { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = tr("La suite"), tint = Neon.Cyan) }
                }
            }
            val text: @Composable (Modifier) -> Unit = { m ->
                Box(m.heightIn(max = room).verticalScroll(scroll)) {
                    Text(said, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("board_message"))
                }
            }
            val ok: @Composable () -> Unit = {
                TextButton(onClick = actions::dismissMessage, modifier = Modifier.testTag("board_message_ok")) { Text(tr("OK")) }
            }
            val see = go
            if (see == null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    text(Modifier.weight(1f))
                    more()
                    ok()
                }
            } else {
                // Two buttons beside the text left it a third of a phone: nine short lines at a large text size.
                // The weight measures the buttons first: at 200 % on a short board the text gives way, not « Voir » and « OK ».
                // No gap of the card's between the two: on a short page it is half a line of the text.
                Column(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                    text(Modifier.fillMaxWidth().weight(1f, fill = false))
                    Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        more()
                        TextButton(onClick = { actions.dismissMessage(); see() }, modifier = Modifier.testTag("board_message_see")) { Text(tr("Voir")) }
                        ok()
                    }
                }
            }
        }
    }
}
