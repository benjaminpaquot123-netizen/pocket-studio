package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.Project
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// « Que veux-tu faire ? »: what a choice asks next (the Remix, the mode). Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun HomeRemix(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    var tabAsked by shell.tabAskedState
    val launch = shell.launch
    val projectsVm = shell.projectsVm
    val openProject = shell.openProject
    val noProject = shell.noProject
    val leaveApp = shell.leaveApp
    val askNotifications = shell.askNotifications
    val pickSong = shell.pickSong
    val openRemix = shell.openRemix
    var songImport by shell.songImportState
    var songImportFromHome by shell.songImportFromHomeState
    var modeAsk by shell.modeAskState
    var remixHome by shell.remixHomeState
    var remixWay by shell.remixWayState
    // --- as it was in AppRoot()
    if (remixHome) {
        val closeRemixHome = {
            remixHome = false
            if (!launch.returned() && noProject) leaveApp()
            Unit
        }
        ScaledDialog(onDismissRequest = closeRemixHome, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                val homeProjects by projectsVm.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { projectsVm.refresh() }
                com.pocketstudio.app.remix.RemixHomePage(
                    remixVm, homeProjects.projects, rhythmVm.projectId.takeIf { !noProject },
                    close = closeRemixHome,
                    pickSong = { pickSong.launch(arrayOf("audio/*")) },
                    downloadModel = { remixVm.downloadModel(); askNotifications() },
                    // A new project: in the last mode chosen, else the one shown (t5-05); never a second question.
                    onWay = { set, way -> remixWay = "${way.name}:${set.id}"; modeAsk = START_REMIX_WAY },
                    onProject = { set, p ->
                        remixHome = false
                        launch.settled()
                        // Step 5a: what was heard while listening (« Voix » alone) decides which parts come in muted.
                        val heard = remixVm.heardFor(set.id)
                        if (!noProject && p.id == rhythmVm.projectId) {
                            songImportFromHome = true
                            songImport = set to heard
                            openRemix()
                        } else {
                            com.pocketstudio.app.remix.RemixFromHome.put(p.id, set.id, heard)
                            openRemix()  // kept across the rebuild the other project brings
                            tabAsked = true
                            openProject(p.id)
                        }
                    },
                )
            }
        }
    }
}

@Composable
@NonRestartableComposable
internal fun HomeMode(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    val libraryVm = shell.libraryVm
    val simple = shell.simple
    var tabAsked by shell.tabAskedState
    var guideOpen by shell.guideOpenState
    var firstSongNext by shell.firstSongNextState
    val launch = shell.launch
    val projectsVm = shell.projectsVm
    val openProject = shell.openProject
    val backHome = shell.backHome
    var tutoChooserOpen by shell.tutoChooserOpenState
    var toolPage by shell.toolPageState
    val openRemix = shell.openRemix
    val startMissionsNow = shell.startMissionsNow
    var modeAsk by shell.modeAskState
    var remixHome by shell.remixHomeState
    var remixWay by shell.remixWayState
    // --- as it was in AppRoot()
    modeAsk?.let { way ->
        // [chosen]: the user's own choice (remembered, suggested next time); else the mode shown, taken as it is.
        val startWith: (Boolean, Boolean) -> Unit = { v, chosen ->
                modeAsk = null
                if (chosen) com.pocketstudio.app.settings.ProjectModes.choose(context, v)
                when (way) {
                    START_MISSIONS -> startMissionsNow()
                    // No project (lot 1): « Mon premier morceau » starts on a new one (the blank stand-in is never saved).
                    START_MISSIONS_NEW -> projectsVm.create(com.pocketstudio.model.guide.GuideStart.begin(Project(name = ""), com.pocketstudio.model.guide.GuideStart.FIRST),
                        failed = { projectsVm.sayOnScreen(it); backHome() }) { id ->
                        guideOpen = true
                        openProject(id)
                    }
                    START_REMIX_NEW -> projectsVm.create(Project(name = "Remix")) { id ->
                        openRemix()  // kept across the rebuild the new project brings
                        tabAsked = true
                        openProject(id)
                    }
                    START_REMIX_WAY -> {
                        val (wayName, setId) = remixWay.orEmpty().split(":", limit = 2).let { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
                        val set = remixVm.sets.value.firstOrNull { it.id == setId }
                        val remixBy = com.pocketstudio.app.remix.RemixWay.entries.firstOrNull { it.name == wayName }
                        remixWay = null
                        if (set != null && remixBy != null) {
                            projectsVm.create(com.pocketstudio.app.remix.RemixFromHome.projectFor(set, remixBy, remixVm.heardFor(set.id)), emptyMap()) { id ->
                                remixHome = false
                                launch.settled()
                                openRemix()  // kept across the rebuild the new project brings
                                tabAsked = true
                                openProject(id)
                            }
                        }
                    }
                    START_NEW_STYLE -> {
                        // « Mon premier morceau »: the song the assistant makes now goes on with its first cards.
                        firstSongNext = rhythmVm.project.value.guide.start == com.pocketstudio.model.guide.GuideStart.FIRST
                        rhythmVm.stop()
                        libraryVm.openWizard()
                    }
                    START_TUTO -> { toolPage = null; tutoChooserOpen = true }
                }
        }
        // Benjamin's answer 3A (tour 5, chantier 5): once a mode was chosen, a new song takes it without asking (the top
        // bar's chip and the assistant's « Changer » change it). « J'apprends » still asks: there the mode is the
        // tutorial's level.
        val startIn: (Boolean) -> Unit = { v -> startWith(v, true) }
        val known = remember(way) { if (way == START_TUTO) null else com.pocketstudio.app.settings.ProjectModes.last(context) }
        // Tour 5, F d #34 (t5-05): a song from the Remix (« Faire un morceau… », « Dans un nouveau projet ») opens its
        // project at once, in the mode on screen when none was chosen yet: no second question once the song is picked.
        val shown = remember(way) { simple.takeIf { way == START_REMIX_WAY } }
        if (known != null) {
            LaunchedEffect(way) { startIn(known) }
        } else if (shown != null) {
            LaunchedEffect(way) { startWith(shown, false) }
        } else {
            com.pocketstudio.app.ui.ModeStepDialog(choose = startIn, back = {
                modeAsk = null
                // « Mes missions »: this question's « ← » shows the studio (LaunchFlowTest#myFirstSongAsksTheModeFirst).
                if (way == START_MISSIONS) launch.settled() else if (!remixHome) backHome()
            }, tuto = way == START_TUTO)
        }
    }
}
