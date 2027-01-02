package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import kotlinx.coroutines.flow.map

// Live columns: mute, 303 and return. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Audit ultra round 3, zone 1, n° 3 (seat E d): the Live columns cut outside the Live page: their strip muted in Mix,
 * or the remix with all its parts muted (a song put in « muette, pour la découper »). Their blocks said « joue » and
 * the column's speaker « Son », but nothing was heard: the Live page shows them muted.
 */
internal fun RhythmViewModel.liveCutElsewhereBody(p: Project): Set<String> {
    val heard = heardSwitches(p)
    return (0 until LiveSlots.COUNT).mapNotNullTo(HashSet()) { slot ->
        val key = LiveSlots.key(slot)
        val strip = liveChannel(key)?.let { heard.getOrNull(it)?.mute == true || silencedBySolo(heard, it) } == true
        val parts = slot == LiveSlots.REMIX && p.remix.setId != null && p.remix.stems.isNotEmpty() && p.remix.stems.all { it.mute }
        key.takeIf { strip || parts }
    }
}

/** MUET-GEL: « Muet » and « Solo » of every strip as the engine gets them: a frozen instrument's are its frozen sound's. */
private fun heardSwitches(p: Project): List<Switches> {
    val frozen = frozenSwitches(p)
    return p.mixer.channels.mapIndexed { i, c -> frozen[i] ?: Switches(c.mute, c.solo) }
}

/** C18-live-25: strip [ch] silent because others are alone (the engine's rule, Mixer.cpp updateTargets: a soloed pad keeps the drums' strip on). */
private fun silencedBySolo(channels: List<Switches>, ch: Int): Boolean {
    if (channels.getOrNull(ch)?.solo != false) return false
    val pads = channels.indices.any { Mixer.isPad(it) && channels[it].solo }
    if (ch == 0 && pads) return false
    return pads || channels.indices.any { !Mixer.isPad(it) && it != Mixer.MASTER && channels[it].solo }
}

/** M: track [key] silent at once, or heard again (not written in the project). */
internal fun RhythmViewModel.toggleLiveMuteBody(key: String) {
    // Round 3, zone 1, n° 3: shown muted because Mix cuts it: the touch gives it back there (one undo step), and says so.
    if (key !in _liveMuted.value && key in liveCutElsewhere()) return soundBackFromMix(key)
    val ch = liveChannel(key) ?: return
    val muted = _liveMuted.value.let { if (key in it) it - key else it + key }
    _liveMuted.value = muted
    if (NativeEngine.isAvailable) NativeEngine.setChannelMute(ch, key in muted || heardSwitches(project.value).getOrNull(ch)?.mute == true)
}

/**
 * The strips whose « Muet » silences strip [ch]: its own, or its frozen sound's for a frozen instrument (and its own too when
 * an older version froze it, see [frozenSwitches]; otherwise what its own strip keeps is not heard, and stays).
 */
private fun mutedStrips(p: Project, ch: Int): List<Int> {
    val audio = p.instrumentTracks.firstOrNull { InstrumentTrack.mixerChannel(it.id) == ch }?.let { Freeze.audioOf(p, it.id) }
    val obeyed = if (audio == null) listOf(ch) else listOfNotNull(AudioTrack.mixerChannel(audio.id), ch.takeIf { audio.frozenContext == null })
    return obeyed.filter { p.mixer.channels.getOrNull(it)?.mute == true }
}

internal fun RhythmViewModel.soundBackFromMix(key: String) {
    val ch = liveChannel(key) ?: return
    val before = project.value
    val strips = mutedStrips(before, ch)
    // Silent because others are alone: those are no longer, as « Solo actif : tout désactiver ».
    val solos = if (silencedBySolo(heardSwitches(before), ch)) before.mixer.channels.indices.filter { before.mixer.channels[it].solo } else emptyList()
    val parts = LiveSlots.of(key) == LiveSlots.REMIX && before.remix.stems.all { it.mute }
    session.edit { p ->
        var q = p
        if (strips.isNotEmpty()) q = q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c -> if (i in strips) c.copy(mute = false) else c }))
        if (solos.isNotEmpty()) q = q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.map { if (it.solo) it.copy(solo = false) else it }))
        if (parts) q = q.copy(remix = q.remix.copy(stems = q.remix.stems.map { it.copy(mute = false) }))
        q
    }
    strips.forEach { pushStrip(it, before.mixer.channels[it]) }
    solos.forEach { pushStrip(it, before.mixer.channels[it]) }
    if (parts) pushRemix()
    val name = if (LiveSlots.of(key) == LiveSlots.REMIX) before.remix.name.ifBlank { tr("Remix") } else liveColumnName(before, key)
    _notice.value = tr("« %s » était coupé dans Mix : il joue de nouveau.", name)
}

/** A Live column's name as Mix shows it. */
internal fun RhythmViewModel.liveColumnName(p: Project, key: String): String = when (val slot = LiveSlots.of(key)) {
    LiveSlots.DRUMS -> tr("Batterie")
    LiveSlots.ACID -> "Acid 303"
    null -> key
    else -> (LiveSlots.audioOf(slot)?.let { id -> p.audioTracks.firstOrNull { it.id == id }?.name }
        ?: p.instrumentTracks.firstOrNull { it.id == slot - LiveSlots.INST }?.name)?.let(com.pocketstudio.model.DefaultNames::shown) ?: key
}

/** The mixer channel of a grid column. */
internal fun RhythmViewModel.liveChannel(key: String): Int? = when (val slot = LiveSlots.of(key)) {
    null -> null
    LiveSlots.DRUMS -> 0
    LiveSlots.ACID -> 1
    LiveSlots.REMIX -> 3
    else -> LiveSlots.audioOf(slot)?.let(AudioTrack::mixerChannel) ?: InstrumentTrack.mixerChannel(slot - LiveSlots.INST)
}

internal fun RhythmViewModel.liveMutedChannels(): Set<Int> = _liveMuted.value.mapNotNull(this::liveChannel).toSet()

/** A 303 setting moved on the Live page: heard at once, not written (Stop or a double tap brings back the saved one). */
internal fun RhythmViewModel.setLiveAcidBody(param: Int, value: Float) {
    if (param !in AutoTarget.ACID_PARAMS) return
    val v = value.coerceIn(0f, 1f)
    takeGesture(AutoTarget.acid(param), v, _liveAcid.value[param] ?: project.value.acid.sound.values()[param])
    _liveAcid.value = _liveAcid.value + (param to v)
    if (NativeEngine.isAvailable) NativeEngine.setAcidParam(param, v)
}

/** Double tap: the 303 setting [param] back to the one saved in the project. */
internal fun RhythmViewModel.resetLiveAcidBody(param: Int) {
    if (param !in _liveAcid.value) return
    takeGesture(AutoTarget.acid(param), project.value.acid.sound.values()[param], _liveAcid.value[param] ?: 0f)
    _liveAcid.value = _liveAcid.value - param
    val saved = project.value.acid.sound.values()[param]
    liveCommandsForTest?.add("acid $param $saved")
    if (NativeEngine.isAvailable) NativeEngine.setAcidParam(param, saved)
}

/** The reverb (0) or echo (1) return on the Live page: 0..1, 0.5 = as mixed. */
internal fun RhythmViewModel.setLiveReturnBody(bus: Int, value: Float) {
    if (bus !in 0..1) return
    val v = value.coerceIn(0f, 1f)
    settleDropIfPassed()
    // Back to as mixed: at once (a double touch, leaving the page), written as a jump.
    takeGesture(AutoTarget.live(AutoTarget.LIVE_REVERB_RETURN + bus), v, _liveReturns.value[bus], jump = v == 0.5f)
    _liveReturns.value = _liveReturns.value.toMutableList().also { it[bus] = v }
    engineBusReturn(bus, v * 2f)
}
