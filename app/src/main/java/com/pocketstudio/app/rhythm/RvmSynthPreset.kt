package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import kotlinx.coroutines.launch
import kotlin.random.Random

// Synth preset. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * A sound of the synth's list on the selected track. Audit 01 (G1): a track played by a sound
 * file, a pack's instrument, the 808 or a General MIDI instrument goes to the synth too (in
 * the same undo step), or the sound chosen would never be heard.
 */
/** [name]: the sound's (a library preset's in French, or a kept sound's), which a track named by the app takes. */
internal fun RhythmViewModel.applySynthPresetBody(patch: SynthPatch, key: String?, name: String?, say: Boolean, hear: Boolean) {
    if (refusedFrozen(track)) return
    val other = currentTrack.engine != InstrumentTrack.ENGINE_SYNTH || currentTrack.instrument != null
    // C18-rythme-392: the volume set by the user stays; a sound of theirs (none of the library's) comes back as they kept it.
    val mine = _favorites.value.synth.any { it.sound == patch } && SoundLibrary.SYNTH.none { it.sound == patch }
    val own = withOwnLevel(track, currentTrack.synth)
    val next = if (mine) patch else SoundLibrary.withSynthPreset(patch, own)
    // The volume set by the user is noted as theirs too: this sound, kept later, does not make it its own.
    if (mine || next != patch) keptLevels.getOrPut(track) { HashMap() }[next.get(SynthPatch.LEVEL)] = own.get(SynthPatch.LEVEL)
    editTrack(key) { it.copy(synth = next, engine = InstrumentTrack.ENGINE_SYNTH, instrument = null, name = name?.let { n -> followingName(it, n) } ?: it.name) }
    soundChosenOn(track)
    pushSynth(currentTrack.synth)
    if (other) {
        pushInstrument()
        pushSampled()
        pushMulti()
        pushPlaits()
        releaseUnusedFonts()
        freeMulti()
    }
    // SEA-38: a sound picked by the user (named, or « au hasard ») is heard at once, as a Plaits one is.
    if ((say || hear) && NativeEngine.isAvailable && !_transport.value.playing) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(30)
            if (NativeEngine.isAvailable) previewNote(60)
        }
    }
    if (say && name != null) saidDone(tr("Nouveau son : %s", com.pocketstudio.model.DefaultNames.shown(name)))
}

/**
 * C18-rythme-392: track [id]'s [synth] with the volume the user set there: a kept sound's own volume is not one they
 * set, so the one before it comes back, or none when that is not known (a song opened, a track copied with it).
 */
internal fun RhythmViewModel.withOwnLevel(id: Int, synth: SynthPatch): SynthPatch {
    val before = keptLevels[id]?.get(synth.get(SynthPatch.LEVEL))
    val kept = before == null && _favorites.value.synth.any { it.sound == synth } && tunedSynth[id]?.contains(synth) != true
    return synth.with(SynthPatch.LEVEL, before ?: if (kept) SynthPatch.DEFAULTS[SynthPatch.LEVEL] else return synth)
}

/** V1-242: named after the library's sound it is drawn from, which is said at once. */
internal fun RhythmViewModel.randomSynthBody() {
    val seed = Random.nextInt()
    // The library's sound is the first thing [SoundLibrary.randomSynth] draws.
    applySynthPreset(SoundLibrary.randomSynth(Random(seed)), name = SoundLibrary.SYNTH.random(Random(seed)).name, hear = true)
}
