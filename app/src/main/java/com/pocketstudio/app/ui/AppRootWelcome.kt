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
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.Project
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The first launch. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun Welcome(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    var firstSongNext by shell.firstSongNextState
    val projectsVm = shell.projectsVm
    val openProject = shell.openProject
    var tutoChooserOpen by shell.tutoChooserOpenState
    val settings by shell.settingsState
    // --- as it was in AppRoot()
    // The first launch: three big choices (guided song, demo, empty project), not pages of text.
    val firstLaunchSeen = { SettingsStore.update(context) { it.copy(guideSeen = true) } }
    shell.firstLaunchSeen = firstLaunchSeen
    // Phase 36: a first launch starts in the Mode simple (the welcome says so, one touch changes it).
    LaunchedEffect(Unit) { if (!SettingsStore.state.value.guideSeen && !SettingsStore.state.value.simpleMode) SettingsStore.update(context) { it.copy(simpleMode = true) } }
    // Lot B3: « Pad Live » chosen at the first launch: opened as the home's card opens it (below).
    val padLiveFromWelcomeState = rememberSaveable(key = "pad_live_from_welcome") { mutableStateOf(false) }
    var padLiveFromWelcome by padLiveFromWelcomeState
    shell.padLiveFromWelcomeState = padLiveFromWelcomeState
    // Audit ultra round 2, n° 21: « Enregistrer ma voix ou ma guitare » chosen at the first launch (opened below).
    val voiceFromWelcomeState = rememberSaveable(key = "voice_from_welcome") { mutableStateOf(false) }
    var voiceFromWelcome by voiceFromWelcomeState
    shell.voiceFromWelcomeState = voiceFromWelcomeState
    // Audit ultra round 2, zone 1, n° 3: « Défis » (the stars) touched: Pad Live opens on its challenges.
    val padLiveChallengeState = rememberSaveable(key = "pad_live_challenge") { mutableStateOf(false) }
    var padLiveChallenge by padLiveChallengeState
    shell.padLiveChallengeState = padLiveChallengeState
    // C18-tuto-10: how many first songs could not be made (the welcome's cards answer again).
    val welcomeRefusedState = remember { mutableIntStateOf(0) }
    var welcomeRefused by welcomeRefusedState
    shell.welcomeRefusedState = welcomeRefusedState
    val firstSong: (Project, () -> Unit) -> Unit = { song, made ->
        projectsVm.create(song, failed = { projectsVm.sayOnScreen(it); welcomeRefused++ }) { id -> firstLaunchSeen(); made(); openProject(id) }
    }
    // Drawn last, over the studio and outside the mode's key (« Simple ou Pro ? » changes the mode; see the end of the screen).
    val firstLaunch: @Composable () -> Unit = { com.pocketstudio.app.onboarding.FirstLaunch(
        // Benjamin's video (2026-11-21): in the app's window, already there under the opening's logo, which then
        // simply fades off it (as a window of its own after the logo, the studio flashed in between).
        show = !settings.guideSeen,
        inline = true,
        simple = settings.simpleMode,
        actions = com.pocketstudio.app.onboarding.WelcomeActions(
            chooseMode = { v -> com.pocketstudio.app.settings.ProjectModes.choose(context, v) },
            // The guided song is « Mon premier morceau »: its song starts on the Guide's first cards (G5).
            guided = { firstLaunchSeen(); firstSongNext = true; rhythmVm.stop(); libraryVm.openWizard() },
            learn = { firstLaunchSeen(); tutoChooserOpen = true },
            demo = { firstSong(com.pocketstudio.model.Demos.ALL.first().third()) {} },
            empty = { firstSong(Project(name = "")) {} },
            // Remix testers: « Extraire la voix d'une chanson » opens the Remix on a project of its own (as « Que veux-tu faire ? » does).
            // Asked through the separation's own request (declared before the Remix's page): handled once the project is open.
            remix = { firstSong(Project(name = "Remix")) { com.pocketstudio.app.remix.SeparationJob.requestOpen() } },
            later = firstLaunchSeen,
            padLive = { padLiveFromWelcome = true },
            voice = { firstLaunchSeen(); voiceFromWelcome = true },
            challenges = { padLiveChallenge = true; padLiveFromWelcome = true },
        ),
        refused = welcomeRefused,
        playDemo = { if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay() },
    ) }
    shell.firstLaunch = firstLaunch
}
