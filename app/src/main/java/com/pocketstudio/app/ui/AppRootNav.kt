package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.Project
import com.pocketstudio.model.copyOf
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The tab shown and how one goes to another: the tabs, the spaces, what is open over them. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ShellTab(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    // --- as it was in AppRoot()
    // The screen shown. A project with a song opens on it (Structure, Mon morceau), else on the drums
    // (OpeningTab, both modes). The state outlives the rebuild another project brings: [tabFor] says
    // whose screen it is, [tabAsked] that the way that opened the next project chose its screen.
    val tabState = rememberSaveable { mutableStateOf(OpeningTab.of(rhythmVm.project.value)) }
    var tab by tabState
    shell.tabState = tabState
    val mixRetapsState = remember { mutableIntStateOf(0) }
    var mixRetaps by mixRetapsState
    shell.mixRetapsState = mixRetapsState
    var tabFor by rememberSaveable(key = "tab_for") { mutableStateOf<String?>(rhythmVm.projectId) }
    val tabAskedState = rememberSaveable(key = "tab_asked") { mutableStateOf(false) }
    var tabAsked by tabAskedState
    shell.tabAskedState = tabAskedState
    // SEA-80: the project the user left for the home screen (« Accueil », Retour); « Continuer » keeps its tab.
    val shownForState = rememberSaveable(key = "shown_for") { mutableStateOf<String?>(null) }
    var shownFor by shownForState
    shell.shownForState = shownForState
    remember(rhythmVm.projectId) {
        if (tabFor != rhythmVm.projectId) {
            tab = OpeningTab.afterRebuild(tab, tabFor, rhythmVm.projectId, tabAsked, rhythmVm.project.value)
            tabFor = rhythmVm.projectId
            tabAsked = false
        }
    }
    // Where the navigation was left: the Sons space opens on its last editor, Structure on its last view.
    val navPrefs = remember { NavPrefs(context) }
    shell.navPrefs = navPrefs
    val lastSonsState = rememberSaveable { mutableStateOf(navPrefs.lastSons) }
    var lastSons by lastSonsState
    shell.lastSonsState = lastSonsState
    val partsViewState = rememberSaveable { mutableStateOf(navPrefs.partsView) }
    var partsView by partsViewState
    shell.partsViewState = partsViewState
    // SEA-03: the part a « copy » made and the part it was copied from, so the message names that one
    // (Project.copyOf finds the first identical part, which may be another one with the same music).
    val copyTargetState = rememberSaveable { mutableStateOf(-1) }
    var copyTarget by copyTargetState
    shell.copyTargetState = copyTargetState
    val copySourceState = rememberSaveable { mutableStateOf(-1) }
    var copySource by copySourceState
    shell.copySourceState = copySourceState
    LaunchedEffect(tab) {
        // A touch that just changed the screen: its double tap's second touch is not for the new one.
        DoubleTouchGuard.screenChanged(android.os.SystemClock.uptimeMillis())
        if (tab in SONS_TABS) { lastSons = tab; navPrefs.lastSons = tab }
    }
    // Switching modes keeps the screen when the other mode has it (nothing in the project changes).
    LaunchedEffect(simple) {
        if (simple && SimpleTab.of(tab) == null && tab != AppTab.Live && tab != AppTab.Outils && tab != AppTab.Acide && tab != AppTab.Audio) tab = AppTab.Morceau
        if (!simple && tab == AppTab.Envoyer) tab = AppTab.Morceau
    }
}

@Composable
@NonRestartableComposable
internal fun ShellPages(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    // --- as it was in AppRoot()
    // « ? qui étiquette l'écran », and where each main control is for it and for the Guide.
    val helpLabelsState = rememberSaveable { mutableStateOf(false) }
    var helpLabels by helpLabelsState
    shell.helpLabelsState = helpLabelsState
    val spots = remember { com.pocketstudio.app.learn.SpotRegistry() }
    shell.spots = spots
    // Le Guide's panel (G2), opened by itself on a song just made (G5: « Ton morceau est prêt » is its first card).
    val guideOpenState = rememberSaveable(key = "guide_open") { mutableStateOf(false) }
    shell.guideOpenState = guideOpenState
    var guideOpen by guideOpenState
    // Tour 6, N1 (seat D c #55): « Ouvrir le Guide de mon morceau » touched during a tutorial: the Guide's panel shows in
    // the tutorial's place until it is folded (it only changed the tab, no Guide came).
    val guideOverTutoState = rememberSaveable(key = "guide_over_tuto") { mutableStateOf(false) }
    var guideOverTuto by guideOverTutoState
    shell.guideOverTutoState = guideOverTutoState
    // G5: the next song the assistant makes is « Mon premier morceau » (the welcome's guided song).
    val firstSongNextState = rememberSaveable(key = "first_song_next") { mutableStateOf(false) }
    var firstSongNext by firstSongNextState
    shell.firstSongNextState = firstSongNextState
    GuideOpensByItself(rhythmVm) { guideOpen = true }
    // « Ce qui joue »: -2 closed, -1 the whole song, else a scene; [overviewCh]: one track's (-1: all).
    val overviewSceneState = rememberSaveable { mutableStateOf(-2) }
    var overviewScene by overviewSceneState
    shell.overviewSceneState = overviewSceneState
    val overviewChState = rememberSaveable { mutableStateOf(-1) }
    var overviewCh by overviewChState
    shell.overviewChState = overviewChState
    // Where « Ce qui joue » sent the user in the mixer (a lane, the master, the buses).
    val mixerFocusState = remember { mutableStateOf<com.pocketstudio.app.mixer.Where?>(null) }
    var mixerFocus by mixerFocusState
    shell.mixerFocusState = mixerFocusState
    // « Voir le potard » from an automation lane: the 303 knob to show on the Acide tab.
    val acidFocusState = remember { mutableStateOf<Int?>(null) }
    var acidFocus by acidFocusState
    shell.acidFocusState = acidFocusState
    // The track being worked on (the last of Rythme, Acide, Synthé visited): « Automatiser un
    // réglage » starts on it.
    val workChannelState = rememberSaveable { mutableStateOf(-1) }
    var workChannel by workChannelState
    shell.workChannelState = workChannelState
    WorkChannel(tab, rhythmVm) { workChannel = it }
    val showProjectsState = rememberSaveable { mutableStateOf(false) }
    var showProjects by showProjectsState
    shell.showProjectsState = showProjectsState
    // Tour 7, lot 3, D6: « Mes fichiers » from the Plus page (and the Mode simple's ⋮), in both modes.
    val showMyFilesState = rememberSaveable { mutableStateOf(false) }
    var showMyFiles by showMyFilesState
    shell.showMyFilesState = showMyFilesState
    // « Mes projets » opened on « Nouveau projet » alone (« Nouveau morceau » of « Que veux-tu faire ? »).
    val projectsNewOnlyState = rememberSaveable { mutableStateOf(false) }
    var projectsNewOnly by projectsNewOnlyState
    shell.projectsNewOnlyState = projectsNewOnlyState
    LaunchedEffect(showProjects) { if (!showProjects) projectsNewOnly = false }
    // « Que veux-tu faire ? » at each start of the app (not at the first: the welcome asks), kept
    // through rotations and the rebuild that opening a project does (see LaunchRule).
    val launch = com.pocketstudio.app.onboarding.rememberLaunchGate(firstLaunch = !SettingsStore.state.value.guideSeen)
    shell.launch = launch
    // A long press on the project's name in the top bar: rename it there.
    val renamingProjectState = rememberSaveable { mutableStateOf(false) }
    var renamingProject by renamingProjectState
    shell.renamingProjectState = renamingProjectState
    // A touch on the tempo (under the top bar, or on Rythme): the tempo sheet.
    val tempoSheetOpenState = rememberSaveable { mutableStateOf(false) }
    var tempoSheetOpen by tempoSheetOpenState
    shell.tempoSheetOpenState = tempoSheetOpenState
}

@Composable
@NonRestartableComposable
internal fun ShellGo(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    var tab by shell.tabState
    val trail = shell.trail
    val audioPage by shell.audioPageState
    val liveFrom by shell.liveFromState
    var liveFromPadLive by shell.liveFromPadLiveState
    // --- as it was in AppRoot()
    // A space chosen in the bottom bar. Leaving the Live page that way ends its take first (a take
    // never goes on unseen behind another page; it is kept as a new version of the song).
    // Tour 5, chantier 5: the screen the Plus page was opened from, its « ← Retour » goes back there
    // (lot C07, CMA-80: in Pro too, from Réglages or the Plus list).
    val plusFromState = rememberSaveable { mutableStateOf(AppTab.Morceau) }
    var plusFrom by plusFromState
    shell.plusFromState = plusFromState
    val synthFromState = rememberSaveable { mutableStateOf<AppTab?>(null) }
    var synthFrom by synthFromState
    shell.synthFromState = synthFromState
    val go: (AppTab) -> Unit = { t ->
        if (tab == AppTab.Live && t != AppTab.Live) { rhythmVm.leaveLiveEndingTake(); liveFromPadLive = false }
        if (t == AppTab.Outils && tab != AppTab.Outils) trail.plusTop()
        if (t == AppTab.Outils && tab != AppTab.Outils) plusFrom = if (tab == AppTab.Live) liveFrom else tab
        // SONS-32: the screen the synth was opened from (a track of the bar, its sound settings), for its Back.
        if (t == AppTab.Synthe && tab != AppTab.Synthe) synthFrom = tab.takeIf { it != AppTab.Outils && it != AppTab.Live }
        tab = t
    }
    shell.go = go
    LaunchedEffect(tab) { if (tab != AppTab.Synthe) synthFrom = null }
    val toolPageState = rememberSaveable { mutableStateOf<ToolPage?>(null) }
    var toolPage by toolPageState
    shell.toolPageState = toolPageState
    val showTimelineState = rememberSaveable { mutableStateOf(false) }
    var showTimeline by showTimelineState
    shell.showTimelineState = showTimelineState
    // T17: the screen shown, as the trail keeps it when a button or a link leaves it.
    val here: () -> Place = { Place(tab, toolPage.takeIf { tab == AppTab.Outils }, audioPage, showTimeline, SettingsStore.state.value.simpleMode) }
    shell.here = here
    SayTakesKept(rhythmVm) { tab == AppTab.Audio && audioPage == 0 }
}

@Composable
@NonRestartableComposable
internal fun SpaceOpening(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    var mixRetaps by shell.mixRetapsState
    val lastSons by shell.lastSonsState
    var guideOpen by shell.guideOpenState
    val trail = shell.trail
    val openLive = shell.openLive
    val go = shell.go
    var toolPage by shell.toolPageState
    val here = shell.here
    // --- as it was in AppRoot()
    val goSpace: (Space) -> Unit = { sp ->
        // Report 0.22.1-5: after an export the Mix stayed on its export card, over the tracks; « Mix » touched
        // again on the Mix brings it back to the top (the faders), as coming back from another space does.
        if (sp == Space.Mix && tab == AppTab.Mixeur) mixRetaps++
        when (sp) {
            Space.Structure -> go(AppTab.Morceau)
            Space.Sons -> go(if (tab in SONS_TABS) tab else lastSons)
            Space.Mix -> go(AppTab.Mixeur)
            Space.Live -> openLive()
            // Plus always opens on its list (C18T-43: a settings page left open came back in its place).
            Space.Plus -> { toolPage = null; go(AppTab.Outils) }
        }
    }
    shell.goSpace = goSpace
    // Audit ultra round 1, n° 25 (seats B b, C c): a tab touched by hand folds the Guide's panel (it stayed over
    // half of « Envoyer », over « Enregistrer » of Ma voix); its bar stays, one touch from it.
    // Tour 9 (D02; seat t9-51, chapter 14 on a tablet): the same for the tuto's panel unfolded to read, while its step asks
    // for a touch: « Mix » touched by hand, the panel stayed over the strips' ▶ (« Je le fais » folds it, the tab did not).
    val tutoTabTouchedState = remember { mutableIntStateOf(0) }
    var tutoTabTouched by tutoTabTouchedState
    shell.tutoTabTouchedState = tutoTabTouchedState
    // CI 1224 (RemixSongEverywhereTest): the notice card lies over the screen's bottom; a tab touched by hand is another
    // screen, and the message said for the last one goes by itself (« part tout seul »). Only by hand: a message said
    // with a jump to another tab (the Remix's import) stays.
    // T17: a tab of the bar starts Retour's trail afresh (the screen of a take that runs stays one Retour away).
    val barTouched: () -> Unit = {
        guideOpen = false; tutoTabTouched++; rhythmVm.dismissNotice()
        trail.bar(here(), rhythmVm.recording.value || rhythmVm.audioRecording.value != null)
    }
    shell.barTouched = barTouched
}

@Composable
@NonRestartableComposable
internal fun SpaceBack(shell: Shell) {
    val simple = shell.simple
    val tab by shell.tabState
    val trail = shell.trail
    val showLive = shell.showLive
    val closeLive = shell.closeLive
    val plusFrom by shell.plusFromState
    val go = shell.go
    var toolPage by shell.toolPageState
    // --- as it was in AppRoot()
    androidx.activity.compose.BackHandler(enabled = showLive) { closeLive() }
    // Lot C07, CMA-80: in Pro, Retour on the Plus space (its list, or Réglages beside it on a tablet)
    // goes back to the screen it was opened from, not to the home screen. Composed before PlusSpace,
    // so a page's own Retour (phone) still wins and goes back to the list first.
    androidx.activity.compose.BackHandler(enabled = !simple && tab == AppTab.Outils) {
        toolPage = null
        trail.toolFrom = null
        go(plusFrom.takeIf { it != AppTab.Outils && it != AppTab.Live } ?: AppTab.Morceau)
    }
}
