package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.PadsWriting
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadTakeRecord
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.withAudioTrack
import com.pocketstudio.model.withPadsTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Pads of a live take turned into a sound. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** What the take's live pads played between transport steps [start] and [end], and the sounds they played, by pad. */
internal fun RhythmViewModel.padsPlayed(p: Project, start: Int, end: Int): Pair<List<com.pocketstudio.model.LivePadTake.Span>, List<LiveClip?>> {
    val spans = com.pocketstudio.model.LivePadTake.spans(p.live.all, performancePadsAtStart, performancePadTaps, start, end, p.beatsPerBar, performancePadsHeld)
    return com.pocketstudio.model.LivePadTake.settled(spans, p.live.all)
}

/** After ↶ or ↷: the pads being written go or come with their take. */
internal fun RhythmViewModel.followPadsWriting() {
    val live = project.value.liveTake
    padsWritings.toList().forEach { w ->
        if (w.replacedIn(live) != null) {
            if (w.stopped) {
                w.stopped = false
                w.job = w.write(w)
            }
        } else if (w.job?.isActive == true) {
            w.stopped = true
            w.job?.cancel()
            if (padsWritings.none { it.job?.isActive == true } && (_sampleTask.value as? SampleTask.Busy)?.message == tr("Écriture des pads live…")) _sampleTask.value = SampleTask.Idle
        }
    }
}

/**
 * The live pads the take played, as one sound on a new audio track « Pads live », a song clip
 * where the take begins in the song ([songStart]), in every undo and redo step the take is in:
 * they come and go with it. Eight audio tracks: on one that holds nothing (C18-rythme-79). None left: returned to be said, the take keeps the rest.
 */
internal fun RhythmViewModel.bouncePerformancePads(spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>, start: Int, end: Int, songStart: Int): String? {
    if (spans.isEmpty()) return null
    val p = project.value
    if (p.audioTracks.size >= AudioTrack.MAX && p.emptyAudioTrack() == null) {
        return tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés.")
    }
    val bpm = p.tempoBpm
    val writing = PadsWriting(p.liveTake) { w -> afterBusy { writePads(w, spans, clips, start, end, songStart, bpm) } }
    padsWritings += writing
    writing.job = writing.write(writing)
    return null
}

/** S-20-5: [write] once the work already shown as under way is over: it would say « done » in its place. */
private fun RhythmViewModel.afterBusy(write: () -> Job?): Job? {
    if (_sampleTask.value !is SampleTask.Busy) return write()
    return viewModelScope.launch {
        sampleTask.first { it !is SampleTask.Busy }
        val job = write()
        try {
            job?.join()
        } finally {
            job?.cancel()
        }
    }
}

internal fun RhythmViewModel.writePads(
    writing: PadsWriting, spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>,
    start: Int, end: Int, songStart: Int, bpm: Double,
): kotlinx.coroutines.Job? =
    audioJob(tr("Écriture des pads live…"), always = true) {
        val sounds = withContext(Dispatchers.IO) { padSoundsOf(spans.map { it.pad }, clips) { padSamples.read(it) } }
        val pcm = withContext(Dispatchers.Default) { com.pocketstudio.app.audio.PadBounce.render(spans, clips, sounds, start, end, bpm) }
        if (pcm == null) {
            padsWritings -= writing
            return@audioJob
        }
        val name = com.pocketstudio.model.DefaultNames.PADS_LIVE
        val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
        padSamples.register(prepared)
        // Pad Live B3: with how each pad played, for « Pistes séparées » (one file per pad).
        val record = com.pocketstudio.app.padlive.PerfExport.record(-1, spans, clips, start, end, bpm)
        // In every step the take is in (↶ and ↷ alike) and in what a take under way goes back to; never a step of its own.
        fun added(q: Project): Project? = writing.replacedIn(q.liveTake)?.let { replaced ->
            val latest = q.liveTake == writing.takeId
            q.withPadsTrack(sample.file, pcm.seconds, songStart, record, heard = !replaced, latest = latest)
                ?: q.withPadsOnEmptyTrack(sample.file, pcm.seconds, songStart, record, heard = !replaced, latest = latest)
        }
        padsWritings -= writing
        val room = added(project.value) != null
        session.editEverywhere { added(it) ?: it }
        performanceBefore = performanceBefore?.let { added(it) ?: it }
        // C18-rythme-284: what the take lost, still on screen, is added to, never covered.
        val lost = takeLossNotice?.takeIf { it == _notice.value }
        if (!room) {
            takeLossNotice = listOfNotNull(lost, tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés.")).joinToString(" ")
            _notice.value = takeLossNotice
            return@audioJob
        }
        pushAudio()
        pushMixer()
        AppLog.add("Live : pads gardés (${spans.size} passages, ${"%.1f".format(pcm.seconds)} s)")
        // S-20-3: said only of the pads heard there; those of a take replaced since wait in « Prises ».
        val on = project.value.takeIf { writing.replacedIn(it.liveTake) == false }
            ?.audioTracks?.firstOrNull { it.clip?.file == sample.file }?.name
        if (lost == null && on != null) _notice.value = tr("Les pads live de ta prise sont sur la piste audio « %s ».", on)
    }

/** C18-rythme-79: an audio track with nothing on it; one without kept takes first. Null: every track holds a sound. */
private fun Project.emptyAudioTrack(): AudioTrack? =
    audioTracks.filter { it.clip == null && it.frozenFrom == null }.let { free -> free.firstOrNull { it.otherTakes.isEmpty() } ?: free.firstOrNull() }

/** [withPadsTrack] when no track can be added: the same sound on [emptyAudioTrack], whose kept takes stay. */
private fun Project.withPadsOnEmptyTrack(file: String, seconds: Double, songStart: Int, pads: PadTakeRecord, heard: Boolean, latest: Boolean): Project? {
    val track = emptyAudioTrack() ?: return null
    val clip = AudioClip(file, DefaultNames.PADS_LIVE, seconds, start = songStart, song = true, bpm = pads.bpm)
    val written = withAudioTrack(if (heard) track.copy(clip = clip) else track.copy(previous = clip, older = track.otherTakes))
    return if (latest) written.copy(padLive = written.padLive.copy(take = pads.copy(track = track.id))) else written
}
