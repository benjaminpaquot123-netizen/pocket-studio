package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.passageForgets
import com.pocketstudio.model.withAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Put a sound on an audio track. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.clearAudioClipBody(id: Int) = thawing(id, emptied = true) { it.copy(clip = null) }

/**
 * [edit] takes the sound off audio track [id] (one undo step). When it was a frozen instrument's ([Freeze.released]), that
 * one is heard again at once, as « Dégeler » does (C18-remix-158).
 */
private fun RhythmViewModel.thawing(id: Int, emptied: Boolean, edit: (AudioTrack) -> AudioTrack) {
    val before = project.value
    if (before.audioTracks.none { it.id == id && it.frozenFrom != null }) return editAudio(id, transform = edit)
    val heard = sceneHeard()
    session.edit { p ->
        val free = Freeze.released(p, id, emptied)
        free.audioTracks.firstOrNull { it.id == id }?.let { free.withAudioTrack(edit(it)) } ?: p
    }
    pushAudio()
    pushMixer()
    followPlaybackAfterHistory(heard, before)
}

/**
 * A clip made of [pcm] on audio track [id] (one undo step), its loop the bars it lasts; C18-rythme-44: in place of [keep],
 * a clip of the whole song, it takes its place there, its volume and its fades. A take playing there goes to « Prises » (C18-remix-157).
 */
internal suspend fun RhythmViewModel.putClip(id: Int, pcm: Pcm, name: String, life: Long, keep: AudioClip? = null) {
    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
    // C18-rythme-226: its track deleted meanwhile, or its number given to another: said, nothing lands.
    if (!stillThere(TrackLives.audio(id), life)) {
        prepared.native.close()
        throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
    }
    padSamples.register(prepared)
    val bars = AudioClip.barsFor(pcm.seconds, project.value.tempoBpm, project.value.beatsPerBar)
    val clip = AudioClip(sample.file, sample.name, loopSteps = bars * project.value.stepsPerBar).copy(seconds = pcm.seconds).let { c ->
        if (keep?.song != true) c else c.copy(start = keep.start, song = true, gain = keep.gain, fadeIn = keep.fadeIn, fadeOut = keep.fadeOut, scene = keep.scene)
    }
    fun sung(t: AudioTrack) = t.clip?.takeIf { (it.take > 0 || it.bpm > 0.0) && !it.fit && t.frozenFrom == null }
    val forgotten = if (project.value.audioTracks.any { it.id == id && sung(it) != null }) project.value.passageForgets(id) else null
    // Read before the frozen mark goes: a frozen sound is no take to keep.
    val sungOver = project.value.audioTracks.firstOrNull { it.id == id }?.let(::sung)
    thawing(id, emptied = false) { t ->
        val kept = listOfNotNull(sungOver) + t.otherTakes
        t.copy(clip = clip, previous = kept.firstOrNull(), older = kept.drop(1))
    }
    sayForgotten(forgotten)
    // Long clips weigh tens of MB each: older takes and edits leave memory (Annuler reloads them).
    pruneSounds()
}

/**
 * L26 AC-6: a sound shown like another pad (« Kick 2 » from the library while pad 1 is « Kick 2 ») would make
 * two pads with one name; it gets the pad's number (« Kick 2 (pad 5) »). A free name is kept as it is.
 */
internal fun RhythmViewModel.nameOfItsOwn(name: String, lane: Int): String {
    val p = project.value
    val others = p.drums.lanes.indices.filter { it != lane }.map { padName(p, it) }.toSet()
    if (com.pocketstudio.model.DefaultNames.shownOnPad(name) !in others) return name
    // PadSamples keeps 40 characters: the pad's number is never the part cut.
    val suffix = " (pad ${lane + 1})"
    return name.take(40 - suffix.length) + suffix
}

/** On the first audio track without a clip; one is added when all are taken. */
internal fun RhythmViewModel.placeOnAudioTrackBody(pcm: Pcm, name: String) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording || _audioRecording.value != null) return
    val p = project.value
    val id = p.audioTracks.firstOrNull { it.clip == null }?.id ?: run {
        val next = p.addAudioTrack() ?: run {
            _notice.value = tr("Les huit pistes audio sont prises : vide-en une ou pose le son sur un pad.")
            return
        }
        session.edit { next }
        pushMixer()
        next.audioTracks.first { t -> p.audioTracks.none { it.id == t.id } }.id
    }
    AppLog.add("Son généré « $name » sur la piste audio ${id + 1}")
    val life = trackLives.of(TrackLives.audio(id))
    audioJob(tr("Pose du son…")) { putClip(id, pcm, name, life) }
}
