package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketstudio.app.latency.LatencyViewModel
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.recette.RecetteViewModel
import com.pocketstudio.app.remix.RemixViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.studio.StudioViewModel
import kotlinx.coroutines.flow.first

// What the shell is made of: its view models, the mode, the bug report's door. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ShellModels(shell: Shell) {
    val context = LocalContext.current
    shell.context = context
    // The app's own ViewModels outlive a change of project (AppViewModels); the others are the project's.
    val mainVm: MainViewModel = com.pocketstudio.app.projects.appViewModel()
    shell.mainVm = mainVm
    val studioVm: StudioViewModel = viewModel()
    shell.studioVm = studioVm
    val latencyVm: LatencyViewModel = viewModel()
    shell.latencyVm = latencyVm
    val recetteVm: RecetteViewModel = com.pocketstudio.app.projects.appViewModel()
    shell.recetteVm = recetteVm
    val midiVm: MidiViewModel = com.pocketstudio.app.projects.appViewModel()
    shell.midiVm = midiVm
    val rhythmVm: RhythmViewModel = viewModel()
    shell.rhythmVm = rhythmVm
    // The screens ran a moment on the project opened: it did not crash the app as it opened (ProjectOpening).
    com.pocketstudio.app.rhythm.ProjectOpening.SettledOnceShown(rhythmVm)
    // Phase 39: the controller's first eight knobs follow the screen shown.
    val knobsVm: com.pocketstudio.app.midi.KnobsViewModel = viewModel()
    shell.knobsVm = knobsVm
    remember(knobsVm, rhythmVm) { knobsVm.attach(com.pocketstudio.app.midi.rhythmKnobHost(rhythmVm)) }
    val remixVm: RemixViewModel = com.pocketstudio.app.projects.appViewModel()
    shell.remixVm = remixVm
    val generateVm: com.pocketstudio.app.generate.GenerateViewModel = com.pocketstudio.app.projects.appViewModel()
    shell.generateVm = generateVm
    val libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel = viewModel()
    shell.libraryVm = libraryVm
    // « Signaler un bug »: opened from Plus, the Mode simple's ⋯, a long press on « ? » and the crash banner.
    val bugVm: com.pocketstudio.app.report.BugReportViewModel = viewModel()
    shell.bugVm = bugVm
    val reportBug: (String) -> Unit = { from -> bugVm.request(from) }
    shell.reportBug = reportBug
    // The demos of « Nouveau projet » are rendered on a private engine described by the open project's own sync.
    DisposableEffect(libraryVm, rhythmVm) {
        libraryVm.demoSync = { p -> rhythmVm.syncEngine(p) }
        onDispose { libraryVm.demoSync = null }
    }
    val tabStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    shell.tabStates = tabStates
    // Phase 36: the Mode simple (four tabs) or the five spaces; only how the project is shown.
    val navSettingsState = SettingsStore.state.collectAsStateWithLifecycle()
    val navSettings by navSettingsState
    shell.navSettingsState = navSettingsState
    val simple = navSettings.simpleMode
    shell.simple = simple
}
