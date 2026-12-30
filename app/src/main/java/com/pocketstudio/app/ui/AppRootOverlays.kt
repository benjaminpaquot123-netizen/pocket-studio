package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// What is laid over the pages: the labels of « ? », the tutorial's finger, Le Guide's bubble. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun BoxScope.LabelsOver(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val reportBug = shell.reportBug
    val tab by shell.tabState
    var helpLabels by shell.helpLabelsState
    val spots = shell.spots
    val guideOpen by shell.guideOpenState
    val showProjects by shell.showProjectsState
    val asks = shell.asks
    var audioShown by shell.audioShownState
    val here = shell.here
    val showLivePads by shell.showLivePadsState
    var guideSpot by shell.guideSpotState
    val bottomBarPx by shell.bottomBarPxState
    val tutoSpot by shell.tutoSpotState
    val tutoPlace by shell.tutoPlaceState
    val tutoUi by shell.tutoUiState
    val sheetOver = shell.sheetOver
    // --- as it was in AppRoot()
    // Phase 36: « ? qui étiquette l'écran » over the screen, and « Voir le réglage » pointing at a control.
    if (helpLabels && !showProjects) {
        // T17-79: here, over the pages' own Retour: it hides the labels, the page stays.
        androidx.activity.compose.BackHandler(enabled = !sheetOver) { helpLabels = false }
        com.pocketstudio.app.learn.HelpLabelsOverlay(spots, hide = { helpLabels = false }, reportBug = { reportBug("étiquettes « ? »") })
    } else if (tutoUi?.demo == com.pocketstudio.app.tuto.TutoDemoPhase.SHOWING && !showProjects) {
        // n° 20: a finger on each gesture of « Montre-moi », the grid's very cell when it is one.
        val fingerOn = if (tutoUi?.gestureCell != null) listOf("step_cells") else tutoPlace.takeIf { it.first == tutoUi?.current?.id }?.second.orEmpty()
        com.pocketstudio.app.learn.SpotFingerOverlay(spots, fingerOn, tutoUi?.gesture ?: 0, tutoUi?.gestureCell, rhythmVm.project.value.stepsPerBar, tutoUi?.gestureDrag)
    } else if (tutoSpot != null && !showProjects) {
        com.pocketstudio.app.learn.SpotRingOverlay(spots, tutoSpot.orEmpty())
    } else if (guideSpot != null && !showProjects) {
        // « Voir le réglage »: the control lit for a while, and a word of what it is for until « Compris ».
        // L31-GUIDE-1, TUTOA-46 (TalkBack): the dimming is decoration, out of the reading; it was a page over the screen,
        // and only the bubble was read, never the lit button nor « Annuler ». The bubble is drawn beside it, above the bars it
        // names (it sat on the Guide's folded bar), in a room the page leaves it (C18T-43: it lay on « Nouvelle prise »).
        GuideVeil(spots, guideSpot.orEmpty())
        GuideBubblePlace(
            asks, bottomBarPx, spots, guideSpot.orEmpty(), page = Triple(here(), guideOpen, showLivePads),
            // The voice's page has no lit control: its first track's card comes in sight, with its buttons.
            reveal = { if (tab == AppTab.Audio) audioShown = rhythmVm.project.value.audioTracks.firstOrNull()?.id },
        ) { guideSpot = null }
    }
}
