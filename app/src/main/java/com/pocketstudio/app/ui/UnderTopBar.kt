package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.playedBeat
import com.pocketstudio.model.DefaultNames

/**
 * Right under the top bar, on every tab, from the open project: the rename bar when shown alone ([renaming];
 * in the app, AppRoot puts it at the bottom, SEA-63), the play strip (tempo, position, « ⟳ Partie ») and, while
 * a track is soloed, its « Solo » chip; and the tempo sheet the tempo opens
 * ([tempoOpen]). [rename]: what renaming does (the app also saves at once and refreshes « Mes projets »).
 */
@Composable
fun UnderTopBar(
    vm: RhythmViewModel,
    tempoOpen: Boolean,
    setTempoOpen: (Boolean) -> Unit,
    renaming: Boolean,
    closeRename: () -> Unit,
    rename: (String) -> Unit = vm::renameProject,
    /** False on the Live page and the timeline: the tempo and the position only (their ▶ has its own meaning there). */
    controls: Boolean = true,
    /** Phase 36: the « ? » that labels the screen (null: none), and what it does. */
    helpOn: Boolean? = null,
    toggleHelp: () -> Unit = {},
    /** A long press on the « ? »: « Signaler un bug » (null: no shortcut). */
    reportBug: (() -> Unit)? = null,
    /** « ⟳ Partie » offered (false: the Mode simple, where it shows only while a part loops, to stop it). */
    loopChip: Boolean = true,
    /** « − 113 + »: − and + a BPM beside the tempo (the Live page). */
    tempoSteps: Boolean = false,
    /** False: no tempo in the strip (the page shows it itself). */
    showTempo: Boolean = true,
    /** V2-137: the page's own ▶ plays the part shown, not the song (the Live): stopped, the strip says that part. */
    playsScene: Boolean = false,
) {
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val sessionUi by vm.sessionUi.collectAsStateWithLifecycle()
    val loopPart by vm.loopPart.collectAsStateWithLifecycle()
    val playFrom by vm.playFrom.collectAsStateWithLifecycle()
    // Changes once a bar at most, and is read only by the position's text.
    val bar = vm.playBar.collectAsStateWithLifecycle()
    // S-n7-5: as the bar, once a beat.
    val beat = vm.playedBeat.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(transport.playing) {
        if (transport.playing) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.pollPosition() }
    }
    val playing = transport.playing
    // Tour 6 lot 8 (U1): the part queued by « Jouer depuis… » while the song plays, said by the strip until it comes.
    val position = remember(project, playing, sessionUi, playFrom, loopPart, bar, beat, playsScene) {
        { stripPosition(project, playing, sessionUi, bar.value, playFrom, loopPart || (playsScene && !playing), beat.value) }
    }
    val parts = project.song.map { partName(project, it.scene) }
    val soloed = soloedTracks(project)
    val padLoops = if (controls) padLoopsPlaying(vm, project) else emptyList()
    Column {
        // SEA-63: in the app the rename bar is at the bottom (AppRoot's RenameAtThumb, renaming = false here); shown alone, here.
        if (renaming) RenameAtThumb(project.name, closeRename, rename)
        val tempoSet by vm.tempoSet.collectAsStateWithLifecycle()
        // REP-TUTO-7: in the biggest letters both lines together left « Enregistrer » no height: for its few seconds the tempo's
        // line stands in the strip's place, its letters capped as the bars'. Not under a notice, which lies over the strip.
        val notice by vm.notice.collectAsStateWithLifecycle()
        val tight = controls && barsTakeThePage()
        if (tempoSet == null || notice != null || !tight) PlayStrip(
            PlayStripUi(
                project.tempoBpm, hasSong = controls && project.song.isNotEmpty(), loopPart = loopPart, playing = playing, position = position, parts = parts,
                soloed = soloed, helpOn = helpOn,
                loopChip = loopChip || loopPart, showTempo = showTempo, padLoops = padLoops,
            ),
            PlayStripActions(stopPads = vm::stopLive, openTempo = { setTempoOpen(true) }, nudgeTempo = if (tempoSteps) vm::nudgeTempo else null, setLoopPart = vm::setLoopPart, playFrom = vm::playSongPart, playWholeSong = vm::listenFromStart, clearSolos = vm::clearSolos, toggleHelp = toggleHelp, reportBug = reportBug),
        )
        // V2-009: a solo is said by the strip's own chip, lying down or upright: a banner here pushed the page's buttons down.
        BarLetters(cap = tight) { TempoBanner(tempoSet, vm::undoTempoSet, vm::dismissTempoSet) }
    }
    if (tempoOpen) TempoSheetOf(vm, setTempoOpen)
}

/** The tempo's sheet; whatever it changes until it closes is one undo step. */
@Composable
internal fun TempoSheetOf(vm: RhythmViewModel, setTempoOpen: (Boolean) -> Unit) {
    val project by vm.project.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.beginTempoSheet() }
    TempoSheet(project.tempoBpm, TempoActions(set = vm::setSheetTempo, tap = vm::tapSheetTempo, lead = project.tempoLead, backToLead = vm::backToLeadTempo), onClose = { setTempoOpen(false) })
}

/** V1-110: « Découper la chanson » hides the strip that opens the tempo's sheet; the thumb bar's tempo opens it here, over the cut. */
@Composable
@NonRestartableComposable
internal fun TempoOverCut(shell: Shell) {
    if (shell.tempoSheetOpenState.value && com.pocketstudio.app.remix.cutOnScreen.value) TempoSheetOf(shell.rhythmVm) { shell.tempoSheetOpenState.value = it }
}

/** V2-111: the names of the pads' loops sounding now or about to (a sound played once is none), as the engine says. */
@Composable
private fun padLoopsPlaying(vm: RhythmViewModel, project: com.pocketstudio.model.Project): List<String> {
    val states by vm.liveStates.collectAsStateWithLifecycle()
    val loops = remember(project.live) { (0 until com.pocketstudio.model.LivePads.ALL).filter { project.live.at(it)?.oneShot == false } }
    val lifecycleOwner = LocalLifecycleOwner.current
    // Nothing to follow while no pad holds a loop.
    LaunchedEffect(loops.isEmpty()) {
        if (loops.isNotEmpty()) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.pollLiveStates() }
    }
    return loops.filter { (states.getOrNull(it) ?: 0) != 0 }.mapNotNull { project.live.at(it)?.name }.map(DefaultNames::shown).distinct()
}

/**
 * The strip on the Live page and the timeline, under their own bar: the tempo (a touch opens its
 * sheet) and where the music is (« C · Drop · mes. 9/60 », or the scene looping): no « ⟳ Partie »
 * nor « Jouer depuis… » there, since ▶ on those pages has its own meaning (the Live page plays the
 * scene shown; the timeline the song).
 */
@Composable
fun PositionStrip(
    vm: RhythmViewModel, tempoOpen: Boolean, setTempoOpen: (Boolean) -> Unit,
    /** Lot 2: the « ? » on the Live page too (null: none). */
    helpOn: Boolean? = null, toggleHelp: () -> Unit = {}, reportBug: (() -> Unit)? = null,
    /** « − 113 + » (the Live page). */
    tempoSteps: Boolean = false,
    /** Lot 4d: false where the page shows the tempo itself (the Live page's bar). */
    showTempo: Boolean = true,
    /** V2-137: the page's ▶ plays the part shown (the Live page). */
    playsScene: Boolean = false,
) = UnderTopBar(vm, tempoOpen, setTempoOpen, renaming = false, closeRename = {}, controls = false, helpOn = helpOn, toggleHelp = toggleHelp, reportBug = reportBug, tempoSteps = tempoSteps, showTempo = showTempo, playsScene = playsScene)

/** The play strip's position: what [playPosition] says of [p] now. */
internal fun stripPosition(p: com.pocketstudio.model.Project, playing: Boolean, session: com.pocketstudio.app.rhythm.SessionUi, bar: Int, playFrom: Int, loopPart: Boolean, beat: Int = -1): PlayPosition? =
    playPosition(p, playing, session.shownSongIndex, bar, playFrom, loopPart, session.queued)
        ?.let { if (playing && bar >= 0 && beat >= 0) it.copy(beat = beat + 1) else it }

/** SEA-63: the rename bar at the bottom, over the keyboard when it is up: the field and « OK » at thumb reach. */
@androidx.compose.runtime.Composable
internal fun RenameAtThumb(projectName: String, closeRename: () -> Unit, rename: (String) -> Unit) {
    androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.imePadding()) {
        RenameProjectBar(
            DefaultNames.shown(projectName),
            onDone = { name ->
                closeRename()
                if (name.isNotBlank() && name.trim() != DefaultNames.shown(projectName)) rename(name)
            },
            onDismiss = closeRename,
        )
    }
}
