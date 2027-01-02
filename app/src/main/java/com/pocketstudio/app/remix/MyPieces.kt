package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * X3: the room something floating keeps in the bottom-end corner of the song: what floats there too (the timeline's
 * zoom) rises above it, and a page that scrolls ends that much lower. T17-104: « Mes bouts » has a strip of its own
 * under the page now and asks for none.
 */
val LocalFloatingRoom = compositionLocalOf { 0.dp }

/** The strip « Mes bouts » sits in (its 48 dp button, 12 dp over and under). */
private val MY_PIECES_ROOM: Dp = 72.dp

/**
 * Remix audit 1215, X3: « Mes bouts » on the song, in the Mode simple (« Mon morceau ») as in the Structure: one
 * button, always in the same corner, opens the workshop in a half sheet over the song, which stays in sight.
 * No piece cut yet, no button: the workshop has nothing to give.
 */
@Composable
fun MyPiecesHost(
    actions: StemBoardActions,
    sets: List<StemSet>,
    onGo: (Landing.Kind) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val store = remember(actions) { actions.cutShelf() }
    val nothing = remember { MutableStateFlow(CutShelf()) }
    val shelf by (store?.shelf ?: nothing).collectAsState()
    val any = shelf.songs.any { it.pieces.isNotEmpty() }
    var open by rememberSaveable { mutableStateOf(false) }
    // A sheet put away leaves nothing sounding that no button could stop any more.
    val close = { actions.stop(); open = false }
    BoxWithConstraints(modifier.fillMaxSize()) {
        // Lot REP-T17-REMIX, T17-104: the button has a strip of its own under the page: nothing it scrolls to is ever
        // covered. The strip stays while the sheet is open, so the page under it does not move.
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) { CompositionLocalProvider(LocalFloatingRoom provides 0.dp) { content() } }
            if (any) {
                Box(Modifier.fillMaxWidth().heightIn(min = MY_PIECES_ROOM), contentAlignment = Alignment.CenterEnd) {
                    if (!open) MyPiecesButton(Modifier.padding(horizontal = 12.dp)) { open = true }
                }
            }
        }
        if (open) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = close)
                    .testTag("my_pieces_scrim"),
            )
            // Lot REMIX-SON-V377 (D3): on a short phone 65 % left the list the height of the song's name, every piece
            // under the fold; the sheet takes up to three quarters there, the song still in sight over it.
            val room = maxOf(maxHeight * 0.65f, minOf(340.dp, maxHeight), minOf(MY_PIECES_SHEET_DP.dp, maxHeight * 0.75f))
            Surface(
                color = Neon.Surface,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(room).testTag("my_pieces_sheet"),
            ) {
                WorkshopScreen(
                    actions, sets, onClose = close, half = true,
                    onGo = { kind -> close(); onGo(kind) },
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun MyPiecesButton(modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier.heightIn(min = 48.dp).clip(shape).background(Neon.Cyan)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("my_pieces"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Filled.ContentCut, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.size(18.dp))
        Text(tr("Mes bouts"), style = MaterialTheme.typography.labelLarge, color = Neon.OnAccent)
    }
}

/** The height « Mes bouts » asks for: its title, a song's name, a row of pieces and the places to put one. */
private const val MY_PIECES_SHEET_DP = 420
