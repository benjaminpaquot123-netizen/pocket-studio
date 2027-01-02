package com.pocketstudio.app.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.relocation.bringIntoView
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Phase 36: where the main controls of the screen shown are, by name, for the « ? » that labels
 * the screen and for the missions that point at a control. Each control says it is there with
 * [spot]; the positions are plain fields (a scroll costs nothing) and become state only while an
 * overlay reads them ([watching]).
 */
class SpotRegistry {
    internal class Spot(val owner: Any, val rect: Rect, val label: String?)

    internal val spots = HashMap<String, Spot>()

    /** Bumped when a spot moves while [watching]: the overlays redraw. */
    internal val version: MutableIntState = mutableIntStateOf(0)

    var watching by mutableStateOf(false)

    /**
     * n° 19: the top (window pixels) of what covers the bottom of the screen during a tuto (its
     * panel); [Float.MAX_VALUE]: nothing. A control revealed is scrolled above it, never under it.
     */
    var coverTop: Float = Float.MAX_VALUE

    /** T18-14, V2-154: how many [revealTargets] and [SpotNode.reveal] are still scrolling: whoever places the page after one waits for it. */
    internal var revealing: Int = 0

    /** The window's height in pixels (0: not known yet). */
    var windowHeight: Float = 0f

    /** The room a revealed control needs under it: what the cover hides of the window, and a margin. */
    internal fun roomBelow(margin: Float): Float =
        if (windowHeight <= 0f || coverTop >= windowHeight) margin else windowHeight - coverTop + margin

    /**
     * n° 19–20: why the first of [ids] that is there cannot be seen (null: it can): not on the screen
     * (in a folded card, not composed), outside the window, or under the tuto's panel.
     */
    fun hidden(ids: List<String>): String? {
        val rect = ids.firstNotNullOfOrNull { find(it) } ?: return "absent (carte repliée ou pas à l'écran)"
        if (windowHeight > 0f && (rect.top < 0f || rect.bottom > windowHeight + 1f)) return "hors écran ($rect)"
        // n° 34: its top scrolled under what stays fixed over the page (« Partie : A »), when it would fit whole between that
        // and the panel (a mixer's strip or a whole card taller than the room shows a part of itself, as it must).
        val node = ids.firstNotNullOfOrNull { id -> spots[id]?.takeIf { it.rect.width > 1f && it.rect.height > 1f }?.owner as? SpotNode }
        val room = minOf(coverTop, if (windowHeight > 0f) windowHeight else Float.MAX_VALUE) - rect.top
        if (node != null && rect.top > node.windowTop + 2f && node.fullHeight + node.fadePx <= room) return "coupé en haut, sous l'en-tête ($rect, haut à ${node.windowTop})"
        if (rect.center.y > coverTop) return "sous le panneau du tuto ($rect, panneau à $coverTop)"
        return null
    }

    internal fun put(id: String, owner: Any, rect: Rect, label: String?) {
        val old = spots[id]
        if (old != null && old.owner === owner && old.rect == rect && old.label == label) return
        spots[id] = Spot(owner, rect, label)
        if (watching) version.intValue++
    }

    internal fun remove(id: String, owner: Any) {
        if (spots[id]?.owner === owner) {
            spots.remove(id)
            if (watching) version.intValue++
        }
    }

    /**
     * Audit final: control [id] (a prefix with « * ») scrolled into view when it is on the screen's page but
     * out of sight; false when no such control is there (yet).
     */
    fun reveal(id: String, withHead: Boolean = true): Boolean {
        val match = if (id.endsWith("*")) spots.entries.firstOrNull { it.key.startsWith(id.dropLast(1)) }?.value else spots[id]
        val node = match?.owner as? SpotNode ?: return false
        // What it names to keep in sight with it, above it (the drum grid's bar pages and tuto line over its cells).
        val tops = if (!withHead) emptyList() else node.revealFrom.mapNotNull { (spots[it]?.owner as? SpotNode)?.windowTop }.filter { it < node.windowTop }
        val above = maxOf(tops.minOrNull()?.let { node.windowTop - it } ?: 0f, node.roomAbovePx)
        // Lot rouges3: the nearest of them (the tuto's line right over the cells), what a very big font keeps with the first row.
        val near = tops.maxOrNull()?.let { node.windowTop - it } ?: 0f
        node.reveal(roomBelow(REVEAL_MARGIN_PX), above, near)
        return true
    }

    /**
     * Tour 9, T22: [targets] in the order a reveal tries them. Those that keep others of [targets] in sight with them
     * ([Modifier.spot]'s revealFrom: a step's two knobs) come first, the lowest on the screen first, so the others,
     * above it, come along (Plaits draws « Résonance » over « Coupure »); any other order is kept as it is.
     */
    fun revealOrder(targets: List<String>): List<String> {
        val linked = targets.mapNotNull { id -> (spots[id]?.owner as? SpotNode)?.takeIf { n -> n.revealFrom.any { it in targets } }?.let { id to it.windowTop } }
        if (linked.isEmpty()) return targets
        val first = linked.sortedByDescending { it.second }.map { it.first }
        return first + targets.filter { it !in first }
    }

    /** Where control [id] is in the window (null: not on the screen). A [id] ending with « * » matches a prefix. */
    fun find(id: String): Rect? = shown(id)?.rect

    /** The words of control [id] (as [find] takes it); null: not on the screen, or without a name of its own. */
    fun labelOf(id: String): String? = shown(id)?.label?.takeIf { it.isNotBlank() }

    private fun shown(id: String): Spot? {
        val match = if (id.endsWith("*")) spots.entries.firstOrNull { it.key.startsWith(id.dropLast(1)) }?.value else spots[id]
        return match?.takeIf { it.rect.width > 1f && it.rect.height > 1f }
    }

    /** The labelled controls on the screen now, with their words. */
    fun labelled(): List<Pair<Rect, String>> = labelledById().map { it.second to it.third }

    /** [labelled] with each control's id. */
    fun labelledById(): List<Triple<String, Rect, String>> =
        spots.entries.mapNotNull { (id, s) -> s.label?.let { l -> s.rect.takeIf { it.width > 1f && it.height > 1f }?.let { Triple(id, it, l) } } }
}

val LocalSpots = staticCompositionLocalOf<SpotRegistry?> { null }

/**
 * This control is [id] for the missions, and [label] (a few words, already translated) in the
 * « ? » labels of the screen. Does nothing outside the app's registry (tests, previews).
 */
fun Modifier.spot(id: String, label: String? = null, revealFrom: List<String> = emptyList(), roomAbove: androidx.compose.ui.unit.Dp = 0.dp, leastShown: androidx.compose.ui.unit.Dp = 0.dp): Modifier =
    this then SpotElement(id, label, revealFrom, roomAbove, leastShown)

/** [spot] as a modifier node: it reads the registry where it is attached and leaves it when detached. */
private data class SpotElement(val id: String, val label: String?, val revealFrom: List<String>, val roomAbove: androidx.compose.ui.unit.Dp, val leastShown: androidx.compose.ui.unit.Dp) :
    androidx.compose.ui.node.ModifierNodeElement<SpotNode>() {
    override fun create() = SpotNode(id, label, revealFrom, roomAbove, leastShown)
    override fun update(node: SpotNode) {
        if (node.id != id) node.leave()
        node.id = id
        node.label = label
        node.revealFrom = revealFrom
        node.roomAbove = roomAbove
        node.leastShown = leastShown
    }
}

/**
 * [revealFrom]: the spots above this one that a reveal keeps in sight with it (from the highest of
 * those there), when the screen has room for both; else from them down, as far as it goes.
 */
internal class SpotNode(
    var id: String, var label: String?, var revealFrom: List<String> = emptyList(),
    /** Room a reveal keeps free over it (the song's add buttons: the part an add puts right above them). */
    var roomAbove: androidx.compose.ui.unit.Dp = 0.dp,
    /** How much of the control's top a very big font still shows over the tuto's panel; [roomAbove] gives way for it. */
    var leastShown: androidx.compose.ui.unit.Dp = 0.dp,
) : Modifier.Node(),
    androidx.compose.ui.node.GlobalPositionAwareModifierNode,
    androidx.compose.ui.node.CompositionLocalConsumerModifierNode {
    private var registry: SpotRegistry? = null
    private var width = 0f
    private var height = 0f

    /** Its top in the window, not cut by what scrolls around it (its rect is). */
    internal var windowTop = 0f

    /** Its whole height (its rect shows only what is not scrolled away). */
    internal val fullHeight: Float get() = height

    /** [REVEAL_TOP] in pixels: what a reveal keeps free over it. */
    internal val fadePx: Float get() = if (isAttached) with(currentValueOf(androidx.compose.ui.platform.LocalDensity)) { REVEAL_TOP.toPx() } else 0f

    /** [roomAbove] in pixels. */
    internal val roomAbovePx: Float get() = if (isAttached) with(currentValueOf(androidx.compose.ui.platform.LocalDensity)) { roomAbove.toPx() } else 0f

    /** [leastShown] in pixels. */
    internal val leastShownPx: Float get() = if (isAttached) with(currentValueOf(androidx.compose.ui.platform.LocalDensity)) { leastShown.toPx() } else 0f

    override fun onGloballyPositioned(coordinates: androidx.compose.ui.layout.LayoutCoordinates) {
        width = coordinates.size.width.toFloat()
        height = coordinates.size.height.toFloat()
        windowTop = coordinates.positionInWindow().y
        val r = registry ?: currentValueOf(LocalSpots)?.also { registry = it } ?: return
        r.put(id, this, coordinates.boundsInWindow(), label)
    }

    fun leave() {
        registry?.remove(id, this)
    }

    /**
     * Scrolled into view by whatever scrolls around it, with [below] pixels free under it (above the
     * tuto's panel) and [above] pixels over it in sight too. Too tall for the screen, its top goes
     * first (what is above it, then itself): A1, the tuto's « Mesure 2 · 3 cases → » went off the top.
     */
    fun reveal(below: Float = 0f, above: Float = 0f, near: Float = above) {
        if (isAttached) coroutineScope.launch {
            val counted = registry
            counted?.let { it.revealing++ }
            runCatching {
                if (width > 0f && height > 0f) {
                    // Audit ultra round 1, n° 34 (seat A b, 200 %): the room asked for (what is above, the tuto's panel
                    // below) taller than the page left it where it was, its first row half under « Partie : A » and in the
                    // page's fading top: then the control itself, whole, under the fade (its top first when it is taller).
                    val fade = with(currentValueOf(androidx.compose.ui.platform.LocalDensity)) { REVEAL_TOP.toPx() }
                    // INST-1 (MS-4, T4BarPagesInSightTest): a room asked taller than the page was left as it stood, so
                    // where the view ended hung on where the page started. The head named above (the bar pages) first.
                    if (above > 0f) bringIntoView { Rect(0f, -above - fade, width, -above + 1f) }
                    bringIntoView { Rect(0f, -above - fade, width, height + below) }
                    bringIntoView { Rect(0f, -fade, width, height) }
                    // Tour 5, chantier 4 (TutoBigFontTest): with the phone's font very big there is no room for both; what is
                    // named above it (the tuto's line, « Rumble · Encore 4 cases ») comes back in sight with the control's
                    // first row: the line says what to do there. A no-op whenever both fit.
                    // Lot rouges3 (T9PanelTargetTest, ch. 12 fill, Japanese at 200 % on 360 dp): from the highest of them (the bar
                    // pages on two rows, then the line) the room asked was taller than the page's room left over the panel; the
                    // view kept its top and the cells went back under the panel. Only the nearest one ([near], the line).
                    if (near > 0f && currentValueOf(androidx.compose.ui.platform.LocalDensity).fontScale >= BIG_FONT) {
                        bringIntoView { Rect(0f, -near, width, minOf(height, 1f)) }
                    }
                    // Round 5 (lot « bloquants »): coming back up from a control far below (the tutorials' Swing, under the
                    // drum grid), the grid stayed with its top under « Partie : A »: its top line brought in last.
                    androidx.compose.runtime.withFrameNanos { }
                    val shown = registry?.find(id)
                    if (shown != null && shown.top > windowTop + 2f) bringIntoView { Rect(0f, -fade, width, minOf(height, 1f)) }
                    // Tour 9, T27 (a knob in the low room over the tuto's panel, phone at 130 %): with the fade and the margin
                    // kept, its foot (the slider) stayed under the panel though it fits whole over it; then whole, its foot
                    // right on the panel's top (part of it in the page's fade). A no-op when it is not cut by the panel or
                    // taller than the room over it.
                    val r = registry
                    val now = r?.find(id)
                    if (r != null && now != null && r.windowHeight > 0f && r.coverTop < r.windowHeight && now.bottom < windowTop + height - 1f &&
                        now.bottom >= r.coverTop - 1f && height <= r.coverTop - (now.top - fade)
                    ) bringIntoView { Rect(0f, 0f, width, height + (r.windowHeight - r.coverTop)) }
                    // Tour 9, series 4, T3 (ch. 12, phone360 over the tuto's panel): the song's add buttons, taller than the room,
                    // came with their top on the page's edge; the part an add puts right above them could not show while they
                    // stayed under the finger. The room asked over it ([roomAbove]) comes first then. A no-op without it.
                    val room = roomAbovePx
                    if (room > 0f) bringIntoView { Rect(0f, -room - fade, width, minOf(height, 1f)) }
                    // C18T-53, V1-114 (seat of ch. 9, 200 %): the whole help sentence kept over the add buttons left « + B ·
                    // Intro » under the panel. With a very big font the room over them gives way, by what is missing only.
                    val least = minOf(leastShownPx, height)
                    if (least > 0f && currentValueOf(androidx.compose.ui.platform.LocalDensity).fontScale >= BIG_FONT) {
                        // Never further: where the page's own bottom is, is not known here (asked down to the window's, it went
                        // 300 px too far and took « Ajouter : » away, T9F034): a room grown by what is still missing each time.
                        androidx.compose.runtime.withFrameNanos { }
                        var asked = (r?.find(id)?.bottom ?: windowTop) - windowTop
                        for (go in 1..LEAST_TRIES) {
                            val missing = if (r != null && r.windowHeight > 0f && r.coverTop < r.windowHeight) windowTop + least - r.coverTop else 0f
                            if (missing <= 0f) break
                            asked += missing
                            bringIntoView { Rect(0f, 0f, width, asked) }
                            androidx.compose.runtime.withFrameNanos { }
                        }
                    }
                } else bringIntoView()
            }
            counted?.let { it.revealing-- }
        }
    }

    override fun onDetach() {
        leave()
        registry = null
    }
}

/** How many times at most a reveal scrolls a bit more for [SpotNode.leastShown] to clear the tuto's panel. */
private const val LEAST_TRIES = 24

/** How many steps a « ? » label may slide each way along a side of its control. */
private const val SLIDES = 6

/** How many orders the « ? » labels are placed in, the best one kept. */
private const val ORDERS = 6

/** How many widths are tried between a « ? » label's widest and its narrowest. */
private const val WIDTHS = 12

/** How thick the stroke from a « ? » label to its control is. */
private val LINE = 2.dp

/** The shortest way from label [l] to control [r]: a point of the edge of each. */
private fun linkBetween(l: Rect, r: Rect): Pair<Offset, Offset> {
    // On one axis: the middle of what they share, else the two sides that face each other.
    fun axis(a0: Float, a1: Float, b0: Float, b1: Float): Pair<Float, Float> {
        val from = max(a0, b0)
        val to = min(a1, b1)
        return if (from <= to) (from + to).div(2f).let { it to it } else if (a1 < b0) a1 to b0 else a0 to b1
    }
    val (lx, rx) = axis(l.left, l.right, r.left, r.right)
    val (ly, ry) = axis(l.top, l.bottom, r.top, r.bottom)
    return Offset(lx, ly) to Offset(rx, ry)
}

/** Does the stroke [from]–[to] pass over [r]? */
private fun crosses(from: Offset, to: Offset, r: Rect): Boolean = (0..STROKE_POINTS).any { r.contains(from + (to - from) * (it / STROKE_POINTS.toFloat())) }

private const val STROKE_POINTS = 24

/** How far from its control a « ? » label is first looked a place for. */
private val REACH = 130.dp

/** How often, and with how many places each, the labels tied from afar are brought closer. */
private const val ROUNDS = 2
private const val TRIES = 80

/** What a label lying whole on another labelled control is worth in distance: it goes that much further out rather. */
private val OVER = 60.dp

/** The part of another labelled control a label may cover and still count as beside its own: its corner. */
private const val CORNER = 0.13f

/** The « ? » of the help strip. */
private const val HELP_BUTTON = "help_labels_button"

/**
 * « ? qui étiquette l'écran »: a label next to each main control of the screen shown, over a
 * light veil. Touches go through to the screen (the veil and the labels take none); « Masquer
 * les étiquettes » and the « ? » itself hide them.
 */
@Composable
fun HelpLabelsOverlay(registry: SpotRegistry, hide: () -> Unit, reportBug: (() -> Unit)? = null) {
    DisposableEffect(registry) {
        registry.watching = true
        onDispose { registry.watching = false }
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    // Read: the overlay follows the controls (a scroll, a rotation).
    registry.version.intValue
    val withIds = registry.labelledById().filter { (_, r, _) -> r.top >= origin.y - 1f }
    val items = withIds.map { it.second to it.third }
    val ids = withIds.associate { (id, r, l) -> (r to l) to id }
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }.testTag("help_labels")) {
        Canvas(Modifier.fillMaxSize()) { drawRect(Color.Black.copy(alpha = 0.38f)) }
        // Lot 2 (audit 35): the labels never sit on another control (« Mes projets » was on the
        // tempo), never off the screen, and « Masquer » / « Signaler un bug » go to the bottom, just
        // above the bar of the spaces, rather than over the middle of the screen.
        // The bar of the spaces is a row: at least three « tab_ » on one line (the rail, lying down, is a column).
        val bottomBarTop = registry.spots.entries
            .filter { (id, s) -> id.startsWith("tab_") && s.rect.width > 1f }
            .groupBy { (it.value.rect.top - origin.y).roundToInt() / 4 }
            .filterValues { it.size >= 3 }
            .map { (_, row) -> row.minOf { it.value.rect.top } - origin.y }
        // Every control on the screen, labelled or not (the « ? » itself): a label stays off them.
        val allSpots = registry.spots.entries.filter { it.value.rect.width > 1f && it.value.rect.height > 1f }
            .map { it.key to it.value.rect.translate(-origin.x, -origin.y) }
        val sorted = remember(items) { items.sortedWith(compareBy({ it.first.top }, { it.first.left })) }
        // Each label's stroke (none: it touches its control), written by the layout, read by the drawing that follows it.
        val lines = remember(sorted) { sorted.map { mutableStateOf<Pair<Offset, Offset>?>(null) } }
        val amber = Neon.Amber
        Layout(
            content = {
                // T17-80: the frames are laid out with the labels, so that a control is framed only when its words are there.
                sorted.forEach { item ->
                    Box(Modifier.border(2.dp, Neon.Amber, RoundedCornerShape(10.dp)).testTag("help_frame_" + (ids[item] ?: "")))
                }
                // T12-75: the stroke from a label to its control, where no room is left right beside it.
                sorted.forEachIndexed { i, item ->
                    Canvas(Modifier.testTag("help_line_" + (ids[item] ?: ""))) {
                        lines[i].value?.let { (from, to) ->
                            val corner = Offset(min(from.x, to.x), min(from.y, to.y)) - Offset(LINE.toPx() / 2f, LINE.toPx() / 2f)
                            drawLine(amber, from - corner, to - corner, strokeWidth = LINE.toPx())
                        }
                    }
                }
                sorted.forEach { item ->
                    Text(
                        item.second, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Black,
                        // T17-80: as many lines as its words take (a narrow shape is taller): never ended by « … ».
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.testTag("help_label_" + (ids[item] ?: "")).widthIn(max = 150.dp)
                            .background(Neon.Amber, RoundedCornerShape(8.dp)).padding(horizontal = 5.dp, vertical = 3.dp),
                    )
                }
                // The way out (and « Signaler un bug », where help is looked for), last.
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("help_labels_actions")) {
                    Text(
                        tr("Masquer les étiquettes"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.OnAccent,
                        maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.widthIn(max = 200.dp).background(Neon.Cyan, RoundedCornerShape(20.dp)).clickable(onClick = hide)
                            .padding(horizontal = 14.dp, vertical = 10.dp).testTag("help_labels_hide"),
                    )
                    if (reportBug != null) {
                        Text(
                            "🐞 " + tr("Signaler un bug"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary,
                            maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.widthIn(max = 200.dp).background(Neon.Surface, RoundedCornerShape(20.dp)).border(1.dp, Neon.Amber, RoundedCornerShape(20.dp))
                                .clickable(onClick = { hide(); reportBug() }).padding(horizontal = 14.dp, vertical = 10.dp).testTag("help_labels_bug"),
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
            val loose = Constraints(maxWidth = constraints.maxWidth, maxHeight = constraints.maxHeight)
            val frames = sorted.mapIndexed { i, (r, _) -> measurables[i].measure(Constraints.fixed(r.width.roundToInt(), r.height.roundToInt())) }
            val texts = measurables.subList(2 * sorted.size, measurables.size - 1)
            // A label's shapes: its words on as few lines as they take, then the narrowest of each number of lines more,
            // down to its longest word (a tab, a small button).
            val shapes = texts.map { t ->
                fun shape(w: Int) = Size(w.toFloat(), t.minIntrinsicHeight(w).toFloat())
                val wide = min(t.maxIntrinsicWidth(Constraints.Infinity), 150.dp.roundToPx())
                val narrow = min(t.minIntrinsicWidth(Constraints.Infinity) + 1, wide)
                (0..WIDTHS).map { shape(wide - (wide - narrow) * it / WIDTHS) }.groupBy { it.height }.values.map { same -> same.minBy { it.width } }
            }
            val chips = measurables.last().measure(loose)
            val width = constraints.maxWidth.toFloat()
            val height = constraints.maxHeight.toFloat()
            val margin = 8.dp.toPx()
            // Above the bottom bar when it is at the bottom (upright), else at the screen's bottom.
            val barTop = bottomBarTop.filter { it > height / 2f }.minOrNull()
            // A line of labels' room left between them and the bar: the bar's own labels go above it.
            val labelRoom = if (barTop != null) (shapes.maxOfOrNull { it.first().height } ?: 0f) + 2 * margin else 0f
            val chipsBottom = ((barTop ?: height) - margin - labelRoom).coerceAtLeast(chips.height.toFloat())
            // Small controls (not a whole screen's grid) the chips should not cover; with no bar (lying
            // down), the bottom place that covers the least of them: middle, right or left.
            val small = allSpots.map { it.second }.filter { it.width * it.height < width * height * 0.2f }
            fun covered(c: Rect) = small.sumOf { o -> o.intersect(c).let { if (it.width > 0f && it.height > 0f) (it.width * it.height).toDouble() else 0.0 } }
            val chipsTop = chipsBottom - chips.height
            val chipsAt = listOf((width - chips.width) / 2f, width - margin - chips.width, margin)
                .map { x -> Rect(x, chipsTop, x + chips.width, chipsBottom) }
                .let { places -> if (barTop != null) places.first() else places.minBy(::covered) }
            val controls = sorted.map { it.first.translate(-origin.x, -origin.y) }
            val ownIds = sorted.map { ids[it] }
            // The unlabelled controls too (the « ? »): kept clear like the others.
            val unlabelled = allSpots.filter { (id, _) -> id !in ownIds }
            val others = unlabelled.map { it.second }
            val gap = 4.dp.toPx()
            fun onScreen(c: Rect) = c.left >= 0f && c.top >= 0f && c.right <= width && c.bottom <= height
            // The places of label [i] right beside its control, the best first.
            fun beside(i: Int): List<Rect> = shapes[i].flatMap { (w, h) ->
                val r = controls[i]
                // Sideways a label may slide to stay on the screen, never up or down.
                fun at(x: Float, y: Float): Rect {
                    val left = x.coerceIn(0f, max(0f, width - w))
                    return Rect(left.roundToInt().toFloat(), y.roundToInt().toFloat(), left.roundToInt() + w, y.roundToInt() + h)
                }
                // T12-75 (tour 17: « Speel af » 93 px under ▶): it slides along the four sides of its control, still touching it.
                val slides = (1..SLIDES).flatMap { listOf(it, -it) }.map { it / SLIDES.toFloat() }
                listOf(
                    at(r.center.x - w / 2f, r.bottom + gap),
                    at(r.center.x - w / 2f, r.top - gap - h),
                    at(r.left, r.bottom + gap),
                    at(r.right - w, r.bottom + gap),
                    at(r.right + gap, r.center.y - h / 2f),
                    at(r.left - gap - w, r.center.y - h / 2f),
                    at(r.left, r.top - gap - h),
                    at(r.right - w, r.top - gap - h),
                    at(r.right + gap, r.bottom + gap),
                    at(r.left - gap - w, r.bottom + gap),
                    at(r.right + gap, r.top - gap - h),
                    at(r.left - gap - w, r.top - gap - h),
                ) + slides.flatMap { k ->
                    val x = r.center.x - w / 2f + k * (r.width + w) / 2f
                    val y = r.center.y - h / 2f + k * (r.height + h) / 2f
                    listOf(at(x, r.bottom + gap), at(x, r.top - gap - h), at(r.right + gap, y), at(r.left - gap - w, y))
                }
            }
            fun apart(i: Int, c: Rect) = linkBetween(c, controls[i]).let { (from, to) -> (to - from).getDistance() }
            // What a place costs: its distance, and how much of the label lies on other labelled controls (it would seem to name them).
            fun price(i: Int, c: Rect): Float {
                var over = 0f
                var ends = 0
                controls.forEachIndexed { j, o ->
                    if (j != i && o.overlaps(c)) {
                        val hidden = o.intersect(c).let { it.width * it.height }
                        over += hidden
                        // More than a corner of a small button (REC beside « Mes projets »): another place first.
                        if (hidden > CORNER * o.width * o.height) ends++
                        // A wide bar's words start at its end (the Guide's): a label there only when nowhere else will do.
                        val edge = o.height * 0.3f - 3.dp.toPx()
                        if (o.width > 3 * o.height && c.bottom > o.top + edge && c.top < o.bottom - edge) ends++
                    }
                }
                return apart(i, c) + OVER.toPx() * (over / (c.width * c.height) + ends)
            }
            // Further out, the nearest first: the places [reach] around the control (null: the whole screen), a few dp apart.
            fun further(i: Int, reach: Float?): List<Rect> = shapes[i].flatMap { (w, h) ->
                val area = Rect(0f, 0f, width, height).let { if (reach == null) it else it.intersect(controls[i].inflate(reach)) }
                val stepY = min(8.dp.toPx(), max(6.dp.toPx(), h / 3f)) // Fine enough for a tall label to find the one gap it fits in.
                val stepX = max(6.dp.toPx(), w / 6f)
                (0..((area.height - h) / stepY).toInt()).flatMap { row ->
                    (0..((area.width - w) / stepX).toInt()).map { col -> Rect(area.left + col * stepX, area.top + row * stepY, area.left + col * stepX + w, area.top + row * stepY + h) }
                }
            }.map { it.translate(it.left.roundToInt() - it.left, it.top.roundToInt() - it.top) }
            // Else over a corner of another control at most: never on its middle, where its icon or word is.
            fun middle(o: Rect) = o.deflate(max(0f, min(o.width, o.height) * 0.3f - 3.dp.toPx()))
            val middles = controls.map(::middle)
            // The « ? » that shows and hides the labels: kept whole.
            val otherMiddles = unlabelled.map { (id, r) -> if (id == HELP_BUTTON) r else middle(r) }
            // On the screen, never on what it names (sliding sideways to stay on the screen may bring it back over it).
            fun fits(i: Int, c: Rect) = onScreen(c) && !c.deflate(1f).overlaps(controls[i]) && !chipsAt.overlaps(c) &&
                middles.indices.none { j -> j != i && middles[j].overlaps(c) } && otherMiddles.none { it.overlaps(c) }
            // Free: over no other control at all.
            fun free(i: Int, c: Rect) = controls.indices.none { j -> j != i && controls[j].overlaps(c) } && others.none { it.overlaps(c) }
            // T12-75: a place beside the control, even over another's corner, before a free one further out.
            val near = texts.indices.map { i -> beside(i).filter { fits(i, it) }.partition { free(i, it) }.let { (a, b) -> a + b.sortedBy { c -> price(i, c) } } }
            // Else further out, tied to its control by a stroke that crosses no other label.
            val around = texts.indices.map { i -> lazy(LazyThreadSafetyMode.NONE) { (near[i] + further(i, REACH.toPx()).filter { fits(i, it) }).map { it to price(i, it) }.sortedBy { it.second }.map { it.first } } }
            val anywhere = texts.indices.map { i -> lazy(LazyThreadSafetyMode.NONE) { further(i, null).filter { fits(i, it) }.sortedBy { apart(i, it) } } }
            fun nearest(i: Int, taken: Array<Rect?>, places: List<Rect> = around[i].value): Rect? {
                val open = places.asSequence().filter { c -> taken.none { it?.overlaps(c) == true } }
                return open.firstOrNull { c -> linkBetween(c, controls[i]).let { (from, to) -> taken.none { it != null && crosses(from, to, it) } } } ?: open.firstOrNull()
            }
            // The labels [first] choose before the others, then the one with the fewest places left (the bar's tabs, a corner's
            // button: audit ultra round 3, n° 34, « Volumes »).
            fun placed(first: List<Int>): Array<Rect?> {
                val at = arrayOfNulls<Rect>(texts.size)
                val left = texts.indices.associateWithTo(HashMap()) { near[it] }
                while (left.isNotEmpty()) {
                    val i = first.firstOrNull { it in left } ?: left.keys.minWith(compareBy({ left.getValue(it).size }, { it }))
                    val spot = left.remove(i)!!.firstOrNull() ?: continue
                    at[i] = spot
                    left.keys.toList().forEach { j -> left[j] = left.getValue(j).filter { !it.overlaps(spot) } }
                }
                for (i in first + (at.indices - first.toSet())) if (at[i] == null) at[i] = nearest(i, at) ?: nearest(i, at, anywhere[i].value)
                return at
            }
            fun cost(at: Array<Rect?>) = at.indices.sumOf { i -> at[i]?.let { c -> price(i, c).let { (it * it).toDouble() } } ?: 1e9 }
            fun far(at: Array<Rect?>) = at.indices.filter { j -> at[j].let { it == null || price(j, it) > 2 * gap } }.sortedByDescending { j -> at[j]?.let { price(j, it) } ?: Float.MAX_VALUE }
            // The worst off chooses first the next time (« Plus » lying down: the Guide's label sat in its only place); the best try is kept.
            var spots = placed(emptyList())
            var tried = spots
            val first = ArrayDeque<Int>()
            for (turn in 1 until ORDERS) {
                val worst = far(tried).firstOrNull { it !in first } ?: break
                first.addFirst(worst)
                tried = placed(first)
                if (cost(tried) < cost(spots)) spots = tried
            }
            // The last ones placed went far: closer, when the labels in the way find other places without losing more.
            repeat(ROUNDS) {
                for (i in far(spots)) {
                    val now = spots[i]?.let { price(i, it) } ?: Float.MAX_VALUE
                    var best = cost(spots)
                    val missing = spots[i] == null // A full screen (a font of 130 %): the whole of it is searched, for this label and those it moves.
                    // The nearest places, then some further out, evenly spread (a full screen: every near one may cost another label its own).
                    val closer = if (missing) around[i].value + anywhere[i].value else around[i].value.takeWhile { price(i, it) < now }
                    val spread = closer.drop(TRIES).let { rest -> rest.filterIndexed { k, _ -> k % (rest.size / TRIES + 1) == 0 } }
                    for (c in closer.take(TRIES) + spread) {
                        val moved = spots.copyOf().also { it[i] = c }
                        val inTheWay = spots.indices.filter { j -> j != i && spots[j]?.overlaps(c) == true }
                        inTheWay.forEach { moved[it] = null }
                        inTheWay.sortedBy { around[it].value.size }.forEach { moved[it] = nearest(it, moved) ?: if (missing) nearest(it, moved, anywhere[it].value) else null }
                        val total = cost(moved)
                        if (total < best) {
                            best = total
                            moved.copyInto(spots)
                        }
                    }
                }
            }
            val labels = texts.mapIndexed { i, t -> spots[i]?.let { t.measure(Constraints.fixedWidth(it.width.roundToInt())) } }
            val stroke = LINE.toPx()
            val links = controls.indices.map { i ->
                val link = spots[i]?.let { linkBetween(it, controls[i]) }?.takeIf { (from, to) -> (to - from).getDistance() > 2 * gap }
                lines[i].value = link
                link?.let { (from, to) -> measurables[sorted.size + i].measure(Constraints.fixed((abs(to.x - from.x) + stroke).roundToInt(), (abs(to.y - from.y) + stroke).roundToInt())) to
                    Offset(min(from.x, to.x) - stroke / 2f, min(from.y, to.y) - stroke / 2f) }
            }
            layout(constraints.maxWidth, constraints.maxHeight) {
                frames.forEachIndexed { i, f -> if (spots[i] != null) f.place(controls[i].left.roundToInt(), controls[i].top.roundToInt()) }
                links.forEach { link -> link?.let { (pl, at) -> pl.place(at.x.roundToInt(), at.y.roundToInt()) } }
                labels.forEachIndexed { i, pl -> spots[i]?.let { pl?.place(it.left.roundToInt(), it.top.roundToInt()) } }
                chips.place(chipsAt.left.roundToInt(), chipsAt.top.roundToInt())
            }
        }
        if (items.isEmpty()) {
            Text(
                tr("Rien à étiqueter sur cet écran."), color = Neon.TextPrimary,
                modifier = Modifier.align(androidx.compose.ui.Alignment.Center).background(Neon.Surface, RoundedCornerShape(12.dp)).padding(16.dp),
            )
        }
    }
}

/**
 * A control pointed at: the screen dimmed around it (a hole where it is, so it stays plain to
 * see and to touch), a ring, and [card] (the mission's words) where it does not hide it.
 */
@Composable
fun SpotlightOverlay(registry: SpotRegistry, targets: List<String>, card: @Composable (Modifier, Boolean) -> Unit) {
    DisposableEffect(registry) {
        registry.watching = true
        onDispose { registry.watching = false }
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    // Audit final: the control pointed at may be under the fold (« Le morceau » under the tracks): scrolled to first.
    androidx.compose.runtime.LaunchedEffect(targets) { revealAndCheck(registry, targets) }
    registry.version.intValue
    val target = targets.firstNotNullOfOrNull { registry.find(it) }?.translate(-origin.x, -origin.y)
    val amber = Neon.Amber
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }.testTag("mission_overlay")) {
        if (target != null) {
            Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                val pad = 6.dp.toPx()
                val hole = Rect(target.left - pad, target.top - pad, target.right + pad, target.bottom + pad)
                drawRect(Color.Black.copy(alpha = 0.45f))
                drawRoundRect(Color.Transparent, hole.topLeft, hole.size, CornerRadius(14.dp.toPx()), blendMode = BlendMode.Clear)
                drawRoundRect(amber, hole.topLeft, hole.size, CornerRadius(14.dp.toPx()), style = Stroke(3.dp.toPx()))
            }
        }
        // The card on the half of the screen the control is not in.
        BoxLayoutHalf(target) { top -> card(Modifier.align(if (top) androidx.compose.ui.Alignment.TopCenter else androidx.compose.ui.Alignment.BottomCenter), top) }
    }
}

/**
 * « Tuto de A à Z »'s « Je le fais »: the first of [targets] on the screen ringed a moment
 * ([com.pocketstudio.app.tuto.TutoSpotRing]): no dimming, no card, the screen's touches go through.
 */
@Composable
fun SpotRingOverlay(registry: SpotRegistry, targets: List<String>) {
    DisposableEffect(registry) {
        registry.watching = true
        onDispose { registry.watching = false }
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    androidx.compose.runtime.LaunchedEffect(targets) { revealAndCheck(registry, targets) }
    registry.version.intValue
    val lit = targets.firstOrNull { registry.find(it) != null }
    val target = lit?.let { registry.find(it) }?.translate(-origin.x, -origin.y)
    // REP-TUTO-5, TUTOA-55: the ring was only drawn: TalkBack says what it shows. The words come a few frames after their
    // node: a polite region is read when it changes, not when it appears.
    val words = lit?.let { id -> (registry.labelOf(id) ?: com.pocketstudio.app.tuto.TutoHints.nameOf(id))?.let { tr("Le tuto montre : %s", it) } ?: tr("Le contrôle à toucher est entouré.") }
    var said by remember { mutableStateOf<String?>(null) }
    androidx.compose.runtime.LaunchedEffect(words) {
        repeat(RING_SAID_FRAMES) { androidx.compose.runtime.withFrameNanos { } }
        said = words
    }
    // From the window's left in every language: the target's place is, and in Arabic a plain TopStart is the right edge.
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }, contentAlignment = androidx.compose.ui.AbsoluteAlignment.TopLeft) {
        com.pocketstudio.app.tuto.TutoSpotRing(target)
        // One dp, without touches: it hides nothing of the control under the ring, from the finger or from TalkBack.
        Box(
            Modifier.absoluteOffset { target?.let { androidx.compose.ui.unit.IntOffset(it.left.toInt(), it.top.toInt()) } ?: androidx.compose.ui.unit.IntOffset.Zero }.size(1.dp).testTag("tuto_spot_said")
                .semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite; said?.let { contentDescription = it } },
        )
    }
}

/** Frames between the ring's node and its words (TalkBack's tree is read about every 100 ms). */
private const val RING_SAID_FRAMES = 10

/** The screen just opened may take a few frames to put its controls: tried this many times, this far apart. */
private const val REVEAL_TRIES = 10

/** Room kept under a revealed control besides the cover (px): a finger's worth. */
private const val REVEAL_MARGIN_PX = 48f

/** Kept free over a control revealed: the fading top of the page that scrolls ([com.pocketstudio.ui.fadingTopEdge]) and a little air. */
private val REVEAL_TOP = 32.dp

/** From this font size of the phone, a revealed control's head (the tuto's line) comes before its foot. */
private const val BIG_FONT = 1.5f

/** Tests (n° 19–20): each target a tuto step, the Guide or « Montre-moi » showed, and why it could not be seen (null: it could). */
object SpotChecks {
    var log: MutableList<Pair<List<String>, String?>>? = null

    /**
     * Records whether [ids] can be seen once their screen settled (tests only: nothing kept otherwise).
     * [found]: false when the place never came on the screen (a folded card); a place gone since
     * (the screen moved on) is not judged.
     */
    fun record(registry: SpotRegistry, ids: List<String>, found: Boolean = true) {
        val log = log ?: return
        if (ids.isEmpty()) return
        if (!found) { log.add(ids to "absent (carte repliée ou pas à l'écran)"); return }
        if (ids.none { registry.find(it) != null }) return
        log.add(ids to registry.hidden(ids))
    }
}
private const val REVEAL_WAIT_MS = 100L

@Composable
private fun androidx.compose.foundation.layout.BoxScope.BoxLayoutHalf(target: Rect?, content: @Composable androidx.compose.foundation.layout.BoxScope.(Boolean) -> Unit) {
    var height by remember { mutableStateOf(0f) }
    Box(Modifier.fillMaxSize().onGloballyPositioned { height = it.size.height.toFloat() }) {
        val top = target != null && height > 0f && target.center.y > height / 2f
        content(top)
    }
}


/**
 * The first of [targets] there scrolled into view above the tuto's panel (its screen may take a few
 * frames to put it), then, once the scroll settled, recorded for the tests ([SpotChecks]).
 */
suspend fun revealAndCheck(registry: SpotRegistry, targets: List<String>) {
    val found = revealTargets(registry, targets)
    SpotChecks.record(registry, targets, found)
}

/**
 * [revealAndCheck] without the record: the first of [targets] there (in [SpotRegistry.revealOrder]) scrolled into view
 * above the tuto's panel; false when none came on the screen in time. Tour 9, T27: « Régler le son de la piste ↓ »
 * lands on the knobs a step names this way.
 */
suspend fun revealTargets(registry: SpotRegistry, targets: List<String>): Boolean {
    registry.revealing++
    try {
        var found = false
        for (i in 0 until REVEAL_TRIES) {
            if (registry.revealOrder(targets).any { registry.reveal(it) }) { found = true; break }
            kotlinx.coroutines.delay(REVEAL_WAIT_MS)
        }
        kotlinx.coroutines.delay(REVEAL_SETTLE_MS)
        // A screen too short for what is over the target too (the cells' line, the tuto's panel unfolded): the target alone, it comes first.
        if (found && registry.hidden(targets) != null && registry.revealOrder(targets).any { registry.reveal(it, withHead = false) }) kotlinx.coroutines.delay(REVEAL_SETTLE_MS)
        return found
    } finally {
        registry.revealing--
    }
}

/** A scroll into view takes this long at most. */
private const val REVEAL_SETTLE_MS = 400L
/** T18-14: a page this near (px) where it was put has not been moved since. */
private const val PAGE_REST_PX = 2f

/**
 * T18-14, V2-154: what the finger may point at in [rect], the tuto's panel covering all from [coverTop] down: the part over
 * the panel, or null when the place (its cell [cell]) is under it. On the panel, the finger showed the wrong button.
 */
internal fun overThePanel(rect: Rect, coverTop: Float, cell: Int?, perBar: Int): Rect? = when {
    rect.bottom <= coverTop -> rect
    cell != null -> rect.takeIf { com.pocketstudio.app.tuto.fingerAt(rect, cell, perBar).y < coverTop }
    else -> Rect(rect.left, rect.top, rect.right, coverTop).takeIf { it.height >= rect.height / 3f }
}

/**
 * T18-14, V2-154 (second seat a, G2): the fader of the mixer's strip [spot] rings (« console_strip_5 »), in [view]'s semantics.
 * The strip is taller than the room over the tutorial's panel on a phone lying down: its name showed, its fader did not.
 */
internal fun stripFader(view: android.view.View, spot: String): androidx.compose.ui.semantics.SemanticsNode? {
    val ch = spot.substringAfterLast('_').toIntOrNull() ?: return null
    val tag = when {
        spot.startsWith("console_strip_") -> "volume_$ch"
        // The Mode simple's drums, opened: a pad's row has a fader of its own.
        spot.startsWith("mix_strip_") -> if (com.pocketstudio.model.Mixer.isPad(ch)) "mix_pad_fader_${ch - com.pocketstudio.model.Mixer.FIRST_PAD}" else "mix_fader_$ch"
        else -> return null
    }
    fun find(node: androidx.compose.ui.semantics.SemanticsNode): androidx.compose.ui.semantics.SemanticsNode? =
        if (node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == tag) node else node.children.firstNotNullOfOrNull(::find)
    return (view as? androidx.compose.ui.node.RootForTest)?.semanticsOwner?.unmergedRootSemanticsNode?.let(::find)
}

/**
 * [stripFader] brought whole over the tutorial's panel, its foot on the panel's top, by what is missing only (taller than the
 * room, its top at the page's). [put]: where this left the page the last time, null when it is asked for anew: moved since
 * by the user, the page stays where they put it. Gives where the page is left; null: no such fader here.
 * P-20, V2-423: the page may end over the panel (« ↓ La suite » has a band of its own): its own foot counts then. And the
 * fader of a strip half out of its row comes in from the side too, once per asking ([put] null).
 */
internal fun faderOverThePanel(view: android.view.View, registry: SpotRegistry, spot: String, put: Float?): Float? {
    val fader = stripFader(view, spot) ?: return null
    val page = generateSequence(fader.parent) { it.parent }.firstOrNull {
        it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange) && it.config.contains(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)
    } ?: return null
    if (put == null) broughtFromTheSide(fader)
    val range = page.config[androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange]
    val at = range.value()
    // The room changed may have pushed the page back from its own end: not the user's doing.
    if (put != null && kotlin.math.abs(at - minOf(put, range.maxValue())) > PAGE_REST_PX) return put
    val foot = minOf(registry.coverTop, page.boundsInWindow.bottom)
    val missing = (fader.positionInWindow.y + fader.size.height - foot).coerceAtMost(fader.positionInWindow.y - page.boundsInWindow.top)
    if (missing <= 0f) return at
    page.config[androidx.compose.ui.semantics.SemanticsActions.ScrollBy].action?.invoke(0f, missing)
    return minOf(at + missing, range.maxValue())
}

/** [fader] whole in the row it scrolls in, clear of the row's faded ends when it can: by what is missing only. */
private fun broughtFromTheSide(fader: androidx.compose.ui.semantics.SemanticsNode) {
    val row = generateSequence(fader.parent) { it.parent }.firstOrNull {
        it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange) && it.config.contains(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)
    } ?: return
    val seen = row.boundsInWindow
    val left = fader.positionInWindow.x
    val right = left + fader.size.width
    // Whole already: the row keeps its place.
    if (left >= seen.left - 0.5f && right <= seen.right + 0.5f) return
    val room = (SIDE_ROOM.value * row.layoutInfo.density.density).coerceAtMost((seen.width - fader.size.width) / 2).coerceAtLeast(0f)
    val by = if (right > seen.right) right + room - seen.right else left - room - seen.left
    val rtl = row.layoutInfo.layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
    row.config[androidx.compose.ui.semantics.SemanticsActions.ScrollBy].action?.invoke(if (rtl) -by else by, 0f)
}

/** The faded end of a row, a fader brought in stays clear of it. */
private val SIDE_ROOM = 28.dp

/**
 * n° 20: « Montre-moi »'s finger over the first of [targets] on the screen ([com.pocketstudio.app.tuto.TutoFinger]),
 * one touch per [gesture]; each gesture's place is checked for the tests ([SpotChecks]): seen, not under the panel.
 */
@Composable
fun SpotFingerOverlay(registry: SpotRegistry, targets: List<String>, gesture: Int, cell: Int?, perBar: Int, drag: com.pocketstudio.app.tuto.TutoDrag? = null) {
    DisposableEffect(registry) {
        registry.watching = true
        onDispose { registry.watching = false }
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    androidx.compose.runtime.LaunchedEffect(gesture, targets) { if (gesture > 0) SpotChecks.record(registry, targets) }
    registry.version.intValue
    val view = androidx.compose.ui.platform.LocalView.current
    val target = targets.firstNotNullOfOrNull { id -> registry.find(id)?.let { stripFader(view, id)?.boundsInWindow?.takeIf { f -> f.height > 0f } ?: it } }?.let { overThePanel(it, registry.coverTop, cell, perBar) }?.translate(-origin.x, -origin.y)
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }) {
        com.pocketstudio.app.tuto.TutoFinger(target, gesture, cell, perBar, drag = drag)
    }
}
