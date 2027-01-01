package com.pocketstudio.app.remix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.library.PiecesFolderUi
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.PieceSong
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.Neon

/**
 * Remix audit 1215, X2: « Mes bouts », first in every sound chooser (pads, Live, song): the workshop's pieces, song by
 * song, the song cut last first. A touch hears one (a second touch stops it), « Poser » hands it to [put]. Null while
 * the shelf holds no piece: no empty folder.
 */
@Composable
fun rememberPiecesFolder(actions: StemBoardActions, tag: String, put: (StemSelection, ShelfPiece) -> Unit): PiecesFolderUi? {
    val store = remember(actions) { actions.cutShelf() } ?: return null
    val shelf by store.shelf.collectAsState()
    val songs = shelf.songs.filter { it.pieces.isNotEmpty() }.sortedByDescending { it.updatedAt }
    val count = songs.sumOf { it.pieces.size }
    val openSong = actions.router()?.openSong()
    if (count <= 0) return null
    return PiecesFolderUi(count) {
        val work by actions.state.collectAsState()
        // A piece still heard when the folder closes stops with it (the board's player, not the library's).
        DisposableEffect(actions) {
            onDispose { if (actions.state.value.playing != null) actions.stop() }
        }
        Column(Modifier.fillMaxWidth().testTag("${tag}_pieces"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            songs.forEach { song ->
                Text(
                    song.title.ifBlank { tr("Chanson") }, style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp),
                )
                shelf.pieces(song.setId).forEach { p ->
                    val sel = StemSelection(song.setId, p.stem, p.start, p.end, piece = p.id)
                    val heard = work.playing?.let { it.setId == sel.setId && it.stem == sel.stem && it.startFrame == sel.startFrame && it.endFrame == sel.endFrame } == true
                    PieceRow(p, heard, tag, openSong, onHear = { if (heard) actions.stop() else actions.play(sel) }, onPut = { put(sel, p) })
                }
            }
        }
    }
}

/** A piece of « Mes bouts »: its colour, name, length and track, where it serves; the row hears it, « Poser » puts it. */
@Composable
private fun PieceRow(p: ShelfPiece, heard: Boolean, tag: String, openSong: PieceSong?, onHear: () -> Unit, onPut: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape)
            .background(if (heard) Neon.Acid.copy(alpha = 0.25f) else Neon.SurfaceHigh.copy(alpha = 0.6f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onHear).testTag("${tag}_piece_${p.id}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(6.dp).fillMaxHeight().heightIn(min = 56.dp).background(pieceColor(p.color)))
            Icon(
                if (heard) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null,
                tint = if (heard) Neon.Acid else Neon.TextSecondary, modifier = Modifier.padding(start = 8.dp).size(20.dp),
            )
            Column(Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text(DefaultNames.shownPiece(p.name).ifBlank { tr("Bout") }, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val seconds = String.format(I18n.lang.locale, "%.1f", p.frames / BOARD_RATE.toDouble())
                Text(
                    tr("%s s", seconds) + " · " + StemStore.label(Demucs.STEMS[p.stem.coerceIn(0, Demucs.STEMS.size - 1)]),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (p.uses.isNotEmpty()) {
                    Text(
                        p.usesSaid(openSong), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("${tag}_piece_use_${p.id}"),
                    )
                }
            }
        }
        TextButton(onClick = onPut, modifier = Modifier.padding(end = 4.dp).testTag("${tag}_piece_put_${p.id}")) { Text(tr("Poser")) }
    }
}

/** The colours a piece is offered on its sheet: one swatch per hue of [PIECE_COLORS]. */
internal val SHEET_COLORS = 1..minOf(CutShelf.COLORS, PIECE_COLORS.size)

/**
 * Remix audit 1215, X4 (maquette E2): a piece's sheet, half the screen high over a veil, opened by the tile's « ⋯ »
 * corner. Its name (kept on « OK », on the keyboard's done and when the sheet closes), six colours, « Écouter » in big,
 * « Dupliquer », « Supprimer ». Where the piece serves is said: deleting it here takes nothing out of a song, a pad or
 * the Live (the shelf alone changes). [onRemoved] then offers « Annuler » (the shelf's undo). [onRetouch] (X5) opens
 * the song's cut on the piece, to move its bounds.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PieceSheet(
    store: CutShelfStore,
    setId: String,
    piece: ShelfPiece,
    heard: Boolean,
    openSong: PieceSong?,
    onHear: () -> Unit,
    onRemoved: (ShelfPiece) -> Unit,
    onClose: () -> Unit,
    onRetouch: (() -> Unit)? = null,
) {
    val focus = LocalFocusManager.current
    var name by remember(piece.id) { mutableStateOf(DefaultNames.shownPiece(piece.name)) }
    // The shelf may make the name unique (« Refrain 2 ») or an undo may bring an older one back: the field follows.
    LaunchedEffect(piece.name) { name = DefaultNames.shownPiece(piece.name) }
    var copied by remember(piece.id) { mutableStateOf<String?>(null) }
    /** The name typed given to the piece, if it is still there. */
    fun settle() {
        val now = store.pieces(setId).firstOrNull { it.id == piece.id } ?: return
        // V2-233: the name the app gave, read in another language, is no new name.
        if (name.trim() != now.name && name.trim() != DefaultNames.shownPiece(now.name)) store.rename(setId, piece.id, name)
    }
    fun keep() {
        settle()
        // C18-remix-153: the shelf may give back the name the piece already had: the field says it, whatever was typed.
        store.pieces(setId).firstOrNull { it.id == piece.id }?.let { name = DefaultNames.shownPiece(it.name) }
        focus.clearFocus()
    }
    // C18-remix-161: whatever puts the sheet away (the song above touched, another page), the name typed is kept.
    DisposableEffect(piece.id) { onDispose { settle() } }
    fun close() { keep(); onClose() }
    BackHandler(onBack = ::close)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val room = maxHeight * 0.6f
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).pointerInput(Unit) { detectTapGestures { close() } }
                .testTag("piece_sheet_veil"),
        )
        Column(
            Modifier.align(Alignment.BottomCenter).widthIn(max = 560.dp).fillMaxWidth().heightIn(max = room)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).background(MaterialTheme.colorScheme.surface)
                .pointerInput(Unit) { detectTapGestures { } }
                .verticalScroll(rememberScrollState()).padding(16.dp).testTag("piece_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(width = 36.dp, height = 4.dp).clip(CircleShape).background(Neon.TextSecondary.copy(alpha = 0.5f)))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(6.dp).heightIn(min = 56.dp).clip(RoundedCornerShape(3.dp)).background(pieceColor(piece.color)))
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    label = { Text(tr("Nom du bout")) },
                    leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { keep() }),
                    modifier = Modifier.weight(1f).testTag("piece_sheet_name"),
                )
                TextButton(onClick = ::keep, modifier = Modifier.heightIn(min = 48.dp).testTag("piece_sheet_name_ok")) { Text(tr("OK")) }
            }
            val seconds = String.format(I18n.lang.locale, "%.1f", piece.frames / BOARD_RATE.toDouble())
            Text(
                tr("%s s", seconds) + " · " + StemStore.label(Demucs.STEMS[piece.stem.coerceIn(0, Demucs.STEMS.size - 1)]),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SHEET_COLORS.forEach { c ->
                    val on = pieceColor(c) == pieceColor(piece.color)
                    val said = tr("Couleur %d", c)
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(pieceColor(c))
                            .then(if (on) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable(role = Role.RadioButton) { store.recolor(setId, piece.id, c) }
                            .semantics { selected = on; contentDescription = said }.testTag("piece_sheet_color_$c"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (on) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black.copy(alpha = 0.7f))
                    }
                }
            }
            Button(onClick = onHear, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("piece_sheet_hear")) {
                Icon(if (heard) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                Text(" " + if (heard) tr("Arrêter") else tr("Écouter"), style = MaterialTheme.typography.titleMedium)
            }
            // X5: the bounds moved where they were cut (null: the song's stems are no longer on the phone).
            onRetouch?.let { retouch ->
                OutlinedButton(
                    onClick = { keep(); retouch() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("piece_sheet_retouch"),
                ) {
                    Icon(Icons.Filled.ContentCut, contentDescription = null)
                    Text(" " + tr("Retoucher dans la chanson ›"), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (piece.uses.isNotEmpty()) {
                val where = piece.usesSaid(openSong)
                Text(
                    tr("Il sert ici : %s.", where) + " " + tr("Le supprimer de l'atelier n'y touche pas. Rien ne sera retiré de tes morceaux."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("piece_sheet_uses"),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        keep()
                        val copy = store.duplicate(setId, piece.id)
                        copied = copy?.let { id -> store.pieces(setId).firstOrNull { it.id == id }?.let { DefaultNames.shownPiece(it.name) }?.ifBlank { tr("Bout") } } ?: ""
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("piece_sheet_duplicate"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Text(" " + tr("Dupliquer"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        // The name being typed goes with the piece, so « Annuler » brings it back (a name wiped out: the one it had).
                        if (name.isNotBlank()) settle() else name = DefaultNames.shownPiece(piece.name)
                        val gone = store.pieces(setId).firstOrNull { it.id == piece.id } ?: piece
                        store.remove(setId, piece.id)
                        onRemoved(gone)
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("piece_sheet_delete"),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = Neon.RedText)
                    Text(" " + tr("Supprimer"), color = Neon.RedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            copied?.let { c ->
                Text(
                    if (c.isEmpty()) tr("Cette chanson a déjà tous les bouts qu'elle peut garder : rien n'a été copié.") else tr("Copie ajoutée : « %s ».", c),
                    style = MaterialTheme.typography.bodyMedium, color = if (c.isEmpty()) Neon.Amber else Neon.TextSecondary,
                    modifier = Modifier.testTag("piece_sheet_copied"),
                )
            }
            TextButton(onClick = ::close, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).testTag("piece_sheet_close")) { Text(tr("Fermer")) }
        }
    }
}
