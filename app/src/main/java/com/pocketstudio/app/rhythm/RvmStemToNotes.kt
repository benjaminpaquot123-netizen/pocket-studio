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
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.intoFirstTrack
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixSecondsPerStep
import com.pocketstudio.model.remixTimeAtStep
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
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

/** [scene]: the brick it was asked from, the notes land there whatever is shown when they are ready (C18-remix-127). */
internal fun RhythmViewModel.stemToNotes(voice: Boolean, acid: Boolean, scene: Int = project.value.scene) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val p = project.value
    val bricks = p.allScenes
    val source = songStems() ?: return whenSongRead {
        when (val at = brickNow(scene, bricks)) {
            null -> _sampleTask.value = SampleTask.Failed(tr("Cette brique n'existe plus."))
            else -> stemToNotes(voice, acid, at)
        }
    }
    val rate = OfflineExport.SAMPLE_RATE
    val part = p.song.indexOfFirst { it.scene == scene }
    val step0 = if (part >= 0) p.songStepOf(part) else p.remix.atStep
    val maxSteps = if (acid) com.pocketstudio.model.AcidPattern.MAX_STEPS else com.pocketstudio.model.NoteClip.MAX_STEPS
    val room = (if (part >= 0) p.partSteps(p.song[part]) else 8 * p.stepsPerBar).coerceIn(p.stepsPerBar, maxSteps)
    // C18-remix-136: whole bars only (in 3/4, 60 steps of the 303's 64), or its loop leaves the bars.
    val steps = room / p.stepsPerBar * p.stepsPerBar
    // Frames of the song as separated a sixteenth lasts here (the song stretched or not).
    val stepFrames = p.remixSecondsPerStep() * rate
    val partAt = p.remixTimeAtStep(step0) * rate
    val partStart = Math.round(partAt).coerceAtLeast(0L)
    val song = p.remix.name.ifBlank { "Remix" }
    if (stepFrames <= 0 || partStart >= source.frames) {
        _sampleTask.value = SampleTask.Failed(tr("Ce passage est après la fin du morceau."))
        return
    }
    _sampleTask.value = SampleTask.Busy(if (voice) tr("La voix de %s en notes…", song) else tr("La basse de %s en notes…", song))
    viewModelScope.launch {
        try {
            val notes = withContext(Dispatchers.Default) {
                // n° 23: from where it sings (the part shown may be the song's silent intro: two notes, then
                // nothing): the bars of the song with the most singing, from the part's bar on, else from the start.
                val stem = if (voice) VOICE_STEM else BASS_STEM
                val barFrames = stepFrames * p.stepsPerBar.coerceAtLeast(1)
                // C18-remix-77: the bars counted are the project's (as heard there), not every fourth beat from the file's start.
                val origin = Math.round(partAt - kotlin.math.floor(partAt / barFrames) * barFrames).coerceIn(0L, source.frames)
                val levels = stemBarLevels(source, stem, barFrames, origin)
                val fromBar = Math.round((partStart - origin) / barFrames).toInt().coerceAtLeast(0)
                val after = levels.copyOfRange(fromBar.coerceAtMost(levels.size), levels.size)
                val bars = steps / p.stepsPerBar.coerceAtLeast(1)
                val pick = if (after.any { it >= 0.25 * (levels.maxOrNull() ?: 0.0) && it > 0 }) fromBar + com.pocketstudio.model.SongMatter.singingStart(after, bars)
                else com.pocketstudio.model.SongMatter.singingStart(levels, bars)
                val start = if (levels.isEmpty()) partStart else (origin + Math.round(pick * barFrames)).coerceIn(0L, source.frames - 1)
                val count = minOf(source.frames - start, Math.round(stepFrames * (steps + 2)))
                if (voice) com.pocketstudio.model.SongMatter.voiceNotes(monoOf(source.extract(VOICE_STEM, start, count)), rate, stepFrames, steps)
                else com.pocketstudio.model.SongMatter.bassNotes(monoOf(source.extract(BASS_STEM, start, count)), rate, stepFrames, steps)
            }
            if (notes.isEmpty()) {
                _sampleTask.value = SampleTask.Failed(if (voice) tr("Pas de notes de voix trouvées dans %s.", song) else tr("Pas de notes de basse trouvées dans %s.", song))
                return@launch
            }
            _sampleTask.value = SampleTask.Idle
            // C18-remix-127: the brick asked from, even with another one shown by now.
            val target = brickNow(scene, bricks) ?: run {
                _sampleTask.value = SampleTask.Failed(tr("Cette brique n'existe plus."))
                return@launch
            }
            val shown = project.value.scene
            // C18-rythme-102: « en 1 note ».
            val found = com.pocketstudio.model.i18n.trCount(notes.size, "1 note", "%d notes")
            fun Project.on(index: Int) = if (index == this.scene) this else switchScene(index)
            if (acid) {
                session.edit { now ->
                    val q = now.on(target)
                    q.copy(acid = q.acid.copy(length = steps, steps = com.pocketstudio.model.SongMatter.acidSteps(notes, steps, q.acid.root))).on(shown)
                }
                pushAcid(project.value.acid)
                _notice.value = tr("La basse de %1\$s sur l'Acid 303 : %2\$s.", song, found)
            } else {
                val q = project.value.on(target)
                val style = (q.style ?: com.pocketstudio.app.library.styleOfProject(q.name))?.let(com.pocketstudio.model.StarterWizard::style)
                val kind = if (voice) com.pocketstudio.model.TrackKind.Melody else com.pocketstudio.model.TrackKind.Bass
                val next = com.pocketstudio.model.NewTracks.add(q, kind, style, false) ?: run {
                    _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
                    return@launch
                }
                val added = next.tracks.firstOrNull { t -> q.tracks.none { it.id == t.id } }?.id ?: 0
                // The first track deleted from « Mes pistes »: this one takes its place (as « Ajouter une piste »).
                val reuse = q.firstTrackDeleted && added != 0
                val id = if (reuse) 0 else added
                val name = com.pocketstudio.model.DefaultNames.stemTrack(if (voice) VOICE_LABEL else "Basse", song)
                session.edit {
                    userTrack(next, added).let { r ->
                        // n° 23: the voice sings with a soft, voice-like sound at first (not the melody's test-like lead).
                        r.withTrack(r.track(added).copy(name = name, notes = com.pocketstudio.model.NoteClip(steps = steps, notes = notes))
                            .let { if (voice) it.copy(synth = com.pocketstudio.model.SongMatter.VOICE_SOUND) else it })
                    }.let { if (reuse) it.intoFirstTrack(added) else it }.on(shown)
                }
                pushTracks()
                pushMixer()
                if (id == 0) pushAutomation()
                selectTrack(id)
                _notice.value = if (voice) tr("La voix de %1\$s en %2\$s sur une piste à elle : change son son comme tu veux.", song, found)
                else tr("La basse de %1\$s en %2\$s sur une piste à elle : change son son comme tu veux.", song, found)
            }
            if (target != shown) syncEngine()  // the song plays that brick too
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
 * Where brick [scene] of [before] (the bricks when the work began) is now: moved, it is followed; edited, it is still in its
 * place; null once it is gone, another brick in its place or not. The names (A, B…) say the place, not the brick.
 */
private fun RhythmViewModel.brickNow(scene: Int, before: List<Scene>): Int? {
    val was = before.map { it.copy(name = "") }
    val now = project.value.allScenes.map { it.copy(name = "") }
    val asked = was.getOrNull(scene) ?: return scene
    if (now.getOrNull(scene) == asked) return scene
    now.indices.firstOrNull { now[it] == asked && was.getOrNull(it) != asked }?.let { return it }
    return scene.takeIf { it in now.indices && now[it] !in was }
}

/**
 * n° 23: each bar's loudness of stem [stem] (root mean square, mono), read ten seconds at a time
 * (a whole song never sits in memory), the first bar at frame [origin]. Worker thread.
 */
internal fun RhythmViewModel.stemBarLevels(source: NativeStems, stem: Int, barFrames: Double, origin: Long = 0L): DoubleArray {
    if (barFrames <= 0) return DoubleArray(0)
    val bars = ((source.frames - origin) / barFrames).toInt()
    val sums = DoubleArray(bars)
    val piece = 10L * OfflineExport.SAMPLE_RATE
    var at = origin
    while (at < source.frames) {
        val mono = monoOf(source.extract(stem, at, minOf(piece, source.frames - at)))
        for (i in mono.indices) {
            val b = ((at + i - origin) / barFrames).toInt()
            if (b < bars) sums[b] += mono[i].toDouble() * mono[i]
        }
        at += piece
    }
    return DoubleArray(bars) { kotlin.math.sqrt(sums[it] / barFrames) }
}
