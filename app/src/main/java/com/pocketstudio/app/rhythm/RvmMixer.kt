package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.map

// Mixer: volume, pan, mute, solo. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setChannelVolumeBody(ch: Int, v: Float) {
    project.value.mixer.channels.getOrNull(ch)?.let { takeGesture(AutoTarget(AutoTarget.VOLUME, ch), v, it.volume) }
    editChannel(ch, "vol") { it.copy(volume = v) }
    recordAutomation(AutoTarget(AutoTarget.VOLUME, ch), v)
}

internal fun RhythmViewModel.setChannelPanBody(ch: Int, pan: Float) {
    project.value.mixer.channels.getOrNull(ch)?.let { takeGesture(AutoTarget(AutoTarget.PAN, ch), (pan + 1f) / 2f, (it.pan + 1f) / 2f) }
    editChannel(ch, "pan") { it.copy(pan = pan) }
    recordAutomation(AutoTarget(AutoTarget.PAN, ch), (pan + 1f) / 2f)
}

// Muted and alone at once means nothing (Benjamin, 2026-11-04): lighting one puts the other out.
internal fun RhythmViewModel.toggleMuteBody(ch: Int) = editChannel(ch, null) { it.copy(mute = !it.mute, solo = it.solo && it.mute) }

internal fun RhythmViewModel.toggleSoloBody(ch: Int) = editChannel(ch, null) { it.copy(solo = !it.solo, mute = it.mute && it.solo) }

/** « Solo actif : tout désactiver »: every track heard again, in one undo step. */
internal fun RhythmViewModel.clearSolosBody() {
    val soloed = project.value.mixer.channels.indices.filter { project.value.mixer.channels[it].solo }
    if (soloed.isEmpty()) return
    session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.map { if (it.solo) it.copy(solo = false) else it })) }
    soloed.forEach { ch ->
        mixerPushesForTest?.add("strip $ch")
        if (NativeEngine.isAvailable && ch < NativeEngine.MIXER_CHANNELS) NativeEngine.setChannelSolo(ch, false)
    }
    applyAlone()  // C18-rythme-243: « Écouter seul » still lit keeps its own solos
}

/** « Tout réentendre » (Prêt à partager ?): strips [chs] no longer muted, in one undo step. */
internal fun RhythmViewModel.unmuteChannelsBody(chs: List<Int>) {
    val before = project.value.mixer.channels
    val muted = chs.filter { before.getOrNull(it)?.mute == true }.toSet()
    if (muted.isEmpty()) return
    session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i in muted) c.copy(mute = false) else c })) }
    muted.forEach { pushStrip(it, before[it]) }
}

// --- Mode simple « Mix » ------------------------------------------------------------------

/** « ↺ Tout à zéro »: every strip back to the assistant's level (0 dB in a song made by hand), the « Sortie » to its start too (V2-010), one undo step. */
internal fun RhythmViewModel.resetMixLevelsBody() {
    val p = project.value
    if (p.mixer.atStartVolumes() == p.mixer) return
    session.edit { it.copy(mixer = it.mixer.atStartVolumes()) }
    pushMixer()
    saidDone(tr("Volumes remis au départ."))  // T17-41
}

/** A fader touched twice: back to 0 dB, an undo step of its own. */
internal fun RhythmViewModel.resetChannelVolumeBody(ch: Int) {
    val now = project.value.mixer.channels.getOrNull(ch)?.volume ?: return
    if (now == Mixer.DEFAULT_VOLUME) return
    editChannel(ch, null) { it.copy(volume = Mixer.DEFAULT_VOLUME) }
}

/** A mix tip's one-tap fix ([com.pocketstudio.model.guide.MixTips]), one undo step. */
internal fun RhythmViewModel.applyMixTipBody(tip: com.pocketstudio.model.guide.MixTip) {
    val p = project.value
    val next = com.pocketstudio.model.guide.MixTips.apply(p, tip)
    if (next == p) return
    session.edit { com.pocketstudio.model.guide.MixTips.apply(it, tip) }
    pushMixer()
}

internal fun RhythmViewModel.editChannel(ch: Int, key: String?, transform: (com.pocketstudio.model.Channel) -> com.pocketstudio.model.Channel) {
    val before = project.value.mixer.channels.getOrNull(ch)
    session.edit(key?.let { "mix-$ch-$it" }) { p ->
        val channels = p.mixer.channels.toMutableList()
        channels[ch] = transform(channels[ch])
        p.copy(mixer = p.mixer.copy(channels = channels))
    }
    pushStrip(ch, before)
}

internal fun RhythmViewModel.setSendBody(ch: Int, bus: Int, level: Float) {
    val v = level.coerceIn(0f, 1f)
    takeGesture(AutoTarget(AutoTarget.SEND, ch, bus), v, project.value.mixer.channels.getOrNull(ch)?.sends?.getOrNull(bus) ?: 0f)
    session.edit("mix-$ch-send-$bus") { p ->
        val channels = p.mixer.channels.toMutableList()
        channels[ch] = channels[ch].let { c -> c.copy(sends = c.sends.mapIndexed { b, old -> if (b == bus) v else old }) }
        p.copy(mixer = p.mixer.copy(channels = channels))
    }
    if (NativeEngine.isAvailable) NativeEngine.setSend(ch, bus, v)
    routePad(ch)
    recordAutomation(AutoTarget(AutoTarget.SEND, ch, bus), v)
}

internal fun RhythmViewModel.setBusParamBody(bus: Int, param: Int, value: Float) {
    val v = value.coerceIn(0f, 1f)
    session.edit("bus-$bus-$param") { p ->
        val buses = p.mixer.buses.mapIndexed { b, ps -> if (b == bus) ps.mapIndexed { k, old -> if (k == param) v else old } else ps }
        p.copy(mixer = p.mixer.copy(buses = buses))
    }
    if (NativeEngine.isAvailable) NativeEngine.setBusParam(bus, param, v)
    recordAutomation(AutoTarget(AutoTarget.BUS_PARAM, 0, bus, param), v)
}
