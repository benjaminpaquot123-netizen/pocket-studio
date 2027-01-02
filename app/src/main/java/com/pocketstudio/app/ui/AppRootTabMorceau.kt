package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.remix.beforePlay
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.app.session.SessionActions
import com.pocketstudio.app.session.SessionScreen
import com.pocketstudio.app.session.SessionScreenUi
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The tab Morceau: the song's structure. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun StructurePage(shell: Shell, simpleView: Boolean, top: (@Composable () -> Unit)?) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    var tab by shell.tabState
    var copyTarget by shell.copyTargetState
    var copySource by shell.copySourceState
    var overviewScene by shell.overviewSceneState
    var overviewCh by shell.overviewChState
    var songChordsOpen by shell.songChordsOpenState
    val trail = shell.trail
    var showLibrary by shell.showLibraryState
    var libraryLive by shell.libraryLiveState
    var fxChannel by shell.fxChannelState
    var liveImportPad by shell.liveImportPadState
    var audioPage by shell.audioPageState
    val pickLiveAudio = shell.pickLiveAudio
    val openLive = shell.openLive
    var liveEditing by shell.liveEditingState
    var showTimeline by shell.showTimelineState
    val here = shell.here
    var showLivePads by shell.showLivePadsState
    var songVersionsOpen by shell.songVersionsOpenState
    val simpleTracksActions = shell.simpleTracksActions
    val tutoHidesFirst by shell.tutoHidesFirstState
    // --- as it was in AppRoot()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    val sessionUi by rhythmVm.sessionUi.collectAsStateWithLifecycle()
    val liveStates by rhythmVm.liveStates.collectAsStateWithLifecycle()
    val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()
    val liveStarting by rhythmVm.liveStarting.collectAsStateWithLifecycle()
    val followSong by rhythmVm.followSong.collectAsStateWithLifecycle()
    val songLoop by rhythmVm.songLoop.collectAsStateWithLifecycle()
    // The song's clock and progress: read only when drawn (and once a beat by the clock's words).
    val songLive = rhythmVm.live.collectAsStateWithLifecycle()
    val all = project.allScenes
    val englishChords = com.pocketstudio.app.settings.englishNotes()
    // Tour 9, ECRANS-LENTS-APPROOT (E1b): the screen's state and its actions built once for what they
    // show, not anew at each change of the flows read here (a part's change composed the whole Structure
    // again: every row, button and card takes this object, compared by identity).
    val sceneInfoNow = sceneInfo(project, copyTarget to copySource)
    val upcomingNow = if (transport.playing) sessionUi.upcoming(project.song.size, project.songLoops, songLoop) else -1
    val playingNow = transport.playing
    val sessionScreenUi = remember(
        project, sessionUi.pending, sessionUi.songIndex, sessionUi.shownSongIndex, playingNow,
        sceneInfoNow, upcomingNow, followSong, englishChords,
    ) {
        SessionScreenUi(
            scenes = List(Scene.MAX) { all.getOrNull(it) },
            current = project.scene,
            pending = sessionUi.pending,
            song = project.song,
            songIndex = sessionUi.songIndex,
            shownSongIndex = sessionUi.shownSongIndex,
            playing = playingNow,
            tempoBpm = project.tempoBpm,
            beatsPerBar = project.beatsPerBar,
            sceneInfo = sceneInfoNow,
            rows = timelineRows(project),
            upcoming = upcomingNow,
            songLoops = project.songLoops,
            followSong = followSong,
            songStep = { if (playingNow) songLive.value.songStep else -1 },
            partSteps = project.song.map { project.partSteps(it) },
            sheetOf = { i -> com.pocketstudio.app.session.partSheetUi(rhythmVm.project.value, i) },
            // C18-morceau-09: the sheet knows whether something changed, as on the timeline.
            project = { rhythmVm.project.value },
            versions = project.songVersions.size,
            chords = com.pocketstudio.app.session.songChordsStrip(project, englishChords),
        )
    }
    val sessionActions = remember(rhythmVm, openLive) {
        val keepCopy = { copy: Int, from: Int -> copyTarget = copy; copySource = from }
        SessionActions(
            openVersions = { songVersionsOpen = true },
            openChords = { songChordsOpen = true },
            partIntent = rhythmVm::partIntent,
            select = rhythmVm::selectScene,
            duplicate = { copyPart(rhythmVm, keepCopy, rhythmVm::duplicateScene) },
            newScene = rhythmVm::newScene,
            clear = rhythmVm::clearScene,
            canRemoveScene = rhythmVm::canRemoveScene,
            removeScene = rhythmVm::removeEmptyScene,
            rename = rhythmVm::renameScene,
            moveScene = rhythmVm::moveScene,
            addPart = rhythmVm::addSongPart,
            insertPart = rhythmVm::insertSongPart,
            newPart = { copy, at ->
                if (copy) copyPart(rhythmVm, keepCopy) { rhythmVm.newSongPart(true, at) } else rhythmVm.newSongPart(false, at)
            },
            duplicatePart = rhythmVm::duplicateSongPart,
            movePart = rhythmVm::moveSongPart,
            removePart = rhythmVm::removeSongPart,
            setRepeats = rhythmVm::setSongRepeats,
            playPart = rhythmVm::playSongPart,
            toggleSong = rhythmVm::toggleSong,
            togglePlay = rhythmVm::togglePlay,
            setSongLoops = rhythmVm::setSongLoops,
            setFollowSong = rhythmVm::setFollowSong,
            performance = { param, v -> if (NativeEngine.isAvailable) NativeEngine.setPerformance(param, v) },
            togglePartTrack = rhythmVm::togglePartTrack,
            setPartScene = rhythmVm::setPartScene,
            setBeatsPerBar = rhythmVm::setBeatsPerBar,
            openLive = openLive,
            whatPlays = { scene -> overviewCh = -1; overviewScene = scene ?: -1 },
            openTimeline = { showTimeline = true },
        )
    }
    SessionScreen(
        sessionScreenUi,
        sessionActions,
        arrangeOnly = !simpleView,
        simple = simpleView,
        top = top,
        tracks = if (simpleView) ({
            val alone by rhythmVm.alone.collectAsStateWithLifecycle()
            SimpleTracksCard(simpleTracks(project, hideFirst = tutoHidesFirst), simpleTracksActions, alone)
        }) else null,
        live = LivePadsUi(
            pads = project.live,
            states = liveStates,
            editing = liveEditing,
            drumSounds = project.drums.lanes.mapIndexedNotNull { i, l -> l.sample?.let { i to it.name } },
            busy = when (val t = sampleTask) {
                is SampleTask.Busy -> t.message
                is SampleTask.Failed -> t.message
                else -> if (liveStarting) tr("Préparation des pads prêts à jouer…") else null
            },
        ),
        liveActions = LivePadsActions(
opened = { rhythmVm.fillLiveStarter(libraryVm::liveStarter) },
            tap = rhythmVm::toggleLive,
            stopAll = rhythmVm::cutEverything,
            setSize = rhythmVm::setLiveSize,
            edit = { liveEditing = it },
            import = { pad -> liveImportPad = pad; rhythmVm.dismissSampleError(); pickLiveAudio.launch(arrayOf("audio/*")) },
            library = { pad -> rhythmVm.dismissSampleError(); libraryLive = pad; showLibrary = true },
            generate = { liveEditing = null; trail.leave(here(), AppTab.Audio); tab = AppTab.Audio; audioPage = 3 },
            fromDrumPad = { pad, drum -> drumPadOnThisLivePad(rhythmVm, pad, drum) },
            setBeats = rhythmVm.padLive::setBeats,
            setOneShot = rhythmVm::setLiveOneShot,
            setGain = rhythmVm::setLiveGain,
            clear = rhythmVm::clearLive,
keep = { rhythmVm.keepLivePadInLibrary(it) },
            // The live pads play through the remix's strip: its effects.
            effects = { fxChannel = 3 },
            fullScreen = { showLivePads = true },
        ),
    )
}

@Composable
@NonRestartableComposable
internal fun MorceauTab(shell: Shell, structureView: @Composable (Boolean, (@Composable () -> Unit)?) -> Unit) {
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    val simple = shell.simple
    val navPrefs = shell.navPrefs
    var partsView by shell.partsViewState
    var overviewScene by shell.overviewSceneState
    var overviewCh by shell.overviewChState
    val trail = shell.trail
    val lifecycleOwner = shell.lifecycleOwner
    var audioPage by shell.audioPageState
    var audioShown by shell.audioShownState
    val openLive = shell.openLive
    var liveEditing by shell.liveEditingState
    val go = shell.go
    var showTimeline by shell.showTimelineState
    val here = shell.here
    val trackSound = shell.trackSound
    val openFromTimeline = shell.openFromTimeline
    val openLaneFromTimeline = shell.openLaneFromTimeline
    // --- as it was in AppRoot()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLiveStates() }
    }
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
    }
    val sessionView = structureView
    // SEA-18: the separation running, its progress and its way back in one touch, on « Mon morceau ».
    // Remix audit 1215, X3: « Mes bouts », the same corner in Simple and in Pro: the workshop in a half
    // sheet over the song, its pieces put on a part, a pad or the Live without leaving it.
    val pieceSets by remixVm.sets.collectAsStateWithLifecycle()
    val pieceBoard = remember(rhythmVm, remixVm) { rhythmVm.stemBoard.beforePlay(remixVm::stop) }
    Column(Modifier.fillMaxSize()) {
    com.pocketstudio.app.remix.SeparationProgressLink.Show(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp))
    com.pocketstudio.app.remix.MyPiecesHost(
        pieceBoard, pieceSets,
        onGo = { kind ->
            pieceBoard.stop()
            if (kind == com.pocketstudio.app.remix.Landing.Kind.TRACK) {
                // Where the new track is: the timeline, in the Structure (the Mode simple has none).
                if (!simple && rhythmVm.project.value.song.isNotEmpty()) { partsView = false; navPrefs.partsView = false }
            } else {
                // V1-029: the pad the piece was put on, open.
                rhythmVm.stemBoard.padToSee()?.let { liveEditing = it }
                openLive()
            }
        },
        modifier = Modifier.fillMaxWidth().weight(1f),
    ) {
    if (simple) {
        sessionView(true, null)
    } else {
        // Phase 36: the one view of the arrangement, its two halves a switch apart.
        val hasSong = project.song.isNotEmpty()
        // SEA-02: the first part added keeps the parts on screen (shown since the song was empty),
        // rather than the timeline taking their place under the finger.
        var hadSong by remember { mutableStateOf(hasSong) }
        if (hasSong != hadSong) {
            SideEffect {
                if (hasSong && !hadSong) { partsView = true; navPrefs.partsView = true }
                hadSong = hasSong
            }
        }
        val showParts = partsView || !hasSong || !hadSong
        val switch: @Composable () -> Unit = {
            StructureSwitch(showParts, timelineEnabled = hasSong) { partsView = it; navPrefs.partsView = it }
        }
        if (showParts) {
            // Tour 9 L11 (N1): the switch stays put over the parts' column, which scrolls under it
            // (riding in the column, it went under the BPM bar as the column moved).
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp)) { switch() }
                // T17-74: no part yet, so no timeline: the voice just laid shows here, by its name.
                if (!hasSong) LaidAudioTracks(project) { id -> trail.leave(here(), AppTab.Audio); audioShown = id; audioPage = 0; go(AppTab.Audio) }
                Box(Modifier.fillMaxWidth().weight(1f)) { sessionView(false, null) }
            }
        } else {
            TimelineRoute(
                rhythmVm, lifecycleOwner, close = { partsView = true; navPrefs.partsView = true },
                openEditor = openFromTimeline, openLane = openLaneFromTimeline,
                embedded = true, lead = switch, expand = { showTimeline = true },
                trackSound = trackSound, whatPlays = { scene -> overviewCh = -1; overviewScene = scene },
            )
        }
    }
    }
    }
}
