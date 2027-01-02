package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.longFxLimitNotice
import com.pocketstudio.model.longFxOverLimit
import com.pocketstudio.model.routesPad
import com.pocketstudio.model.withFx
import kotlinx.coroutines.flow.first

// Effect tried before it is kept. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Hold-to-listen: ready-made effect [presetId] heard on strip [ch] as if chosen, nothing
 * written (no undo step, the project unchanged); null: the strip back to what is saved. Refused
 * (said) when it would need more long effects than the engine holds.
 */
internal fun RhythmViewModel.auditionFxBody(ch: Int, presetId: String?) {
    // Let go after the strip shown changed under the finger: the strip actually heard comes back (and its ▶ stops).
    if (presetId == null) _auditioning.value?.first?.let { held -> if (held != ch) return auditionFx(held, null) }
    if (ch !in 0 until Mixer.CHANNELS || ch == MASTER) return
    val saved = project.value.mixer.channels.getOrNull(ch) ?: return
    val preset = presetId?.let { FxPresets.byId(it) ?: return }
    val heard = if (preset == null) saved else saved.withFx(preset)
    if (preset != null) {
        val channels = project.value.mixer.channels.toMutableList().also { it[ch] = heard }
        project.value.mixer.copy(channels = channels).longFxOverLimit(project.value.mixer)?.let {
            _notice.value = longFxLimitNotice(it)
            return
        }
    } else if (_auditioning.value?.first != ch) {
        return
    }
    _auditioning.value = preset?.let { ch to it.id }
    pushHeard(ch, heard)
    // DIALOG-05: the song stopped, holding plays it so the ambience is heard; letting go stops it again.
    // C18-rythme-236: not while the Remix song loads: this ▶ would wait for it and start it once let go, or call off the
    // user's own ▶ that waits.
    if (preset != null) {
        if (!_transport.value.playing && !remixStillLoading()) {
            togglePlay()
            auditionStartedPlay = true
        }
    } else if (auditionStartedPlay) {
        auditionStartedPlay = false
        if (_transport.value.playing) togglePlay()
    }
}

internal fun RhythmViewModel.pushHeard(ch: Int, heard: com.pocketstudio.model.Channel) {
    if (!NativeEngine.isAvailable) return
    // C18-rythme-246 and 417: with its meter shown, a pad keeps its own strip, given back what is saved below.
    if (Mixer.isPad(ch) && !heard.routesPad() && !metered(ch - Mixer.FIRST_PAD)) {
        NativeEngine.setPadStrip(ch - Mixer.FIRST_PAD, false)
        applyAlone()  // heard alone, it keeps its own strip too
        return
    }
    pushInserts(ch, heard.inserts)
    heard.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
    heard.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
    if (Mixer.isPad(ch)) {
        NativeEngine.setChannelVolume(ch, heard.volume)
        NativeEngine.setChannelPan(ch, heard.pan)
        NativeEngine.setChannelMute(ch, heard.mute && _alone.value?.target?.pads?.contains(ch - Mixer.FIRST_PAD) != true)
        NativeEngine.setPadStrip(ch - Mixer.FIRST_PAD, true)
    }
}
