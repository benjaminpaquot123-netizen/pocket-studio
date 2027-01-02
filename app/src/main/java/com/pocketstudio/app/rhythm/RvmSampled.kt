package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.BUSY_TRACK_SOUND
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Layers
import com.pocketstudio.model.Project
import com.pocketstudio.model.RootNote
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// A sound played on the keys. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

// --- A sound played across the keys (track source 2) ----------------------------------------

internal fun RhythmViewModel.pushSampled(p: Project = project.value, id: Int = track) = pushSampledSound(p.track(id))

/** Once files are read: every track's sampled sound, its sampled layers too (else silent until the next whole push). */
internal fun RhythmViewModel.pushEverySampled() = project.value.instrumentTracks.forEach { t ->
    pushSampledSound(t)
    t.layers.forEachIndexed { k, l -> if (l.sound.sampled.file != null) pushSampledSound(l.sound.asTrack(NativeEngine.layerSound(t.id, k))) }
}

/** [t]'s sampled sound to engine sound [t.id] (a track's own, or a layer's: [Layers.soundIndex]). */
internal fun RhythmViewModel.pushSampledSound(t: InstrumentTrack) {
    if (!NativeEngine.isAvailable) return
    t.sampled.engineValues().forEachIndexed { i, v -> NativeEngine.setTrackSampleParam(i, v, t.id) }
    NativeEngine.setTrackSample(t.id, t.sampled.file?.let { padSamples.native(it) })
    if (!NativeEngine.isCapturing) liveRoots[t.id] = t.sampled.root
}

/**
 * C18-rythme-355: the project moves a sample's original note by octaves to suit the notes it plays
 * (withFittedSampleRoots): once track [id]'s notes changed, the engine follows, its layers too, so
 * what is heard while writing is what comes back after ■, at the next opening and in the export.
 */
internal fun RhythmViewModel.followRoots(id: Int) {
    if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
    val t = project.value.track(id)
    (listOf(t) + t.layers.mapIndexed { k, l -> l.sound.asTrack(NativeEngine.layerSound(id, k)) }).forEach {
        val had = liveRoots[it.id] ?: return@forEach
        if (it.engine != InstrumentTrack.ENGINE_SAMPLED || it.sampled.file == null || had == it.sampled.root) return@forEach
        NativeEngine.setTrackSampleParam(0, it.sampled.root, it.id)  // 0: the root (SampledPatch.engineValues)
        liveRoots[it.id] = it.sampled.root
    }
}

/**
 * [pcm] becomes the selected track's instrument, played across the keys from the note it was
 * recorded at (detected). An 808 glides between held notes from the start. One undo step.
 */
internal fun RhythmViewModel.useAsTrackSoundBody(pcm: Pcm, name: String, kind: String?): Boolean =
    soundOnKeys(pcm, name, kind, track, trackLives.of(TrackLives.instrument(track)))

/** The same for track [id], when it was [life] (the sound may have taken a while to read: C18-rythme-226). */
internal fun RhythmViewModel.soundOnKeys(pcm: Pcm, name: String, kind: String?, id: Int, life: Long): Boolean {
    if (_trackSoundBusy.value == BUSY_TRACK_SOUND) return false
    if (refusedFrozen(id)) return false
    _trackSoundBusy.value = BUSY_TRACK_SOUND
    viewModelScope.launch {
        try {
            val root = withContext(Dispatchers.Default) {
                val ch = pcm.channels
                val mono = FloatArray(pcm.data.size / ch) { i -> (0 until ch).sumOf { c -> pcm.data[i * ch + c].toDouble() }.toFloat() / ch }
                RootNote.detect(mono, pcm.sampleRate)
            }
            val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            padSamples.register(prepared)
            // The track went away meanwhile (deleted, undone), its number perhaps on another: never land on that one.
            // (The first track, deleted before the sound was asked for, is only hidden: a sound brings it back.)
            if (trackLives.of(TrackLives.instrument(id)) != life || (id != 0 && project.value.tracks.none { it.id == id })) {
                _trackSoundBusy.value = tr("La piste a été supprimée entre-temps : rien n'a changé.")
                return@launch
            }
            if (refusedFrozen(id)) {  // frozen while the sound was being prepared
                _trackSoundBusy.value = null
                return@launch
            }
            // A 808 glides, unless the track plays chords (one gliding voice would drop them).
            val notes = project.value.track(id).notes.notes
            // Every part counts, not only the one shown (C18-rythme-356).
            val slide = kind == "808" && project.value.allScenes.all { s ->
                SampledPatch.isMonophonic(if (id == 0) s.synthNotes.notes else s.trackNotes[id]?.notes.orEmpty())
            }
            editTrack(id = id) {
                it.copy(
                    name = followingName(it, name),
                    engine = 2, instrument = null,
                    sampled = SampledPatch(
                        file = sample.file, name = name, root = SampledPatch.fitRoot(root, notes),
                        glide = if (slide) SampledPatch.SLIDE else 0f,
                        release = if (slide || kind == "bass") 0.08f else 0.2f,
                        gain = it.sampled.gain,  // C18-rythme-392: the volume set stays
                    ),
                )
            }
            soundChosenOn(id)
            AppLog.add("Piste ${id + 1} : « $name » au clavier, note d'origine ${root?.let { "%.2f".format(it) } ?: "inconnue (Do 3)"}")
            pushInstrument()
            pushSampled(id = id)
            pushPlaits(id = id)
            releaseUnusedFonts()
            freeMulti()
            pruneSounds()
            _trackSoundBusy.value = if (root == null) rootNotFound() else null
            if (NativeEngine.isAvailable && !_transport.value.playing) previewNote(root?.let { Math.round(it) }?.coerceIn(24, 96) ?: 60)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.add("Son au clavier : échec (${e.message})")
            _trackSoundBusy.value = tr("Ce son n'a pas pu être préparé.")
        }
    }
    return true
}

/**
 * The selected pad's own sound, cut to its region (and reversed if it is), played across the
 * keyboard of the selected track from its original note. False when the pad has no sample.
 */
internal fun RhythmViewModel.padToKeyboardBody(): Boolean {
    val s = project.value.drums.lanes[_transport.value.selectedPad].sample ?: return false
    // Another sound is still being prepared for the keyboard: this touch waits for it.
    if (_trackSoundBusy.value == BUSY_TRACK_SOUND) return false
    val id = track
    val life = trackLives.of(TrackLives.instrument(id))
    viewModelScope.launch {
        val pcm = readOrNull { padSamples.read(s.file) }
        if (pcm == null || pcm.frames == 0) {
            if (_trackSoundBusy.value != BUSY_TRACK_SOUND) _trackSoundBusy.value = tr("Ce son n'a pas pu être lu.")
            return@launch
        }
        val ch = pcm.channels
        val from = (s.start * pcm.frames).toInt().coerceIn(0, pcm.frames - 1)
        val to = (s.end * pcm.frames).toInt().coerceIn(from + 1, pcm.frames)
        var data = pcm.data.copyOfRange(from * ch, to * ch)
        if (s.reverse) {
            val frames = data.size / ch
            data = FloatArray(data.size) { i -> data[(frames - 1 - i / ch) * ch + i % ch] }
        }
        soundOnKeys(Pcm(data, ch, pcm.sampleRate), s.name, null, id, life)
    }
    return true
}

/** A sound file of the phone on the keyboard of the selected track. */
internal fun RhythmViewModel.importTrackSoundBody(uri: Uri) {
    val id = track
    if (refusedFrozen(id)) return
    val life = trackLives.of(TrackLives.instrument(id))
    viewModelScope.launch {
        val app = getApplication<Application>()
        val name = PadSamples.nameFrom(displayName(app, uri))
        val pcm = readOrNull { AudioDecoder.decode(app, uri) }
        if (pcm == null || PadSamples.isSilent(pcm)) {
            if (_trackSoundBusy.value != BUSY_TRACK_SOUND) _trackSoundBusy.value = tr("Ce fichier n'a pas pu être lu.")
            return@launch
        }
        AppLog.add("Son au clavier importé « $name » : ${"%.1f".format(pcm.seconds)} s")
        if (soundOnKeys(pcm.withoutTail(), name, null, id, life)) sayFileCut(pcm)
    }
}

private fun rootNotFound() = tr("Note d'origine introuvable : règle-la à l'oreille avec − et +.")

/** C18-rythme-153: the note of origin is set, or another track is shown: what asked for it goes (no other message does). */
internal fun RhythmViewModel.forgetRootNotFound() {
    if (_trackSoundBusy.value == rootNotFound()) _trackSoundBusy.value = null
}

/** A change to the selected track's sampled sound (slider drags merge into one undo step per [key]). */
internal fun RhythmViewModel.editSampledBody(key: String?, transform: (SampledPatch) -> SampledPatch) {
    if (refusedFrozen(track)) return
    val root = currentTrack.sampled.root
    editTrack(key?.let { "sampled-$it-$track" }) { it.copy(sampled = transform(it.sampled)) }
    if (currentTrack.sampled.root != root) forgetRootNotFound()
    pushSampled()
}

internal fun RhythmViewModel.dismissTrackSoundMessageBody() {
    if (_trackSoundBusy.value != BUSY_TRACK_SOUND) _trackSoundBusy.value = null
}
