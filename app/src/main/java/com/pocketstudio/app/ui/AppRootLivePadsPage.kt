package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import com.pocketstudio.app.session.LivePadsActions

// The live pads over the studio. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun LivePadsPage(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    var showLibrary by shell.showLibraryState
    var libraryLive by shell.libraryLiveState
    var libraryMine by shell.libraryMineState
    var fxChannel by shell.fxChannelState
    val lifecycleOwner = shell.lifecycleOwner
    val recordLivePad = shell.recordLivePad
    var liveEditing by shell.liveEditingState
    val closeLivePads = shell.closeLivePads
    // --- as it was in AppRoot()
    // Drawn above the page it was opened from, which stays as it was (its scroll, its tab).
    Box(Modifier.fillMaxSize().zIndex(1f)) {
        LivePadsRoute(
            rhythmVm, lifecycleOwner, close = closeLivePads,
            openEffects = { fxChannel = it },
            padsActions = com.pocketstudio.app.session.LivePadsActions(
                opened = { rhythmVm.fillLiveStarter(libraryVm::liveStarter) },
                tap = rhythmVm::toggleLive,
                stopAll = rhythmVm::cutEverything,
                edit = { liveEditing = it },
                setSize = rhythmVm::setLiveSize,
                library = { pad -> rhythmVm.dismissSampleError(); libraryLive = pad; showLibrary = true },
                browse = { pad, mine -> rhythmVm.dismissSampleError(); libraryLive = pad; libraryMine = mine; showLibrary = true },
                record = recordLivePad,
                stopRecord = rhythmVm::stopRecording,
                clear = rhythmVm::clearLive,
                keep = { rhythmVm.keepLivePadInLibrary(it) },
            ),
        )
    }
}
