package com.pocketstudio.app.ui

import android.Manifest
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.rhythm.PadSoundUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.toggleSliceMarkerIn
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The tab Rythme. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun RythmeTab(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val simple = shell.simple
    var tempoSheetOpen by shell.tempoSheetOpenState
    val trail = shell.trail
    var showLibrary by shell.showLibraryState
    var fxChannel by shell.fxChannelState
    val lifecycleOwner = shell.lifecycleOwner
    val recordPermission = shell.recordPermission
    val pickPadSound = shell.pickPadSound
    val pickZip = shell.pickZip
    val pickFolder = shell.pickFolder
    val go = shell.go
    val here = shell.here
    var guidePad by shell.guidePadState
    val tutoUi by shell.tutoUiState
    // --- as it was in AppRoot()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    val liveState = rhythmVm.live.collectAsStateWithLifecycle()
    val canUndo by rhythmVm.session.canUndo.collectAsStateWithLifecycle()
    val canRedo by rhythmVm.session.canRedo.collectAsStateWithLifecycle()
    val take by rhythmVm.audioRecording.collectAsStateWithLifecycle()
    val performance by rhythmVm.take.collectAsStateWithLifecycle()
    val sampleInfo by rhythmVm.sampleInfo.collectAsStateWithLifecycle()
    val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()
    val slicer by rhythmVm.slicer.collectAsStateWithLifecycle()
    val packsOnPhone by rhythmVm.packsOnPhone.collectAsStateWithLifecycle()
    val kitLibrary by rhythmVm.library.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        rhythmVm.refreshPacks()
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
    }
    // Lot RHYTHM-TETE (tour 9 sweep): during a tutorial in Pro the top bar's « A ▾ » already names the part; its line
    // gives its height to the grid (at 200 % on a 360 dp phone no cell was left above the panel).
    WithPartHeader(rhythmVm, simple, chipSaysPart = !simple && tutoUi != null) { partModifier ->
    // The step and the lit pads: read by the cells and pads that show them (tour 5 « jank »).
    run {
                                RhythmScreen(
        modifier = partModifier,
        simple = simple,
        record = {
            val bar = com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer mes pads"), com.pocketstudio.app.record.TakeSource.PADS)
            // Lot C01 (SONS-48): always in its place, « Garder » greyed until pads are played: shown only
            // then, it came at the first pad and pushed what was under the pads.
            com.pocketstudio.app.record.RecordBar(bar, com.pocketstudio.app.record.recordBarActions(rhythmVm, com.pocketstudio.app.record.TakeSource.PADS), compact = true)
        },
        openPad = guidePad,
        padOpened = { guidePad = null },
        alonePads = rhythmVm.alone.collectAsStateWithLifecycle().value?.target?.takeIf { it.channels.isEmpty() }?.pads.orEmpty(),
        project = project,
        transport = transport,
        live = { liveState.value },
        canUndo = canUndo && take == null && !performance.running,
        canRedo = canRedo && take == null && !performance.running,
        actions = RhythmActions(
            togglePlay = rhythmVm::togglePlay,
            toggleMetronome = rhythmVm::toggleMetronome,
            toggleCountIn = rhythmVm::toggleCountIn,
            hitPad = rhythmVm::hitPad,
            toggleStep = rhythmVm::toggleStep,
            setBars = rhythmVm::setDrumBars,
            fill = rhythmVm::fillPad,
            rotate = rhythmVm::rotatePad,
            cycleRoll = rhythmVm::cycleRoll,
            openEffects = { fxChannel = 0 },
            openPadEffects = { fxChannel = com.pocketstudio.model.Mixer.padChannel(rhythmVm.transport.value.selectedPad) },
            openLibrary = { showLibrary = true },
            toKeyboard = { if (rhythmVm.padToKeyboard()) { trail.leave(here(), AppTab.Synthe); go(AppTab.Synthe) } },
            keepInLibrary = { rhythmVm.keepPadInLibrary() },
            setPadPan = rhythmVm::setPadPan,
            setHitPan = rhythmVm::setHitPan,
            setHitPitch = rhythmVm::setHitPitch,
            setHitOffset = rhythmVm::setHitOffset,
            setHitVelocity = rhythmVm::setHitVelocity,
            toggleHit = rhythmVm::toggleHit,
            cycleVelocity = rhythmVm::cycleVelocity,
            clearPad = rhythmVm::clearPad,
            nudgeTempo = rhythmVm::nudgeTempo,
            tapTempo = rhythmVm::tapTempo,
            setSwing = rhythmVm::setSwing,
            undo = { undoAndSay(rhythmVm, context) },
            redo = rhythmVm::redo,
            importSample = pickPadSound,
            startRecording = {
                if (hasMic(context)) rhythmVm.startRecording()
                else recordPermission.launch(Manifest.permission.RECORD_AUDIO)
            },
            stopRecording = rhythmVm::stopRecording,
            removeSample = rhythmVm::removeSample,
            dismissSampleError = rhythmVm::dismissSampleError,
            editSample = rhythmVm::editPadSample,
            openSlicer = rhythmVm::openSlicer,
            closeSlicer = rhythmVm::closeSlicer,
            setSliceMode = rhythmVm::setSliceMode,
            setSliceSensitivity = rhythmVm::setSliceSensitivity,
            setSliceGrid = rhythmVm::setSliceGrid,
            toggleSliceMarker = rhythmVm::toggleSliceMarkerIn,
            applySlices = rhythmVm::applySlices,
            resampleSong = rhythmVm::resampleSong,
            cancelResample = rhythmVm::cancelResample,
            importFolder = { pickFolder.launch(null) },
            importZip = { pickZip.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
            openTempo = { tempoSheetOpen = true },
            selectPad = rhythmVm::selectPad,
            setPadVolume = rhythmVm::setPadVolume,
            setPadPanOf = rhythmVm::setPadPanOf,
            padPanDone = rhythmVm::padPanDoneOf,
            togglePadMute = rhythmVm::togglePadMute,
            removeSampleOf = rhythmVm::removeSampleOf,
            padSounds = { lane -> padSoundOptions(lane, packsOnPhone).map { it.name } },
            listenPadAlone = { lane ->
                val a = rhythmVm.alone.value
                if (a != null && a.target.channels.isEmpty() && lane in a.target.pads) rhythmVm.stopAlone()
                else rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)))
            },
            holdAlone = rhythmVm::holdAlone,
            pickPadSound = { lane, i ->
                padSoundOptions(lane, packsOnPhone).getOrNull(i)?.let { option ->
                    rhythmVm.dismissSampleError()
                    libraryVm.use(option.ref) { pcm ->
                        if (!rhythmVm.placeOnPad(pcm, libraryName(option), oneShot = true)) {
                            libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
                        }
                    }
                }
            },
            addPadLayer = { lane, i ->
                padSoundOptions(lane, packsOnPhone).getOrNull(i)?.let { option ->
                    rhythmVm.dismissSampleError()
                    libraryVm.use(option.ref) { pcm ->
                        if (!rhythmVm.addPadLayer(lane, pcm, libraryName(option))) {
                            libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
                        }
                    }
                }
            },
            removePadLayer = rhythmVm::removePadLayer,
            setPadLayerFrom = rhythmVm::setPadLayerFrom,
            openKits = rhythmVm::refreshPacks,
            chooseKit = rhythmVm::chooseKit,
            paintStep = rhythmVm::paintStep,
            paintEnd = rhythmVm::paintEnd,
            setRoll = rhythmVm::setRoll,
            burst = rhythmVm::burstAt,
            setSpread = rhythmVm::setSpread,
            setPadLength = rhythmVm::setPadLength,
            setHitChance = rhythmVm::setHitChance,
            rerollChances = rhythmVm::rerollChances,
        ),
        padSound = PadSoundUi(sampleInfo, sampleTask, slicer),
        kits = rhythmVm.kitChoices(packsOnPhone, kitLibrary),
    )
    }
    }
}
