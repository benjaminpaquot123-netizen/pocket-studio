package com.pocketstudio.app.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.restoreSongVersionOrSay
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The Live's page. Out of AppRoot.kt (lot decoupe-approot).

/**
 * C18-rythme-455: the step of [slot]'s own line that is heard. [com.pocketstudio.app.rhythm.LiveUi.absoluteStep] counts from
 * the part's start, while a track that carries on (a cut, « Fill à la fin ») or was launched on its own started
 * elsewhere: its start in the live grid says where, in the transport's steps.
 */
internal fun heardStep(rhythmVm: RhythmViewModel, live: com.pocketstudio.app.rhythm.LiveUi, slot: Int): Int {
    val engine = com.pocketstudio.engine.NativeEngine
    if (live.absoluteStep < 0 || !engine.isAvailable) return live.absoluteStep
    val start = rhythmVm.liveGrid.value?.slot(slot)?.start ?: return live.absoluteStep
    // The steps read with [live], on the transport's clock (a song started from a later part has its own).
    val now = if (live.songStep >= 0) live.songStep + engine.transportStep() - engine.songStep() else live.absoluteStep + engine.transportStep() - engine.absoluteStep()
    return (now - start).takeIf { it >= 0 } ?: live.absoluteStep
}

/** Every gesture of the Live page, to the ViewModel (a take records them). */
fun liveActionsOf(
    vm: RhythmViewModel,
    back: () -> Unit = {},
    openEffects: (Int) -> Unit = {},
    togglePlay: () -> Unit = vm::togglePlay,
    /** Lot 4b: the sound browser for an empty cell (track key, brick). */
    cellLibrary: (String, Int) -> Unit = { _, _ -> },
    /** Lot 4d: a touch on the bar's tempo (the tempo sheet). */
    openTempo: () -> Unit = {},
    /** Step 7b: « Jouer et enregistrer ici » (an audio cell asks for the microphone first). */
    recordCell: (String, Int) -> Unit = vm::recordCell,
): com.pocketstudio.app.live.LiveActions = com.pocketstudio.app.live.LiveActions(
    back = back,
    nudgeTempo = vm::nudgeTempo,
    openTempo = openTempo,
    togglePlay = togglePlay,
    setQuantum = vm::setLiveQuantum,
    restoreVersion = { vm.restoreSongVersionOrSay(it) },
    dropVersion = vm::dropSongVersion,
    noteOn = vm::liveNoteOn,
    noteOff = vm::liveNoteOff,
    launchPad = vm::launchPad,
    launchRow = vm::launchRow,
    stopTrack = vm::stopLiveTrack,
    stopAll = vm::stopLiveAll,
    press = vm::pressLive,
    retract = vm::retractLive,
    toggleMute = vm::toggleLiveMute,
    performance = vm::livePerformance,
    setReturn = vm::setLiveReturn,
    fx = quickFxActions(vm),
    setSend = vm::setSend,
    openEffects = openEffects,
    setAcid = vm::setLiveAcid,
    holdAcid = vm::holdAcidKnob,
    resetAcid = vm::resetLiveAcid,
    record = vm::togglePerformance,
    setTakeAppend = vm::setTakeAppend,
    undoTake = vm::undoPerformance,
    listenTake = vm::listenPerformance,
    dismissTake = vm::dismissPerformance,
    trackChop = vm::liveTrackChop,
    resetAll = vm::liveResetAll,
    hold = vm::liveHold,
    roll = vm::liveRoll,
    kill = vm::liveKill,
    throwFx = vm::liveThrow,
    riser = vm::liveRiser,
    buildUp = vm::setLiveBuildUp,
    drop = vm::liveDrop,
    setLock = vm::setLiveLock,
    setFxSettings = vm::setLiveFxSettings,
    setInsertParam = vm::setInsertParam,
    // Lot 4b: an empty cell filled from the Live page.
    recordCell = recordCell,
    stopCellRecording = vm::stopCellRecording,
    cellFromLibrary = cellLibrary,
    chooseRemixCell = vm.liveRemix::choose,
    clearRemixCell = vm.liveRemix::clear,
    clearCell = vm::clearCell,
    copyCell = vm::copyCell,
    drumHit = { vm.liveDrumHit(it) },
    setRows = vm::setLiveRows,
    selectTrack = vm::selectTrack,
)

/** The Live page with its state from the ViewModel; every gesture goes back to it. */
@Composable
internal fun LiveRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    openEffects: (Int) -> Unit,
    padsActions: com.pocketstudio.app.session.LivePadsActions,
    liveEditing: Int?,
    /** Under the page's own bar: the position strip (tempo, « mes. x/y »). */
    under: (@Composable () -> Unit)? = null,
    onImmersive: (Boolean) -> Unit = {},
    onTab: (com.pocketstudio.app.live.LivePanelTab) -> Unit = {},
    /** Lot 4b: the sound browser for an empty cell (track key, brick). */
    cellLibrary: (String, Int) -> Unit = { _, _ -> },
) = LiveStateHost(vm, lifecycleOwner, liveEditing) { ui, pads ->
    // Step 7b: an audio cell records the microphone: the permission first (the cell waits here).
    val context = androidx.compose.ui.platform.LocalContext.current
    var micCell by rememberSaveable { mutableStateOf<String?>(null) }
    var micRefused by rememberSaveable { mutableStateOf(false) }
    val micAsk = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        com.pocketstudio.app.live.LiveCell.read(micCell)?.let { if (granted) vm.recordCell(it.key, it.scene) }
        micCell = null
        micRefused = !granted
    }
    if (micRefused) MicRefusedDialog { micRefused = false }
    val recordCell: (String, Int) -> Unit = { key, scene ->
        if (com.pocketstudio.model.LiveCells.kindOf(key) != com.pocketstudio.model.LiveCells.Kind.AUDIO || hasMic(context)) vm.recordCell(key, scene)
        else { micCell = com.pocketstudio.app.live.LiveCell(key, scene).save(); micAsk.launch(Manifest.permission.RECORD_AUDIO) }
    }
    // Lot 4d: the tempo in the page's own bar, its sheet here (as on the pads' full screen).
    var tempoOpen by rememberSaveable { mutableStateOf(false) }
    if (tempoOpen) {
        LaunchedEffect(Unit) { vm.beginTempoSheet() }
        TempoSheet(ui.project.tempoBpm, TempoActions(set = vm::setSheetTempo, tap = vm::tapSheetTempo, lead = ui.project.tempoLead, backToLead = vm::backToLeadTempo), onClose = { tempoOpen = false })
    }
    com.pocketstudio.app.live.LiveScreen(
        ui,
        liveActionsOf(
            vm, back = close, openEffects = openEffects, cellLibrary = cellLibrary, openTempo = { tempoOpen = true }, recordCell = recordCell,
            togglePlay = {
                // ▶ here plays what the grid shows: the scene, not the song.
                if (ui.playing) vm.togglePlay() else vm.launchRow(ui.project.scene)
            },
        ),
        pads = pads,
        padsActions = padsActions,
        under = under,
        onImmersive = onImmersive,
        onTab = onTab,
    )
}

/**
 * The Live page's state from the ViewModel, polled while shown (the grid's clock, the pads'
 * lights, the spectrum while a pad XY shows it), for the Live page and the full-screen pads.
 */
@Composable
internal fun LiveStateHost(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    liveEditing: Int?,
    content: @Composable (com.pocketstudio.app.live.LiveScreenUi, com.pocketstudio.app.session.LivePadsUi) -> Unit,
) {
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val grid by vm.liveGrid.collectAsStateWithLifecycle()
    // The clock (30 times a second) is read only where it is shown: this page does not recompose with it.
    val clock = vm.liveClock.collectAsStateWithLifecycle()
    val clockOf = remember(clock) { { clock.value } }
    val muted by vm.liveMuted.collectAsStateWithLifecycle()
    val acid by vm.liveAcid.collectAsStateWithLifecycle()
    val returns by vm.liveReturns.collectAsStateWithLifecycle()
    val take by vm.take.collectAsStateWithLifecycle()
    val takeAppend by vm.takeAppend.collectAsStateWithLifecycle()
    val chops by vm.liveChops.collectAsStateWithLifecycle()
    val cellRecording by vm.cellRecording.collectAsStateWithLifecycle()
    val selectedTrack by vm.selectedTrack.collectAsStateWithLifecycle()
    // The effects (moved at finger speed by the DJ filter and the Montée): read only where shown.
    val liveFx = vm.liveFx.collectAsStateWithLifecycle()
    val liveFxOf = remember(liveFx) { { liveFx.value } }
    val liveStates by vm.liveStates.collectAsStateWithLifecycle()
    val sampleTask by vm.sampleTask.collectAsStateWithLifecycle()
    val liveStarting by vm.liveStarting.collectAsStateWithLifecycle()
    val remixBusy by vm.liveRemix.busy.collectAsStateWithLifecycle()
    // The output spectrum behind the pads XY: read only where drawn (the page does not recompose with it).
    val spectrum = vm.spectrum.collectAsStateWithLifecycle()
    val spectrumOf = remember(spectrum) { { spectrum.value } }
    // Measured only while a pad XY shows it (not on Tenus, Montée, the settings...).
    val spectrumUsers = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val settings by SettingsStore.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            kotlinx.coroutines.coroutineScope {
                launch { vm.pollLiveGrid() }
                launch { vm.pollLiveStates() }
                launch {
                    androidx.compose.runtime.snapshotFlow { spectrumUsers.intValue > 0 }.collectLatest { shown -> if (shown) vm.pollSpectrum() }
                }
            }
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.live.LocalSpectrumUsers provides spectrumUsers) {
        content(
            com.pocketstudio.app.live.LiveScreenUi(
                // Audit ultra round 3, zone 1, n° 3: a column cut in Mix shows muted here too.
                project, grid, playing = transport.playing, muted = muted + remember(project) { vm.liveCutElsewhere(project) }, acid = acid, returns = returns, take = take, takeAppend = takeAppend,
                chops = chops, takeUndoable = vm.canUndoPerformance(), clockOf = clockOf,
                spectrum = spectrumOf, beatHaptics = settings.liveBeatHaptics, fxOf = liveFxOf, cellRecording = cellRecording,
                selectedTrack = selectedTrack, remixBusy = remixBusy,
            ),
            com.pocketstudio.app.session.LivePadsUi(
                pads = project.live,
                states = liveStates,
                editing = liveEditing,
                drumSounds = project.drums.lanes.mapIndexedNotNull { i, l -> l.sample?.let { i to it.name } },
                busy = when (val t = sampleTask) {
                    is SampleTask.Busy -> t.message
                    is SampleTask.Failed -> t.message
                    else -> if (liveStarting) tr("Préparation des pads prêts à jouer…") else null
                },
                recording = (sampleTask as? SampleTask.Recording)?.seconds,
                shown = vm.stemBoard.padShown,
            ),
        )
    }
}

/**
 * [content] with the engine's position ([RhythmViewModel.live], new about 30 times a second) read
 * in a scope of its own: the tab around it (its other states, its actions) is not recomposed at
 * each step (audit 16).
 */
@Composable
internal fun WithLive(state: androidx.compose.runtime.State<com.pocketstudio.app.rhythm.LiveUi>, content: @Composable (com.pocketstudio.app.rhythm.LiveUi) -> Unit) {
    content(state.value)
}

/** The controller's overlays above the app: the knob overlay, the small legend and the flash. */
@Composable
internal fun ControllerOverlays(
    midiVm: MidiViewModel,
    knobsVm: com.pocketstudio.app.midi.KnobsViewModel,
    rhythmVm: RhythmViewModel,
    controllerScreen: com.pocketstudio.app.midi.KnobScreen,
    onMidiPage: Boolean,
) {
    // Only what is shown here: the controller and its name (not each message received).
    fun shownOf(m: com.pocketstudio.app.midi.MidiUi) = m.controller to (m.controller?.name ?: m.sources.firstOrNull { it.id == m.connected }?.name)
    val shown by remember(midiVm) { midiVm.state.map(::shownOf).distinctUntilChanged() }.collectAsStateWithLifecycle(shownOf(midiVm.state.value))
    val (controller, name) = shown
    com.pocketstudio.app.midi.KnobOverlay(knobsVm, name)
    val knobSettings by knobsVm.settings.collectAsStateWithLifecycle()
    val flash by knobsVm.flash.collectAsStateWithLifecycle()
    var legendOpen by rememberSaveable { mutableStateOf(false) }
    // The small legend: while a controller is connected, outside its own settings page.
    if (controller != null && knobSettings.legend && !onMidiPage) {
        val project by rhythmVm.project.collectAsStateWithLifecycle()
        val rows = remember(controllerScreen, project, knobSettings, controller) { knobsVm.legend(controllerScreen) }
        com.pocketstudio.app.midi.ControllerLegendOverlay(
            controller.profile?.name?.removePrefix("Arturia ") ?: controller.name, controllerScreen, rows, legendOpen,
        ) { legendOpen = !legendOpen }
    }
    flash?.let { com.pocketstudio.app.midi.ControllerFlash(it) }
}
