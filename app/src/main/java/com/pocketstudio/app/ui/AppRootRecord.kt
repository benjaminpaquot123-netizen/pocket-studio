package com.pocketstudio.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.only
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.trackForMicTake
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// ● : its choices, its permissions, the microphone's take. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun RecordPermissions(shell: Shell) {
    val context = shell.context
    val latencyVm = shell.latencyVm
    val rhythmVm = shell.rhythmVm
    // --- as it was in AppRoot()
    // A permission refused (twice, Android stops asking): say why nothing happens and where to allow it.
    val permissionHelpState = rememberSaveable { mutableStateOf<String?>(null) }
    var permissionHelp by permissionHelpState
    shell.permissionHelpState = permissionHelpState
    // Audit ultra round 1 (n° 30): the top bar's ● where nothing is played asks what to record (keys, pads, the microphone).
    val recordChoiceState = rememberSaveable { mutableStateOf(false) }
    var recordChoice by recordChoiceState
    shell.recordChoiceState = recordChoiceState
    permissionHelp?.let { text ->
        ScaledAlertDialog(
            onDismissRequest = { permissionHelp = null },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = {
                    permissionHelp = null
                    runCatching {
                        context.startActivity(
                            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }, modifier = Modifier.testTag("permission_settings")) { Text(tr("Ouvrir les réglages")) }
            },
            dismissButton = { TextButton(onClick = { permissionHelp = null }) { Text(tr("Plus tard")) } },
        )
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) latencyVm.measure() else permissionHelp = MIC_REFUSED
    }
    shell.micPermission = micPermission
    val recordPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) rhythmVm.startRecording() else permissionHelp = MIC_REFUSED
    }
    shell.recordPermission = recordPermission
    // Lot 4a: « Enregistrer » on a live pad (the pad waits here while the permission is asked).
    val recordLivePad = rememberLivePadMic(rhythmVm) { permissionHelp = MIC_REFUSED }
    shell.recordLivePad = recordLivePad
    // The "REC" live activity is a notification: without the permission (Android 13+), the phone
    // hides it. Asked once per launch, once the first recording is over (audit ultra round 3, n° 26,
    // seat C c: asked as the first take began, the system's window came over it and the take was lost).
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var notificationsAsked by rememberSaveable { mutableStateOf(false) }
    var recordedOnce by rememberSaveable { mutableStateOf(false) }
    val anyRecording by rhythmVm.recording.collectAsStateWithLifecycle()
    // Revue neuve (MOYEN 7): whether a take runs, not its level every 50 ms.
    val anyTake by remember(rhythmVm) { rhythmVm.audioRecording.map { it != null }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.audioRecording.value != null)
    LaunchedEffect(anyRecording || anyTake) {
        if (anyRecording || anyTake) {
            recordedOnce = true
            return@LaunchedEffect
        }
        if (!recordedOnce || notificationsAsked || android.os.Build.VERSION.SDK_INT < 33) return@LaunchedEffect
        notificationsAsked = true
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Audit final (02 M4): a Remix runs in the background (« tu peux éteindre l'écran »): its progress
    // and its end are notifications, asked for once per launch when a separation or the model's
    // download starts (a user who only remixes never records).
    val askNotifications: () -> Unit = {
        if (!notificationsAsked && android.os.Build.VERSION.SDK_INT >= 33) {
            notificationsAsked = true
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    shell.askNotifications = askNotifications
}

@Composable
@NonRestartableComposable
internal fun VoiceOpening(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val tab by shell.tabState
    val trail = shell.trail
    var audioPage by shell.audioPageState
    var audioRecordTrack by shell.audioRecordTrackState
    var audioPunch by shell.audioPunchState
    val audioMicPermission = shell.audioMicPermission
    val go = shell.go
    val here = shell.here
    // --- as it was in AppRoot()
    // Audit final (03 G4): « Ma voix », the audio tracks' page. T17-66: only looking makes no track; its
    // « Enregistrer » makes the first one (startMicTake).
    val openVoice: () -> Unit = {
        trail.leave(here(), AppTab.Audio)
        audioPage = 0
        go(AppTab.Audio)
    }
    shell.openVoice = openVoice
    // A take of the microphone on its track (made when there is none), the permission asked first.
    val startMicTake: () -> Unit = {
        rhythmVm.trackForMicTake()?.let { id ->
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                rhythmVm.recordAudio(id)
            } else {
                audioRecordTrack = id
                audioPunch = null
                audioMicPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
    shell.startMicTake = startMicTake
    // Lot 2: the Mode simple's Clavier records « ma mélodie » into the song's melody track (the
    // first track, « Synthé », was shown before), once per visit: a track chosen there stays.
    // Once per project (kept through a rotation): a track chosen there afterwards stays.
    val melodyShownForState = rememberSaveable { mutableStateOf<String?>(null) }
    var melodyShownFor by melodyShownForState
    shell.melodyShownForState = melodyShownForState
    LaunchedEffect(simple, tab) {
        if (simple && tab == AppTab.Synthe && melodyShownFor != rhythmVm.projectId) {
            melodyShownFor = rhythmVm.projectId
            rhythmVm.melodyTrackId()?.let(rhythmVm::selectTrack)
        }
    }
}

@Composable
@NonRestartableComposable
internal fun RecordChoiceAsked(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val tab by shell.tabState
    val trail = shell.trail
    var recordChoice by shell.recordChoiceState
    val go = shell.go
    val here = shell.here
    val openVoice = shell.openVoice
    val startMicTake = shell.startMicTake
    // --- as it was in AppRoot()
    if (recordChoice) {
        com.pocketstudio.app.record.RecordChoiceDialog(
            keys = { trail.leave(here(), AppTab.Synthe); go(AppTab.Synthe); com.pocketstudio.app.synth.KeysInView.ask(); if (simple) rhythmVm.recordMelodyTake() else rhythmVm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS) },
            pads = { trail.leave(here(), AppTab.Rythme); go(AppTab.Rythme); com.pocketstudio.app.rhythm.PadsInView.ask(); rhythmVm.recordTake(com.pocketstudio.app.record.TakeSource.PADS) },
            mic = { openVoice(); startMicTake() },
            dismiss = { recordChoice = false },
            vm = rhythmVm,
            first = if (tab in RECORD_BAR_TABS) takeSourceOf(tab) else null,
            acid = if (tab == AppTab.Acide) ({ rhythmVm.recordTake(com.pocketstudio.app.record.TakeSource.ACID) }) else null,
            import = { trail.leave(here(), AppTab.Synthe); go(AppTab.Synthe); com.pocketstudio.app.synth.NotesImportInView.ask() },
        )
    }
}
