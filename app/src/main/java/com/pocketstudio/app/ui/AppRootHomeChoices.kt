package com.pocketstudio.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// « Que veux-tu faire ? »: the page and its choices. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun HomePage(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var tab by shell.tabState
    var tabAsked by shell.tabAskedState
    val shownFor by shell.shownForState
    var guideOpen by shell.guideOpenState
    var showProjects by shell.showProjectsState
    var projectsNewOnly by shell.projectsNewOnlyState
    val launch = shell.launch
    val projectsVm = shell.projectsVm
    val openScope = shell.openScope
    val trail = shell.trail
    val openProject = shell.openProject
    val resumeTutoIn = shell.resumeTutoIn
    val noProject = shell.noProject
    val leaveApp = shell.leaveApp
    val launchShown = shell.launchShown
    var padLiveChallenge by shell.padLiveChallengeState
    var audioPage by shell.audioPageState
    var showPadLive by shell.showPadLiveState
    var toolPage by shell.toolPageState
    var remixHomeAgain by shell.remixHomeAgainState
    var remixHomeLeft by shell.remixHomeLeftState
    val openVoice = shell.openVoice
    var modeAsk by shell.modeAskState
    var remixHome by shell.remixHomeState
    val openPadLiveHome = shell.openPadLiveHome
    // --- as it was in AppRoot()
    // Drawn last, over the studio (see the end of the screen below).
    val launchChooser: @Composable () -> Unit = { com.pocketstudio.app.onboarding.LaunchChooser(rhythmVm, projectsVm, show = launchShown, simple = simple,
        hasProject = !noProject,
        actions = com.pocketstudio.app.onboarding.LaunchActions(
            // No project to continue: Retour leaves the app (« Mes projets » would only lead back here).
            // « Continuer » opens the project as a start does: its song, else its pads (OpeningTab); back from
            // the home screen to the project just left, the tab the user was on (SEA-80, continueTab).
            resume = {
                if (noProject) leaveApp() else {
                    tab = continueTab(tab, shownFor, rhythmVm.projectId, rhythmVm.project.value)
                    // The « Live » project goes on in Pad Live, where it was played (n° 25).
                    if (rhythmVm.project.value.padLive.home) showPadLive = true
                    launch.choose()
                }
            },
            // The project, then this screen, then out of the app (owner, 2026-10-29). Audit ultra round 2 (n° 15, seat B d:
            // « un message tout est sauvegardé en quittant »): said as the app goes, when it is true.
            back = {
                if (!noProject && rhythmVm.session.lastSaveError.value == null && !rhythmVm.session.unsaved.value) {
                    Toast.makeText(context, tr("Ton morceau est sauvegardé."), Toast.LENGTH_SHORT).show()
                }
                leaveApp()
            },
            newSong = { launch.choose(comeBack = true); projectsNewOnly = true; showProjects = true },
            projects = { launch.choose(comeBack = true); projectsNewOnly = false; showProjects = true },
            padLive = { padLiveChallenge = false; openPadLiveHome() },
            challenges = { padLiveChallenge = true; openPadLiveHome() },
            remix = {
                // Owner (2026-10-29): the song is separated first, outside any project; then it goes into a
                // project already there, a new one (« Simple ou Pro ? » first) or a song built on it.
                launch.choose(comeBack = true)
                remixHome = true
            },
            missions = {
                // C18T-56, V1-050: « Reprendre » takes the first song up where it is; begun, it is chosen how.
                if (!noProject && com.pocketstudio.app.onboarding.firstSongGoesOn(rhythmVm)) {
                    launch.choose()
                    toolPage = null
                    tab = AppTab.Morceau
                    guideOpen = true
                } else {
                    launch.choose(comeBack = true)
                    modeAsk = if (noProject) START_MISSIONS_NEW else START_MISSIONS
                }
            },
            // Audit ultra round 2, n° 21 (seat B b, a guitarist): the microphone's page of the project, one touch away.
            voice = if (noProject) null else ({ openScope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
                projectsVm.listReadAfterPadLive(rhythmVm)
                if (!launch.open) return@launch
                launch.choose()
                // Audit ultra round 3, n° 19 (seat D a): after Pad Live the project open is its « Live »: the microphone goes
                // over the last song instead (its Audio page, kept across the rebuild), when there is one.
                val song = songAfterPadLive(context, rhythmVm, projectsVm)
                if (song == null) { openVoice(); trail.clear() } else {
                    audioPage = 0
                    tab = AppTab.Audio
                    tabAsked = true
                    openProject(song)
                }
            } }),
            // Audit ultra round 2 (n° 16): the welcome's « J'apprends » here too (« Simple ou Pro ? » gives its level).
            learn = {
                launch.choose(comeBack = true)
                modeAsk = START_TUTO
            },
            // SEA-76: « Reprendre le tuto · Chapitre N/M » takes the course up in its own project (gone: « J'apprends »).
            resumeTuto = { id ->
                val progress = com.pocketstudio.app.tuto.PrefsTutoStore(context).load(id)
                launch.choose(comeBack = progress == null)
                if (progress == null) modeAsk = START_TUTO else resumeTutoIn(id, progress)
            },
        ),
    ) }
    shell.launchChooser = launchChooser
    // Owner (2026-10-29): the Remix of « Que veux-tu faire ? » (RemixFromHome): « ← Accueil » goes back there.
    if (remixHomeAgain) LaunchedEffect(Unit) { remixHomeAgain = false; remixHome = true }
    if (remixHomeLeft) LaunchedEffect(Unit) { remixHomeLeft = false; remixHome = false }
}
