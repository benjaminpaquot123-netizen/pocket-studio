package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pocketstudio.app.settings.SettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// « Que veux-tu faire ? »: the missions and the ways out of it. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun HomeMissions(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    var helpLabels by shell.helpLabelsState
    var firstSongNext by shell.firstSongNextState
    val launch = shell.launch
    val projectsVm = shell.projectsVm
    val openScope = shell.openScope
    val trail = shell.trail
    val openProject = shell.openProject
    val firstLaunchSeen = shell.firstLaunchSeen
    var padLiveFromWelcome by shell.padLiveFromWelcomeState
    var padLiveChallenge by shell.padLiveChallengeState
    var welcomeRefused by shell.welcomeRefusedState
    var showPadLive by shell.showPadLiveState
    var toolPage by shell.toolPageState
    var padLiveWelcome by shell.padLiveWelcomeState
    // --- as it was in AppRoot()
    val learn = com.pocketstudio.app.learn.LocalLearn.current
    shell.learn = learn
    // G5: « Mon premier morceau » (the old Missions): its first cards, in the Guide. Audit final: on a new song,
    // from the assistant (the open one stays as it is); the song made opens with the Guide on its first cards.
    val startMissionsNow: () -> Unit = {
        helpLabels = false
        toolPage = null
        firstSongNext = true
        rhythmVm.stop()
        libraryVm.openWizard()
    }
    shell.startMissionsNow = startMissionsNow
    // Owner (2026-10-29): « Simple ou Pro ? » before any new project started from here (the welcome
    // and « Nouveau projet » ask on their own pages). The way to start waits under its key.
    val modeAskState = rememberSaveable(key = "mode_ask") { mutableStateOf<String?>(null) }
    var modeAsk by modeAskState
    shell.modeAskState = modeAskState
    // The Remix of « Que veux-tu faire ? » is open; the way a song goes once « Simple ou Pro ? » is answered (« Build:<set> »).
    val remixHomeState = rememberSaveable(key = "remix_home") { mutableStateOf(false) }
    var remixHome by remixHomeState
    shell.remixHomeState = remixHomeState
    val remixWayState = rememberSaveable(key = "remix_way") { mutableStateOf<String?>(null) }
    var remixWay by remixWayState
    shell.remixWayState = remixWayState
    val startMissions: () -> Unit = { modeAsk = START_MISSIONS }
    shell.startMissions = startMissions
    // Pad Live (n° 25): the « Live » project created the first time, then resumed (in Mes projets too). The home screen (or
    // the first launch's welcome) stays until that project is there: refused, nothing has moved (C18-parcours-01).
    val openPadLiveHome: () -> Unit = {
        openScope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
            projectsVm.padLiveSong(rhythmVm, asked = { launch.open || !SettingsStore.state.value.guideSeen },
                refused = { padLiveChallenge = false; welcomeRefused++ }) { id ->
                trail.clear()
                launch.choose(comeBack = true)
                launch.settledOnPadLive(id)
                firstLaunchSeen()
                padLiveWelcome = true
                showPadLive = true
                if (id != rhythmVm.projectId) openProject(id)
            }
        }
    }
    shell.openPadLiveHome = openPadLiveHome
    // Lot B3: Pad Live chosen at the first launch: its « Live » project made and opened, as the home's card does.
    LaunchedEffect(padLiveFromWelcome) { if (padLiveFromWelcome) { padLiveFromWelcome = false; openPadLiveHome() } }
    com.pocketstudio.app.onboarding.LaunchWatch(launch, rhythmVm)
}
