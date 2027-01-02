package com.pocketstudio.app.ui

import android.content.Context
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.learn.spot
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon

/**
 * Phase 36: the five spaces of the app, in the bottom bar (the rail lying down). Each one opens
 * one or more screens ([AppTab]): Structure the song's arrangement (the timeline and its parts),
 * Sons every track's editor (drums, acid, synths, audio) with the tracks as chips on top, Mix the
 * console, Live the performance page out of the creation path, Plus the rest (projects, settings,
 * help, MIDI, latency, tools).
 */
enum class Space(val icon: ImageVector) {
    Structure(Icons.Filled.Timeline),
    Sons(Icons.Filled.Piano),
    Mix(Icons.Filled.Tune),
    Live(Icons.Filled.Apps),
    Plus(Icons.Filled.MoreVert);

    val label: String get() = when (this) {
        Structure -> tr("Structure")
        Sons -> tr("Sons")
        Mix -> tr("Mix")
        Live -> tr("Live")
        Plus -> tr("Plus")
    }

    /** What the space is for, in the « ? » labels and for a screen reader. */
    val hint: String get() = when (this) {
        Structure -> tr("Ordre des parties")
        Sons -> tr("Tes pistes")
        Mix -> tr("Volumes")
        Live -> tr("Jouer en direct")
        Plus -> tr("Projets, aide")
    }
}

/** The tabs of the Sons space (the editors), in the chips' order. */
val SONS_TABS = listOf(AppTab.Rythme, AppTab.Acide, AppTab.Synthe, AppTab.Audio)

/** The space a screen belongs to. */
val AppTab.space: Space get() = when (this) {
    AppTab.Morceau, AppTab.Envoyer -> Space.Structure
    AppTab.Rythme, AppTab.Acide, AppTab.Synthe, AppTab.Audio -> Space.Sons
    AppTab.Mixeur -> Space.Mix
    AppTab.Live -> Space.Live
    AppTab.Outils -> Space.Plus
}

/**
 * The five tabs of the Mode simple, in everyday words: the song first (where one lands), the
 * drums, the keyboard, « Mix » (big faders and meters) and « Envoyer » (the « Fini ? » page).
 */
enum class SimpleTab(val icon: ImageVector, val tab: AppTab) {
    Morceau(Icons.AutoMirrored.Filled.QueueMusic, AppTab.Morceau),
    Rythme(Icons.Filled.GridView, AppTab.Rythme),
    Clavier(Icons.Filled.Piano, AppTab.Synthe),
    Mix(Icons.Filled.Tune, AppTab.Mixeur),
    Envoyer(Icons.Filled.Share, AppTab.Envoyer);

    val label: String get() = when (this) {
        Morceau -> tr("Mon morceau")
        Rythme -> tr("Rythme")
        Clavier -> tr("Clavier")
        Mix -> tr("Mix")
        // The owner's answer 1A (2026-11-09): « Partager » everywhere (the tab was « Envoyer »; its tag keeps the old name).
        Envoyer -> tr("Partager")
    }

    val hint: String get() = when (this) {
        Morceau -> tr("Parties et pistes")
        Rythme -> tr("Rythme")
        Clavier -> tr("Jouer, enregistrer")
        Mix -> tr("Volumes")
        Envoyer -> tr("Fichier ou vidéo")
    }

    companion object {
        fun of(tab: AppTab): SimpleTab? = entries.firstOrNull { it.tab == tab } ?: Clavier.takeIf { tab == AppTab.Acide }
    }
}

/**
 * Where the navigation was left, kept on the phone (the screens' own state is saved with the
 * activity): the last editor of the Sons space (it opens there again) and the Structure view.
 */
class NavPrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var lastSons: AppTab
        get() = prefs.getString(SONS, null)?.let { n -> SONS_TABS.firstOrNull { it.name == n } } ?: AppTab.Rythme
        set(v) { if (v in SONS_TABS) prefs.edit().putString(SONS, v.name).apply() }

    /** The Structure space shows the parts' list (true) rather than the timeline. */
    var partsView: Boolean
        get() = prefs.getBoolean(PARTS, false)
        set(v) { prefs.edit().putBoolean(PARTS, v).apply() }

    companion object {
        const val PREFS = "nav"
        private const val SONS = "sons"
        private const val PARTS = "parts_view"
    }
}

/** One entry of the bottom bar (or the rail): [key] names its testTag (« tab_<key> »). */
class NavEntry(val key: String, val label: String, val hint: String, val icon: ImageVector, val selected: Boolean, val onClick: () -> Unit)

/**
 * The bottom bar: four or five entries, each with its word (never under 11 sp, DESIGN.md), even on a very
 * narrow bar (a big text size: [CompactBarItem]).
 */
@Composable
fun SpaceBar(entries: List<NavEntry>) = BoxWithConstraints {
    val perTab = maxWidth / entries.size.coerceAtLeast(1)
    val tight = perTab < 64.dp
    // Tour 10, V10: under 52 dp a tab kept its icon alone (« Sons » unnamed at 130 % on a small phone); Material's item has
    // no room left for a word there, so a narrower one of ours keeps the name (two lines, smaller, never under 11 sp seen).
    val narrow = perTab < 52.dp
    val light = rememberTabLight(entries, vertical = false)
    // Never under 11 sp as seen at 100 %: with a bigger text size, a word may go down to that size on screen. L17: the
    // interface's own size (UiScaled leaves fontScale at 1) counts too, or « Structure » ended « Struct… » at 200 %.
    val minLabel = (11f / (androidx.compose.ui.platform.LocalDensity.current.fontScale * com.pocketstudio.ui.LocalUiScale.current).coerceAtLeast(1f)).sp
    // L17, ECRANS-RESTES-3: one size for every name (DESIGN.md, principle 11): the largest at which all of them are whole.
    // V1-211: in a big text, « Mon morceau » filled its tab to the screen's edge: 4 dp of the screen kept at both ends.
    val uiScale = com.pocketstudio.ui.LocalUiScale.current
    val edge = if (androidx.compose.ui.platform.LocalDensity.current.fontScale * uiScale > 1f) 4.dp / uiScale else 0.dp
    val itemWidth = (maxWidth - edge * 2 - BAR_ITEM_GAP * (entries.size - 1).coerceAtLeast(0)) / entries.size.coerceAtLeast(1)
    val barStyle = when {
        narrow -> COMPACT_LABEL
        tight -> MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp, lineHeight = 12.sp)
        else -> MaterialTheme.typography.labelMedium.copy(lineHeight = 14.sp)
    }
    val shared = rememberSharedLabelSize(entries.map { it.label }, if (narrow) itemWidth - 2.dp else itemWidth, barStyle, minLabel)
    val labelStyle = barStyle.copy(fontSize = shared, lineHeight = (barStyle.lineHeight.value * shared.value / barStyle.fontSize.value).sp)
    NavigationBar(
        containerColor = lerp(Neon.Background, Color.Black, 0.12f),
        modifier = light.modifier.testTag("space_bar"),
        windowInsets = androidx.compose.material3.NavigationBarDefaults.windowInsets.add(WindowInsets(left = edge, right = edge)),
    ) {
        entries.forEachIndexed { i, e ->
            if (narrow) {
                CompactBarItem(e, labelStyle, minLabel, Modifier.weight(1f).then(light.entry(i)))
                return@forEachIndexed
            }
            NavigationBarItem(
                selected = e.selected,
                onClick = e.onClick,
                icon = { Icon(e.icon, contentDescription = null) },
                label = {
                    // Narrow (a big text size, long Dutch words): two short lines rather than « Mijn num… ».
                    // Audit ultra tour 0 (seat b, 130 %): never a word over two lines (« Keyboar / d »): smaller first, down to 11 sp.
                    // L17: every name at the bar's one size; still smaller if a name does not fit (never cut).
                    Text(
                        e.label, maxLines = 2, softWrap = true, overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        style = labelStyle, autoSize = com.pocketstudio.ui.WholeWordsAutoSize(minLabel, labelStyle.fontSize),
                    )
                },
                modifier = light.entry(i).testTag("tab_${e.key}").spot("tab_${e.key}", e.hint),
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Neon.OnAccent,
                    selectedTextColor = Neon.Cyan,
                    indicatorColor = Neon.Cyan,
                    unselectedIconColor = Neon.TextSecondary,
                    unselectedTextColor = Neon.TextSecondary,
                ),
            )
        }
    }
}

/**
 * The same entries on the side, lying down (the screen keeps its height). Audit ultra round 3, n° 21 (seat D b, a phone
 * lying down: « Mix » cut, « Envoyer » out of sight): where Material's items (56 dp each) do not all fit, each entry
 * takes an equal share of the rail's height (40 dp at least, its icon over its name): all five whole, nothing to scroll.
 */
@Composable
fun SpaceRail(entries: List<NavEntry>) {
    val light = rememberTabLight(entries, vertical = true)
    NavigationRail(containerColor = lerp(Neon.Background, Color.Black, 0.12f), modifier = light.modifier.testTag("space_rail")) {
      BoxWithConstraints(Modifier.weight(1f)) {
        val share = maxHeight / entries.size.coerceAtLeast(1)
        val low = share < RAIL_ITEM_ROOM
        val height = share.coerceAtLeast(40.dp)
        // C18-langues-01: a line as high as its letters: with the theme's 24 sp line, no size stood under the icon and the
        // name went down to 1 sp. Its line follows its size (em).
        val style = MaterialTheme.typography.labelMedium.let { if (low) it.copy(lineHeight = 1.17.em, letterSpacing = 0.sp) else it }
        // Its floor is 11 sp as seen at 100 %, whatever the phone's font (past 130 % WholeWordsAutoSize lowers it itself):
        // « Mon morceau », « Compartilhar » are wider than the rail at 11 sp and a 115 % font.
        val floor = (11f / androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).sp
        // S-44-4: one size for every name, as on the bottom bar (« Mix » was twice as big as « Mon morceau » at 200 %).
        val shared = rememberSharedLabelSize(
            entries.map { it.label }, if (low) RAIL_WIDTH - RAIL_NAME_SIDE * 2 else RAIL_WIDTH, style, floor,
            maxLines = 1, height = if (low) height - compactPill(height) else null,
        )
        if (low) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                entries.forEachIndexed { i, e -> CompactRailItem(e, height, style.copy(fontSize = shared), floor, light.entry(i)) }
            }
        } else Column(Modifier.verticalScroll(rememberScrollState())) {
            entries.forEachIndexed { i, e ->
                NavigationRailItem(
                    selected = e.selected,
                    onClick = e.onClick,
                    icon = { Icon(e.icon, contentDescription = null) },
                    label = { Text(e.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, autoSize = com.pocketstudio.ui.WholeWordsAutoSize(floor, shared)) },
                    modifier = light.entry(i).testTag("tab_${e.key}").spot("tab_${e.key}", e.hint),
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = Neon.OnAccent,
                        selectedTextColor = Neon.Cyan,
                        indicatorColor = Neon.Cyan,
                        unselectedIconColor = Neon.TextSecondary,
                        unselectedTextColor = Neon.TextSecondary,
                    ),
                )
            }
        }
      }
    }
}

/** A bottom bar entry under 52 dp: its icon in the chosen pill, its name under it on two lines at most, every word whole. */
@Composable
private fun CompactBarItem(e: NavEntry, style: androidx.compose.ui.text.TextStyle, minLabel: androidx.compose.ui.unit.TextUnit, place: Modifier) {
    val color = if (e.selected) Neon.Cyan else Neon.TextSecondary
    // ECRANS-RESTES E1: never fillMaxHeight() here: the NavigationBar only sets a minimum height, so at 200 % the bar
    // stretched over the whole screen. The bar's own 80 dp at least, more only when two big lines need it.
    Column(
        place.heightIn(min = 80.dp)
            .selectable(selected = e.selected, role = androidx.compose.ui.semantics.Role.Tab, onClick = e.onClick)
            .testTag("tab_${e.key}").spot("tab_${e.key}", e.hint)
            .padding(horizontal = 1.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.height(28.dp).fillMaxWidth(0.85f).then(
                if (e.selected) Modifier.background(Neon.Cyan, androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) else Modifier,
            ),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) { Icon(e.icon, contentDescription = null, tint = if (e.selected) Neon.OnAccent else Neon.TextSecondary, modifier = Modifier.height(22.dp)) }
        Text(
            e.label, color = color, maxLines = 2, softWrap = true, overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = style, autoSize = com.pocketstudio.ui.WholeWordsAutoSize(minLabel, style.fontSize),
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** The gap Material's NavigationBar leaves between its items. */
private val BAR_ITEM_GAP = 8.dp

/** A compact bar entry's name (under 52 dp a tab), before the bar's shared size. */
private val COMPACT_LABEL
    @Composable get() = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp, lineHeight = 12.sp)

/**
 * L17, ECRANS-RESTES-3: the largest size, from [style]'s own down by half a point to [WholeWordsAutoSize]'s floor, at which
 * every one of [labels] is whole in [width] on [maxLines] lines at most (and in [height], when given), no word cut: the bar
 * draws all its names at it.
 */
@Composable
private fun rememberSharedLabelSize(
    labels: List<String>,
    width: androidx.compose.ui.unit.Dp,
    style: androidx.compose.ui.text.TextStyle,
    min: androidx.compose.ui.unit.TextUnit,
    maxLines: Int = 2,
    height: androidx.compose.ui.unit.Dp? = null,
): androidx.compose.ui.unit.TextUnit {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    return androidx.compose.runtime.remember(labels, width, style, min, maxLines, height, density) {
        val px = with(density) { width.roundToPx() }.coerceAtLeast(1)
        val high = height?.let { with(density) { it.roundToPx() }.coerceAtLeast(1) } ?: androidx.compose.ui.unit.Constraints.Infinity
        val top = style.fontSize.value
        // WholeWordsAutoSize's own floor: past 130 %, [min] as at 130 %.
        val floor = (min.value / (density.fontScale / 1.3f).coerceAtLeast(1f)).coerceAtMost(top)
        fun fits(text: String, size: Float) = com.pocketstudio.ui.WholeWordsAutoSize.fits(
            measurer.measure(
                text, style.copy(fontSize = size.sp, lineHeight = if (style.lineHeight.isEm) style.lineHeight else (style.lineHeight.value * size / top).sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                maxLines = maxLines, softWrap = maxLines > 1, constraints = androidx.compose.ui.unit.Constraints(maxWidth = px, maxHeight = high),
            ),
            text,
        )
        var size = top
        while (size - 0.5f >= floor && labels.any { !fits(it, size) }) size -= 0.5f
        size.sp
    }
}

/** What a Material rail item needs to be whole (56 dp and the 4 dp between items). */
private val RAIL_ITEM_ROOM = 60.dp

/** The rail's width (Material's), and the room kept on each side of a compact entry's name. */
private val RAIL_WIDTH = 80.dp
private val RAIL_NAME_SIDE = 2.dp

/** The chosen pill's height in a compact entry of [height]. */
private fun compactPill(height: androidx.compose.ui.unit.Dp) = if (height < 44.dp) 22.dp else 24.dp

/** A rail entry in [height]: its icon in the chosen pill, its name under it, as Material's but lower. */
@Composable
private fun CompactRailItem(
    e: NavEntry,
    height: androidx.compose.ui.unit.Dp,
    style: androidx.compose.ui.text.TextStyle,
    floor: androidx.compose.ui.unit.TextUnit,
    place: Modifier,
) {
    val color = if (e.selected) Neon.Cyan else Neon.TextSecondary
    Column(
        place.width(RAIL_WIDTH).height(height)
            .selectable(selected = e.selected, role = androidx.compose.ui.semantics.Role.Tab, onClick = e.onClick)
            .testTag("tab_${e.key}").spot("tab_${e.key}", e.hint),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.height(compactPill(height)).width(48.dp).then(
                if (e.selected) Modifier.background(Neon.Cyan, androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) else Modifier,
            ),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) { Icon(e.icon, contentDescription = null, tint = if (e.selected) Neon.OnAccent else Neon.TextSecondary, modifier = Modifier.height(20.dp)) }
        Text(e.label, color = color, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, style = style,
            modifier = Modifier.padding(horizontal = RAIL_NAME_SIDE),
            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(floor, style.fontSize))
    }
}

/**
 * The chosen space's light (lot « design pro »): a short accent bar on the rail's inner side by the
 * chosen entry (none on the bottom bar's top edge, tour 9 T33), with a soft cone of its light under it, sliding to the next one in 220 ms (in place at once with the phone's animations off).
 * The entries' places are noted when laid out and the slide is read when drawn: it redraws the
 * bar alone, composes nothing and allocates nothing a frame.
 */
private class TabLight(count: Int, val vertical: Boolean) {
    /** Each entry's middle along the bar, from the bar's start, in pixels (NaN: not placed yet). */
    val middles = FloatArray(count) { Float.NaN }
    val start = floatArrayOf(0f)
    lateinit var modifier: Modifier

    fun entry(i: Int): Modifier = Modifier.onGloballyPositioned { c ->
        val at = c.positionInRoot()
        middles[i] = if (vertical) at.y + c.size.height / 2f else at.x + c.size.width / 2f
    }
}

@Composable
private fun rememberTabLight(entries: List<NavEntry>, vertical: Boolean): TabLight {
    val light = remember(entries.size, vertical) { TabLight(entries.size, vertical) }
    val chosen = entries.indexOfFirst { it.selected }
    val still = com.pocketstudio.app.onboarding.animationsOff(LocalContext.current)
    val slide = animateFloatAsState(
        chosen.coerceAtLeast(0).toFloat(), if (still) snap() else tween(220, easing = FastOutSlowInEasing), label = "tab-light",
    )
    val shown = animateFloatAsState(if (chosen >= 0) 1f else 0f, if (still) snap() else tween(180), label = "tab-light-on")
    val accent = Neon.Cyan
    light.modifier = Modifier
        .onGloballyPositioned { c -> light.start[0] = c.positionInRoot().let { if (vertical) it.y else it.x } }
        .drawWithCache {
            val barLong = 28.dp.toPx()
            val barThick = 3.dp.toPx()
            val coneWide = 72.dp.toPx()
            val coneDeep = 22.dp.toPx()
            val edge = Color.White.copy(alpha = 0.07f)
            // A round glow, squeezed into a flat cone under the bar.
            val cone = Brush.radialGradient(listOf(accent.copy(alpha = 0.26f), accent.copy(alpha = 0.08f), Color.Transparent), Offset.Zero, coneWide / 2f)
            onDrawWithContent {
                drawContent()
                // The edge towards the screen: a fine light line.
                if (vertical) {
                    val x = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width - 1f
                    drawLine(edge, Offset(x, 0f), Offset(x, size.height), 1f)
                } else {
                    drawLine(edge, Offset.Zero, Offset(size.width, 0f), 1f)
                }
                val on = shown.value
                val n = light.middles.size
                if (on <= 0.01f || n == 0) return@onDrawWithContent
                val f = slide.value.coerceIn(0f, n - 1f)
                val i0 = f.toInt()
                val i1 = minOf(i0 + 1, n - 1)
                val a = light.middles[i0]
                val b = light.middles[i1]
                if (a.isNaN() || b.isNaN()) return@onDrawWithContent
                val mid = a + (b - a) * (f - i0) - light.start[0]
                if (vertical) {
                    val x = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width
                    val inward = if (layoutDirection == LayoutDirection.Rtl) 1f else -1f
                    clipRect { withTransform({
                        translate(x, mid)
                        scale(coneDeep / (coneWide / 2f), 1f, Offset.Zero)
                    }) { drawCircle(cone, coneWide / 2f, Offset.Zero, alpha = on) } }
                    drawRoundRect(
                        accent, Offset(if (inward < 0f) x - barThick else x, mid - barLong / 2f), Size(barThick, barLong),
                        CornerRadius(barThick / 2f), alpha = on,
                    )
                } else {
                    clipRect { withTransform({
                        translate(mid, 0f)
                        scale(1f, coneDeep / (coneWide / 2f), Offset.Zero)
                    }) { drawCircle(cone, coneWide / 2f, Offset.Zero, alpha = on) } }
                    // Tour 9 T33: no accent bar on the bottom bar's top edge: it read as a line under « Plus », the strip
                    // just above; the chosen entry has its pill, and the soft light under the edge stays.
                }
            }
        }
    return light
}
