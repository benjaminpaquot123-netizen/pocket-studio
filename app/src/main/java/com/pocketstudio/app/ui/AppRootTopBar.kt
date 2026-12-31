package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.report.forUser
import com.pocketstudio.app.report.isStorageFull
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The top bar's words: what ● records, the part shown, which ▶ plays. Out of AppRoot.kt (lot decoupe-approot).

/** The tabs with their own record bar (« ● Enregistrer », then the take's card). */
internal val RECORD_BAR_TABS = setOf(AppTab.Rythme, AppTab.Acide, AppTab.Synthe)

/**
 * What the top bar's ● says it records on [tab] (audit ultra round 1, n° 30): the microphone, or « ask »
 * (round 2, n° 21: on Rythme, the Clavier and the 303 too, the microphone among the choices).
 */
@Suppress("UNUSED_PARAMETER")
private fun recordLabelOf(tab: AppTab, mic: Boolean, recording: Boolean): String =
    com.pocketstudio.app.record.recordLabelFor(null, mic, recording)

/** What the top bar's ● records on [tab] (outside the Audio tab, where it is the microphone's). */
fun takeSourceOf(tab: AppTab): com.pocketstudio.app.record.TakeSource = when (tab) {
    AppTab.Synthe -> com.pocketstudio.app.record.TakeSource.KEYS
    AppTab.Acide -> com.pocketstudio.app.record.TakeSource.ACID
    else -> com.pocketstudio.app.record.TakeSource.PADS
}

/** The tabs that edit one scene: the top bar shows which, and picks another. */
private val SCENE_TABS = setOf(AppTab.Rythme, AppTab.Acide, AppTab.Synthe)

/** The lines under the top bar keep clear of a side navigation bar and the camera hole (lying down). */
internal val SIDE_INSETS: androidx.compose.foundation.layout.WindowInsets
    @Composable get() = androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)

/** The top bar's scene chip: every scene of the session by its title, the one edited, the empty ones. */
internal fun sceneChip(p: Project): SceneChipUi {
    val all = p.allScenes
    val count = maxOf(all.size, p.scene + 1).coerceAtMost(Scene.MAX)
    return SceneChipUi(
        current = p.scene,
        titles = List(count) { p.sceneTitle(it) },
        empty = (0 until count).filter { all.getOrNull(it)?.isEmpty != false }.toSet(),
    )
}

/** Which named ▶ shows ■ (tour 5, chantier 4): [part] « ▶ cette partie », [song] « ▶ le morceau ». */
internal data class NamedPlays(val part: Boolean, val song: Boolean)

/** Playing, the part looped ([loopPart]) or the song; without a song, the part is all there is to play: both show ■; so do both during a take ([takeOn]), which either stops. */
internal fun namedPlays(playing: Boolean, loopPart: Boolean, hasSong: Boolean, takeOn: Boolean = false) =
    NamedPlays(part = playing && (loopPart || !hasSong || takeOn), song = playing && (!loopPart || !hasSong || takeOn))

@Composable
@NonRestartableComposable
internal fun SimpleMore(shell: Shell) {
    val simple = shell.simple
    val tab by shell.tabState
    val trail = shell.trail
    var plusFrom by shell.plusFromState
    val go = shell.go
    var toolPage by shell.toolPageState
    // --- as it was in AppRoot()
    // Mode simple: « Partager » is a tab; the rest of the app on the Plus page, the same as Pro's (tour 5, chantier 5, G15:
    // a menu of twelve bare lines without the Recette before), from the top bar's ⋮ and the thumb's « Plus » (n° 21).
    val simpleMore: (() -> Unit)? = if (!simple) null else ({
        if (tab != AppTab.Outils) plusFrom = tab
        toolPage = null
        trail.toolFrom = null
        go(AppTab.Outils)
    })
    shell.simpleMore = simpleMore
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.TopRow(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val tab by shell.tabState
    var showProjects by shell.showProjectsState
    var renamingProject by shell.renamingProjectState
    val shareStudio = shell.shareStudio
    val saveError by shell.saveErrorState
    var recordChoice by shell.recordChoiceState
    val audioPage by shell.audioPageState
    val landscape = shell.landscape
    val startMicTake = shell.startMicTake
    var modeSwitchOpen by shell.modeSwitchOpenState
    val thumbBarUp = shell.thumbBarUp
    val simpleMore = shell.simpleMore
    var topRowHeight by shell.topRowHeightState
    // --- as it was in AppRoot()
    val topProject by rhythmVm.project.collectAsStateWithLifecycle()
    val topTransport by rhythmVm.transport.collectAsStateWithLifecycle()
    val history = barHistory(rhythmVm, context)
    val making by com.pocketstudio.app.export.ExportRun.state.collectAsStateWithLifecycle()
    val topRecording by rhythmVm.recording.collectAsStateWithLifecycle()
    val topRecordInto by rhythmVm.recordInto.collectAsStateWithLifecycle()
    val topTake by rhythmVm.audioRecording.collectAsStateWithLifecycle()
    val topSaving by rhythmVm.takeSaving.collectAsStateWithLifecycle()
    val topPerformance by rhythmVm.take.collectAsStateWithLifecycle()
    // No undo during a take (or while it is written): it could remove the track it goes to;
    // a performance on the Live page undoes in one step once written.
    val undoable = !topRecording && topTake == null && !topSaving && !topPerformance.running
    // "✓ Enregistré" only once nothing waits to be written.
    val topUnsaved by rhythmVm.session.unsaved.collectAsStateWithLifecycle()
    // On the Audio tracks screen (or during a take) the ● is the microphone's.
    val micMode = (tab == AppTab.Audio && audioPage == 0) || topTake != null
    // Tour 5, chantier 4 (2B): which of the two ▶ shows ■, « ▶ cette partie » (the part looped) or « ▶ le morceau ».
    val topLoopPart by rhythmVm.loopPart.collectAsStateWithLifecycle()
    val plays = namedPlays(topTransport.playing, topLoopPart, topProject.song.isNotEmpty(), topRecording || topTake != null)
    Box(Modifier.onSizeChanged { topRowHeight = it.height }) {
    TopBar(
        TopBarUi(
            com.pocketstudio.model.DefaultNames.shown(topProject.name), topTransport.playing, history.canUndo && undoable, history.canRedo && undoable, topRecording || topTake != null,
            micTake = micMode,
            recordLabel = recordLabelOf(tab, micMode, topRecording || topTake != null),
            // The Audio tracks screen records on the scene shown: it can be changed from there.
            // Audit final (20 M16): the Mode simple's bar is lighter: no part chip (the editors'
            // header picks the part), no redo (↶ stays).
            // Lying down the editors' header gives its line to the editor: the chip stays there.
            scene = if ((!simple || landscape) && (tab in SCENE_TABS || (tab == AppTab.Audio && audioPage == 0))) sceneChip(topProject) else null,
            // Audit ultra round 1 (n° 26): the Mode simple too, once ↶ was used (« Rétablir » was nowhere).
            redo = !simple || (history.canRedo && undoable),
            mode = simple,
            // Relecture tour 1 (intégration): no thumb's bar (the Guide's panel open on a phone under 820 dp):
            // « Rétablir » keeps its place here, in Simple as in Pro, once there is something to redo.
            redoFirst = !thumbBarUp && history.canRedo && undoable,
            // Audit ultra round 2 (n° 15): the Mode simple's ↶ at the thumb only, its room to the name and « Sauvegardé ».
            undo = !(simple && thumbBarUp),
            // Report 0.22.1: the thumb's bar has ↶ and ↷: up here ↶ only beside ↷.
            undoAtThumb = thumbBarUp,
            saved = saveError == null && !topUnsaved,
            recordInto = topRecordInto?.let { topProject.sceneTitle(it) },
            partPlaying = plays.part, songPlaying = plays.song,
            // No thumb's bar: « ▶ le morceau » up here too.
            songButton = !thumbBarUp,
            // V2-028: on « Partager » itself the page shows it already, larger; the bar says it on every tab. Under Pad Live
            // the bar is covered: [ExportOver] says it over the pads.
            exporting = making?.takeIf { !shell.showPadLiveState.value }?.let { (it.fraction * 100).toInt().coerceIn(0, 100) },
            exportingWhat = making?.title,
        ),
        TopBarActions(
            projects = { showProjects = true }, rename = { renamingProject = true },
            undo = history.undo,
            redo = history.redo,
            togglePlay = rhythmVm::togglePart,
            playSong = rhythmVm::toggleWholeSong,
            toggleRecord = {
                when {
                    // From the synth the take is a played phrase (a one-bar loop grows to four first);
                    // from the 303, its knobs; from Rythme the pads.
                    // Audit ultra round 1 (n° 30, seats A d, C c): where nothing is played (Mon morceau,
                    // Mixeur, Envoyer…) the ● asks what to record: a melody on the keys, the pads, or the
                    // microphone (a voice, a guitar): it opened the keys when a guitar was meant.
                    // Round 2, n° 21 (seat B b, a guitarist: on Rythme it recorded the pads only): asked
                    // on every tab, the tab's own source first, the microphone always there.
                    !micMode && !topRecording -> recordChoice = true
                    !micMode -> rhythmVm.recordTake(takeSourceOf(tab))
                    topTake != null -> rhythmVm.stopAudioRecording()
                    // C18T-43: the Mode simple asks here too; the Pro's page says it (VoiceDotLine).
                    !topSaving -> if (simple) recordChoice = true else startMicTake()
                }
            },
            selectScene = rhythmVm::selectScene, newScene = rhythmVm::newScene,
            // Tour 9, D10: « Renommer » in the « A ▾ » menu names the part, as Structure does.
            renameScene = rhythmVm::renameScene,
            canRemoveScene = rhythmVm::canRemoveScene,
            removeScene = rhythmVm::removeEmptyScene,
            share = shareStudio,
            mode = { modeSwitchOpen = true },
            // Mode simple: « Envoyer » is a tab; the rest of the app in « ⋯ ».
            more = simpleMore,
        ),
    )
    }
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.LinesUnderTopBar(shell: Shell) {
    val mainVm = shell.mainVm
    val rhythmVm = shell.rhythmVm
    val bugVm = shell.bugVm
    val reportBug = shell.reportBug
    val simple = shell.simple
    var helpLabels by shell.helpLabelsState
    var tempoSheetOpen by shell.tempoSheetOpenState
    val pendingCrash by shell.pendingCrashState
    val saveError by shell.saveErrorState
    // --- as it was in AppRoot()
    // The tempo, where the song is and « ⟳ Partie », the « Solo » chip; the tempo sheet.
    // Folded, it is measured and not placed: its sheets stay, and nothing of it is seen, touched or read aloud.
    val folded = if (shell.asks.stripFolded) Modifier.layout { m, c -> m.measure(c).let { layout(it.width, 0) {} } } else Modifier
    androidx.compose.foundation.layout.Column(folded) {
        UnderTopBar(
            rhythmVm, tempoOpen = tempoSheetOpen, setTempoOpen = { tempoSheetOpen = it },
            renaming = false, closeRename = {},
            helpOn = helpLabels, toggleHelp = { helpLabels = !helpLabels },
            reportBug = { reportBug("appui long sur « ? »") },
            loopChip = !simple,
        )
    }
    // After a crash, a discreet line rather than a window: the report opens with the crash in it.
    val crashText = pendingCrash
    if (crashText != null) {
        com.pocketstudio.app.report.CrashBanner(
            send = {
                bugVm.request("plantage", crash = crashText, crashJournal = com.pocketstudio.app.report.CrashReporter.crashJournal())
                mainVm.dismissCrash()
            },
            dismiss = mainVm::dismissCrash,
            modifier = Modifier.windowInsetsPadding(SIDE_INSETS),
        )
    }
    if (saveError != null) {
        // Audit 14: a full phone said as such, any other failure with its own words.
        val error = saveError
        Text(
            if (error == null || error.isStorageFull()) {
                tr("Sauvegarde impossible (mémoire pleine ?). Tes dernières modifications ne sont pas encore sauvegardées. Pour faire de la place : Mes projets › Corbeille › Vider la corbeille.")
            } else {
                tr("Sauvegarde impossible (%s). Tes dernières modifications ne sont pas encore sauvegardées : l'appli réessaie à la prochaine modification.", error.forUser())
            },
            color = Color.Black,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().background(Neon.Amber).windowInsetsPadding(SIDE_INSETS).padding(8.dp)
                .testTag("save_error"),
        )
    }
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.RenamingLine(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    var renamingProject by shell.renamingProjectState
    val projectsVm = shell.projectsVm
    val openScope = shell.openScope
    // --- as it was in AppRoot()
    // SEA-63: renaming the song (a long press on its name, from any page, Envoyer too): the field and « OK » at thumb reach.
    if (renamingProject) {
        val renameProject by rhythmVm.project.collectAsStateWithLifecycle()
        RenameAtThumb(renameProject.name, closeRename = { renamingProject = false },
            rename = { name -> openScope.launch { rhythmVm.renameProject(name); rhythmVm.flushNow(); projectsVm.refresh() } })
    }
}
