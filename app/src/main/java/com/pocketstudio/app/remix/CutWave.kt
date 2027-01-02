package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/*
 * Lot C (n° 24): the curves of « Découper la chanson » (mockup docs/maquettes/decoupe-deux.png):
 * the whole stem small with the part shown framed, then that part big, each piece in its colour
 * with its number, the cut lines and their handles, the orange play head; a cut moved by a finger
 * shows a magnifier with its time and whether it sits on the beat. « Un bout » (Benjamin,
 * 2026-11-04: « propre et sans fioriture ») draws none of that: the stem, the one piece lit in the
 * stem's colour between its two bars « Début » and « Fin » (big handles), the rest dimmed.
 */

/**
 * The pieces' colours, in turn (1 yellow, 2 blue, 3 red, 4 turquoise, 5 violet, 6 cyan). Lot REMIX-RETOUCHES, R4: none
 * looks like a stem chip (SoundLooks' Voix, Batterie, Basse, Reste), and no two neighbours in the three-wide grid, side
 * by side or one above the other, share a hue.
 */
val PIECE_COLORS = listOf(
    Color(0xFFFDD835), Color(0xFF3D5AFE), Color(0xFFE53935), Color(0xFF1DE9B6), Color(0xFFD500F9), Color(0xFF00ACC1),
)

fun pieceColor(i: Int): Color = PIECE_COLORS[((i % PIECE_COLORS.size) + PIECE_COLORS.size) % PIECE_COLORS.size]

/** The piece of [pieces] (in time order) holding [frame], -1 when none: a binary search, no allocation. */
internal fun pieceIndexAt(pieces: List<CutPiece>, frame: Long): Int {
    var lo = 0
    var hi = pieces.size - 1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        val p = pieces[mid]
        when {
            frame < p.start -> hi = mid - 1
            frame >= p.end -> lo = mid + 1
            else -> return mid
        }
    }
    return -1
}

/**
 * S-46-3: a finger that went up or down first is the page's (C18-remix-169), when there is a page to move: true once the
 * page took this event of finger [id] (told in its last pass), false while nobody wants it.
 */
private suspend fun AwaitPointerEventScope.pageTook(id: PointerId): Boolean =
    awaitPointerEvent(PointerEventPass.Final).changes.firstOrNull { it.id == id }?.isConsumed ?: true

/** The whole stem, small, the part shown framed: a touch or a slide brings that part of the song into view. */
@Composable
internal fun CutOverview(model: CutModel, view: StemBoardView, levels: BoardPeaks, modifier: Modifier) {
    val muted = Neon.TextSecondary.copy(alpha = 0.55f)
    val accent = Neon.Cyan
    val lane = Neon.SurfaceHigh.copy(alpha = 0.55f)
    Spacer(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .testTag("cut_overview")
            .pointerInput(view) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun center(x: Float) {
                        if (size.width <= 0 || view.framesPerPx <= 0.0) return
                        val frame = x / size.width * view.frames
                        val wanted = frame - view.width * view.framesPerPx / 2
                        view.scrollBy(-((wanted - view.start) / view.framesPerPx).toFloat())
                    }
                    // C18-remix-169: a finger going up or down moves the page, not the song: it is told from its first steps.
                    var sliding = false
                    var upright = false
                    while (true) {
                        val e = awaitPointerEvent()
                        val c = e.changes.firstOrNull { it.id == down.id } ?: break
                        if (!c.pressed) {
                            if (!sliding && !upright && !c.isConsumed) center(down.position.x)
                            break
                        }
                        if (c.isConsumed) break
                        if (!sliding) {
                            val went = c.position - down.position
                            if (went.getDistance() <= viewConfiguration.touchSlop) continue
                            // Upright: the page's; where no page moves, a slanted slide is the song's all the same.
                            upright = upright || abs(went.y) > abs(went.x)
                            if (upright && pageTook(down.id)) break
                            if (upright && abs(went.x) <= viewConfiguration.touchSlop) continue
                            sliding = true
                        }
                        if (c.positionChanged()) center(c.position.x)
                        c.consume()
                    }
                }
            }
            .drawWithCache {
                val columns = max(1, (size.width / max(1f, density)).toInt())
                val heights = FloatArray(columns)
                val column = size.width / columns
                onDrawBehind {
                    drawRect(lane)
                    val stem = model.stem
                    val peaks = if (levels.ready > stem) levels.of(stem) else null
                    val mid = size.height / 2
                    if (peaks != null) {
                        peaks.fill(0L, peaks.frames, heights)
                        val scale = levels.scale(stem)
                        for (c in 0 until columns) {
                            val h = max(0.5f, min(mid, heights[c] * scale * mid))
                            drawLine(muted, Offset(c * column, mid - h), Offset(c * column, mid + h), strokeWidth = max(1f, column * 0.7f))
                        }
                    }
                    // « Un bout », in the stem's colour.
                    val sp = if (model.single) model.span else null
                    if (sp != null && view.frames > 0) {
                        val a = (sp.start.toDouble() / view.frames * size.width).toFloat()
                        val z = (sp.end.toDouble() / view.frames * size.width).toFloat()
                        drawRect(cutStemColor(stem).copy(alpha = 0.7f), Offset(a, 0f), Size(max(2f, z - a), size.height))
                    }
                    // The part shown, framed and lit.
                    if (view.frames > 0 && view.framesPerPx > 0) {
                        val x0 = (view.start / view.frames * size.width).toFloat()
                        val x1 = ((view.start + view.width * view.framesPerPx) / view.frames * size.width).toFloat()
                        drawRect(accent.copy(alpha = 0.18f), Offset(x0, 0f), Size(max(2f, x1 - x0), size.height))
                        drawRect(accent, Offset(x0, 0f), Size(max(2f, x1 - x0), size.height), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                    }
                }
            },
    )
}

/**
 * The part of the stem shown, big: each piece in its colour with its number on top, the cut lines
 * and their handles below, the orange play head ([CutModel.cursor]) and the green one of what is
 * heard. A touch moves the play head; a finger on a cut line moves it (magnet, magnifier); a slide
 * elsewhere scrolls; two fingers zoom.
 */
@Composable
internal fun CutZoom(
    model: CutModel,
    view: StemBoardView,
    levels: BoardPeaks,
    work: State<StemBoardState>,
    onTouched: () -> Unit,
    modifier: Modifier,
    onLetGo: (end: Boolean) -> Unit = {},
) {
    val measurer = rememberTextMeasurer()
    val lane = Neon.SurfaceHigh.copy(alpha = 0.55f)
    val grey = Neon.TextSecondary.copy(alpha = 0.35f)
    val head = Neon.Cyan
    val play = Neon.Acid
    val numberStyle = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    val rulerStyle = MonoStyle.copy(color = Neon.TextSecondary, fontSize = 11.sp)
    val tick = Neon.Outline
    val grid = remember(model.bpm, model.firstBeat) { BeatGrid.of(model.bpm, model.firstBeat / BOARD_RATE.toDouble(), BOARD_RATE) }
    Box(modifier) {
        Spacer(
            Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(10.dp))
                .testTag("cut_wave")
                .onSizeChanged { view.layout(it.width.toFloat()) }
                .pointerInput(model, view) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val slop = viewConfiguration.touchSlop
                        // A small zone, and only a line standing alone in it (see [CutModel.beginMove]):
                        // the whole song cut every bar leaves the touches to the play head and the pinch.
                        val grab = ((if (model.single) SPAN_GRAB else CUT_GRAB).toPx() * view.framesPerPx).toLong()
                        val grabbing = model.beginMove(view.frameAt(down.position.x), grab)
                        if (grabbing) onTouched()
                        var moved = false
                        var upright = false
                        var lastX = down.position.x
                        val edgeZone = EDGE_ZONE.toPx()
                        val edgeStep = EDGE_STEP.toPx()
                        // A bar held near an edge of the curve: the song scrolls under it, the bar follows.
                        fun pushAtEdge() {
                            val push = when {
                                lastX < edgeZone -> (edgeZone - lastX) / edgeZone
                                lastX > size.width - edgeZone -> -(lastX - (size.width - edgeZone)) / edgeZone
                                else -> 0f
                            }
                            if (push == 0f) return
                            view.scrollBy(push.coerceIn(-1f, 1f) * edgeStep)
                            model.moveTo(view.frameAt(lastX))
                        }
                        var letGo: Boolean? = null
                        try {
                            while (true) {
                                val held = grabbing && moved
                                val e = if (held) withTimeoutOrNull(EDGE_TICK_MS) { awaitPointerEvent() } else awaitPointerEvent()
                                if (e == null) {
                                    pushAtEdge()
                                    continue
                                }
                                if (e.changes.count { it.pressed } > 1) {
                                    // A second finger: the pinch wins, and a cut the first one had begun to move goes
                                    // back where it was (C18-remix-170: zooming never changes the cuts).
                                    model.cancelMove()
                                    zoomAndScroll(view)
                                    return@awaitEachGesture
                                }
                                val c = e.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                                if (!c.pressed) {
                                    // A stroke up or down nobody took is no touch either.
                                    if (upright && !moved) {
                                        model.cancelMove()
                                        return@awaitEachGesture
                                    }
                                    break
                                }
                                if (!moved) {
                                    val went = c.position - down.position
                                    if (went.getDistance() > slop) {
                                        // C18-remix-169: a finger going up or down is the page's, on a line too.
                                        upright = upright || abs(went.y) > abs(went.x)
                                        if (upright && pageTook(down.id)) {
                                            model.cancelMove()
                                            return@awaitEachGesture
                                        }
                                        // S-46-3: where no page moves, a slanted stroke is taken as a flat one.
                                        moved = !upright || abs(went.x) > slop
                                    }
                                }
                                if (moved) {
                                    if (grabbing) {
                                        lastX = c.position.x
                                        if (c.positionChanged()) model.moveTo(view.frameAt(c.position.x))
                                        pushAtEdge()
                                    } else {
                                        val dx = c.position.x - c.previousPosition.x
                                        if (dx != 0f) view.scrollBy(dx)
                                    }
                                    c.consume()
                                }
                            }
                        } finally {
                            letGo = model.endMove()
                        }
                        letGo?.let(onLetGo)
                        if (!moved) {
                            onTouched()
                            val at = view.frameAt(down.position.x)
                            // A touch on a piece's number (the band on top of the curve) ticks it or unticks it and leaves
                            // the play head (round 3, zone 1, n° 9). A touch on the curve's body places the play head and
                            // ticks nothing (V1-158, C18-remix-107). Near a line too, the number wins
                            // over the line it is beside (C18-remix-156); « Un bout » has no numbers.
                            val onNumber = (!grabbing || !model.single) && down.position.y < PIECE_NUMBER_ZONE.toPx()
                            if (!onNumber || !model.touchPiece(at)) model.cursor = at
                        }
                    }
                }
                .drawWithCache {
                    val column = max(1f, density)
                    val columns = (size.width / column).toInt() + 2
                    val heights = FloatArray(columns)
                    val labels = arrayOfNulls<TextLayoutResult>(com.pocketstudio.model.Cuts.MAX_PIECES + 1)
                    fun label(n: Int): TextLayoutResult? = if (n !in labels.indices) null
                    else labels[n] ?: measurer.measure(n.toString(), numberStyle).also { labels[n] = it }
                    val margin = 26.dp.toPx()
                    val bottom = 22.dp.toPx()
                    val lineW = 2.dp.toPx()
                    val knob = 7.dp.toPx()
                    val badge = 10.dp.toPx()
                    val tri = Path()
                    val barW = 2.5f.dp.toPx()
                    val handleW = 20.dp.toPx()
                    val handleH = 56.dp.toPx()
                    val edge = 6.dp.toPx()
                    val ruler = RULER.toPx()
                    // « Un bout »'s ruler: one measured bar number per bar, made the first time it shows.
                    val barLabels = arrayOfNulls<TextLayoutResult>(if (grid != null) ((model.frames / grid.bar).toInt() + 2).coerceIn(1, 100_000) else 0)
                    fun barLabel(n: Int): TextLayoutResult? = if (n !in barLabels.indices) null
                    else barLabels[n] ?: measurer.measure(n.toString(), rulerStyle).also { barLabels[n] = it }
                    val minLabel = 32.dp.toPx()
                    val minTick = 6.dp.toPx()
                    val hair = 1.dp.toPx()
                    onDrawBehind {
                        drawRect(lane)
                        val fpp = view.framesPerPx
                        if (fpp <= 0.0) return@onDrawBehind
                        val pieces = model.pieces
                        val stem = model.stem
                        if (model.single) {
                            // « Un bout »: a ruler of bars and beats on top (what the magnet sticks to), the
                            // stem under it, its one piece lit between the two bars, the rest dimmed.
                            val sp = model.span
                            val color = cutStemColor(stem)
                            val a = sp?.let { view.x(it.start) } ?: 0f
                            val z = sp?.let { view.x(it.end) } ?: 0f
                            if (sp != null && z > 0f && a < size.width) {
                                drawRect(color.copy(alpha = 0.14f), Offset(max(0f, a), ruler), Size(min(size.width, z) - max(0f, a), size.height - ruler))
                            }
                            if (grid != null) drawBarRuler(view, grid, ruler, tick, hair, minLabel, minTick, ::barLabel)
                            val peaks = if (levels.ready > stem) levels.of(stem) else null
                            val mid = (size.height + ruler) / 2
                            val amp = (size.height - ruler) / 2 - edge * 2
                            if (peaks != null) {
                                val from = view.start.toLong()
                                peaks.fill(from, from + (columns * column * fpp).toLong(), heights)
                                val scale = levels.scale(stem)
                                var c = 0
                                while (c < columns) {
                                    val x = c * column
                                    val f = view.frameAt(x)
                                    val h = max(0.5f, min(amp, heights[c] * scale * amp))
                                    drawLine(if (sp != null && f in sp) color else grey, Offset(x, mid - h), Offset(x, mid + h), strokeWidth = column)
                                    c++
                                }
                            }
                            if (sp != null) {
                                // Outside the piece: a veil; the piece edged by a fine line top and bottom.
                                if (a > 0f) drawRect(DIM, Offset(0f, ruler), Size(min(a, size.width), size.height - ruler))
                                if (z < size.width) drawRect(DIM, Offset(max(0f, z), ruler), Size(size.width - max(0f, z), size.height - ruler))
                                val l = max(0f, a)
                                val r = min(size.width, z)
                                if (r > l) {
                                    val edgeLine = Color.White.copy(alpha = 0.45f)
                                    drawLine(edgeLine, Offset(l, ruler + hair), Offset(r, ruler + hair), strokeWidth = 1.5f * hair)
                                    drawLine(edgeLine, Offset(l, size.height - hair), Offset(r, size.height - hair), strokeWidth = 1.5f * hair)
                                }
                                drawSpanBar(a, outward = -1f, barW, handleW, handleH, ruler)
                                drawSpanBar(z, outward = 1f, barW, handleW, handleH, ruler)
                            }
                        } else {
                        // Each piece's ground, in its colour. Tour 6, seat B a #A7: a chosen piece is marked clearly — a
                        // bright band of its colour framed on both sides — not only a small number, so a touched voice piece
                        // reads at once as the one picked.
                        pieces.forEachIndexed { i, p ->
                            val x0 = view.x(p.start)
                            val x1 = view.x(p.end)
                            if (x1 < 0f || x0 > size.width) return@forEachIndexed
                            val ticked = i in model.chosen
                            val l = max(0f, x0)
                            val w = min(size.width, x1) - l
                            drawRect(pieceColor(i).copy(alpha = if (ticked) 0.42f else 0.16f), Offset(l, 0f), Size(w, size.height))
                            if (ticked) drawRect(pieceColor(i), Offset(l, 0f), Size(w, size.height), style = androidx.compose.ui.graphics.drawscope.Stroke(2f * hair))
                        }
                        // The curve: each column in its piece's colour, grey outside the pieces.
                        val peaks = if (levels.ready > stem) levels.of(stem) else null
                        val mid = (size.height - bottom + margin) / 2
                        val amp = (size.height - bottom - margin) / 2
                        if (peaks != null) {
                            val from = view.start.toLong()
                            peaks.fill(from, from + (columns * column * fpp).toLong(), heights)
                            val scale = levels.scale(stem)
                            var c = 0
                            while (c < columns) {
                                val x = c * column
                                val i = pieceIndexAt(pieces, view.frameAt(x))
                                val h = max(0.5f, min(amp, heights[c] * scale * amp))
                                drawLine(if (i >= 0) pieceColor(i) else grey, Offset(x, mid - h), Offset(x, mid + h), strokeWidth = column)
                                c++
                            }
                        }
                        // The cut lines, their handles below, the numbers on top.
                        var lastEnd = Long.MIN_VALUE
                        pieces.forEachIndexed { i, p ->
                            val x0 = view.x(p.start)
                            val x1 = view.x(p.end)
                            if (p.start != lastEnd) drawCutLine(x0, lineW, knob, bottom)
                            drawCutLine(x1, lineW, knob, bottom)
                            lastEnd = p.end
                            val cx = (max(0f, x0) + min(size.width, x1)) / 2
                            if (x1 - x0 > badge * 2.2f && cx in 0f..size.width) {
                                // A piece chosen: its number filled with its colour (the touch on it is the tick).
                                val ticked = i in model.chosen
                                drawCircle(if (ticked) pieceColor(i) else Color(0xCC111318), badge, Offset(cx, margin / 2 + 2f))
                                if (ticked) drawCircle(Color.White, badge, Offset(cx, margin / 2 + 2f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f * hair))
                                label(i + 1)?.let { drawText(it, topLeft = Offset(cx - it.size.width / 2f, margin / 2 + 2f - it.size.height / 2f)) }
                            }
                            if (p.loop && x1 - x0 > badge * 4) {
                                drawCircle(Color.White.copy(alpha = 0.85f), 3.dp.toPx(), Offset(x0 + badge, margin / 2 + 2f))
                            }
                        }
                        }
                        // The play head the tools act at: an orange line, a small triangle on top.
                        // CMA-07: under « Un bout »'s ruler, whose numbers it hid.
                        val top = if (model.single) ruler else 0f
                        val hx = view.x(model.cursor)
                        if (hx in 0f..size.width) {
                            drawLine(head, Offset(hx, top), Offset(hx, if (model.single) size.height else size.height - bottom), strokeWidth = lineW)
                            tri.rewind()
                            tri.moveTo(hx - 7.dp.toPx(), top)
                            tri.lineTo(hx + 7.dp.toPx(), top)
                            tri.lineTo(hx, top + 9.dp.toPx())
                            tri.close()
                            drawPath(tri, head)
                        }
                        // What is heard now, green.
                        val heard = work.value.playing?.takeIf { it.stem == stem }?.let { work.value.playFrame } ?: -1L
                        if (heard >= 0) {
                            val px = view.x(heard)
                            if (px in 0f..size.width) {
                                // A dark edge first: the green line reads on the voice's green too.
                                drawLine(Color(0xCC0B0C10), Offset(px, 0f), Offset(px, size.height), strokeWidth = 5.dp.toPx())
                                drawLine(play, Offset(px, 0f), Offset(px, size.height), strokeWidth = lineW)
                            }
                        }
                    }
                },
        )
        if (model.single) model.span?.let { sp ->
            SpanBarNode(model, view, end = false, at = sp.start)
            SpanBarNode(model, view, end = true, at = sp.end)
        }
        else PieceNumberNodes(model, view)
        model.movedTo?.let { at -> CutMagnifier(model, view, levels, at, Modifier.align(Alignment.TopStart)) }
    }
}

/** Outside « Un bout »: the song dimmed. */
private val DIM = Color(0x8C0B0C10)

/**
 * The colour of stem [stem] (0 drums, 1 bass, 2 other, 3 voice), as its chip's dot. Lot REMIX-RETOUCHES, R3: the board's
 * own (SoundLooks), so the Voix and the Batterie wear one colour on both screens.
 */
internal fun cutStemColor(stem: Int): Color = stemColor(com.pocketstudio.separation.Demucs.STEMS[stem.coerceIn(0, 3)])

/**
 * A bar of « Un bout » at [x]: white, under the ruler, its grip tab outside the piece ([outward] -1
 * left for « Début », +1 right for « Fin »), so that it never hides the attack being placed.
 */
private fun DrawScope.drawSpanBar(x: Float, outward: Float, width: Float, handleW: Float, handleH: Float, top: Float) {
    if (x < -handleW || x > size.width + handleW) return
    drawLine(Color.White, Offset(x, top), Offset(x, size.height), strokeWidth = width)
    val left = if (outward < 0) x - handleW + width / 2 else x - width / 2
    val y = top + (size.height - top - handleH) / 2
    drawRoundRect(Color.White, Offset(left, y), Size(handleW, handleH), androidx.compose.ui.geometry.CornerRadius(handleW / 3))
    val grip = Color(0xFF4B5160)
    val cx = left + handleW / 2
    val g = handleW * 0.16f
    for (dx in listOf(-g, g)) drawLine(grip, Offset(cx + dx, y + handleH * 0.3f), Offset(cx + dx, y + handleH * 0.7f), strokeWidth = width * 0.6f)
}

/**
 * « Un bout »'s ruler, [height] tall on top of the curve: the bar numbers (every 2, 4… when they
 * would touch), a tick on each beat once they are [minTick] apart, a faint line down each bar.
 */
private fun DrawScope.drawBarRuler(
    view: StemBoardView, grid: BeatGrid, height: Float, tick: Color, hair: Float, minLabel: Float, minTick: Float,
    label: (Int) -> TextLayoutResult?,
) {
    val fpp = view.framesPerPx
    val barPx = (grid.bar / fpp).toFloat()
    val beatPx = (grid.beat / fpp).toFloat()
    var every = 1
    while (every < (1 shl 16) && every * barPx < minLabel) every *= 2
    var i = grid.firstBeatFrom(view.start).coerceAtLeast(0L)
    i -= i % BeatGrid.BEATS_PER_BAR
    while (true) {
        val x = view.x(grid.beatFrame(i))
        if (x > size.width) break
        val bar = grid.barOpenedBy(i)
        if (bar > 0) {
            val big = (bar - 1) % every == 0
            if (big || barPx >= minTick) {
                drawLine(tick, Offset(x, height * 0.45f), Offset(x, height), strokeWidth = hair)
                drawLine(Color.White.copy(alpha = 0.07f), Offset(x, height), Offset(x, size.height), strokeWidth = hair)
            }
            if (big) label(bar)?.let { drawText(it, topLeft = Offset(x + 5 * hair, 0f)) }
        } else if (beatPx >= minTick) {
            drawLine(tick, Offset(x, height * 0.75f), Offset(x, height), strokeWidth = hair)
        }
        i += if (beatPx >= minTick) 1 else BeatGrid.BEATS_PER_BAR.toLong()
    }
}

/** « Un bout »'s ruler on top of the curve. */
internal val RULER = 18.dp

/** A bar held this near an edge of the curve scrolls the song, at most [EDGE_STEP] each [EDGE_TICK_MS]. */
private val EDGE_ZONE = 32.dp

/**
 * The band on top of the curve where the pieces' numbers are: a touch there ticks the piece (round 3 review); below it, a
 * touch places the play head only. Wider than the numbers' row (26 dp) for a finger.
 */
internal val PIECE_NUMBER_ZONE = 40.dp
private val EDGE_STEP = 10.dp
private const val EDGE_TICK_MS = 16L

/**
 * TalkBack's « Début du bout » (or « Fin du bout », [end]): a 48 dp node over the bar at frame
 * [at], its time said, moved one beat at a time by its custom actions (the finger drags the bar on
 * the curve underneath: this node takes no touch).
 */
@Composable
private fun SpanBarNode(model: CutModel, view: StemBoardView, end: Boolean, at: Long) {
    val name = if (end) tr("Fin du bout") else tr("Début du bout")
    val later = if (model.hasGrid) tr("Avancer d'un temps") else tr("Avancer un peu")
    val earlier = if (model.hasGrid) tr("Reculer d'un temps") else tr("Reculer un peu")
    Box(
        Modifier
            .layout { measurable, constraints ->
                val w = SPAN_NODE.roundToPx()
                val placeable = measurable.measure(constraints.copy(minWidth = w, maxWidth = w))
                // The node sits outside the piece, over its handle.
                val bar = view.x(at)
                val left = (if (end) bar - w / 4f else bar - w + w / 4f).toInt()
                layout(constraints.maxWidth, placeable.height) { placeable.place(IntOffset(left, 0)) }
            }
            .fillMaxHeight()
            .semantics {
                contentDescription = name
                stateDescription = cutClock(at)
                customActions = listOf(
                    CustomAccessibilityAction(later) { model.nudgeSpan(end, 1) },
                    CustomAccessibilityAction(earlier) { model.nudgeSpan(end, -1) },
                )
            }
            .testTag(if (end) "cut_span_end" else "cut_span_start"),
    )
}

/**
 * Lot F51, SONS-10: each number drawn over the curve (same rule as the drawing: the piece wide enough for its badge,
 * its middle on screen) is a node for TalkBack: « Bout N », ticked or not, a double tap ticks it. Placed over the
 * badge, 48 dp; it takes no touch (the finger's touch on the number is the curve's, underneath).
 */
@Composable
private fun PieceNumberNodes(model: CutModel, view: StemBoardView) {
    val badge = with(androidx.compose.ui.platform.LocalDensity.current) { 10.dp.toPx() }
    // Only which pieces show a number recomposes; where each sits is read at layout (a pan moves them, no recomposition).
    val shown by remember(model, view) {
        androidx.compose.runtime.derivedStateOf {
            if (view.width <= 0f || view.framesPerPx <= 0.0) emptyList()
            else model.pieces.indices.filter { i -> numberShown(model.pieces[i], view, badge) }
        }
    }
    val chosen = model.chosen
    for (i in shown) key(i) {
        val ticked = i in chosen
        Box(
            Modifier
                .layout { measurable, constraints ->
                    val w = SPAN_NODE.roundToPx()
                    val placeable = measurable.measure(constraints.copy(minWidth = w, maxWidth = w, minHeight = w, maxHeight = w))
                    val p = model.pieces.getOrNull(i)
                    val cx = if (p == null) -w.toFloat() else numberCentre(p, view)
                    layout(constraints.maxWidth, w) { placeable.place(IntOffset((cx - w / 2f).toInt(), 0)) }
                }
                .semantics {
                    contentDescription = tr("Bout %d", i + 1)
                    role = androidx.compose.ui.semantics.Role.Checkbox
                    toggleableState = androidx.compose.ui.state.ToggleableState(ticked)
                    onClick { model.toggleChosen(i); true }
                }
                .testTag("cut_wave_piece_$i"),
        )
    }
}

/** Where piece [p]'s number is drawn across the curve (as in the drawing). */
private fun numberCentre(p: CutPiece, view: StemBoardView): Float = (max(0f, view.x(p.start)) + min(view.width, view.x(p.end))) / 2

/** Whether piece [p] gets its number on the curve (as in the drawing: wide enough, its middle on screen). */
private fun numberShown(p: CutPiece, view: StemBoardView, badge: Float): Boolean =
    view.x(p.end) - view.x(p.start) > badge * 2.2f && numberCentre(p, view) in 0f..view.width

/** TalkBack's node over a bar of « Un bout ». */
private val SPAN_NODE = 48.dp

/** « Un bout »: each side of a bar, the zone a finger grabs it in (48 dp in all). */
internal val SPAN_GRAB = 24.dp

/** A cut line at [x]: white, with its round handle at the bottom. */
private fun DrawScope.drawCutLine(x: Float, width: Float, knob: Float, bottom: Float) {
    if (x < -knob || x > size.width + knob) return
    drawLine(Color.White.copy(alpha = 0.9f), Offset(x, 0f), Offset(x, size.height - bottom / 2), strokeWidth = width)
    drawCircle(Color.White, knob, Offset(x, size.height - bottom / 2))
    drawCircle(Color(0xFF6B7280), knob * 0.45f, Offset(x, size.height - bottom / 2))
}

/** The magnifier over a moved cut: a few hundredths of a second around it, its time, « sur le temps ». */
@Composable
private fun CutMagnifier(model: CutModel, view: StemBoardView, levels: BoardPeaks, at: Long, modifier: Modifier) {
    val accent = Neon.Cyan
    val widthDp = 200.dp
    val x = view.x(at)
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier
            .offsetX(x, widthDp)
            .width(widthDp)
            .clip(shape)
            .background(Color(0xFF15171C))
            .border(2.dp, accent, shape)
            .padding(6.dp)
            .testTag("cut_magnifier"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(
            Modifier.fillMaxWidth().height(56.dp).drawWithCache {
                val columns = max(1, (size.width / (3.dp.toPx())).toInt())
                val heights = FloatArray(columns)
                val col = size.width / columns
                onDrawBehind {
                    val span = MAGNIFIER_FRAMES
                    val from = at - span / 2
                    val peaks = if (levels.ready > model.stem) levels.of(model.stem) else null
                    val mid = size.height / 2
                    if (peaks != null) {
                        peaks.fill(from, from + span, heights)
                        val scale = levels.scale(model.stem)
                        for (c in 0 until columns) {
                            val f = from + span * c / columns
                            val i = pieceIndexAt(model.pieces, f)
                            val h = max(1f, min(mid, heights[c] * scale * mid))
                            val sp = model.span
                            val tint = when {
                                model.single -> if (sp != null && f in sp) cutStemColor(model.stem) else Color.Gray
                                i >= 0 -> pieceColor(i)
                                else -> Color.Gray
                            }
                            drawLine(tint, Offset(c * col + col / 2, mid - h), Offset(c * col + col / 2, mid + h), strokeWidth = col * 0.75f)
                        }
                    }
                    drawLine(Color.White, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), strokeWidth = 2.dp.toPx())
                }
            },
        )
        val where = if (model.onBeat(at)) " · " + tr("sur le temps") else ""
        Text(
            cutClock(at) + where,
            style = MonoStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize, fontWeight = FontWeight.Bold),
            color = accent,
            modifier = Modifier.padding(top = 2.dp).testTag("cut_magnifier_time"),
        )
    }
}

/** Frames shown across the magnifier: 0.3 s. */
private const val MAGNIFIER_FRAMES = BOARD_RATE * 3L / 10

/** The magnifier centred over [x] px of the curve, never past its edges. */
private fun Modifier.offsetX(x: Float, width: androidx.compose.ui.unit.Dp): Modifier =
    this.then(Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = 0))
        val w = width.roundToPx()
        val left = (x - w / 2f).toInt().coerceIn(0, max(0, constraints.maxWidth - w))
        layout(constraints.maxWidth, placeable.height) { placeable.place(IntOffset(left, 0)) }
    })

/** "0:28.46": a time in the song, to the hundredth (the magnifier). */
fun cutClock(frames: Long, rate: Int = BOARD_RATE): String {
    val hundredths = (frames * 100 + rate / 2) / rate
    val s = hundredths / 100
    return "%d:%02d.%02d".format(s / 60, s % 60, hundredths % 100)
}

/** Each side of a cut line, the zone a finger grabs it in. */
internal val CUT_GRAB = 12.dp

/** Two fingers: pinch zooms around them, moving them scrolls; until every finger lifts. */
private suspend fun AwaitPointerEventScope.zoomAndScroll(view: StemBoardView) {
    while (true) {
        val e = awaitPointerEvent()
        if (e.changes.none { it.pressed }) return
        val zoom = e.calculateZoom()
        val pan = e.calculatePan()
        val centroid = e.calculateCentroid(useCurrent = true)
        if (zoom != 1f && centroid.isSpecified) view.zoomBy(zoom, centroid.x)
        if (pan.x != 0f) view.scrollBy(pan.x)
        e.changes.forEach { if (it.positionChanged()) it.consume() }
    }
}
