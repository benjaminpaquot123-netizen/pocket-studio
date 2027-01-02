package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.remix.RemixActions
import com.pocketstudio.app.remix.RemixScreen
import com.pocketstudio.app.remix.RemixUi
import com.pocketstudio.app.remix.beforePlay
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The tab Audio, the Remix. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ColumnScope.RemixPage(shell: Shell, structureView: @Composable (Boolean, (@Composable () -> Unit)?) -> Unit) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    val simple = shell.simple
    val navPrefs = shell.navPrefs
    var partsView by shell.partsViewState
    val studioVisit by shell.studioVisitState
    val trail = shell.trail
    var libraryCutAsk by shell.libraryCutAskState
    var fxChannel by shell.fxChannelState
    val lifecycleOwner = shell.lifecycleOwner
    val askNotifications = shell.askNotifications
    val pickSong = shell.pickSong
    val openLive = shell.openLive
    var liveEditing by shell.liveEditingState
    val go = shell.go
    val here = shell.here
    var songImport by shell.songImportState
    var songImportFromHome by shell.songImportFromHomeState
    // --- as it was in AppRoot()
    val remixState by remixVm.state.collectAsStateWithLifecycle()
    val sets by remixVm.sets.collectAsStateWithLifecycle()
    val modelInstalled by remixVm.modelInstalled.collectAsStateWithLifecycle()
    val preview by remixVm.preview.collectAsStateWithLifecycle()
    val remixMemory by remixVm.memoryProblem.collectAsStateWithLifecycle()
    val remixMemoryNever by remixVm.memoryNever.collectAsStateWithLifecycle()
    // The free memory changes: read again each time the Remix page is shown.
    LaunchedEffect(Unit) { remixVm.checkMemory() }
    val cutHand = com.pocketstudio.app.remix.rememberCutHandSong(rhythmVm)
    // « Écouter » belongs to this page: leaving it stops the song (audit 02 M6),
    // never mixed into the project played elsewhere. Turning the phone keeps it.
    DisposableEffect(Unit) {
        onDispose { if (context.findActivity()?.isChangingConfigurations != true) remixVm.stop() }
    }
    val remixLoading by rhythmVm.remixLoading.collectAsStateWithLifecycle()
    val remixStretching by rhythmVm.remixStretching.collectAsStateWithLifecycle()
    val overview by rhythmVm.stemOverview.collectAsStateWithLifecycle()
    val stemPosition by rhythmVm.stemPosition.collectAsStateWithLifecycle()
    // A8 (audit remix 1215): a song of the library cut apart has its own board; the project's stays.
    val apart by rhythmVm.apartBoard.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollStemPosition() }
    }
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { remixVm.pollPreview() }
    }
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()
    val remixPadBars by rhythmVm.remixPadBars.collectAsStateWithLifecycle()
    val stemPadAsk by rhythmVm.stemPadAsk.collectAsStateWithLifecycle()
    val remixCut by rhythmVm.remixCut.collectAsStateWithLifecycle()
    val remixSampleInfo by rhythmVm.sampleInfo.collectAsStateWithLifecycle()
    // R2: the project's song, where the song's voice can come in.
    val remixPlan = remember(project.song, project.scenes, project.stepsPerBar) {
        project.song.takeIf { it.isNotEmpty() }?.let { song ->
            com.pocketstudio.app.remix.SongPlan(
                song.map { partName(project, it.scene) to project.partSteps(it) },
                project.stepsPerBar,
                com.pocketstudio.model.RemixVoice.places(project) { partName(project, it) },
            )
        }
    }
    // The project's ▶ and « Écouter » never sound together (remix lot 1, Sarah: two voices at
    // once): ▶ from the top bar, a part touched or « Jouer depuis… » stops « Écouter » too.
    LaunchedEffect(transport.playing) { if (transport.playing) remixVm.pause() }
    // The stem board's actions (B3, the board itself is B1's): a stretch heard alone
    // and the Remix's « Écouter » share the preview player, never sound together.
    val stemBoard = remember(rhythmVm, remixVm) { rhythmVm.stemBoard.beforePlay(remixVm::stop) }
    // CMA-13: « Annuler » or « Rétablir » changed the song's cuts: the cut screen (which reads them only
    // when it opens) opens again on them, never showing a piece the project no longer has.
    val cutsBack by rhythmVm.cutsBack.collectAsStateWithLifecycle()
    // V2-020: unless the open cut screen took its own cut back with the project's step: it shows them already.
    val cutsShown = remember { intArrayOf(cutsBack) }
    if (cutsBack != cutHand.followed) cutsShown[0] = cutsBack
    var cutsSeen by remember { mutableIntStateOf(cutsBack) }
    val visitKey = remixVisit(studioVisit, stemBoard)
    androidx.compose.runtime.key(cutsShown[0], visitKey) {
    RemixScreen(
        RemixUi(
            modelInstalled, remixState, sets, preview,
            remix = project.remix,
            remixLoading = remixLoading,
            stretching = remixStretching,
            transportPlaying = transport.playing,
            projectBpm = project.tempoBpm,
            padTask = when (val t = sampleTask) {
                is SampleTask.Busy -> t.message
                is SampleTask.Failed -> t.message
                else -> null
            },
            overview = overview,
            position = stemPosition,
            memoryProblem = remixMemory,
            memoryNever = remixMemoryNever,
            plan = remixPlan,
            songSteps = project.remixSteps(),
            padBars = remixPadBars,
            cut = remixCut?.let { c ->
                val sample = project.drums.lanes.getOrNull(c.lane)?.sample
                val info = sample?.let { remixSampleInfo[it.file] }
                com.pocketstudio.app.remix.RemixCutUi(c.lane, c.message, sample, info?.seconds ?: 0.0, info?.peaks ?: FloatArray(0))
            },
            padAsk = stemPadAsk?.let { com.pocketstudio.app.remix.PadAsk(it.lane, com.pocketstudio.app.rhythm.padName(project, it.lane), List(16) { l -> com.pocketstudio.app.rhythm.padName(project, l) }) },
            projectKey = com.pocketstudio.app.remix.keyLabel(project.harmony, SettingsStore.state.value.englishNotes),
            board = apart ?: overview?.let { ov ->
                project.remix.setId?.let { id ->
                    com.pocketstudio.app.remix.StemBoardUi(id, project.remix.name, ov.frames, project.remix.songBpm, project.remix.firstBeat, rhythmVm.boardPeaks, songFrame = rhythmVm.stemPosition)
                }
            },
        ),
        RemixActions(
            effects = { fxChannel = 3 },
            downloadModel = { remixVm.downloadModel(); askNotifications() },
            checkMemory = remixVm::checkMemory,
            pickSong = { pickSong.launch(arrayOf("audio/*")) },
            cancel = remixVm::cancel,
            dismiss = remixVm::dismiss,
            // « Écouter » stops the project and the board's stretch first (they never sound together).
            playAll = { set -> stemBoard.stop(); if (rhythmVm.transport.value.playing) rhythmVm.togglePlay(); remixVm.playAll(set) },
            toggleStem = { set, stem ->
                stemBoard.stop()
                // A switch of another song (or of none playing) starts « Écouter ».
                if (remixVm.preview.value?.setId != set.id && rhythmVm.transport.value.playing) rhythmVm.togglePlay()
                remixVm.toggleStem(set, stem)
            },
            pause = remixVm::pause,
            stemToLive = rhythmVm::stemToLive,
            setFollowTempo = rhythmVm::setRemixFollowTempo,
            delete = remixVm::delete,
            useSong = { set ->
                // R2: the parts switched off while listening (« Voix » alone) come in muted; « Écouter »
                // then stops: the song now plays with the project (remix lot 1: two voices at once).
                val heard = preview?.takeIf { it.setId == set.id }?.on ?: remixVm.heardFor(set.id)
                remixVm.pause()
                // Step 5c: its choices first (« Mettre Boys dans mon projet »).
                songImportFromHome = false
                songImport = set to heard
            },
            // A8 (audit remix 1215): « Découper ce que je veux » opens the song's cut screen and nothing
            // else: the project's song, its cuts and its undo stay as they were; the cuts go to the workshop.
            cutSong = { set ->
                remixVm.pause()
                if (rhythmVm.project.value.remix.setId != set.id) rhythmVm.cutApart(set)
            },
            cutClosed = { rhythmVm.stemBoard.drumTarget = null; rhythmVm.closeApart() },
            clearRemix = rhythmVm::clearRemix,
            // The project's ▶ and « Écouter » never sound together.
            togglePlay = { remixVm.pause(); stemBoard.stop(); rhythmVm.togglePlay() },
            board = stemBoard,
            // Remix audit 1215, P8: « Voir » after « Sur une piste »: the song's timeline, where the new track is.
            seeSong = {
                stemBoard.stop()
                if (rhythmVm.project.value.song.isNotEmpty()) { partsView = false; navPrefs.partsView = false }
                trail.leave(here(), AppTab.Morceau)
                go(AppTab.Morceau)
            },
            openLive = { stemBoard.stop(); rhythmVm.stemBoard.padToSee()?.let { liveEditing = it }; openLive() },
            openDrums = { stemBoard.stop(); trail.leave(here(), AppTab.Rythme); go(AppTab.Rythme) },
            retry = remixVm::retry,
            setStartBar = rhythmVm::setRemixStartBar,
            setStemVolume = rhythmVm::setStemVolume,
            toggleStemMute = rhythmVm::toggleStemMute,
            toggleStemSolo = rhythmVm::toggleStemSolo,
            stemToPad = rhythmVm::stemToPad,
            setStartAt = rhythmVm::setRemixStartAt,
            setAt = rhythmVm::setRemixAt,
            setPadBars = rhythmVm::setRemixPadBars,
            splitVoice = rhythmVm::splitVoice,
            drumsToKit = rhythmVm::drumsToKit,
            bassToNotes = rhythmVm::bassToNotes,
            voiceToNotes = rhythmVm::voiceToNotes,
            confirmPad = rhythmVm::confirmStemPad,
            dismissPadAsk = rhythmVm::dismissStemPadAsk,
            editCut = rhythmVm::editCut,
            playCut = rhythmVm::playCut,
        ),
        // Lot D: on an expanded width, the Structure beside the cut screen (in the Mode simple too: its parts' list).
        structure = {
            LaunchedEffect(Unit) {
                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLiveStates() }
            }
            structureView(simple, null)
        },
        cutAsked = libraryCutAsk ?: project.remix.setId?.takeIf { cutsShown[0] != cutsSeen },
        cutAskHandled = { libraryCutAsk = null; cutsSeen = cutsShown[0] },
    )
    }
}
