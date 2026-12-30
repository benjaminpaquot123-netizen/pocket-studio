package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.ScaledAlertDialog

// The window « Effets » of a strip. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun EffectsWindow(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    // --- as it was in AppRoot()
    // Quick effects of one mixer channel, opened from the synth, drums or audio tracks (-1: closed).
    val fxChannelState = rememberSaveable { mutableStateOf(-1) }
    var fxChannel by fxChannelState
    shell.fxChannelState = fxChannelState
    // Tour 6, U9 (seat E a #20: « Effects · Remix » opened from Pad Live): the box was opened from Pad Live, whose pads
    // play through the strip the Remix also uses; its title then says Pad Live, where the user is.
    val fxFromPadLiveState = rememberSaveable { mutableStateOf(false) }
    var fxFromPadLive by fxFromPadLiveState
    shell.fxFromPadLiveState = fxFromPadLiveState
    LaunchedEffect(fxChannel) { if (fxChannel < 0) fxFromPadLive = false }
    // Chantier 8: the control « Voir le réglage » leads to in that sheet (opened on it, framed), null: none.
    val fxSpotState = remember { mutableStateOf<com.pocketstudio.model.AutoTarget?>(null) }
    var fxSpot by fxSpotState
    shell.fxSpotState = fxSpotState
    if (fxChannel >= 0) {
        val fxProject by rhythmVm.project.collectAsStateWithLifecycle()
        val channel = fxProject.mixer.channels.getOrNull(fxChannel)
        if (channel != null) {
            val name = if (fxFromPadLive) tr("Pad Live") else if (com.pocketstudio.model.Mixer.isPad(fxChannel)) {
                val lane = fxChannel - com.pocketstudio.model.Mixer.FIRST_PAD
                padInWords(fxProject, lane, le = false)
            } else {
                com.pocketstudio.model.DefaultNames.shown(mixerStrips(fxProject).firstOrNull { it.ch == fxChannel }?.name ?: "Piste")
            }
            ScaledAlertDialog(
                onDismissRequest = { fxChannel = -1; fxSpot = null },
                // The whole width of the phone: everything seen at once, nothing to scroll for.
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 10.dp),
                title = { Text(tr("Effets · %s", name)) },
                text = {
                    Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                        // The same box as under every sound (Synthé, Acide), here whole: pad XY, macros and sends too.
                        androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.mixer.LocalControlSpot provides fxSpot?.takeIf { it.ch == fxChannel }) {
                            com.pocketstudio.app.mixer.EffectsBox(fxChannel, channel, effectsActions(rhythmVm))
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { fxChannel = -1; fxSpot = null }, modifier = Modifier.testTag("fx_close")) { Text(tr("Fermer")) } },
            )
        }
    }
}
