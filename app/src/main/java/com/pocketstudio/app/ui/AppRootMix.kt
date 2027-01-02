package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.longFxCount
import com.pocketstudio.model.soundKindOf
import com.pocketstudio.model.track
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The mixer's strips and what its buttons do. Out of AppRoot.kt (lot decoupe-approot).

/** The mixer channel of the track worked on in [tab]: another track chosen in the same tab counts too (C18-rythme-431). */
@Composable
internal fun WorkChannel(tab: AppTab, rhythmVm: RhythmViewModel, set: (Int) -> Unit) {
    val now by androidx.compose.runtime.rememberUpdatedState(set)
    LaunchedEffect(tab) {
        when (tab) {
            AppTab.Rythme -> now(0)
            AppTab.Acide -> now(com.pocketstudio.model.AutoTarget.ACID_CHANNEL)
            AppTab.Synthe -> rhythmVm.selectedTrack.collect { now(com.pocketstudio.model.InstrumentTrack.mixerChannel(it)) }
            else -> {}
        }
    }
}

/** « Partager » of Mix on its file; gone from the phone, it is said, and made again on a touch (C18-fichiers-39). */
@Composable
internal fun rememberMixShare(vm: RhythmViewModel): (List<java.io.File>) -> Boolean =
    com.pocketstudio.app.export.rememberFileShare(tr("Partager le morceau"), tr("Refaire l'export")) { gone ->
        if (gone.all { it.extension == "mid" }) vm.exportMidi() else vm.exportWav()
    }

/**
 * Drums, acid, every instrument track in its colour, then the remix. Tour 8 (D7): the Sons page's rule (tracksUiOf's
 * filter) is the one source of the tracks named: the first track deleted and still blank, or hidden by a tutorial
 * ([hideFirst]), is no strip either, so the Mixer and the Sons name the same tracks, in the same order.
 */
fun mixerStrips(p: com.pocketstudio.model.Project, hideFirst: Boolean = false): List<com.pocketstudio.app.mixer.StripInfo> =
    listOf(com.pocketstudio.app.mixer.StripInfo(0, "Batterie"), com.pocketstudio.app.mixer.StripInfo(1, com.pocketstudio.model.DefaultNames.ACID)) +
        p.instrumentTracks.filter { !((hideFirst || p.firstTrackDeleted) && it.id == 0) }.map { t ->
            com.pocketstudio.app.mixer.StripInfo(com.pocketstudio.model.InstrumentTrack.mixerChannel(t.id), t.name, com.pocketstudio.ui.trackColor(t.color))
        } +
        p.audioTracks.map { t ->
            com.pocketstudio.app.mixer.StripInfo(com.pocketstudio.model.AudioTrack.mixerChannel(t.id), t.name, com.pocketstudio.app.audiotracks.audioTrackColor(t))
        } +
        // Step 5a: the song's group strip, named after it (its four stems under it, see SongTracksCard).
        (
            p.remix.takeIf { it.setId != null }?.let { com.pocketstudio.app.mixer.StripInfo(3, it.name.ifBlank { "Remix" }, com.pocketstudio.app.remix.SONG_COLOR) }
                ?: com.pocketstudio.app.mixer.StripInfo(3, "Remix")
        )

/**
 * T12-40: the Pro console's strips: [mixerStrips] without the acid and the remix a song does not have. One stays when
 * the song plays it, when something was set on it (its fader, its effects, an automation), so no setting is out of
 * reach, and the acid's all along a tutorial (U27: its steps point at it before its first note).
 */
internal fun songStrips(p: Project, hideFirst: Boolean = false, tuto: Boolean = false): List<com.pocketstudio.app.mixer.StripInfo> {
    fun touched(ch: Int) = p.automation.any { it.target.ch == ch } ||
        p.mixer.channels.getOrNull(ch).let { it != null && it != com.pocketstudio.model.Channel() }
    return mixerStrips(p, hideFirst).filter { s ->
        when (s.ch) {
            1 -> tuto || acidPlays(p) || touched(1)
            // The live pads play through the Remix strip too.
            3 -> !p.remix.setId.isNullOrEmpty() || p.live.all.any { it != null } || touched(3)
            else -> true
        }
    }
}

/** What the effects box does, wherever it shows (one box for every sound). */
fun effectsActions(vm: RhythmViewModel): MixerActions = MixerActions(
    setInsertType = vm::setInsertType,
    setInsertParam = vm::setInsertParam,
    setSend = vm::setSend,
    quick = quickFxActions(vm),
    setInsertBypass = vm::setInsertBypass,
    moveInsert = vm::moveInsert,
    kindOf = { ch -> vm.project.value.soundKindOf(ch) },
    longFxCount = { type -> vm.project.value.mixer.longFxCount(type) },
    cpuBusy = vm.cpuBusy,
    setInsertScenes = vm::setInsertScenes,
    scenes = vm.sceneLabels,
    meters = vm.meters,
    watchMeters = vm::pollMeters,
    reductions = vm.reductions,
)

/** A strip's quick controls and ready-made effects (hold to listen, starred ones kept on the phone). */
fun quickFxActions(vm: RhythmViewModel): com.pocketstudio.app.mixer.QuickFxActions = com.pocketstudio.app.mixer.QuickFxActions(
    vm::setMacro, vm::setMacroPair, vm::applyFx,
    audition = vm::auditionFx,
    favourites = SettingsStore.favouriteFx,
    toggleFavourite = { id -> SettingsStore.toggleFavouriteFx(vm.getApplication(), id) },
)

/**
 * Settings a MIDI knob can move: the instrument's sound, live effects, tempo, then the mixer. C18T-76B: a model [track]
 * plays that does not hear « Déclin » nor « Couleur » is not offered them, as on its page of knobs ([KnobPages]).
 */
fun learnTargets(p: Project, strips: List<com.pocketstudio.app.mixer.StripInfo>, track: Int): List<com.pocketstudio.model.AutoTarget> {
    val t = com.pocketstudio.model.MidiMapping
    val heard = if (p.track(track).engine != 1) null else com.pocketstudio.app.midi.KnobPages.slots(com.pocketstudio.app.midi.KnobScreen.Synthe, p, track, strips)
        .map { it.target.target }.filter { it.kind == com.pocketstudio.model.AutoTarget.PLAITS }.map { it.param }
    return com.pocketstudio.app.synth.SYNTH_LABELS.map { (index, _) -> com.pocketstudio.model.AutoTarget(t.SYNTH, param = index) } +
        (1..com.pocketstudio.model.PlaitsPatch.PARAMS.size).filter { heard == null || it in heard }.map { com.pocketstudio.model.AutoTarget(t.PLAITS, param = it) } +
        listOf(0, 1).map { com.pocketstudio.model.AutoTarget(t.PERFORMANCE, param = it) } +
        com.pocketstudio.model.AutoTarget(t.TEMPO) +
        com.pocketstudio.app.mixer.automationTargets(p.mixer.channels, p.mixer.master, strips)
}

/** What a MIDI knob moves, in words. */
fun controlLabel(target: com.pocketstudio.model.AutoTarget, p: Project, strips: List<com.pocketstudio.app.mixer.StripInfo>): String =
    when (target.kind) {
        com.pocketstudio.model.MidiMapping.SYNTH ->
            tr("Synthé : %s (piste choisie)", com.pocketstudio.app.synth.SYNTH_LABELS.firstOrNull { it.first == target.param }?.second ?: tr("réglage"))
        com.pocketstudio.model.MidiMapping.PLAITS ->
            tr("Plaits : %s (piste choisie)", tr(com.pocketstudio.model.PlaitsPatch.PARAMS.getOrElse(target.param - 1) { "réglage" }))
        com.pocketstudio.model.MidiMapping.PERFORMANCE -> if (target.param == 0) tr("Effet live : filtre") else tr("Effet live : résonance")
        com.pocketstudio.model.MidiMapping.TEMPO -> tr("Tempo (60 à 200 BPM)")
        else -> com.pocketstudio.app.mixer.automationLabel(target, p.mixer.channels, p.mixer.master, strips)
    }

/**
 * The Mode simple's « Mix » tab on the project's own mixer (the console's state: one source of
 * truth, every change undoable): the meters polled while it shows, the tip worked out a moment
 * after the faders stop.
 */
@Composable
internal fun SimpleMixTab(vm: RhythmViewModel) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val loopPart by vm.loopPart.collectAsStateWithLifecycle()
    val alone by vm.alone.collectAsStateWithLifecycle()
    // Read only by the meters when they draw (and the « Sortie »'s words when they change).
    val meters = vm.meters.collectAsStateWithLifecycle()
    val loudness = vm.loudness.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.pollMeters() } }
    // The words as « Sortie » shows them (held, 4 a second at most): the tip follows this very value, never the raw reading.
    val outWords = com.pocketstudio.app.mixer.rememberOutputWords({ meters.value }, { loudness.value })
    // « Ça sature » followed here, not in this tab's composition (tour 5 « mixwake »): it comes and goes with the music.
    val tip by androidx.compose.runtime.produceState<com.pocketstudio.model.guide.MixTip?>(null, project.mixer, project.guide.measures) {
        androidx.compose.runtime.snapshotFlow { outWords.value == com.pocketstudio.app.mixer.OutputWords.CLIP }
            .collectLatest { clipping ->
                kotlinx.coroutines.delay(150)
                value = com.pocketstudio.model.guide.MixTips.of(vm.project.value, clipping).firstOrNull()
            }
    }
    val looping = transport.playing && loopPart && alone == null
    // Tour 5 « mixwake »: built again only when what it shows changes. « Ça sature » coming and going with the music
    // (read above for the tip) composed this tab again, and a new SimpleMixUi composed every strip again with it.
    val ui = remember(project, looping, alone, tip) {
        val tracks = simpleTracks(project, mix = true)
        com.pocketstudio.app.mixer.SimpleMixUi(
            projectName = com.pocketstudio.model.DefaultNames.shown(project.name),
            tracks = tracks,
            padVolumes = tracks.flatMap { it.pads }.associate { it.lane to (project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(it.lane))?.volume ?: com.pocketstudio.model.Mixer.DEFAULT_VOLUME) },
            padMutes = tracks.flatMap { it.pads }.map { it.lane }.filter { project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(it))?.mute == true }.toSet(),
            masterDb = project.mixer.masterDb,
            looping = looping,
            listening = alone,
            tip = tip,
        )
    }
    val from = com.pocketstudio.app.mixer.SimpleMixActions.FROM
    val actions = remember(vm) {
        com.pocketstudio.app.mixer.SimpleMixActions(
            setVolume = vm::setChannelVolume, resetVolume = vm::resetChannelVolume, toggleMute = vm::toggleMute, setMasterDb = vm::setMasterDb,
            listenAlone = { key -> vm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(key), from = from) },
            listenPadAlone = { lane -> vm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)), from = from) },
            holdAlone = vm::holdAlone,
            loop = {
                if (vm.transport.value.playing && vm.loopPart.value && vm.alone.value == null) vm.togglePlay()
                else {
                    vm.stopAlone()
                    vm.setLoopPart(true)
                    if (!vm.transport.value.playing) vm.togglePlay()
                }
            },
            resetAll = vm::resetMixLevels, applyTip = vm::applyMixTip, meterPads = vm::meterPads,
        )
    }
    com.pocketstudio.app.mixer.SimpleMixScreen(ui, { meters.value }, { loudness.value }, actions, words = { outWords.value })
}

/**
 * The Mixeur's visit number (saved across rotations): it changes once for each visit, so a key on it starts the
 * Mixeur again at the top each time it is shown again.
 */
@Composable
internal fun rememberMixerVisit(tab: AppTab): Int {
    var mixerVisit by rememberSaveable { mutableIntStateOf(0) }
    // The tab last seen: written in an effect only, never read while composing (no pass of its own).
    var seenTab by rememberSaveable { mutableStateOf(tab) }
    // Leaving the Mixeur turns its number, so the next visit arrives with it already new (one pass, no write
    // while composing, a rotation on the Mixeur counts nothing).
    LaunchedEffect(tab) {
        if (seenTab == AppTab.Mixeur && tab != AppTab.Mixeur) mixerVisit++
        seenTab = tab
    }
    return mixerVisit
}
