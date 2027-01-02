package com.pocketstudio.app.padlive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.session.PadClock
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadMode
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.hit
import com.pocketstudio.ui.padLight
import com.pocketstudio.ui.rememberPadLight

/**
 * Lot B3, « les lumières suivent le son »: how loud each pad sounds now, read from the engine once
 * a frame while something plays ([update]); a pad's light reads it when drawn ([of]). Nothing
 * reads or redraws while nothing plays: a still screen stays still.
 */
@Stable
class PadLevels {
    private val values = FloatArray(LivePads.ALL)
    private var frame by mutableLongStateOf(0L)

    /** A new frame: [read] fills the levels (the engine's, [com.pocketstudio.engine.NativeEngine.clipLevels]). */
    fun update(read: (FloatArray) -> Unit) {
        read(values)
        frame++
    }

    /** Everything went quiet: every light falls to nothing (one last redraw). */
    fun clear() {
        if (values.all { it == 0f }) return
        values.fill(0f)
        frame++
    }

    /** Pad [pad]'s level now (0..1), read when drawn. */
    fun of(pad: Int): Float {
        frame
        return values.getOrElse(pad) { 0f }
    }

    /** The loudest of [pads] now (the room's light in « Fête »). */
    fun loudest(pads: IntRange): Float {
        frame
        var m = 0f
        for (p in pads) if (p in values.indices && values[p] > m) m = values[p]
        return m
    }
}

/**
 * « Fête » (lot B3): the pads of the page shown on the whole screen, big, with the way out, ▶/■, the
 * pages and, by the thumb, « Tout couper », ● REC (V1-062) and three effects; the room's light follows the music (the loudest pad), each pad's light
 * its own sound. Nothing moves while nothing plays. The pads are played as on Pad Live (their
 * modes, their groups); a pad with no sound is left dark (sounds are chosen on Pad Live).
 */
@Composable
fun PartyScreen(
    ui: PadLiveUi,
    actions: PadLiveActions,
    clockOf: () -> Int,
    levels: PadLevels,
    readLevels: ((FloatArray) -> Unit)?,
    leave: () -> Unit,
    still: Boolean = false,
    record: @Composable () -> Unit = {},
) {
    val clock = remember { PadClock() }
    val statesNow by rememberUpdatedState(ui.states)
    val clipsNow by rememberUpdatedState(ui.pads.all)
    val clockNow by rememberUpdatedState(clockOf)
    val tempoNow by rememberUpdatedState(ui.tempoBpm)
    val barNow by rememberUpdatedState(ui.beatsPerBar)
    val readNow by rememberUpdatedState(readLevels)
    val active = !still && (ui.playing || ui.states.any { it != 0 })
    LaunchedEffect(active) {
        if (!active) {
            clock.stop()
            // Stopped: every light falls dark (a still capture keeps the levels it was given).
            if (!still) levels.clear()
            return@LaunchedEffect
        }
        val tick: (Long) -> Unit = { n ->
            clock.tick(n, clockNow(), statesNow, clipsNow, tempoNow, barNow)
            readNow?.let { levels.update(it) }
        }
        androidx.compose.runtime.withFrameNanos(tick)
        // Tour 10, ANIM-3: then on the shared grid of what moves, never at every vsync.
        com.pocketstudio.app.session.padClockLoop(tick)
    }
    val page = ui.page
    val first = PadLive.pad(page, 0)
    val pagePads = first until first + PadLive.PAGE_SIZE
    val glow = Neon.Amber
    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .drawBehind {
                // The room's light: a wide glow from below, as bright as the music is loud (none at rest).
                val loud = if (readLevels == null) 0f else levels.loudest(pagePads)
                if (loud > 0.002f) {
                    val a = (com.pocketstudio.ui.padLightFollow(loud) - com.pocketstudio.ui.PAD_LIGHT_FLOOR) / (1f - com.pocketstudio.ui.PAD_LIGHT_FLOOR)
                    drawRect(
                        Brush.radialGradient(
                            0f to glow.copy(alpha = 0.35f * a), 1f to Color.Transparent,
                            center = Offset(size.width / 2, size.height), radius = size.maxDimension * 0.9f,
                        ),
                    )
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("padlive_party"),
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // C18-live-103: on a narrow phone the gaps give way first, then the pages, never ✕ nor ▶/■ (the last of the row,
            // it was squeezed to a sliver).
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val pages = PadLive.PAGE_NAMES.size
                val gap = ((maxWidth - ROUND * 2 - PAGE * pages) / (pages + 3)).coerceIn(0.dp, 8.dp)
                val pageWidth = ((maxWidth - ROUND * 2) / pages).coerceAtMost(PAGE)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap)) {
                    RoundButton(Icons.Filled.Close, tr("Quitter les gros pads"), "padlive_party_leave", Neon.SurfaceHigh, Neon.TextPrimary, leave)
                    Spacer(Modifier.weight(1f))
                    PadLive.PAGE_NAMES.forEachIndexed { i, letter ->
                        val chosen = i == page
                        Box(
                            Modifier.size(width = pageWidth, height = PAGE).clip(RoundedCornerShape(12.dp)).background(if (chosen) Neon.SurfaceHigh else Color.Transparent)
                                .clickable(role = Role.Tab) { actions.setPage(i) }
                                .semantics { selected = chosen; contentDescription = tr("Page %s", letter) }
                                .testTag("padlive_party_page_$letter"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(letter, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (chosen) Neon.TextPrimary else Neon.TextSecondary)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    RoundButton(
                        if (ui.soundsNow) Icons.Filled.Stop else Icons.Filled.PlayArrow, if (ui.soundsNow) tr("Arrêter") else tr("Jouer"), "padlive_party_play",
                        if (ui.soundsNow) Neon.Acid else Neon.SurfaceHigh, if (ui.soundsNow) Color.Black else Neon.TextPrimary, actions.playOrStop(ui),
                    )
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val gap = 10.dp
                val w = (maxWidth - gap * 3) / 4
                val h = (maxHeight - gap * 3) / 4
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    for (row in 0 until PadLive.ROWS) {
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            for (col in 0 until PadLive.ROW_SIZE) {
                                val pad = PadLive.pad(page, row * PadLive.ROW_SIZE + col)
                                PartyPad(pad, ui, clock, levels.takeIf { readLevels != null }, Modifier.size(width = w, height = h), actions.touch, fill = actions.browse)
                            }
                        }
                    }
                }
            }
            // LP-42 (F45-B): with the big pads too, cut everything and hold an effect (the same buttons
            // as Pad Live's, so the same hands find them); the pads keep the rest of the screen.
            // Each button writes its word and what it does (« Écho · en sortie »): no « ? » needed (Help.kt, lot coquille4).
            val about = Modifier.fillMaxWidth()
                .semantics { set(com.pocketstudio.ui.HelpAbout, listOf("padlive_party_stop_all", "padlive_fx_party_echo", "padlive_fx_party_brake", "padlive_fx_party_stutter", "padlive_party_rec", "live_record")) }
                .testTag("padlive_party_tools")
            // V1-062: a performance starts and ends here too, its red light in sight.
            val red: @Composable () -> Unit = {
                StopAllButton(actions.stopAll, tag = "padlive_party_stop_all")
                Box(Modifier.testTag("padlive_party_rec")) { record() }
            }
            val effects: @Composable RowScope.(Dp) -> Unit = { side ->
                HeldEffect(tr("Écho"), tr("en sortie"), "party_echo", Modifier.weight(1f), side = side, hold = actions.echo)
                HeldEffect(tr("Chute"), tr("freinage"), "party_brake", Modifier.weight(1f), side = side, hold = actions.brake)
                HeldEffect(tr("Bégaie"), HeldFx.divisionWords(ui.chop), "party_stutter", Modifier.weight(1f), side = side, hold = actions.stutter)
            }
            val gap = Arrangement.spacedBy(8.dp)
            // Five buttons across a phone standing up (or with a big text) cut the effects' words (« beim Ausklang »,
            // « on the way out »): they get their own row there.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val wide = maxWidth
                if (wide < PARTY_STANDING || wide / LocalDensity.current.fontScale.coerceAtLeast(1f) < PARTY_ONE_ROW) {
                    Column(about, verticalArrangement = gap) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = gap) { effects(if (wide < 330.dp) 6.dp else 10.dp) }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = gap) { red() }
                    }
                } else {
                    Row(about, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = gap) {
                        red()
                        effects(10.dp)
                    }
            }
            }
        }
    }
}

/** « Gros pads »: how wide ✕ and ▶/■ are, and a page's letter. */
private val ROUND = 52.dp
private val PAGE = 44.dp

/** « Gros pads »: the least width (for the text's size) of its five buttons in one row. */
private val PARTY_ONE_ROW = 340.dp

/** Narrower than this, a phone standing up: never one row. */
private val PARTY_STANDING = 480.dp

@Composable
private fun RoundButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tag: String, bg: Color, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(ROUND).clip(CircleShape).background(bg).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }.testTag(tag),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription = null, tint = tint) }
}

/**
 * C18-live-126: the finger that pressed a pad is followed until it leaves. On a [shot] pad (« Coup », no music playing), every other finger that comes
 * down while one still holds is a hit of its own ([again]): two fingers rolling lost every hit that overlapped the one
 * before. A loop and « tenir » answer one finger at a time, as before. A finger where [plays] is false does nothing.
 */
internal suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.fingersUp(
    shot: Boolean, plays: (androidx.compose.ui.geometry.Offset) -> Boolean = { true }, again: () -> Unit,
) {
    if (!shot) {
        waitForUpOrCancellation()
        return
    }
    while (true) {
        val changes = awaitPointerEvent().changes
        changes.forEach { if (it.changedToDown() && plays(it.position)) again() }
        if (changes.none { it.pressed } || changes.any { it.isConsumed }) return
    }
}

/** One big pad of « Fête »: its colour, its name in big, its light following its sound. */
@Composable
private fun PartyPad(pad: Int, ui: PadLiveUi, clock: PadClock, levels: PadLevels?, modifier: Modifier, touch: (Int, Boolean) -> Unit, fill: (Int) -> Unit) {
    val clip = ui.pads.at(pad)
    val state = ui.states.getOrElse(pad) { 0 }
    val haptics = LocalHapticFeedback.current
    val light = rememberPadLight()
    val color = clip?.let { livePadColor(it, pad % PadLive.PAGE_SIZE) } ?: Neon.Surface
    val shape = RoundedCornerShape(20.dp)
    val touchNow by rememberUpdatedState(touch)
    val has = clip != null
    // While the music plays a hit waits for its beat and a second touch takes it back (ClipLauncher.toggle): one finger then.
    val shotNow by rememberUpdatedState(!ui.playing && clip != null && PadLive.modeOf(clip) == PadMode.SHOT)
    val loops = clip != null && !clip.oneShot
    val beats = clip?.beats ?: 4
    Box(
        modifier.clip(shape)
            .background(if (clip == null) Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.02f), Color.Transparent))
                else Brush.verticalGradient(listOf(lerp(Neon.SurfaceHigh, color, 0.6f), lerp(Color.Black, color, 0.3f))))
            .border(1.dp, Color.White.copy(alpha = if (clip == null) 0.05f else 0.12f), shape)
            .padLight(
                light, color, playing = has && state == 2, waiting = has && state == 1,
                progress = if (loops) ({ clock.position(pad, beats) }) else null,
                veil = ui.effectHeld && state == 2, corner = 20.dp, touchable = has,
                level = levels?.let { l -> { l.of(pad) } },
            )
            .then(
                // V2-363: an empty pad did nothing, without a word: it opens the choice of its sound, as in Pad Live.
                if (!has) Modifier.clickable(onClickLabel = tr("Choisir un son"), role = Role.Button) { fill(pad) } else Modifier.pointerInput(pad) {
                    awaitEachGesture {
                        awaitFirstDown()
                        val localPad = pad
                        haptics.hit()
                        touchNow(localPad, true)
                        try {
                            fingersUp(shotNow) { haptics.hit(); touchNow(localPad, true) }
                        } finally {
                            // A pad emptied or a party closed under the finger still lets go (fix 2, n° 2).
                            touchNow(localPad, false)
                        }
                    }
                },
            )
            .semantics(mergeDescendants = true) {
                contentDescription = padDescription(pad, clip, state)
                if (has) role = Role.Button
                padActions(this, pad, has, touchNow)
            }
            .testTag("padlive_party_pad_$pad"),
        contentAlignment = Alignment.Center,
    ) {
        if (clip != null) {
            // Audit stage 1: whole words, smaller before « … » (« Boucle de ki… », « Monté/e » on a small phone;
            // V1-124: « Charlesto/n » on the smallest).
            com.pocketstudio.ui.FitText(
                DefaultNames.shownSample(clip.name), Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                style = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, lineHeight = 22.sp), color = Neon.TextPrimary, fontWeight = FontWeight.Bold,
                maxLines = 3, min = 9.sp, textAlign = TextAlign.Center,
            )
        }
    }
}
