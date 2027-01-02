package com.pocketstudio.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.track
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// One project left for another: saved, home, opened. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ProjectLeaving(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    var tabAsked by shell.tabAskedState
    var shownFor by shell.shownForState
    var showProjects by shell.showProjectsState
    var projectsNewOnly by shell.projectsNewOnlyState
    val launch = shell.launch
    val shareSong = shell.shareSong
    val projectsVm = shell.projectsVm
    // --- as it was in AppRoot()
    val openScope = rememberCoroutineScope()
    shell.openScope = openScope
    // Owner (2026-10-29): the home screen (« Que veux-tu faire ? », its Remix card) is always one step
    // away from a project: « Accueil » in the menus, « ← » of « Mes projets », and the system's Retour.
    // The music stops (the home screen plays nothing) and the project is saved on the way.
    // Remix v37.4, n° 3: one more visit of the studio each time it goes home (see [remixVisit]).
    val studioVisitState = rememberSaveable { mutableIntStateOf(0) }
    var studioVisit by studioVisitState
    shell.studioVisitState = studioVisitState
    // T17: the screens Retour gives back, one by one, before home.
    val trail = rememberReturnTrail(rhythmVm)
    shell.trail = trail
    val shareStudio: () -> Unit = { trail.sharedFromProjects = false; shareSong() }
    shell.shareStudio = shareStudio
    // Off the studio's screens: what plays stops, a take is kept, the song is saved; a short message says it.
    val stopAndSave: suspend (Boolean) -> Boolean = { wasPlaying ->
        rhythmVm.keepTake()  // a microphone take in progress lands on its track first
        rhythmVm.stop()
        rhythmVm.flushNow()
        // T12-01: an export or a share made elsewhere goes on behind the home screen: said too, in the same message.
        val exporting = com.pocketstudio.app.export.ExportRun.state.value != null
        if (wasPlaying || exporting) {
            val saved = rhythmVm.session.lastSaveError.value == null && !rhythmVm.session.unsaved.value
            // (On the main thread whatever thread the save came back on: a toast needs its looper.)
            android.os.Handler(android.os.Looper.getMainLooper()).post { Toast.makeText(context, saidForHome(wasPlaying, saved, exporting), Toast.LENGTH_LONG).show() }
        }
        exporting
    }
    shell.stopAndSave = stopAndSave
    val goHome: () -> Unit = {
        trail.clear()
        studioVisit++
        showProjects = false
        projectsNewOnly = false
        // Tour 6, N16 (seat C b #40: « l'Accueil, et la musique s'arrête sans le dire »): the music that was playing
        // stops here; a short message says so, and that the song is saved, once it is.
        val wasPlaying = rhythmVm.transport.value.playing
        shownFor = rhythmVm.projectId  // SEA-80: « Continuer » comes back to this tab
        launch.ask()
        val left = rhythmVm.projectId
        openScope.launch {
            val exporting = stopAndSave(wasPlaying)
            projectsVm.listReadAfterPadLive(rhythmVm)
            // T17-59: after Pad Live, « Continuer » is the last song worked on (Pad Live has its own card).
            // Not once something else was touched there while it saved (Pad Live again, « Mes projets »).
            if (!exporting && launch.open && !showProjects && rhythmVm.projectId == left) songAfterPadLive(context, rhythmVm, projectsVm)?.let { trail.openSong(it) }
        }
    }
    shell.goHome = goHome
    // The studio's last Retour (registered before every other, so any sheet, page or panel open
    // closes first): the project, then the home screen, then out of the app (from there). Whether it
    // applies is set further down, once every window over the studio is known ([homeBackOn]).
    val homeBack = remember { mutableStateOf(false) }
    shell.homeBack = homeBack
    val homeBackDo = remember { mutableStateOf(goHome) }
    shell.homeBackDo = homeBackDo
    androidx.activity.compose.BackHandler(enabled = homeBack.value) { homeBackDo.value() }
    // Another project: save this one, remember the choice, then rebuild every screen on it.
    // [deleteAfter]: the project left goes to the trash once the next one is open (the open
    // project itself deleted from « Mes projets », which then stays on screen).
    // Testers (lot « tuto 3 »): while another project opens (the activity is rebuilt on it), a plain background
    // rather than the project left behind (« Guide · Étape 7/18 », 120 BPM, a moment before the tutorial's own).
    val switchingState = remember { mutableStateOf(false) }
    var switching by switchingState
    shell.switchingState = switchingState
    // Control seat A b-5 (P5): the open project touched in « Mes projets » comes back as « Continuer » brings it, Pad Live too.
    val resumedFromProjectsState = remember { mutableStateOf(false) }
    var resumedFromProjects by resumedFromProjectsState
    shell.resumedFromProjectsState = resumedFromProjectsState
    LaunchedEffect(switching) { if (switching) { kotlinx.coroutines.delay(SWITCH_COVER_MS); switching = false } }
    val switchProject: (String, String?) -> Unit = { id, deleteAfter ->
        // On the main thread whatever the scope's dispatcher: Activity.recreate() and the Toast need it
        // (emulator CI 42814112044: a test's effect context resumed this after flushNow on a worker).
        openScope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
            rhythmVm.keepTake()  // a microphone take in progress lands on its track first
            rhythmVm.flushNow()
            // Not saved (a full phone): stay here rather than reopen this project without its latest edits.
            val failed = rhythmVm.session.lastSaveError.value
            if (failed != null) {
                Toast.makeText(context, notSavedText(failed), Toast.LENGTH_LONG).show()
                switching = false
                tabAsked = false
                return@launch
            }
            switching = true
            showProjects = deleteAfter != null  // remembered across the rebuild
            projectsNewOnly = false
            launch.settledOn(id, context)  // the project opened is the choice: its screens never go back to « Que veux-tu faire ? »
            CurrentProject.set(context, id)
            deleteAfter?.let { CurrentProject.deleteLater(context, it) }
            AppLog.add("Ouverture d'un autre projet")
            context.findActivity()?.let { activity ->
                activity.viewModelStore.clear()
                activity.recreate()
            }
        }
    }
    shell.switchProject = switchProject
    val openProject: (String) -> Unit = { id -> switchProject(id, null) }
    shell.openProject = openProject
}
