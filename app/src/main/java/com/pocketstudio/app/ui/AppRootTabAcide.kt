package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.model.automatedAcidKnobs
import com.pocketstudio.model.i18n.tr

// The tab Acid. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun AcideTab(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var acidFocus by shell.acidFocusState
    var fxChannel by shell.fxChannelState
    val lifecycleOwner = shell.lifecycleOwner
    // --- as it was in AppRoot()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    val liveState = rhythmVm.live.collectAsStateWithLifecycle()
    val selected by rhythmVm.selectedAcidStep.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
    }
    val favorites by rhythmVm.favorites.collectAsStateWithLifecycle()
    val automationRecording by rhythmVm.automationRecord.collectAsStateWithLifecycle()
WithPartHeader(rhythmVm, simple) { partModifier ->
    WithLive(liveState) { live ->
                                AcidScreen(
        modifier = partModifier,
        stepsPerBar = project.stepsPerBar,
        simple = simple,
        record = {
            com.pocketstudio.app.record.RecordBar(
                com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer les mouvements de réglage"), com.pocketstudio.app.record.TakeSource.ACID),
                com.pocketstudio.app.record.recordBarActions(rhythmVm, com.pocketstudio.app.record.TakeSource.ACID),
            )
        },
        effects = project.mixer.channels.getOrNull(1)?.let { c ->
            com.pocketstudio.app.mixer.EffectsUi(1, c, effectsActions(rhythmVm)) { fxChannel = 1 }
        },
        acid = project.acid,
        playing = transport.playing,
        currentStep = heardStep(rhythmVm, live, com.pocketstudio.model.LiveSlots.ACID),
        selected = com.pocketstudio.app.rhythm.stepOnLine(selected, project.acid),
        actions = AcidActions(
            togglePlay = rhythmVm::togglePlay,
            generate = rhythmVm::generateAcid,
            selectStep = rhythmVm::selectAcidStep,
            editStep = rhythmVm::editAcidStep,
            toggleLock = rhythmVm::toggleAcidLock,
            setSound = rhythmVm::setAcidSound,
            shiftRoot = rhythmVm::shiftAcidRoot,
            setDensity = rhythmVm::setAcidDensity,
            setBars = rhythmVm::setAcidBars,
            copyPage = rhythmVm::copyAcidPage,
            toggleRecord = rhythmVm::toggleAutomationRecord,
            holdSound = rhythmVm::holdAcidKnob,
        ),
        recording = automationRecording,
        automated = project.automatedAcidKnobs,
        focusKnob = acidFocus,
        onFocused = { acidFocus = null },
        browser = acidSoundBrowser(rhythmVm, project, favorites),
    )
    }
    }
}
