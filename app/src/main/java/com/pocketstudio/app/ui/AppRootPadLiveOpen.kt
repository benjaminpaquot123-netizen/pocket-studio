package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The live pads and Pad Live: what is open, how they close. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun PadLiveState(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val trail = shell.trail
    var resumedFromProjects by shell.resumedFromProjectsState
    val libraryCutAsk by shell.libraryCutAskState
    var voiceFromWelcome by shell.voiceFromWelcomeState
    var showPadLive by shell.showPadLiveState
    val openRemix = shell.openRemix
    val openVoice = shell.openVoice
    // --- as it was in AppRoot()
    // The live pads on the whole screen (from Morceau or the Live page), above everything. Leaving
    // them from Morceau, nothing set in their effects stays on unseen, and a take started there
    // ends with them (written, as leaving the Live page does); above the Live page, its effects
    // and its take stay as that page shows them.
    val showLivePadsState = rememberSaveable { mutableStateOf(false) }
    var showLivePads by showLivePadsState
    shell.showLivePadsState = showLivePadsState
    val padLiveWelcomeState = rememberSaveable(key = "pad_live_welcome") { mutableStateOf(false) }
    var padLiveWelcome by padLiveWelcomeState
    shell.padLiveWelcomeState = padLiveWelcomeState
    // Tour 6, seat A b (P5): another project opened (« Mes projets », the rebuild of the app): the « Live » project goes on in Pad
    // Live, where it is played, as « Continuer » does; any other project on its own screens.
    var padLiveFor by rememberSaveable(key = "pad_live_for") { mutableStateOf(rhythmVm.projectId) }
    if (resumedFromProjects) {
        resumedFromProjects = false
        if (rhythmVm.project.value.padLive.home) showPadLive = true
    }
    remember(rhythmVm.projectId) {
        if (padLiveFor != rhythmVm.projectId) {
            padLiveFor = rhythmVm.projectId
            showPadLive = rhythmVm.project.value.padLive.home
        }
    }
    // Audit ultra round 1, n° 3: the library's « Découper « Boys » »: the Remix of this project, over Pad Live too.
    LaunchedEffect(libraryCutAsk) {
        if (libraryCutAsk == null) return@LaunchedEffect
        if (showPadLive) leavePadLive(rhythmVm)
        showPadLive = false
        showLivePads = false
        openRemix()
    }
    // Audit ultra round 2, n° 21: « Enregistrer ma voix ou ma guitare » chosen at the first launch: the microphone's page.
    LaunchedEffect(voiceFromWelcome) {
        if (!voiceFromWelcome) return@LaunchedEffect
        voiceFromWelcome = false
        openVoice(); trail.clear()
    }
}

@Composable
@NonRestartableComposable
internal fun LivePadsClosing(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val showLive = shell.showLive
    var showTimeline by shell.showTimelineState
    var showLivePads by shell.showLivePadsState
    // --- as it was in AppRoot()
    val closeLivePads = {
        if (!showLive) rhythmVm.leaveLiveEndingTake()
        showLivePads = false
    }
    shell.closeLivePads = closeLivePads
    // The « Ligne du temps » (opened from Morceau) takes the whole screen too.
    androidx.activity.compose.BackHandler(enabled = showTimeline && !showLive) { showTimeline = false }
    // Raised by the timeline's « Ouvrir dans Notes »: the Synthé tab shows its piano roll.
    val notesRequestState = rememberSaveable { mutableIntStateOf(0) }
    var notesRequest by notesRequestState
    shell.notesRequestState = notesRequestState
}
