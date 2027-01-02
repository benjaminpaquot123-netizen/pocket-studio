@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.pocketstudio.app.mixer

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.learn.spot
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.pocketstudio.ui.WithHelp
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportFade
import com.pocketstudio.model.Buses
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.hasPoints
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.launch
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pocketstudio.ui.LevelMeter
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.log10
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pocketstudio.model.i18n.tr

/** A strip on screen: its mixer channel, its name and, for an instrument track, its colour. */
data class StripInfo(val ch: Int, val name: String, val color: androidx.compose.ui.graphics.Color? = null)

/** The mixer channel index of the master (inserts, automation, meters). */
const val MASTER_CHANNEL = 4

/** Drums, acid, the first instrument track, the remix: a project with no added track (names shown through tr()). */
val BASIC_STRIPS = listOf(StripInfo(0, "Batterie"), StripInfo(1, com.pocketstudio.model.DefaultNames.ACID), StripInfo(2, "Synthé"), StripInfo(3, "Remix"))

/**
 * Lot REP-T17-MIX, T17-78: the open project's pads by the name each shows (a sound of my own keeps its name), as « Ce qui
 * joue » and the Mode simple say them. The screen's own view model is only read, never made: without one (the console
 * drawn alone), the kit's names.
 */
@Composable
private fun openPadNames(): (Int) -> String {
    val owner = androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner.current
    val open: kotlinx.coroutines.flow.StateFlow<com.pocketstudio.model.Project?> = androidx.compose.runtime.remember(owner) { owner?.let(::openViewModel)?.project ?: kotlinx.coroutines.flow.MutableStateFlow(null) }
    val p = open.collectAsStateWithLifecycle().value
    val names = List(com.pocketstudio.model.DrumPattern.PAD_COUNT) { lane ->
        com.pocketstudio.model.DefaultNames.shownPad(lane, p?.drums?.lanes?.getOrNull(lane)?.sample?.name, p?.padVoices?.get(lane)?.kind)
    }
    return androidx.compose.runtime.remember(names) { { lane -> names.getOrElse(lane) { "" } } }
}

/** The project's view model already made for [owner], or null (its factory makes none). */
private fun openViewModel(owner: androidx.lifecycle.ViewModelStoreOwner): com.pocketstudio.app.rhythm.RhythmViewModel? {
    val none = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = throw NoSuchElementException(modelClass.name)
    }
    return try {
        androidx.lifecycle.ViewModelProvider(owner, none)[com.pocketstudio.app.rhythm.RhythmViewModel::class.java]
    } catch (_: NoSuchElementException) {
        null
    }
}

/** Index of the limiter gain in the meters (after one peak per mixer channel). */
const val LIMITER_METER = com.pocketstudio.engine.NativeEngine.METER_LIMITER

/** Index of the master's peak going into the limiter in the meters. */
const val MASTER_IN_METER = com.pocketstudio.engine.NativeEngine.METER_MASTER_IN

data class MixerActions(
    val setVolume: (Int, Float) -> Unit = { _, _ -> },
    val setPan: (Int, Float) -> Unit = { _, _ -> },
    val toggleMute: (Int) -> Unit = {},
    val toggleSolo: (Int) -> Unit = {},
    val setExportBars: (Int) -> Unit = {},
    val export: () -> Unit = {},
    val setExportWhat: (ExportWhat) -> Unit = {},
    val setExportFormat: (ExportFormat) -> Unit = {},
    val exportMidi: () -> Unit = {},
    val cancelExport: () -> Unit = {},
    val share: () -> Unit = {},
    val setExportFade: (ExportFade) -> Unit = {},
    /** « Sans limiteur (pour le mastering) » for the mix. */
    val setExportNoLimiter: (Boolean) -> Unit = {},
    /** Separate tracks through the master's effects and limiter. */
    val setStemsWithMaster: (Boolean) -> Unit = {},
    /** The master's gain before the limiter, in dB. */
    val setMasterDb: (Float) -> Unit = {},
    /** The master's « Cible » (loudness target). */
    val setLoudnessTarget: (com.pocketstudio.model.LoudnessTarget) -> Unit = {},
    /** « Volume visé », the one loudness target of the app (with a free value for [com.pocketstudio.model.TargetChoice.FREE]). */
    val chooseTarget: (com.pocketstudio.model.TargetChoice, Float?) -> Unit = { _, _ -> },
    /** Exports at 44.1 kHz (true) or 48 kHz; in 16 bits (true) or 24. */
    val setExportCdRate: (Boolean) -> Unit = {},
    val setExportBits16: (Boolean) -> Unit = {},
    val setInsertType: (ch: Int, slot: Int, type: EffectType) -> Unit = { _, _, _ -> },
    val setInsertParam: (ch: Int, slot: Int, param: Int, value: Float) -> Unit = { _, _, _, _ -> },
    val setSend: (ch: Int, bus: Int, level: Float) -> Unit = { _, _, _ -> },
    val setBusParam: (bus: Int, param: Int, value: Float) -> Unit = { _, _, _ -> },
    val quick: QuickFxActions = QuickFxActions(),
    /** An effect kept with its settings but not heard (true), or heard again. */
    val setInsertBypass: (ch: Int, slot: Int, bypass: Boolean) -> Unit = { _, _, _ -> },
    /** Two slots of a strip swapped (an effect moved up or down the chain). */
    val moveInsert: (ch: Int, from: Int, to: Int) -> Unit = { _, _, _ -> },
    /** What sounds on a strip (its suggested ready-made effects come first); null: not known. */
    val kindOf: (ch: Int) -> com.pocketstudio.model.SoundKind? = { null },
    /** How many effects of this long kind (echo, reverb, tape stop) the project already plays. */
    val longFxCount: (EffectType) -> Int = { 0 },
    /** The audio thread has almost no time to spare: the box warns (see [cpuBusyNext]). */
    val cpuBusy: kotlinx.coroutines.flow.StateFlow<Boolean> = kotlinx.coroutines.flow.MutableStateFlow(false),
    /** « Joue dans »: an effect plays only in some scenes (null: in all of them). */
    val setInsertScenes: (ch: Int, slot: Int, scenes: Set<Int>?) -> Unit = { _, _, _ -> },
    /** The project's scenes, by index: each one's section name ("" for its letter alone). */
    val scenes: kotlinx.coroutines.flow.StateFlow<List<String>> = kotlinx.coroutines.flow.MutableStateFlow(emptyList()),
    /** Each strip's peak level (the mixer's meters, by channel): each effect's light and mini view, read when drawn. */
    val meters: kotlinx.coroutines.flow.StateFlow<FloatArray> = kotlinx.coroutines.flow.MutableStateFlow(FloatArray(0)),
    /** Keeps [meters] fresh while an effects box is shown (null: someone else does, or no engine). */
    val watchMeters: (suspend () -> Unit)? = null,
    /** Each insert's compressor gain reduction in dB (channel * 8 + slot, ≤ 0), kept fresh with [meters]. */
    val reductions: kotlinx.coroutines.flow.StateFlow<FloatArray> = kotlinx.coroutines.flow.MutableStateFlow(FloatArray(0)),
    /** Lot E (« Master pro »): the master's « Avancé » and the file's final form (Pro mode). */
    val pro: MasterProActions = MasterProActions(),
)

val EXPORT_BARS = listOf(1, 2, 4, 8, 16)

/** The marks a locale's number may carry (Arabic letter mark, left-to-right and right-to-left marks). */
private const val BIDI_MARKS = "\u061C\u200E\u200F"

/** Fader position (0.8 = unity, quadratic law, as in the engine) shown in dB. */
fun faderDb(v: Float): String {
    // Tour 9 (F030, « ∞− », « 12− » in Arabic): the whole value left to right, and no bidi mark from the locale's
    // minus sign (Android's Arabic « ؜- » puts the sign after the digits).
    if (v <= 0.001f) return com.pocketstudio.model.i18n.ltrNumber("−∞ dB")
    val gain = (v / 0.8f) * (v / 0.8f)
    val db = 20 * log10(gain)
    val shown = String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f dB", db).filterNot { it in BIDI_MARKS }
    return com.pocketstudio.model.i18n.ltrNumber((if (db >= 0) "+" else "") + shown)
}

/**
 * A level in the Mode simple's words (audit « un mot par chose », § 5 « Volume »): « Normal » where the fader rests,
 * « Muet » at the bottom (« Silence » is the musical rest's key), else the move as a whole signed number and in a word
 * (« +3, plus fort », « −6, moins fort », V2-165); never « dB ».
 */
fun levelWords(db: Float): String {
    if (db.isNaN() || db <= -60f) return tr("Muet")
    val whole = Math.round(db)
    if (kotlin.math.abs(db) < 0.5f || whole == 0) return tr("Normal")
    val figure = com.pocketstudio.model.i18n.ltrNumber((if (whole > 0) "+" else "−") + kotlin.math.abs(whole))
    return if (whole > 0) tr("%s, plus fort", figure) else tr("%s, moins fort", figure)
}

/** [faderDb]'s fader position (0.8 = unity) in [levelWords]. */
fun faderWords(v: Float): String = if (v <= 0.001f) tr("Muet") else levelWords(20 * log10((v / 0.8f) * (v / 0.8f)))

@Composable
fun MixerScreen(
    channels: List<Channel>,
    /** Peaks by channel, then the limiter's gain: read only when the meters are drawn. */
    meters: () -> FloatArray,
    actions: MixerActions,
    modifier: Modifier = Modifier,
    export: ExportUi = ExportUi(),
    master: List<Insert> = List(com.pocketstudio.model.Mixer.INSERTS) { Insert() },
    /** The master's gain before the limiter, in dB. */
    masterDb: Float = 0f,
    buses: List<List<Float>> = Buses.DEFAULTS,
    automation: AutomationUi = AutomationUi(),
    automationActions: AutomationActions = AutomationActions(),
    hasSong: Boolean = false,
    strips: List<StripInfo> = BASIC_STRIPS,
    /** Step 5a: the song's four stems (volume, Solo, Muet) right under the console; null without a song. */
    songTracks: (@Composable () -> Unit)? = null,
    /** The output spectrum while the analyser is open (null: closed or not yet measured). */
    spectrum: FloatArray? = null,
    analyserOpen: Boolean = false,
    setAnalyser: (Boolean) -> Unit = {},
    /** « Ce qui joue » (null: every track), or « Ce qui bouge sur cette piste » (a channel). */
    overview: (Int?) -> Unit = {},
    /** Where « Ce qui joue » sent the user (shown, then [onFocused]). */
    focus: Where? = null,
    onFocused: () -> Unit = {},
    /** The master's loudness and true peak (NativeEngine.LOUDNESS_*): read only when shown. */
    loudness: () -> FloatArray = { FloatArray(0) },
    /** The master's one loudness target (« Volume visé »), its free value, and the loudness « Auto » aims at for this project's style. */
    target: com.pocketstudio.model.TargetChoice = com.pocketstudio.model.TargetChoice.OFF,
    freeLufs: Float? = null,
    styleLufs: Float = com.pocketstudio.model.LoudnessTargets.DEFAULT_LUFS,
    /** The project's style, shown (« Techno »), for « Auto (Techno) »; null: none. */
    styleName: String? = null,
    /** Phase 36: a strip's sheet › « Courbes »: that strip first in « Automatiser un réglage ». */
    preferChannel: (Int) -> Unit = {},
    /** Audit ultra round 3 (n° 12): the last export's files were made before the song changed. */
    exportStale: Boolean = false,
    /** Audit ultra round 3 (n° 12): the tracks a « Piste par piste » export gives no file, and why (« Synthé (vide) »). */
    stemSkips: List<String> = emptyList(),
) {
    val exportCard = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // Tour 11, T5-Fb-13: the effects opened over the mixer (« Voir le réglage ») follow the curves as the music plays.
    androidx.compose.runtime.SideEffect { PlayedCurves.ui = automation }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { PlayedCurves.ui = null } }
    val automationCard = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val masterCard = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val gainCard = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val busesCard = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val exportTitle = androidx.compose.runtime.remember { WholeTitle() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    androidx.compose.runtime.LaunchedEffect(focus) {
        when (focus) {
            // V1-122: the volume is in the card above. A remix's stems part the two: its master's effects, if any, come first.
            // Not while the tutorial runs: its step names a control of the master's own card.
            Where.Master -> {
                masterCard.bringIntoView()
                if (!com.pocketstudio.app.tuto.TutoHints.active && (songTracks == null || master.none { it.effect != com.pocketstudio.model.EffectType.NONE })) gainCard.bringIntoView()
            }
            // S-16-3: the volume itself: in the master's card (two columns), or in its own card above it.
            Where.MasterVolume -> {
                masterCard.bringIntoView()
                if (!com.pocketstudio.app.tuto.TutoHints.active) gainCard.bringIntoView()
            }
            Where.Buses -> busesCard.bringIntoView()
            // Tour 9, T35: brought in by its foot, the card left « Avancé » cut in half under the tempo bar.
            Where.Export -> { exportCard.bringIntoView(); exportTitle.reveal() }
            // The lane itself is brought into view by the automation card.
            is Where.Lane -> automationCard.bringIntoView()
            else -> return@LaunchedEffect
        }
        kotlinx.coroutines.delay(1500)
        onFocused()
    }
    // Lot F35, SEA-53: the page's scroll is kept while another tab shows; back on the Mix (sent nowhere in particular),
    // it opens at its top, on the volume strips, not where the user left it (the master's « Détails », the export).
    val consoleTop = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // V1-122: on a page too short for both, the volume stands over the console: the top is whichever comes first.
    val pageTop = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // Not while the tutorial runs: its own reveal brings in the control a step names, and two requests at once cancel it.
    androidx.compose.runtime.LaunchedEffect(Unit) { if (focus == null && !com.pocketstudio.app.tuto.TutoHints.active) pageTop.bringIntoView() }
    val lanesOn = androidx.compose.runtime.remember(automation.lanes) {
        // Relecture T13 (as P-g11's card): a lane left empty moves nothing; one setting counts once.
        automation.lanes.filter { it.hasPoints }.distinctBy { it.target }.groupingBy { it.target.ch.takeIf { _ -> it.target.kind != com.pocketstudio.model.AutoTarget.BUS_PARAM && it.target.kind != com.pocketstudio.model.AutoTarget.LIVE } ?: -1 }.eachCount()
    }
    // On a tablet the channel strips stay on the left; the master, buses, automation and export on the right.
    val lyingDown = androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
    val lying = lyingDown && maxWidth > maxHeight
    // Tour 7 (D3): upright, the console's faders give way so that « Voir les courbes » and « Ce qui joue » stand
    // whole on the first screen, above the Guide's bar. A remix too (V1-122), its song's stems under the volume.
    val oneColumn = !com.pocketstudio.ui.twoPanes(maxWidth, maxHeight)
    val paneWidth = if (!oneColumn) (maxWidth - 12.dp) / 2 - 12.dp else maxWidth - 24.dp
    FitFaders(
        fit = !lying && maxHeight != Dp.Infinity, paneWidth = paneWidth, paneHeight = maxHeight - 24.dp,
        fallback = consoleFaderHeight(maxHeight, lying),
        probe = fitProbe(strips, channels, lanesOn, automation.lanes.movingCount()), entry = entryProbe(automation.lanes.movingCount()),
        under = if (oneColumn) GAIN_PROBE else NOTHING,
    ) { faderHeight, hint, noRoom ->
    // S-16-2: lying down in one column, the page is always too short for the console and the volume: the volume first.
    val gainFirst = noRoom || (lying && oneColumn)
    // COQUILLE-7, SEA-39: the Guide's panel (or the tutorial's card) opened under the Mix leaves the page shorter: the
    // console's faders (their band at the console's foot: the fader, its dB and effects under it) come back into view.
    val shorter = androidx.compose.runtime.remember { ShorterPage() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    var pageShrinks by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(maxHeight) {
        // While the sound is made, its « Annuler » comes into view instead (ExportCard, [pageShrinks]).
        if (shorter.shrank(maxHeight)) pageShrinks++ else return@LaunchedEffect
        if (!export.running && shorter.consoleHeight > 0 && !com.pocketstudio.app.tuto.TutoHints.active) with(density) {
            // The fader itself first: with its band (dB, effects) the rect may be taller than the page left above the
            // panel, and a rect taller than its window is brought in by its foot, the faders' tops cut under the bar.
            val bottom = shorter.consoleHeight.toFloat()
            // Its top as low as the console's foot can stand (an effects badge under the dB), its foot as high: the
            // fader inside both ways, the rect no taller than the fader and the badge's room.
            val top = bottom - (faderHeight + CONSOLE_BELOW_FADER + FADER_BADGE).toPx()
            val band = bottom - CONSOLE_BELOW_FADER.toPx()
            consoleTop.bringIntoView(androidx.compose.ui.geometry.Rect(0f, top, 1f, band))
        }
    }
    // Tour 8 (mixer8): turned lying down, the page goes from one column to two; each pane's content moves there with
    // its state (a strip's open sheet, the console's scroll, the master's open « Effets ») instead of starting again.
    val firstNow = androidx.compose.runtime.rememberUpdatedState<@Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit> {
        // V1-122: the master's volume in sight as the Mix opens: right under the console, before the curves and a remix's
        // long stems; over the console on a page too short for the two.
        val gain: @Composable (Modifier) -> Unit = { m ->
            if (oneColumn) NeonCard(m.bringIntoViewRequester(gainCard), accent = if (focus == Where.Master || focus == Where.MasterVolume) Neon.Amber else Neon.Cyan) { MasterGain(masterDb, actions.setMasterDb) }
        }
        if (gainFirst) gain(Modifier.bringIntoViewRequester(pageTop))
        // Phase 36: the console first, every fader in sight; automation and « Ce qui joue » right under it.
        Console(
            strips, channels, meters, actions, lanesOn,
            openMoves = { ch -> overview(ch) },
            openCurves = { ch -> preferChannel(ch); scope.launch { automationCard.bringIntoView() } },
            faderHeight = faderHeight, hint = hint,
            modifier = (if (gainFirst) Modifier else Modifier.bringIntoViewRequester(pageTop)).bringIntoViewRequester(consoleTop).onSizeChanged { shorter.consoleHeight = it.height },
            padNames = openPadNames(),
            focus = focus,
        )
        if (!gainFirst) gain(Modifier)
        songTracks?.invoke()
        AutomationEntry(automation.lanes.movingCount(), show = { scope.launch { automationCard.bringIntoView() } }, overview = { overview(null) })
    }
    val secondNow = androidx.compose.runtime.rememberUpdatedState<@Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit> {
        // V1-122: the output first (right under its volume, or with it on top of the second column), the curves after it.
        NeonCard(Modifier.bringIntoViewRequester(masterCard).spot("mixer_master"), accent = if (focus == Where.Master || (!oneColumn && focus == Where.MasterVolume)) Neon.Amber else Neon.Cyan) {
            SectionLabel(tr("Sortie générale"), help = Glossary.MASTER)
            if (!oneColumn) MasterGain(masterDb, actions.setMasterDb)
            // How loud it is, in a word and a number; the units are under « Détails » (MasterLoudnessPanel).
            // Lot G, G2: the whole width, so a new reading's text (4 times a second) never lays the card out again.
            LoudnessChip(loudness, Modifier.fillMaxWidth(), aim = chipAim(target, styleLufs, freeLufs, styleName))
            // What goes into the limiter (red above −1 dBFS, where it starts to work), not what is left after it.
            MasterMeter { meters().getOrElse(MASTER_IN_METER) { 0f } }
            LimiterLine { meters().getOrElse(LIMITER_METER) { 1f } }
            // With a target the limiter works on purpose: lowering the master would only raise its gain.
            if (target == com.pocketstudio.model.TargetChoice.OFF) LimiterHint({ meters().getOrElse(LIMITER_METER) { 1f } }, masterDb, actions.setMasterDb)
            MasterLoudnessPanel(loudness, target, freeLufs, styleLufs, actions.chooseTarget, styleName) {
                (automation.playStep?.invoke() ?: -1) >= 0 || (automation.playSongStep?.invoke() ?: -1) >= 0
            }
            val swaps = androidx.compose.runtime.remember { SlotSwaps() }
            val pro = actions.pro.copy(
                wake = { slot -> actions.setInsertBypass(MASTER_CHANNEL, slot, false) },
                move = { from, to -> actions.moveInsert(MASTER_CHANNEL, from, to); swaps.follow(from, to) },
            )
            MasterProPanel(pro) { meters().getOrElse(LIMITER_METER) { 1f } }
            var open by rememberSaveable { mutableStateOf(false) }
            // Tour 14, N34: a tutorial step asking for a master effect unfolds them (the user may fold them again).
            val tutoAsks = com.pocketstudio.app.tuto.TutoHints.masterEffects
            androidx.compose.runtime.LaunchedEffect(tutoAsks) { if (tutoAsks) open = true }
            EffectsToggle(effectsSummary(master), open, Modifier.testTag("master_effects")) { open = !open }
            if (open) InsertChain(MASTER_CHANNEL, master, actions, swaps = swaps)
            FilterChip(selected = analyserOpen, onClick = { setAnalyser(!analyserOpen) }, label = { Text(tr("Analyseur de spectre")) },
                modifier = Modifier.testTag("analyser"))
            if (analyserOpen) com.pocketstudio.app.analysis.SpectrumView(spectrum)
        }
        AutomationCard(
            automation.copy(focusLane = (focus as? Where.Lane)?.lane ?: -1), channels, master,
            automationActions.copy(overview = { overview(null) }), strips,
            Modifier.bringIntoViewRequester(automationCard).spot("mixer_automation"),
        )
        androidx.compose.foundation.layout.Box(Modifier.bringIntoViewRequester(busesCard)) { BusesCard(buses, actions) }
        ExportCard(export, actions, hasSong, Modifier.bringIntoViewRequester(exportCard),
            target = TargetPick(target, styleLufs, freeLufs, styleName), stale = exportStale, stemSkips = stemSkips, title = exportTitle, pageShrinks = pageShrinks,
            returns = returnFiles(channels, automation.lanes, hasSong))
    }
    val firstPane = androidx.compose.runtime.remember {
        androidx.compose.runtime.movableContentWithReceiverOf<androidx.compose.foundation.layout.ColumnScope> { firstNow.value(this) }
    }
    val secondPane = androidx.compose.runtime.remember {
        androidx.compose.runtime.movableContentWithReceiverOf<androidx.compose.foundation.layout.ColumnScope> { secondNow.value(this) }
    }
    com.pocketstudio.ui.AdaptivePanes(Modifier.testTag("mixer"), first = { firstPane() }, second = { secondPane() })
    }
    }
}

/**
 * Tour 8 (mixer8): [FitFaders]' probe reads nothing a fader moves (the channels at rest, no meters, no actions), so it
 * stays the same lambda while a fader is dragged and the unseen probes are not composed again at each frame.
 */
@Composable
private fun fitProbe(strips: List<StripInfo>, channels: List<Channel>, lanesOn: Map<Int, Int>, lanes: Int): @Composable (Dp, Boolean) -> Unit {
    // F141: built once per set of channels (a list equal to the last one, as each frame hands it, builds nothing).
    // REV-265: a fader dragged hands a new list at each frame that differs by one volume only: the rest list is kept.
    val rest = androidx.compose.runtime.remember { RestChannels() }
    val probeChannels = rest.of(channels)
    return androidx.compose.runtime.remember(strips, probeChannels, lanesOn, lanes) {
        { f: Dp, hint: Boolean ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Console(strips, probeChannels, NO_METERS, PROBE_ACTIONS, lanesOn, openMoves = {}, openCurves = {}, faderHeight = f, hint = hint)
                AutomationEntry(lanes, show = {}, overview = {})
            }
        }
    }
}

/** V1-122: the automation entry alone as it stands in [fitProbe], measured unseen: what gives way first on a short page. */
@Composable
private fun entryProbe(lanes: Int): @Composable () -> Unit = androidx.compose.runtime.remember(lanes) {
    {
        androidx.compose.runtime.CompositionLocalProvider(LocalFitProbe provides true) {
            Box(Modifier.padding(top = 10.dp).clearAndSetSemantics {}) { AutomationEntry(lanes, show = {}, overview = {}) }
        }
    }
}

/** SEA-39: the page's last height and the console's, read when the page gets shorter (no state: nothing to draw). */
private class ShorterPage {
    var consoleHeight = 0
    private var last = Dp.Unspecified

    /** True when [height] is lower than the last one handed. */
    fun shrank(height: Dp): Boolean = (last != Dp.Unspecified && height < last).also { last = height }
}

/**
 * What stands under a console's fader to the console's foot at the least: its dB, the paddings and the drums' « open »
 * button under their strip (lot écrans-1214, A3).
 */
private val CONSOLE_BELOW_FADER = 92.dp

/** An effects badge under a strip's dB adds this much under the faders. */
private val FADER_BADGE = 28.dp

private val NO_METERS: () -> FloatArray = { FloatArray(0) }
private val PROBE_ACTIONS = MixerActions()

/** V1-122: the master's volume as it stands under the console, measured unseen. */
private val GAIN_PROBE: @Composable () -> Unit = {
    androidx.compose.runtime.CompositionLocalProvider(LocalFitProbe provides true) {
        Box(Modifier.padding(top = 10.dp).clearAndSetSemantics {}) { NeonCard { MasterGain(0f) {} } }
    }
}
private val NOTHING: @Composable () -> Unit = {}

/**
 * Tour 7 (D3): the faders' height that lets the console and the automation entry ([probe], measured unseen at
 * [paneWidth]) fit in [paneHeight]: the full travel with its hint when it fits, else lower without the hint
 * (never under 80 dp); when even that cannot fit, or without [fit], [fallback] (the page scrolls as before).
 * V1-122: [under] (the master's volume) stands under the console; it fits before the automation [entry] does, and on a
 * page too short for the console and it, it comes first ([content]'s « gainFirst »).
 * Only the pane's size decides, never what is drawn, so the height cannot swing back and forth.
 */
@Composable
private fun FitFaders(
    fit: Boolean, paneWidth: Dp, paneHeight: Dp, fallback: Dp,
    probe: @Composable (faderHeight: Dp, hint: Boolean) -> Unit,
    entry: @Composable () -> Unit,
    under: @Composable () -> Unit,
    content: @Composable (faderHeight: Dp, hint: Boolean, gainFirst: Boolean) -> Unit,
) {
    // Review of tour 7 (M3): a slot is composed again whenever its lambda is a new one, and every slot whenever the
    // SubcomposeLayout itself is. So the probes' lambdas are kept, the shown one is new only when its faders are, and the
    // pane's size reaches the measure through a state (a new height measures again without composing anything).
    val low = androidx.compose.runtime.remember(probe) { @Composable { Probe { probe(FIT_FADER_MIN, false) } } }
    val full = androidx.compose.runtime.remember(probe) { @Composable { Probe { probe(CONSOLE_FADER_H, true) } } }
    val shownSlot = androidx.compose.runtime.remember { ShownSlot() }
    val pane = androidx.compose.runtime.rememberUpdatedState(FitPane(fit, paneWidth, paneHeight, fallback))
    val shownContent = androidx.compose.runtime.rememberUpdatedState(content)
    // Every argument below stays the same instance, so a new pane size skips FitLayout (a SubcomposeLayout composed
    // again forces all its slots to compose again) and only measures it again.
    FitLayout(low, full, entry, under, shownSlot, pane, shownContent)
}

/** [FitFaders]' layout: the two probes measured unseen, then the console shown with the faders they allow. */
@Composable
private fun FitLayout(
    low: @Composable () -> Unit, full: @Composable () -> Unit, entry: @Composable () -> Unit, under: @Composable () -> Unit, shownSlot: ShownSlot,
    pane: androidx.compose.runtime.State<FitPane>, shownContent: androidx.compose.runtime.State<@Composable (Dp, Boolean, Boolean) -> Unit>,
) {
    // Review of tour 7 (M1): one SubcomposeLayout whether it fits or not, the console always in the slot « shown », so a
    // strip's open sheet and the scroll stay when the phone turns or a remix's stems come under the console.
    androidx.compose.ui.layout.SubcomposeLayout { constraints ->
        val p = pane.value
        val (f, hint, gainFirst) = if (!p.fit) Triple(p.fallback, p.fallback >= CONSOLE_FADER_H, false) else {
            val w = p.width.roundToPx().coerceAtLeast(1)
            val probeAt = androidx.compose.ui.unit.Constraints(minWidth = w, maxWidth = w)
            fun high(slot: String, c: @Composable () -> Unit): Int = subcompose(slot, c).maxOfOrNull { it.measure(probeAt).height } ?: 0
            val whole = p.height.roundToPx()
            val lowH = high("low", low)
            val underH = high("under", under)
            // What the lowest faders need: all of it; without the entry (it waits under); without the volume (it goes first).
            val bare = lowH - high("entry", entry)
            val gainFirst = underH > 0 && bare + underH > whole
            val need = if (lowH + underH <= whole) lowH + underH else if (gainFirst) lowH else bare + underH
            when {
                high("full", full) + underH <= whole -> Triple(CONSOLE_FADER_H, true, false)
                need <= whole -> Triple((FIT_FADER_MIN + (whole - need).toDp()).coerceAtMost(CONSOLE_FADER_H), false, gainFirst)
                // V1-122: under the volume, the lowest faders without the hint, so as many as can be are in sight with it.
                gainFirst -> Triple(FIT_FADER_MIN, false, true)
                else -> Triple(p.fallback, p.fallback >= CONSOLE_FADER_H, false)
            }
        }
        val shown = subcompose("shown", shownSlot.of(shownContent.value, f, hint, gainFirst)).map { it.measure(constraints) }
        val width = if (p.fit) constraints.maxWidth else (shown.maxOfOrNull { it.width } ?: 0).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = if (p.fit) constraints.maxHeight else (shown.maxOfOrNull { it.height } ?: 0).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) { shown.forEach { it.place(0, 0) } }
    }
}

/** A console measured unseen by [FitFaders]: out of the semantics, and its strips not counted in [stripCompositions]. */
@Composable
private fun Probe(console: @Composable () -> Unit) {
    androidx.compose.runtime.SideEffect { fitProbeCompositions++ }
    androidx.compose.runtime.CompositionLocalProvider(LocalFitProbe provides true) {
        Box(Modifier.clearAndSetSemantics {}) { console() }
    }
}

/** True inside [FitFaders]' unseen probes. */
internal val LocalFitProbe = androidx.compose.runtime.staticCompositionLocalOf { false }

/** How many times [FitFaders]' unseen probes were composed (tests: a new pane height must not compose them again). */
@androidx.annotation.VisibleForTesting
internal var fitProbeCompositions = 0

/** Tour 9 (F141): how many times [fitProbe] built its list of channels at rest (one per channel and build). */
@androidx.annotation.VisibleForTesting
internal var fitProbeRestLists = 0

/** The channels at rest (volume 0) of [fitProbe], built again only when something but a volume changed. */
private class RestChannels {
    private var last: List<Channel>? = null
    private var rest: List<Channel> = emptyList()

    fun of(channels: List<Channel>): List<Channel> {
        val before = last
        if (before === channels) return rest
        if (before == null || !sameButVolume(before, channels)) {
            fitProbeRestLists++
            rest = channels.map { it.copy(volume = 0f) }
        }
        last = channels
        return rest
    }

    private fun sameButVolume(a: List<Channel>, b: List<Channel>): Boolean {
        if (a.size != b.size) return false
        for (i in a.indices) {
            val x = a[i]
            val y = b[i]
            if (x === y) continue
            if (x.pan != y.pan || x.mute != y.mute || x.solo != y.solo || x.inserts != y.inserts || x.sends != y.sends || x.macros != y.macros) return false
        }
        return true
    }
}

/** What [FitFaders] measures by: whether to fit, the pane's size, the faders' height otherwise. */
private data class FitPane(val fit: Boolean, val width: Dp, val height: Dp, val fallback: Dp)

/** The shown console's slot content for [FitFaders]: the same lambda while the content and its faders stay the same. */
private class ShownSlot {
    private var content: (@Composable (Dp, Boolean, Boolean) -> Unit)? = null
    private var f = Dp.Unspecified
    private var hint = false
    private var gainFirst = false
    private var slot: @Composable () -> Unit = {}

    fun of(content: @Composable (Dp, Boolean, Boolean) -> Unit, f: Dp, hint: Boolean, gainFirst: Boolean): @Composable () -> Unit {
        if (content !== this.content || f != this.f || hint != this.hint || gainFirst != this.gainFirst) {
            this.content = content
            this.f = f
            this.hint = hint
            this.gainFirst = gainFirst
            slot = { content(f, hint, gainFirst) }
        }
        return slot
    }
}

/** The lowest fader [FitFaders] gives, as lying down (a finger's reach). */
private val FIT_FADER_MIN = 80.dp

/** T13 P-g11: the settings a curve moves (a lane opened but left empty moves nothing; one setting counts once). */
internal fun List<com.pocketstudio.model.AutomationLane>.movingCount(): Int = filter { it.hasPoints }.map { it.target }.distinct().size

/** Automation near the top of the mixer: how many curves move, a touch to them, a touch to « Ce qui joue ». */
@Composable
private fun AutomationEntry(lanes: Int, show: () -> Unit, overview: () -> Unit) {
    NeonCard(Modifier.testTag("automation_entry"), accent = Neon.Amber) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, tint = Neon.Amber)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(tr("Courbes et effets"), style = MaterialTheme.typography.titleMedium)
                // Lot REP-FILTRE, S2-2: the first point of a curve changed these words, the card lost a line or two and the graph
                // under it slid away from the finger. The room of the longest of its words is kept, blank and unsaid.
                val still = tr("Rien ne bouge encore : fais s'ouvrir un filtre, monter un volume…")
                val one = tr("1 réglage bouge tout seul.")
                val shown = if (lanes == 0) still else com.pocketstudio.model.i18n.trCount(lanes, "1 réglage bouge tout seul.", "%d réglages bougent tout seuls.")
                Box {
                    for (w in listOf(still, one).filter { it != shown }) {
                        Text(w, Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {}, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(shown, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
            }
        }
        // Tour 11, mo22: the two words keep one size (« Automatiseren » no smaller than « Wat speelt »): side by side when
        // both stand whole at the buttons' own size, else one button under the other, each across the card.
        androidx.compose.foundation.layout.BoxWithConstraints {
            val openWord = if (lanes == 0) tr("Automatiser") else tr("Voir les courbes")
            val overviewWord = tr("Ce qui joue")
            val style = MaterialTheme.typography.labelLarge
            // Each button: half the row less the gap, less its own side padding (24 dp each side).
            // S2-2: both words the first button may say: the first point never puts one button under the other.
            val side = wordsFit(listOf(tr("Automatiser"), tr("Voir les courbes"), overviewWord), style, (maxWidth - 8.dp) / 2 - 48.dp)
            val open = @Composable { m: Modifier ->
                androidx.compose.material3.Button(
                    onClick = show, modifier = m.heightIn(min = 48.dp).testTag("automation_entry_open"),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Neon.Amber, contentColor = Neon.OnAccent),
                ) { com.pocketstudio.ui.FitText(openWord, style = style) }
            }
            val look = @Composable { m: Modifier ->
                androidx.compose.material3.OutlinedButton(onClick = overview, modifier = m.heightIn(min = 48.dp).testTag("automation_entry_overview")) {
                    com.pocketstudio.ui.FitText(overviewWord, style = style)
                }
            }
            if (side) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { open(Modifier.weight(1f)); look(Modifier.weight(1f)) }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { open(Modifier.fillMaxWidth()); look(Modifier.fillMaxWidth()) }
            }
        }
    }
}

/** Whether each of [words] stands on one line within [room] at [style]'s own size. */
@Composable
private fun wordsFit(words: List<String>, style: androidx.compose.ui.text.TextStyle, room: Dp): Boolean {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val px = with(androidx.compose.ui.platform.LocalDensity.current) { room.toPx() }
    return androidx.compose.runtime.remember(words, style, px, measurer) {
        words.all { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width <= px }
    }
}

/**
 * The limiter's gain as read from the engine, made safe: 0 (nothing read yet, the engine closed)
 * or a value that is not a number is « no limiting » (1), never « 214748368,0 dB » (lot 2).
 */
internal fun limiterGainRead(g: Float): Float = if (g.isFinite() && g > 0f) g.coerceAtMost(1f) else 1f

/** Tenths of a dB the limiter holds the sound back, and whether it works hard: what its line shows. */
internal fun limiterShown(raw: Float): Pair<Int, Boolean> {
    val g = limiterGainRead(raw)
    return (if (g < 0.98f) (-200 * log10(g)).roundToInt() else 0) to (g < 0.7f)
}

/** What the limiter does: composed again only when its words change, not at each meter reading. */
@Composable
private fun LimiterLine(gain: () -> Float) {
    // Tour 5 « mixwake »: a new text 4 times a second at most, drawn in a layer of its own.
    // The deepest hold of the period is shown (the smallest gain): a clip of one reading is not lost between samples.
    val worst by com.pocketstudio.ui.rememberWorstEvery(NUMBER_EVERY_MS, worse = { a: Float, b: Float -> minOf(a, b) }) { limiterGainRead(gain()) }
    val (tenths, hard) = limiterShown(worst)
    Text(
        if (tenths > 0) tr("La sortie est protégée : le son est retenu de %.1f dB.", tenths / 10f)
        else tr("Pas de saturation : tout va bien."),
        style = MaterialTheme.typography.bodySmall,
        color = if (hard) Neon.Amber else Neon.TextSecondary,
        // Lot G, G2: the whole width, so a new text never lays the card (and the screen with it) out again.
        modifier = Modifier.fillMaxWidth().graphicsLayer().testTag("limiter_line"),
    )
}

/**
 * The master's level going into the limiter, in dB (−40..+6 dBFS): red from −1 dBFS, the
 * limiter's ceiling, where it takes the peaks down. Read only when drawn.
 */
@Composable
private fun MasterMeter(peak: () -> Float) {
    // The app's meter (a gradient, fine pixels at its tip, its peak held), amber from −10 dBFS, red
    // from −1 dBFS; the red part of its track always shown dimly.
    LevelMeter(
        { masterMeterFraction(peak()) }, Modifier.testTag("master_meter"), thickness = 12.dp, warnZone = true,
        zones = com.pocketstudio.ui.MeterZones(amber = meterAt(METER_RED_DB - 9f), red = meterAt(METER_RED_DB)),
    )
}

/** Where [db] stands on the master meter, 0..1. */
private fun meterAt(db: Float): Float = (db - METER_MIN_DB) / (METER_MAX_DB - METER_MIN_DB)

/** The master meter's scale: from silence (−40 dBFS) to +6 dBFS; red from the limiter's ceiling. */
private const val METER_MIN_DB = -40f
private const val METER_MAX_DB = 6f
internal const val METER_RED_DB = -1f

/** How much of the master meter a peak (linear, 1 = 0 dBFS) lights, 0..1. */
fun masterMeterFraction(peak: Float): Float {
    if (!(peak > 0f)) return 0f
    val db = 20f * log10(peak)
    return ((db - METER_MIN_DB) / (METER_MAX_DB - METER_MIN_DB)).coerceIn(0f, 1f)
}

/**
 * « Le limiteur travaille fort » : after two seconds of the limiter taking more than 6 dB off,
 * one touch lowers the master by 6 dB (one undo step). Polled from the meters, not composed with them.
 */
@Composable
private fun LimiterHint(gain: () -> Float, masterDb: Float, setDb: (Float) -> Unit) {
    val watch = androidx.compose.runtime.remember { HardLimiting() }
    var shown by androidx.compose.runtime.remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(watch) {
        var now = 0L
        while (true) {
            shown = watch.update(gain(), now)
            kotlinx.coroutines.delay(HardLimiting.READ_MS)
            now += HardLimiting.READ_MS
        }
    }
    val lowered = masterDb - com.pocketstudio.model.Mixer.HINT_STEP_DB
    if (!shown || lowered < com.pocketstudio.model.Mixer.MASTER_MIN_DB) return
    Row(
        Modifier.fillMaxWidth()
            .background(Neon.Amber.copy(alpha = 0.12f), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .padding(start = 10.dp)
            .testTag("limiter_hint"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            tr("Le son risque de saturer : baisser le volume général de 6 dB ?"),
            style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = {
                setDb(lowered)
                watch.reset()
                shown = false
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("limiter_hint_lower"),
        ) { Text(tr("Baisser de 6 dB"), color = Neon.Amber) }
    }
}

/**
 * Whether the limiter works hard: readings of its gain (one every [READ_MS]) under [HARD_GAIN]
 * (more than 6 dB off) for [HOLD_MS], a gap of at most [GAP_MS] between two (between the beats).
 * Once true, it stays so until [CALM_MS] without one.
 */
class HardLimiting {
    private var runStart = -1L
    private var lastHard = -1L
    private var shown = false

    fun update(gain: Float, nowMs: Long): Boolean {
        // Nothing read yet (0) is not a limiter holding everything back.
        if (limiterGainRead(gain) < HARD_GAIN) {
            if (runStart < 0 || nowMs - lastHard > GAP_MS) runStart = nowMs
            lastHard = nowMs
        }
        val running = runStart >= 0 && nowMs - lastHard <= GAP_MS
        if (!running) runStart = -1
        shown = (shown && lastHard >= 0 && nowMs - lastHard <= CALM_MS) || (running && nowMs - runStart >= HOLD_MS)
        return shown
    }

    /** The master just went down: watched again from scratch. */
    fun reset() {
        runStart = -1
        lastHard = -1
        shown = false
    }

    companion object {
        /** −6 dB. */
        const val HARD_GAIN = 0.5f
        const val HOLD_MS = 2000L
        const val GAP_MS = 1000L
        const val CALM_MS = 4000L
        const val READ_MS = 100L
    }
}

/** The master's fader: a gain before the limiter, −24..+6 dB (one move gives the limiter less work). */
@Composable
private fun MasterGain(db: Float, setDb: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // REV-249: « Master-Lautstärke » at 200 % broke at its hyphen; it shrinks to one line instead.
        com.pocketstudio.ui.WholeWordsText(tr("Volume général"), Modifier.weight(1f), maxLines = 1)
        Text(masterDbLabel(db), style = MonoStyle, color = Neon.Cyan)
    }
    ProSlider(
        value = db,
        label = tr("Volume général"), valueText = masterDbLabel(db),
        // Snaps to 0 dB near the middle, as the pan snaps to the centre.
        onValueChange = { v -> setDb(if (kotlin.math.abs(v) < 0.4f) 0f else (v * 2).roundToInt() / 2f) },
        valueRange = com.pocketstudio.model.Mixer.MASTER_MIN_DB..com.pocketstudio.model.Mixer.MASTER_MAX_DB,
        modifier = Modifier.testTag("master_gain"),
    )
}

/** The master's gain as the screen shows it ("+1.5 dB", "0.0 dB", "−6.0 dB"). */
fun masterDbLabel(db: Float): String =
    com.pocketstudio.model.i18n.ltrNumber((if (db > 0f) "+" else "") + String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f dB", db).replace('-', '−'))

@Composable
private fun EffectsToggle(summary: String, open: Boolean, modifier: Modifier = Modifier, toggle: () -> Unit) {
    // Chantier 2 (G4): the shared fold, the effects in place said on it.
    com.pocketstudio.ui.Disclosure(tr("Effets"), listOf(com.pocketstudio.ui.Hidden(summary)), open, toggle, modifier)
}

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (T35, seat d, screen 225): a title a scroll to its card leaves cut by the list's top edge
 * (under the tempo bar) is brought in whole; one wholly out of sight or wholly seen stays where it is.
 */
internal class WholeTitle {
    val requester = androidx.compose.foundation.relocation.BringIntoViewRequester()
    var coords: androidx.compose.ui.layout.LayoutCoordinates? = null

    suspend fun reveal() {
        androidx.compose.runtime.withFrameNanos { }
        val c = coords?.takeIf { it.isAttached } ?: return
        val seen = c.boundsInWindow().height
        if (seen > 0.5f && seen < c.size.height - 0.5f) requester.bringIntoView()
    }
}

/**
 * What « Avancé » of the export card holds, said on it closed (chantier 2, G4): « Piste par piste · WAV · sans limiteur ·
 * 48 kHz · 24 bits », the format being the one chosen (lot REP-T17-MIX, T12-41: it said « FLAC » with WAV chosen) (the MIDI file is in sight above it, F36), a choice made (not the default one) marked to be drawn in orange.
 */
internal fun advancedSummary(export: ExportUi, open: Boolean = false): List<com.pocketstudio.ui.Hidden> {
    val stems = export.what == ExportWhat.Stems
    return listOfNotNull(
        com.pocketstudio.ui.Hidden(tr("Piste par piste"), stems),
        com.pocketstudio.ui.Hidden(formatName(export.format), export.format != ExportFormat.Wav),
        if (stems) com.pocketstudio.ui.Hidden(tr("avec la sortie générale"), true).takeIf { export.stemsWithMaster }
        // Tour 11, G5: said only when the export really goes without it (M4A and FLAC keep it).
        else com.pocketstudio.ui.Hidden(tr("sans limiteur"), true).takeIf { !export.limited },
        // Lot P-03, V2-306: open, the « Fichier final » fold right under says it: twice, « 32 bits flottants » pushed the chips down.
        if (open) null else com.pocketstudio.ui.Hidden(com.pocketstudio.app.export.finalFileSummary(export), com.pocketstudio.app.export.finalFileChanged(export)),
    )
}

private fun formatName(format: ExportFormat): String = when (format) {
    ExportFormat.Wav -> "WAV"
    ExportFormat.Flac -> "FLAC"
    ExportFormat.M4a -> "M4A"
}

/** Lot P-03, V2-306: in [hold], never less high than it last was out of it ([room]). */
private fun Modifier.keepsHeight(room: IntArray, hold: Boolean): Modifier = this.layout { measurable, constraints ->
    val placed = measurable.measure(constraints)
    if (!hold) room[0] = placed.height
    layout(placed.width, if (hold) maxOf(placed.height, room[0]) else placed.height) { placed.placeRelative(0, 0) }
}

/** Lot P-03, V2-411: the button names the bars or the part it makes a file of (held to the song, as the file is). */
private fun songFileButton(export: ExportUi, hasSong: Boolean): String {
    val pro = export.pro
    if (!hasSong || !pro.ranged) return tr("Créer le fichier du morceau")
    pro.part?.let { return tr("Créer le fichier de la partie %d", it.coerceIn(0, maxOf(export.parts - 1, 0)) + 1) }
    val last = export.songBars.takeIf { it > 0 } ?: Int.MAX_VALUE
    val from = (pro.fromBar ?: 1).coerceIn(1, last)
    val to = (pro.toBar ?: from).coerceIn(from, last)
    return if (from == to) tr("Créer le fichier de la mesure %d", from) else tr("Créer le fichier des mesures %1\$d à %2\$d", from, to)
}

/** The bars a loop's file lasts, up to where the voice or the remix's song ends when that is longer than the scene. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoopLength(export: ExportUi, actions: MixerActions, colors: androidx.compose.material3.SelectableChipColors, enabled: Boolean) {
    Text(tr("Longueur de la boucle"), style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val toTheEnd = export.audioBars.coerceAtMost(com.pocketstudio.app.rhythm.RhythmViewModel.MAX_LONG_EXPORT_BARS).takeIf { it > export.sceneBars }
        (EXPORT_BARS + export.sceneBars + export.bars + listOfNotNull(toTheEnd)).distinct().sorted().forEach { bars ->
            FilterChip(
                selected = export.bars == bars, onClick = { actions.setExportBars(bars) }, enabled = enabled,
                label = { Text(if (bars == 1) tr("1 mesure") else "$bars") }, colors = colors, modifier = Modifier.testTag("export_bars_$bars"),
            )
        }
    }
}

/**
 * Lot REP-MIX, T12-44: what « Piste par piste » gives, the user's own tracks by name ([made]; null: not known). Lot
 * REP-T17-MIX: a part or bars chosen in « Avancé » ([pro]) are said, never « sur tout le morceau ».
 */
private fun stemsHelp(format: ExportFormat, song: Boolean, bars: String, made: List<String>?, pro: com.pocketstudio.app.export.ExportOptions): String {
    val kind = formatName(format)
    val part = pro.part
    val from = pro.fromBar
    val to = pro.toBar
    return when {
        made == null -> tr("Tu recevras un fichier %s par piste qui joue.", kind)
        made.isEmpty() -> tr("Aucun fichier à recevoir : toutes les pistes sont vides ou coupées.")
        song && part != null -> tr("Tu recevras un fichier %1\$s par piste, sur la partie %2\$d : %3\$s.", kind, part + 1, made.joinToString(", "))
        song && from != null && to != null ->
            tr("Tu recevras un fichier %1\$s par piste, de la mesure %2\$d à la mesure %3\$d : %4\$s.", kind, from, to, made.joinToString(", "))
        song -> tr("Tu recevras un fichier %1\$s par piste, sur tout le morceau : %2\$s.", kind, made.joinToString(", "))
        else -> tr("Tu recevras un fichier %1\$s par piste, sur %2\$s : %3\$s.", kind, bars, made.joinToString(", "))
    }
}

/**
 * S-mix-2: the returns « Piste par piste » writes on their own (« sans les envois »), by name: the reverb and the echo that a
 * strip's send or « Espace » feeds, or a curve on one of them (the export's rule, RvmReturnStems.kt, but for a layer's own send).
 */
private fun returnFiles(channels: List<Channel>, lanes: List<com.pocketstudio.model.AutomationLane>, song: Boolean): List<String> {
    val target = com.pocketstudio.model.AutoTarget
    val onSong = com.pocketstudio.model.AutomationLane.SONG
    val space = 3  // « Espace » among the quick controls
    // A curve along the song has the last word on its setting.
    val drawn = lanes.filter { l -> l.mode == onSong && song && l.songValues.any { it != null } }.map { it.target }.toSet()
    fun fed(bus: Int): Boolean {
        val above = if (bus == 0) 0f else 0.5f
        val strips = channels.withIndex().any { (ch, c) ->
            ((c.sends.getOrNull(bus) ?: 0f) > 0f && com.pocketstudio.model.AutoTarget(target.SEND, ch, bus) !in drawn) ||
                ((c.macros.getOrNull(space) ?: 0f) > above && target.macro(ch, space) !in drawn)
        }
        return strips || lanes.any { lane ->
            val t = lane.target
            val floor = when {
                t.kind == target.SEND && t.slot == bus -> 0f
                t.kind == target.MACRO && t.param == space -> above
                t.kind == target.MACRO && t.param == target.MACRO_THROW_REVERB + bus -> 0.5f
                t.kind == target.LIVE && t.param == target.LIVE_THROW_REVERB + bus -> 0.5f
                else -> return@any false
            }
            val curves = when (lane.mode) {
                onSong -> listOf(lane.songValues)
                com.pocketstudio.model.AutomationLane.PER_SCENE -> lane.sceneValues.values.toList()
                else -> listOf(lane.values)
            }
            curves.any { points -> points.any { it != null && it > floor } }
        }
    }
    return listOfNotNull(tr("Réverbe").takeIf { fed(0) }, tr("Écho").takeIf { fed(1) })
}

/**
 * Lot REP-MIX, T12-43: the file's bits before and after « Piste par piste » was last turned on or off, null when they
 * stayed the same or when another choice was made since (lot REP-T17-MIX: any choice, not only one that changes them).
 */
@Composable
private fun rememberBitsChange(export: ExportUi): Pair<Int, Int>? {
    val stems = export.what == ExportWhat.Stems
    val bits = export.pro.bitsFor(export.format, export.limited, export.bits16)
    var last by androidx.compose.runtime.remember { mutableStateOf(stems to bits) }
    var change by androidx.compose.runtime.remember { mutableStateOf<Pair<Int, Int>?>(null) }
    androidx.compose.runtime.LaunchedEffect(stems, bits) {
        val (wasStems, wasBits) = last
        if (stems != wasStems || bits != wasBits) change = (wasBits to bits).takeIf { stems != wasStems && bits != wasBits }
        last = stems to bits
    }
    // Every choice of the card but « Piste par piste » itself (which also moves the format's or the fade's defaults with it).
    val choices = listOf(export.format, export.noLimiter, export.stemsWithMaster, export.bars, export.fade, export.cdRate, export.bits16, export.pro)
    val latest = androidx.compose.runtime.rememberUpdatedState(choices)
    val asked = androidx.compose.runtime.rememberUpdatedState(stems)
    androidx.compose.runtime.LaunchedEffect(Unit) {
        var before = asked.value to latest.value
        androidx.compose.runtime.snapshotFlow { asked.value to latest.value }.collect { now ->
            if (now.first == before.first && now.second != before.second) change = null
            before = now
        }
    }
    return change
}

@Composable
internal fun ExportCard(
    export: ExportUi, actions: MixerActions, hasSong: Boolean = true, modifier: Modifier = Modifier,
    /** Audit ultra round 3 (n° 10): « Volume visé » chosen where one exports (the master's own target); null: not shown. */
    target: TargetPick? = null,
    /** Audit ultra round 3 (n° 12, seat F d 48): the files shown were made before the song changed: not offered to share. */
    stale: Boolean = false,
    /** Audit ultra round 3 (n° 12, seat F d 54): the tracks « Piste par piste » gives no file, and why. */
    stemSkips: List<String> = emptyList(),
    /** Tour 9, T35: the « Avancé » title, shown whole when a scroll to the card leaves it cut. */
    title: WholeTitle = androidx.compose.runtime.remember { WholeTitle() },
    /** SEA-39: how many times the page got shorter (the Guide's panel opened): « Annuler » comes back into view. */
    pageShrinks: Int = 0,
    /** S-mix-2: the reverb's and the echo's own files, by name, made with « sans les envois ». */
    returns: List<String> = emptyList(),
) {
    val chipColors = pillColors(Neon.Acid)
    NeonCard(modifier, accent = Neon.Acid) {
        SectionLabel(tr("Autres fichiers"), color = Neon.Acid)
        // Lot F36, SEA-86: the notes as MIDI in plain sight at the top, never at the bottom of « Avancé », folded.
        // Chantier 2 (G3): a line that makes the file and opens Android's share menu: the shared link row.
        // Lot MIXEUR-1, SEA-56: the MIDI file's confirmation (or its failure) right under the line touched, not under
        // the « Créer le fichier » button far below.
        var midiAsked by rememberSaveable { mutableStateOf(false) }
        if (!export.running) {
            com.pocketstudio.ui.LinkRow(
                if (hasSong) tr("Créer le fichier MIDI des notes (tout le morceau)") else tr("Créer le fichier MIDI des notes"),
                onClick = { midiAsked = true; actions.exportMidi() }, modifier = Modifier.testTag("export_midi"), icon = Icons.Filled.Piano,
            )
            if (midiAsked) {
                // The row touched can sit at the screen's bottom edge: its answer is brought into view.
                val midiSeen = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
                val midiFile = export.files.singleOrNull()?.takeIf { it.extension == "mid" }
                androidx.compose.runtime.LaunchedEffect(midiFile, export.error) {
                    if (midiFile != null || export.error != null) { kotlinx.coroutines.delay(60); midiSeen.bringIntoView() }
                }
                Column(Modifier.bringIntoViewRequester(midiSeen), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    // A failed export says so first (an older success must not hide it).
                    export.error?.let { Text(it, color = Neon.RedText, style = MaterialTheme.typography.bodySmall) }
                        ?: if (midiFile != null) {
                            exportSavedLines(export).forEach {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Acid, modifier = Modifier.testTag("export_midi_done"))
                            }
                        } else Unit
                }
            }
        }
        // The plain choices first: what, in which format, how it ends. The rest under « Avancé ».
        Text(tr("Quoi"), style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(ExportWhat.Song to tr("Le morceau entier"), ExportWhat.Loop to tr("La partie en boucle")).forEach { (what, label) ->
                FilterChip(
                    // F09, CMA-65 (tour 3, seat A d #21): « Le morceau entier » used to swap a fade « Aucun » never touched
                    // for its own default (« Court »), unsaid: the fade in sight is kept.
                    selected = export.what == what, enabled = !export.running,
                    onClick = {
                        if (export.what == ExportWhat.Loop && what == ExportWhat.Song && export.fade == ExportFade.None) actions.setExportFade(ExportFade.None)
                        actions.setExportWhat(what)
                    },
                    label = { Text(label) }, colors = chipColors, modifier = Modifier.testTag("export_what_${what.name}"),
                )
            }
        }
        val bars = com.pocketstudio.model.i18n.trCount(export.bars, "%d mesure", "%d mesures")
        // Read here, never inside the « when »: a state remembered in one of its branches crashed the card at the next choice.
        val simple = com.pocketstudio.app.settings.observedSettings().simpleMode
        // « Avancé » below: open by itself when a choice it holds is in use.
        var advanced by rememberSaveable { mutableStateOf(export.what == ExportWhat.Stems || export.format == ExportFormat.Flac) }
        // Lot P-03, V2-306: what was chosen before « Piste par piste » (a chip of « Avancé », below). Its own lines stay above the
        // chip, greyed, and what the tracks need comes under it: the chip never leaves the finger.
        val stems = export.what == ExportWhat.Stems
        var plain by rememberSaveable { mutableStateOf(if (stems) (if (hasSong) ExportWhat.Song else ExportWhat.Loop) else export.what) }
        if (!stems && plain != export.what) plain = export.what
        val whatRoom = androidx.compose.runtime.remember { intArrayOf(0) }
        val foldRoom = androidx.compose.runtime.remember { intArrayOf(0) }
        val endRoom = androidx.compose.runtime.remember { intArrayOf(0) }
        if (!stems || advanced) Text(
            when {
                export.what == ExportWhat.Loop || (stems && !hasSong) -> tr("La partie en cours, jouée sur %s.", bars)
                // V1-246: the Mode simple calls that tab « Mon morceau ».
                simple -> if (hasSong) tr("Toutes les parties de « Mon morceau », dans l'ordre.") else tr("Le morceau est vide : ajoute des parties dans « Mon morceau ».")
                else -> if (hasSong) tr("Toutes les parties de Structure, dans l'ordre.") else tr("Le morceau est vide : ajoute des parties dans Structure.")
            },
            style = MaterialTheme.typography.bodySmall, color = if (export.what == ExportWhat.Song && !hasSong) Neon.Amber else Neon.TextSecondary,
            modifier = Modifier.keepsHeight(whatRoom, stems),
        )
        // Chantier 1 (G1, recette tel-06: « le repli Avancé cache un réglage dont dépend l'export »): the loop's length right
        // under the choice that needs it, never under « Avancé ». The same setting as « Prêt à partager ? »'s.
        val loopLength = @Composable { LoopLength(export, actions, chipColors, enabled = !export.running && (export.what == ExportWhat.Loop || !hasSong)) }
        if (plain == ExportWhat.Loop) loopLength()
        val stemLines = @Composable {
            Text(
                stemsHelp(
                    export.format, hasSong, bars,
                    (stemSkips as? com.pocketstudio.app.rhythm.StemPlan)?.made?.let { if (it.isNotEmpty() && export.pro.stemsDry) it + returns else it }, export.pro,
                ),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
            if (stemSkips.isNotEmpty()) Text(
                tr("Sans fichier : %s.", stemSkips.joinToString(", ")), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                modifier = Modifier.testTag("export_stem_skips"),
            )
            Text(tr("Piste par piste, il n'y a pas de fondu de fin."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            if (!hasSong && plain != ExportWhat.Loop) loopLength()
        }
        if (stems && !advanced) stemLines()
        WithHelp(Glossary.FORMATS) { Text(tr("Format"), style = MaterialTheme.typography.bodyMedium) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(ExportFormat.M4a to tr("M4A · pour partager"), ExportFormat.Wav to tr("WAV · qualité max")).forEach { (format, label) ->
                FilterChip(
                    selected = export.format == format, onClick = { actions.setExportFormat(format) }, enabled = !export.running,
                    label = { Text(label) }, colors = chipColors, modifier = Modifier.testTag("export_format_${format.name}"),
                )
            }
        }
        Text(
            when (export.format) {
                ExportFormat.Wav -> tr("Qualité studio, lu par tous les logiciels. Le plus lourd.")
                ExportFormat.Flac -> tr("FLAC : exactement la même qualité que le WAV, bien plus léger (souvent deux fois).")
                ExportFormat.M4a -> tr("Environ dix fois plus léger, lu par tous les appareils : pour partager.")
            },
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        // V1-240: with WAV chosen, its « Sans limiteur » is right there, not folded in « Avancé » (which has it once open).
        if (export.format == ExportFormat.Wav && export.what != ExportWhat.Stems && !advanced) {
            FilterChip(
                selected = export.noLimiter, onClick = { actions.setExportNoLimiter(!export.noLimiter) }, enabled = !export.running,
                label = { Text(tr("Sans limiteur (pour le mastering)")) }, colors = chipColors, modifier = Modifier.testTag("export_wav_no_limiter"),
            )
            if (export.noLimiter && !export.running) Text(
                tr("Le mix garde sa marge, sans limiteur. En WAV, fichier 32 bits flottants : rien n'est écrêté."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
        }
        Text(tr("Fondu de fin"), style = MaterialTheme.typography.bodyMedium, color = if (stems) Neon.TextSecondary else Color.Unspecified)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ExportFade.entries.forEach { fade ->
                FilterChip(
                    selected = export.fade == fade, onClick = { actions.setExportFade(fade) }, enabled = !export.running && !stems,
                    label = { Text(if (fade == ExportFade.None) fade.label else "${fade.label} (${tr("%d s", fade.seconds)})") },
                    colors = chipColors, modifier = Modifier.testTag("export_fade_${fade.name}"),
                )
            }
        }
        // Lot P-03, V2-227 and V2-228: how a loop's file ends: the sound dying out after the last bar, or a fade that keeps it from looping.
        if (plain == ExportWhat.Loop) {
            val fades = !stems && export.fade != ExportFade.None
            Text(
                if (fades) tr("Le fondu baisse le son à la fin : la boucle ne s'enchaînera pas. Pour qu'elle tourne, choisis « Aucun ».")
                else tr("Après la dernière mesure, le fichier laisse le son s'éteindre : 10 s de plus au maximum."),
                style = MaterialTheme.typography.bodySmall, color = if (fades) Neon.Amber else Neon.TextSecondary,
                modifier = Modifier.keepsHeight(endRoom, stems).testTag("export_loop_end"),
            )
        }
        // Advanced: separate tracks, FLAC, the file's final form. Open by itself when one is in use.
        // Chantier 2 (G4, recette tel-06): the shared fold, closed it says what it holds (a changed value in orange).
        com.pocketstudio.ui.Disclosure(tr("Avancé"), advancedSummary(export, advanced), advanced, { advanced = !advanced },
            Modifier.keepsHeight(foldRoom, stems && advanced).bringIntoViewRequester(title.requester).onGloballyPositioned { title.coords = it }.testTag("export_advanced"))
        val bitsChange = rememberBitsChange(export)
        if (advanced) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = export.what == ExportWhat.Stems,
                    onClick = { actions.setExportWhat(if (!stems) ExportWhat.Stems else if (hasSong) plain else ExportWhat.Loop) },
                    enabled = !export.running, label = { Text(tr("Piste par piste")) }, colors = chipColors, modifier = Modifier.testTag("export_what_Stems"),
                )
                HelpDot(Glossary.STEMS)
                FilterChip(
                    selected = export.format == ExportFormat.Flac,
                    onClick = { actions.setExportFormat(if (export.format == ExportFormat.Flac) ExportFormat.Wav else ExportFormat.Flac) },
                    enabled = !export.running, label = { Text(tr("FLAC (sans perte, léger)")) }, colors = chipColors,
                    modifier = Modifier.testTag("export_format_Flac"),
                )
                // Lot E: the rate and the bits are in « Fichier final » below (44,1, 48, 96 kHz; 16, 24, 32 bits).
                // For a mixing or mastering engineer: no limiter on the mix, stems that add back up to it.
                if (export.what == ExportWhat.Stems) {
                    FilterChip(
                        selected = export.stemsWithMaster, onClick = { actions.setStemsWithMaster(!export.stemsWithMaster) },
                        enabled = !export.running, label = { Text(tr("Avec les effets de la sortie générale")) }, colors = chipColors,
                        modifier = Modifier.testTag("export_stems_master"),
                    )
                } else {
                    // Tour 11, G5 (seat Ba): in M4A and FLAC the limiter stays, so the chip is neither chosen nor
                    // choosable there, like the line under it says.
                    val wav = export.format == ExportFormat.Wav
                    FilterChip(
                        selected = export.noLimiter && wav, onClick = { actions.setExportNoLimiter(!export.noLimiter) },
                        enabled = !export.running && wav, label = { Text(tr("Sans limiteur (pour le mastering)")) }, colors = chipColors,
                        modifier = Modifier.testTag("export_no_limiter"),
                    )
                }
            }
            if (stems) stemLines()
            bitsChange?.let { (from, to) ->
                Text(tr("Avec ce choix, l'export passe de %1\$s à %2\$s.", com.pocketstudio.app.export.bitsLabel(from), com.pocketstudio.app.export.bitsLabel(to)),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary, modifier = Modifier.testTag("export_bits_changed"))
            }
            val pro = when {
                // M4A and FLAC cannot hold peaks over 0 dBFS: the limiter stays rather than clip them.
                (export.limiterOff || export.what != ExportWhat.Stems) && export.format != ExportFormat.Wav ->
                    tr("En M4A et en FLAC, le limiteur reste en place : sans lui, les pointes seraient écrêtées. Choisis WAV pour t'en passer.")
                export.what == ExportWhat.Stems && export.stemsWithMaster -> tr("Chaque piste passe par les effets et le limiteur de la sortie générale, comme si elle jouait seule.")
                export.what == ExportWhat.Stems -> tr("Sans les effets ni le limiteur de la sortie générale : remises ensemble, les pistes redonnent le mix.")
                export.noLimiter -> tr("Le mix garde sa marge, sans limiteur. En WAV, fichier 32 bits flottants : rien n'est écrêté.")
                else -> null
            }
            // Packet 43: a running export locks these choices: their explanation folds, « Annuler » comes up whole.
            pro?.takeIf { !export.running }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary) }
            // Lot E: the file's final form (rate, bits, dither, range, start and end, stems, tags, report).
            com.pocketstudio.app.export.ExportOptionsPanel(export, hasSong, actions.pro)
        }
        // Audit ultra round 3 (n° 10, seats A d 4, F b 26): the target chosen here too, not five swipes away in the master's card.
        // V2-087: right above the button, so the file made (the card then shows its end) leaves the choice in sight for the next one.
        if (export.what != ExportWhat.Stems) target?.let { TargetPicker(it, { c -> actions.chooseTarget(c, null) }, "export_target", enabled = !export.running, loop = export.what == ExportWhat.Loop) }
        when {
            export.running -> {
                // Audit ultra round 2 (n° 10, seat A d): a long export says what it does and how far it is, in
                // words and for TalkBack (a thin bar alone, for one or two minutes, looked stuck).
                val line = exportProgressText(export)
                Text(line, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("export_progress_text"))
                LinearProgressIndicator(
                    progress = { export.progress },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("export_progress")
                        .semantics { contentDescription = line },
                    color = Neon.Acid,
                    trackColor = Neon.SurfaceHigh,
                )
                // Tour 6, seat A c (N2, gesture 21): « Annuler » was under the « Guide » bar at the list's foot; the export
                // started, it comes into view with a bar's height of room under it.
                val cancelSeen = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
                val room = with(androidx.compose.ui.platform.LocalDensity.current) { 96.dp.toPx() }
                var cancelSize by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
                // COQUILLE-7, SEA-39: and again when the Guide's panel (or the tutorial's card) opens under the page.
                androidx.compose.runtime.LaunchedEffect(cancelSize.height > 0, pageShrinks) {
                    if (cancelSize.height > 0) cancelSeen.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, cancelSize.width.toFloat(), cancelSize.height + room))
                }
                OutlinedButton(
                    onClick = actions.cancelExport,
                    modifier = Modifier.fillMaxWidth().bringIntoViewRequester(cancelSeen)
                        .onSizeChanged { cancelSize = it }.testTag("export_cancel"),
                ) { Text(tr("Annuler")) }
            }
            else -> {
                Button(
                    onClick = { midiAsked = false; actions.export() },
                    enabled = export.what != ExportWhat.Song || hasSong,
                    modifier = Modifier.fillMaxWidth().testTag("export"),
                    colors = ButtonDefaults.buttonColors(containerColor = Neon.Acid, contentColor = Color.Black),
                ) {
                    Text(
                        when (export.what) {
                            ExportWhat.Loop -> com.pocketstudio.model.i18n.trCount(export.bars, "Créer le fichier de %d mesure", "Créer le fichier de %d mesures")
                            ExportWhat.Song -> songFileButton(export, hasSong)
                            ExportWhat.Stems -> tr("Créer un fichier par piste")
                        },
                    )
                }
            }
        }
        // Audit ultra round 1 (n° 16, seats A c, E d, F c): the file and its report came under the button, off the
        // screen (« Exporter » seemed to do nothing): once made, they are brought into view.
        // Lot 6, R23 (seats C a #24, C b #30): only a file made while the card is on screen; one made before (in « Envoyer »)
        // made the Mix open at its bottom, the strips out of sight.
        val resultInView = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        val filesAtOpen = androidx.compose.runtime.remember { export.files }
        androidx.compose.runtime.LaunchedEffect(export.files) {
            if (export.files.isNotEmpty() && export.files != filesAtOpen && !midiAsked) { kotlinx.coroutines.delay(60); resultInView.bringIntoView(); title.reveal() }
        }
        if (export.files.isNotEmpty()) Column(Modifier.bringIntoViewRequester(resultInView).testTag("export_result"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Audit ultra round 2 (n° 10): where the file is, in every report (a WAV said « Prêt : » alone).
            exportSavedLines(export).forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("export_saved"))
            }
            // Audit ultra round 3 (n° 12, seat F d 48): made before the song changed, the file is never offered as the song.
            if (stale) {
                Text(tr("Le morceau a changé depuis cet export : exporte à nouveau pour envoyer la nouvelle version."),
                    style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = Modifier.testTag("export_stale"))
            } else {
                ExportReportLine(export)
                OutlinedButton(onClick = actions.share, modifier = Modifier.fillMaxWidth().testTag("share")) {
                    Text(if (export.files.size > 1) tr("Partager les %d fichiers", export.files.size) else tr("Partager"))
                }
            }
        }
        if (!midiAsked || export.running) export.error?.let { Text(it, color = Neon.RedText, style = MaterialTheme.typography.bodySmall) }
        // Audit ultra round 3 (n° 11, seat A d 45): every file made so far, to find and send again.
        if (!export.running) com.pocketstudio.app.export.MyExportsButton("export_my_exports")
    }
}

/** « Fabrication du son · 42 % », « Compression M4A · 80 % »: what a running export does, and how far. */
internal fun exportProgressText(export: ExportUi): String {
    val stage = export.stage ?: tr("Fabrication du son")
    // A step that counts its own (« Conversion FLAC 40 % ») is not given a second percentage.
    if (stage.any { it == '%' }) return stage
    return tr("%1\$s · %2\$s", stage, com.pocketstudio.model.i18n.percent((export.progress.coerceIn(0f, 1f) * 100).roundToInt()))
}

/**
 * Where the export's files are: the sound in Musique › BenStudio (or, when the copy failed, how to keep it),
 * the text report in Documents › BenStudio (audit ultra round 2, n° 10).
 */
internal fun exportSavedLines(export: ExportUi): List<String> {
    val (reports, sounds) = export.files.partition { it.extension == "txt" }
    val names = sounds.joinToString(", ") { it.name }
    return listOfNotNull(
        names.takeIf { it.isNotEmpty() }?.let {
            if (export.savedInMusic) tr("Sauvegardé dans Musique › BenStudio : %s", it)
            else tr("Pas copié dans Musique › BenStudio : touche « Partager » pour l'envoyer ou l'enregistrer (%s).", it)
        },
        reports.takeIf { it.isNotEmpty() && export.reportInDocuments }?.let { r -> tr("Rapport dans Documents › BenStudio : %s", r.joinToString(", ") { it.name }) },
    )
}

/** How many times a shown mixer strip was composed, the unseen probes left out (tests: a meter reading must not compose it again). */
@androidx.annotation.VisibleForTesting
internal var stripCompositions = 0

/**
 * One meter reading: each peak held with a gentle fall (readable bars), the limiter's gain (at
 * [LIMITER_METER]) taken as is. A fallen peak under [METER_FLOOR] is silence. True when
 * something moved, so a silent, stopped mixer publishes nothing.
 */
fun holdMeterPeaks(peaks: FloatArray, fresh: FloatArray): Boolean {
    var changed = false
    for (i in peaks.indices) {
        val v = if (i == LIMITER_METER) fresh[i] else maxOf(fresh[i], peaks[i] * 0.85f).let { if (it < METER_FLOOR) 0f else it }
        if (v != peaks[i]) {
            peaks[i] = v
            changed = true
        }
    }
    return changed
}

/** Below this a meter shows nothing at all (−60 dB). */
private const val METER_FLOOR = 0.001f
