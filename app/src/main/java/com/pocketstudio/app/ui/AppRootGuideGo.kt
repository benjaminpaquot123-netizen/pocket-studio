package com.pocketstudio.app.ui

import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// Where Le Guide's « Y aller » goes. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun GuideGoes(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    val navPrefs = shell.navPrefs
    var partsView by shell.partsViewState
    var guideOpen by shell.guideOpenState
    var overviewScene by shell.overviewSceneState
    var overviewCh by shell.overviewChState
    var mixerFocus by shell.mixerFocusState
    var tempoSheetOpen by shell.tempoSheetOpenState
    var showVideo by shell.showVideoState
    var soundChooserTrack by shell.soundChooserTrackState
    var layersTrack by shell.layersTrackState
    var songChordsOpen by shell.songChordsOpenState
    val trail = shell.trail
    val shareStudio = shell.shareStudio
    val asks = shell.asks
    var songGuideOpen by shell.songGuideOpenState
    var audioPage by shell.audioPageState
    val go = shell.go
    val toolPage by shell.toolPageState
    val here = shell.here
    val openRemix = shell.openRemix
    var melodyShownFor by shell.melodyShownForState
    var notesRequest by shell.notesRequestState
    var kitSheetOpen by shell.kitSheetOpenState
    var acidSheetOpen by shell.acidSheetOpenState
    var modeAsk by shell.modeAskState
    var guideSpot by shell.guideSpotState
    var guideLedToKeys by shell.guideLedToKeysState
    var guidePad by shell.guidePadState
    var guideOpenedOn by shell.guideOpenedOnState
    // --- as it was in AppRoot()
    val guideGo: (com.pocketstudio.app.guide.GuideGo) -> Unit = { g ->
        val from = here()
        // CMA-104: the keys' page keeps the Guide's bar when the Guide itself led there (its bubble names the bar).
        guideLedToKeys = g is com.pocketstudio.app.guide.GuideGo.Record || g is com.pocketstudio.app.guide.GuideGo.Notes ||
            (g is com.pocketstudio.app.guide.GuideGo.Tab && g.tab == AppTab.Synthe && g.spots.isNotEmpty())
        when (g) {
            is com.pocketstudio.app.guide.GuideGo.Tab -> {
                g.audioPage?.let { audioPage = it }
                if (g.partsView) { partsView = true; navPrefs.partsView = true }
                go(g.tab)
                g.mixer?.let { mixerFocus = it }
                // The screen whole, its control lit: the panel folds (its card stays chosen, one touch away).
                guideOpen = false
                if (g.spots.isNotEmpty()) guideSpot = g.spots
            }
            com.pocketstudio.app.guide.GuideGo.Tempo -> tempoSheetOpen = true
            com.pocketstudio.app.guide.GuideGo.Chords -> songChordsOpen = true
            // Audit final: the track the Guide picks stays picked (the Clavier's first visit no longer swaps it for the melody's).
            is com.pocketstudio.app.guide.GuideGo.Sound -> { melodyShownFor = rhythmVm.projectId; rhythmVm.selectTrack(g.track); soundChooserTrack = g.track }
            is com.pocketstudio.app.guide.GuideGo.Layers -> { melodyShownFor = rhythmVm.projectId; rhythmVm.selectTrack(g.track); layersTrack = g.track }
            com.pocketstudio.app.guide.GuideGo.Kit -> kitSheetOpen = true
            // Audit final: one pad's sound (the kick's « Autre idée de son »), on the Rythme tab.
            // C18T-43: over the page one is on; the sheet closed, one is still there.
            is com.pocketstudio.app.guide.GuideGo.Pad -> if (tab == AppTab.Rythme) guidePad = g.lane else asks.pad = g.lane
            com.pocketstudio.app.guide.GuideGo.AcidSound -> acidSheetOpen = true
            // Audit final: « Générer une ligne Acid 303 » makes the line (a song without one), then offers its sounds.
            // F01 (SEA-72): the line is written whenever the 303 has none (a bass track beside it no longer
            // stops it), then its own screen shows it under its sounds' sheet (closed, the new line in sight).
            com.pocketstudio.app.guide.GuideGo.AcidGenerate -> {
                if (com.pocketstudio.app.guide.GuideNav.needsAcidLine(rhythmVm.project.value)) rhythmVm.generateAcid()
                go(AppTab.Acide)
                guideOpen = false
                acidSheetOpen = true
            }
            is com.pocketstudio.app.guide.GuideGo.Notes -> { melodyShownFor = rhythmVm.projectId; rhythmVm.selectTrack(g.track); notesRequest++; go(AppTab.Synthe); guideOpen = false }
            com.pocketstudio.app.guide.GuideGo.WhatPlays -> { overviewCh = -1; overviewScene = -1 }
            com.pocketstudio.app.guide.GuideGo.Share -> shareStudio()
            com.pocketstudio.app.guide.GuideGo.Video -> showVideo = true
            // G5: « Ton morceau est prêt »'s « Écouter » (about 8 bars before the first Drop) and « Depuis le début ».
            is com.pocketstudio.app.guide.GuideGo.Play -> when {
                rhythmVm.project.value.song.isEmpty() -> if (!rhythmVm.transport.value.playing) rhythmVm.togglePlay()
                g.fromDrop -> rhythmVm.listenFromDrop()
                else -> rhythmVm.listenFromStart()
            }
            com.pocketstudio.app.guide.GuideGo.SongGuide -> songGuideOpen = true
            // A song in another style is a new project: « Simple ou Pro ? » first.
            com.pocketstudio.app.guide.GuideGo.NewStyle -> modeAsk = START_NEW_STYLE
            com.pocketstudio.app.guide.GuideGo.Remix -> { guideOpen = false; openRemix() }
            is com.pocketstudio.app.guide.GuideGo.Record -> {
                melodyShownFor = rhythmVm.projectId
                rhythmVm.selectTrack(g.track)
                keysInTheSongsKey(rhythmVm)
                go(AppTab.Synthe)
                guideOpen = false
                guideSpot = listOf("record_start")
            }
        }
        // The Guide led here: its panel, when it stays open, is at home on this screen (tour 6, G1). Written, not cleared:
        // a choice that changes no screen (« Écouter », the tempo) left it empty, and the next screen the user went to
        // became the panel's home (review of the lot).
        guideOpenedOn = if (guideOpen) tab to toolPage else null
        if (tab != from.tab) trail.leave(from, tab)  // T17: « Voir le réglage » is a link, Retour comes back
    }
    shell.guideGo = guideGo
}

/**
 * T18-16, V2-114: « Ouvrir le clavier » of the Guide's card shows the notes of the song's key only (« Gamme »), when the
 * song has one. The chips above the keys still choose the full piano.
 */
private fun keysInTheSongsKey(vm: com.pocketstudio.app.rhythm.RhythmViewModel) {
    if (vm.project.value.harmony.scale == com.pocketstudio.model.Scale.Off) return
    com.pocketstudio.app.settings.SettingsStore.update(vm.getApplication()) { it.copy(keyLayout = com.pocketstudio.app.settings.KeyLayout.Scale) }
}
