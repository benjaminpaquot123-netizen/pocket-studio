package com.pocketstudio.app.remix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PieceSong
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.SaveRefusal
import com.pocketstudio.model.ShelfEdit
import com.pocketstudio.model.ShelfHealth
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
import java.io.File
import java.text.Normalizer
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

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
    /** Null: nothing here leads to cutting a song, so no button offers it. */
    onCut: (() -> Unit)? = null,
    /** Null: nothing here deletes a song's separated tracks, so nothing says they go (« Mes bouts »). */
    onDeleteSong: ((String) -> Unit)? = null,
    projectSong: String? = null,
    onGo: (Landing.Kind) -> Unit = {},
    onRetouch: ((String, ShelfPiece) -> Unit)? = null,
    /** X3: the half sheet over the song (« Mes bouts »): its search behind a magnifier, no filters, ✕ to put it away. */
    half: Boolean = false,
    /** V2-124: the song open behind the workshop; null from the home, where no song is. */
    openSong: PieceSong? = actions.router()?.openSong(),
) {
    // C18-remix-34: the button that stops the piece leaves with the page, so the piece stops too.
    val leave = {
        if (actions.state.value.playing != null) actions.stop()
        onClose()
    }
    BackHandler(onBack = leave)
    val store = remember(actions) { actions.cutShelf() }
    // Lot REMIX-BANC-V36 (rest of CODE-REMIX): the shelf is read behind; until then a spinner, nothing read here.
    val read = store?.read?.collectAsState()
    if (store != null && read?.value == null) {
        ShelfLoading()
        return
    }
    val nothing = remember { MutableStateFlow(CutShelf()) }
    val shelf by (store?.shelf ?: nothing).collectAsState()
    val work by actions.state.collectAsState()
    var filter by rememberSaveable { mutableStateOf(WorkshopFilter.All) }
    var query by rememberSaveable { mutableStateOf("") }
    // V2-162: in the half sheet the search takes a line only once asked for, so a short phone still shows a piece.
    var seeking by rememberSaveable { mutableStateOf(false) }
    // null: the song asked for ([first]) or the one cut last; FOLDED: every song folded by hand.
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val songs = shelf.songs.filter { it.pieces.isNotEmpty() }.sortedByDescending { it.updatedAt }
    val total = songs.sumOf { it.pieces.size }
    val shownOpen = when (open) {
        null -> first?.takeIf { id -> songs.any { it.setId == id } } ?: songs.firstOrNull()?.setId
        FOLDED -> null
        // C18-remix-120: the song opened by hand left the workshop: the next one opens in its place.
        else -> open?.takeIf { id -> songs.any { it.setId == id } } ?: songs.firstOrNull()?.setId
    }
    val sorting = filter != WorkshopFilter.All || query.isNotBlank()
    // C18-remix-120: opened because the one before left the workshop, a song far down the list is brought into sight.
    val listScroll = rememberScrollState()
    val cardTops = remember { HashMap<String, Int>() }
    var wasOpen by remember { mutableStateOf(shownOpen) }
    LaunchedEffect(shownOpen) {
        val before = wasOpen
        wasOpen = shownOpen
        if (before == null || shownOpen == null || songs.any { it.setId == before }) return@LaunchedEffect
        // The cards find their new places first.
        repeat(2) { withFrameNanos { } }
        cardTops[shownOpen]?.let { listScroll.animateScrollTo(it) }
    }
    val recent = remember(shelf) { songs.flatMap { it.pieces }.sortedByDescending { it.createdAt }.take(WORKSHOP_RECENT).map { it.id }.toSet() }
    val words = workshopFolded(query.trim())
    fun named(p: ShelfPiece): Boolean = words.isEmpty() || workshopFolded(p.name).contains(words) || workshopFolded(DefaultNames.shownPiece(p.name)).contains(words)
    fun kept(p: ShelfPiece): Boolean =
        (filter.stem == null || p.stem == filter.stem) && (filter != WorkshopFilter.Recent || p.id in recent) && named(p)
    // W6/W7: the piece touched last is the one the dock puts somewhere (a touch also plays it).
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    val picked = songs.firstNotNullOfOrNull { s -> s.pieces.firstOrNull { it.id == chosen }?.let { s.setId to it } }
    val health = read?.value
    val saved = remember { MutableStateFlow<CutShelfStore.Unsaved?>(null) }
    val unsaved by (store?.unsaved ?: saved).collectAsState()
    // C18-remix-162: held here, over the two places of the dock, so that turning the phone closes nothing.
    val panel = rememberSaveable { mutableStateOf<DockPanel?>(null) }
    val asking = rememberSaveable { mutableStateOf<Int?>(null) }
    val dockScroll = rememberScrollState()
    // X1: a piece lifted by a long press, carried to a target of the dock.
    val drag = remember { WorkshopDrag() }
    // X4: the piece whose sheet is open (its « ⋯ » corner), and the name of the one just deleted (« Annuler » for a while).
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    // R3: with the shelf's act it made, so « Annuler » never takes back another piece's act done since.
    var removed by remember { mutableStateOf<Pair<String, ShelfEdit?>?>(null) }
    LaunchedEffect(removed) { if (removed != null) { delay(WORKSHOP_BANNER_MS); removed = null } }
    fun heard(id: String, p: ShelfPiece): Boolean =
        work.playing.isPiece(id, p)
    fun hear(id: String, p: ShelfPiece) {
        // C18-remix-168: while a piece is carried it stays the one chosen, whatever another finger touches.
        if (drag.piece == null) chosen = p.id
        actions.hearPiece(work.playing, StemSelection(id, p.stem, p.start, p.end, piece = p.id), heard(id, p))
    }
    val shelfPart: @Composable ColumnScope.() -> Unit = {
        if (!half || seeking) WorkshopFinder(filter, query, chips = !half, onFilter = { filter = it }, onQuery = { query = it })
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(listScroll).testTag("workshop_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val shown = songs.map { song -> song to song.pieces.filter { kept(it) }.sortedWith(compareBy({ it.stem }, { it.start })) }
                .filter { (_, pieces) -> pieces.isNotEmpty() || !sorting }
            if (shown.isEmpty()) {
                // C18-remix-122: found, but the chip hides it: said, and the name typed stays when the chip goes.
                val hidden = words.isNotEmpty() && songs.any { s -> s.pieces.any(::named) }
                WorkshopNothingFound(filter, query.trim(), hidden) { filter = WorkshopFilter.All; if (!hidden) query = "" }
            }
            shown.forEach { (song, pieces) ->
                val id = song.setId
                val set = sets.firstOrNull { it.id == id }
                val unfolded = sorting || shownOpen == id
                WorkshopSong(
                    Modifier.onGloballyPositioned { cardTops[id] = it.positionInParent().y.roundToInt() }, song, set, pieces, unfolded, work.playing, chosen = picked?.second?.id, drag = drag, openSong = openSong, compact = half,
                    // V1-035: looked for, a piece is shown wherever it is.
                    older = if (sorting || store == null) emptyList() else pieces.filter(store::older),
                    onLift = { p -> chosen = p.id },
                    // C18-remix-148: while sorting every song found is open: the title folds nothing, now or later.
                    onFold = if (sorting) null else { -> open = if (shownOpen == id) FOLDED else id },
                    onPlay = { p -> hear(id, p) },
                    onMore = { p -> if (drag.piece == null) { chosen = p.id; sheet = p.id } },
                    onDelete = { deleting = id },
                )
            }
            Spacer(Modifier.heightIn(min = 16.dp))
        }
    }
    BoxWithConstraints(modifier.fillMaxSize().onGloballyPositioned { drag.origin = it.positionInRoot() }.testTag("workshop")) {
        // W11: a landscape phone puts the targets on the right of the shelf, never under it.
        val wide = maxWidth > maxHeight && maxWidth >= 600.dp
        // V2-008: with its pads or its parts open, the dock takes most of the page: they are what is looked at.
        // Not while a piece is in the air: the shelf it is lifted from must not shrink under the finger.
        val dockRoom = maxHeight * if (panel.value != null && picked != null && drag.piece == null) 0.75f else if (half) 0.4f else 0.55f
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = leave, modifier = Modifier.testTag("workshop_back")) {
                    if (half) Icon(Icons.Filled.Close, contentDescription = tr("Fermer"))
                    else Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"))
                }
                Column(Modifier.weight(1f)) {
                    Text(if (half) tr("Mes bouts") else tr("L'atelier"), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (total > 0) {
                        Text(
                            trCount(total, "1 bout", "%d bouts") + " · " + trCount(songs.size, "1 chanson", "%d chansons"),
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_count"),
                        )
                    }
                }
                if (half && total > 0) {
                    IconButton(onClick = { seeking = !seeking; query = "" }, modifier = Modifier.testTag("workshop_seek")) {
                        Icon(Icons.Filled.Search, contentDescription = if (seeking) tr("Fermer la recherche") else tr("Chercher un bout par son nom"), tint = if (seeking) Neon.Cyan else Neon.TextSecondary)
                    }
                }
            }
            WorkshopHealth(health)
            unsaved?.let { WorkshopUnsaved(it) { store?.saveAgain() } }
            removed?.takeIf { (_, edit) -> edit != null && store?.lastRemoved === edit }?.let { (name, edit) ->
                WorkshopRemoved(name) { if (edit != null) store?.putBack(edit); removed = null }
            }
            if (total == 0) {
                WorkshopEmpty(onCut)
                return@Column
            }
            val dock = @Composable { m: Modifier ->
                // C18-remix-35: twins are equal stretches: without the key the targets would still send the one chosen before.
                androidx.compose.runtime.key(picked?.second?.id) {
                    WorkshopDock(
                        actions, work, picked?.let { (id, p) -> StemSelection(id, p.stem, p.start, p.end, piece = p.id) },
                        picked?.second?.let { DefaultNames.shownPiece(it.name) }?.ifBlank { tr("Bout") }, stacked = wide, onGo = onGo, modifier = m, drag = drag,
                        panelState = panel, askingState = asking,
                    )
                }
            }
            WorkshopEdgeScroll(drag, dockScroll)
            val seen = Modifier.onGloballyPositioned { drag.panel = it.boundsInRoot() }
            if (wide) {
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) { shelfPart() }
                    dock(Modifier.width(300.dp).fillMaxHeight().then(seen).verticalScroll(dockScroll).padding(bottom = 12.dp))
                }
            } else {
                shelfPart()
                dock(Modifier.fillMaxWidth().heightIn(max = dockRoom).then(seen).verticalScroll(dockScroll).padding(bottom = 12.dp))
            }
        }
        drag.piece?.let { id -> songs.firstNotNullOfOrNull { s -> s.pieces.firstOrNull { it.id == id } } }?.let { WorkshopLifted(it.copy(name = DefaultNames.shownPiece(it.name)), drag, Modifier.align(AbsoluteAlignment.TopLeft)) }
        val open = sheet?.let { id -> songs.firstNotNullOfOrNull { s -> s.pieces.firstOrNull { it.id == id }?.let { s.setId to it } } }
        if (store != null && open != null) {
            val (id, p) = open
            PieceSheet(
                store, id, p, heard(id, p), openSong = openSong, onHear = { hear(id, p) },
                onRemoved = { gone ->
                    if (heard(id, p)) actions.stop()
                    removed = DefaultNames.shownPiece(gone.name) to store.lastRemoved
                    sheet = null
                },
                onClose = { sheet = null },
                onRetouch = onRetouch?.takeIf { sets.any { it.id == id } }?.let { retouch ->
                    {
                        if (heard(id, p)) actions.stop()
                        sheet = null
                        retouch(id, p)
                    }
                },
            )
        }
    }
    songs.firstOrNull { it.setId == deleting }?.let { song ->
        val id = song.setId
        val set = sets.firstOrNull { it.id == id }
        WorkshopDeleteDialog(
            song, set, kept = set != null && (set.usedBy.isNotEmpty() || projectSong == id),
            tracks = onDeleteSong != null,
            onConfirm = {
                deleting = null
                if (work.playing?.setId == id) actions.stop()
                store?.removeSong(id)
                onDeleteSong?.invoke(id)
            },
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

/** W9: where a piece serves, in a word: « Pad A5 du Live » (the name Pad Live gives it, AIL-20, S-55-3), the song's part (« Morceau » without one), « Live ». */
@Composable
internal fun PieceUse.label(): String = when (kind) {
    PieceUse.PAD -> tr("Pad %s du Live", com.pocketstudio.app.padlive.padName(pad))
    PieceUse.TRACK -> part.ifBlank { tr("Morceau") }
    else -> tr("Live")
}

/**
 * V2-124: everywhere [this] piece serves, the latest first; a place in another song than [open] says its name
 * (« Pad A5 du Live (Matin) »). [open] null: no song is open, each says its own. A song not known is not said.
 */
@Composable
internal fun ShelfPiece.usesSaid(open: PieceSong?): String = uses.reversed().map { use ->
    val song = songOf(use)?.takeIf { it.name.isNotBlank() && (open == null || !it.isSame(open)) }
    if (song == null) use.label() else "${use.label()} (${DefaultNames.shown(song.name)})"
}.joinToString(" · ")

/** The shelf's list was found broken: said, never a quiet empty workshop (taken back from its backup, or lost). */
@Composable
private fun WorkshopHealth(health: ShelfHealth?) {
    when (health) {
        ShelfHealth.Lost -> Text(
            tr("La liste des bouts était abîmée et n'a pas pu être relue. Tes chansons séparées sont gardées : redécoupe-les pour refaire tes bouts."),
            style = MaterialTheme.typography.bodyMedium, color = Neon.RedText, modifier = Modifier.testTag("workshop_lost"),
        )
        ShelfHealth.FromBackup -> Text(
            tr("La liste des bouts était abîmée : l'atelier a repris sa dernière sauvegarde."),
            style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = Modifier.testTag("workshop_from_backup"),
        )
        else -> {}
    }
}

/** C18-remix-25: why the pieces are not kept, in the words of the workshop and of the cut screen. */
internal fun unsavedSaid(why: SaveRefusal): String = when (why) {
    SaveRefusal.Full -> tr("Tes derniers bouts ne sont pas gardés : le téléphone est plein. Fais de la place.")
    SaveRefusal.Refused -> tr("Tes derniers bouts ne sont pas gardés : le téléphone a refusé de les écrire.")
}

/** C18-remix-25: the pieces shown would be lost with the app: said while it lasts, with a way to try again. */
@Composable
private fun WorkshopUnsaved(unsaved: CutShelfStore.Unsaved, onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f))
            .padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            (if (unsaved.again) tr("Toujours pas.") + " " else "") + unsavedSaid(unsaved.why),
            style = MaterialTheme.typography.bodyMedium, color = Neon.RedText, modifier = Modifier.weight(1f).padding(vertical = 8.dp).testTag("workshop_unsaved"),
        )
        BannerAction(tr("Réessayer"), "workshop_unsaved_retry", onRetry)
    }
}

/** W10: nothing cut yet: what the workshop is for, and the way to fill it. */
@Composable
private fun WorkshopEmpty(onCut: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            tr("Pas encore de bouts. Découpe une chanson : chaque bout se range ici tout seul."),
            style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_empty"),
        )
        if (onCut != null) Button(onClick = onCut, modifier = Modifier.heightIn(min = 48.dp).testTag("workshop_empty_cut")) {
            Icon(Icons.Filled.ContentCut, contentDescription = null)
            Text(" " + tr("Découper une chanson"))
        }
    }
}

/** The full workshop's finder: one chip per filter, and a search by name (W5). The half sheet has the search alone, behind its magnifier (X3, V2-162). */
@Composable
private fun WorkshopFinder(filter: WorkshopFilter, query: String, chips: Boolean, onFilter: (WorkshopFilter) -> Unit, onQuery: (String) -> Unit) {
    if (chips) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WorkshopFilter.entries.forEach { f ->
            FilterChip(
                selected = filter == f, onClick = { onFilter(f) }, label = { Text(f.label()) }, colors = pillColors(),
                modifier = Modifier.testTag("workshop_filter_${f.tag}"),
            )
        }
    }
    OutlinedTextField(
        value = query, onValueChange = onQuery, singleLine = true,
        placeholder = { Text(tr("Chercher un bout par son nom")) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        modifier = Modifier.fillMaxWidth().testTag("workshop_search"),
    )
}

/** W10: a chip or a search that finds nothing says so, and gives every piece back. */
@Composable
private fun WorkshopNothingFound(filter: WorkshopFilter, query: String, hidden: Boolean, showAll: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val said = when {
            hidden -> tr("« %1\$s » existe, mais le tri « %2\$s » le cache.", query, filter.label())
            query.isNotEmpty() -> tr("Aucun bout ne s'appelle « %s ».", query)
            filter.stem != null -> tr("Aucun bout de %s.", StemStore.label(Demucs.STEMS[filter.stem]))
            else -> tr("Aucun bout ici.")
        }
        Text(said, style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_filter_empty"))
        TextButton(onClick = showAll, modifier = Modifier.testTag("workshop_show_all")) { Text(tr("Tout montrer")) }
    }
}

/** V2-236: [p] of the song [setId] is the piece heard: a copy of the same bars stays dark (played from elsewhere, no piece is named). */
internal fun StemSelection?.isPiece(setId: String, p: ShelfPiece): Boolean =
    this != null && this.setId == setId && stem == p.stem && startFrame == p.start && endFrame == p.end && (piece.isEmpty() || piece == p.id)

/** A touch on a piece: it stops if it is the one [heard], else it plays, its copy on the same bars stopped first. */
internal fun StemBoardActions.hearPiece(playing: StemSelection?, sel: StemSelection, heard: Boolean) {
    // The same bars are one selection for the player: asked again, it would only stop.
    if (heard || playing == sel) stop()
    if (!heard) play(sel)
}

/** One song: its name (a touch folds it), how many pieces and how much room, then its pieces two by two. */
@Composable
private fun WorkshopSong(
    modifier: Modifier,
    song: ShelfSong,
    set: StemSet?,
    pieces: List<ShelfPiece>,
    unfolded: Boolean,
    playing: StemSelection?,
    chosen: String?,
    drag: WorkshopDrag,
    openSong: PieceSong?,
    /** The half sheet: the count sits beside the song's name, its line goes to the pieces (lot REMIX-SON-V377, D3). */
    compact: Boolean = false,
    /** V1-035: those of [pieces] an earlier version cut and that serve nowhere: under the others, folded. */
    older: List<ShelfPiece> = emptyList(),
    onLift: (ShelfPiece) -> Unit,
    /** Null: the title is not a button (while sorting). */
    onFold: (() -> Unit)?,
    onPlay: (ShelfPiece) -> Unit,
    onMore: (ShelfPiece) -> Unit,
    onDelete: () -> Unit,
) {
    val id = song.setId
    val title = song.title.ifBlank { set?.name ?: tr("Chanson") }
    NeonCard(modifier.fillMaxWidth().testTag("workshop_card_$id")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp))
                    .then(if (onFold != null) Modifier.clickable(role = Role.Button, onClick = onFold) else Modifier).testTag("workshop_song_$id"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onFold != null) Icon(if (unfolded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary)
                Text(" $title", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f, fill = false))
                if (compact) {
                    Text(
                        " · " + trCount(song.pieces.size, "1 bout", "%d bouts"), style = MaterialTheme.typography.bodySmall,
                        color = Neon.TextSecondary, maxLines = 1, modifier = Modifier.testTag("workshop_song_count_$id"),
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("workshop_song_delete_$id")) {
                Icon(Icons.Filled.Delete, contentDescription = tr("Supprimer la chanson et ses bouts"))
            }
        }
        if (!compact) Row(Modifier.padding(start = 28.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(trCount(song.pieces.size, "1 bout", "%d bouts"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_song_count_$id"))
            val room = set?.let { remember(it.dir) { songRoom(it.dir) } }
            if (room != null) {
                Text("·", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                Text(room, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("workshop_song_size_$id"))
            }
        }
        if (unfolded) {
            val rows: @Composable (List<ShelfPiece>) -> Unit = { shown ->
                shown.chunked(2).forEach { two ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        two.forEach { p ->
                            val heard = playing.isPiece(id, p)
                            WorkshopTile(p, heard, p.id == chosen, Modifier.weight(1f), drag, openSong, onLift = { onLift(p) }, onMore = { onMore(p) }) { onPlay(p) }
                        }
                        if (two.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            var olderOpen by rememberSaveable(id) { mutableStateOf(false) }
            // The piece chosen never leaves the eyes: taken back from the only place it served, it goes under the others.
            val chosenOlder = older.any { it.id == chosen }
            LaunchedEffect(chosenOlder) { if (chosenOlder) olderOpen = true }
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows(pieces - older.toSet())
                if (older.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) { olderOpen = !olderOpen }.testTag("workshop_older_$id"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(if (olderOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary)
                        Text(" " + tr("Anciens bouts pas encore posés : %d", older.size), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
                    }
                    if (olderOpen) rows(older)
                }
            }
        }
    }
}

/**
 * A piece: its colour, its name, how long it lasts and its track; green while it plays, outlined once chosen (the dock
 * puts it somewhere); W9: where it serves, the last place first (« Live · Refrain · Pad 5 »).
 */
@Composable
private fun WorkshopTile(
    p: ShelfPiece,
    heard: Boolean,
    picked: Boolean,
    modifier: Modifier,
    drag: WorkshopDrag,
    openSong: PieceSong?,
    onLift: () -> Unit,
    onMore: () -> Unit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val haptic = LocalHapticFeedback.current
    val lift by rememberUpdatedState(onLift)
    val coords = remember { arrayOfNulls<LayoutCoordinates>(1) }
    Row(
        modifier.heightIn(min = 56.dp).alpha(if (drag.piece == p.id) 0.4f else 1f).clip(shape)
            .then(if (picked) Modifier.border(2.dp, Neon.Acid, shape) else Modifier)
            .background(if (heard) Neon.Acid.copy(alpha = 0.25f) else Neon.SurfaceHigh.copy(alpha = 0.6f))
            .onGloballyPositioned { coords[0] = it }
            .clickable(role = Role.Button, onClick = onClick).testTag("workshop_tile_${p.id}")
            // X1: a long press lifts the piece (it stays chosen); the finger carries it to a target of the dock.
            .pointerInput(p.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { at ->
                        // One piece at a time: a second finger's long press lifts nothing while one is carried.
                        if (drag.piece == null) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            lift()
                            coords[0]?.let { drag.lift(p.id, it.localToRoot(at)) }
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        if (drag.piece == p.id) coords[0]?.let { drag.move(it.localToRoot(change.position)) }
                    },
                    onDragEnd = { if (drag.piece == p.id) drag.drop() },
                    onDragCancel = { if (drag.piece == p.id) drag.cancel() },
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(6.dp).fillMaxHeight().heightIn(min = 56.dp).background(pieceColor(p.color)))
        Column(Modifier.weight(1f).padding(start = 8.dp, top = 6.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (heard) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null,
                    tint = if (heard) Neon.Acid else Neon.TextSecondary, modifier = Modifier.size(16.dp),
                )
                // T17-103: on two lines, « Voix · Phrase 12 » keeps its number (the one line cut it off).
                Text(
                    DefaultNames.shownPiece(p.name).ifBlank { tr("Bout") }, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(11.sp, MaterialTheme.typography.bodyMedium.fontSize),
                )
            }
            val seconds = String.format(I18n.lang.locale, "%.1f", p.frames / BOARD_RATE.toDouble())
            Text(
                tr("%s s", seconds) + " · " + StemStore.label(Demucs.STEMS[p.stem.coerceIn(0, Demucs.STEMS.size - 1)]),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (p.uses.isNotEmpty()) {
                Text(
                    p.usesSaid(openSong), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("workshop_badge_${p.id}"),
                )
            }
        }
        // X4 (E1): a touch plays the piece; its corner opens its sheet.
        IconButton(onClick = onMore, modifier = Modifier.testTag("workshop_more_${p.id}")) {
            Icon(Icons.Filled.MoreVert, contentDescription = tr("Options du bout"), tint = Neon.TextSecondary)
        }
    }
}

/** X4 (E4): a piece deleted from its sheet says so, with « Annuler » for a while; nothing left a song. */
@Composable
private fun WorkshopRemoved(name: String, onUndo: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            .semantics(mergeDescendants = true) {}.padding(horizontal = 12.dp, vertical = 4.dp).testTag("workshop_removed"),
    ) {
        Text(
            if (name.isEmpty()) tr("Bout supprimé") else tr("Bout supprimé") + " · " + name,
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp),
        )
        BannerAction(tr("Annuler"), "workshop_removed_undo", onUndo)
    }
}

/** W12: asked first; a song still played by a track keeps its stems, only its pieces leave the workshop. */
@Composable
private fun WorkshopDeleteDialog(song: ShelfSong, set: StemSet?, kept: Boolean, tracks: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val title = song.title.ifBlank { set?.name ?: tr("Chanson") }
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (tracks) tr("Supprimer « %s » et ses bouts ?", title) else tr("Supprimer les bouts de « %s » ?", title)) },
        text = {
            Text(
                if (!tracks) tr("Ses bouts quittent l'atelier ; ses pistes séparées restent sur le téléphone. Rien ne sera retiré de tes morceaux.")
                else if (kept) tr("Ses bouts quittent l'atelier ; ses pistes séparées restent, un morceau s'en sert. Rien ne sera retiré de tes morceaux.")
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
