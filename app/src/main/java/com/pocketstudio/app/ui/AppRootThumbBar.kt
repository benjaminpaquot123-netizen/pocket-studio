package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import kotlin.math.roundToInt

// The bar at the thumb: when it is shown, its height. Out of AppRoot.kt (lot decoupe-approot).

/** COQUILLE-6, SEA-42 (Pro): « Morceaux » in the thumb's bar, drawn as its other buttons (ThumbBar's ThumbButton). */
@Composable
internal fun ThumbProjectsButton(onClick: () -> Unit) {
    val description = tr("Mes projets")
    androidx.compose.foundation.layout.Column(
        Modifier.widthIn(min = 56.dp).heightIn(min = 48.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(horizontal = 4.dp)
            .testTag("thumb_projects"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Neon.TextPrimary, modifier = Modifier.size(22.dp))
        com.pocketstudio.ui.WholeWordsText(
            tr("Morceaux"), style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, lineHeight = 12.sp), color = Neon.TextSecondary,
            maxLines = 1, minScale = 0.5f, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** What the bars' ↶ and ↷ do now. */
internal class BarHistory(val canUndo: Boolean, val canRedo: Boolean, val undo: () -> Unit, val redo: () -> Unit)

/** T18-11, V2-020: the song's ↶ and ↷ (both bars), or the cut screen's while the last thing done was a cut there. */
@Composable
internal fun barHistory(vm: com.pocketstudio.app.rhythm.RhythmViewModel, context: android.content.Context): BarHistory {
    val songUndo by vm.session.canUndo.collectAsStateWithLifecycle()
    val songRedo by vm.session.canRedo.collectAsStateWithLifecycle()
    // Read so that a gesture on the song is seen here: whose turn it is goes by its last step.
    val project by vm.project.collectAsStateWithLifecycle()
    val hand = com.pocketstudio.app.remix.CutHand
    val (cutUndo, cutRedo) = androidx.compose.runtime.key(project) { hand.undoIsCut() to hand.redoIsCut() }
    return BarHistory(
        canUndo = cutUndo || songUndo,
        canRedo = cutRedo || songRedo,
        undo = {
            if (hand.undo()) com.pocketstudio.app.report.Journal.action("↶ Annuler")
            else hand.songStep { undoAndSay(vm, context, "↶ Annuler") }
        },
        redo = {
            com.pocketstudio.app.report.Journal.action("↷ Rétablir")
            if (!hand.redo()) hand.songStep(vm::redo)
        },
    )
}

/** Tour 12, S-g10: from this window height (dp) up, the notes' grid leaves the thumb's bar where it is (an upright tablet). */
internal const val NOTES_KEEP_THUMB_BAR_DP = 900

/**
 * Below this screen height (dp as the interface draws them) the thumb's bar gives its room to the screen (the top bar
 * then has ▶ le morceau too). Tour 5, chantier 4 (G6): it was 720 dp read at the text's size (the height divided by
 * the font size, on top of Taille's own shrink), so a bigger text took the bar away on a common phone (914 / 1.3 = 703),
 * on a small one and on the Tab A11 upright (934 / 1.3 = 718), the very people who need it most. The text's size no
 * longer counts: only a screen too short for any page keeps the bar off (a 640 dp phone at 130 % is 492 dp).
 * The one exception is the page it was made for, [KEYS_PAGE_THUMB_BAR_DP].
 */
private const val THUMB_BAR_MIN_HEIGHT_DP = 480

/** The thumb's bar's height ([ThumbBar]: its buttons of 48 dp; tour 5, chantier 4: « ▶ le morceau » is one of them, no longer 52 dp). */
internal const val THUMB_BAR_HEIGHT_DP = 48

/**
 * Below this height (dp as the interface draws them) the keys' page (Clavier, Synthé) alone gives the thumb's bar's
 * room to its keys, and the top bar then has ▶ le morceau too. Measured at Taille 130 % (ThumbBarBigTextTest), keys in
 * view with the bar: 115 dp on a 411 x 914 phone (703 dp), 97 on a 400 x 890 (684), 0 on a 360 x 780 (600; 16 without it).
 */
internal const val KEYS_PAGE_THUMB_BAR_DP = 700

/** The thumb's bar is shown: the screen (dp as the interface draws them, whatever the text's size) tall enough for a page above it. */
internal fun thumbBarFits(screenHeightDp: Int): Boolean = screenHeightDp >= THUMB_BAR_MIN_HEIGHT_DP

@Composable
@NonRestartableComposable
internal fun ThumbBarShown(shell: Shell) {
    val tab by shell.tabState
    val landscape = shell.landscape
    val showLive = shell.showLive
    val liveImmersive by shell.liveImmersiveState
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val settingsTakeTheBar by shell.settingsTakeTheBarState
    // --- as it was in AppRoot()
    // The thumb's bar shown (see its place in the bottom bar); relecture tour 1: when it is not, the top bar keeps « Rétablir ».
    // Audit ultra round 2 (n° 11, seat B a: « Jouer » out of the thumb's reach, the bar hidden under the Guide): the Guide's
    // open panel never takes it away; the panel is the bar's height lower instead ([guidePanelHeightDp]).
    // Audit ultra round 2, n° 27 (seat B c, a foldable): on a big, squarish screen the top bar has them all; on the
    // notes, the grid takes that room. Tour 12, S-g10 (seat Ab, 8" tablet held upright): there the grid has room enough,
    // so the bar stays and ↶ does not jump to the top bar as the Notes view opens (« reste au même endroit »).
    val notesTakeTheBar = LocalConfiguration.current.let { it.smallestScreenWidthDp >= 600 && it.screenHeightDp < NOTES_KEEP_THUMB_BAR_DP }
    val thumbBarUp = !landscape && !liveImmersive && !showTimeline && !showLivePads && !showLive &&
        // DIALOG-103 (a foldable): the sound's settings asked from the track's menu too: one transport, in the top bar.
        !(tab == AppTab.Synthe && (com.pocketstudio.app.synth.NotesView.shown || settingsTakeTheBar) && notesTakeTheBar) &&
        thumbBarFits(LocalConfiguration.current.screenHeightDp) &&
        // Tour 5, chantier 4 (G6): the one exception, the keys' page on a short screen (measured, see [KEYS_PAGE_THUMB_BAR_DP]).
        !(tab == AppTab.Synthe && LocalConfiguration.current.screenHeightDp < KEYS_PAGE_THUMB_BAR_DP)
    shell.thumbBarUp = thumbBarUp
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.ThumbBarLine(shell: Shell, guidePill: Boolean) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var showProjects by shell.showProjectsState
    var projectsNewOnly by shell.projectsNewOnlyState
    var tempoSheetOpen by shell.tempoSheetOpenState
    val shareStudio = shell.shareStudio
    val guideVm = shell.guideVm
    val thumbBarUp = shell.thumbBarUp
    val guideActions = shell.guideActions
    val simpleMore = shell.simpleMore
    // --- as it was in AppRoot()
    // Audit ultra round 1 (n° 21): ▶, ↶, ↷, the tempo and Partager / « ⋯ » at the thumb, above the tabs (the top
    // bar keeps them); upright only (lying down the phone is held with two hands) and on a screen tall enough.
    // Audit ultra round 2 (n° 11): under the Guide's open panel too (the panel gives the bar its room).
    if (thumbBarUp) {
        val thumbProject by rhythmVm.project.collectAsStateWithLifecycle()
        val thumbTransport by rhythmVm.transport.collectAsStateWithLifecycle()
        val history = barHistory(rhythmVm, context)
        val thumbRecording by rhythmVm.recording.collectAsStateWithLifecycle()
        val thumbTake by rhythmVm.audioRecording.collectAsStateWithLifecycle()
        val thumbSaving by rhythmVm.takeSaving.collectAsStateWithLifecycle()
        val thumbPerformance by rhythmVm.take.collectAsStateWithLifecycle()
        // As the top bar's: no undo during a take (or while it is written).
        val thumbUndoable = !thumbRecording && thumbTake == null && !thumbSaving && !thumbPerformance.running
        val thumbLoopPart by rhythmVm.loopPart.collectAsStateWithLifecycle()
        // COQUILLE-6, SEA-42 (Pro): « Morceaux » at the thumb, at the bar's start as the top bar's folder is at
        // its start; the other buttons keep their places (a « Morceaux » at the end slid the tempo under them).
        Row(
            Modifier.fillMaxWidth().background(lerp(Neon.Background, Color.Black, 0.06f)).padding(start = if (simple) 0.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        if (!simple) ThumbProjectsButton { projectsNewOnly = false; showProjects = true }
        Box(Modifier.weight(1f)) {
        ThumbBar(
            ThumbBarUi(
                playing = thumbTransport.playing, canUndo = history.canUndo && thumbUndoable, canRedo = history.canRedo && thumbUndoable,
                tempoBpm = thumbProject.tempoBpm.roundToInt(), redoAlways = !simple,
                songPlaying = namedPlays(thumbTransport.playing, thumbLoopPart, thumbProject.song.isNotEmpty(), thumbRecording || thumbTake != null).song,
            ),
            ThumbBarActions(
                undo = history.undo,
                redo = history.redo,
                togglePlay = rhythmVm::toggleWholeSong,
                tempo = { tempoSheetOpen = true },
                more = simpleMore,
                share = shareStudio,
            ),
            guide = if (!guidePill) null else { m ->
                val guideUi by guideVm.ui.collectAsStateWithLifecycle()
                com.pocketstudio.app.guide.GuidePill(guideUi, guideActions.toggle, m)
            },
        )
        }
        }
    }
}
