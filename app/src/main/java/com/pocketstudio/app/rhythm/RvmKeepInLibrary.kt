package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Keep a sound in the library. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Garder dans ma bibliothèque »: pad [lane]'s own sound (imported, recorded, a piece of the
 * Remix), cut to its region, kept for every project ([com.pocketstudio.app.library.MySoundLibrary]);
 * said when it is there (or why not). The project does not change.
 */
internal fun RhythmViewModel.keepPadInLibraryBody(lane: Int): Boolean {
    val s = project.value.drums.lanes.getOrNull(lane)?.sample ?: return false
    viewModelScope.launch {
        val pcm = readOrNull { padSamples.read(s.file) }
        if (pcm == null || pcm.frames == 0) {
            _notice.value = tr("Ce son n'a pas pu être lu.")
            return@launch
        }
        val ch = pcm.channels
        val from = (s.start * pcm.frames).toInt().coerceIn(0, pcm.frames - 1)
        val to = (s.end * pcm.frames).toInt().coerceIn(from + 1, pcm.frames)
        var data = if (from == 0 && to == pcm.frames) pcm.data else pcm.data.copyOfRange(from * ch, to * ch)
        if (s.reverse) {
            val frames = data.size / ch
            val src = data
            data = FloatArray(src.size) { i -> src[(frames - 1 - i / ch) * ch + i % ch] }
        }
        val cut = Pcm(data, ch, pcm.sampleRate)
        // C18-rythme-66: fitted to the song's tempo, its file keeps its own: the beats it holds in the time it lasts.
        val bpm = if (s.fitBeats > 0 && cut.seconds > 0) s.fitBeats * 60.0 / cut.seconds else 0.0
        try {
            val kept = com.pocketstudio.app.library.MySoundLibrary.keep(
                getApplication(), cut, s.name, com.pocketstudio.model.MySounds.kindOfPad(com.pocketstudio.model.MySounds.padKind(lane), cut.seconds, s.name),
                bpm = bpm, origin = project.value.name,
            )
            sayKept(kept)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            _notice.value = tr("Ce son n'a pas pu être gardé (%s).", e.message ?: e.javaClass.simpleName)
        }
    }
    return true
}

/**
 * Step 7e: « Garder dans ma bibliothèque » from audio track [trackId]'s clip (a take, a sound put
 * in a Live cell): its sound file as it plays (C18-rythme-375: its volume and its fades in it), for every project; the project does not change.
 */
internal fun RhythmViewModel.keepAudioClipInLibraryBody(trackId: Int): Boolean {
    val clip = project.value.audioTracks.firstOrNull { it.id == trackId }?.clip ?: return false
    keepFileInLibrary(clip.file, clip.name, null, clip.bpm) { it.asPlayed(clip) }
    return true
}

/** This sound with the volume and the fades of [clip], as the engine plays them (AudioTracks.cpp: straight lines). */
private fun Pcm.asPlayed(clip: AudioClip): Pcm {
    val gain = clip.gain.coerceIn(0f, AudioClip.MAX_GAIN)
    val rise = clip.fadeIn * sampleRate
    val fall = clip.fadeOut * sampleRate
    val out = FloatArray(data.size) { i ->
        val pos = i / channels
        val up = if (pos < rise) pos / rise else 1f
        val down = if (frames - pos < fall) (frames - pos) / fall else 1f
        data[i] * gain * up * down
    }
    return Pcm(out, channels, sampleRate)
}

/** Step 7e: the same from live pad [pad] (Live › Pads): a loop keeps its tempo, a hit none. */
internal fun RhythmViewModel.keepLivePadInLibraryBody(pad: Int): Boolean {
    val clip = project.value.live.clips.getOrNull(pad) ?: return false
    keepFileInLibrary(clip.file, clip.name, null, if (clip.follows) clip.bpm else 0.0, reverse = clip.reverse)
    return true
}

/** Says [kept] is in the library, until it is not (V1-196: deleted there, the message goes with it). */
internal fun RhythmViewModel.sayKept(kept: com.pocketstudio.model.MySound) {
    val said = com.pocketstudio.app.library.keptNotice(kept).let {
        if (kept.kind == com.pocketstudio.model.MySounds.DEFAULT_KIND) it + " " + tr("Pour le ranger ailleurs : ouvre-le dans la bibliothèque et choisis sa famille.") else it
    }
    _notice.value = said
    keptWatch?.cancel()
    keptWatch = viewModelScope.launch {
        com.pocketstudio.app.library.MySoundLibrary.sounds.first { all -> all.none { it.id == kept.id } }
        _notice.compareAndSet(said, null)
    }
}

/** Keeps sound file [file] of the project in « Ma bibliothèque » under [name], said when it is there (or why not). [reverse]: as a pad playing it backwards sounds (AIL-17); [heard]: what else its place does to it. */
internal fun RhythmViewModel.keepFileInLibrary(file: String, name: String, padKind: String?, bpm: Double, reverse: Boolean = false, heard: (Pcm) -> Pcm = { it }) {
    viewModelScope.launch {
        val pcm = readOrNull { padSamples.read(file) }
        if (pcm == null || pcm.frames == 0) {
            _notice.value = tr("Ce son n'a pas pu être lu.")
            return@launch
        }
        try {
            val played = withContext(Dispatchers.Default) { heard(if (reverse) AudioEdits.reverse(pcm) else pcm) }
            val kept = com.pocketstudio.app.library.MySoundLibrary.keep(
                getApplication(), played, name, com.pocketstudio.model.MySounds.kindOfPad(padKind, pcm.seconds, name),
                bpm = bpm, origin = project.value.name,
            )
            sayKept(kept)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            _notice.value = tr("Ce son n'a pas pu être gardé (%s).", e.message ?: e.javaClass.simpleName)
        }
    }
}
