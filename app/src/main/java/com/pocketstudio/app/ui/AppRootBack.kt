package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.synth.SynthScreen
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The phone's back gesture. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun BackGesture(shell: Shell) {
    val context = shell.context
    var tab by shell.tabState
    var guideOpen by shell.guideOpenState
    var showProjects by shell.showProjectsState
    val launch = shell.launch
    val tempoSheetOpen by shell.tempoSheetOpenState
    val showShare by shell.showShareState
    val showVideo by shell.showVideoState
    val soundChooserTrack by shell.soundChooserTrackState
    val trackSheetKey by shell.trackSheetKeyState
    val layersTrack by shell.layersTrackState
    val songChordsOpen by shell.songChordsOpenState
    val trail = shell.trail
    val goHome = shell.goHome
    val homeBack = shell.homeBack
    val homeBackDo = shell.homeBackDo
    val openProject = shell.openProject
    val showLibrary by shell.showLibraryState
    val fxChannel by shell.fxChannelState
    val songGuideOpen by shell.songGuideOpenState
    val wizardUi by shell.wizardUiState
    val tutoChooserOpen by shell.tutoChooserOpenState
    val noProject = shell.noProject
    val settings by shell.settingsState
    var audioPage by shell.audioPageState
    val showLive = shell.showLive
    var synthFrom by shell.synthFromState
    val go = shell.go
    var toolPage by shell.toolPageState
    var showTimeline by shell.showTimelineState
    val here = shell.here
    val showLivePads by shell.showLivePadsState
    val songVersionsOpen by shell.songVersionsOpenState
    val kitSheetOpen by shell.kitSheetOpenState
    val acidSheetOpen by shell.acidSheetOpenState
    val modeSwitchOpen by shell.modeSwitchOpenState
    val modeAsk by shell.modeAskState
    val passByMode = shell.passByMode
    var guideSpot by shell.guideSpotState
    val tuto = shell.tuto
    val tutoKeySheet by shell.tutoKeySheetState
    val tutoUi by shell.tutoUiState
    val guideShown = shell.guideShown
    // --- as it was in AppRoot()
    // Audit final: Retour closes what is over the screen (the « ? » labels, the lit control, the Guide's panel), it no
    // longer leaves the app (the Live page and the timeline keep their own, registered before: these come first).
    // A sheet or a dialog over the screen takes Retour first (its own window on the phone): never the Guide behind it.
    val sheetOver = tempoSheetOpen || songChordsOpen || songGuideOpen || showShare || showVideo || kitSheetOpen || acidSheetOpen ||
        soundChooserTrack != null || layersTrack != null || trackSheetKey != null || modeSwitchOpen
    shell.sheetOver = sheetOver
    // A window over the studio (a sheet, the assistant, « Mes projets ») takes Retour itself: the
    // studio's window has the focus only when none is over it.
    val studioFocused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    val studioBackOn = studioFocused && !tutoKeySheet && !launch.open && !noProject && !sheetOver && !showProjects && !wizardUi.open &&
        !tutoChooserOpen && modeAsk == null && !songVersionsOpen && fxChannel < 0 && !showLibrary
    val homeBackOn = studioBackOn && (settings.guideSeen || trail.last != null)
    // T17: the last screen left through a button or a link, as it was (the music and a take go on); none left: home.
    val showPlace: (Place) -> Unit = { p ->
        if (p.simple && !SettingsStore.state.value.simpleMode) { SettingsStore.update(context) { it.copy(simpleMode = true) }; passByMode(true) }
        if (p.projects) showProjects = true else {
            toolPage = p.tool
            audioPage = p.audioPage
            showTimeline = p.timeline
            tab = p.tab
        }
    }
    val trailBack: () -> Unit = { val p = trail.back(here()); if (p != null) showPlace(p) else goHome() }
    shell.trailBack = trailBack
    androidx.compose.runtime.SideEffect { homeBack.value = homeBackOn; homeBackDo.value = trailBack; trail.openSong = openProject }
    // SONS-32: Retour on the synth's keys goes back to the screen it was opened from, not out of the project (its Notes
    // view, registered later in SynthScreen, closes first; the tutorial, the Guide and the labels below come first too).
    // Simple mode's « Clavier » is a tab of its own among its siblings: Retour there still goes home (Tour5BloquantsTest).
    androidx.activity.compose.BackHandler(
        enabled = studioBackOn && trail.last == null && !settings.simpleMode && tab == AppTab.Synthe && synthFrom.let { it != null && it != AppTab.Synthe } &&
            !showTimeline && !showLive && !showLivePads,
    ) { val from = synthFrom ?: AppTab.Rythme; synthFrom = null; go(from) }
    // Tour 9, F131 (t9-09, t9-55): the tutorial's panel folded over the grid (« Je le fais », its « ⌄ ») is what is open:
    // Back unfolds it, on the same tab; the project is left only by the next Back, the panel unfolded.
    val tutoFolded = homeBackOn && tutoUi?.let { !it.open && it.demo == null } == true
    shell.tutoFolded = tutoFolded
    androidx.activity.compose.BackHandler(enabled = tutoFolded) { tuto.toggleOpen() }
    val guideTakesBack = !sheetOver && (guideOpen && guideShown || guideSpot != null)
    shell.guideTakesBack = guideTakesBack
    androidx.activity.compose.BackHandler(enabled = guideTakesBack) { if (guideSpot != null) guideSpot = null else guideOpen = false }
    // F01, SEA-83 (« perdu », the song's name on « Envoyer » being typed): Retour drops the keyboard, never the project.
    val studioTyping = typingBack()
    shell.studioTyping = studioTyping
}

@Composable
@NonRestartableComposable
internal fun SoundsAlone(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    val showProjects by shell.showProjectsState
    val soundChooserTrack by shell.soundChooserTrackState
    val layersTrack by shell.layersTrackState
    val showLibrary by shell.showLibraryState
    val showLive = shell.showLive
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val kitSheetOpen by shell.kitSheetOpenState
    val acidSheetOpen by shell.acidSheetOpenState
    // --- as it was in AppRoot()
    // The sheets where a sound is changed keep « Écouter seul » going (« Autre idée de son » opens them).
    com.pocketstudio.app.rhythm.HoldAlone(kitSheetOpen || acidSheetOpen || soundChooserTrack != null || layersTrack != null, rhythmVm::holdAlone)
    // Another screen (a tab, Mes projets, the Live page, the timeline, the library): « Écouter seul » stops.
    LaunchedEffect(tab, showProjects, showLive, showTimeline, showLivePads, showLibrary) {
        rhythmVm.stopAlone()
    }
}

@Composable
@NonRestartableComposable
internal fun StudioBreath(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    // --- as it was in AppRoot()
    val studioBackground = Neon.Background
    shell.studioBackground = studioBackground
    // The beat the lights of what plays breathe on (the Play button): polled on each frame of the
    // song only, read while drawing; this screen never recomposes with it.
    val breathTransport = rhythmVm.transport.collectAsStateWithLifecycle()
    val breathProject = rhythmVm.project.collectAsStateWithLifecycle()
    val breath = com.pocketstudio.ui.rememberBreath(
        playing = { breathTransport.value.playing },
        step = { if (com.pocketstudio.engine.NativeEngine.isAvailable) com.pocketstudio.engine.NativeEngine.absoluteStep() else -1 },
        bpm = { breathProject.value.tempoBpm.toFloat() },
    )
    shell.breath = breath
}
