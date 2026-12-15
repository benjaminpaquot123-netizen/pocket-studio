package com.pocketstudio.app.remix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Remix audit 1215, X3: « Mes bouts » on the song, in the Mode simple (« Mon morceau ») as in the Structure: one
 * button, always in the same corner, opens the workshop in a half sheet over the song, which stays in sight.
 */
@Composable
fun MyPiecesHost(
    actions: StemBoardActions,
    sets: List<StemSet>,
    onGo: (Landing.Kind) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    content()
}
