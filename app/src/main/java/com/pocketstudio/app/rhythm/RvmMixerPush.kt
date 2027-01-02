package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.stripsToClear
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.usedStrips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.routesPad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

// Mixer sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.pushMixer(p: Project = project.value) {
    // Its effects on or off by the scene [p] shows, not the one on screen (C18-rythme-442).
    val outer = pushedProject
    pushedProject = p
    try {
        pushMixerOf(p)
    } finally {
        pushedProject = outer
    }
}

private fun RhythmViewModel.pushMixerOf(p: Project) {
    mixerPushesForTest?.add("all")
    if (!NativeEngine.isAvailable) return
    followFrozenSwitches()
    val frozen = frozenSwitches(p)
    // Only the strips in use: the engine's command queue has room for whole projects.
    val pads = (0 until DrumPattern.PAD_COUNT).filter { p.mixer.channels.getOrNull(Mixer.padChannel(it))?.routesPad() == true }
    val used = usedStrips(p)
    // First the strips of tracks gone (deleted, undone, another project): their effects go in
    // one command, giving their echo, reverb and tape stop memory back before the strips in
    // use ask for it (else an effect there would stay silent live while the export plays it).
    // No solo or mute may linger in the engine either, where a solo would silence the rest.
    stripsToClear(p).forEach { i ->
        NativeEngine.clearInserts(i)
        if (!Mixer.isPad(i)) {
            NativeEngine.setChannelMute(i, false)
            NativeEngine.setChannelSolo(i, false)
        }
    }
    p.mixer.channels.take(NativeEngine.MIXER_CHANNELS).forEachIndexed { i, c ->
        // The master's index (its settings are below) and the strips just emptied.
        if (i == MASTER || i !in used) return@forEachIndexed
        NativeEngine.setChannelVolume(i, c.volume)
        NativeEngine.setChannelPan(i, c.pan)
        val own = frozen[i] ?: Switches(c.mute, c.solo)
        NativeEngine.setChannelMute(i, own.mute || (!NativeEngine.isCapturing && i in liveMutedChannels()))
        NativeEngine.setChannelSolo(i, own.solo)
        pushInserts(i, c.inserts)
        c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(i, bus, level) }
        c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(i, m, v) }
    }
    pushInserts(MASTER, p.mixer.master)
    NativeEngine.setMasterGain(p.mixer.masterGain)
    NativeEngine.setLoudnessTarget(loudnessLufs(p))
    NativeEngine.setMonoBass(p.mixer.monoBassHz)
    pushSidechain(p)
    p.mixer.buses.forEachIndexed { bus, params -> params.forEachIndexed { k, v -> NativeEngine.setBusParam(bus, k, v) } }
    // The Mix tab's drum sounds with their meter: their strip as the project has it (neutral).
    pads.let { routed ->
        for (lane in meteredPads) {
            val ch = Mixer.padChannel(lane)
            if (lane in routed || !metered(lane) || ch >= NativeEngine.MIXER_CHANNELS) continue
            val c = p.mixer.channels.getOrNull(ch) ?: com.pocketstudio.model.Channel()
            NativeEngine.setChannelVolume(ch, c.volume)
            NativeEngine.setChannelPan(ch, c.pan)
            NativeEngine.setChannelMute(ch, c.mute)
            NativeEngine.setChannelSolo(ch, c.solo)
            c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
            c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
        }
    }
    // Pads with effects of their own go through their strip, the others straight into the drums.
    (0 until DrumPattern.PAD_COUNT).forEach { NativeEngine.setPadStrip(it, it in pads || metered(it)) }
    // « Écouter seul » playing: its solos again over the project's.
    applyAlone()
}

/** « Muet » and « Solo » of a strip, as the engine gets them. */
internal data class Switches(val mute: Boolean, val solo: Boolean)

/**
 * MUET-GEL: the strip of each frozen instrument, with the switches it obeys: those of its frozen sound's strip, the only
 * ones the screen shows. In the song that sound plays and the instrument is silent; a part looping, the Live or a take has
 * the instrument play instead. A sound frozen by an older version ([com.pocketstudio.model.AudioTrack.frozenContext] null)
 * left the switches on the instrument: they count too.
 */
internal fun frozenSwitches(p: Project): Map<Int, Switches> = Freeze.frozenIds(p).mapNotNull { id ->
    val audio = Freeze.audioOf(p, id) ?: return@mapNotNull null
    val ch = InstrumentTrack.mixerChannel(id)
    val shown = p.mixer.channels.getOrNull(com.pocketstudio.model.AudioTrack.mixerChannel(audio.id)) ?: return@mapNotNull null
    val own = p.mixer.channels.getOrNull(ch)?.takeIf { audio.frozenContext == null }
    ch to Switches(shown.mute || own?.mute == true, shown.solo || own?.solo == true)
}.toMap()

/** The view models whose frozen tracks are followed. */
private val frozenFollowed: MutableSet<RhythmViewModel> = java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(java.util.WeakHashMap()))

/**
 * A switch touched sends its own strip alone, the frozen sound's: the instrument's follows here, at once (a pad of the Live
 * may be playing it). Its own strip changed, or its column of the Live cut or given back, sends that strip's own switches:
 * the right ones again.
 */
private fun RhythmViewModel.followFrozenSwitches() {
    if (!frozenFollowed.add(this)) return
    viewModelScope.launch(Dispatchers.Main) {
        combine(project, _liveMuted) { p, live -> frozenSwitches(p).map { (ch, s) -> Triple(ch, s, p.mixer.channels.getOrNull(ch)) } to live }
            .distinctUntilChanged()
            .collect { (strips, _) ->
                if (strips.isEmpty() || !NativeEngine.isAvailable || NativeEngine.isCapturing) return@collect
                val cut = liveMutedChannels()
                strips.forEach { (ch, s, _) ->
                    NativeEngine.setChannelMute(ch, s.mute || ch in cut)
                    NativeEngine.setChannelSolo(ch, s.solo)
                }
                applyAlone()
            }
    }
}

/** After a change to a pad's strip: it plays through it only while something there changes the sound. */
internal fun RhythmViewModel.routePad(ch: Int) {
    if (!Mixer.isPad(ch) || !NativeEngine.isAvailable) return
    val c = project.value.mixer.channels.getOrNull(ch) ?: return
    if (c.routesPad()) {
        // Its whole strip first (a strip left from another project must not linger).
        NativeEngine.setChannelVolume(ch, c.volume)
        NativeEngine.setChannelPan(ch, c.pan)
        NativeEngine.setChannelMute(ch, c.mute)
        pushInserts(ch, c.inserts)
        c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
        c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
    }
    NativeEngine.setPadStrip(ch - Mixer.FIRST_PAD, c.routesPad() || metered(ch - Mixer.FIRST_PAD))
    applyAlone()
}
