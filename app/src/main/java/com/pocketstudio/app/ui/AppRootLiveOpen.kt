package com.pocketstudio.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.flow.first

// The Live opened and closed. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun LiveState(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    var tab by shell.tabState
    // --- as it was in AppRoot()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    shell.landscape = landscape
    // Phase 36: the Live page is a space of its own (the bottom bar stays; its own bar replaces the
    // app's). It goes back to where it was opened from.
    val showLive = tab == AppTab.Live
    shell.showLive = showLive
    val liveFromState = rememberSaveable { mutableStateOf(AppTab.Morceau) }
    var liveFrom by liveFromState
    shell.liveFromState = liveFromState
    val liveImmersiveState = remember { mutableStateOf(false) }
    var liveImmersive by liveImmersiveState
    shell.liveImmersiveState = liveImmersiveState
    // The Live page's panel shown (Effets, Acide, Pads, Notes): a MIDI controller follows it.
    val liveTabState = rememberSaveable { mutableStateOf("Effets") }
    var liveTab by liveTabState
    shell.liveTabState = liveTabState
    LaunchedEffect(showLive) { if (!showLive) liveImmersive = false }
    // Lot C07/C08, LP-33: the Live page opened from Pad Live (« Plus » › Briques): its Retour goes back to Pad Live.
    val liveFromPadLiveState = rememberSaveable(key = "live_from_pad_live") { mutableStateOf(false) }
    var liveFromPadLive by liveFromPadLiveState
    shell.liveFromPadLiveState = liveFromPadLiveState
    // Any way off the Live page (not only Retour or the bottom bar) ends it: a later Live page is not Pad Live's.
    LaunchedEffect(showLive) { if (!showLive) liveFromPadLive = false }
    val openLive: () -> Unit = { if (tab != AppTab.Live) liveFrom = tab; liveFromPadLive = false; tab = AppTab.Live }
    shell.openLive = openLive
    // The live pad being set up (Morceau and the Live page's Pads share it).
    val liveEditingState = rememberSaveable { mutableStateOf<Int?>(null) }
    var liveEditing by liveEditingState
    shell.liveEditingState = liveEditingState
    // T18-13, V2-047: a pad's panel left open goes with its page: « Aller aux pads » came back later to a grid under it.
    // Morceau and the Live hand theirs to each other (a piece placed from the song opens the panel of its pad).
    val panelTabState = rememberSaveable(key = "live_editing_tab") { mutableStateOf(tab) }
    LaunchedEffect(tab) {
        val left = panelTabState.value
        panelTabState.value = tab
        if (left != tab && (left == AppTab.Live || (left == AppTab.Morceau && tab != AppTab.Live))) liveEditing = null
    }
    // Leaving the Live page: the « Morceau écrit » line goes with it (its Annuler would come back
    // later, after other changes), and nothing set there stays on unseen (the Montée, what the
    // lock kept). During a take the page asks first (LiveScreen's own Back). A rotation keeps all.
    // Pad Live (n° 25, lot B1): the home screen's card, its « Live » project on the whole screen;
    // [padLiveWelcome]: just opened from the card, its first hit sounds once.
    val showPadLiveState = rememberSaveable(key = "pad_live") { mutableStateOf(false) }
    var showPadLive by showPadLiveState
    shell.showPadLiveState = showPadLiveState
    val closeLive = {
        rhythmVm.leaveLive(); rhythmVm.dismissPerformance(); tab = liveFrom.takeIf { it != AppTab.Live } ?: AppTab.Morceau
        // LP-33: back to Pad Live when it opened the page (and its « Live » project is still the one open).
        if (liveFromPadLive && rhythmVm.project.value.padLive.home) showPadLive = true
        liveFromPadLive = false
    }
    shell.closeLive = closeLive
}
