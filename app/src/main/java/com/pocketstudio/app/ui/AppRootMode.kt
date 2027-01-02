package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.settings.SettingsStore
import kotlinx.coroutines.launch

// Simple or Pro: kept, changed. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ModeSwitching(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val showProjects by shell.showProjectsState
    val launch = shell.launch
    val trail = shell.trail
    val wizardUi by shell.wizardUiState
    val tutoChooserOpen by shell.tutoChooserOpenState
    val noProject = shell.noProject
    val settings by shell.settingsState
    var modeSwitchOpen by shell.modeSwitchOpenState
    val modeAsk by shell.modeAskState
    // --- as it was in AppRoot()
    // Owner (2026-10-29): each project keeps its mode. On its own screens (no start under way) the
    // open project's mode is shown, and a change of mode made there is kept with it; a mode chosen
    // for a new project that is not made after all (Retour) never sticks to the open one.
    val startingNew = showProjects || noProject || wizardUi.open || tutoChooserOpen || modeAsk != null || launch.open || !settings.guideSeen
    LaunchedEffect(rhythmVm.projectId, startingNew) {
        if (startingNew || CurrentProject.isNone(rhythmVm.projectId)) return@LaunchedEffect
        com.pocketstudio.app.settings.ProjectModes.follow(context, rhythmVm.projectId, SettingsStore.state.value.simpleMode) { rec ->
            SettingsStore.update(context) { it.copy(simpleMode = rec) }
        }
    }
    // REV-199: the open project keeps only a mode chosen on its own screens (the chip, Réglages, « Autres exports »),
    // never any change of the mode shown: a start's choice landing before its new project opens raced `follow` and
    // was written into the project still open.
    val modeChosen = remember(rhythmVm) { mutableStateOf<Boolean?>(null) }
    shell.modeChosen = modeChosen
    val keepModeHere: (Boolean) -> Unit = { v ->
        modeChosen.value = v
        if (!startingNew && !CurrentProject.isNone(rhythmVm.projectId)) com.pocketstudio.app.settings.ProjectModes.set(context, rhythmVm.projectId, v)
    }
    shell.keepModeHere = keepModeHere
    // C18T-56: « Autres fichiers » goes round by the full mode and Retour comes back: no mode chosen, the course keeps its level.
    val passByMode: (Boolean) -> Unit = { v ->
        keepModeHere(v)
        modeChosen.value = null
    }
    shell.passByMode = passByMode
    // Rapport v34, MODE-1215 D2: the window belongs to the studio. Leaving it (home, « Mes projets », a new song) closes
    // it for good: it never shows over another screen, and it does not come back with the studio.
    LaunchedEffect(startingNew) { if (startingNew) modeSwitchOpen = false }
    if (modeSwitchOpen && !startingNew) {
        com.pocketstudio.app.ui.ModeSwitchDialog(
            simple, choose = { v -> com.pocketstudio.app.settings.ProjectModes.choose(context, v); keepModeHere(v); trail.clear() }, close = { modeSwitchOpen = false },
        )
    }
}
