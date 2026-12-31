package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The doors the tutorial opens in the studio. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun TutoDoors(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    var showShare by shell.showShareState
    var fxChannel by shell.fxChannelState
    val go = shell.go
    var melodyShownFor by shell.melodyShownForState
    var notesRequest by shell.notesRequestState
    var guideSpot by shell.guideSpotState
    val tuto = shell.tuto
    var tutoKeySheet by shell.tutoKeySheetState
    var tutoSpot by shell.tutoSpotState
    var tutoReveal by shell.tutoRevealState
    val guideGo = shell.guideGo
    // --- as it was in AppRoot()
    // T18-14, V2-154 (a phone lying down): on « Clavier » the keys leave the sound's settings no height at all, so « Coupure »
    // was nowhere and « Montre-moi »'s finger never came. The « Notes » page scrolls down to those same settings.
    val lying by androidx.compose.runtime.rememberUpdatedState(androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp && it.screenHeightDp < SHORT_SCREEN_DP })
    LaunchedEffect(tuto) {
        tuto.goes.collect { g ->
            // Tour 11, B2: the tutorial takes the screen somewhere: the Partager sheet over it closes.
            showShare = false
            g.pad?.let(rhythmVm::selectPad)
            g.bar?.let { b -> com.pocketstudio.app.tuto.TutoHints.page = Triple(g.pad ?: rhythmVm.transport.value.selectedPad, b, System.nanoTime()) }
            val simpleNow = SettingsStore.state.value.simpleMode
            when {
                g.keySheet -> tutoKeySheet = true
                g.notes != null -> {
                    melodyShownFor = rhythmVm.projectId
                    rhythmVm.selectTrack(g.notes)
                    notesRequest++
                    go(AppTab.Synthe)
                    // The next dotted note brought into view (and lit), wherever the roll was.
                    com.pocketstudio.app.tuto.TutoHints.focus++
                }
                // An effect or a send: that track's effects box, the send it asks for dotted in it.
                // On the Mix space (tour 11, #116: from Sons, the box opened over the drums' grid).
                g.effects != null -> {
                    com.pocketstudio.app.tuto.TutoHints.send = g.send?.let { g.effects to it }
                    go(AppTab.Mixeur)
                    fxChannel = g.effects
                }
                // The sound's settings (« Coupure »…) of that track, not its ready-made sounds; the knobs the step
                // names ringed (testers, lot « tuto 4 »: « Glissé » was five scrolls down, behind « Réglages avancés »).
                g.settings != null -> {
                    melodyShownFor = rhythmVm.projectId
                    rhythmVm.selectTrack(g.settings)
                    com.pocketstudio.app.tuto.TutoHints.knobs = g.knobs.toSet()
                    go(AppTab.Synthe)
                    if (lying) notesRequest++
                    val ids = g.knobs.map { "synth_knob_$it" } + SYNTH_SETTINGS_SPOT
                    if (g.spot) tutoSpot = ids else tutoReveal = RevealAsk(ids)
                }
                // The fader of the track the step names: the Mode simple's « Mix », else the console's strip with its
                // name (testers, lot « tuto 4 »: the first strip, the drums', was ringed for the « Accords »).
                g.strip != null -> {
                    com.pocketstudio.app.tuto.TutoHints.strip = g.strip
                    com.pocketstudio.app.tuto.TutoHints.stripAsked++
                    go(AppTab.Mixeur)
                    val ids = listOf(if (simpleNow) "mix_strip_${g.strip}" else "console_strip_${g.strip}")
                    if (g.spot) tutoSpot = ids else tutoReveal = RevealAsk(ids)
                }
                g.open != null -> {
                    // F01 (TUTOB-22): the 303's step opens its screen (the line written there), not only its sounds.
                    guideGo(com.pocketstudio.app.guide.GuideNav.tutoGo(g.open, rhythmVm.project.value, simpleNow))
                    // No card to close (owner: « Le Guide t'attend… » + « Compris » each time): a ring that goes by itself.
                    val lit = tutoPlaceFor(guideSpot, tuto.ui.value?.current?.check)?.let { listOfNotNull(g.within) + it }
                    guideSpot = null
                    if (g.spot) tutoSpot = lit else tutoReveal = lit?.let(::RevealAsk)
                }
            }
        }
    }
}

/** Lying down under this height (dp), the synth's keys take all the room of the page (a phone, not a tablet). */
private const val SHORT_SCREEN_DP = 480
