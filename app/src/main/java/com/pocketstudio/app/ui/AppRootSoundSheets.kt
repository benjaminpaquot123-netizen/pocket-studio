package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.track

// The sheets of a kit, of L'Acid and of a track in the Mode simple. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun KitSheetState(shell: Shell) {
    // Phase 36: a track's name (Structure, Mon morceau) opens « Changer le son »: the kit for the
    // drums, the acid's sounds, the instrument's sheet; an audio track opens in Sons.
    val kitSheetOpenState = rememberSaveable { mutableStateOf(false) }
    var kitSheetOpen by kitSheetOpenState
    shell.kitSheetOpenState = kitSheetOpenState
    val acidSheetOpenState = rememberSaveable { mutableStateOf(false) }
    var acidSheetOpen by acidSheetOpenState
    shell.acidSheetOpenState = acidSheetOpenState
}

@Composable
@NonRestartableComposable
internal fun KitAndAcidSheets(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    var soundChooserTrack by shell.soundChooserTrackState
    val trail = shell.trail
    val asks = shell.asks
    var audioPage by shell.audioPageState
    var audioShown by shell.audioShownState
    val go = shell.go
    val here = shell.here
    val openRemix = shell.openRemix
    var kitSheetOpen by shell.kitSheetOpenState
    var acidSheetOpen by shell.acidSheetOpenState
    // --- as it was in AppRoot()
    val trackSound: (String) -> Unit = { key ->
        when {
            key == com.pocketstudio.model.SongPart.DRUMS -> { rhythmVm.refreshPacks(); kitSheetOpen = true }
            key == com.pocketstudio.model.SongPart.ACID -> acidSheetOpen = true
            key.startsWith("inst:") -> key.removePrefix("inst:").toIntOrNull()?.let { SoundsOfATrack.ask(); rhythmVm.selectTrack(it); soundChooserTrack = it }
            key.startsWith("audio:") -> { trail.leave(here(), AppTab.Audio); audioShown = key.removePrefix("audio:").toIntOrNull(); go(AppTab.Audio); audioPage = 0 }
        }
    }
    shell.trackSound = trackSound
    if (kitSheetOpen) {
        val kitProject by rhythmVm.project.collectAsStateWithLifecycle()
        val kitPacks by rhythmVm.packsOnPhone.collectAsStateWithLifecycle()
        val kitLib by rhythmVm.library.collectAsStateWithLifecycle()
        com.pocketstudio.app.rhythm.KitSheet(
            com.pocketstudio.app.rhythm.kitName(kitProject), rhythmVm.kitChoices(kitPacks, kitLib), rhythmVm::chooseKit, close = { kitSheetOpen = false },
            chosenId = com.pocketstudio.app.rhythm.chosenKitId(kitProject),
        )
    }
    if (acidSheetOpen) AcidSoundSheet(rhythmVm, close = { acidSheetOpen = false })
    // The top bar's mode chip: the change of mode, with what it changes.
    val modeSwitchOpenState = rememberSaveable { mutableStateOf(false) }
    var modeSwitchOpen by modeSwitchOpenState
    shell.modeSwitchOpenState = modeSwitchOpenState
    val simpleTracksActions = SimpleTracksActions(
        changeSound = trackSound, setVolume = rhythmVm::setChannelVolume, toggleMute = rhythmVm::toggleMute, toggleSolo = rhythmVm::toggleSolo,
        listenAlone = { key -> rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(key), from = SimpleTracksActions.FROM) },
        listenPadAlone = { lane -> rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)), from = SimpleTracksActions.FROM) },
        holdAlone = rhythmVm::holdAlone,
        delete = { key ->
            when {
                key == com.pocketstudio.model.SongPart.ACID -> rhythmVm.removeAcidLine()
                key.startsWith("inst:") -> key.removePrefix("inst:").toIntOrNull()?.let(rhythmVm::deleteTrack)
                key.startsWith("audio:") -> key.removePrefix("audio:").toIntOrNull()?.let { askRemoveAudioTrack(asks, rhythmVm, it) }
            }
        },
        // Lot COQUILLE-3, DIALOG-69: « Renommer » in a Simple track's sheet names the track for real.
        rename = { key, name -> key.removePrefix("inst:").toIntOrNull()?.let { rhythmVm.renameTrack(it, name) } },
        openPro = { modeSwitchOpen = true },
        openSong = openRemix.takeIf { rhythmVm.project.value.remix.setId != null },
    )
    shell.simpleTracksActions = simpleTracksActions
}
