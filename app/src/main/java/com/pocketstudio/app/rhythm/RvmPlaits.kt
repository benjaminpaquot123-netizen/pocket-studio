package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import kotlinx.coroutines.launch

// Plaits synth. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

// --- Plaits (Mutable Instruments) voice for the instrument tracks -------------------------

internal fun RhythmViewModel.pushPlaits(p: Project = project.value, id: Int = track) = pushPlaitsSound(p.track(id))

/** [t]'s Plaits settings and its source to engine sound [t.id]. */
internal fun RhythmViewModel.pushPlaitsSound(t: InstrumentTrack) {
    if (!NativeEngine.isAvailable) return
    t.plaits.engineValues().forEachIndexed { i, v -> NativeEngine.setPlaitsParam(i, v, t.id) }
    NativeEngine.setSynthEngine(t.engine, t.id)
}

/** 0 = subtractive synth, 1 = Plaits, 2 = the sampled sound, 4 = the 808; leaves any General MIDI instrument. */
internal fun RhythmViewModel.selectSynthEngineBody(engine: Int) {
    if (refusedFrozen(track)) return
    editTrack { it.copy(engine = engine, instrument = null) }
    pushInstrument()
    pushSampled()
    pushMulti()
    pushPlaits()
    releaseUnusedFonts()
    freeMulti()
}

internal fun RhythmViewModel.setPlaitsModelBody(model: Int) {
    if (refusedFrozen(track)) return
    editTrack { it.copy(plaits = if (model == it.plaits.model) it.plaits else it.plaits.copy(model = model, gain = PlaitsPatch().gain)) }  // the gain levelled the sound left (C18-rythme-354)
    if (hasTrack(track)) tunedPlaits.tuned(track, project.value.track(track).plaits, "plaits-model")
    pushPlaits()
    sayNotRecorded()
    if (NativeEngine.isAvailable && !_transport.value.playing) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(30)
            previewNote(60)  // hear the new model right away
        }
    }
}

internal fun RhythmViewModel.setPlaitsParamBody(param: Int, value: Float) {
    if (refusedFrozen(track)) return
    editTrack("plaits-$param-$track") { it.copy(plaits = it.plaits.with(param, value)) }
    if (hasTrack(track)) tunedPlaits.tuned(track, project.value.track(track).plaits, "plaits-$param")
    if (NativeEngine.isAvailable) NativeEngine.setPlaitsParam(param, value.coerceIn(0f, 1f), track)
    if (param in AutoTarget.PLAITS_PARAMS) recordAutomation(AutoTarget.plaits(track, param), value.coerceIn(0f, 1f)) else sayNotRecorded()
}

internal fun RhythmViewModel.applyPlaitsBody(patch: PlaitsPatch, name: String?) {
    if (refusedFrozen(track)) return
    playPlaits(patch, name)
    if (name != null) saidDone(tr("Nouveau son : %s", com.pocketstudio.model.DefaultNames.shown(name)))
}

/** The track shown plays the Plaits sound [patch], whatever it played (C18-rythme-152), heard at once when stopped (131). */
internal fun RhythmViewModel.playPlaits(patch: PlaitsPatch, name: String?, key: String? = null) {
    val other = currentTrack.engine != InstrumentTrack.ENGINE_PLAITS || currentTrack.instrument != null
    editTrack(key) {
        it.copy(plaits = patch.sanitized(), engine = InstrumentTrack.ENGINE_PLAITS, instrument = null, name = name?.let { n -> followingName(it, n) } ?: it.name)
    }
    pushPlaits()
    if (other) {
        pushInstrument()
        pushSampled()
        pushMulti()
        releaseUnusedFonts()
        freeMulti()
    }
    if (NativeEngine.isAvailable && !_transport.value.playing) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(30)
            if (NativeEngine.isAvailable) previewNote(60)  // hear it right away
        }
    }
}

internal fun RhythmViewModel.randomPlaitsBody() = applyPlaits(SoundLibrary.randomPlaits().copy(level = currentTrack.plaits.level))
