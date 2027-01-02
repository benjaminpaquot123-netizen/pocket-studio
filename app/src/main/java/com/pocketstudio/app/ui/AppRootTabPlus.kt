package com.pocketstudio.app.ui

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.AppInfo
import com.pocketstudio.app.latency.LatencyScreen
import com.pocketstudio.app.midi.MidiActions
import com.pocketstudio.app.midi.MidiScreen
import com.pocketstudio.app.playback.BackgroundPage
import com.pocketstudio.app.recette.RecetteScreen
import com.pocketstudio.app.settings.SettingsActions
import com.pocketstudio.app.settings.SettingsScreen
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.studio.StudioScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The tab « Plus »: the tools. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun PlusTab(shell: Shell) {
    val context = shell.context
    val studioVm = shell.studioVm
    val latencyVm = shell.latencyVm
    val recetteVm = shell.recetteVm
    val midiVm = shell.midiVm
    val rhythmVm = shell.rhythmVm
    val knobsVm = shell.knobsVm
    val reportBug = shell.reportBug
    val simple = shell.simple
    var guideOpen by shell.guideOpenState
    var guideOverTuto by shell.guideOverTutoState
    var showProjects by shell.showProjectsState
    var showMyFiles by shell.showMyFilesState
    val trail = shell.trail
    val goHome = shell.goHome
    var showLibrary by shell.showLibraryState
    var libraryLive by shell.libraryLiveState
    var libraryMine by shell.libraryMineState
    var libraryCell by shell.libraryCellState
    var libraryTrack by shell.libraryTrackState
    var libraryFromMenu by shell.libraryFromMenuState
    val settings by shell.settingsState
    var showGuide by shell.showGuideState
    val engineAvailable = shell.engineAvailable
    val stream by shell.streamState
    val roundTrip by shell.roundTripState
    val foldStore = shell.foldStore
    val micPermission = shell.micPermission
    val bluetoothPermission = shell.bluetoothPermission
    val padsHeard = shell.padsHeard
    val finishPads = shell.finishPads
    val openLive = shell.openLive
    val plusFrom by shell.plusFromState
    val go = shell.go
    var toolPage by shell.toolPageState
    val here = shell.here
    val openRemix = shell.openRemix
    val openVoice = shell.openVoice
    var modeSwitchOpen by shell.modeSwitchOpenState
    val learn = shell.learn
    var modeAsk by shell.modeAskState
    val startMissions = shell.startMissions
    val keepModeHere = shell.keepModeHere
    val tuto = shell.tuto
    var guideOpenedOn by shell.guideOpenedOnState
    val tutoHoldsTheLine = shell.tutoHoldsTheLine
    // --- as it was in AppRoot()
    PlusSpace(
        plusEntries(
            home = goHome,
            projects = { showProjects = true },
            glossary = { learn.open("") },
            missions = startMissions,
            bugReport = { reportBug("Plus") },
            files = { showMyFiles = true },
            simple = simple,
            // Tour 6, N17 (seat C b #38: every screen changed at a touch meant for « Mes projets »): the entry
            // asks first, with the top bar's own « Mode de ce projet ».
            setSimple = { modeSwitchOpen = true },
            // Tour 5, chantier 5 (G15): what the Mode simple's old ⋮ menu held, as cards.
            simpleWays = SimplePlusWays(
                live = openLive,
                remix = openRemix,
                voice = openVoice,
                // Audit stage 2 (NavigationMapTest): the sound library in 3 touches from home on a small phone.
                library = { libraryLive = -1; libraryMine = false; libraryCell = null; libraryTrack = false; libraryFromMenu = true; showLibrary = true },
                // Audit ultra round 2, zone 1, n° 7 (seat A b looked for « Ma bibliothèque » by its name).
                mine = { libraryLive = -1; libraryMine = true; libraryCell = null; libraryTrack = false; libraryFromMenu = true; showLibrary = true },
            ),
        ),
        page = toolPage,
        open = { page -> trail.toolFrom = null; toolPage = page; ToolPage.save(context, page) },
        // « ← Plus » of a page: back on the list, in both modes (tour 5, chantier 5).
        back = { toolPage = trail.toolFrom; trail.toolFrom = null },
        backLabel = trail.toolFrom?.label,
        listScroll = trail.plusScroll, nested = trail.toolFrom != null,
        // The Mode simple has no Plus space: the list's « ← Retour » goes back where its ⋮ was touched.
        leave = if (simple) ({ toolPage = null; trail.toolFrom = null; go(plusFrom.takeIf { it != AppTab.Outils } ?: AppTab.Morceau) }) else null,
        tiles = simple,
        widePage = ToolPage.load(context),
    ) { shownPage ->
        when (shownPage) {
            ToolPage.Aide -> com.pocketstudio.app.settings.HelpPage(
                com.pocketstudio.app.settings.HelpActions(
                    openGuide = { showGuide = true },
                    // G5: the Guide took over « Prochaine étape »: its panel, on the song.
                    showSteps = { trail.leave(here(), AppTab.Morceau); toolPage = null; go(AppTab.Morceau); guideOpen = true; guideOverTuto = tutoHoldsTheLine; guideOpenedOn = AppTab.Morceau to null },
                    missions = startMissions,
                    // Testers (lot « tuto 5 »): the tutorial found again from a project (proposal in fix5-ecran.md).
                    tuto = { modeAsk = START_TUTO },
                    resumeTuto = if (tuto.resumable && !com.pocketstudio.app.tuto.tutoCourseFinished(tuto.saved)) ({ toolPage = null; tuto.resume() }) else null,
                ),
            )
            ToolPage.Recette -> {
                val state by recetteVm.state.collectAsStateWithLifecycle()
                RecetteScreen(
                    state = state,
                    stream = stream,
                    roundTripMs = roundTrip,
                    onUpdate = recetteVm::update,
                    onSendReport = { recetteVm.buildReport { openUri(context, it) } },
                    onReportProblem = { text -> recetteVm.buildProblem(text) { openUri(context, it) } },
                )
            }
            ToolPage.Reglages -> SettingsScreen(
                settings,
                AppInfo.versionLabel,
                SettingsActions(
                    update = { t -> val was = SettingsStore.state.value.simpleMode; SettingsStore.update(context, t); SettingsStore.state.value.simpleMode.let { if (it != was) { keepModeHere(it); trail.clear() } } },
                    // The default settings also open every folded card (a beginner may not find a fold again).
                    reset = {
                        SettingsStore.reset(context)
                        (foldStore as? com.pocketstudio.ui.MemoryFoldStore)?.unfoldAll()
                    },
                    openGuide = { showGuide = true },
                    pages = settingsPages { page -> trail.toolFrom = ToolPage.Reglages; toolPage = page },
                ),
            )
            ToolPage.Midi -> {
                val midi by midiVm.state.collectAsStateWithLifecycle()
                val project by rhythmVm.project.collectAsStateWithLifecycle()
                val learning by rhythmVm.learning.collectAsStateWithLifecycle()
                val strips = mixerStrips(project)
                MidiScreen(
                    midi,
                    MidiActions(
                        connect = midiVm::connect,
                        disconnect = midiVm::disconnect,
                        scanBluetooth = { bluetoothPermission.launch(arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)) },
                        setFollowClock = midiVm::setFollowClock,
                        setSendClock = midiVm::setSendClock,
                    ),
                    com.pocketstudio.app.midi.LearnUi(
                        mappings = project.midiMap.map { it.controller to controlLabel(it.target, project, strips) },
                        targets = learnTargets(project, strips, rhythmVm.selectedTrack.collectAsStateWithLifecycle().value).map { controlLabel(it, project, strips) to it },
                        waiting = learning?.let { controlLabel(it, project, strips) },
                        learn = { rhythmVm.learn(it as? com.pocketstudio.model.AutoTarget) },
                        remove = rhythmVm::removeMapping,
                    ),
                    autoKnobs = {
                        val knobsOn by knobsVm.enabled.collectAsStateWithLifecycle()
                        com.pocketstudio.app.midi.AutoKnobsCard(knobsOn, knobsVm::setEnabled) {
                            knobsVm.open(midi.sources.firstOrNull { it.id == midi.connected }?.name)
                        }
                    },
                    controller = {
                        val knobSettings by knobsVm.settings.collectAsStateWithLifecycle()
                        val learningControl by knobsVm.learningControl.collectAsStateWithLifecycle()
                        val legendScreen by knobsVm.legendScreen.collectAsStateWithLifecycle()
                        val name = midi.controller?.name
                        val rows = remember(legendScreen, project, knobSettings, midi.controller) { knobsVm.legend(legendScreen) }
                        com.pocketstudio.app.midi.ControllerCard(
                            com.pocketstudio.app.midi.ControllerCardUi(
                                controller = midi.controller, monitor = midiVm.monitor.collectAsStateWithLifecycle().value, screen = legendScreen, legend = rows,
                                legendOn = knobSettings.legend, customized = name != null && knobSettings.customized(name),
                                learningPads = midi.learningPads, learningControl = learningControl,
                            ),
                            com.pocketstudio.app.midi.ControllerCardActions(
                                pickScreen = knobsVm::pickLegend,
                                setLegend = knobsVm::setLegend,
                                learnPads = { on -> if (on) { padsHeard.clear(); midiVm.learnPads(true) } else finishPads() },
                                learnControl = knobsVm::learnControl,
                                forget = { name?.let(knobsVm::forget) },
                                openKnobs = { knobsVm.open(name) },
                            ),
                        )
                    },
                )
            }
            ToolPage.Fond -> BackgroundPage()
            ToolPage.Latence -> {
                val state by latencyVm.state.collectAsStateWithLifecycle()
                LatencyScreen(
                    state = state,
                    stream = stream,
                    lastRoundTripMs = roundTrip,
                    engineAvailable = engineAvailable,
                    onMeasure = {
                        if (hasMic(context)) latencyVm.measure()
                        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    },
                )
            }
            ToolPage.Son -> {
                val state by studioVm.state.collectAsStateWithLifecycle()
                // Leaving the page (another tab, another tool) stops the 440 Hz.
                androidx.compose.runtime.DisposableEffect(studioVm) { onDispose { studioVm.stop() } }
                StudioScreen(
                    state = state,
                    stream = stream,
                    engineAvailable = engineAvailable,
                    onTogglePlay = studioVm::togglePlaying,
                    onFrequency = studioVm::setFrequency,
                    onVolume = studioVm::setVolume,
                )
            }
        }
    }
}
