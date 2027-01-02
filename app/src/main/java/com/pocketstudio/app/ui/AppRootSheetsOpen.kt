package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.restoreSongVersionOrSay
import kotlinx.coroutines.flow.drop

// The song's versions and the bug report's journal. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun SongVersions(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    // --- as it was in AppRoot()
    // « Versions du morceau » from the Morceau tab (the Live page has its own).
    val songVersionsOpenState = rememberSaveable { mutableStateOf(false) }
    var songVersionsOpen by songVersionsOpenState
    shell.songVersionsOpenState = songVersionsOpenState
    if (songVersionsOpen) {
        val versionsProject by rhythmVm.project.collectAsStateWithLifecycle()
        com.pocketstudio.app.record.SongVersionsSheet(
            versionsProject,
            com.pocketstudio.app.record.SongVersionsActions(
                restore = { songVersionsOpen = false; rhythmVm.restoreSongVersionOrSay(it) }, drop = rhythmVm::dropSongVersion, close = { songVersionsOpen = false },
            ),
        )
    }
}

@Composable
@NonRestartableComposable
internal fun BugJournal(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val bugVm = shell.bugVm
    val simple = shell.simple
    val tab by shell.tabState
    val partsView by shell.partsViewState
    val helpLabels by shell.helpLabelsState
    val showProjects by shell.showProjectsState
    val showMyFiles by shell.showMyFilesState
    val tempoSheetOpen by shell.tempoSheetOpenState
    val showShare by shell.showShareState
    val showVideo by shell.showVideoState
    val soundChooserTrack by shell.soundChooserTrackState
    val trackSheetKey by shell.trackSheetKeyState
    val layersTrack by shell.layersTrackState
    val songChordsOpen by shell.songChordsOpenState
    val showLibrary by shell.showLibraryState
    val fxChannel by shell.fxChannelState
    val toolPage by shell.toolPageState
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val songVersionsOpen by shell.songVersionsOpenState
    val kitSheetOpen by shell.kitSheetOpenState
    val acidSheetOpen by shell.acidSheetOpenState
    // --- as it was in AppRoot()
    // The bug report's journal: each screen, space or sheet shown is a line (and the transport, takes, exports).
    com.pocketstudio.app.report.JournalWatch(rhythmVm, bugVm) {
        buildList {
            add((if (simple) "Mode simple" else tab.space.name) + " › " + tab.name + (if (tab == AppTab.Outils) toolPage?.let { " › " + it.name } ?: "" else ""))
            if (tab.space == Space.Structure && !simple) add(if (partsView) "vue Parties" else "vue Ligne du temps")
            if (showProjects) add("Mes projets")
            if (showMyFiles) add("Mes fichiers")
            if (showTimeline) add("Ligne du temps plein écran")
            if (showLivePads) add("Pads live plein écran")
            if (tempoSheetOpen) add("fiche Tempo")
            if (showShare) add("Prêt à partager ?")
            if (showVideo) add("fiche Vidéo")
            soundChooserTrack?.let { add("Changer le son (piste $it)") }
            trackSheetKey?.let { add("Fiche de la piste ($it)") }
            layersTrack?.let { add("Couches (piste $it)") }
            if (songChordsOpen) add("Accords du morceau")
            if (showLibrary) add("Bibliothèque de sons")
            if (fxChannel >= 0) add("Effets (tranche $fxChannel)")
            if (songVersionsOpen) add("Versions du morceau")
            if (kitSheetOpen) add("fiche Kits")
            if (acidSheetOpen) add("fiche Sons de l'acide")
            if (helpLabels) add("étiquettes « ? »")
        }.joinToString(" · ")
    }
}
