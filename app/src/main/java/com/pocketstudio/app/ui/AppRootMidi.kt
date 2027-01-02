package com.pocketstudio.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pocketstudio.app.midi.KnobsViewModel
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.midi.KnobSettings
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.distinctUntilChanged

// MIDI: the devices, the pads, the controller's page. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun MidiIn(shell: Shell) {
    val midiVm = shell.midiVm
    val rhythmVm = shell.rhythmVm
    val knobsVm = shell.knobsVm
    var permissionHelp by shell.permissionHelpState
    // --- as it was in AppRoot()
    val bluetoothPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.all { it }) midiVm.scanBluetooth()
        else permissionHelp = tr("Le Bluetooth (appareils à proximité) est refusé : autorise-le dans les réglages de l'appareil pour trouver un clavier MIDI.")
    }
    shell.bluetoothPermission = bluetoothPermission
    // « Apprendre mes pads »: the notes heard so far, kept for the device once done.
    val padsHeard = remember { mutableListOf<Int>() }
    shell.padsHeard = padsHeard
    val finishPads: () -> Unit = {
        val name = midiVm.state.value.controller?.name
        if (name != null && padsHeard.isNotEmpty()) knobsVm.setPads(name, padsHeard.toList())
        padsHeard.clear()
        midiVm.learnPads(false)
    }
    shell.finishPads = finishPads
    // MIDI clock, start and stop drive the project's tempo and transport (main thread).
    LaunchedEffect(Unit) {
        midiVm.commands.collect { c ->
            // Pad Live shown: the controller's pads play its pads (lot B2).
            if (rhythmVm.padLive.midi(c)) return@collect
            when (c) {
                // Following another machine's clock: no count-in, Start from the top (lined up again), Continue from where it stopped.
                MidiCommand.Start -> rhythmVm.midiStart(fromTop = true)
                MidiCommand.Continue -> rhythmVm.midiStart(fromTop = false)
                MidiCommand.Stop -> rhythmVm.stop()
                is MidiCommand.Tempo -> rhythmVm.followClockTempo(c.bpm)
                is MidiCommand.Note -> rhythmVm.midiNote(c.channel, c.pitch, c.velocity, c.on)
                is MidiCommand.Control -> {
                    val m = midiVm.state.value
                    controllerMoved(rhythmVm, knobsVm, c, m.controller?.name ?: m.sources.firstOrNull { it.id == m.connected }?.name)
                }
                // The Live page's pads: launches, mutes, live pads (the drums are played on the MIDI thread).
                // Step 4f: while a drum cell records, they play the drums into it; their strength reaches the live pads.
                is MidiCommand.Pad -> if (!rhythmVm.midiCellPad(c.index, c.velocity)) knobsVm.pad(c.index, c.velocity)
                is MidiCommand.PadUp -> Unit
                is MidiCommand.PadLearnt -> {
                    if (c.packed !in padsHeard) padsHeard += c.packed
                    midiVm.padsLearnt(padsHeard.size)
                    if (padsHeard.size >= com.pocketstudio.model.midi.Controllers.PADS) finishPads()
                }
            }
        }
    }
    // The controller connected: its profile and its own pads (as « Apprendre mes pads » kept them).
    LaunchedEffect(Unit) {
        kotlinx.coroutines.flow.combine(midiVm.state, knobsVm.settings) { m, s -> m.controller to s }
            .distinctUntilChanged()
            .collect { (c, s) ->
                knobsVm.setController(c?.name, c?.profile)
                midiVm.pads = com.pocketstudio.app.midi.PadMap(c?.profile, c?.name?.let { s.pads[it] })
            }
    }
    // Scale lock reaches the MIDI keyboard too.
    LaunchedEffect(Unit) {
        rhythmVm.project.collect { midiVm.harmony = it.harmony }
    }
    // Clock out: the connected MIDI device follows our transport and tempo.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.flow.combine(rhythmVm.transport, rhythmVm.project) { t, p -> t.playing to p.tempoBpm }
            .collect { (playing, bpm) -> midiVm.transport(playing, bpm) }
    }
    val pickMidiFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importMidi(uri)
    }
    shell.pickMidiFile = pickMidiFile
    val pickNotesAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.transcribeFile(uri)
    }
    shell.pickNotesAudio = pickNotesAudio
    val notesMicPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) rhythmVm.recordNotes() else permissionHelp = MIC_REFUSED
    }
    shell.notesMicPermission = notesMicPermission
}

@Composable
@NonRestartableComposable
internal fun ControllerPage(shell: Shell) {
    val context = shell.context
    val midiVm = shell.midiVm
    val rhythmVm = shell.rhythmVm
    val knobsVm = shell.knobsVm
    val tab by shell.tabState
    val showLive = shell.showLive
    val liveTab by shell.liveTabState
    val showPadLive by shell.showPadLiveState
    val toolPage by shell.toolPageState
    val showLivePads by shell.showLivePadsState
    // --- as it was in AppRoot()
    // The controller follows the screen shown (the Live page's panel too): knobs, pads, faders, encoder.
    val controllerScreen = com.pocketstudio.app.midi.KnobScreen.of(tab.name, showLive, liveTab, showLivePads || showPadLive)
    com.pocketstudio.app.midi.KnobScreenFollower(knobsVm, controllerScreen)
    LaunchedEffect(controllerScreen) { midiVm.padsToDrums = !controllerScreen.isLive }
    // Lot D: a physical keyboard's shortcuts on every screen (space = ▶/■, Ctrl+Z, Ctrl+Maj+Z), as the top bar's buttons.
    KeysOfTheComputer(rhythmVm, context)
    // n° 9: an Acid 303 cell recording on the Live: the keyboard plays the 303 into it.
    LaunchedEffect(Unit) {
        rhythmVm.cellRecording.collect { midiVm.keysToAcid = it?.key == com.pocketstudio.model.SongPart.ACID }
    }
    // Revue neuve (MOYEN 5): its own restartable scope, so a MIDI message recomposes the overlays, not the app.
    ControllerOverlays(midiVm, knobsVm, rhythmVm, controllerScreen, onMidiPage = tab == AppTab.Outils && toolPage == ToolPage.Midi)
}

@Composable
@NonRestartableComposable
internal fun PadLearningEnds(shell: Shell) {
    val midiVm = shell.midiVm
    val tab by shell.tabState
    val showProjects by shell.showProjectsState
    val showLive = shell.showLive
    val showPadLive by shell.showPadLiveState
    val toolPage by shell.toolPageState
    // --- as it was in AppRoot()
    EndPadLearning(tab == AppTab.Outils && toolPage == ToolPage.Midi && !showPadLive && !showLive && !showProjects, midiVm)
}

/**
 * A knob, a fader or a button of the controller [device] moved: learnt now, or used by the song's MIDI learn, else by the
 * automatic knobs. C18-notes-20: the last « Apprendre » wins, so a control learnt here leaves the song's MIDI learn; the
 * wheel and the pedal still play the notes, and do what they were learnt for too.
 */
internal fun controllerMoved(rhythmVm: RhythmViewModel, knobsVm: KnobsViewModel, c: MidiCommand.Control, device: String?) {
    fun knobs() = knobsVm.control(c.controller, c.value, device, c.channel)
    fun inSong() = rhythmVm.project.value.midiMap.any { it.controller == c.controller }
    if (knobsVm.learningControl.value != null || knobsVm.hint.value?.learning != null) {
        if (knobs() && inSong()) rhythmVm.removeMapping(c.controller)
        return
    }
    val taken = rhythmVm.midiControl(c.channel, c.controller, c.value)
    val playsNotes = c.controller == MidiViewModel.CC_MOD_WHEEL || c.controller == MidiViewModel.CC_SUSTAIN
    if (!taken || playsNotes && !inSong() && knobsVm.settings.value.hasLearnt(device ?: KnobsViewModel.UNKNOWN, c.controller)) knobs()
}

/** Whether « Apprendre » gave control [cc] of [device] to a knob, a fader or a button. */
private fun KnobSettings.hasLearnt(device: String, cc: Int): Boolean =
    devices[device]?.containsValue(cc) == true || faders[device]?.containsValue(cc) == true || buttons[device]?.containsValue(cc) == true

/**
 * T18-18: Ctrl+Z and Ctrl+Maj+Z are the bars' ↶ and ↷, the cut screen's while the last thing done was a cut there (they
 * undid the song under it). Its own restartable scope: the history read here does not recompose the app.
 */
@Composable
private fun KeysOfTheComputer(vm: com.pocketstudio.app.rhythm.RhythmViewModel, context: android.content.Context) {
    val history = barHistory(vm, context)
    KeyShortcuts.Handler(play = vm.padLive::space, undo = history.undo, redo = history.redo)
}
