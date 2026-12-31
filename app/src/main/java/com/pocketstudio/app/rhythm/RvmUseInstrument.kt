package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track

// Choose a multisampled instrument. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Track [id] plays the downloaded multizone instrument [pack] (its synth sound becomes the
 * instrument's fallback, heard while it loads and on a phone without it). One undo step.
 */
internal fun RhythmViewModel.useMultiInstrumentBody(pack: String, name: String, fallback: String, id: Int) {
    if (!hasTrack(id) || refusedFrozen(id)) return
    // V1-241: the instrument already in place is no new sound (nothing said, no undo step); only its file is asked for again.
    project.value.track(id).let { t ->
        if (t.engine == InstrumentTrack.ENGINE_MULTI && t.multi.pack == pack && t.multi.name == name) {
            unreadMulti -= pack
            fullMulti -= pack
            loadMultiBanks()
            return
        }
    }
    editTrack(id = id) {
        it.copy(
            name = followingName(it, name),
            engine = InstrumentTrack.ENGINE_MULTI, instrument = null,
            multi = com.pocketstudio.model.MultiPatch(pack, name),
            // C18-rythme-392: the volume set by the user stays, for the synth sound that comes back after it.
            synth = com.pocketstudio.model.SoundLibrary.withSynthPreset(com.pocketstudio.model.MultiInstruments.fallbackSynth(fallback), withOwnLevel(id, it.synth)),
        )
    }
    pushInstrument()
    pushSynth(project.value.track(id).synth, id)
    pushMulti(id = id)
    pushPlaits(id = id)
    releaseUnusedFonts()
    releaseUnusedMulti()
    unreadMulti -= pack  // asked for again: said again when it still cannot be read, or has no room
    fullMulti -= pack
    loadMultiBanks()
    AppLog.add("Piste ${id + 1} : instrument « $name »")
    saidDone(tr("Nouveau son : %s", com.pocketstudio.model.DefaultNames.shown(name)))
}

/** Track [id] plays the 808 (glide on). One undo step. */
internal fun RhythmViewModel.use808Body(id: Int) {
    if (!hasTrack(id) || refusedFrozen(id)) return
    editTrack(id = id) {
        it.copy(
            name = followingName(it, com.pocketstudio.model.TrackKind.Bass808.trackName),
            engine = InstrumentTrack.ENGINE_808, instrument = null,
            voice808 = it.voice808.with(com.pocketstudio.model.PadVoice.GLIDE, it.voice808.param(com.pocketstudio.model.PadVoice.GLIDE) ?: com.pocketstudio.model.NewTracks.GLIDE_808),
        )
    }
    pushInstrument()
    pushMulti(id = id)
    pushPlaits(id = id)
    releaseUnusedFonts()
    freeMulti()
}

/** A sound touched in the list ([pick]): the one in place changes nothing, so it announces no new sound (V1-241). */
internal fun RhythmViewModel.sayOnlyAChange(pick: () -> Unit) {
    val before = project.value
    val said = done.value
    pick()
    if (project.value == before && done.value != said) dismissDone()
}
