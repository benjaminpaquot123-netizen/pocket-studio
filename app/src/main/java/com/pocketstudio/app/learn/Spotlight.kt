package com.pocketstudio.app.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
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
    fun find(id: String): Rect? {
        val match = if (id.endsWith("*")) spots.entries.firstOrNull { it.key.startsWith(id.dropLast(1)) }?.value else spots[id]
        return match?.rect?.takeIf { it.width > 1f && it.height > 1f }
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
fun Modifier.spot(id: String, label: String? = null, revealFrom: List<String> = emptyList(), roomAbove: androidx.compose.ui.unit.Dp = 0.dp): Modifier =
    this then SpotElement(id, label, revealFrom, roomAbove)

/** [spot] as a modifier node: it reads the registry where it is attached and leaves it when detached. */
private data class SpotElement(val id: String, val label: String?, val revealFrom: List<String>, val roomAbove: androidx.compose.ui.unit.Dp) :
    androidx.compose.ui.node.ModifierNodeElement<SpotNode>() {
    override fun create() = SpotNode(id, label, revealFrom, roomAbove)
    override fun update(node: SpotNode) {
        if (node.id != id) node.leave()
        node.id = id
        node.label = label
        node.revealFrom = revealFrom
        node.roomAbove = roomAbove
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
                } else bringIntoView()
            }
        }
    }

    override fun onDetach() {
        leave()
        registry = null
    }
}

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
    val amber = Neon.Amber
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }.testTag("help_labels")) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color.Black.copy(alpha = 0.38f))
            items.forEach { (r, _) ->
                drawRoundRect(
                    amber, topLeft = Offset(r.left - origin.x, r.top - origin.y), size = Size(r.width, r.height),
                    cornerRadius = CornerRadius(10.dp.toPx()), style = Stroke(2.dp.toPx()),
                )
            }
        }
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
        Layout(
            content = {
                sorted.forEach { item ->
                    Text(
                        item.second, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Black,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 150.dp).background(Neon.Amber, RoundedCornerShape(8.dp)).padding(horizontal = 7.dp, vertical = 3.dp)
                            .testTag("help_label_" + (ids[item] ?: "")),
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
            val placeables = measurables.dropLast(1).map { it.measure(loose) }
            val chips = measurables.last().measure(loose)
            val width = constraints.maxWidth.toFloat()
            val height = constraints.maxHeight.toFloat()
            val margin = 8.dp.toPx()
            // Above the bottom bar when it is at the bottom (upright), else at the screen's bottom.
            val barTop = bottomBarTop.filter { it > height / 2f }.minOrNull()
            // A line of labels' room left between them and the bar: the bar's own labels go above it.
            val labelRoom = if (barTop != null) (placeables.maxOfOrNull { it.height } ?: 0) + 2 * margin else 0f
            val chipsBottom = ((barTop ?: height) - margin - labelRoom).coerceAtLeast(chips.height.toFloat())
            // Small controls (not a whole screen's grid) the chips should not cover; with no bar (lying
            // down), the bottom place that covers the least of them: middle, right or left.
            val small = allSpots.map { it.second }.filter { it.width * it.height < width * height * 0.2f }
            fun covered(c: Rect) = small.sumOf { o -> o.intersect(c).let { if (it.width > 0f && it.height > 0f) (it.width * it.height).toDouble() else 0.0 } }
            val chipsTop = chipsBottom - chips.height
            val chipsAt = listOf((width - chips.width) / 2f, width - margin - chips.width, margin)
                .map { x -> Rect(x, chipsTop, x + chips.width, chipsBottom) }
                .let { places -> if (barTop != null) places.first() else places.minBy(::covered) }
            val placed = ArrayList<Rect>()
            placed += chipsAt
            val controls = sorted.map { it.first.translate(-origin.x, -origin.y) }
            val ownIds = sorted.map { ids[it] }
            // The unlabelled controls too (the « ? »): kept clear like the others.
            val others = allSpots.filter { (id, _) -> id !in ownIds }.map { it.second }
            val gap = 2.dp.toPx()
            fun onScreen(c: Rect) = c.left >= 0f && c.top >= 0f && c.right <= width && c.bottom <= height
            // Audit ultra round 3, n° 34 (seats D d, E c, D c: « Volumes », « Projets, aide » off at the top, Mix without a
            // label): the bar's tabs have the fewest places (nothing below them), so they are labelled first; the
            // controls over them then find their places around what is left.
            val barFirst = barTop?.let { top -> controls.indices.sortedBy { j -> if (controls[j].top >= top - 1f) 0 else 1 } } ?: controls.indices.toList()
            val positions = arrayOfNulls<Pair<Int, Int>>(placeables.size)
            for (i in barFirst) positions[i] = run {
                val pl = placeables[i]
                val r = controls[i]
                val w = pl.width.toFloat()
                val h = pl.height.toFloat()
                // Sideways a label may slide to stay on the screen, never up or down.
                fun at(x: Float, y: Float): Rect {
                    val left = x.coerceIn(0f, max(0f, width - w))
                    return Rect(left, y, left + w, y + h)
                }
                // Tour 10 G-5 (130 %: « Tempo » on the BPM, « Opnemen » on its icon): never on its own control any more;
                // where the six places next to it are taken, a step further out (a label's height more) before giving up.
                val step = h + gap
                val around = listOf(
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
                ) + (1..2).flatMap { k ->
                    listOf(
                        at(r.center.x - w / 2f, r.bottom + gap + k * step),
                        at(r.center.x - w / 2f, r.top - gap - h - k * step),
                        at(r.left, r.bottom + gap + k * step),
                        at(r.right - w, r.bottom + gap + k * step),
                    )
                }
                // Never on what it names (sliding sideways to stay on the screen may bring it back over it).
                fun offOwn(c: Rect) = !c.deflate(1f).overlaps(r)
                fun clearOfLabels(c: Rect) = onScreen(c) && offOwn(c) && placed.none { it.overlaps(c) }
                // Free: over no other control at all.
                fun free(c: Rect) = clearOfLabels(c) && controls.indices.none { j -> j != i && controls[j].overlaps(c) } && others.none { it.overlaps(c) }
                // Else over a corner of another control at most: never on its middle, where its icon or word is.
                fun middle(o: Rect) = o.deflate(min(o.width, o.height) * 0.3f)
                fun light(c: Rect) = clearOfLabels(c) && controls.indices.none { j -> j != i && middle(controls[j]).overlaps(c) } && others.none { middle(it).overlaps(c) }
                val spot = around.firstOrNull(::free) ?: around.firstOrNull(::light)
                if (spot != null) placed += spot
                spot?.let { it.left.roundToInt() to it.top.roundToInt() }
            }
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { i, pl -> positions[i]?.let { (x, y) -> pl.place(x, y) } }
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
    val target = targets.firstNotNullOfOrNull { registry.find(it) }?.translate(-origin.x, -origin.y)
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }) {
        com.pocketstudio.app.tuto.TutoSpotRing(target)
    }
}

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
    var found = false
    for (i in 0 until REVEAL_TRIES) {
        if (registry.revealOrder(targets).any { registry.reveal(it) }) { found = true; break }
        kotlinx.coroutines.delay(REVEAL_WAIT_MS)
    }
    kotlinx.coroutines.delay(REVEAL_SETTLE_MS)
    // A screen too short for what is over the target too (the cells' line, the tuto's panel unfolded): the target alone, it comes first.
    if (found && registry.hidden(targets) != null && registry.revealOrder(targets).any { registry.reveal(it, withHead = false) }) kotlinx.coroutines.delay(REVEAL_SETTLE_MS)
    return found
}

/** A scroll into view takes this long at most. */
private const val REVEAL_SETTLE_MS = 400L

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
    val target = targets.firstNotNullOfOrNull { registry.find(it) }?.translate(-origin.x, -origin.y)
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft }) {
        com.pocketstudio.app.tuto.TutoFinger(target, gesture, cell, perBar, drag = drag)
    }
}
