package com.pocketstudio.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.only
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Le Guide as it runs: its ears, its place, when it is shown. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun GuideState(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val navSettings by shell.navSettingsState
    val simple = shell.simple
    val learn = shell.learn
    // --- as it was in AppRoot()
    // Le Guide (docs/PLAN-GUIDE.md G2): its bar above the spaces, its panel opened from it (never
    // over what is edited: it takes its own room), « Voir le réglage » lighting the control.
    val guideVm = rhythmVm.guide
    shell.guideVm = guideVm
    LaunchedEffect(guideVm, simple) { guideVm.setSimple(simple) }
    // Tour 6, G2: a new language writes the Guide's step again (it stayed in the old one until the song changed).
    LaunchedEffect(guideVm, navSettings.language) { guideVm.setLanguage(navSettings.language) }
    val guideSelectedState = rememberSaveable { mutableStateOf<String?>(null) }
    shell.guideSelectedState = guideSelectedState
    var guideSelected by guideSelectedState
    val guideNoticeState = remember { mutableStateOf<String?>(null) }
    shell.guideNoticeState = guideNoticeState
    var guideNotice by guideNoticeState
    // The controls « Voir le réglage » lights, the first one on the screen (null: none).
    val guideSpotState = remember { mutableStateOf<List<String>?>(null) }
    var guideSpot by guideSpotState
    shell.guideSpotState = guideSpotState
    // The Scaffold's bottom bars' height (the Guide's bar, the thumb's): « Voir le réglage »'s bubble stays above them.
    val bottomBarPxState = remember { mutableIntStateOf(0) }
    var bottomBarPx by bottomBarPxState
    shell.bottomBarPxState = bottomBarPxState
    // CMA-104: the Guide led to the keys (« Ouvrir le clavier »): lying down there, its bar stays, the bubble names it.
    val guideLedToKeysState = remember { mutableStateOf(false) }
    var guideLedToKeys by guideLedToKeysState
    shell.guideLedToKeysState = guideLedToKeysState
    // Audit final: a pad's sheet the Guide asks for (the Rythme tab opens it, then forgets the request).
    val guidePadState = remember { mutableStateOf<Int?>(null) }
    var guidePad by guidePadState
    shell.guidePadState = guidePadState
    val guideScope = rememberCoroutineScope()
    val guideListen = remember(rhythmVm) {
        com.pocketstudio.app.guide.GuideListen(
            guideScope, project = { rhythmVm.project.value }, render = rhythmVm::renderGuideAB,
            player = com.pocketstudio.app.guide.EnginePcmPlayer(guideScope),
            pauseMusic = { if (rhythmVm.transport.value.playing) rhythmVm.togglePlay() },
            check = rhythmVm::renderGuideCheck,
        )
    }
    shell.guideListen = guideListen
    // G4: « À côté d'un morceau que tu aimes »: an audio file picked, then heard at the song's loudness.
    val guideReferenceState = rhythmVm.guideReference.collectAsStateWithLifecycle()
    val guideReference by guideReferenceState
    shell.guideReferenceState = guideReferenceState
    val guideReferenceForState = remember { mutableStateOf<Pair<String, String>?>(null) }
    var guideReferenceFor by guideReferenceForState
    shell.guideReferenceForState = guideReferenceForState
    val pickGuideReference = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val then = guideReferenceFor
        guideReferenceFor = null
        if (uri != null) guideScope.launch {
            if (!rhythmVm.loadGuideReference(uri)) guideNotice = tr("Ce fichier ne se lit pas : choisis un autre morceau (MP3, M4A, WAV…).")
            else if (then != null) guideListen.toggle(then.first, then.second)
        }
    }
    shell.pickGuideReference = pickGuideReference
    val guideListenOrPick: (String, String) -> Unit = { card, option ->
        val p = rhythmVm.project.value
        val action = com.pocketstudio.model.guide.GuideActions.cardOf(p, card)?.let { com.pocketstudio.model.guide.GuideActions.optionOf(p, it, option) }?.action
        if (action?.type == com.pocketstudio.model.guide.GuideAction.LISTEN && action.name == "reference" && rhythmVm.guideReference.value == null) {
            guideListen.stop()
            guideReferenceFor = card to option
            runCatching { pickGuideReference.launch(arrayOf("audio/*")) }
        } else {
            learn.stop()  // G5 review: one sound at a time (the word's example, or « Sans / Avec »)
            guideListen.toggle(card, option)
        }
    }
    shell.guideListenOrPick = guideListenOrPick
    DisposableEffect(guideListen) { onDispose { guideListen.stop() } }
}

@Composable
@NonRestartableComposable
internal fun GuidePlaces(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    var guideOpen by shell.guideOpenState
    var guideOverTuto by shell.guideOverTutoState
    val landscape = shell.landscape
    val showLive = shell.showLive
    val liveImmersive by shell.liveImmersiveState
    val toolPage by shell.toolPageState
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val learn = shell.learn
    val guideVm = shell.guideVm
    val guideLedToKeys by shell.guideLedToKeysState
    val guideListen = shell.guideListen
    val tuto = shell.tuto
    val tutoUi by shell.tutoUiState
    // --- as it was in AppRoot()
    // G4 review: a measure running stops with the panel (and when the music starts, below).
    LaunchedEffect(guideOpen) { if (!guideOpen) { guideListen.stop(); learn.stop(); guideVm.cancelMeasure(); guideOverTuto = false } }
    // Tour 6, G1 (seat A a #16: the Guide open, the thumb's « ⋮ Plus » touched, the Plus page came up under the panel):
    // the panel folds when the user goes to another screen himself (a tab, Plus, a page of Plus); its bar stays, one
    // touch from the card. The Guide's own « Voir le réglage » is not that: [guideGo] says where the panel now is.
    val guidePlace = tab to toolPage
    val guideOpenedOnState = remember { mutableStateOf<Pair<AppTab, ToolPage?>?>(null) }
    var guideOpenedOn by guideOpenedOnState
    shell.guideOpenedOnState = guideOpenedOnState
    LaunchedEffect(guideOpen, guidePlace) {
        when {
            !guideOpen -> guideOpenedOn = null
            guideOpenedOn == null -> guideOpenedOn = guidePlace
            guideOpenedOn != guidePlace -> guideOpen = false
        }
    }
    // Tour 6, T13 (seat D a #99: « Reprendre le tuto » and the Guide's bar, two guides under one page): while a
    // tutorial runs or waits to be resumed the Guide stays away, unless it was asked for by name ([guideOverTuto]).
    val tutoHoldsTheLine = tutoUi != null || tuto.resumable
    shell.tutoHoldsTheLine = tutoHoldsTheLine
    val guideAsked = guideOverTuto && guideOpen
    shell.guideAsked = guideAsked
    val guideFree = !tutoHoldsTheLine || guideAsked
    // G2 review: the « Sans / Avec » never plays under a take, the Live page or the song started (the
    // panel only hides there, it stays open).
    val guideQuietRecState = rhythmVm.recording.collectAsStateWithLifecycle()
    val guideQuietRec by guideQuietRecState
    shell.guideQuietRecState = guideQuietRecState
    // Revue neuve (MOYEN 7): only whether a take runs and the song plays (the take's level comes every
    // 50 ms, the transport often): the whole app is not recomposed for them.
    val guideQuietTakingState = remember(rhythmVm) { rhythmVm.audioRecording.map { it != null }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.audioRecording.value != null)
    val guideQuietTaking by guideQuietTakingState
    shell.guideQuietTakingState = guideQuietTakingState
    val guideQuietPlayingState = remember(rhythmVm) { rhythmVm.transport.map { it.playing }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.transport.value.playing)
    val guideQuietPlaying by guideQuietPlayingState
    shell.guideQuietPlayingState = guideQuietPlayingState
    // Le Guide keeps quiet during a take, on the Live page and on the keyboard lying down, where every dp is a key's
    // (§3.1); lying down, its panel opens on the side ([guideSide]).
    // Tour 6, G1 (seat F b #10, the 130 % seats): upright on a short screen the keys' page gives the Guide's folded bar's
    // line to its keys, as it does the thumb's bar's ([KEYS_PAGE_THUMB_BAR_DP]: 16 dp of keys in view on a 360 x 780
    // phone at 130 %, 64 without the bar). Never by the clock: a bar that left by itself seconds later (while the
    // « Voir le réglage » card pointed at it, first try) gave the page a height that moved the keys under the finger.
    val keysTakeGuideLine = tab == AppTab.Synthe && !com.pocketstudio.app.synth.NotesView.shown && !guideOpen &&
        LocalConfiguration.current.screenHeightDp < KEYS_PAGE_THUMB_BAR_DP
    val guideShown = !showLive && !liveImmersive && !showTimeline && !showLivePads && !guideQuietRec && !guideQuietTaking && !(landscape && tab == AppTab.Synthe && !guideLedToKeys) &&
        !(keysTakeGuideLine && !guideLedToKeys) && guideFree
    shell.guideShown = guideShown
    val guideSide = guideShown && guideOpen && landscape
    shell.guideSide = guideSide
}

@Composable
@NonRestartableComposable
internal fun GuideFolds(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    val showLive = shell.showLive
    val learn = shell.learn
    val guideVm = shell.guideVm
    var guideLedToKeys by shell.guideLedToKeysState
    val guideListen = shell.guideListen
    val guideQuietRec by shell.guideQuietRecState
    val guideQuietTaking by shell.guideQuietTakingState
    val guideQuietPlaying by shell.guideQuietPlayingState
    // --- as it was in AppRoot()
    LaunchedEffect(guideQuietRec, guideQuietTaking, showLive, guideQuietPlaying) {
        if (guideQuietRec || guideQuietTaking || showLive || guideQuietPlaying) {
            guideListen.stop()
            learn.stop()
            guideVm.cancelMeasure()
        }
        // G5 review: the song just made has been heard (the top ▶ too): « Ton morceau est prêt » is decided,
        // the Guide no longer opens on it by itself.
        if (guideQuietPlaying && com.pocketstudio.model.guide.GuideStart.welcomeCard(rhythmVm.project.value) == com.pocketstudio.model.guide.GuideStart.READY) {
            guideVm.markDone(com.pocketstudio.model.guide.GuideStart.READY, "drop")
        }
    }
    LaunchedEffect(tab) { if (tab != AppTab.Synthe) guideLedToKeys = false }
}

@Composable
@NonRestartableComposable
internal fun GuideWords(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val guideVm = shell.guideVm
    var guideNotice by shell.guideNoticeState
    val guideGo = shell.guideGo
    // --- as it was in AppRoot()
    LaunchedEffect(guideVm) {
        guideVm.opens.collect { o -> guideGo(com.pocketstudio.app.guide.GuideNav.go(o, rhythmVm.project.value, SettingsStore.state.value.simpleMode)) }
    }
    LaunchedEffect(guideVm) { guideVm.notices.collect { guideNotice = it } }
}

@Composable
@NonRestartableComposable
internal fun GuideActs(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val guideOpenState = shell.guideOpenState
    val trackSheetKeyState = shell.trackSheetKeyState
    val learn = shell.learn
    val guideSelectedState = shell.guideSelectedState
    val guideNoticeState = shell.guideNoticeState
    val guideListen = shell.guideListen
    var guideReferenceFor by shell.guideReferenceForState
    val pickGuideReference = shell.pickGuideReference
    val guideListenOrPick = shell.guideListenOrPick
    // --- as it was in AppRoot()
    val guideActions = guidePanelActions(
        rhythmVm, learn, guideListen, guideOpenState, guideNoticeState, guideSelectedState, trackSheetKeyState, guideListenOrPick,
    ) { guideReferenceFor = null; runCatching { pickGuideReference.launch(arrayOf("audio/*")) } }
    shell.guideActions = guideActions
    val aloneNow by rhythmVm.alone.collectAsStateWithLifecycle()
    val aloneCard = aloneNow?.from?.takeIf { it.startsWith("card:") }?.removePrefix("card:")
    shell.aloneCard = aloneCard
}
