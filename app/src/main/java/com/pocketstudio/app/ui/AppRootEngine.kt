package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.forgetWaitingPlay
import com.pocketstudio.app.settings.GuideDialog
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The sound engine and the settings that follow it. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ShellSettings(shell: Shell) {
    val context = shell.context
    val mainVm = shell.mainVm
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val sharePrefs = shell.sharePrefs
    // --- as it was in AppRoot()
    // After « Mes projets » on purpose: shared from there, the progress and « C'est prêt » open over them (T17-16).
    com.pocketstudio.app.export.ShareSongProgress(rhythmVm, wav = sharePrefs.format == com.pocketstudio.app.rhythm.ExportFormat.Wav, simple = simple)
    val settingsState = SettingsStore.state.collectAsStateWithLifecycle()
    val settings by settingsState
    shell.settingsState = settingsState
    val showGuideState = rememberSaveable { mutableStateOf(false) }
    var showGuide by showGuideState
    shell.showGuideState = showGuideState
    // A crash of the last session only shows a banner under the bar: it holds nothing back.
    val pendingCrashState = mainVm.crash.collectAsStateWithLifecycle()
    val pendingCrash by pendingCrashState
    shell.pendingCrashState = pendingCrashState
    if (showGuide) {
        GuideDialog(onClose = {
            showGuide = false
            SettingsStore.update(context) { it.copy(guideSeen = true) }
        }, pages = com.pocketstudio.app.settings.guidePages(settings.simpleMode))
    }
}

@Composable
@NonRestartableComposable
internal fun ScreenKeptOn(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val settings by shell.settingsState
    // --- as it was in AppRoot()
    // Réglages › Écran toujours allumé: only while the music plays.
    // Revue neuve (MOYEN 7): only whether it plays is read here (not each change of the transport).
    val screenPlaying by remember(rhythmVm) { rhythmVm.transport.map { it.playing }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.transport.value.playing)
    val screenPads by rhythmVm.padsAlone.collectAsStateWithLifecycle()
    val musicPlays = screenPlaying || screenPads  // live pads play without ▶ too
    LaunchedEffect(musicPlays, settings.keepScreenOn) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        val flag = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (musicPlays && settings.keepScreenOn) window.addFlags(flag) else window.clearFlags(flag)
    }
    // Engine-side settings follow the Réglages screen at once.
    LaunchedEffect(settings.metronomeLevel) {
        if (NativeEngine.isAvailable) NativeEngine.setMetronomeLevel(settings.metronomeLevel)
    }
    LaunchedEffect(settings.bufferBursts) {
        // The native stream's own setting (a test's command sink has no stream).
        if (NativeEngine.isNative) NativeEngine.setBufferBursts(settings.bufferBursts)
    }
}

@Composable
@NonRestartableComposable
internal fun EngineStartStop(shell: Shell) {
    val context = shell.context
    val studioVm = shell.studioVm
    val latencyVm = shell.latencyVm
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    val libraryVm = shell.libraryVm
    // --- as it was in AppRoot()
    // The native audio stream (its start, stop and health): a test's command sink has none.
    val engineAvailable = NativeEngine.isNative
    shell.engineAvailable = engineAvailable
    val streamState = Metrics.streamInfo.collectAsStateWithLifecycle()
    val stream by streamState
    shell.streamState = streamState
    val roundTripState = Metrics.roundTripMs.collectAsStateWithLifecycle()
    val roundTrip by roundTripState
    shell.roundTripState = roundTripState

    // The audio stream lives while the app is visible, and in the background while it plays.
    // REV-1 (end): the driver's open runs off the main thread, the screen never freezes while it starts.
    val soundScope = rememberCoroutineScope()
    val soundOpener = remember(engineAvailable) { SoundOpener(start = { engineAvailable && NativeEngine.start() }, stop = { NativeEngine.stop() }) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        rhythmVm.visible = true
        soundOpener.open(soundScope) { started ->
            AppLog.add(if (started) "Premier plan : son ouvert" else "Premier plan : son NON ouvert (moteur ${if (engineAvailable) "présent" else "absent"})")
            if (started) {
                studioVm.pushAll()
                rhythmVm.engineStarted()
                NativeEngine.setMetronomeLevel(SettingsStore.state.value.metronomeLevel)
                NativeEngine.setBufferBursts(SettingsStore.state.value.bufferBursts)
            }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        rhythmVm.flush()
        // Turning the phone also stops the activity: the take, the held notes and the sound go on.
        if (context.findActivity()?.isChangingConfigurations == true) return@LifecycleEventEffect
        rhythmVm.forgetWaitingPlay()
        latencyVm.cancel()
        // A sound being tried (the line looping with the beat) stops when the app is left.
        libraryVm.stopPreview()
        remixVm.pause()
        rhythmVm.visible = false
        rhythmVm.synthAllOff()
        rhythmVm.stopRecording()  // never keep the microphone open in the background
        // While the transport plays, PlaybackService keeps the music going in the background.
        val keep = rhythmVm.keepsRunningInBackground
        AppLog.add(if (keep) "Arrière-plan : la lecture continue" else "Arrière-plan : son fermé")
        if (engineAvailable && !keep) soundOpener.close()
    }
}

@Composable
@NonRestartableComposable
internal fun EngineWatch(shell: Shell) {
    val context = shell.context
    val launch = shell.launch
    val engineAvailable = shell.engineAvailable
    // --- as it was in AppRoot()
    val lifecycleOwner = LocalLifecycleOwner.current
    shell.lifecycleOwner = lifecycleOwner
    val foldStore = com.pocketstudio.ui.LocalFoldStore.current
    shell.foldStore = foldStore
    LaunchedEffect(engineAvailable) {
        if (!engineAvailable) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val liveCopy = com.pocketstudio.app.report.LiveCopyClock()
            while (true) {
                val info = NativeEngine.streamInfo()
                Metrics.updateStream(info)
                // The bug report's health journal (4 readings a second, atomics only).
                val now = android.os.SystemClock.elapsedRealtime()
                com.pocketstudio.app.report.HealthMonitor.feed(info, now, System.currentTimeMillis())
                // A copy of the journal on disk every 10 s while it or the sound moves: a native crash
                // leaves no time to write one. Built and written off the main thread (a few hundred KB).
                if (liveCopy.due(now)) {
                    launch(kotlinx.coroutines.Dispatchers.IO) { com.pocketstudio.app.report.JournalFiles.saveLive(context.filesDir) }
                }
                delay(100)
            }
        }
    }
}
