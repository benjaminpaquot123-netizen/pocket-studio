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
import kotlinx.coroutines.CompletableDeferred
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
 * The live pads the take played, as one sound on an audio track « Pads live » ([padsHome]), a song clip
 * where the take begins in the song ([songStart]), in every undo and redo step the take is in:
 * they come and go with it. No track left: returned to be said, the take keeps the rest.
 */
internal fun RhythmViewModel.bouncePerformancePads(spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>, start: Int, end: Int, songStart: Int): String? {
    if (spans.isEmpty()) return null
    val p = project.value
    if (p.audioTracks.size >= AudioTrack.MAX && p.padsHome(heard = true) == null && p.emptyAudioTrack() == null) {
        return tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés.")
    }
    val bpm = p.tempoBpm
    val writing = PadsWriting(p.liveTake) { w ->
        // S-20-7: the project closed: the screen's own work is over, the pads are written away from it.
        if (!viewModelScope.isActive) {
            writePadsAtClose(w, spans, clips, start, end, songStart, bpm)
            null
        } else afterBusy { writePads(w, spans, clips, start, end, songStart, bpm) }
    }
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

/** The pads of a take as one sound, on disk: [clip] on its audio track, [record] for « Pistes séparées ». */
private class PadsSound(val clip: AudioClip, val record: PadTakeRecord, val prepared: PadSamples.Prepared)

/** The pads rendered and written on disk; null when nothing is heard. */
private suspend fun RhythmViewModel.padsSound(spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>, start: Int, end: Int, songStart: Int, bpm: Double): PadsSound? {
    val sounds = withContext(Dispatchers.IO) { padSoundsOf(spans.map { it.pad }, clips) { padSamples.read(it) } }
    val pcm = withContext(Dispatchers.Default) { com.pocketstudio.app.audio.PadBounce.render(spans, clips, sounds, start, end, bpm) } ?: return null
    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, DefaultNames.PADS_LIVE) }
    // Pad Live B3: with how each pad played, for « Pistes séparées » (one file per pad), and the sound they make together.
    val record = com.pocketstudio.app.padlive.PerfExport.record(-1, spans, clips, start, end, bpm)
        .let { it.copy(clips = it.clips + (com.pocketstudio.model.LivePadTake.WHOLE to LiveClip(sample.file, DefaultNames.PADS_LIVE))) }
    return PadsSound(AudioClip(sample.file, DefaultNames.PADS_LIVE, pcm.seconds, start = songStart, song = true, bpm = bpm), record, prepared)
}

/** [q] with [made] on its track, heard unless its take was replaced since; null: the take is not in [q], or no track is left. */
private fun PadsWriting.added(q: Project, made: PadsSound): Project? = replacedIn(q.liveTake)?.let { replaced ->
    val latest = q.liveTake == takeId
    val clip = made.clip
    q.padsHome(heard = !replaced)?.let { q.withPadsOn(it, clip, made.record, heard = !replaced, latest = latest) }
        ?: q.withPadsTrack(clip.file, clip.seconds, clip.start, made.record, heard = !replaced, latest = latest)
        ?: q.emptyAudioTrack()?.let { q.withPadsOn(it, clip, made.record, heard = !replaced, latest = latest) }
}

internal fun RhythmViewModel.writePads(
    writing: PadsWriting, spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>,
    start: Int, end: Int, songStart: Int, bpm: Double,
): Job? =
    audioJob(tr("Écriture des pads live…"), always = true) {
        val made = padsSound(spans, clips, start, end, songStart, bpm)
        padsWritings -= writing
        if (made == null) return@audioJob
        padSamples.register(made.prepared)
        // In every step the take is in (↶ and ↷ alike) and in what a take under way goes back to; never a step of its own.
        val before = project.value
        val room = writing.added(before, made) != null
        session.editEverywhere { writing.added(it, made) ?: it }
        performanceBefore = performanceBefore?.let { writing.added(it, made) ?: it }
        // C18-rythme-284: what the take lost, still on screen, is added to, never covered.
        val lost = takeLossNotice?.takeIf { it == _notice.value }
        fun lose(words: String) {
            takeLossNotice = listOfNotNull(lost, words).joinToString(" ")
            _notice.value = takeLossNotice
        }
        if (!room) {
            lose(tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés."))
            return@audioJob
        }
        pushAudio()
        pushMixer()
        AppLog.add("Live : pads gardés (${spans.size} passages, ${"%.1f".format(made.clip.seconds)} s)")
        // S-20-3: said only of the pads heard there; those of a take replaced since wait in « Prises ».
        val on = project.value.takeIf { writing.replacedIn(it.liveTake) == false }
            ?.audioTracks?.firstOrNull { it.clip?.file == made.clip.file }?.name
        // S-81-6: with the take's loss on screen too, next to it.
        val said = on?.let { tr("Les pads live de ta prise sont sur la piste audio « %s ».", it) }
        // S-91-11: an old take pushed out by the ninth is said by its name, as everywhere else.
        val gone = takeForgotten(before, project.value)
        if (gone != null) lose(listOfNotNull(said, gone).joinToString(" "))
        else if (said != null) { if (lost != null) lose(said) else _notice.value = said }
    }

/** What to say of an old take on [before]'s audio tracks that [now]'s hold no more (S-91-11); null: all are kept. */
internal fun takeForgotten(before: Project, now: Project): String? {
    fun takes(p: Project) = p.audioTracks.flatMap { listOfNotNull(it.clip) + it.otherTakes }
    val held = takes(now).mapTo(HashSet()) { it.file }
    return takes(before).lastOrNull { it.file !in held }
        ?.let { tr("Huit prises gardées : la plus ancienne (« %s ») est oubliée.", DefaultNames.shownSample(it.name)) }
}

/** S-20-7: the project closes: the pads still being written (never those ↶ stopped, nor those that failed) are written all the same. */
internal fun RhythmViewModel.keepPadsAtClose() {
    padsWritings.filter { !it.stopped && it.job?.let { job -> job.isActive || job.isCancelled } != false }.forEach { it.write(it) }
}

/** The pads written into the project closed, on disk; until it is done, the next project opened says they are not. */
private fun RhythmViewModel.writePadsAtClose(
    writing: PadsWriting, spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>,
    start: Int, end: Int, songStart: Int, bpm: Double,
) {
    val words = com.pocketstudio.app.padlive.KeptTake.closing(
        projectId, store.folder(projectId), tr("Les pads live de cette prise n'ont pas pu être écrits."),
        tr("Les pads live de ta prise n'ont pas pu être écrits dans « %s ».", DefaultNames.shown(project.value.name)),
    )
    // Two takes may end together: rendered side by side, each goes into the project after the one before it.
    val before = padsAtClose
    val done = CompletableDeferred<Unit>()
    padsAtClose = done
    ClosingSaves.launch(PADS_CLOSE_MS) {
        try {
            val made = try {
                padsSound(spans, clips, start, end, songStart, bpm)
            } catch (e: OutOfMemoryError) {
                // A very long take: [words] stay, the app too.
                AppLog.add("Live : pads trop lourds pour la mémoire à la fermeture")
                return@launch
            }
            made?.prepared?.native?.close()
            if (made == null) return@launch words.unsay()
            before?.await()
            // No room for them, or a project was opened meanwhile (it said so, and may be this one: not written over).
            if (writing.added(project.value, made) == null || !words.written(made.clip.file)) return@launch
            val was = project.value
            session.editEverywhere { writing.added(it, made) ?: it }
            val gone = takeForgotten(was, project.value)
            if (!session.flush()) return@launch words.say()
            // S-91-11: the old take these pads pushed out is said by its name, on the next project opened.
            if (gone != null) words.say(gone, tr("Dans « %s » : %s", DefaultNames.shown(was.name), gone)) else words.kept()
            AppLog.add("Live : pads gardés à la fermeture (${spans.size} passages)")
        } finally {
            done.complete(Unit)
        }
    }
}

/** The last take written as a project closed: the next one waits for it. Main thread. */
private var padsAtClose: CompletableDeferred<Unit>? = null

/** The pads of a long take are rendered away from the screen at most this long. */
private const val PADS_CLOSE_MS = 60_000L

/**
 * S-20-8: the audio track that holds the pads of takes before and nothing else, with room for one more: the versions
 * of the song share it. [heard]: nothing plays on it.
 */
private fun Project.padsHome(heard: Boolean): AudioTrack? = audioTracks.firstOrNull { t ->
    val takes = listOfNotNull(t.clip) + t.otherTakes
    t.frozenFrom == null && (t.clip == null || !heard) && takes.size in 1 until AudioTrack.MAX_TAKES && takes.all { it.song && it.name == DefaultNames.PADS_LIVE }
}

/** C18-rythme-79: an audio track with nothing on it, the fewest kept takes first. Null: every track holds a sound. */
private fun Project.emptyAudioTrack(): AudioTrack? =
    audioTracks.filter { it.clip == null && it.frozenFrom == null }.minByOrNull { it.otherTakes.size }

/** The pads on [track], already there: its other takes stay (the eighth goes). [heard]: playing, its strip made heard; else waiting in « Prises ». */
private fun Project.withPadsOn(track: AudioTrack, clip: AudioClip, pads: PadTakeRecord, heard: Boolean, latest: Boolean): Project {
    val written = withAudioTrack(if (heard) track.copy(clip = clip) else track.copy(previous = clip, older = track.otherTakes))
    val strip = AudioTrack.mixerChannel(track.id)
    // S-91-11: a track left muted, or at zero, would keep the take silent.
    val open = if (!heard) written else written.copy(mixer = written.mixer.copy(channels = written.mixer.channels.mapIndexed { i, c -> if (i == strip) c.audible() else c }))
    return if (latest) open.copy(padLive = open.padLive.copy(take = pads.copy(track = track.id))) else open
}

/** This strip heard: not muted, never at zero (back to the usual level). */
internal fun com.pocketstudio.model.Channel.audible(): com.pocketstudio.model.Channel = copy(mute = false, volume = if (volume > 0f) volume else 0.8f)
