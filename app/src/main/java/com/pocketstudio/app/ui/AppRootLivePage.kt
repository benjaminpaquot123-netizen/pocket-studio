package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.rhythm.saidDone
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.launch

// The Live over the studio. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun LivePage(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val reportBug = shell.reportBug
    var tab by shell.tabState
    var helpLabels by shell.helpLabelsState
    var tempoSheetOpen by shell.tempoSheetOpenState
    val trail = shell.trail
    var showLibrary by shell.showLibraryState
    var libraryLive by shell.libraryLiveState
    var libraryMine by shell.libraryMineState
    var libraryCell by shell.libraryCellState
    var fxChannel by shell.fxChannelState
    val lifecycleOwner = shell.lifecycleOwner
    var liveImportPad by shell.liveImportPadState
    var audioPage by shell.audioPageState
    val pickLiveAudio = shell.pickLiveAudio
    var liveImmersive by shell.liveImmersiveState
    var liveTab by shell.liveTabState
    var liveFromPadLive by shell.liveFromPadLiveState
    var liveEditing by shell.liveEditingState
    val closeLive = shell.closeLive
    val here = shell.here
    var showLivePads by shell.showLivePadsState
    // --- as it was in AppRoot()
    LiveRoute(
        rhythmVm, lifecycleOwner, close = closeLive, onTab = { liveTab = it.name },
        cellLibrary = { key, scene -> rhythmVm.dismissSampleError(); libraryCell = com.pocketstudio.app.live.LiveCell(key, scene).save(); libraryMine = true; showLibrary = true },
        under = {
            // Lot 2: the « ? » on the Live page too (its bar replaces the one that carries it elsewhere).
            PositionStrip(
                // Lot 4d: the tempo is in the Live page's own bar (« − 113 + »), not here twice.
                rhythmVm, tempoOpen = tempoSheetOpen, setTempoOpen = { tempoSheetOpen = it }, showTempo = false, playsScene = true,
                helpOn = helpLabels, toggleHelp = { helpLabels = !helpLabels }, reportBug = { reportBug("appui long sur « ? »") },
            )
        },
        openEffects = { fxChannel = it },
        padsActions = com.pocketstudio.app.session.LivePadsActions(
            opened = { rhythmVm.fillLiveStarter(libraryVm::liveStarter) },
            tap = rhythmVm::toggleLive,
            stopAll = rhythmVm::cutEverything,
            setSize = rhythmVm::setLiveSize,
            edit = { liveEditing = it },
            import = { pad -> liveImportPad = pad; rhythmVm.dismissSampleError(); pickLiveAudio.launch(arrayOf("audio/*")) },
            library = { pad -> rhythmVm.dismissSampleError(); libraryLive = pad; showLibrary = true },
            generate = {
                // A take never goes on unseen behind another page: it ends here (armed: dropped).
                if (rhythmVm.performanceTaking) rhythmVm.togglePerformance()
                liveEditing = null; liveFromPadLive = false; closeLive(); trail.leave(here(), AppTab.Audio); tab = AppTab.Audio; audioPage = 3
            },
            fromDrumPad = { pad, drum -> drumPadOnThisLivePad(rhythmVm, pad, drum) },
            setBeats = rhythmVm.padLive::setBeats,
            setOneShot = rhythmVm::setLiveOneShot,
            setGain = rhythmVm::setLiveGain,
            clear = rhythmVm::clearLive,
            keep = { rhythmVm.keepLivePadInLibrary(it) },
            effects = { fxChannel = 3 },
            fullScreen = { showLivePads = true },
        ),
        liveEditing = liveEditing,
        onImmersive = { liveImmersive = it },
    )
}

/**
 * V1-269: drum pad [drum]'s sound put on live pad [pad] from that pad's own menu, and said there. Not in
 * [com.pocketstudio.app.rhythm.liveFromDrumPadBody]: the drum pad's sheet says its own ([drumPadToLive]).
 */
internal fun drumPadOnThisLivePad(vm: com.pocketstudio.app.rhythm.RhythmViewModel, pad: Int, drum: Int) {
    val p = vm.project.value
    if (p.drums.lanes.getOrNull(drum)?.sample == null) return
    vm.liveFromDrumPad(pad, drum)
    vm.saidDone(tr("« %1\$s » est sur le pad %2\$s.", com.pocketstudio.app.rhythm.padName(p, drum), com.pocketstudio.app.padlive.padName(pad)))
}
