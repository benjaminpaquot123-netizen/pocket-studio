package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.export.savedWithTake
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.ProjectsScreen
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// « Mes projets », over the studio. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ProjectsPage(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val navSettings by shell.navSettingsState
    var tab by shell.tabState
    var tabAsked by shell.tabAskedState
    var guideOpen by shell.guideOpenState
    var showProjects by shell.showProjectsState
    var projectsNewOnly by shell.projectsNewOnlyState
    val launch = shell.launch
    val shareSong = shell.shareSong
    val zipSender = shell.zipSender
    val projectsVm = shell.projectsVm
    val pickProjectZip = shell.pickProjectZip
    val openScope = shell.openScope
    val trail = shell.trail
    val goHome = shell.goHome
    var resumedFromProjects by shell.resumedFromProjectsState
    val switchProject = shell.switchProject
    val openProject = shell.openProject
    val songMade = shell.songMade
    val startTuto = shell.startTuto
    // --- as it was in AppRoot()
    // Lot 1: no project open (the last one deleted): « Mes projets » and its empty state stay on screen.
    val noProject = CurrentProject.isNone(rhythmVm.projectId)
    shell.noProject = noProject
    // Leaving the app's screens with no project: back to the phone (nothing to go back to here).
    val leaveApp = { context.findActivity()?.moveTaskToBack(true); Unit }
    shell.leaveApp = leaveApp
    // « Que veux-tu faire ? » on screen (drawn in the app's window, under the opening's logo at a start).
    val launchShown = launch.open && navSettings.guideSeen
    shell.launchShown = launchShown
    // The first launch's welcome on screen (drawn in the app's window over the studio, see firstLaunch): the studio covered.
    val welcomeShown = !navSettings.guideSeen
    val studioCovered = launchShown || welcomeShown
    shell.studioCovered = studioCovered
    // With no project, « Mes projets » stays on screen, except under « Que veux-tu faire ? » (a window would cover it).
    if (showProjects || (noProject && !launchShown)) {
        val projectsUi by projectsVm.state.collectAsStateWithLifecycle()
        val quickUi by libraryVm.quick.collectAsStateWithLifecycle()
        val previewingDemo by libraryVm.playing.collectAsStateWithLifecycle()
        val preparingDemo by libraryVm.preparing.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { projectsVm.refresh() }
        // Retour: « Que veux-tu faire ? », where the projects come from (owner, 2026-10-29: from a
        // project too, it led back to that project and the home screen was out of reach).
        val closeProjects = {
            showProjects = false
            projectsNewOnly = false
            // With no project: « Que veux-tu faire ? » (its no-project state) all the same. Audit ultra round 3, n° 18 (seat D a:
            // the open project deleted, « ← » and Retour sent the app behind, « rien ne bouge »); out of the app from there.
            // Before the guide is seen there is no home screen to show: out of the app.
            if (!launch.returned()) { if (noProject && !navSettings.guideSeen) leaveApp() else goHome() }
            Unit
        }
        androidx.activity.compose.BackHandler { closeProjects() }
        ScaledDialog(
            onDismissRequest = closeProjects,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                // Built afresh when it opens on « Nouveau projet » alone or not: with no project (lot 1) the
                // list stays on screen under « Que veux-tu faire ? », and its page must follow that choice.
                androidx.compose.runtime.key(projectsNewOnly) { ProjectsScreen(
                    projectsUi, rhythmVm.projectId, PROJECT_STARTERS.map { it.first },
                    quick = quickUi.copy(
                        demoPlaying = (previewingDemo as? com.pocketstudio.app.library.SoundRef.Demo)?.index,
                        demoPreparing = (preparingDemo as? com.pocketstudio.app.library.SoundRef.Demo)?.index,
                    ),
                    newOnly = projectsNewOnly,
                    actions = ProjectsActions(
                        previewDemo = { libraryVm.preview(com.pocketstudio.app.library.SoundRef.Demo(it)) },
                        stopDemo = libraryVm::stopDemoPreview,
                        back = closeProjects,
                        // The open project touched: on it, as « Continuer » does.
                        resume = { showProjects = false; projectsNewOnly = false; tab = OpeningTab.of(rhythmVm.project.value); launch.settled(); if (rhythmVm.project.value.padLive.home) trail.fromProjects() else trail.clear(); resumedFromProjects = true },
                        open = { trail.fromProjects(); openProject(it.id) },
                        create = { i -> projectsVm.create(PROJECT_STARTERS[i].second()) { id -> openProject(id) } },
                        createEmpty = { styleId ->
                            val style = styleId?.let(com.pocketstudio.model.StarterWizard::style)
                            val empty = Project(name = "").let { p -> if (style == null) p else p.copy(style = style.id, tempoBpm = style.bpm) }
                            projectsVm.create(empty) { id -> openProject(id) }
                        },
                        wizard = {
                            rhythmVm.stop()
                            libraryVm.openWizard()
                        },
                        learn = { style, level -> startTuto(style, level, false) },
                        remix = if (noProject) null else ({
                            showProjects = false
                            projectsNewOnly = false
                            launch.settled()
                            com.pocketstudio.app.remix.SeparationJob.requestOpen()
                        }),
                        // A style's whole song in one touch: the assistant's own song, its guide after. Hands-on audit G11
                        // (« un morceau complet, prêt à écouter »): it plays as it opens, as « Créer et écouter » does.
                        quickStyle = { id ->
                            rhythmVm.stop()
                            libraryVm.quickCreate(id) { project, sounds, guide ->
                                projectsVm.create(songMade(project, guide), sounds, failed = libraryVm::quickFailed) { newId ->
                                    com.pocketstudio.app.rhythm.PendingNotice.put(newId, libraryVm.takeCreatedNotice())
                                    com.pocketstudio.app.rhythm.PendingNotice.playOnOpen(newId)
                                    guideOpen = true
                                    libraryVm.quickDone()
                                    tab = AppTab.Morceau  // the song is ready to hear: land on it (kept across the rebuild)
                                    tabAsked = true
                                    openProject(newId)
                                }
                            }
                        },
                        customStyle = { id ->
                            rhythmVm.stop()
                            libraryVm.openWizard(id)
                        },
                        dismissQuickError = libraryVm::dismissQuickError,
                        rename = { p, name ->
                            // The open project: saved first, so the list reads its new name.
                            if (p.id == rhythmVm.projectId) openScope.launch { rhythmVm.renameProject(name); rhythmVm.flushNow(); projectsVm.refresh() }
                            else projectsVm.rename(p.id, name)
                        },
                        // The open project is saved first; not saved (a full phone): refused, not copied as it was on disk.
                        duplicate = { p -> projectsVm.duplicate(p, saveFirst = { rhythmVm.savedWithTake(p.id) }) },
                        // T5-ZIP: the same sender as « Prêt à partager ? » (the .zip kept in Documents, said, listed in « Mes fichiers »).
                        exportZip = { p -> zipSender.send(p.id, p.name) },
                        exportRaw = { p ->
                            projectsVm.exportRaw(p) { file -> WavExporter.share(context, listOf(file), tr("Sauvegarder le morceau en .zip")) }
                        },
                        restoreOpening = projectsVm::restoreOpening,
                        importZip = { pickProjectZip.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                        // The open project too (an assistant's song included): another one opens first
                        // (the latest, else a new blank one), then it goes to the trash.
                        delete = { p ->
                            if (p.id != rhythmVm.projectId) projectsVm.delete(p)
                            else {
                                rhythmVm.stop()
                                val next = projectsUi.projects.firstOrNull { it.id != p.id }
                                openScope.launch {
                                    // So « untouched » is judged on what is really saved; a save that fails (phone full)
                                    // keeps the project where it is rather than risk deleting unsaved work.
                                    if (!rhythmVm.flushNow()) {
                                        projectsVm.say(tr("Le morceau n'a pas pu être enregistré : il reste là (stockage plein ?)."))
                                        return@launch
                                    }
                                    // The latest other project opens; the last one closes (lot 1: zero projects is
                                    // allowed, « Mes projets » then shows its empty state). A blank one nobody touched
                                    // is deleted outright, never trashed (ProjectsViewModel.delete).
                                    switchProject(next?.id ?: CurrentProject.NONE, p.id)
                                }
                            }
                        },
                        undoDelete = projectsVm::undoDelete,
                        restore = projectsVm::restore,
                        deleteForever = projectsVm::deleteForever,
                        emptyTrash = projectsVm::emptyTrash,
                        dismissDeleted = projectsVm::dismissDeleted,
                        dismissMessage = projectsVm::dismissMessage,
                        shareSong = { showProjects = false; launch.settled(); trail.sharedFromProjects = true; shareSong() },
                    ),
                ) }
                DemoFailed(libraryVm)
            }
        }
    }
}
