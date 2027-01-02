package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audiotracks.offTempo
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.startBarsHeard
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.track
import com.pocketstudio.model.withAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Edit the sound of an audio clip. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The clip starts on bar [bar] (1 = the first); C18-morceau-20: a take in a part never goes to one where it is heard nowhere. */
internal fun RhythmViewModel.setAudioStartBody(id: Int, bar: Int) {
    val inPart = project.value.audioTracks.firstOrNull { it.id == id }?.clip?.song == false
    if (inPart && bar !in project.value.startBarsHeard(id)) return
    editClip(id) { it.copy(start = (bar - 1) * project.value.stepsPerBar) }
}

/** Clip edits: a new sound file each time, so Annuler brings the previous one back. [change]: what else moves on the clip. */
internal fun RhythmViewModel.editClipAudio(id: Int, label: String, change: (AudioClip) -> AudioClip = { it }, said: String? = null, transform: (Pcm) -> Pcm) {
    val track = project.value.audioTracks.firstOrNull { it.id == id } ?: return
    val clip = track.clip ?: return
    audioJob("$label…") {
        val pcm = withContext(Dispatchers.Default) { transform(padSamples.read(clip.file)) }
        // S-74-5: made on a recalled sound, the same edit is made on the sound it came from: the next « Recaler » starts there.
        val made = { new: String ->
            tempoFits.originOf(clip.file)?.let { o ->
                tempoFits.madeFrom(new, TempoFits.Origin(o.bpm, { padSamples.native(new) }, { transform(o.read()) }))
            } ?: Unit
        }
        if (putEdited(track, clip, pcm, made, change = change)) said?.let { saidDone(it) }
    }
}

/**
 * The edited sound [pcm] of [source], the clip of [touched] when the edit was asked, onto the
 * track as it is now: what was set meanwhile stays, a take chosen or sung meanwhile stays in
 * « Prises », a track emptied stays empty (C18-remix-129). [refit]: the same sound at another
 * speed: the pass sounding carries on at the same place in the new sound, without a cut (S-74-4).
 * False when the sound is no longer there to be edited.
 */
internal suspend fun RhythmViewModel.putEdited(touched: AudioTrack, source: AudioClip, pcm: Pcm, made: (String) -> Unit = {}, refit: Boolean = false, change: (AudioClip) -> AudioClip): Boolean {
    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, source.name) }
    padSamples.register(prepared)
    made(sample.file)
    levelAfterEdit(source)?.let { takeLevels[sample.file] = it }
    val known = touched.otherTakes.map { it.file }.toSet()
    var inPlace = false
    var put = false
    session.edit { p ->
        inPlace = false
        put = false
        val t = p.audioTracks.firstOrNull { it.id == touched.id } ?: return@edit p
        val playing = t.clip ?: return@edit p
        fun edited(c: AudioClip) = change(c).copy(file = sample.file, seconds = pcm.seconds)
        inPlace = playing.file == source.file
        put = true
        if (inPlace) return@edit p.withAudioTrack(t.copy(clip = edited(playing)))
        val aside = t.otherTakes.firstOrNull { it.file == source.file } ?: run { put = false; return@edit p }
        if (playing.file in known) {
            // Another take was chosen: the edit asked for is heard, the one chosen is a touch away.
            val kept = listOf(playing) + (t.otherTakes - aside)
            p.withAudioTrack(t.copy(clip = edited(aside), previous = kept.first(), older = kept.drop(1)))
        } else {
            // A take sung since: it plays, the edited one waits among the others.
            val kept = t.otherTakes.map { if (it.file == source.file) edited(it) else it }
            p.withAudioTrack(t.copy(previous = kept.first(), older = kept.drop(1)))
        }
    }
    pushAudio(refitted = touched.id.takeIf { refit && inPlace })
    pruneSounds()
    return put
}

/**
 * How much louder than sung [source] was made, for the sound an edit makes of it: a cut or recalled voice stays as loud,
 * and the bar sung again into it still comes at its level (C18-rythme-378). Null when nothing says it: a voice that
 * looks normalised, the app opened again since.
 */
private suspend fun RhythmViewModel.levelAfterEdit(source: AudioClip): Float? = takeLevels[source.file]
    ?: withContext(Dispatchers.Default) { runCatching { AudioEdits.peak(padSamples.read(source.file)) }.getOrNull() }
        ?.takeUnless { AudioEdits.looksNormalized(it, source.gain) }?.let { 1f }

/**
 * « Recaler sur le tempo »: a take recorded at another tempo stretched to the project's, its
 * pitch kept (Signalsmith Stretch, as the pads fitted to the tempo); its start stays on its bar.
 * A new sound file: Annuler brings the old one back. A loop that already plays stretched to the
 * tempo gets a file at that speed, heard at once from the same place (a passage can then be sung into it).
 */
internal fun RhythmViewModel.realignTakeBody(id: Int) {
    val track = project.value.audioTracks.firstOrNull { it.id == id } ?: return
    val clip = track.clip ?: return
    val bpm = project.value.tempoBpm
    // The stretch is the native library's (a test's command sink has none).
    if (!clip.offTempo(bpm) || !NativeEngine.isNative || _audioRecording.value != null) return
    val ratio = clip.bpm / bpm
    // S-74-5: a take recalled before is stretched again from the sound it came from, never from the stretched one.
    val origin = tempoFits.originOf(clip.file)
    // The offset of a stretched loop is already in the time heard ([AudioClip.afterCutStart]).
    val offsetRatio = if (clip.stretchedTo(bpm)) 1.0 else ratio
    // Never rounded up: part of a sample past its bars, a loop would count one step more ([AudioClip.steps]).
    fun fitted(frames: Int, from: Double): Long = kotlin.math.floor(frames * (from / bpm) + 1e-6).toLong()
    audioJob(tr("Recalage sur le tempo…")) {
        // The origin's file may be gone (its undo steps left the history): the clip's own sound then.
        val first = origin?.let { o -> withContext(Dispatchers.Default) { runCatching { o.read() }.getOrNull() } }
        val pcm = first ?: withContext(Dispatchers.Default) { padSamples.read(clip.file) }
        val read = if (first != null) origin.read else ({ padSamples.read(clip.file) })
        val from = if (first != null) origin.bpm else clip.bpm
        val out = withContext(Dispatchers.Default) { NativeEngine.stretchPcm(pcm.data, pcm.channels, fitted(pcm.frames, from), pcm.sampleRate) }
            ?: throw UserMessage(tr("Cette prise n'a pas pu être recalée (trop courte ou trop longue)."))
        AppLog.add("Piste audio ${id + 1} : recalée de ${clip.bpm.toInt()} à ${bpm.toInt()} BPM")
        val made = { new: String -> tempoFits.madeFrom(new, TempoFits.Origin(from, { padSamples.native(new) }, read)) }
        putEdited(track, clip, Pcm(out, pcm.channels, pcm.sampleRate), made, refit = true) { it.copy(bpm = bpm, offsetMs = (it.offsetMs * offsetRatio).toFloat()) }
    }
}

internal fun RhythmViewModel.reverseAudioBody(id: Int) = editClipAudio(id, tr("Inversion"), said = tr("Ta prise joue maintenant dans l'autre sens.")) { AudioEdits.reverse(it) }

/** Keeps [from]..[to] (fractions of the clip); what is kept stays where it was heard (see [AudioClip.afterCutStart]). */
internal fun RhythmViewModel.trimAudioBody(id: Int, from: Float, to: Float) {
    val clip = project.value.audioTracks.firstOrNull { it.id == id }?.clip ?: return
    val cut = from.coerceIn(0f, 1f) * clip.seconds
    val p = project.value
    val steps = p.sceneSteps(clip.scene ?: p.scene)
    editClipAudio(id, tr("Découpe"), change = { it.afterCutStart(cut, p.tempoBpm, steps) }) { AudioEdits.trim(it, from, to) }
}
