package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.TAKE_SAVE_RETRY_MS
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.Project
import com.pocketstudio.model.PunchIn
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.passageBase
import com.pocketstudio.model.passageForgets
import com.pocketstudio.model.takeForgets
import com.pocketstudio.model.track
import com.pocketstudio.model.withFirstTakeLevel
import com.pocketstudio.model.withKeptTake
import com.pocketstudio.model.withPassage
import com.pocketstudio.model.withTake
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// End of an audio take and where it is placed. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** [full]: the take ended by itself at its longest (seconds): said kept only once it is on its track (C18-rythme-468). */
internal fun RhythmViewModel.endTake(full: Int?) {
    val ui = _audioRecording.value ?: return
    // Kept: the track made for the take is the user's now, never dropped by a later cancel (C01 review);
    // only a take that gives nothing takes it away (lot A, SONS-77).
    val made = trackMadeForTake
    trackMadeForTake = null
    val handle = recordHandle
    recordHandle = 0L
    recordPoll?.cancel()
    _audioRecording.value = null
    takeToken = null
    recordingSong = false
    val request = if (handle != 0L) takeRequest(handle, ui.waiting) else null
    val punch = takePlan?.punch
    takePlan = null
    stopMonitor()
    if (_transport.value.playing) togglePlay()
    endTakeMute()
    // Revue neuve (MOYEN 3): the clip the punch silenced sounds again whatever becomes of the take
    // (too short, silent, lost, failed); a punch kept is pushed again once placed.
    if (punch != null) pushAudio()
    if (request == null) { dropTrackMadeForTake(made); return }
    // Written into the project outside this screen: closing the app now keeps the take.
    val written = TakeVault.app.finish(request)
    _takeSaving.value = true
    takeJob = audioJob(tr("Écriture de la prise…"), always = true) {
        val r = written.await()
        if (r !is TakeVault.Outcome.Saved) dropTrackMadeForTake(made)
        when (r) {
            is TakeVault.Outcome.Saved -> {
                if (punch != null) placePunch(r, punch) else placeTake(r, request.latencyFrames)
                if (full != null) _notice.value = tr("La prise s'est arrêtée toute seule : elle a atteint sa durée maximale (%d s). Elle est gardée.", full)
            }
            TakeVault.Outcome.Nothing -> Unit  // stopped during the count-in: nothing was recorded
            TakeVault.Outcome.TooShort -> throw UserMessage(tr("La prise est trop courte ou le micro n'a rien donné."))
            TakeVault.Outcome.Silent -> throw UserMessage(tr("Le micro n'a rien entendu : rapproche-toi et réessaie."))
            TakeVault.Outcome.Lost -> throw UserMessage(tr("La prise n'a pas pu être récupérée : réessaie."))
            is TakeVault.Outcome.Failed -> throw r.error
        }
    }
    // Annuler waits until the take is on its track (or has failed).
    takeJob?.invokeOnCompletion { _takeSaving.value = false } ?: run { _takeSaving.value = false }
}

/** A written take onto its track (one undo step); once saved with the project, its waiting note goes. */
internal suspend fun RhythmViewModel.placeTake(r: TakeVault.Outcome.Saved, latencyFrames: Int) {
    // On its track and saved first: whatever fails afterwards (memory for the engine's copy),
    // the take is in the project, and its sound comes back from its file.
    // Whatever was touched on the track while it was sung, it goes there (C18-remix-110).
    fun onto(p: Project) = r.take.copy(replaces = p.audioTracks.firstOrNull { it.id == r.take.track }?.clip?.file)
    val forgotten = project.value.let { it.takeForgets(onto(it)) }
    // The track's first take: brought to a usual voice level, « Voix claire » on a bare strip
    // (03 G2; one undo step with the take). A retake keeps the volume chosen.
    val first = project.value.audioTracks.firstOrNull { it.id == r.take.track }?.clip == null
    val gain = if (first) withContext(Dispatchers.Default) { AudioEdits.voiceLevelGain(r.pcm, AudioClip.MAX_GAIN) } else 1f
    takeLevels[r.take.file] = 1f
    val heard = sceneHeard()
    val before = project.value
    val top = session.undoTop
    session.edit { p -> p.withTake(onto(p)).let { if (first) it.withFirstTakeLevel(r.take.track, r.take.file, gain) else it } }
    if (session.undoTop !== top) markTakeStep()
    // The ninth take: the oldest leaves the take picker (its sound waits a week aside; Annuler brings it back).
    sayForgotten(forgotten)
    // V2-067: a track plays one take: the one sung at another place plays no more, and where to find it is said.
    val old = before.audioTracks.firstOrNull { it.id == r.take.track }?.clip
    val new = project.value.audioTracks.firstOrNull { it.id == r.take.track }?.clip
    if (old != null && new != null && !samePlace(old, new)) {
        val gone = _done.value.takeIf { forgotten != null }
        val kept = tr("La prise d'avant, à un autre passage, ne joue plus : elle est gardée dans « Prises » de cette piste.")
        _done.value = listOfNotNull(kept, gone).joinToString(" ")
    }
    AppLog.add("Prise audio : ${"%.1f".format(r.take.seconds)} s, latence compensée ${latencyFrames * 1000 / OfflineExport.SAMPLE_RATE} ms")
    // The waiting note goes only once the project with the take is really on disk.
    saveTake(r.take.file)
    val prepared = withContext(Dispatchers.Default) { padSamples.prepared(r.take.file, r.pcm) }
    padSamples.register(prepared)
    pushAudio()
    // Its « Voix claire », put on the strip with a first take, is heard from the first ▶ (C18-rythme-369).
    if (first) pushMixer()
    followThawed(heard, before)
    // Long clips weigh tens of MB each: older takes and edits leave memory (Annuler reloads them).
    pruneSounds()
}

/** The project with the take [file] on its track goes to disk, then its waiting note goes; a phone too full tries again. */
internal suspend fun RhythmViewModel.saveTake(file: String) {
    unsavedTakes += file
    if (saveAndSettleTakes()) return
    AppLog.add("Prise : projet pas encore sauvé, la prise reste en attente")
    if (takeSaves?.isActive == true) return
    takeSaves = viewModelScope.launch {
        while (unsavedTakes.isNotEmpty()) {
            kotlinx.coroutines.delay(TAKE_SAVE_RETRY_MS)
            saveAndSettleTakes()
        }
    }
}

/**
 * Everything to disk (false: not yet). The takes placed before it are then in the project saved,
 * or undone in it: their waiting notes go, or the next opening would put them back (C18-rythme-223).
 */
internal suspend fun RhythmViewModel.saveAndSettleTakes(): Boolean = withContext(NonCancellable) {
    val placed = unsavedTakes.toList()
    val saved = session.flush()
    if (saved && placed.isNotEmpty()) {
        withContext(Dispatchers.IO) { placed.forEach { PendingTakes.remove(store.folder(projectId), it) } }
        unsavedTakes -= placed.toSet()
    }
    saved
}

/** Both sung at the same place: over the whole song, or in the same part. */
private fun samePlace(a: AudioClip, b: AudioClip) = a.song == b.song && (if (a.song) a.start == b.start else a.scene == b.scene)

/** The ninth take pushed [forgotten] out of the takes kept. */
internal fun RhythmViewModel.sayForgotten(forgotten: AudioClip?) {
    if (forgotten == null) return
    AppLog.add("Prise : la plus ancienne (${forgotten.file}) quitte les prises gardées")
    _done.value = tr("Huit prises gardées : la plus ancienne (« %s ») est oubliée. Annuler la ramène.", forgotten.name)
}

/** The sound [now] of [voice] is the one of [sung] played backwards, made louder or not (« Normaliser »). */
private fun RhythmViewModel.reversedSince(voice: AudioClip, now: Pcm, sung: AudioClip): Boolean {
    if (voice.file == sung.file) return false
    val then = try {
        padSamples.read(sung.file)
    } catch (e: java.io.IOException) {
        AppLog.add("Prise : la voix d'origine n'a pas pu être relue (${e.message})")
        return false
    }
    if (then.frames != now.frames || then.channels != now.channels) return false
    val peak = AudioEdits.peak(then)
    if (peak < 1e-6f) return false
    val gain = AudioEdits.peak(now) / peak
    val near = 1e-4f * gain.coerceAtLeast(1f)
    fun same(at: (Int) -> Int): Boolean {
        for (f in 0 until now.frames) for (c in 0 until now.channels) {
            if (kotlin.math.abs(now.data[f * now.channels + c] - gain * then.data[at(f) * now.channels + c]) > near) return false
        }
        return true
    }
    return !same { it } && same { now.frames - 1 - it }
}

/**
 * A punch-in's take: its bars replace the clip's in a new sound file (one undo step), the clip
 * as it was kept first in the take picker. What was set on the clip meanwhile stays (C18-remix-112);
 * its sound edited meanwhile, even during the splice, is the one the bars go into (C18-remix-110);
 * reversed meanwhile, the bars are reversed with it (N-02-3).
 */
internal suspend fun RhythmViewModel.placePunch(r: TakeVault.Outcome.Saved, punch: PunchIn) {
    val folder = store.folder(projectId)
    var base = project.value.passageBase(r.take)
    if (base == null) {
        placeTake(r, 0)
        return
    }
    while (base != null) {
        val voice = base
        var level = takeLevels[voice.file]
        val passage = try {
            withContext(Dispatchers.Default) {
                val old = padSamples.read(voice.file)
                val raised = level ?: AudioEdits.guessedLevel(old, r.pcm, voice.gain).also { level = it }
                val louder = AudioEdits.passageLevel(r.pcm, raised, voice.gain)
                fun sewn(into: Pcm) = AudioEdits.passage(into, punch, r.pcm, r.take.start, r.take.bpm, louder)
                // What the bars add before the first word is at the end once reversed: the voice starts where it did.
                if (reversedSince(voice, old, punch.clip)) sewn(AudioEdits.reverse(old))?.let { AudioEdits.Passage(AudioEdits.reverse(it.pcm), leadSeconds = 0.0) }
                else sewn(old)
            }
        } catch (e: java.io.IOException) {
            AppLog.add("Prise : la voix à compléter n'a pas pu être relue (${e.message})")
            null
        } catch (e: OutOfMemoryError) {
            AppLog.add("Prise : pas assez de mémoire pour compléter la voix")
            null
        }
        val top = session.undoTop
        var forgotten: AudioClip? = null
        if (passage == null) {
            // The bars cannot go into the voice: kept on their own in « Prises ».
            forgotten = project.value.passageForgets(r.take.track)
            session.edit { it.withKeptTake(r.take) }
        } else {
            val (sample, prepared) = withContext(Dispatchers.IO) {
                padSamples.add(passage.pcm, voice.name).also {
                    // The app may close from here on: the next opening knows which sound holds the passage.
                    PendingTakes.write(folder, r.take.copy(spliced = it.first.file))
                }
            }
            padSamples.register(prepared)
            level?.let { takeLevels[sample.file] = it }
            val now = project.value.passageBase(r.take)
            if (now != null && now.file != voice.file) {
                base = now
                continue
            }
            forgotten = project.value.passageForgets(r.take.track)
            session.edit { p ->
                val onto = p.passageBase(r.take) ?: return@edit p.withTake(r.take)
                p.withPassage(r.take, onto, sample.file, passage.pcm.seconds, passage.leadSeconds)
            }
        }
        if (session.undoTop !== top) markTakeStep()
        sayForgotten(forgotten)
        base = null
    }
    AppLog.add("Prise audio : mesures ${punch.from / project.value.stepsPerBar + 1} à ${punch.until / project.value.stepsPerBar} refaites")
    saveTake(r.take.file)
    reloadMissingSamples()
    pushAudio()
    pruneSounds()
}
