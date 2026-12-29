package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.audioSpans
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.partKeys
import com.pocketstudio.model.songLanesOf
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The Timeline's page. Out of AppRoot.kt (lot decoupe-approot).

/**
 * The timeline rows: drums, acid, then each instrument and audio track in its colour; an audio
 * take's waveform from [info] (the loaded sounds' peaks) when it is there.
 */
fun timelineRows(
    p: Project, info: Map<String, com.pocketstudio.app.rhythm.SampleInfo> = emptyMap(),
    stems: com.pocketstudio.app.rhythm.StemOverview? = null,
): List<com.pocketstudio.app.session.TimelineRow> =
    listOfNotNull(
        com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.DRUMS, "Batterie", com.pocketstudio.app.live.DRUMS_COLOR),
        // Audit ultra round 1, n° 32: an Acid 303 that plays nowhere is not shown (the assistant's Boom bap
        // seemed to add a track it never offered), as in « Mes pistes »; its tab is still in Sons.
        com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.ACID, com.pocketstudio.model.DefaultNames.ACID, com.pocketstudio.app.acid.AcidLook.Track)
            .takeIf { acidPlays(p) },
    ) + p.instrumentTracks.map { t ->
        com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.inst(t.id), t.name, com.pocketstudio.ui.trackColor(t.color))
    } + p.audioTracks.map { t ->
        // Where its take is really heard in each part (its scene's parts, its place in the song).
        val clip = t.clip
        com.pocketstudio.app.session.TimelineRow(
            com.pocketstudio.model.SongPart.audio(t.id), t.name, com.pocketstudio.app.audiotracks.audioTrackColor(t), spans = p.audioSpans(t.id),
            peaks = clip?.let { info[it.file]?.peaks },
            takeSteps = clip?.steps(p.tempoBpm) ?: 0,
            takeStart = if (clip?.song == true) clip.start else -1,
        )
    } + remixRows(p, stems)

/** The song's curves shown on the timeline (« Morceau » mode, with points), each under its track or with the whole mix. */
fun timelineLanes(p: Project): List<com.pocketstudio.app.session.TimelineLane> {
    val strips = mixerStrips(p)
    val keys = p.partKeys
    return (keys + listOf<String?>(null)).flatMap { key ->
        p.songLanesOf(key).map { i ->
            val target = p.automation[i].target
            val full = com.pocketstudio.app.mixer.automationLabel(target, p.mixer.channels, p.mixer.master, strips)
            // Report 0.22.1: under its track a curve does not repeat the track (« Volume · Batterie » under Batterie).
            val track = if (key == null) null else strips.firstOrNull { it.ch == target.ch }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) }
            val label = track?.let { full.removeSuffix(" · $it").removePrefix("$it · ").trim() }?.takeIf { it.isNotEmpty() } ?: full
            com.pocketstudio.app.session.TimelineLane(i, key, label)
        }
    }
}

/** The « Ligne du temps » with its state from the ViewModel; every gesture goes back to it. */
@Composable
internal fun TimelineRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    openEditor: (Int, String) -> Unit,
    openLane: (Int) -> Unit,
    /** Under the timeline's own bar: the position strip (tempo, « mes. x/y »). */
    under: (@Composable () -> Unit)? = null,
    /** Phase 36: inside the Structure space (see [com.pocketstudio.app.session.TimelineScreen]). */
    embedded: Boolean = false,
    lead: (@Composable () -> Unit)? = null,
    expand: (() -> Unit)? = null,
    trackSound: ((String) -> Unit)? = null,
    whatPlays: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val sessionUi by vm.sessionUi.collectAsStateWithLifecycle()
    val loop by vm.songLoop.collectAsStateWithLifecycle()
    val canUndo by vm.session.canUndo.collectAsStateWithLifecycle()
    val canRedo by vm.session.canRedo.collectAsStateWithLifecycle()
    val take by vm.audioRecording.collectAsStateWithLifecycle()
    val recording by vm.recording.collectAsStateWithLifecycle()
    val performance by vm.take.collectAsStateWithLifecycle()
    // The song's place: read only when drawn (the playhead), the screen never recomposes with it.
    val live = vm.live.collectAsStateWithLifecycle()
    val songStep = remember(live, transport.playing) { { if (transport.playing) live.value.songStep else -1 } }
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.pollLive() }
    }
    val sampleInfo by vm.sampleInfo.collectAsStateWithLifecycle()
    val stemOverview by vm.stemOverview.collectAsStateWithLifecycle()
    val rows = remember(project, sampleInfo, stemOverview) { timelineRows(project, sampleInfo, stemOverview) }
    val lanes = remember(project) { timelineLanes(project) }
    // No undo during a take: it could remove the track it goes to.
    val undoable = take == null && !recording && !performance.running
    // The timeline's loop is a tool of that view: leaving it plays the whole song again.
    if (embedded) DisposableEffect(Unit) { onDispose { vm.setSongLoop(null) } }
    com.pocketstudio.app.session.TimelineScreen(
        under = under, embedded = embedded, lead = lead, expand = expand,
        ui = com.pocketstudio.app.session.TimelineUi(
            project, rows, lanes,
            playing = transport.playing,
            songIndex = if (transport.playing) sessionUi.shownSongIndex else -1,
            upcoming = if (transport.playing) sessionUi.upcoming(project.song.size, project.songLoops, loop) else -1,
            songStep = songStep,
            loop = loop,
            canUndo = canUndo && undoable,
            canRedo = canRedo && undoable,
        ),
        actions = com.pocketstudio.app.session.TimelineActions(
            back = close,
            togglePlay = {
                // Looping: ▶ starts on the loop's first part.
                val l = vm.songLoop.value
                if (!vm.transport.value.playing && l != null) vm.playSongPart(l.first) else vm.toggleSong()
            },
            playPart = vm::playSongPart,
            togglePartTrack = vm::togglePartTrack,
            setPartScene = vm::setPartScene,
            duplicatePart = vm::duplicateSongPart,
            removePart = vm::removeSongPart,
            movePart = vm::moveSongPart,
            setRepeats = vm::setSongRepeats,
            splitPart = vm::splitSongPart,
            insertPart = vm::insertSongPart,
            openEditor = openEditor,
            toggleMute = vm::toggleMute,
            toggleSolo = vm::toggleSolo,
            toggleStemMute = vm::toggleStemMute,
            toggleStemSolo = vm::toggleStemSolo,
            cutStem = vm::cutStemAt,
            moveStemPiece = vm::moveStemPieceAt,
            fadeStemPiece = vm::toggleStemFadeAt,
            removeStemPiece = vm::removeStemPieceAt,
            resetStem = vm::resetStem,
            setLoop = vm::setSongLoop,
            openLane = openLane,
            undo = { undoAndSay(vm, context) },
            redo = vm::redo,
            partIntent = vm::partIntent,
            trackSound = trackSound,
            whatPlays = whatPlays,
            // Lot SESSION-SYNTH P-g10: « Renommer » in the timeline's part sheet, in the app too.
            renameScene = vm::renameScene,
        ),
    )
}

@Composable
@NonRestartableComposable
internal fun TimelinePage(shell: Shell, padding: PaddingValues) {
    val rhythmVm = shell.rhythmVm
    var overviewScene by shell.overviewSceneState
    var overviewCh by shell.overviewChState
    var tempoSheetOpen by shell.tempoSheetOpenState
    val lifecycleOwner = shell.lifecycleOwner
    var showTimeline by shell.showTimelineState
    val trackSound = shell.trackSound
    val openFromTimeline = shell.openFromTimeline
    val openLaneFromTimeline = shell.openLaneFromTimeline
    // --- as it was in AppRoot()
    // The timeline's loop is a tool of that screen: leaving it plays the whole song again.
    DisposableEffect(Unit) { onDispose { rhythmVm.setSongLoop(null) } }
    Box(Modifier.padding(padding).fillMaxSize()) {
        TimelineRoute(
            rhythmVm, lifecycleOwner, close = { showTimeline = false },
            under = { PositionStrip(rhythmVm, tempoOpen = tempoSheetOpen, setTempoOpen = { tempoSheetOpen = it }) },
            openEditor = openFromTimeline,
            openLane = openLaneFromTimeline,
            trackSound = trackSound,
            whatPlays = { scene -> overviewCh = -1; overviewScene = scene },
        )
    }
}
