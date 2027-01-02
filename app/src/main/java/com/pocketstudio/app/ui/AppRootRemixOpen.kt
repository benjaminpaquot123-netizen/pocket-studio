package com.pocketstudio.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.launch

// The Remix opened, a song brought into it. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun RemixOpening(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    var showProjects by shell.showProjectsState
    val launch = shell.launch
    val trail = shell.trail
    val noProject = shell.noProject
    var audioPage by shell.audioPageState
    val go = shell.go
    val here = shell.here
    // --- as it was in AppRoot()
    // Lot 2: the Remix (Sons › Voix, its second page), « mis en avant »: one touch from « Que veux-tu
    // faire ? », a chip in Sons, a line of the Mode simple's « ⋯ ».
    val openRemix: () -> Unit = {
        // From the Sons space's own chips no « ← » is needed: its row is there.
        if (tab !in SONS_TABS) trail.leave(here(), AppTab.Audio)
        audioPage = 1
        go(AppTab.Audio)
    }
    shell.openRemix = openRemix
    // The separation's notification touched: its Remix page (audit 02 M5).
    val remixAsked by com.pocketstudio.app.remix.SeparationJob.openRemix.collectAsStateWithLifecycle()
    // Step 5c: « Mettre Boys dans mon projet » (one screen of choices) before a song goes into this project.
    val songImportState = com.pocketstudio.app.remix.rememberSongImport(rhythmVm.projectId)
    var songImport by songImportState
    shell.songImportState = songImportState
    // Tour 6, U17 (seat G a #42): the import asked from the Remix page of « Que veux-tu faire ? » (« Dans un projet
    // existant »); its « Annuler » leads back to that page ([remixHomeAgain]), not into the project without the song.
    // (Set where the import starts, each time: true from the home Remix page, false from the project's own.)
    val songImportFromHomeState = rememberSaveable(key = "song_import_home") { mutableStateOf(false) }
    var songImportFromHome by songImportFromHomeState
    shell.songImportFromHomeState = songImportFromHomeState
    val remixHomeAgainState = remember { mutableStateOf(false) }
    var remixHomeAgain by remixHomeAgainState
    shell.remixHomeAgainState = remixHomeAgainState
    // T17-50: touched on the home screen or over « Mes projets », the page used to open under them, unseen.
    val remixHomeLeftState = remember { mutableStateOf(false) }
    var remixHomeLeft by remixHomeLeftState
    shell.remixHomeLeftState = remixHomeLeftState
    LaunchedEffect(remixAsked) {
        if (remixAsked) {
            com.pocketstudio.app.remix.SeparationJob.openHandled()
            if (noProject) {
                remixHomeAgain = true  // no project to show it in: the home screen's own Remix page
            } else {
                launch.choose()
                showProjects = false
                remixHomeLeft = true
                openRemix()
            }
        }
    }
    songImport?.let { (set, heard) ->
        com.pocketstudio.app.remix.SongImportSheet(
            set, rhythmVm.project.collectAsStateWithLifecycle().value,
            sections = { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.pocketstudio.app.remix.SongEnergy.sections(set) } },
            put = { choice, parts ->
                songImport = null
                songImportFromHome = false
                val adopted = rhythmVm.useSong(set, heard, choice, parts)
                val what = fittedTo(set.info, choice)
                val said = when {
                    !adopted -> tr("Ton morceau garde son tempo (%s) : la chanson s'y cale, sans changer de hauteur.", "%.0f BPM".format(rhythmVm.project.value.tempoBpm))
                    what.isNotEmpty() -> tr("Morceau calé : %s", what.joinToString(", "))
                    else -> null
                }
                said?.let { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show() }
            },
            cancel = {
                songImport = null
                if (songImportFromHome) remixHomeAgain = true
                songImportFromHome = false
            },
            // V2-092: from the song's own Remix page only (the home screen's just asked which song it goes into).
            toNew = {
                songImport = null
                makeSongWith(shell, set, heard)
            }.takeIf { !songImportFromHome },
        )
    }
    // A song separated from « Que veux-tu faire ? » for this project (« Dans un projet existant »): in its Remix now.
    LaunchedEffect(rhythmVm.projectId) {
        val waiting = com.pocketstudio.app.remix.RemixFromHome.take(rhythmVm.projectId) ?: return@LaunchedEffect
        val set = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.pocketstudio.app.remix.StemStore.read(com.pocketstudio.app.remix.StemStore.dirFor(context, waiting.setId))
        } ?: return@LaunchedEffect
        // Lot coquille4: what was read is kept, and the Remix opened, on the main thread (the motif of « Mes fichiers »).
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            // Step 5a: the parts heard while listening come in heard, the others muted; step 5c: after its choices.
            songImportFromHome = true  // only the home Remix page leaves a song waiting for a project
            songImport = set to waiting.heard
            openRemix()
        }
    }
}

/** V2-092: a new song made with [set], as the home Remix page makes one, opened on its Remix; the open song is kept. */
private fun makeSongWith(shell: Shell, set: com.pocketstudio.app.remix.StemSet, heard: List<Boolean>?) {
    val made = com.pocketstudio.app.remix.RemixFromHome.projectFor(set, com.pocketstudio.app.remix.RemixWay.Build, heard)
    shell.projectsVm.create(made, emptyMap()) { id ->
        shell.launch.settled()
        shell.openRemix()  // kept across the rebuild the new project brings
        shell.tabAskedState.value = true
        shell.openProject(id)
    }
}

/** What the project took from the song put in it, for « Morceau calé : … ». */
internal fun fittedTo(info: com.pocketstudio.app.remix.SongInfo, choice: com.pocketstudio.model.SongImport): List<String> =
    listOfNotNull(info.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) }, info.keyLabel.takeIf { choice.setKey })
