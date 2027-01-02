package com.pocketstudio.app.mixer


import com.pocketstudio.model.activeFx
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.app.learn.spot
import com.pocketstudio.app.ui.showcasePanel
import com.pocketstudio.model.Channel
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ProSlider
import com.pocketstudio.ui.ScaledBottomSheet
import com.pocketstudio.ui.fadingEdges
import com.pocketstudio.ui.pillColors
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** The width of one strip of the console: a dozen of them side by side on a tablet, four or five on a phone. */
internal val CONSOLE_STRIP_W = 76.dp

/** Tour 10, T8: the widest a strip grows to fill a tablet's card (few tracks: no strip as wide as a phone). */
internal val CONSOLE_STRIP_MAX_W = 160.dp

/** Tour 10, T8: from this width (a tablet), the strips share the card's width. */
internal val CONSOLE_WIDE_FROM = 600.dp

/** The fader's own travel, at least (it grows with a big text size, never shrinks under a finger's reach). */
internal val CONSOLE_FADER_H = 176.dp

/** Audit final (09): what the console holds besides its faders (title, a strip's name, M S, dB, marks, padding). */
internal val CONSOLE_ROOM = 240.dp

/** The faders' height in a pane [height] high: lower lying down on a short screen (the A11 at 130 %). */
internal fun consoleFaderHeight(height: Dp, lying: Boolean): Dp =
    if (!lying || height == Dp.Infinity) CONSOLE_FADER_H else (height - CONSOLE_ROOM).coerceIn(80.dp, CONSOLE_FADER_H)

/**
 * Phase 36: the console of the Mix space, every track's strip side by side as on a mixing desk:
 * its colour and name (a touch opens the strip's sheet: volume, pan, effects, curves, « Ce qui
 * joue »), M and S, its vertical fader with the meter beside it (the meter read only when drawn).
 */
@Composable
internal fun Console(
    strips: List<StripInfo>, channels: List<Channel>, meters: () -> FloatArray, actions: MixerActions,
    moves: Map<Int, Int>, openMoves: (Int) -> Unit, openCurves: (Int) -> Unit,
    /** The faders' height; lower on a short screen lying down, the hint then left out. */
    faderHeight: Dp = CONSOLE_FADER_H,
    /** « Glisse un fader… » under the title (left out when the faders were lowered to fit). */
    hint: Boolean = faderHeight >= CONSOLE_FADER_H,
    /** The pads' names as the project has them (by lane); the built-in kit's names by default. */
    padNames: (Int) -> String = { com.pocketstudio.app.rhythm.DrumKitInfo.names.getOrElse(it) { "" } },
    modifier: Modifier = Modifier,
    /** Where « Ce qui bouge » sends the user (null: nowhere): an open strip's sheet then makes way. */
    focus: Where? = null,
) {
    var sheetFor by rememberSaveable { mutableStateOf<Int?>(null) }
    var padsOpen by rememberSaveable { mutableStateOf(false) }
    // Lot REP-T17-MIX, T17-78: « Voir ses sons » opens the drums' sounds under that name, not « Effets du pad ».
    var soundsOpen by rememberSaveable { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(focus) { if (focus != null) sheetFor = null }
    Column(
        modifier.fillMaxWidth().showcasePanel(RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp).testTag("console"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Tour 9: the card's title in the same colour as « Courbes et effets » below (readable under the help labels' veil).
            Text(tr("Volumes"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            HelpDot(Glossary.MUTE_SOLO)
            // Tour 9 (D12): the pads' own effects and sends, one touch away from the Mix.
            // As the HelpDot beside it: drawn no taller than the title (a 48 dp row pushed the first fader out of its pane
            // lying down at 130 %), touched over 48 dp (Compose widens a small target's touch).
            Row(
                Modifier.weight(1f).wrapContentWidth(Alignment.End).clip(RoundedCornerShape(8.dp))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button) { padsOpen = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp).testTag("console_pads"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
                // One line, smaller before it wraps.
                com.pocketstudio.ui.FitText(
                    " " + tr("  Effets du pad").trim(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End, min = 10.sp,
                )
            }
        }
        if (hint) Text(
            tr("Glisse un fader pour le volume ; touche le nom d'une piste pour ses effets et ses courbes."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.padding(horizontal = 12.dp),
        )
        val scroll = rememberScrollState()
        // The tab sits beside the strips, never over them: it covers no control and the row's own end stays faded.
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Tour 10, T8: on a tablet the strips share the card's width (wider, up to CONSOLE_STRIP_MAX_W) rather than
            // huddling on its left; when they do not fit, they keep their own width and the row scrolls.
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f)) {
                val room = maxWidth - 12.dp - 4.dp * (strips.size - 1).coerceAtLeast(0)
                // Tablets only (phones keep their strips as they were); whole dp, 1 dp short, so the row never ends a
                // pixel wider than the box after rounding (a scroll that would show the tab, narrow the box, hide it…).
                val stripW = if (strips.isEmpty() || maxWidth < CONSOLE_WIDE_FROM) CONSOLE_STRIP_W
                else (kotlin.math.floor((room / strips.size).value) - 1f).dp.coerceIn(CONSOLE_STRIP_W, CONSOLE_STRIP_MAX_W)
                Row(
                    Modifier.fadingEdges(scroll).horizontalScroll(scroll).padding(horizontal = 6.dp).widthIn(min = maxWidth - 12.dp),
                    // Room left once they are at their widest: spread around them, as the desk's own channels.
                    horizontalArrangement = if (maxWidth >= CONSOLE_WIDE_FROM && (stripW + 4.dp) * strips.size <= maxWidth - 8.dp) Arrangement.SpaceAround else Arrangement.spacedBy(4.dp),
                ) {
                    strips.forEachIndexed { i, st ->
                        ConsoleStrip(
                            st, channels.getOrElse(st.ch) { Channel() }, { meters().getOrElse(st.ch) { 0f } }, actions, moves[st.ch] ?: 0,
                            open = { sheetFor = st.ch }, first = i == 0, faderHeight = faderHeight, width = stripW,
                            openPads = if (st.ch == 0) ({ soundsOpen = true }) else null,
                            openCurves = { openCurves(st.ch) },
                        )
                    }
                }
            }
            MoreTracksTab(scroll, "console_more_right")
        }
    }
    if (padsOpen) PadSheet(channels, actions, padNames) { padsOpen = false }
    if (soundsOpen) PadSheet(channels, actions, padNames, sounds = true) { soundsOpen = false }
    sheetFor?.let { ch ->
        val st = strips.firstOrNull { it.ch == ch }
        val c = channels.getOrNull(ch)
        if (st == null || c == null) {
            sheetFor = null
        } else {
            StripSheet(
                st, c, actions, moves[ch] ?: 0, close = { sheetFor = null },
                // T17-18: « Ce qui bouge » opens over the sheet, still there once it is closed.
                openMoves = { openMoves(ch) }, openCurves = { sheetFor = null; openCurves(ch) },
                openPads = { sheetFor = null; padsOpen = true },
            )
        }
    }
}

/**
 * Lot F35, CMA-50: a strip's name as shown, a word said twice in a row once (« 808 808 », a sound's name given to a
 * track already named after it, read « 808 »).
 */
internal fun stripName(name: String): String {
    val shown = com.pocketstudio.model.DefaultNames.shown(name)
    val words = shown.split(' ').filter { it.isNotEmpty() }
    val kept = words.filterIndexed { i, w -> i == 0 || !w.equals(words[i - 1], ignoreCase = true) }
    return if (kept.size == words.size) shown else kept.joinToString(" ")
}

/** One strip: colour, name (a touch: its sheet), M S, the fader and its meter, the dB, its effects. */
@Composable
private fun ConsoleStrip(info: StripInfo, c: Channel, meter: () -> Float, actions: MixerActions, moves: Int, open: () -> Unit, first: Boolean, faderHeight: Dp, width: Dp = CONSOLE_STRIP_W, openPads: (() -> Unit)? = null, openCurves: () -> Unit = {}) {
    val probe = LocalFitProbe.current
    SideEffect { if (!probe) stripCompositions++ }
    val name = stripName(info.name)
    val index = info.ch
    val tint = info.color ?: Neon.Cyan
    // Lot écrans-1214, A3: the drums' button sits under its strip, never inside it: every strip keeps one height (its
    // shading is drawn over its whole height, the faders sit on the same ground).
    Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Column(
            Modifier.width(width).consoleStrip(RoundedCornerShape(12.dp), 0.35f)
                // The tutorial rings (and brings into view) the whole strip it names, its name with its fader.
                .spot("console_strip_$index")
                .padding(horizontal = 4.dp, vertical = 6.dp).testTag("strip_$index"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // The name opens the strip's sheet (effects, pan, curves): a 48 dp touch, two lines at most. L02 (CMA-50): its
            // colour bar above it is part of the same head, and opens it too (a finger aimed at the strip's top).
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Effets et courbes de %s", name), onClick = open)
                    .then(if (first) Modifier.spot("console_name", tr("Effets, courbes")) else Modifier)
                    .testTag("strip_more_$index"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(4.dp).background(tint, RoundedCornerShape(2.dp)))
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                    // Tour 9 (F023, « Drum / s »): smaller before a word is cut in two, as the Mode simple's heads.
                    com.pocketstudio.ui.FitText(
                        name, style = MaterialTheme.typography.labelMedium.copy(lineHeight = 14.sp), fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, maxLines = 2, min = 7.sp,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                com.pocketstudio.app.ui.MuteToggle(c.mute, name, "mute_$index", color = Neon.Red, size = androidx.compose.ui.unit.DpSize(32.dp, 40.dp)) { actions.toggleMute(index) }
                com.pocketstudio.app.ui.SoloToggle(c.solo, name, "solo_$index", size = androidx.compose.ui.unit.DpSize(32.dp, 40.dp)) { actions.toggleSolo(index) }
            }
            // L02 (CMA-69): a muted strip plays nothing, its meter stays at zero (the engine still reads the level before the mute).
            val muted: () -> Float = if (c.mute) ({ 0f }) else meter
            VerticalFader(
                c.volume, { actions.setVolume(index, it) }, muted, tr("Volume de %s", name), "volume_$index", height = faderHeight,
                modifier = if (first) Modifier.spot("console_fader", tr("Glisse : volume")) else Modifier,
            )
            // P-02 (V2-165): the number with its unit, smaller in big text rather than cut.
            com.pocketstudio.ui.FitText(faderDb(c.volume), style = MonoStyle.copy(fontSize = 12.sp), color = Neon.Cyan, min = 7.sp)
            // L02 (DIALOG-87): an ambience made of quick controls only (« Sous l'eau ») counts too, one per control moved.
            val active = c.activeFx()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (active > 0) {
                    // S-g11 (seat Ac): the effects badge opens the strip's effects, as its name does. Seen at least
                    // 24 x 24 dp (ScreenScanTest census, TARGET); its own words (« Effets · 3 », « Effets et courbes de
                    // Basse ») say what it does, as ShareSheet's « La suite »: no « ? » to add (census, HELP).
                    Row(
                        Modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp).clip(RoundedCornerShape(6.dp))
                            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Effets et courbes de %s", name), onClick = open)
                            .padding(horizontal = 2.dp).testTag("strip_fx_$index")
                            .semantics { set(com.pocketstudio.ui.HelpAbout, listOf("strip_fx_$index")) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = tr("Effets · %d", active), tint = Neon.Magenta, modifier = Modifier.size(14.dp))
                        Text("$active", style = MaterialTheme.typography.labelSmall, color = Neon.Magenta)
                    }
                }
                if (moves > 0) {
                    // V2-315: the curves' badge opens them, as the effects' one beside it opens the effects; its own words say what it does too (HELP).
                    Row(
                        Modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp).clip(RoundedCornerShape(6.dp))
                            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Effets et courbes de %s", name), onClick = openCurves)
                            .padding(horizontal = 2.dp).testTag("strip_curves_badge_$index")
                            .semantics { set(com.pocketstudio.ui.HelpAbout, listOf("strip_curves_badge_$index")) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = tr("Ce qui bouge sur cette piste"), tint = Neon.Amber, modifier = Modifier.size(14.dp))
                        Text("$moves", style = MaterialTheme.typography.labelSmall, color = Neon.Amber)
                    }
                }
            }
        }
        // Lot écrans-1214, A3: the drums' strip says in words that it opens on its sounds (each pad's own strip),
        // as the Mode simple's drums button does, not only through the title's « Effets du pad ».
        if (openPads != null) {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Neon.Cyan.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                    .background(Neon.Cyan.copy(alpha = 0.12f))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = openPads)
                    .semantics(mergeDescendants = true) {}
                    .padding(3.dp).testTag("console_drums_open"),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
                com.pocketstudio.ui.FitText(
                    tr("Voir ses sons"), style = MaterialTheme.typography.labelSmall.copy(lineHeight = 12.sp), fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, maxLines = 2, min = 7.sp,
                )
            }
        }
    }
}

/**
 * A fader standing up: a slide of the finger moves it from where it is (it never jumps under a
 * touch), the meter lit beside it, read only when drawn.
 */
@Composable
internal fun VerticalFader(
    value: Float, onChange: (Float) -> Unit, meter: () -> Float, description: String, tag: String,
    height: Dp = CONSOLE_FADER_H, modifier: Modifier = Modifier,
) {
    val latest by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    // The travel's height in pixels (known once drawn) and the value under the finger while it slides
    // (kept apart from the value given back: a slide moves it by as much as the finger goes).
    val travel = remember { floatArrayOf(1f) }
    val off = Neon.SurfaceHigh
    val accent = Neon.Cyan
    val bar = com.pocketstudio.ui.rememberLevelBar(dissolve = 22.dp)
    val peak = com.pocketstudio.ui.rememberPeakHold { (meter() / 0.89f).coerceIn(0f, 1f) }
    val dim = Neon.TextSecondary
    val cap = Neon.TextPrimary
    // Where the meter's column starts inside its own layer (a layer sits on whole pixels, the column may not).
    val meterFrac = remember { floatArrayOf(0f) }
    Box(
        modifier.width(56.dp).height(height)
            .onSizeChanged { travel[0] = it.height.toFloat().coerceAtLeast(1f) }
            .capDrag(
                { (1f - latest) * travel[0] }, { latest }, { from, dy -> change((from - dy / travel[0]).coerceIn(0f, 1f)) },
                // S-G4: taken only across the cap's own width, never by the meter beside it.
                capX = { width -> width * 0.42f },
            )
            .semantics {
                contentDescription = description
                stateDescription = faderDb(value)
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
                setProgress { v -> change(v.coerceIn(0f, 1f)); true }
            }
            .testTag(tag)
            // In a layer of its own, the console around it is not recorded again when the fader moves.
            .graphicsLayer(),
    ) {
        // The fader's body: still while the song plays (Lot G, G2: the meter used to record it again 20 times a second).
        Canvas(Modifier.matchParentSize()) {
            travel[0] = size.height.coerceAtLeast(1f)
            val trackX = size.width * 0.42f
            val trackW = 6.dp.toPx()
            drawFaderSlot(trackX, 0f, trackW, size.height, off)
            val y = (1f - value) * size.height
            drawRoundRect(accent.copy(alpha = 0.55f), Offset(trackX - trackW / 2f, y), Size(trackW, size.height - y), CornerRadius(trackW / 2f))
            // 0 dB marked on the travel.
            val unity = (1f - 0.8f) * size.height
            drawLine(dim.copy(alpha = 0.6f), Offset(trackX - 10.dp.toPx(), unity), Offset(trackX + 10.dp.toPx(), unity), 1.dp.toPx())
            // The meter's well: a thin column to the right.
            drawRoundRect(off, Offset(size.width * 0.80f, 0f), Size(5.dp.toPx(), size.height), CornerRadius(2.dp.toPx()))
            // The cap, wide enough for a thumb to see where it is.
            val capH = 14.dp.toPx()
            val capW = 30.dp.toPx()
            drawFaderCap(trackX, y, capW, capH, cap, CAP_MARK, 1.5.dp.toPx())
        }
        // The meter, in a small layer of its own: what it reads at each frame records only its column. Green, amber,
        // red from the bottom (the app's LevelBar: a gradient, its top in fine pixels, its peak held).
        Canvas(
            Modifier.matchParentSize()
                .layout { measurable, constraints ->
                    val w = constraints.maxWidth
                    val h = constraints.maxHeight
                    val mx = w * 0.80f
                    val x0 = kotlin.math.floor(mx).toInt()
                    val cw = (kotlin.math.ceil(mx + 5.dp.toPx()).toInt() - x0).coerceAtLeast(1)
                    meterFrac[0] = mx - x0
                    val p = measurable.measure(Constraints.fixed(cw, h))
                    layout(w, h) { p.place(x0, 0) }
                }
                .graphicsLayer(),
        ) {
            bar.draw(this, (meter() / 0.89f).coerceIn(0f, 1f), Offset(meterFrac[0], 0f), Size(5.dp.toPx(), size.height), vertical = true, peak = peak.floatValue)
        }
    }
}

private val CAP_MARK = Color.Black.copy(alpha = 0.6f)

/** F024: a finger that lands this close to a fader's cap takes it; anywhere else on the fader it scrolls the page. */
internal val FADER_GRAB = 32.dp

/**
 * S-G4 (seat Ad, font 130 %: a slide down the Mix that landed just beside the Basse cap took it to −∞ dB): how far
 * above or below a cap's middle (14 dp high) a finger still takes it, and how far across from its middle (30 dp wide)
 * when the fader says where the cap stands across.
 */
internal val CAP_GRAB_Y = 20.dp
internal val CAP_GRAB_X = 21.dp

/**
 * A fader's slide (F024, option A): only a finger landing on the cap (within [CAP_GRAB_Y] of it, at [capY], in pixels
 * from the top; and within [CAP_GRAB_X] of [capX] when given, from the fader's width) takes it; elsewhere nothing is
 * consumed and the page scrolls. Once taken, [move] gets the value at the touch ([start]) and how far the finger went
 * down since it touched: the cap follows the finger from the touch on (no dead zone, then no jump, S30).
 * CMA-51: while the tutorial asks to lower a fader (a volumes step points at a strip), the whole fader takes the
 * finger, so the step's slide works from anywhere on it; outside that step F024 holds.
 */
internal fun Modifier.capDrag(
    capY: () -> Float, start: () -> Float, move: (from: Float, dy: Float) -> Unit, capX: ((width: Float) -> Float)? = null,
): Modifier =
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val anywhere = com.pocketstudio.app.tuto.TutoHints.active && com.pocketstudio.app.tuto.TutoHints.strip != null
            if (!anywhere && kotlin.math.abs(down.position.y - capY()) > CAP_GRAB_Y.toPx()) return@awaitEachGesture
            if (!anywhere && capX != null && kotlin.math.abs(down.position.x - capX(size.width.toFloat())) > CAP_GRAB_X.toPx()) return@awaitEachGesture
            val first = awaitVerticalTouchSlopOrCancellation(down.id) { c, _ -> c.consume() } ?: return@awaitEachGesture
            val from = start()
            move(from, first.position.y - down.position.y)
            verticalDrag(first.id) { c ->
                c.consume()
                move(from, c.position.y - down.position.y)
            }
        }
    }

/**
 * A strip's sheet: its volume and pan, M and S, its effects (the same box as under each sound),
 * « Ce qui bouge sur cette piste » and its curves.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StripSheet(
    info: StripInfo, c: Channel, actions: MixerActions, moves: Int, close: () -> Unit, openMoves: () -> Unit, openCurves: () -> Unit,
    openPads: () -> Unit = {},
) {
    val name = stripName(info.name)
    val index = info.ch
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Tour 9 (F025): the track's name stays above what scrolls (it went out at the top, « XY… »), whole on two lines at most.
    ScaledBottomSheet(
        onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("strip_sheet"), scrolls = true,
        header = {
            Row(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 4.dp, height = 22.dp).background(info.color ?: Neon.Cyan, RoundedCornerShape(2.dp)))
                com.pocketstudio.ui.WholeWordsText(
                    name, Modifier.padding(start = 8.dp).weight(1f).testTag("strip_sheet_title"), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = close, modifier = Modifier.testTag("strip_sheet_close")) { Text(tr("Fermer")) }
            }
            // P-02 (V2-313): over what scrolls, so it never leaves the screen.
            RecordingLight(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp).testTag("strip_sheet_recording"))
        },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = c.mute, onClick = { actions.toggleMute(index) }, label = { Text(tr("Muet")) }, colors = pillColors(Neon.Red), modifier = Modifier.testTag("sheet_mute_$index"))
                FilterChip(selected = c.solo, onClick = { actions.toggleSolo(index) }, label = { Text(tr("Solo")) }, colors = pillColors(), modifier = Modifier.testTag("sheet_solo_$index"))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Volume"), Modifier.weight(1f))
                Text(faderDb(c.volume), style = MonoStyle, color = Neon.Cyan)
            }
            ProSlider(value = c.volume, onValueChange = { actions.setVolume(index, it) }, label = tr("Volume"), valueText = faderDb(c.volume), modifier = Modifier.testTag("sheet_volume_$index"))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Place"))
                HelpDot(Glossary.PAN)
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                Text(consolePanLabel(c.pan), style = MonoStyle, color = Neon.Cyan)
            }
            // Safe at the edge (a back swipe closes the sheet, it never pans), centre caught, two touches = centre.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                com.pocketstudio.ui.PanSlider(
                    c.pan, { v -> actions.setPan(index, v) }, step = 0.01f, modifier = Modifier.weight(1f).testTag("sheet_pan_$index"),
                    label = tr("Place"), stateLabel = ::consolePanLabel,
                )
                // V1-215: the way back to the middle in sight, not only two touches nobody guesses.
                TextButton(
                    onClick = { actions.setPan(index, 0f) }, enabled = c.pan != 0f,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("sheet_pan_center_$index"),
                ) { Text(tr("Centre")) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = openMoves, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("strip_moves_$index")) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    // L02 (CMA-64): whole at 200 %, on as many lines as it takes (never « Ce qui bouge… »).
                    Text(" " + if (moves > 0) tr("Ce qui bouge (%d)", moves) else tr("Ce qui joue"), textAlign = TextAlign.Center)
                }
                OutlinedButton(onClick = openCurves, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("strip_curves_$index")) {
                    Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" " + tr("Courbes"), maxLines = 1)
                }
            }
            // L02 (CMA-72): the drums' sheet leads to each pad's own strip (« Caisse », « Clap ») and its reverb send.
            if (index == 0) {
                OutlinedButton(onClick = openPads, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("strip_pads_$index")) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" " + tr("  Effets du pad").trim(), maxLines = 2)
                }
            }
            Text(tr("Effets"), style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("effects_$index"))
            androidx.compose.runtime.CompositionLocalProvider(LocalFxTrackName provides name, LocalRecordingSaid provides true) { EffectsBox(index, c, actions) }
        }
    }
}

/**
 * Tour 9 (S34, seats 18 34: « Melodia » off-screen, nothing said): while more strips wait further on, an arrow
 * stands on the row's far edge (as on the Live's columns), « Voir les autres pistes »; a touch brings the last
 * ones in, and it goes.
 */
@Composable
internal fun MoreTracksTab(scroll: androidx.compose.foundation.ScrollState, tag: String, modifier: Modifier = Modifier) {
    if (!scroll.canScrollForward) return
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    // Report 0.22.1-7 (T11): a sideways slide started on the tab scrolls the strips, as one started on them does.
    val reverse = androidx.compose.foundation.gestures.ScrollableDefaults.reverseDirection(
        androidx.compose.ui.platform.LocalLayoutDirection.current, androidx.compose.foundation.gestures.Orientation.Horizontal, false,
    )
    Box(
        modifier.size(32.dp, 56.dp).clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)).background(Neon.Cyan.copy(alpha = 0.9f))
            .scrollable(scroll, androidx.compose.foundation.gestures.Orientation.Horizontal, reverseDirection = reverse)
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { scope.launch { scroll.animateScrollTo(scroll.maxValue) } }
            .semantics { contentDescription = tr("Voir les autres pistes") }.testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.size(24.dp))
    }
}

/**
 * Tour 9 (D12, seats 18 49 59: « Envoi réverbe » on the pad « Caisse », not found from the Mix): the pads'
 * effects and sends, a pad picked by its name, without leaving the Mix. [sounds] (lot REP-T17-MIX, T17-78): opened by
 * « Voir ses sons », it first lists the drums' sounds, each with its level and the way to its effects.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PadSheet(channels: List<Channel>, actions: MixerActions, padNames: (Int) -> String, sounds: Boolean = false, close: () -> Unit) {
    var listed by rememberSaveable { mutableStateOf(sounds) }
    var lane by rememberSaveable { mutableStateOf(0) }
    // V1-150: « Clap (pad 5) » is « Clap » where the pad's number is already said.
    val besidePad = { l: Int -> com.pocketstudio.model.DefaultNames.besideItsNumber(padNames(l), l) }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Tour 9 (F025, the same as a strip's sheet): the title stays above what scrolls.
    ScaledBottomSheet(
        onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("pad_sheet"), scrolls = true,
        header = {
            Row(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                com.pocketstudio.ui.WholeWordsText(
                    if (listed) tr("Voir ses sons") else tr("  Effets du pad").trim(), Modifier.weight(1f).testTag("pad_sheet_head"), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = close, modifier = Modifier.testTag("pad_sheet_close")) { Text(tr("Fermer")) }
            }
            // P-02 (V2-313): over what scrolls, so it never leaves the screen.
            RecordingLight(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp).testTag("pad_sheet_recording"))
        },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (listed) {
                for (l in 0 until com.pocketstudio.model.DrumPattern.PAD_COUNT) {
                    val pad = com.pocketstudio.model.Mixer.padChannel(l)
                    SoundRow(l, pad, padNames(l), channels.getOrElse(pad) { Channel() }, actions) { lane = l; listed = false }
                }
                return@Column
            }
            // The way back to the list this sound was picked from.
            if (sounds) TextButton(onClick = { listed = true }, modifier = Modifier.testTag("pad_sheet_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, Modifier.size(18.dp))
                Text(tr("Voir ses sons"), Modifier.padding(start = 8.dp))
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (l in 0 until com.pocketstudio.model.DrumPattern.PAD_COUNT) {
                    FilterChip(
                        selected = l == lane, onClick = { lane = l }, label = { Text(tr("Pad %1\$d · %2\$s", l + 1, besidePad(l)), maxLines = 1) },
                        colors = pillColors(), modifier = Modifier.testTag("pad_fx_$l"),
                    )
                }
            }
            val ch = com.pocketstudio.model.Mixer.padChannel(lane)
            Text(tr("Effets · %s", tr("pad %1\$d (%2\$s)", lane + 1, besidePad(lane))), style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("pad_sheet_title"))
            androidx.compose.runtime.key(lane) {
                androidx.compose.runtime.CompositionLocalProvider(LocalFxTrackName provides padNames(lane), LocalRecordingSaid provides true) { EffectsBox(ch, channels.getOrElse(ch) { Channel() }, actions) }
            }
        }
    }
}

/** One sound of the drums: its name, its level, its effects one touch away. */
@Composable
private fun SoundRow(lane: Int, index: Int, name: String, c: Channel, actions: MixerActions, effects: () -> Unit) {
    Column(Modifier.fillMaxWidth().testTag("console_pad_$lane")) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(faderDb(c.volume), style = MonoStyle, color = Neon.Cyan)
            val said = tr("Effets · %s", name)
            TextButton(onClick = effects, modifier = Modifier.semantics { contentDescription = said }.testTag("console_pad_fx_$lane")) { Text(tr("Effets")) }
        }
        ProSlider(
            value = c.volume, onValueChange = { actions.setVolume(index, it) }, label = tr("Volume de %s", name), valueText = faderDb(c.volume),
            modifier = Modifier.testTag("sheet_volume_$index"),
        )
    }
}

/** A strip's pan in words (« Gauche 30 », « Centre »): shown and said by TalkBack. */
internal fun consolePanLabel(v: Float): String {
    // L02 (DIALOG-88): « Gauche 30 % »: the scale said, as the macros' values.
    val pan = (v * 100).roundToInt()
    return when {
        pan < -2 -> tr("Gauche %s", com.pocketstudio.model.i18n.percent(-pan))
        pan > 2 -> tr("Droite %s", com.pocketstudio.model.i18n.percent(pan))
        else -> tr("Centre")
    }
}
