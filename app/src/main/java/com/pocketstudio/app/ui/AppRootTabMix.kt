package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.mixer.AutomationActions
import com.pocketstudio.app.mixer.AutomationUi
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.mixer.MixerScreen
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.longFxCount
import com.pocketstudio.model.partMarks
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.songBars
import com.pocketstudio.model.track

// The tab Mix. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun MixTab(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    var tab by shell.tabState
    var overviewScene by shell.overviewSceneState
    var overviewCh by shell.overviewChState
    var mixerFocus by shell.mixerFocusState
    var acidFocus by shell.acidFocusState
    var workChannel by shell.workChannelState
    val trail = shell.trail
    var fxChannel by shell.fxChannelState
    var fxSpot by shell.fxSpotState
    val lifecycleOwner = shell.lifecycleOwner
    var analyserOn by shell.analyserOnState
    val here = shell.here
    val tutoHidesFirst by shell.tutoHidesFirstState
    val courseStyle = shell.courseStyle
    // --- as it was in AppRoot()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val sessionUi by rhythmVm.sessionUi.collectAsStateWithLifecycle()
    val spectrum by rhythmVm.spectrum.collectAsStateWithLifecycle()
    LaunchedEffect(analyserOn) {
        if (analyserOn) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollSpectrum() }
    }
    // Read only by the meters when they draw: a reading (20 a second) composes nothing.
    val meters = rhythmVm.meters.collectAsStateWithLifecycle()
    val loudness = rhythmVm.loudness.collectAsStateWithLifecycle()
    val export by rhythmVm.export.collectAsStateWithLifecycle()
    // SHARE-1 (replaces tour 9 T19's tick before the menu): the files Mix's « Partager » opened Android's
    // menu with; « Prêt à partager ? » is done once an app is picked there, a cancelled menu leaves it open.
    var mixShared by remember { mutableStateOf<List<java.io.File>?>(null) }
    LaunchedEffect(Unit) {
        com.pocketstudio.app.export.ShareSent.picked.collect { picked ->
            val files = mixShared
            if (picked && files != null) { mixShared = null; rhythmVm.shareReady(files, "Mix") }
        }
    }
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollMeters() }
    }
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    // Read only when the curves draw their playhead: a step composes nothing.
    val live = rhythmVm.live.collectAsStateWithLifecycle()
    val automationRecord by rhythmVm.automationRecord.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
    }
    val playing = transport.playing
    val shareMix = rememberMixShare(rhythmVm)
    MixerScreen(
        channels = project.mixer.channels,
        meters = { meters.value },
        actions = MixerActions(
            setVolume = rhythmVm::setChannelVolume,
            setPan = rhythmVm::setChannelPan,
            toggleMute = rhythmVm::toggleMute,
            toggleSolo = rhythmVm::toggleSolo,
            setExportBars = rhythmVm::setExportBars,
            export = rhythmVm::exportWav,
            cancelExport = rhythmVm::cancelExport,
            share = {
                // Tour 9 (T19): Mix's « Partager » on its file is a share too (the tuto's last step ticks once an
                // app is picked, SHARE-1, above).
                val files = export.files
                if (!shareMix(files)) com.pocketstudio.app.report.AppLog.add("Partage (Mix) : le menu de partage n'a pas pu s'ouvrir")
                else mixShared = files
            },
            setExportWhat = rhythmVm::setExportWhat,
            setExportFormat = rhythmVm::setExportFormat,
            setExportFade = rhythmVm::setExportFade,
            setExportNoLimiter = rhythmVm::setExportNoLimiter,
            setStemsWithMaster = rhythmVm::setStemsWithMaster,
            setMasterDb = rhythmVm::setMasterDb,
            setLoudnessTarget = rhythmVm::setLoudnessTarget,
            chooseTarget = rhythmVm::chooseLoudnessTarget,
            setExportCdRate = rhythmVm::setExportCdRate,
            setExportBits16 = rhythmVm::setExportBits16,
            exportMidi = rhythmVm::exportMidi,
            setInsertType = rhythmVm::setInsertType,
            setInsertParam = rhythmVm::setInsertParam,
            setSend = rhythmVm::setSend,
            setBusParam = rhythmVm::setBusParam,
            quick = quickFxActions(rhythmVm),
            setInsertBypass = rhythmVm::setInsertBypass,
            moveInsert = rhythmVm::moveInsert,
            kindOf = effectsActions(rhythmVm).kindOf,
            longFxCount = effectsActions(rhythmVm).longFxCount,
            cpuBusy = rhythmVm.cpuBusy,
            setInsertScenes = rhythmVm::setInsertScenes,
            scenes = rhythmVm.sceneLabels,
            // Polled by the mixer itself (above).
            meters = rhythmVm.meters,
            reductions = rhythmVm.reductions,
            pro = rhythmVm.masterProActions,
        ),
        master = project.mixer.master,
        masterDb = project.mixer.masterDb,
        loudness = { loudness.value },
        target = com.pocketstudio.model.LoudnessTargets.choiceOf(project.mixer),
        freeLufs = project.mixer.pro?.targetLufs,
        styleLufs = com.pocketstudio.model.LoudnessTargets.forStyle(com.pocketstudio.model.LoudnessTargets.styleOf(project, courseStyle), project.mixVersion),
        styleName = com.pocketstudio.app.mixer.shownStyleName(com.pocketstudio.model.LoudnessTargets.styleOf(project, courseStyle)),
        // Audit ultra round 3 (n° 12): a file made before the song changed is not offered; the tracks without a file said.
        exportStale = remember(export, project) { export.staleFor(project) },
        stemSkips = remember(project, export.what) {
            if (export.what != com.pocketstudio.app.rhythm.ExportWhat.Stems) emptyList()
            else com.pocketstudio.app.rhythm.stemSkips(project, project.song.isNotEmpty(), mixerStrips(project).associate { it.ch to com.pocketstudio.model.DefaultNames.shown(it.name) })
        },
        buses = project.mixer.buses,
        // Tour 6, U27 (seat B b #72: Sons showed « Acid 303 », the Mix did not, « Acid 303 renommée »): a strip
        // for every track Sons names, in a tutorial too (lot « tuto 4 » had left the silent one out there).
        // T12-40: the Acid 303 and the Remix are there once the song has them (see [songStrips]).
        strips = songStrips(project, hideFirst = tutoHidesFirst, tuto = com.pocketstudio.app.tuto.TutoHints.active),
        // Step 5a: the song's four stems under the console (its strip is the group fader).
        songTracks = if (project.remix.setId == null) null else ({
            com.pocketstudio.app.remix.SongTracksCard(
                project.remix, rhythmVm::setStemVolume, rhythmVm::toggleStemMute, rhythmVm::toggleStemSolo,
            )
        }),
        spectrum = spectrum,
        analyserOpen = analyserOn,
        setAnalyser = { analyserOn = it },
        automation = AutomationUi(
            project.automation, project.drums.steps, -1, automationRecord,
            scene = project.scene,
            songBars = project.songBars,
            stepsPerBar = project.stepsPerBar,
            playStep = { if (playing) live.value.currentStep else -1 },
            playSongStep = { if (playing) live.value.songStep else -1 },
            preferredCh = workChannel,
            parts = project.partMarks(),
            partSteps = project.sceneSteps(project.scene),
            playPartStep = { if (playing) live.value.absoluteStep else -1 },
        ),
        overview = { ch -> overviewCh = ch ?: -1; overviewScene = -1 },
        focus = mixerFocus,
        onFocused = { mixerFocus = null },
        automationActions = AutomationActions(
            add = rhythmVm::addAutomation,
            remove = rhythmVm::removeAutomation,
            clear = rhythmVm::clearAutomation,
            setPoint = rhythmVm::setAutomationPoint,
            toggleRecord = rhythmVm::toggleAutomationRecord,
            setMode = rhythmVm::setAutomationMode,
            setSongPoint = rhythmVm::setAutomationSongPoint,
            edit = rhythmVm::editAutomationLane,
            addFilter = rhythmVm::addFilterAutomation,
            setResolution = rhythmVm::setLaneResolution,
            setLoopSteps = rhythmVm::setAutomationLoopSteps,
            // « Voir le potard »: the 303 knob on the Acide tab, an effect in its track's box.
            showControl = { t ->
                when {
                    t.kind == com.pocketstudio.model.AutoTarget.ACID -> { trail.leave(here(), AppTab.Acide); acidFocus = t.param; tab = AppTab.Acide }
                    t.kind == com.pocketstudio.model.AutoTarget.BUS_PARAM -> mixerFocus = com.pocketstudio.app.mixer.Where.Buses
                    t.ch == com.pocketstudio.model.Mixer.MASTER -> mixerFocus = com.pocketstudio.app.mixer.Where.Master
                    else -> { fxSpot = t; fxChannel = t.ch }
                }
            },
        ),
        export = export,
        hasSong = project.song.isNotEmpty(),
        preferChannel = { workChannel = it },
    )
}
