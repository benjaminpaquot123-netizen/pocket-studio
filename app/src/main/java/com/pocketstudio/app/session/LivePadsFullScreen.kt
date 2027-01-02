package com.pocketstudio.app.session

import com.pocketstudio.app.live.loopsOn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Delete
import com.pocketstudio.model.padGrid
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.live.HideSystemBars
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.TrackRoles
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.WholeWordsText
import com.pocketstudio.ui.TrackColors
import com.pocketstudio.ui.trackColor
import com.pocketstudio.ui.padLight
import com.pocketstudio.ui.rememberPadLight
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The live pads on the whole screen, to play them on stage: big pads in their sound's colour, a
 * playing pad lit and breathing on the beat with its loop going round its edge, a queued pad
 * blinking (its edge empties until the launch line), a one-shot flashing. Above: back, tempo,
 * bar.beat, ▶/■, « Tout couper » and « Effets », which slides the live effects in (from below
 * upright, from the side lying down). Everything that moves is read when drawn: neither the beat
 * nor a loop's progress recompose a pad.
 */
@Composable
fun LivePadsFullScreen(
    ui: LivePadsUi,
    actions: LivePadsActions,
    close: () -> Unit,
    tempoBpm: Double,
    beatsPerBar: Int,
    playing: Boolean,
    /** Transport steps since play (-1: stopped), read only by the pads' clock. */
    clockOf: () -> Int,
    colorOf: (Int, LiveClip) -> Color = { i, clip -> livePadColor(clip, i) },
    togglePlay: (() -> Unit)? = null,
    effects: @Composable (Modifier) -> Unit,
    /** ● in the bar: the Live take, the pads recorded with it (null: none). */
    record: (@Composable () -> Unit)? = null,
    /** Under the bar: the take's line (REC, then « Morceau écrit »), given by the app. */
    banner: (@Composable () -> Unit)? = null,
    /** « − 113 + » in the bar, a touch on the figure opens the tempo sheet (null: the tempo shown only). */
    tempo: StageTempo? = null,
) {
    androidx.compose.runtime.LaunchedEffect(Unit) { actions.opened() }
    HideSystemBars(true)
    if (androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current != null) {
        androidx.activity.compose.BackHandler(onBack = close)
    }
    var fxOpen by rememberSaveable { mutableStateOf(false) }
    // The pad whose sound is being chosen (« Pad 8 : qu'est-ce que tu mets dessus ? »).
    var choosing by rememberSaveable { mutableStateOf<Int?>(null) }
    // C18-morceau-28/29: the pad the microphone was asked for: only its sheet shows the recording, which ends with it.
    var recordingOn by rememberSaveable { mutableStateOf<Int?>(null) }
    var heard by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(ui.recording != null, choosing) {
        if (ui.recording == null) {
            // Not before it began: the microphone may be asked for first.
            if (heard) { heard = false; recordingOn = null }
        } else {
            heard = true
            if (recordingOn != null && choosing != recordingOn) { recordingOn = null; actions.stopRecord() }
        }
    }
    val clock = remember { PadClock() }
    val statesNow by rememberUpdatedState(ui.states)
    val clipsNow by rememberUpdatedState(ui.pads.clips)
    val clockNow by rememberUpdatedState(clockOf)
    val tempoNow by rememberUpdatedState(tempoBpm)
    val barNow by rememberUpdatedState(beatsPerBar)
    // One frame clock for every pad, only while something moves (the transport, a pad on or queued).
    val active = playing || ui.states.any { it != 0 }
    LaunchedEffect(active) {
        if (!active) {
            clock.stop()
            return@LaunchedEffect
        }
        val tick: (Long) -> Unit = { n -> clock.tick(n, clockNow(), statesNow, clipsNow, tempoNow, barNow) }
        // A first frame as an ordinary one (shown even where endless animations are held, as in tests).
        androidx.compose.runtime.withFrameNanos(tick)
        padClockLoop(tick)
    }
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(lerp(Neon.Background, Color.Black, 0.25f), lerp(Neon.Background, Color.Black, 0.55f))))
            // Nothing under this page takes a touch meant for it.
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false) } }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("live_pads_full"),
    ) {
        // Upright the effects come up from below (a handle under the pads); lying down, from the side
        // (« Effets » in the bar on top).
        val landscape = maxWidth > maxHeight
        val wholeHeight = maxHeight
        val wholeWidth = maxWidth
        val pads: @Composable (Modifier) -> Unit = { m ->
            PadGrid(ui, actions, clock, colorOf, beatsPerBar, { choosing = it }, m)
        }
        Column(Modifier.fillMaxSize()) {
            StageBar(
                tempoBpm, beatsPerBar, playing || ui.loopsOn(), clock, fxOpen, close,
                // Tour 6, padlive2 (P4, control seat Ab-3 écrans 20, 24): loops playing on their own show ■, a touch cuts them.
                togglePlay?.let { play -> if (!playing && ui.loopsOn()) actions.stopAll else play }, actions.stopAll, if (landscape) ({ fxOpen = !fxOpen }) else null, record, tempo)
            banner?.invoke()
            PadsHeader(ui, actions)
            if (landscape) {
                val panelWidth = if (wholeWidth >= 900.dp) 420.dp else minOf(380.dp, wholeWidth * 0.5f)
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    pads(Modifier.weight(1f).fillMaxHeight())
                    AnimatedVisibility(
                        fxOpen,
                        enter = slideInHorizontally(tween(220)) { it } + expandHorizontally(tween(220)),
                        exit = slideOutHorizontally(tween(180)) { it } + shrinkHorizontally(tween(180)),
                    ) {
                        FxPanel(sideways = true, { fxOpen = false }, effects, Modifier.width(panelWidth).fillMaxHeight())
                    }
                }
            } else {
                val panelHeight = (wholeHeight * 0.5f).coerceIn(minOf(300.dp, wholeHeight), 520.dp)
                pads(Modifier.fillMaxWidth().weight(1f))
                AnimatedVisibility(
                    fxOpen,
                    enter = slideInVertically(tween(220)) { it } + expandVertically(tween(220)),
                    exit = slideOutVertically(tween(180)) { it } + shrinkVertically(tween(180)),
                ) {
                    FxPanel(sideways = false, { fxOpen = false }, effects, Modifier.fillMaxWidth().height(panelHeight))
                }
                if (!fxOpen) FxHandle { fxOpen = true }
            }
        }
    }
    choosing?.let { pad ->
        PadChooser(
            pad, ui, actions, close = { choosing = null }, leave = close, recordsHere = recordingOn == pad,
            record = actions.record?.let { rec -> { recordingOn = pad; rec(pad) } },
            stop = { recordingOn = null; actions.stopRecord() },
        )
    }
}

/**
 * « Pad 8 : qu'est-ce que tu mets dessus ? »: the one sound browser, on « Ma bibliothèque » or on
 * the app's sounds, or the microphone; for a pad with a sound (a long press), also its settings
 * (on the page below) and « Vider ».
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PadChooser(
    pad: Int, ui: LivePadsUi, actions: LivePadsActions, close: () -> Unit, leave: () -> Unit,
    recordsHere: Boolean, record: (() -> Unit)?, stop: () -> Unit,
) {
    val clip = ui.pads.clips.getOrNull(pad)
    val state = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    com.pocketstudio.ui.ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("live_pad_chooser"), scrolls = true) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WholeWordsText(
                tr("Pad %s du Live : qu'est-ce que tu mets dessus ?", com.pocketstudio.app.padlive.padName(pad)),
                style = MaterialTheme.typography.titleLarge, color = Neon.TextPrimary, fontWeight = FontWeight.Bold,
            )
            if (clip != null) {
                Text(tr("Maintenant : %s", DefaultNames.shownSample(clip.name)), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
            }
            val secs = ui.recording.takeIf { recordsHere }
            if (secs != null) {
                // The microphone records onto this pad: its time, and « Arrêter » puts it on.
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Neon.SurfaceHigh).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(14.dp).clip(RoundedCornerShape(7.dp)).background(Neon.Red))
                    Text(
                        tr("Enregistrement… %s s", "%.1f".format(com.pocketstudio.model.i18n.I18n.lang.locale, secs)),
                        Modifier.padding(start = 10.dp).weight(1f), style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary,
                    )
                    androidx.compose.material3.Button(
                        onClick = { stop(); close() },
                        modifier = Modifier.testTag("live_chooser_stop"),
                    ) { Text(tr("Arrêter")) }
                }
            } else {
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceTile(Icons.Filled.LibraryMusic, tr("Ma bibliothèque"), "live_chooser_mine", Modifier.weight(1f)) { close(); actions.browse(pad, true) }
                    ChoiceTile(Icons.Filled.GraphicEq, tr("Sons de l'appli"), "live_chooser_app", Modifier.weight(1f)) { close(); actions.browse(pad, false) }
                    record?.let { rec ->
                        ChoiceTile(Icons.Filled.Mic, tr("Enregistrer"), "live_chooser_record", Modifier.weight(1f)) { rec() }
                    }
                }
                if (clip != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { close(); leave(); actions.edit(pad) },
                            modifier = Modifier.weight(1f).testTag("live_chooser_settings"),
                            contentPadding = SHEET_BUTTON_PADDING,
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            SheetButtonWord(tr("Régler"))
                        }
                        // Step 7e: the pad's sound for every project.
                        androidx.compose.material3.OutlinedButton(
                            onClick = { actions.keep(pad); close() },
                            modifier = Modifier.weight(1f).testTag("live_chooser_keep"),
                            contentPadding = SHEET_BUTTON_PADDING,
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            SheetButtonWord(tr("Garder"))
                        }
                        ClearPadButton(pad, Modifier.weight(1f).testTag("live_chooser_clear")) { actions.clear(pad); close() }
                    }
                }
            }
        }
    }
}

/** One of the chooser's three big choices: an icon over its name. */
@Composable
private fun ChoiceTile(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tag: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.fillMaxHeight().heightIn(min = 88.dp).clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(lerp(Neon.SurfaceHigh, Color.White, 0.05f), Neon.SurfaceHigh)))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Neon.Amber, modifier = Modifier.size(28.dp))
        WholeWordsText(label, Modifier.padding(top = 6.dp), color = Neon.TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge, maxLines = 2)
    }
}

/** The tempo in the pads' bar: − and + a BPM, a touch on the figure for the tempo sheet. */
class StageTempo(val nudge: (Int) -> Unit, val open: () -> Unit)

/** Over the pads: how to play them, and « Pads − 8 + » (never fewer pads than the last one with a sound). */
@Composable
private fun PadsHeader(ui: LivePadsUi, actions: LivePadsActions) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 10.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // C18T-36 (C18-langues-08): whole down to « changer », at 130 % too.
        // V2-335: « − » that cannot go lower says why, in the same place, until the pads change.
        val why = whyNotFewer(ui.pads)
        var asked by remember(ui.pads) { mutableStateOf(false) }
        val reason = why?.takeIf { asked && ui.busy == null }
        WholeWordsText(
            ui.busy ?: reason ?: tr("Touche : jouer · appui long : changer"),
            Modifier.weight(1f).then(if (reason != null) Modifier.testTag("live_pads_why").semantics { liveRegion = LiveRegionMode.Polite } else Modifier),
            style = MaterialTheme.typography.bodyMedium,
            color = if (ui.busy != null || reason != null) Neon.Amber else Neon.TextSecondary, maxLines = if (reason != null) 5 else 3,
        )
        val shape = RoundedCornerShape(14.dp)
        Row(
            Modifier.clip(shape).background(Neon.Surface).padding(start = 12.dp).testTag("live_pads_size"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tr("Pads"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary, maxLines = 1)
            val less = ui.pads.stepped(-1)
            val more = ui.pads.stepped(+1)
            IconButton(
                onClick = { if (why != null) asked = true else actions.setSize(less) },
                enabled = less != ui.pads.size || why != null, modifier = Modifier.testTag("live_pads_less"),
            ) {
                Icon(Icons.Filled.Remove, contentDescription = tr("Moins de pads"), tint = if (why != null) Neon.TextSecondary.copy(alpha = 0.5f) else LocalContentColor.current)
            }
            Text("${ui.pads.size}", style = MonoStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold), color = Neon.TextPrimary, maxLines = 1,
                modifier = Modifier.testTag("live_pads_count"))
            IconButton(onClick = { actions.setSize(more) }, enabled = more != ui.pads.size, modifier = Modifier.testTag("live_pads_more")) {
                Icon(Icons.Filled.Add, contentDescription = tr("Plus de pads"))
            }
        }
    }
}

/** Upright, under the pads: « Effets live » and ⌃, a touch slides the effects up. */
@Composable
private fun FxHandle(open: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 8.dp).height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(lerp(Neon.SurfaceHigh, Color.White, 0.04f), Neon.Surface)))
            .clickable(role = Role.Button, onClick = open)
            .testTag("live_pads_fx_toggle"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Tune, contentDescription = null, tint = Neon.Acid)
        Text(tr("Effets live"), Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.titleSmall, color = Neon.TextPrimary, maxLines = 1)
        Icon(Icons.Filled.ExpandLess, contentDescription = null, tint = Neon.TextSecondary)
    }
}

/** The bar on top: back, tempo and bar.beat with its beat lights, ▶/■, « Tout couper », « Effets ». */
@Composable
private fun StageBar(
    tempoBpm: Double,
    beatsPerBar: Int,
    playing: Boolean,
    clock: PadClock,
    fxOpen: Boolean,
    close: () -> Unit,
    togglePlay: (() -> Unit)?,
    stopAll: () -> Unit,
    /** Lying down: « Effets » here (upright: the handle under the pads). */
    toggleFx: (() -> Unit)?,
    record: (@Composable () -> Unit)? = null,
    tempo: StageTempo? = null,
) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val wide = maxWidth >= 600.dp
    Row(
        Modifier.fillMaxWidth().height(64.dp).padding(horizontal = if (wide) 6.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        // C18T-36 (C18-langues-07): on a phone the room goes to « Tout couper », not to the gaps (REC's time is wide).
        horizontalArrangement = Arrangement.spacedBy(if (wide) 6.dp else 2.dp),
    ) {
        IconButton(onClick = close, modifier = Modifier.testTag("live_pads_full_close")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Quitter le plein écran"))
        }
        if (wide) Text(tr("Pads du morceau"), style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, maxLines = 1)
        Spacer(Modifier.weight(1f))
        BeatCounter(tempoBpm, beatsPerBar, clock, tempo, showBar = wide || tempo == null)
        Spacer(Modifier.weight(1f))
        if (togglePlay != null) {
            StageButton(
                if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, null,
                if (playing) tr("Arrêter") else tr("Lecture"), lit = playing, accent = Neon.Acid, tag = "live_pads_full_play", onClick = togglePlay,
            )
        }
        record?.invoke()
        // Lot 2 (audit 35): never a second red circle without a word next to REC; narrow, the word goes under the icon (as REC's).
        if (wide) {
            StageButton(Icons.Filled.StopCircle, tr("Tout couper"), tr("Tout couper"), lit = false, accent = Neon.Red, tag = "live_pads_full_stop", tint = Neon.Red, onClick = stopAll)
        } else {
            Column(
                Modifier.widthIn(min = 56.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = tr("Tout couper"), onClick = stopAll)
                    .semantics { contentDescription = tr("Tout couper") }
                    .padding(horizontal = 4.dp).testTag("live_pads_full_stop"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Filled.StopCircle, contentDescription = null, tint = Neon.Red, modifier = Modifier.size(26.dp))
                com.pocketstudio.ui.FitText(tr("Tout couper"), style = MaterialTheme.typography.labelSmall, color = Neon.TextPrimary, maxLines = 2, min = 8.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        if (toggleFx != null) StageButton(Icons.Filled.Tune, tr("Effets"), tr("Effets"), lit = fxOpen, accent = Neon.Cyan, tag = "live_pads_fx_toggle", onClick = toggleFx)
    }
}

@Composable
private fun StageButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String?,
    description: String,
    lit: Boolean,
    accent: Color,
    tag: String,
    /** The icon's own colour while not lit (« Tout couper » in red). */
    tint: Color? = null,
    onClick: () -> Unit,
) {
    Row(
        Modifier.height(48.dp).clip(RoundedCornerShape(24.dp))
            .background(if (lit) accent else Neon.SurfaceHigh)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .semantics {
                contentDescription = description
                selected = lit
            }
            .padding(horizontal = if (label == null) 12.dp else 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val ink = if (lit) Neon.OnAccent else Neon.TextPrimary
        Icon(icon, contentDescription = null, tint = if (lit) ink else tint ?: ink)
        if (label != null) com.pocketstudio.ui.FitText(label, Modifier.padding(start = 6.dp), MaterialTheme.typography.labelLarge, color = ink)
    }
}

/**
 * « 128 BPM » and « 5.3 » (bar.beat), with a light per beat of the bar, the one playing lit (the
 * bar's first in orange). The numbers change once a beat; the lights are redrawn, not recomposed.
 */
@Composable
private fun BeatCounter(tempoBpm: Double, beatsPerBar: Int, clock: PadClock, tempo: StageTempo? = null, showBar: Boolean = true) {
    val beat by remember(clock) { derivedStateOf { clock.beat().let { if (it < 0) -1 else floor(it).toInt() } } }
    val bpb = beatsPerBar.coerceAtLeast(1)
    val shown = "${tempoBpm.roundToInt()}"
    Row(
        (if (tempo == null) Modifier.semantics(mergeDescendants = true) {} else Modifier).testTag("live_pads_full_beat"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (tempo != null) {
            TempoStepper(shown, tempo)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(shown, style = MonoStyle.copy(fontSize = 18.sp), color = Neon.TextPrimary, maxLines = 1)
                Text(tr("BPM"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 1)
            }
        }
        if (showBar) Text(
            if (beat < 0) "–.–" else "${beat / bpb + 1}.${beat % bpb + 1}",
            style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = if (beat < 0) Neon.TextSecondary else Neon.TextPrimary, maxLines = 1,
        )
        val first = Neon.Cyan
        val other = Neon.Acid
        val off = Color.White.copy(alpha = 0.14f)
        // Narrow with « − 113 + »: the pads themselves pulse on the beat, the lights give their room.
        if (showBar) Canvas(Modifier.size(width = (12 * bpb).dp, height = 14.dp)) {
            val b = clock.beat()
            val now = if (b < 0) -1 else floor(b).toInt() % bpb
            val fade = if (b < 0) 0f else (1f - (b - floor(b)).toFloat()).let { it * it }
            val step = size.width / bpb
            for (k in 0 until bpb) {
                val c = Offset(step * (k + 0.5f), size.height / 2)
                val on = if (k == now) 0.45f + 0.55f * fade else 0f
                drawCircle(off, radius = 4.dp.toPx(), center = c)
                if (on > 0f) {
                    val color = if (k == 0) first else other
                    drawCircle(color.copy(alpha = 0.35f * on), radius = 7.dp.toPx(), center = c)
                    drawCircle(color.copy(alpha = on), radius = 4.dp.toPx(), center = c)
                }
            }
        }
    }
}

/** « − 113 + »: a BPM less or more (held: they repeat), the figure opens the tempo sheet. */
@Composable
private fun TempoStepper(shown: String, tempo: StageTempo) {
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.clip(shape).background(Neon.Surface), verticalAlignment = Alignment.CenterVertically) {
        com.pocketstudio.app.ui.RepeatingIconButton({ tempo.nudge(-1) }, Modifier.size(48.dp).testTag("live_pads_tempo_minus")) {
            Icon(Icons.Filled.Remove, contentDescription = tr("Tempo moins"), modifier = Modifier.size(20.dp))
        }
        Column(
            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClickLabel = tr("Changer le tempo"), onClick = tempo.open)
                .semantics(mergeDescendants = true) { contentDescription = tr("Tempo : %d BPM", shown.toIntOrNull() ?: 0) }
                .padding(horizontal = 4.dp).testTag("live_pads_tempo"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(shown, style = MonoStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold), color = Neon.Amber, maxLines = 1)
            Text(tr("BPM"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 1)
        }
        com.pocketstudio.app.ui.RepeatingIconButton({ tempo.nudge(+1) }, Modifier.size(48.dp).testTag("live_pads_tempo_plus")) {
            Icon(Icons.Filled.Add, contentDescription = tr("Tempo plus"), modifier = Modifier.size(20.dp))
        }
    }
}

/**
 * The pads in 2, 3 or 4 columns of full rows, square or a little wide ([padGrid]): the columns
 * giving the biggest pads win, and the room left over stays above them, under the thumb.
 */
@Composable
private fun PadGrid(
    ui: LivePadsUi,
    actions: LivePadsActions,
    clock: PadClock,
    colorOf: (Int, LiveClip) -> Color,
    beatsPerBar: Int,
    choose: (Int) -> Unit,
    modifier: Modifier,
) = BoxWithConstraints(modifier.padding(12.dp), contentAlignment = Alignment.BottomCenter) {
    val count = ui.pads.size.coerceIn(1, LivePads.MAX)
    val gap = 12.dp
    val grid = padGrid(count, maxWidth.value, maxHeight.value, gap.value)
    val cols = grid.cols
    val rows = grid.rows
    val padW = grid.padW.dp
    val padH = grid.padH.dp
    val big = minOf(padW, padH) >= 140.dp
    Column(verticalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.testTag("live_pads_grid")) {
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (c in 0 until cols) {
                    val i = r * cols + c
                    if (i >= count) {
                        Spacer(Modifier.size(padW, padH))
                        continue
                    }
                    val clip = ui.pads.clips.getOrNull(i)
                    StagePad(
                        i, clip, ui.states.getOrElse(i) { 0 }, clip?.let { colorOf(i, it) } ?: Neon.SurfaceHigh, clock, beatsPerBar, big,
                        Modifier.size(padW, padH),
                        // An empty pad asks what goes on it; a long press changes a pad's sound.
                        onTap = { if (clip == null) choose(i) else actions.tap(i) },
                        onLong = { choose(i) },
                        onCut = actions.cut?.let { cut -> { cut(i) } },
                    )
                }
            }
        }
    }
}


/**
 * A big pad: its colour in a gradient, lit when it plays, its edge filling up with the loop; a
 * queued pad's edge blinks and empties until its launch; a one-shot flashes when it fires. A
 * one-shot fires on the finger's down (a light buzz), like a controller's pad; a loop, quantised to
 * the beat anyway, when the finger lifts, so a long press ([onLong]: change its sound) never
 * switches it on.
 */
@Composable
private fun StagePad(
    i: Int,
    clip: LiveClip?,
    state: Int,
    color: Color,
    clock: PadClock,
    beatsPerBar: Int,
    big: Boolean,
    modifier: Modifier,
    onTap: () -> Unit,
    onLong: () -> Unit,
    onCut: (() -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
    val tap by rememberUpdatedState(onTap)
    val long by rememberUpdatedState(onLong)
    val cut by rememberUpdatedState(onCut)
    val stateNow by rememberUpdatedState(state)
    val early by rememberUpdatedState(clip?.oneShot == true)
    val lit = animateFloatAsState(if (state == 2) 1f else 0f, tween(200), label = "stage-lit")
    val light = rememberPadLight()
    val oneShot = clip?.oneShot == true
    val beats = clip?.beats ?: 4
    val radius = if (big) 22.dp else 16.dp
    val surface = Neon.Surface
    val surfaceHigh = Neon.SurfaceHigh
    Box(
        modifier
            // n° 25: the pad's fill and edge, still; what plays wears the one light of every pad
            // (inner light, the loop's ring, the finger's ripple): nothing breathes or blinks.
            .drawWithCache {
                val r = radius.toPx()
                val corner = CornerRadius(r)
                val litBrush = Brush.verticalGradient(listOf(lerp(color, Color.White, 0.22f), color, lerp(color, Color.Black, 0.38f)))
                val idleBrush = Brush.verticalGradient(listOf(lerp(surfaceHigh, color, 0.42f), lerp(surface, color, 0.16f)))
                val emptyBrush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.035f), Color.Black.copy(alpha = 0.2f)))
                val gloss = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent), endY = size.height * 0.5f)
                onDrawBehind {
                    val on = lit.value
                    when {
                        clip == null -> drawRoundRect(emptyBrush, cornerRadius = corner)
                        else -> {
                            drawRoundRect(idleBrush, cornerRadius = corner)
                            if (on > 0f) drawRoundRect(litBrush, cornerRadius = corner, alpha = on)
                        }
                    }
                    drawRoundRect(gloss, cornerRadius = corner)
                    drawRoundRect(Color.White.copy(alpha = if (clip == null) 0.07f else 0.14f), cornerRadius = corner, style = Stroke(1.dp.toPx()))
                }
            }
            .padLight(
                light, color, playing = clip != null && state == 2, waiting = clip != null && state == 1,
                progress = if (clip != null && !oneShot) ({ clock.position(i, beats) }) else null,
                corner = radius, touchable = clip != null,
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val fired = early
                    if (fired) tap()
                    var held = false
                    val up = try {
                        withTimeout(viewConfiguration.longPressTimeoutMillis) { waitForUpOrCancellation() }
                    } catch (_: PointerEventTimeoutCancellationException) {
                        held = true
                        null
                    }
                    if (held) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        // V1-140: the hit left with the finger, to play on time; this touch was for the settings:
                        // it is silenced, or taken back while it still waits for its beat (ClipLauncher.toggle).
                        if (fired) cut?.invoke() ?: run { if (stateNow == 1) tap() }
                        long()
                        // The rest of this touch is the long press's: nothing else fires until the finger lifts.
                        do {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        } while (event.changes.any { it.pressed })
                    } else if (up != null && !fired) {
                        tap()
                    }
                }
            }
            .semantics {
                val what = when {
                    clip == null -> tr("vide")
                    state == 2 -> tr("joue")
                    state == 1 -> tr("en attente")
                    else -> tr("prêt")
                }
                contentDescription = "${clip?.name?.let(DefaultNames::shownSample) ?: tr("Pad %s du Live", com.pocketstudio.app.padlive.padName(i))} · $what"
                role = Role.Button
                onClick { tap(); true }
                onLongClick(tr("Changer le son")) { long(); true }
            }
            .testTag("live_full_pad_$i"),
        contentAlignment = Alignment.Center,
    ) {
        PadFace(clip, state, color, big, beatsPerBar)
    }
}

/** What a pad says: its family's icon, its name, then « 2 mesures » / « une fois » or that it waits. */
@Composable
private fun PadFace(clip: LiveClip?, state: Int, color: Color, big: Boolean, beatsPerBar: Int) {
    if (clip == null) {
        Text("+", color = Neon.TextSecondary.copy(alpha = 0.6f), fontSize = if (big) 36.sp else 28.sp, fontWeight = FontWeight.Light)
        return
    }
    val ink = when {
        state == 2 && color.luminance() > 0.45f -> Color(0xFF11151A)
        state == 2 -> Color.White
        else -> Neon.TextPrimary
    }
    val name = DefaultNames.shownSample(clip.name)
    val lineHeight = if (big) 25.sp else 18.sp
    val iconSize = if (big) 30.dp else 22.dp
    val lengthStyle = MaterialTheme.typography.labelMedium
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.padding(horizontal = 3.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        // A low pad (16 of them on a small phone): the name's line comes before the icon, it was sliced in two under it.
        val iconFits = with(androidx.compose.ui.platform.LocalDensity.current) { maxHeight >= iconSize + NAME_TOP + (lineHeight.toPx() + lengthStyle.lineHeight.toPx()).toDp() }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (iconFits) Icon(
                looksOf(PadLooks.nameFor(clip)).icon, contentDescription = null,
                tint = if (state == 2) ink.copy(alpha = 0.8f) else color,
                modifier = Modifier.size(iconSize),
            )
            WholeWordsText(
                // The line under it takes its room first (C18T-36, C18-langues-09).
                name, Modifier.weight(1f, fill = false).padding(start = 7.dp, end = 7.dp, top = NAME_TOP), color = ink, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = if (big) 22.sp else 16.sp, lineHeight = lineHeight), maxLines = 2,
            )
            // V2-270: nearer the pad's edges than its name: « 6 Schläge » was cut in large letters.
            com.pocketstudio.ui.FitText(
                when {
                    state == 1 -> tr("en attente")
                    clip.oneShot -> tr("une fois")
                    else -> loopLabel(clip.beats, beatsPerBar)
                },
                color = ink.copy(alpha = 0.72f), style = lengthStyle, maxLines = 1,
            )
        }
    }
}

/** Over a pad's name. */
private val NAME_TOP = 4.dp

/** AIL-39: in bars of the song's own measure (three beats are a bar in 3/4). */
private fun loopLabel(beats: Int, beatsPerBar: Int) = when {
    beats < beatsPerBar || beats % beatsPerBar.coerceAtLeast(1) != 0 -> com.pocketstudio.model.i18n.trCount(beats, "1 temps", "%d temps")
    else -> com.pocketstudio.app.ui.barsShort(beats / beatsPerBar.coerceAtLeast(1))
}

/** The effects slid in: a title with ✕, then the live effects themselves. */
@Composable
private fun FxPanel(sideways: Boolean, close: () -> Unit, effects: @Composable (Modifier) -> Unit, modifier: Modifier) {
    val shape = if (sideways) RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp) else RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    Column(
        modifier.clip(shape)
            .background(Brush.verticalGradient(listOf(lerp(Neon.Surface, Color.White, 0.04f), Neon.Surface)))
            .testTag("live_pads_fx_panel"),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 4.dp, height = 16.dp).clip(RoundedCornerShape(2.dp)).background(Neon.Acid))
            Text(tr("Effets live"), Modifier.padding(start = 8.dp).weight(1f), style = MaterialTheme.typography.titleSmall, color = Neon.TextPrimary, maxLines = 1)
            IconButton(onClick = close, modifier = Modifier.testTag("live_pads_fx_close")) {
                Icon(Icons.Filled.Close, contentDescription = tr("Fermer"))
            }
        }
        effects(Modifier.fillMaxWidth().weight(1f).padding(start = 10.dp, end = 10.dp, bottom = 10.dp))
    }
}

/**
 * A rounded rectangle's outline as one path starting at the middle of its top edge and going
 * clockwise, inset by [inset]: a part of it shows how far a loop has gone.
 */
private fun outlineFromTop(size: Size, radius: Float, inset: Float): Path {
    val l = inset
    val t = inset
    val r = size.width - inset
    val b = size.height - inset
    val rad = radius.coerceAtMost(minOf(r - l, b - t) / 2).coerceAtLeast(0f)
    val d = rad * 2
    return Path().apply {
        moveTo((l + r) / 2, t)
        lineTo(r - rad, t)
        arcTo(Rect(r - d, t, r, t + d), -90f, 90f, false)
        lineTo(r, b - rad)
        arcTo(Rect(r - d, b - d, r, b), 0f, 90f, false)
        lineTo(l + rad, b)
        arcTo(Rect(l, b - d, l + d, b), 90f, 90f, false)
        lineTo(l, t + rad)
        arcTo(Rect(l, t, l + d, t + d), 180f, 90f, false)
        close()
    }
}

/**
 * The pads' beat clock, drawn from: the transport's while it plays (polled steps, smoothed by the
 * frame time), else the live pads' own one, which starts with the first pad launched. Only
 * [frame] is state: whoever reads [beat] when drawing is redrawn each frame, never recomposed.
 */
@Stable
internal class PadClock {
    private var frame by mutableLongStateOf(0L)
    private var anchorNanos = 0L
    private var anchorBeat = 0.0
    private var running = false
    private var bpm = 120.0
    private var lastStep = -1
    private var beatsPerBar = 4
    private val prev = IntArray(LivePads.ALL)
    private val starts = DoubleArray(LivePads.ALL)
    /** No frame seen yet since the page opened (or everything stopped). */
    private var fresh = true

    private fun beatAt(n: Long): Double = if (!running) -1.0 else anchorBeat + (n - anchorNanos) * bpm / 60e9

    /** Beats since the clock started, with the fraction (-1: stopped). */
    fun beat(): Double = beatAt(frame)

    private fun anchor(n: Long, beat: Double) {
        anchorNanos = n
        anchorBeat = beat
        running = true
    }

    fun tick(n: Long, step: Int, states: List<Int>, clips: List<LiveClip?>, tempo: Double, bar: Int) {
        val t = tempo.coerceIn(20.0, 400.0)
        if (t != bpm) {
            if (running) anchor(n, beatAt(n))
            bpm = t
        }
        beatsPerBar = bar.coerceAtLeast(1)
        val anyPlaying = states.any { it == 2 }
        if (step >= 0) {
            val want = step / 4.0
            if (lastStep < 0) {
                // The transport just started: the loops start over with it (the engine snaps them).
                anchor(n, want)
                for (k in starts.indices) {
                    val beats = clips.getOrNull(k)?.beats ?: continue
                    starts[k] = floor(want / beats) * beats
                }
            } else if (step != lastStep) {
                // A new step seen (up to a poll late): the beat is at least there, at most a step on.
                val now = beatAt(n)
                if (now < want || now > want + 0.45) anchor(n, want + 0.05)
            }
        } else if (!anyPlaying) {
            running = false
        }
        lastStep = step
        for (k in 0 until minOf(states.size, LivePads.ALL)) {
            val s = states[k]
            if (s == 2 && prev[k] != 2) {
                // Off on its own clock, the first pad launched plays at once: beat 0.
                if (!running) anchor(n, 0.0)
                val beats = clips.getOrNull(k)?.beats ?: 4
                val grid = gridOf(beats)
                // Already playing when the page opened: in step with the clock, as the engine keeps it.
                starts[k] = if (fresh) floor(beatAt(n) / beats) * beats else (beatAt(n) / grid).roundToInt() * grid.toDouble()
            }
            prev[k] = s
        }
        fresh = false
        frame = n
    }

    fun stop() {
        running = false
        lastStep = -1
        prev.fill(0)
        fresh = true
        frame += 1
    }

    private fun gridOf(beats: Int) = if (beats < beatsPerBar) beats else beatsPerBar

    /** Where pad [i]'s loop of [beats] is (0..1). */
    fun position(i: Int, beats: Int): Float {
        val b = beat()
        if (b < 0 || beats <= 0) return 0f
        val p = ((b - starts[i]) / beats) % 1.0
        return (if (p < 0) p + 1 else p).toFloat()
    }

    /** What is left (1..0) until a queued pad of [beats] launches on its line. */
    fun waitLeft(beats: Int, bar: Int): Float {
        val b = beat()
        if (b < 0) return 1f
        val grid = (if (beats < bar) beats else bar).coerceAtLeast(1).toDouble()
        val next = ceil(b / grid - 1e-9) * grid
        return ((next - b) / grid).toFloat().coerceIn(0f, 1f)
    }
}

/**
 * N-padlive-1: a pad renamed keeps its colour and its icon: the name they come from, by the pad's sound and its new name. Kept
 * until the app closes (the project has no field for it). Main thread.
 */
internal object PadLooks {
    private const val MAX = 500
    private val names = object : LinkedHashMap<Pair<String, String>, String>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<String, String>, String>?): Boolean = size > MAX
    }

    /** The name pad [clip]'s look comes from. */
    fun nameFor(clip: LiveClip): String = names[clip.file to clip.name] ?: clip.name

    /** [clip] is about to be called [name]. */
    fun renamed(clip: LiveClip, name: String) {
        names[clip.file to name] = nameFor(clip)
    }
}

/** A pad's family look from its name (« Basse », « Nappe », « Kick »...), when it says one. */
private fun looksOf(name: String) = SoundLooks.of(familyOf(name) ?: "")

private fun familyOf(name: String): String? {
    // S-n9-3: read in the name as stored, never in the language shown: a pad looks the same in every language.
    val words = name.lowercase().split(' ', '-', '_', '·', '.').filter { it.isNotBlank() }
    for (w in words) {
        val family = when {
            w.startsWith("batt") || w.startsWith("drum") || w == "beat" || w == "kit" -> "batterie"
            w.startsWith("kick") || w == "bd" -> "kick"
            w.startsWith("snare") || w.startsWith("caisse") -> "snare"
            w.startsWith("clap") -> "clap"
            w.startsWith("hat") || w.startsWith("charley") || w.startsWith("hihat") -> "hat"
            w.startsWith("perc") -> "perc"
            (w.startsWith("bass") && !TrackRoles.isBassoonName(w)) || w == "sub" || w.startsWith("808") -> "basse"
            w.startsWith("nappe") || w == "pad" || w == "pads" || w.startsWith("strings") -> "nappes"
            w.startsWith("lead") || w.startsWith("synth") -> "lead"
            w.startsWith("stab") || w.startsWith("hoover") -> "stab"
            w.startsWith("pluck") || w.startsWith("arp") -> "pluck"
            w.startsWith("piano") || w.startsWith("keys") || w.startsWith("orgue") || w.startsWith("chord") || w.startsWith("accord") -> "keys"
            w.startsWith("voix") || w.startsWith("vox") || w.startsWith("vocal") || w.startsWith("chant") -> "voix"
            w.startsWith("impact") || w.startsWith("riser") || w == "fx" || w.startsWith("effet") || w.startsWith("boom") || w.startsWith("sweep") -> "fx"
            w.startsWith("ride") || w.startsWith("crash") || w.startsWith("cymb") -> "ride"
            w.startsWith("tom") -> "tom"
            else -> null
        }
        if (family != null) return family
    }
    return null
}

/**
 * A live pad's colour: its track's when it bears a track's name ([tracks], the Live page's columns),
 * else its family's (« Basse », « Nappe »...), else one of the tracks' colours by its place.
 */
/** Remix audit 1215, X7: pad [clip]'s colour, the workshop piece's one when it came from the shelf, else by its name. */
fun livePadColor(clip: LiveClip, index: Int, tracks: List<Pair<String, Color>> = emptyList()): Color =
    if (clip.color > 0) com.pocketstudio.app.remix.pieceColor(clip.color) else livePadColor(PadLooks.nameFor(clip), index, tracks)

fun livePadColor(name: String, index: Int, tracks: List<Pair<String, Color>> = emptyList()): Color {
    val shown = DefaultNames.shownSample(name).trim()
    tracks.firstOrNull { it.first.equals(shown, ignoreCase = true) }?.let { return it.second }
    familyOf(name)?.let { return SoundLooks.of(it).color }
    return trackColor(index)
}

/**
 * T5-DEFI-COULEURS (the challenge's yellow dots named no pad: four pads of the page shared the family's yellow): the
 * colours of a page where each [marked] pad must be told apart from all the others. Every pad keeps [livePadColor]; a
 * marked pad whose colour another pad of the page shows takes the first spare colour (the tracks', then other hues)
 * that no pad of the page shows. [names] and the result are keyed by place on the page.
 */
fun livePageColors(names: Map<Int, String>, marked: Set<Int>): Map<Int, Color> {
    val out = LinkedHashMap<Int, Color>()
    for ((i, n) in names) out[i] = livePadColor(n, i)
    val used = out.filterKeys { it !in marked }.values.toMutableSet()
    for (i in marked.sorted()) {
        val own = out[i] ?: continue
        val pick = if (own !in used) own else SPARE_COLORS.firstOrNull { it !in used } ?: own
        out[i] = pick
        used += pick
    }
    return out
}

private val SPARE_COLORS: List<Color> = TrackColors + (0 until 24).map { Color.hsv(it * 15f + 7f, 0.55f, 0.95f) }

/**
 * The full-screen pads' clock, ticked until cancelled on the shared grid of what moves (about 30 a second, lot 4
 * ÉCRANS): ticked at every vsync, it had the whole page drawn 120 times a second while the song played.
 */
internal suspend fun padClockLoop(tick: (Long) -> Unit) {
    while (true) com.pocketstudio.ui.withInfiniteMovingFrame(tick)
}
