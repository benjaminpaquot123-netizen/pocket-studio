package com.pocketstudio.app.remix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.model.ShelfSong
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.pillColors
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File
import java.text.Normalizer

/** The workshop's sorting chips: every piece, one track's, or the last ones cut (W4). */
internal enum class WorkshopFilter(val tag: String, val stem: Int?) {
    All("all", null), Voice("voice", 3), Drums("drums", 0), Bass("bass", 1), Other("other", 2), Recent("recent", null),
}

/** « Récents »: the pieces cut last, every song together. */
internal const val WORKSHOP_RECENT = 8

/** « Refrain » finds « refrain », « REFRAIN » and « Réfrain »: no case, no accent. */
internal fun workshopFolded(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase()

/**
 * Remix audit 1215, lot 4 (W3, W4, W10, W12): the workshop. Every piece cut from every song, kept by song (the song
 * cut last open on top, the others folded with their count and the room they take); a touch on a piece plays it, a
 * second one stops it; the chips and the search sort them; empty, it says what to do. « Supprimer la chanson et ses
 * bouts » asks first and never takes anything out of a track already made.
 *
 * [first]: the song to show open (the one just cut). [projectSong]: the song the open project plays (its stems stay).
 */
@Composable
fun WorkshopScreen(
    actions: StemBoardActions,
    sets: List<StemSet>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    first: String? = null,
    onCut: () -> Unit = {},
    onDeleteSong: (String) -> Unit = {},
    projectSong: String? = null,
    onGo: (Landing.Kind) -> Unit = {},
) {
    BackHandler(onBack = onClose)
    val store = remember(actions) { actions.cutShelf() }
    val nothing = remember { MutableStateFlow(CutShelf()) }
    val shelf by (store?.shelf ?: nothing).collectAsState()
    val work by actions.state.collectAsState()
    var filter by rememberSaveable { mutableStateOf(WorkshopFilter.All) }
    var query by rememberSaveable { mutableStateOf("") }
    // null: the song asked for ([first]) or the one cut last; FOLDED: every song folded by hand.
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val songs = shelf.songs.filter { it.pieces.isNotEmpty() }.sortedByDescending { it.updatedAt }
    val total = songs.sumOf { it.pieces.size }
    val shownOpen = when (open) {
        null -> first?.takeIf { id -> songs.any { it.setId == id } } ?: songs.firstOrNull()?.setId
        FOLDED -> null
        else -> open
    }
    val sorting = filter != WorkshopFilter.All || query.isNotBlank()
    val recent = remember(shelf) { songs.flatMap { it.pieces }.sortedByDescending { it.createdAt }.take(WORKSHOP_RECENT).map { it.id }.toSet() }
    val words = workshopFolded(query.trim())
    fun kept(p: ShelfPiece): Boolean =
        (filter.stem == null || p.stem == filter.stem) && (filter != WorkshopFilter.Recent || p.id in recent) &&
            (words.isEmpty() || workshopFolded(p.name).contains(words))
    Column(modifier.fillMaxSize().testTag("workshop").padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("workshop_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"))
            }
            Column(Modifier.weight(1f)) {
                Text(tr("L'atelier"), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (total > 0) {
                    Text(
                        trCount(total, "1 bout", "%d bouts") + " · " + trCount(songs.size, "1 chanson", "%d chansons"),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_count"),
                    )
                }
            }
        }
        if (total == 0) {
            WorkshopEmpty(onCut)
            return@Column
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            WorkshopFilter.entries.forEach { f ->
                FilterChip(
                    selected = filter == f, onClick = { filter = f }, label = { Text(f.label()) }, colors = pillColors(),
                    modifier = Modifier.testTag("workshop_filter_${f.tag}"),
                )
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true,
            placeholder = { Text(tr("Chercher un bout par son nom")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth().testTag("workshop_search"),
        )
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val shown = songs.map { song -> song to song.pieces.filter { kept(it) }.sortedWith(compareBy({ it.stem }, { it.start })) }
                .filter { (_, pieces) -> pieces.isNotEmpty() || !sorting }
            if (shown.isEmpty()) {
                WorkshopNothingFound(filter, query.trim()) { filter = WorkshopFilter.All; query = "" }
            }
            shown.forEach { (song, pieces) ->
                val id = song.setId
                val set = sets.firstOrNull { it.id == id }
                val unfolded = sorting || shownOpen == id
                WorkshopSong(
                    song, set, pieces, unfolded, work.playing,
                    onFold = { open = if (shownOpen == id) FOLDED else id },
                    onPlay = { p ->
                        val now = work.playing
                        if (now != null && now.setId == id && now.stem == p.stem && now.startFrame == p.start && now.endFrame == p.end) actions.stop()
                        else actions.play(StemSelection(id, p.stem, p.start, p.end))
                    },
                    onDelete = { deleting = id },
                )
            }
            Spacer(Modifier.heightIn(min = 16.dp))
        }
    }
    songs.firstOrNull { it.setId == deleting }?.let { song ->
        val id = song.setId
        val set = sets.firstOrNull { it.id == id }
        WorkshopDeleteDialog(
            song, set, kept = set != null && (set.usedBy.isNotEmpty() || projectSong == id),
            onConfirm = { deleting = null; store?.removeSong(id); onDeleteSong(id) },
            onDismiss = { deleting = null },
        )
    }
}

/** Every song folded by hand (no song id is ever this). */
private const val FOLDED = "\u0000"

@Composable
private fun WorkshopFilter.label(): String = when (this) {
    WorkshopFilter.All -> tr("Tout")
    WorkshopFilter.Recent -> tr("Récents")
    else -> StemStore.label(Demucs.STEMS[stem!!])
}

/** W10: nothing cut yet: what the workshop is for, and the way to fill it. */
@Composable
private fun WorkshopEmpty(onCut: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            tr("Pas encore de bouts. Découpe une chanson : chaque bout se range ici tout seul."),
            style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_empty"),
        )
        Button(onClick = onCut, modifier = Modifier.heightIn(min = 48.dp).testTag("workshop_empty_cut")) {
            Icon(Icons.Filled.ContentCut, contentDescription = null)
            Text(" " + tr("Découper une chanson"))
        }
    }
}

/** W10: a chip or a search that finds nothing says so, and gives every piece back. */
@Composable
private fun WorkshopNothingFound(filter: WorkshopFilter, query: String, showAll: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val said = when {
            query.isNotEmpty() -> tr("Aucun bout ne s'appelle « %s ».", query)
            filter.stem != null -> tr("Aucun bout de %s.", StemStore.label(Demucs.STEMS[filter.stem]))
            else -> tr("Aucun bout ici.")
        }
        Text(said, style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_filter_empty"))
        TextButton(onClick = showAll, modifier = Modifier.testTag("workshop_show_all")) { Text(tr("Tout montrer")) }
    }
}

/** One song: its name (a touch folds it), how many pieces and how much room, then its pieces two by two. */
@Composable
private fun WorkshopSong(
    song: ShelfSong,
    set: StemSet?,
    pieces: List<ShelfPiece>,
    unfolded: Boolean,
    playing: StemSelection?,
    onFold: () -> Unit,
    onPlay: (ShelfPiece) -> Unit,
    onDelete: () -> Unit,
) {
    val id = song.setId
    val title = song.title.ifBlank { set?.name ?: tr("Chanson") }
    NeonCard(Modifier.fillMaxWidth().testTag("workshop_card_$id")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onFold).testTag("workshop_song_$id"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (unfolded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary)
                Text(" $title", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("workshop_song_delete_$id")) {
                Icon(Icons.Filled.Delete, contentDescription = tr("Supprimer la chanson et ses bouts"))
            }
        }
        Row(Modifier.padding(start = 28.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(trCount(song.pieces.size, "1 bout", "%d bouts"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_song_count_$id"))
            val room = set?.let { remember(it.dir) { songRoom(it.dir) } }
            if (room != null) {
                Text("·", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                Text(room, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_song_size_$id"))
            }
        }
        if (unfolded) {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pieces.chunked(2).forEach { two ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        two.forEach { p ->
                            val heard = playing != null && playing.setId == id && playing.stem == p.stem && playing.startFrame == p.start && playing.endFrame == p.end
                            WorkshopTile(p, heard, Modifier.weight(1f)) { onPlay(p) }
                        }
                        if (two.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** A piece: its colour, its name, how long it lasts and its track; green while it plays. */
@Composable
private fun WorkshopTile(p: ShelfPiece, heard: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier.heightIn(min = 56.dp).clip(shape)
            .background(if (heard) Neon.Acid.copy(alpha = 0.25f) else Neon.SurfaceHigh.copy(alpha = 0.6f))
            .clickable(role = Role.Button, onClick = onClick).testTag("workshop_tile_${p.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(6.dp).fillMaxHeight().heightIn(min = 56.dp).background(pieceColor(p.color)))
        Column(Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(p.name.ifBlank { tr("Bout") }, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val seconds = String.format(I18n.lang.locale, "%.1f", p.frames / BOARD_RATE.toDouble())
            Text(
                tr("%s s", seconds) + " · " + StemStore.label(Demucs.STEMS[p.stem.coerceIn(0, Demucs.STEMS.size - 1)]),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            if (heard) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null,
            tint = if (heard) Neon.Acid else Neon.TextSecondary, modifier = Modifier.padding(end = 8.dp).size(20.dp),
        )
    }
}

/** W12: asked first; a song still played by a track keeps its stems, only its pieces leave the workshop. */
@Composable
private fun WorkshopDeleteDialog(song: ShelfSong, set: StemSet?, kept: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val title = song.title.ifBlank { set?.name ?: tr("Chanson") }
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Supprimer « %s » et ses bouts ?", title)) },
        text = {
            Text(
                if (kept) tr("Ses bouts quittent l'atelier ; ses pistes séparées restent, un morceau s'en sert. Rien ne sera retiré de tes morceaux.")
                else tr("Ses bouts et ses pistes séparées seront effacés. Rien ne sera retiré de tes morceaux."),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag("workshop_delete_confirm")) { Text(tr("Supprimer"), color = Neon.RedText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("workshop_delete_dialog"),
    )
}

/** « 184 Mo »: what the song's separated tracks take on the phone (« 640 Ko » under a megabyte). */
private fun songRoom(dir: File): String? {
    val bytes = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    if (bytes <= 0L) return null
    val mb = bytes / 1_000_000.0
    return if (mb >= 1) tr("%s Mo", String.format(I18n.lang.locale, "%d", Math.round(mb))) else tr("%d Ko", (bytes / 1000).coerceAtLeast(1).toInt())
}
