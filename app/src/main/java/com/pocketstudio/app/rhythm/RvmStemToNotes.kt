package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.BASS_STEM
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.VOICE_LABEL
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.VOICE_STEM
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.intoFirstTrack
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixSecondsPerStep
import com.pocketstudio.model.remixTimeAtStep
import com.pocketstudio.model.songStepOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Bass and voice of the song as notes. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « La basse en notes »: the bass stem followed note by note over the bars where the scene shown
 * plays in the song (as heard there, on the project's sixteenths, at most 16 bars), on a new
 * bass track (any sound can play it) or, [acid], on the Acid 303. One undo step.
 */
internal fun RhythmViewModel.bassToNotesBody(acid: Boolean) = stemToNotes(voice = false, acid = acid)

/**
 * Step 7f: « La voix en notes »: the sung melody of the « Voix » stem followed note by note, as
 * [bassToNotes] does the bass, on a new melody track (any sound can sing it). One undo step.
 */
internal fun RhythmViewModel.voiceToNotesBody() = stemToNotes(voice = true, acid = false)

internal fun RhythmViewModel.stemToNotes(voice: Boolean, acid: Boolean) {
    val source = stems ?: return
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val p = project.value
    val rate = OfflineExport.SAMPLE_RATE
    val part = p.song.indexOfFirst { it.scene == p.scene }
    val step0 = if (part >= 0) p.songStepOf(part) else p.remix.atStep
    val maxSteps = if (acid) com.pocketstudio.model.AcidPattern.MAX_STEPS else com.pocketstudio.model.NoteClip.MAX_STEPS
    val steps = (if (part >= 0) p.partSteps(p.song[part]) else 8 * p.stepsPerBar).coerceIn(p.stepsPerBar, maxSteps)
    // Frames of the song as separated a sixteenth lasts here (the song stretched or not).
    val stepFrames = p.remixSecondsPerStep() * rate
    val partStart = Math.round(p.remixTimeAtStep(step0) * rate).coerceAtLeast(0L)
    val song = p.remix.name.ifBlank { "Remix" }
    if (stepFrames <= 0 || partStart >= source.frames) return
    _sampleTask.value = SampleTask.Busy(if (voice) tr("La voix de %s en notes…", song) else tr("La basse de %s en notes…", song))
    viewModelScope.launch {
        try {
            val notes = withContext(Dispatchers.Default) {
                // n° 23: from where it sings (the part shown may be the song's silent intro: two notes, then
                // nothing): the bars of the song with the most singing, from the part's bar on, else from the start.
                val stem = if (voice) VOICE_STEM else BASS_STEM
                val barFrames = stepFrames * p.stepsPerBar.coerceAtLeast(1)
                val levels = stemBarLevels(source, stem, barFrames)
                val fromBar = (partStart / barFrames).toInt()
                val after = levels.copyOfRange(fromBar.coerceAtMost(levels.size), levels.size)
                val bars = steps / p.stepsPerBar.coerceAtLeast(1)
                val pick = if (after.any { it >= 0.25 * (levels.maxOrNull() ?: 0.0) && it > 0 }) fromBar + com.pocketstudio.model.SongMatter.singingStart(after, bars)
                else com.pocketstudio.model.SongMatter.singingStart(levels, bars)
                val start = if (levels.isEmpty()) partStart else Math.round(pick * barFrames).coerceIn(0L, source.frames - 1)
                val count = minOf(source.frames - start, Math.round(stepFrames * (steps + 2)))
                if (voice) com.pocketstudio.model.SongMatter.voiceNotes(monoOf(source.extract(VOICE_STEM, start, count)), rate, stepFrames, steps)
                else com.pocketstudio.model.SongMatter.bassNotes(monoOf(source.extract(BASS_STEM, start, count)), rate, stepFrames, steps)
            }
            if (notes.isEmpty()) {
                _sampleTask.value = SampleTask.Failed(if (voice) tr("Pas de notes de voix trouvées dans %s.", song) else tr("Pas de notes de basse trouvées dans %s.", song))
                return@launch
            }
            _sampleTask.value = SampleTask.Idle
            if (acid) {
                session.edit { q -> q.copy(acid = q.acid.copy(length = steps, steps = com.pocketstudio.model.SongMatter.acidSteps(notes, steps, q.acid.root))) }
                pushAcid(project.value.acid)
                _notice.value = tr("La basse de %1\$s sur l'Acid 303 : %2\$d notes.", song, notes.size)
            } else {
                val q = project.value
                val style = com.pocketstudio.app.library.styleOfProject(q.name)?.let(com.pocketstudio.model.StarterWizard::style)
                val kind = if (voice) com.pocketstudio.model.TrackKind.Melody else com.pocketstudio.model.TrackKind.Bass
                val next = com.pocketstudio.model.NewTracks.add(q, kind, style, false) ?: run {
                    _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
                    return@launch
                }
                val added = next.tracks.first { t -> q.tracks.none { it.id == t.id } }.id
                // The first track deleted from « Mes pistes »: this one takes its place (as « Ajouter une piste »).
                val reuse = q.firstTrackDeleted
                val id = if (reuse) 0 else added
                val name = com.pocketstudio.model.DefaultNames.stemPad(if (voice) VOICE_LABEL else "Basse", song)
                session.edit {
                    userTrack(next, added).let { r ->
                        // n° 23: the voice sings with a soft, voice-like sound at first (not the melody's test-like lead).
                        r.copy(tracks = r.tracks.map { t ->
                            if (t.id == added) t.copy(name = name, notes = com.pocketstudio.model.NoteClip(steps = steps, notes = notes))
                                .let { if (voice) it.copy(synth = com.pocketstudio.model.SongMatter.VOICE_SOUND) else it } else t
                        })
                    }.let { if (reuse) it.intoFirstTrack(added) else it }
                }
                pushTracks()
                pushMixer()
                if (reuse) pushAutomation()
                selectTrack(id)
                _notice.value = if (voice) tr("La voix de %1\$s en %2\$d notes sur une piste à elle : change son son comme tu veux.", song, notes.size)
                else tr("La basse de %1\$s en %2\$d notes sur une piste à elle : change son son comme tu veux.", song, notes.size)
            }
            AppLog.add("Remix : ${if (voice) "voix" else "basse"} en ${notes.size} notes${if (acid) " (Acid 303)" else ""}")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.add("Remix : ${if (voice) "voix" else "basse"} en notes impossible (${e.message})")
            _sampleTask.value = SampleTask.Failed(tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
        }
    }
}

/**
 * n° 23: each bar's loudness of stem [stem] (root mean square, mono), read ten seconds at a time
 * (a whole song never sits in memory). Worker thread.
 */
internal fun RhythmViewModel.stemBarLevels(source: NativeStems, stem: Int, barFrames: Double): DoubleArray {
    if (barFrames <= 0) return DoubleArray(0)
    val bars = (source.frames / barFrames).toInt()
    val sums = DoubleArray(bars)
    val piece = 10L * OfflineExport.SAMPLE_RATE
    var at = 0L
    while (at < source.frames) {
        val mono = monoOf(source.extract(stem, at, minOf(piece, source.frames - at)))
        for (i in mono.indices) {
            val b = ((at + i) / barFrames).toInt()
            if (b < bars) sums[b] += mono[i].toDouble() * mono[i]
        }
        at += piece
    }
    return DoubleArray(bars) { kotlin.math.sqrt(sums[it] / barFrames) }
}
