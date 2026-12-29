package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.usedStrips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.routesPad

// One channel sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Strip [ch] changed from [before]: only what changed there goes to the engine (a fader moved
 * live sends its volume, not the whole mixer). The master, a strip not in use, or a pad strip
 * that starts or stops having a sound of its own: the whole mixer, as [pushMixer] does it.
 */
internal fun RhythmViewModel.pushStrip(ch: Int, before: com.pocketstudio.model.Channel?) {
    val p = project.value
    val c = p.mixer.channels.getOrNull(ch) ?: return
    val pad = Mixer.isPad(ch)
    if (before == null || ch == MASTER || ch >= NativeEngine.MIXER_CHANNELS || ch !in usedStrips(p) || (pad && before.routesPad() != c.routesPad())) {
        pushMixer(p)
        return
    }
    mixerPushesForTest?.add("strip $ch")
    if (!NativeEngine.isAvailable) return
    if (c.volume != before.volume) NativeEngine.setChannelVolume(ch, c.volume)
    if (c.pan != before.pan) NativeEngine.setChannelPan(ch, c.pan)
    if (c.mute != before.mute) NativeEngine.setChannelMute(ch, c.mute || (!NativeEngine.isCapturing && ch in liveMutedChannels()))
    if (c.solo != before.solo) NativeEngine.setChannelSolo(ch, c.solo)
    if (c.inserts != before.inserts) pushInserts(ch, c.inserts)
    c.sends.forEachIndexed { bus, level -> if (before.sends.getOrNull(bus) != level) NativeEngine.setSend(ch, bus, level) }
    c.macros.forEachIndexed { m, v -> if (before.macros.getOrNull(m) != v) NativeEngine.setMacro(ch, m, v) }
    if (c.mute != before.mute || c.solo != before.solo) applyAlone()
}
