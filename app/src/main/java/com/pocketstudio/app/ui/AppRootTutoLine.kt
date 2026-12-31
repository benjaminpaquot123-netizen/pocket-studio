package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.flow.map

// The tutorial's panel, above the bars. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ColumnScope.TutoLine(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val spots = shell.spots
    val landscape = shell.landscape
    val showLive = shell.showLive
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val tuto = shell.tuto
    val tutoPacks by shell.tutoPacksState
    var tutoKitAsked by shell.tutoKitAskedState
    val tutoKitOffer = shell.tutoKitOffer
    var tutoKitFailed by shell.tutoKitFailedState
    var tutoKitPacks by shell.tutoKitPacksState
    val tutoKitLoad = shell.tutoKitLoad
    val tutoKitHeld = shell.tutoKitHeld
    val tutoKitBar = shell.tutoKitBar
    val restartTuto = shell.restartTuto
    val tutoUi by shell.tutoUiState
    var tutoChapters by shell.tutoChaptersState
    val tutoProject = shell.tutoProject
    val guideAsked = shell.guideAsked
    val guideShown = shell.guideShown
    val tutoTopEnd by shell.tutoTopEndState
    var tutoPanelEnd by shell.tutoPanelEndState
    // --- as it was in AppRoot()
    // Le Guide: its bar, or its panel (a third of a phone's height, half a tablet's). It
    // keeps quiet during a take, on the Live page and on the keyboard lying down, where
    // every dp of height is a key's (§3.1: it is quiet while the keys are played).
    // « Tuto de A à Z »: its panel takes the Guide's place while it runs.
    val tutoNow = tutoUi
    if (guideAsked && guideShown) {
        // N1: the Guide asked for by name has the tutorial's line until it is folded.
    } else if (tutoNow != null && !showLive && !showLivePads && !showTimeline) {
        val tutoProject by rhythmVm.project.collectAsStateWithLifecycle()
        val tutoTransport by rhythmVm.transport.collectAsStateWithLifecycle()
        // « Écouter ton résultat »: only once there is something of the user's to hear.
        val mine = tutoProject.drums.lanes.any { it.hits.isNotEmpty() } || tutoProject.track(0).notes.notes.isNotEmpty() ||
            tutoProject.tracks.any { it.notes.notes.isNotEmpty() }
        val mineFirst = tutoNow.current.listening && com.pocketstudio.app.tuto.TutoController.mineFor(tutoNow.current, tutoProject)
        // Socle 2: « Télécharger le kit <style> (taille) » / « Plus tard », while the style's pack is not on the phone;
        // « Mettre ces sons » / « Plus tard » when it is but the course is under way (never put in silence).
        val kitTarget = com.pocketstudio.model.tuto.TutoTarget.of(tutoNow.progress.style)
        val kitMissing = (tutoKitOffer as? com.pocketstudio.model.tuto.TutoKit.Offer.Download)?.missing.orEmpty()
        val kitLoading = kitMissing.mapNotNull { tutoPacks.downloading[it.id] }
        // Audit ultra round 3, n° 28 (third time; rounds 1 and 2 put a 1 s guard on it): the card came with the
        // catalogue while the user read and took the panel's place; the touch meant for « Lire la suite » or
        // « Écouter l'exemple » seconds later landed on it. It is now a block at the end of the step's words,
        // inside the panel: the panel, its words and its buttons never move or go away for it.
        val kitCard = kitTarget != null && (kitMissing.isNotEmpty() || tutoKitOffer == com.pocketstudio.model.tuto.TutoKit.Offer.Ask || tutoKitFailed || tutoKitHeld)
        val kitBlock: (@Composable () -> Unit)? = if (!kitCard) null else { {
            val loading = kitLoading
            val bar = tutoKitBar ?: if (loading.isEmpty()) null else loading.sum() / kitMissing.size
            com.pocketstudio.app.tuto.TutoKitCard(
                style = com.pocketstudio.app.tuto.tutoText(kitTarget.style.name),
                size = tr("%d Mo", ((kitMissing.sumOf { it.sizeBytes } + 500_000) / 1_000_000).coerceAtLeast(1)),
                progress = bar,
                error = if (tutoKitFailed) tr("Le kit n'a pas pu se charger : le tuto garde les sons intégrés.") else withoutQueue(tutoPacks.message)?.takeIf { bar == null },
                download = {
                    if (tutoKitFailed) {
                        tutoKitLoad(kitTarget)
                    } else {
                        tutoKitAsked = true
                        tutoKitPacks = kitMissing.map { it.id }
                        kitMissing.forEach { libraryVm.downloadPack(it.id) }
                    }
                },
                later = { tutoKitPacks = emptyList(); if (tutoKitFailed) tutoKitFailed = false else tuto.setKit(com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN) },
                onPhone = kitMissing.isEmpty() && !tutoKitHeld,
            )
        } }
        PlusFoldsTuto(shell, tutoTopEnd)
        com.pocketstudio.app.tuto.TutoPanel(
            tutoNow, tuto.canShow(),
            com.pocketstudio.app.tuto.TutoActions(
                listen = tuto::listen, doIt = tuto::doIt, showMe = { tuto.showMe() }, stopDemo = tuto::stopDemo,
                // « Créer la piste Basse » brings another screen: the guard is armed at once, at the touch that
                // did it (armed by the tab's change only, it came more than CAUSE_MS after the touch on the bench
                // in round 1's integration, and Lucas's second touch wrote a note again).
                need = { tuto.fulfilNeed(); DoubleTouchGuard.screenChanged(android.os.SystemClock.uptimeMillis()) },
                markDone = tuto::markDone,
                toggle = tuto::toggleOpen, next = tuto::next, previous = tuto::previous,
                chapters = { tutoChapters = true }, quit = tuto::quit, restart = restartTuto,
                playMine = {
                    tuto.stopListening()
                    if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay()
                },
                goTo = { c, i -> tuto.goTo(c, i) }, leaveEnd = tuto::leaveEnd,
            ),
            // n° 19: what the panel covers; a control revealed goes above it.
            modifier = (if (landscape) Modifier.navigationBarsPadding() else Modifier)
                .onGloballyPositioned {
                    spots.coverTop = it.boundsInWindow().top
                    com.pocketstudio.app.tuto.TutoHints.panelTop = spots.coverTop
                    tutoPanelEnd = it.boundsInWindow().bottom
                },
            ceiling = with(androidx.compose.ui.platform.LocalDensity.current) {
                if (tutoPanelEnd <= tutoTopEnd) androidx.compose.ui.unit.Dp.Infinity
                else (tutoPanelEnd - tutoTopEnd).toDp() - com.pocketstudio.app.tuto.TUTO_SCREEN_LEAST * fontScale.coerceIn(1f, 2f)
            },
            // Tour 9, T24: unfolded, the panel stays under the top bar (its tempo chip).
            room = with(androidx.compose.ui.platform.LocalDensity.current) {
                if (tutoPanelEnd <= tutoTopEnd) androidx.compose.ui.unit.Dp.Infinity else (tutoPanelEnd - tutoTopEnd).toDp()
            },
            map = remember(tutoNow.progress.style) { com.pocketstudio.app.tuto.tutoMap(tutoNow.progress.style) },
            mine = mine, minePlaying = tutoTransport.playing, mineFirst = mineFirst,
            kit = kitBlock,
            // Tour 11, P055: « Plus tard » touched, the pads keep the app's sounds: the ready step says so.
            kitAway = kitTarget != null && com.pocketstudio.model.tuto.TutoKit.away(
                kitTarget, tutoNow.progress, (tutoPacks.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs,
            ),
            // n° 29 (round 3): each pad the step names, by the name its pad shows.
            names = { com.pocketstudio.app.tuto.tutoPadNames(it, tutoProject) },
        )
    } else if (tuto.resumable && !showLive && !showLivePads && !showTimeline && !com.pocketstudio.app.remix.cutOnScreen.value) {
        AcidWhere(tuto.saved?.style, tutoProject, simple = shell.simple)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // Tour 9 F019: a tutorial finished has nothing to resume (« Recommencer » only).
            if (!com.pocketstudio.app.tuto.tutoCourseFinished(tuto.saved)) TextButton(onClick = tuto::resume, modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("tuto_resume")) {
                Text(tr("Reprendre le tuto"), color = Neon.Cyan)
            }
            TextButton(onClick = restartTuto, modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("tuto_restart_quit")) {
                Text(com.pocketstudio.app.tuto.restartTutoLabel(), color = Neon.TextSecondary)
            }
        }
    }
}

/**
 * Lot T18-14, V2-097: « Acid 303 » is among the sounds as long as an acid course runs; the course quit before its line is
 * written, the chip goes (no song without a 303 shows it) without a word. The way back to it, until the 303 plays.
 */
@Composable
private fun AcidWhere(style: String?, project: com.pocketstudio.model.Project, simple: Boolean) {
    val acid = remember(style) {
        style?.let { com.pocketstudio.model.tuto.TutoCourse.of(it) }?.chapters.orEmpty().any { c -> c.steps.any { "acid" in it.check } }
    }
    if (!acid || acidPlays(project)) return
    Text(
        tr("L'Acid 303 t'attend dans « %s » : touche « + Piste », puis « Acid 303 ».", if (simple) tr("Clavier") else tr("Sons")),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).testTag("tuto_acid_where"),
    )
}

/**
 * REP-TUTO-6: in big letters on a small phone the unfolded panel left the « + » page a strip, with no tile in it. The app
 * folds it as the page opens on its list ([com.pocketstudio.app.tuto.TutoController.foldForScreen]: not the user's own
 * fold), once: unfolded there by hand, it stays unfolded.
 */
@Composable
private fun PlusFoldsTuto(shell: Shell, topEnd: Float) {
    val tab by shell.tabState
    val page by shell.toolPageState
    val listOpen = tab == AppTab.Outils && page == null
    val least = with(LocalDensity.current) { (com.pocketstudio.app.tuto.TUTO_SCREEN_LEAST * fontScale.coerceIn(1f, 2f)).toPx() }
    val end by androidx.compose.runtime.rememberUpdatedState(topEnd)
    androidx.compose.runtime.LaunchedEffect(listOpen) {
        if (!listOpen) return@LaunchedEffect
        // The panel and the bars take their places first.
        repeat(2) { androidx.compose.runtime.withFrameNanos { } }
        if (shell.spots.coverTop - end < least) shell.tuto.foldForScreen()
    }
}
