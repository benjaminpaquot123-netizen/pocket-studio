package com.pocketstudio.app.remix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Remix audit 1215, lot 4: the workshop, every piece cut, by song (red step: nothing drawn yet). */
@Composable
fun WorkshopScreen(
    actions: StemBoardActions,
    sets: List<StemSet>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    first: String? = null,
    onCut: () -> Unit = {},
    onDeleteSong: (String) -> Unit = {},
) {
}
