package com.pocketstudio.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// Sharing: the song's sheet, the video, the project as a file, « Envoyer ». Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ShareState(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    // --- as it was in AppRoot()
    // ⤴ « Prêt à partager ? » (top bar, Mes projets, the steps, « Ton morceau est prêt »): the
    // checks, the name and M4A or WAV; then the export's progress and Android's share sheet.
    val sharePrefs = remember { com.pocketstudio.app.export.SharePrefs(context) }
    shell.sharePrefs = sharePrefs
    // Tour 6, seat A c (gesture 13): Pro's files keep the format chosen on the share page (M4A or WAV), never WAV by
    // themselves; a FLAC chosen in Pro stays (fresh review of coquille3: the share page offers no FLAC).
    val carryShareFormat = {
        if (rhythmVm.export.value.format != com.pocketstudio.app.rhythm.ExportFormat.Flac) rhythmVm.setExportFormat(sharePrefs.format)
    }
    shell.carryShareFormat = carryShareFormat
    val showShareState = rememberSaveable { mutableStateOf(false) }
    var showShare by showShareState
    shell.showShareState = showShareState
    val showVideoState = rememberSaveable { mutableStateOf(false) }
    var showVideo by showVideoState
    shell.showVideoState = showVideoState
    // « Changer un son »: the sounds of an instrument track in a sheet (null: closed).
    val soundChooserTrackState = rememberSaveable { mutableStateOf<Int?>(null) }
    var soundChooserTrack by soundChooserTrackState
    shell.soundChooserTrackState = soundChooserTrackState
    // G3: a track's sheet (its Guide key) and an instrument track's layers editor.
    val trackSheetKeyState = rememberSaveable { mutableStateOf<String?>(null) }
    shell.trackSheetKeyState = trackSheetKeyState
    var trackSheetKey by trackSheetKeyState
    val layersTrackState = rememberSaveable { mutableStateOf<Int?>(null) }
    var layersTrack by layersTrackState
    shell.layersTrackState = layersTrackState
    val songChordsOpenState = rememberSaveable { mutableStateOf(false) }
    var songChordsOpen by songChordsOpenState
    shell.songChordsOpenState = songChordsOpenState
    val shareSong: () -> Unit = { showShare = true }
    shell.shareSong = shareSong
    // « Sauvegarder le morceau en .zip », from « Prêt à partager ? » and from Mes projets › ⋯: one sender (T5-ZIP).
    val zipSender = com.pocketstudio.app.export.rememberProjectZipSender(rhythmVm)
    shell.zipSender = zipSender
    val projectsVm: ProjectsViewModel = viewModel()
    shell.projectsVm = projectsVm
    val pickProjectZip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) projectsVm.importZip(uri)
    }
    shell.pickProjectZip = pickProjectZip
}

@Composable
@NonRestartableComposable
internal fun ShareSheets(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var tab by shell.tabState
    var mixerFocus by shell.mixerFocusState
    var showProjects by shell.showProjectsState
    var showMyFiles by shell.showMyFilesState
    val sharePrefs = shell.sharePrefs
    val carryShareFormat = shell.carryShareFormat
    var showShare by shell.showShareState
    var showVideo by shell.showVideoState
    val zipSender = shell.zipSender
    val trail = shell.trail
    val go = shell.go
    val here = shell.here
    val passByMode = shell.passByMode
    // --- as it was in AppRoot()
    if (showMyFiles) com.pocketstudio.app.export.MyExportsDialog { showMyFiles = false }
    if (showShare) {
        // T17-12: a screen opened from the sheet: Retour gives back the one it was shared from.
        val leaveShare: (AppTab) -> Unit = { to ->
            if (trail.sharedFromProjects) { trail.sharedFromProjects = false; showProjects = false; trail.fromProjects(simple) } else trail.leave(here(), to)
        }
        com.pocketstudio.app.export.ShareSheetRoute(
            rhythmVm, sharePrefs,
            // T17-16: shared from « Mes projets », closed: them again (the sheet closes first, then does what was asked).
            close = { showShare = false; if (trail.sharedFromProjects) showProjects = true },
            toStructure = { leaveShare(AppTab.Morceau); go(AppTab.Morceau) },
            // Audit final (01 M6, 05, 08): the Mode simple has no Mix: no « Voir dans Mix »; « Autres
            // exports » says it goes to the full mode, and does.
            toMixer = if (simple) null else ({ leaveShare(AppTab.Mixeur); tab = AppTab.Mixeur; mixerFocus = com.pocketstudio.app.mixer.Where.Master }),
            otherExports = {
                leaveShare(AppTab.Mixeur)
                if (simple) { SettingsStore.update(context) { it.copy(simpleMode = false) }; passByMode(false) }
                // Tour 6, seat A c (gesture 13): Pro's files keep the format chosen here (M4A), never WAV by themselves.
                carryShareFormat()
                go(AppTab.Mixeur)
                mixerFocus = com.pocketstudio.app.mixer.Where.Export
            },
            video = { showVideo = true },
            simple = simple,
            sendProject = zipSender::sendOpen,
        )
    }
    // « Vidéo pour les réseaux » (from « Prêt à partager ? »): 30 s of the song in 9:16.
    if (showVideo) com.pocketstudio.app.export.video.VideoExportRoute(rhythmVm, close = { showVideo = false })
}

@Composable
@NonRestartableComposable
internal fun SendTab(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    var mixerFocus by shell.mixerFocusState
    val sharePrefs = shell.sharePrefs
    val carryShareFormat = shell.carryShareFormat
    var showVideo by shell.showVideoState
    val zipSender = shell.zipSender
    val trail = shell.trail
    val go = shell.go
    val here = shell.here
    val passByMode = shell.passByMode
    // --- as it was in AppRoot()
    com.pocketstudio.app.export.ShareSheetRoute(
        rhythmVm, sharePrefs, close = {},
        toStructure = { trail.leave(here(), AppTab.Morceau); go(AppTab.Morceau) },
        // Audit final (01 M6, 05, 08): no « Voir dans Mix » (it left the Mode simple without a word).
        toMixer = null,
        otherExports = { trail.leave(here(), AppTab.Mixeur); SettingsStore.update(context) { it.copy(simpleMode = false) }; passByMode(false); carryShareFormat(); go(AppTab.Mixeur); mixerFocus = com.pocketstudio.app.mixer.Where.Export },
        video = { showVideo = true },
        page = true,
        sendProject = zipSender::sendOpen,
    )
}
