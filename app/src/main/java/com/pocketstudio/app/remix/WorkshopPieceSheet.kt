package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.library.PiecesFolderUi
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
                    val sel = StemSelection(song.setId, p.stem, p.start, p.end)
                    val heard = work.playing?.let { it.setId == sel.setId && it.stem == sel.stem && it.startFrame == sel.startFrame && it.endFrame == sel.endFrame } == true
                    PieceRow(p, heard, tag, onHear = { if (heard) actions.stop() else actions.play(sel) }, onPut = { put(sel, p) })
                }
            }
        }
    }
}

/** A piece of « Mes bouts »: its colour, name, length and track, where it serves; the row hears it, « Poser » puts it. */
@Composable
private fun PieceRow(p: ShelfPiece, heard: Boolean, tag: String, onHear: () -> Unit, onPut: () -> Unit) {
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
                Text(p.name.ifBlank { tr("Bout") }, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val seconds = String.format(I18n.lang.locale, "%.1f", p.frames / BOARD_RATE.toDouble())
                Text(
                    tr("%s s", seconds) + " · " + StemStore.label(Demucs.STEMS[p.stem.coerceIn(0, Demucs.STEMS.size - 1)]),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (p.uses.isNotEmpty()) {
                    Text(
                        p.uses.reversed().map { it.label() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("${tag}_piece_use_${p.id}"),
                    )
                }
            }
        }
        TextButton(onClick = onPut, modifier = Modifier.padding(end = 4.dp).testTag("${tag}_piece_put_${p.id}")) { Text(tr("Poser")) }
    }
}
