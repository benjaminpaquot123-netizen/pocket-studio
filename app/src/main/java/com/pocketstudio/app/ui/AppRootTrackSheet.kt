package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.guide.reuseMotif
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// A track's sheet, its layers, its sound, its chords, its automation. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun TrackSheets(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val navPrefs = shell.navPrefs
    var partsView by shell.partsViewState
    var soundChooserTrack by shell.soundChooserTrackState
    var trackSheetKey by shell.trackSheetKeyState
    var layersTrack by shell.layersTrackState
    var songChordsOpen by shell.songChordsOpenState
    val trail = shell.trail
    var fxChannel by shell.fxChannelState
    val go = shell.go
    val here = shell.here
    // --- as it was in AppRoot()
    // G3: a track's sheet; its layers and its sound open over it (the sheet waits underneath).
    trackSheetKey?.let { key ->
        com.pocketstudio.app.guide.TrackSheetRoute(
            rhythmVm, key, close = { trackSheetKey = null; rhythmVm.dismissNotice() },
            changeSound = { id -> rhythmVm.selectTrack(id); soundChooserTrack = id },
            layers = { id -> rhythmVm.selectTrack(id); layersTrack = id },
            effects = { ch -> fxChannel = ch },
            reuse = { from, to ->
                // T18-16, V2-138: put in the part chosen, then the song's parts, where it shows.
                com.pocketstudio.model.guide.GuideTrack.partKey(key)?.let { rhythmVm.reuseMotif(it, from, to) }
                trackSheetKey = null; partsView = true; navPrefs.partsView = true; trail.leave(here(), AppTab.Morceau); go(AppTab.Morceau)
            },
        )
    }
    TrackOnLoan(shell)
    // Phase 37: « Accords du morceau » (Morceau, Gamme et accords) and a knob's « Automatiser ».
    if (songChordsOpen) com.pocketstudio.app.session.SongChordsRoute(rhythmVm, close = { songChordsOpen = false })
    val automateTarget by rhythmVm.automateTarget.collectAsStateWithLifecycle()
    automateTarget?.let { target -> com.pocketstudio.app.mixer.AutomateLaneRoute(rhythmVm, target, close = rhythmVm::closeAutomateLane) }
    // An instrument downloaded (from the chooser or the library): the tracks waiting for it get it.
    val installedPacks by libraryVm.packs.collectAsStateWithLifecycle()
    LaunchedEffect(installedPacks.installed) { rhythmVm.instrumentsChanged() }
}

@Composable
@NonRestartableComposable
internal fun TrackSettingsState(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    // --- as it was in AppRoot()
    // The instrument tracks for the Sons space's chips ([bar]) or for the synth screen's own use.
    // « Tuto de A à Z »: the first track hidden while it is still blank (set below, once the tutorial is known).
    val tutoHidesFirstState = remember { mutableStateOf(false) }
    var tutoHidesFirst by tutoHidesFirstState
    shell.tutoHidesFirstState = tutoHidesFirstState
    // Round 2, n° 25: « Réglages du son » of a track's menu, asked (each touch rings the settings once more).
    val soundSettingsAskedState = remember { mutableIntStateOf(0) }
    var soundSettingsAsked by soundSettingsAskedState
    shell.soundSettingsAskedState = soundSettingsAskedState
    // DIALOG-103: the sound's settings asked from the track's menu keep the whole page, until the synth is left.
    val settingsTakeTheBarState = rememberSaveable { mutableStateOf(false) }
    var settingsTakeTheBar by settingsTakeTheBarState
    shell.settingsTakeTheBarState = settingsTakeTheBarState
    LaunchedEffect(tab) { if (tab != AppTab.Synthe) settingsTakeTheBar = false }
    // DIALOG-82: read while the chips are built, so a sound kept under a new name shows it at once.
    val keptFavoritesState = rhythmVm.favorites.collectAsStateWithLifecycle()
    val keptFavorites by keptFavoritesState
    shell.keptFavoritesState = keptFavoritesState
}

/** The sounds asked from a track's own name, not by the Guide (whose panel may be open under it). */
internal object SoundsOfATrack {
    private var asked = false
    fun ask() { asked = true }
    fun take(): Boolean = asked.also { asked = false }
}

/**
 * « Changer le son » and « Couches » of the track asked. T18-18, V2-135: opened for another track they choose that track,
 * so closed they give the user's own back, wherever they were opened from (a track's sheet, its ⋮, its name in Structure).
 * The Guide's own steps alone keep their track chosen: it goes on with it.
 */
@Composable
private fun TrackOnLoan(shell: Shell) {
    val vm = shell.rhythmVm
    var sounds by shell.soundChooserTrackState
    var layers by shell.layersTrackState
    val guideOpen by shell.guideOpenState
    val sheet by shell.trackSheetKeyState
    val chosen = vm.selectedTrack.collectAsStateWithLifecycle().value
    // The track chosen while nothing was open for another one.
    var mine by rememberSaveable { mutableIntStateOf(chosen) }
    val track = layers ?: sounds
    if (track == null) {
        SideEffect { mine = chosen }
        return
    }
    val byGuide = rememberSaveable(track) { !SoundsOfATrack.take() && guideOpen && sheet == null }
    val giveBack = {
        // Not a track gone meanwhile, nor over another one chosen since.
        val back = mine
        if (!byGuide && back != track && vm.selectedTrack.value == track && vm.project.value.instrumentTracks.any { it.id == back }) vm.selectTrack(back)
    }
    layers?.let { com.pocketstudio.app.sounds.PresetStars { com.pocketstudio.app.guide.LayersEditorRoute(vm, it, close = { layers = null; giveBack() }) } }
    val close = { sounds = null; giveBack() }
    sounds?.let { SoundChooserSheet(vm, it, close = close, real = realInstrumentsUi(vm, shell.libraryVm, it, close)) }
}
