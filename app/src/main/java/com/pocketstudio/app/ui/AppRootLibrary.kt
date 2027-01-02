package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// « Ma bibliothèque », over the studio, and what its choices do. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun LibraryState(shell: Shell) {
    // The sound library, for the selected drum pad or for a live pad (libraryLive >= 0).
    val showLibraryState = rememberSaveable { mutableStateOf(false) }
    var showLibrary by showLibraryState
    shell.showLibraryState = showLibraryState
    val libraryLiveState = rememberSaveable { mutableIntStateOf(-1) }
    var libraryLive by libraryLiveState
    shell.libraryLiveState = libraryLiveState
    // Lot 4a: a live pad's « Ma bibliothèque » opens the browser on the user's own sounds.
    val libraryMineState = rememberSaveable { mutableStateOf(false) }
    var libraryMine by libraryMineState
    shell.libraryMineState = libraryMineState
    // Lot 4b: ... or for an empty cell of the Live grid (« key|scene »).
    val libraryCellState = rememberSaveable { mutableStateOf<String?>(null) }
    var libraryCell by libraryCellState
    shell.libraryCellState = libraryCellState
    // ... or for the selected instrument track's sampled sound.
    val libraryTrackState = rememberSaveable { mutableStateOf(false) }
    var libraryTrack by libraryTrackState
    shell.libraryTrackState = libraryTrackState
    // Audit ultra round 1, n° 3: « Découper « Boys » » touched in the library: that song's cut screen (the Remix opens on it).
    val libraryCutAskState = rememberSaveable { mutableStateOf<String?>(null) }
    var libraryCutAsk by libraryCutAskState
    shell.libraryCutAskState = libraryCutAskState
    // Audit ultra round 2, zone 1, n° 6: opened from ⋮ › « Bibliothèque de sons » (its own name), not as a pad's « Changer le son ».
    val libraryFromMenuState = rememberSaveable { mutableStateOf(false) }
    var libraryFromMenu by libraryFromMenuState
    shell.libraryFromMenuState = libraryFromMenuState
    // Lot C10 (LP-29): an empty live pad's « + » (and a pad's « Changer le son ») in Pad Live: a small chooser of
    // sounds to hear over Pad Live, the whole library one touch further (-1: closed).
    val livePickState = rememberSaveable { mutableIntStateOf(-1) }
    var livePick by livePickState
    shell.livePickState = livePickState
    // T17-20: the live pad whose « Changer le son » led to the library: left without a sound, that chooser comes back.
    val libraryPadState = rememberSaveable { mutableIntStateOf(-1) }
    var libraryPad by libraryPadState
    shell.libraryPadState = libraryPadState
    val asks = remember { ShellAsks() }
    shell.asks = asks
}

@Composable
@NonRestartableComposable
internal fun LibraryDialogs(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val remixVm = shell.remixVm
    val libraryVm = shell.libraryVm
    var showLibrary by shell.showLibraryState
    var libraryLive by shell.libraryLiveState
    var libraryMine by shell.libraryMineState
    var libraryCell by shell.libraryCellState
    var libraryTrack by shell.libraryTrackState
    var libraryCutAsk by shell.libraryCutAskState
    var libraryFromMenu by shell.libraryFromMenuState
    var livePick by shell.livePickState
    var libraryPad by shell.libraryPadState
    val asks = shell.asks
    // --- as it was in AppRoot()
    if (livePick >= 0) {
        val pickPad = livePick
        LivePadSoundPick(
            pickPad, rhythmVm, libraryVm,
            close = { libraryVm.closed(); livePick = -1 },
            voice = { libraryVm.closed(); livePick = -1; asks.voice = true },
            more = { libraryVm.closed(); livePick = -1; libraryLive = pickPad; libraryPad = pickPad; libraryMine = false; showLibrary = true },
        )
    }
    if (showLibrary) {
        val packsUi by libraryVm.packs.collectAsStateWithLifecycle()
        val previewing by libraryVm.playing.collectAsStateWithLifecycle()
        val libTransport by rhythmVm.transport.collectAsStateWithLifecycle()
        val lane = libTransport.selectedPad
        val mySounds by libraryVm.mySounds.collectAsStateWithLifecycle()
        val soundRecents by libraryVm.recents.collectAsStateWithLifecycle()
        val soundFavorites by libraryVm.favorites.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) {
            libraryVm.dismissMessage()
            libraryVm.refreshPacks()
            libraryVm.refreshMine()
        }
        val sizes by androidx.compose.runtime.produceState(emptyMap<String, Long>(), packsUi.installed) {
            val read = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                packsUi.installed.associate { it.id to com.pocketstudio.app.library.PackStore.bytesOnDisk(context, it.id) }
            }
            // Lot coquille4: kept on the main thread (the motif of « Mes fichiers »).
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { value = read }
        }
        // A sound still loading when the library closed lands nowhere (libraryVm.closed()).
        val close = { libraryVm.closed(); showLibrary = false; libraryLive = -1; libraryTrack = false; libraryMine = false; libraryCell = null; libraryFromMenu = false; libraryPad = -1 }
        val backFromLibrary = { val pad = libraryPad; close(); livePick = pad }
        val live = libraryLive
        val cell = com.pocketstudio.app.live.LiveCell.read(libraryCell)
        val forTrack = libraryTrack
        val libProject by rhythmVm.project.collectAsStateWithLifecycle()
        val libTrack by rhythmVm.selectedTrack.collectAsStateWithLifecycle()
        // Remix audit 1215, X2: the workshop's pieces first, put where the library was opened for.
        val board = rhythmVm.stemBoard
        val libraryPieces = com.pocketstudio.app.remix.rememberPiecesFolder(board, "library") { sel, piece ->
            val name = piece.name.ifBlank { tr("Bout") }
            board.pieceSound(sel, ready = { pcm, bpm ->
                val placed = when {
                    cell != null -> rhythmVm.placeInCell(cell.key, cell.scene, pcm, name, bpm, false)
                    forTrack -> rhythmVm.useAsTrackSound(pcm, name)
                    live >= 0 -> rhythmVm.placeOnLivePad(live, pcm, name, bpm, false)
                    else -> rhythmVm.placeOnPad(pcm, name)
                }
                // Where it serves, as the workshop says it (a beat pad is not one of the places it names).
                val use = when {
                    cell != null -> com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.LIVE)
                    forTrack -> com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.TRACK)
                    else -> null
                }
                if (placed) {
                    use?.let { board.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, it) }
                    if (cell == null && !forTrack && live >= 0) notePieceOnPad(rhythmVm, sel, live)
                    close()
                } else libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
            }, failed = libraryVm::notice)
        }
        ScaledDialog(
            onDismissRequest = backFromLibrary,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                // T17-75: « Ma bibliothèque » shows first the sounds kept from the synth and the acid, which live apart.
                if (libraryFromMenu && libraryMine) {
                    KeptSynthSounds(rhythmVm, com.pocketstudio.model.DefaultNames.shown(libProject.track(libTrack).name), done = close)
                }
                Box(Modifier.fillMaxWidth().weight(1f)) {
                com.pocketstudio.app.library.LibraryScreen(
                    com.pocketstudio.app.library.LibraryUi(
                        packsUi, previewing,
                        target = when {
                            forTrack -> tr("la piste « %s »", com.pocketstudio.model.DefaultNames.shown(libProject.track(libTrack).name))
                            cell != null -> tr("la brique %s", com.pocketstudio.model.Scene.NAMES.getOrElse(cell.scene) { "?" })
                            live >= 0 -> com.pocketstudio.app.padlive.libraryTarget(live)
                            // The sound on the pad now (« Kick de ma voix »), as the pad and the grid name it.
                            else -> padInWords(libProject, lane, le = true)
                        },
                        startKind = if (forTrack) "808" else if (live >= 0 || cell != null) "stab" else padKind(lane),
                        sizes = sizes,
                        songPlaying = libTransport.playing,
                        styleId = com.pocketstudio.app.library.styleOfProject(libProject.name),
                        metered = androidx.compose.runtime.remember {
                            runCatching { context.getSystemService(android.net.ConnectivityManager::class.java).isActiveNetworkMetered }.getOrDefault(false)
                        },
                        mine = mySounds,
                        recents = soundRecents,
                        favorites = soundFavorites,
                        startMine = libraryMine,
                        songs = remixVm.sets.collectAsStateWithLifecycle().value.let { all ->
                            all.sortedByDescending { it.id == libProject.remix.setId }.map { it.id to it.name }
                        },
                        // Audit ultra round 2, zone 1, n° 6: a pad's « Changer le son », its sound now marked.
                        title = when {
                            libraryFromMenu && libraryMine -> tr("Ma bibliothèque")
                            libraryFromMenu || forTrack || cell != null -> null
                            else -> padSoundTitle(live >= 0 && libProject.live.at(live) == null)
                        },
                        current = when {
                            forTrack || cell != null -> null
                            live >= 0 -> libProject.live.at(live)?.name
                            else -> padSoundSaved(libProject, lane)
                        },
                        pieces = libraryPieces,
                    ),
                    com.pocketstudio.app.library.LibraryActions(
                        close = backFromLibrary,
                        togglePlay = rhythmVm::togglePlay,
                        preview = libraryVm::preview,
                        use = { option ->
                            val playedBefore = if (live >= 0) rhythmVm.project.value.live.at(live)?.file else null
                            libraryVm.markUsed(option.ref)
                            libraryVm.use(option.ref) { pcm ->
                                // A kept sound keeps its whole name (« Voix · Ma chanson ») and its length.
                                val mine = (option.ref as? com.pocketstudio.app.library.SoundRef.Mine)?.let { r -> mySounds.firstOrNull { it.id == r.id } }
                                val name = if (mine != null) mine.name else option.name.substringBefore(" · ")
                                // Step 4e: its tempo if the library knows it; a hit or a shout has none.
                                val known = mine?.bpm ?: 0.0
                                val hit = com.pocketstudio.model.AutoTempo.isHit(option.ref is com.pocketstudio.app.library.SoundRef.Kit || option.ref is com.pocketstudio.app.library.SoundRef.Party,
                                    mine?.kind ?: (option.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.kind)
                                val placed = when {
                                    cell != null -> rhythmVm.placeInCell(cell.key, cell.scene, pcm, name, known, hit)
                                    forTrack -> rhythmVm.useAsTrackSound(pcm, name, mine?.kind ?: (option.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.kind)
                                    live >= 0 -> rhythmVm.placeOnLivePad(live, pcm, name, known, hit)
                                    else -> rhythmVm.placeOnPad(pcm, name, oneShot = mine == null)
                                }
                                if (placed && live >= 0 && cell == null && !forTrack) PadSoundOrigins.noteOnPad(context, rhythmVm, live, option.ref, playedBefore)
                                if (placed) close()
                                else libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
                            }
                        },
                        download = libraryVm::downloadPack,
                        cancelDownload = libraryVm::cancelDownload,
                        deletePack = libraryVm::deletePack,
                        downloadAll = libraryVm::downloadAll,
                        cancelAll = libraryVm::cancelAll,
                        renameMine = libraryVm::renameMine,
                        setMineKind = libraryVm::setMineKind,
                        deleteMine = libraryVm::deleteMine,
                        toggleFavorite = libraryVm::toggleFavorite,
                        // Audit ultra round 3, zone 1, n° 4: opened « pour le pad live N », « Dans le Live » puts the piece there.
                        cutSong = { id ->
                            rhythmVm.stemBoard.liveTarget = live.takeIf { it >= 0 }
                            // V1-052: opened for a drum pad, the first piece sent goes on it.
                            rhythmVm.stemBoard.drumTarget = (id to lane).takeIf { live < 0 && !forTrack && cell == null && !libraryFromMenu }
                            close(); libraryCutAsk = id
                        },
                        // T18-17, V2-099: for the drums' pads only, a pad of the Live or a track takes one sound.
                        useKit = if (live >= 0 || cell != null || forTrack) null else { id -> libraryKit(rhythmVm, libraryVm, id, close) },
                    ),
                )
                }
                }
            }
        }
    }
}

/** « Mettre les sons du kit … sur les pads » in the library: the pack's kit, unless a sound is being put or recorded. */
private fun libraryKit(
    rhythmVm: com.pocketstudio.app.rhythm.RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel,
    id: String, close: () -> Unit,
) {
    val task = rhythmVm.sampleTask.value
    val busy = task is com.pocketstudio.app.rhythm.SampleTask.Busy || task is com.pocketstudio.app.rhythm.SampleTask.Recording
    if (busy) return libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
    close()
    val here = { packs: List<com.pocketstudio.model.PackManifest> -> packs.any { it.id == id } }
    if (here(rhythmVm.packsOnPhone.value)) return rhythmVm.chooseKit("pack:$id")
    // A pack that has just arrived: the pads' own list of packs is read again first.
    rhythmVm.refreshPacks()
    rhythmVm.viewModelScope.launch {
        withTimeoutOrNull(5_000) { rhythmVm.packsOnPhone.first(here) }
        rhythmVm.chooseKit("pack:$id")
    }
}

/**
 * S-n9-4: the sound of pad [lane] by the name saved with it, the library's own sounds with their mark: as the pad shows
 * it, a file of mine called « Low tom » is the kit's low tom. A kit's sound (« Studio · Tom grave ») goes by its pad's word.
 */
internal fun padSoundSaved(p: com.pocketstudio.model.Project, lane: Int): String {
    val names = com.pocketstudio.model.DefaultNames
    val saved = p.drums.lanes.getOrNull(lane)?.sample?.name?.takeIf { it.isNotBlank() }
        ?: return names.ofLibrary(p.padVoices[lane]?.let { com.pocketstudio.model.PadVoice.NAMES.getOrNull(it.kind) }?.takeIf { it.isNotBlank() } ?: names.KIT_VOICES[lane])
    val word = saved.substringAfterLast(" · ", "")
    return if (word in names.KIT_PADS) names.ofLibrary(if (word == "Crash") "Cymbale" else word) else saved
}
