package com.pocketstudio.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The tutorial opened: from its beginning, where it was left, its list. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun TutoOpening(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var tab by shell.tabState
    var tabAsked by shell.tabAskedState
    var showProjects by shell.showProjectsState
    var projectsNewOnly by shell.projectsNewOnlyState
    val launch = shell.launch
    val projectsVm = shell.projectsVm
    var switching by shell.switchingState
    val openProject = shell.openProject
    val backHome = shell.backHome
    // --- as it was in AppRoot()
    // Audit ultra round 3, n° 19: the course under way in the project open, taken up once its controller is there.
    val tutoResumeHereState = remember { mutableStateOf(false) }
    var tutoResumeHere by tutoResumeHereState
    shell.tutoResumeHereState = tutoResumeHereState
    // SEA-76: a course under way taken up in its own project (from « Tuto de A à Z » or the home's resume card).
    val resumeTutoIn: (String, com.pocketstudio.model.tuto.TutoProgress) -> Unit = { id, progress ->
        val facile = progress.level == com.pocketstudio.model.tuto.TutoLevel.Facile
        com.pocketstudio.app.tuto.PrefsTutoStore(context).save(id, progress.copy(active = true))
        SettingsStore.update(context) { it.copy(simpleMode = facile) }
        // REV-199 review: the course's level is that project's own mode (written by its id: no race with `follow`).
        com.pocketstudio.app.settings.ProjectModes.set(context, id, facile)
        showProjects = false
        projectsNewOnly = false
        tab = AppTab.Rythme
        tabAsked = true
        if (id == rhythmVm.projectId) { tutoResumeHere = true; launch.settled() } else { rhythmVm.stop(); openProject(id) }
    }
    shell.resumeTutoIn = resumeTutoIn
    // « Tuto de A à Z »: an empty project whose tutorial starts at once (its level sets the Mode simple or not).
    // [fresh] (T17-03): « Recommencer le tuto » asked for a new song, a course under way is not taken up.
    val startTuto: (String, com.pocketstudio.model.tuto.TutoLevel, Boolean) -> Unit = start@{ style, level, fresh ->
        // T17-03: a second touch while the first one's song opens makes no other song.
        if (switching) return@start
        // Audit ultra round 3, n° 19 (seat E b): that course already under way in a project: taken up there, said.
        val tutoStore = com.pocketstudio.app.tuto.PrefsTutoStore(context)
        if (!fresh) com.pocketstudio.app.tuto.TutoResume.pick(projectsVm.state.value.projects, tutoStore::load, style, level)?.let { (id, progress) ->
            resumeTutoIn(id, progress)
            Toast.makeText(context, tr("Ton tuto reprend là où tu l'avais laissé."), Toast.LENGTH_LONG).show()
            return@start
        }
        // TUTOA-61: another course under way stays where it is; the song that holds it is said as this one starts.
        com.pocketstudio.app.tuto.TutoResume.underWay(projectsVm.state.value.projects, tutoStore::load).firstOrNull()?.let {
            Toast.makeText(context, com.pocketstudio.app.tuto.TutoResume.line(it), Toast.LENGTH_LONG).show()
        }
        // Only the tutorial's project is seen: from now on, a plain background until it opens.
        switching = true
        rhythmVm.stop()
        SettingsStore.update(context) { it.copy(simpleMode = level == com.pocketstudio.model.tuto.TutoLevel.Facile) }
        // Owner (2026-10-28): truly empty, the style's drum sounds already on the pads, opened on the first steps' screen.
        val blank = com.pocketstudio.model.tuto.TutoTarget.of(style)?.blank() ?: Project(name = "")
        projectsVm.create(blank, failed = { switching = false; projectsVm.sayOnScreen(it); backHome() }) { id ->
            com.pocketstudio.app.tuto.PrefsTutoStore(context).save(id, com.pocketstudio.model.tuto.TutoProgress(style, level))
            showProjects = false
            projectsNewOnly = false
            tab = AppTab.Rythme
            tabAsked = true
            openProject(id)
        }
    }
    shell.startTuto = startTuto
    // « J'apprends » from the welcome: its chooser over the screen.
    val tutoChooserOpenState = rememberSaveable { mutableStateOf(false) }
    var tutoChooserOpen by tutoChooserOpenState
    shell.tutoChooserOpenState = tutoChooserOpenState
    if (tutoChooserOpen) {
        val closeChooser = { tutoChooserOpen = false; backHome() }
        ScaledDialog(onDismissRequest = closeChooser, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                // Opened once « Simple ou Pro ? » is answered: the mode just chosen is the level.
                val tutoSimple = simple
                com.pocketstudio.app.tuto.TutoChooser(
                    start = { style, level -> tutoChooserOpen = false; startTuto(style, level, false) },
                    close = closeChooser,
                    simple = tutoSimple,
                    fixedLevel = if (tutoSimple) com.pocketstudio.model.tuto.TutoLevel.Facile else com.pocketstudio.model.tuto.TutoLevel.Pro,
                )
            }
        }
    }
}
