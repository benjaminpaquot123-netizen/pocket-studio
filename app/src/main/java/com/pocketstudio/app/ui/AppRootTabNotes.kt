package com.pocketstudio.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.soundChosenOn
import com.pocketstudio.app.synth.NotesUi
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.app.synth.SynthActions
import com.pocketstudio.app.synth.SynthScreen
import com.pocketstudio.app.synth.TranscribeUi
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.viewOfTrack
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The tab of the notes and the keys. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun NotesTab(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val simple = shell.simple
    val helpLabels by shell.helpLabelsState
    val guideOpen by shell.guideOpenState
    var songChordsOpen by shell.songChordsOpenState
    val trail = shell.trail
    var showLibrary by shell.showLibraryState
    var libraryTrack by shell.libraryTrackState
    var fxChannel by shell.fxChannelState
    val lifecycleOwner = shell.lifecycleOwner
    val pickMidiFile = shell.pickMidiFile
    val pickNotesAudio = shell.pickNotesAudio
    val notesMicPermission = shell.notesMicPermission
    val pickKeyboardSound = shell.pickKeyboardSound
    val showTimeline by shell.showTimelineState
    val notesRequest by shell.notesRequestState
    val guideSpot by shell.guideSpotState
    // --- as it was in AppRoot()
    DisposableEffect(Unit) { onDispose { rhythmVm.synthAllOff() } }
    val fullProject by rhythmVm.project.collectAsStateWithLifecycle()
    val selectedTrack by rhythmVm.selectedTrack.collectAsStateWithLifecycle()
    // The selected instrument track's sound and notes, where the synth screen looks.
    val project = remember(fullProject, selectedTrack) { fullProject.viewOfTrack(selectedTrack) }
    val shownTrack = if (fullProject.tracks.any { it.id == selectedTrack }) selectedTrack else 0
    // Tour 9 (D06): the shown track has dotted notes to touch.
    val rollToTouch = com.pocketstudio.app.tuto.TutoHints.notes?.takeIf { it.first == shownTrack }?.second?.isNotEmpty() == true
    val playUi by rhythmVm.play.collectAsStateWithLifecycle()
    val octave by rhythmVm.keyboardOctave.collectAsStateWithLifecycle()
    val liveState = rhythmVm.live.collectAsStateWithLifecycle()
    val library by rhythmVm.library.collectAsStateWithLifecycle()
    val trackSoundMessage by rhythmVm.trackSoundBusy.collectAsStateWithLifecycle()
    val bankId by rhythmVm.bankId.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
    }
    val favorites by rhythmVm.favorites.collectAsStateWithLifecycle()
    val transcription by rhythmVm.transcription.collectAsStateWithLifecycle()
    val trackFx = com.pocketstudio.model.InstrumentTrack.mixerChannel(shownTrack)
    val noteClipboard by rhythmVm.noteClipboard.collectAsStateWithLifecycle()
    val freezing by rhythmVm.freezing.collectAsStateWithLifecycle()
    val frozenTracks = remember(fullProject) { com.pocketstudio.model.Freeze.frozenIds(fullProject) }
    // Tour 9 (D06; seats t9-29, t9-62, 360 dp at 200 % in Simple): the roll kept 66 dp under « encore N notes », its dotted
    // notes out of sight. While its notes are to touch at a large font, the part's line gives the roll its room.
    val rollFirst = rollToTouch && com.pocketstudio.app.synth.NotesView.shown && androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
WithPartHeader(rhythmVm, simple, shown = !rollFirst) { partModifier ->
                                SynthScreen(
        modifier = partModifier,
        backOn = !trail.notesOfBlock && synthBackOn(showTimeline, guideOpen, guideSpot, helpLabels),
        record = { compact ->
            com.pocketstudio.app.record.RecordBar(
                com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer ma mélodie"), com.pocketstudio.app.record.TakeSource.KEYS),
                // Audit final (01 M3, 05 #5): the Mode simple's melody on « Ma mélodie », heard through the song.
                com.pocketstudio.app.record.recordBarActions(rhythmVm, com.pocketstudio.app.record.TakeSource.KEYS, melody = simple),
                compact = compact,
            )
        },
        notesRequest = notesRequest,
        effects = fullProject.mixer.channels.getOrNull(trackFx)?.let { c ->
            com.pocketstudio.app.mixer.EffectsUi(trackFx, c, effectsActions(rhythmVm)) { fxChannel = trackFx }
        },
        patch = project.synth,
        octave = octave,
        actions = SynthActions(
            noteOn = rhythmVm::synthNoteOn,
            noteOff = rhythmVm::synthNoteOff,
            shiftOctave = rhythmVm::shiftKeyboardOctave,
            setParam = rhythmVm::setSynthParam,
            applyPreset = rhythmVm::applySynthPreset,
            chordOn = rhythmVm::synthChordOn,
            chordOff = rhythmVm::synthChordOff,
            automate = { param -> rhythmVm.automateKnob(com.pocketstudio.model.AutoTarget.synth(shownTrack, param)) },
        ),
        notes = NotesUi(
            stepsPerBar = project.stepsPerBar,
            clip = project.synthNotes,
            ghosts = ghostNotes(fullProject, shownTrack),
            playStep = -1,
            // Read where the play line is drawn, not here (audit 16: the tab redrawn at each step).
            playStepOf = { heardStep(rhythmVm, liveState.value, com.pocketstudio.model.LiveSlots.INST + shownTrack) },
            actions = PianoRollActions(
                add = rhythmVm::addNote,
                remove = rhythmVm::removeNote,
                change = rhythmVm::changeNote,
                quantize = rhythmVm::quantizeNotes,
                asPlayed = rhythmVm::notesAsPlayed,
                setSteps = rhythmVm::setNoteClipSteps,
                clear = rhythmVm::clearNotes,
                addChord = rhythmVm::addChord,
                setHarmony = rhythmVm::setHarmony,
                applyProgression = rhythmVm::applyProgression,
                applyBassLine = rhythmVm::applyBassLine,
                applyArpeggio = rhythmVm::applyArpeggio,
                setPerformance = rhythmVm::setPerformance,
                replaceClip = rhythmVm::replaceNoteClip,
                copyNotes = rhythmVm::copyNotes,
            ),
            harmony = project.harmony,
            clipboard = noteClipboard,
            frozen = shownTrack in frozenTracks,
            songChords = { songChordsOpen = true },
            hints = com.pocketstudio.app.tuto.TutoHints.notes?.takeIf { it.first == shownTrack }?.second.orEmpty(),
            trackName = runCatching { com.pocketstudio.model.DefaultNames.shown(fullProject.track(shownTrack).name) }.getOrNull(),
            copyMotif = com.pocketstudio.app.tuto.TutoHints.copy.takeIf { !com.pocketstudio.app.tuto.TutoHints.copyOnGrid && com.pocketstudio.app.tuto.TutoHints.notes?.first == shownTrack },
        ),
        instrument = InstrumentUi(
            library = library,
            current = project.instrument,
            open = rhythmVm::openLibrary,
            download = rhythmVm::downloadLibrary,
            cancel = rhythmVm::cancelLibraryDownload,
            select = { rhythmVm.selectInstrument(it); rhythmVm.soundChosenOn(rhythmVm.selectedTrack.value) },
            bankId = bankId,
            selectBank = rhythmVm::selectBank,
            loadKit = rhythmVm::loadKit,
            synthEngine = project.synthEngine,
            plaits = project.plaits,
            selectEngine = { rhythmVm.selectSynthEngine(it); rhythmVm.soundChosenOn(rhythmVm.selectedTrack.value) },
            setPlaitsModel = rhythmVm::setPlaitsModel,
            setPlaitsParam = rhythmVm::setPlaitsParam,
            sampled = project.sampled,
            chooseSample = { rhythmVm.dismissTrackSoundMessage(); libraryTrack = true; showLibrary = true },
            importSample = { rhythmVm.dismissTrackSoundMessage(); pickKeyboardSound.launch(arrayOf("audio/*")) },
            editSampled = rhythmVm::editSampled,
            automatePlaits = { param -> rhythmVm.automateKnob(com.pocketstudio.model.AutoTarget.plaits(shownTrack, param)) },
            sampledMessage = trackSoundMessage?.let { if (it == RhythmViewModel.BUSY_TRACK_SOUND) tr("Préparation du son…") else it },
            real = realInstrumentsUi(rhythmVm, libraryVm, shownTrack) {},
        ),
        transcribe = TranscribeUi(
            task = transcription,
            pickFile = { rhythmVm.dismissTranscription(); pickNotesAudio.launch(arrayOf("audio/*")) },
            record = {
                rhythmVm.dismissTranscription()
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) rhythmVm.recordNotes()
                else notesMicPermission.launch(Manifest.permission.RECORD_AUDIO)
            },
            stop = rhythmVm::stopNoteRecording,
            pickMidi = { rhythmVm.dismissTranscription(); pickMidiFile.launch(arrayOf("audio/midi", "audio/x-midi", "application/x-midi", "application/octet-stream")) },
        ),
        play = playUi,
        playActions = com.pocketstudio.app.synth.PlayActions(
            setBend = rhythmVm::setBend,
            setMod = rhythmVm::setMod,
            setSustain = rhythmVm::setSustain,
            setArp = rhythmVm::setArp,
        ),
        // Phase 36: the tracks are the Sons space's chips, above (none here).
        tracks = tracksUiOf(shell, fullProject, shownTrack, freezing, bar = false),
        browser = trackSoundBrowser(rhythmVm, project, favorites, track = fullProject.instrumentTracks.firstOrNull { it.id == shownTrack }),
        simple = simple,
    )
    }
}
