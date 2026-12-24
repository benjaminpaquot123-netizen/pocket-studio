package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.stripsToClear
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.usedStrips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.routesPad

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
        NativeEngine.setChannelMute(i, c.mute || (!NativeEngine.isCapturing && i in liveMutedChannels()))
        NativeEngine.setChannelSolo(i, c.solo)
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
