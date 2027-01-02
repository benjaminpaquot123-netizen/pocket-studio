package com.pocketstudio.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.onceOnLivePad
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Pad Live's choice of a sound for a pad. Out of AppRoot.kt (lot decoupe-approot).

/**
 * Lot C10 (LP-29): the sounds for live pad [pad], chosen without leaving Pad Live: the families, then the shared
 * browser opened on the first folder's sounds (a touch plays one, « Poser » puts it on the pad); « Bibliothèque de
 * sons » opens the whole library ([more]).
 */
@Composable
internal fun LivePadSoundPick(
    pad: Int,
    rhythmVm: RhythmViewModel,
    libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel,
    close: () -> Unit,
    voice: () -> Unit,
    more: () -> Unit,
) {
    val packsUi by libraryVm.packs.collectAsStateWithLifecycle()
    val previewing by libraryVm.playing.collectAsStateWithLifecycle()
    val mySounds by libraryVm.mySounds.collectAsStateWithLifecycle()
    val recents by libraryVm.recents.collectAsStateWithLifecycle()
    val favorites by libraryVm.favorites.collectAsStateWithLifecycle()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val unstarred = com.pocketstudio.app.library.rememberStarUndo()
    LaunchedEffect(Unit) {
        libraryVm.dismissMessage()
        libraryVm.refreshPacks()
        libraryVm.refreshMine()
    }
    var kind by rememberSaveable { mutableStateOf("stab") }
    // X2: with pieces on the shelf, the chooser opens on « Mes bouts » (sounds to hear at once); a family chip leaves it.
    var piecesFirst by rememberSaveable { mutableStateOf(true) }
    val styleId = com.pocketstudio.app.library.styleOfProject(project.name)
    val shelves = remember(kind, packsUi.installed, styleId) {
        com.pocketstudio.app.library.shelvesOf(com.pocketstudio.app.library.libraryChoices(kind, packsUi.installed, styleId), packsUi.installed, styleId, party = true, kind = kind)
    }
    // V1-038, V1-039, V1-212: every sound of mine, those of the family first, as the library does.
    val mine = mySounds.sortedBy { it.kind != kind }
    val clip = project.live.at(pad)
    val now = clip?.name
    val context = androidx.compose.ui.platform.LocalContext.current
    // Remix audit 1215, X2: the workshop's pieces first, straight onto this live pad.
    val board = rhythmVm.stemBoard
    val pieces = com.pocketstudio.app.remix.rememberPiecesFolder(board, "padlive_pick") { sel, piece ->
        board.pieceSound(sel, ready = { pcm, bpm ->
            if (rhythmVm.placeOnLivePad(pad, pcm, piece.name.ifBlank { tr("Bout") }, bpm, false)) {
                notePieceOnPad(rhythmVm, sel, pad)
                close()
            } else libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
        }, failed = libraryVm::notice)
    }
    val current = remember(kind, packsUi.installed, styleId, mine, clip?.file, now, recents) {
        now?.let { n ->
            // S-76-4: as in the library, of several sounds of that name the one last put somewhere; a file of mine only by its own name.
            val sounds = com.pocketstudio.app.library.libraryChoices(kind, packsUi.installed, styleId).flatMap { it.options }
            val own = mine.map { com.pocketstudio.app.library.SoundOption(com.pocketstudio.app.library.SoundRef.Mine(it.id), it.name) }
            // The sound this very pad was given, when it is known: two pads may play two sounds of one name.
            val given = PadSoundOrigins.of(context, clip.file)
            if (given != null) return@let (sounds + own).firstOrNull { com.pocketstudio.app.library.keyOf(it.ref) == given }?.ref
            com.pocketstudio.app.library.lastUsed((sounds + own).filter { o -> o.name.substringBefore(" · ") == n || o.name == n }, recents)
                ?: com.pocketstudio.app.library.lastUsed(sounds.filter { o -> libraryName(o) == n }, recents)
        }
    }
    ScaledDialog(onDismissRequest = close, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        androidx.compose.material3.Surface(
            color = Neon.Background, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp).testTag("padlive_pick"),
        ) {
            androidx.compose.foundation.layout.Box {
            Column(
                Modifier.padding(12.dp).heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.8f).dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(padSoundTitle(now == null), style = MaterialTheme.typography.titleMedium)
                        // V2-070: where the sound will go, as in the library.
                        com.pocketstudio.ui.WholeWordsText(tr("Pour %s", com.pocketstudio.app.padlive.libraryTarget(pad)), style = MaterialTheme.typography.titleMedium, color = Neon.Cyan, modifier = Modifier.testTag("padlive_pick_target"))
                    }
                    TextButton(onClick = close, modifier = Modifier.testTag("padlive_pick_close")) { Text(tr("Fermer")) }
                }
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // The pad's own family first (it is the one open), the others after it.
                    com.pocketstudio.app.library.libraryKinds(mySounds).sortedBy { it != "stab" }.forEach { k ->
                        val look = com.pocketstudio.app.sounds.SoundLooks.of(k)
                        com.pocketstudio.ui.FamilyChip(
                            tr(com.pocketstudio.model.SoundPacks.KIND_LABELS.getValue(k)), look.icon, look.color, selected = kind == k,
                            onClick = { kind = k; piecesFirst = false }, modifier = Modifier.testTag("padlive_pick_kind_$k"),
                        )
                    }
                }
                com.pocketstudio.app.library.ShelfBrowser(
                    com.pocketstudio.app.library.ShelfBrowserUi(
                        shelves, kind, recents = recents, favorites = favorites, playing = previewing, tag = "padlive_pick",
                        chosen = current, chosenNote = tr("✓ Sur le pad maintenant"),
                        // Sounds to hear at once, not a list of folders' names.
                        start = if (piecesFirst && pieces != null) com.pocketstudio.app.library.PIECES else com.pocketstudio.app.library.liveStartFolder(shelves),
                        stateKey = "padlive_pick_$kind", live = true,
                        use = tr("Poser"),
                        mine = mine.map { com.pocketstudio.app.library.SoundOption(com.pocketstudio.app.library.SoundRef.Mine(it.id), it.name) },
                        pieces = pieces,
                        // Every family is listed: each sound wears its own, as in the library.
                        kindOf = { o -> com.pocketstudio.app.library.soundKind(o.ref, mySounds) },
                        // V1-104: as in the library, back shows the folders again before it closes.
                        backToFolders = true,
                        // V2-142: the favourites this family cannot show are told.
                        favoritesElsewhere = remember(shelves, mySounds, favorites, packsUi.installed) {
                            com.pocketstudio.app.library.favoriteFamiliesElsewhere(kind, mySounds, favorites, packsUi.installed, shelves)
                        },
                    ),
                    com.pocketstudio.app.library.ShelfBrowserActions(
                        preview = { libraryVm.preview(it.ref) },
                        choose = { option ->
                            // A second touch while one loads: placeOnLivePad's own guard says no.
                            run {
                                libraryVm.use(option.ref) { pcm ->
                                    val own = (option.ref as? com.pocketstudio.app.library.SoundRef.Mine)?.let { r -> mySounds.firstOrNull { it.id == r.id } }
                                    val name = own?.name ?: libraryName(option)
                                    val hit = com.pocketstudio.model.AutoTempo.isHit(
                                        option.ref is com.pocketstudio.app.library.SoundRef.Kit || option.ref is com.pocketstudio.app.library.SoundRef.Party,
                                        own?.kind ?: (option.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.kind,
                                    )
                                    if (rhythmVm.placeOnLivePad(pad, pcm, name, own?.bpm ?: 0.0, hit)) {
                                        libraryVm.markUsed(option.ref)
                                        PadSoundOrigins.noteOnPad(context, rhythmVm, pad, option.ref, clip?.file)
                                        close()
                                    }
                                }
                            }
                        },
                        toggleFavorite = { o ->
                            unstarred.toggle(com.pocketstudio.app.library.starName(o), com.pocketstudio.app.library.keyOf(o.ref) in favorites) { libraryVm.toggleFavorite(o.ref) }
                        },
                    ),
                )
                // A sound that could not be read says so here (« Ce son n'a pas pu être lu. »).
                packsUi.message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("padlive_pick_message")) }
                Text(tr("Touche un son pour l'écouter, « Poser » pour le mettre sur %s.", com.pocketstudio.app.padlive.libraryTarget(pad)),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                androidx.compose.material3.OutlinedButton(onClick = voice, modifier = Modifier.fillMaxWidth().testTag("padlive_pick_voice")) { Text(tr("Enregistrer ma voix")) }
                androidx.compose.material3.OutlinedButton(onClick = more, modifier = Modifier.fillMaxWidth().testTag("padlive_pick_more")) { Text(tr("Bibliothèque de sons")) }
            }
            // V1-168: over the bottom of the page, as in the library: nothing moves under the finger.
            com.pocketstudio.app.library.UnstarredNotice(unstarred, "padlive_pick", Modifier.align(Alignment.BottomCenter).padding(12.dp))
            }
        }
    }
}

/**
 * S-76-4: which sound of the library each pad's file was made from. Every sound put on a pad gets a file of its own, but the
 * project keeps only its name, and two sounds may have the same. Kept on the phone, the last [MAX]; a pad it does not know
 * (an older project, another phone) goes by the name.
 */
internal object PadSoundOrigins {
    private const val MAX = 500
    private const val KEY = "pad_sounds"

    private fun prefs(context: android.content.Context) = context.applicationContext.getSharedPreferences("pad_sounds", android.content.Context.MODE_PRIVATE)
    private fun lines(context: android.content.Context): List<String> = runCatching { prefs(context).getString(KEY, null)?.lines() }.getOrNull().orEmpty()

    fun of(context: android.content.Context, file: String): String? = lines(context).firstOrNull { it.substringBefore('\t') == file }?.substringAfter('\t')

    /** [ref] is being put on live pad [pad], which played the file [before]: noted once it is there. */
    fun noteOnPad(context: android.content.Context, rhythmVm: RhythmViewModel, pad: Int, ref: com.pocketstudio.app.library.SoundRef, before: String?) {
        val key = com.pocketstudio.app.library.keyOf(ref) ?: return
        rhythmVm.onceOnLivePad(pad) { clip ->
            if (clip.file != before) runCatching { prefs(context).edit().putString(KEY, (listOf("${clip.file}\t$key") + lines(context)).take(MAX).joinToString("\n")).apply() }
        }
    }
}

/** T17-88: a pad with no sound yet has none to change. */
internal fun padSoundTitle(emptyPad: Boolean): String = if (emptyPad) tr("Choisir un son") else tr("Changer le son")
