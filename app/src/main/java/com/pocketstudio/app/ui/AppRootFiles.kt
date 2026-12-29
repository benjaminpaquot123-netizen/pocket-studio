package com.pocketstudio.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pocketstudio.app.rhythm.redoBarsOfTake
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// The files taken from the phone. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun FilesPicked(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    var permissionHelp by shell.permissionHelpState
    val askNotifications = shell.askNotifications
    // --- as it was in AppRoot()
    val pickPadSound = rememberPadSoundPicker(rhythmVm)
    shell.pickPadSound = pickPadSound
    val pickKeyboardSound = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importTrackSound(uri)
    }
    shell.pickKeyboardSound = pickKeyboardSound
    val liveImportPadState = rememberSaveable { mutableIntStateOf(0) }
    var liveImportPad by liveImportPadState
    shell.liveImportPadState = liveImportPadState
    val audioPageState = rememberSaveable { mutableIntStateOf(0) }
    var audioPage by audioPageState
    shell.audioPageState = audioPageState
    // Lot C02, CMA-86: the audio track touched (« Mon morceau », the timeline), brought into sight on its page.
    val audioShownState = rememberSaveable { mutableStateOf<Int?>(null) }
    var audioShown by audioShownState
    shell.audioShownState = audioShownState
    val analyserOnState = rememberSaveable { mutableStateOf(false) }
    var analyserOn by analyserOnState
    shell.analyserOnState = analyserOnState
    val audioRecordTrackState = rememberSaveable { mutableIntStateOf(0) }
    var audioRecordTrack by audioRecordTrackState
    shell.audioRecordTrackState = audioRecordTrackState
    // Audit final (03 M5, 15): « Refaire mes. X-Y » asked for the microphone first ("track,from,to"), then redone.
    val audioPunchState = rememberSaveable { mutableStateOf<String?>(null) }
    var audioPunch by audioPunchState
    shell.audioPunchState = audioPunchState
    val audioImportTrackState = rememberSaveable { mutableIntStateOf(0) }
    var audioImportTrack by audioImportTrackState
    shell.audioImportTrackState = audioImportTrackState
    val audioMicPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val punch = audioPunch?.split(',')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 3 }
        audioPunch = null
        when {
            !granted -> { permissionHelp = MIC_REFUSED; rhythmVm.micTakeRefused() }
            punch != null -> rhythmVm.redoBarsOfTake(punch[0], punch[1], punch[2])
            else -> rhythmVm.recordAudio(audioRecordTrack)
        }
    }
    shell.audioMicPermission = audioMicPermission
    val pickTrackAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importAudio(audioImportTrack, uri)
    }
    shell.pickTrackAudio = pickTrackAudio
    val pickLiveAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importLive(liveImportPad, uri)
    }
    shell.pickLiveAudio = pickLiveAudio
    val pickSong = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            remixVm.separate(uri)
            askNotifications()
        }
    }
    shell.pickSong = pickSong
    val pickZip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importZip(uri)
    }
    shell.pickZip = pickZip
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) rhythmVm.importFolder(uri)
    }
    shell.pickFolder = pickFolder
}
