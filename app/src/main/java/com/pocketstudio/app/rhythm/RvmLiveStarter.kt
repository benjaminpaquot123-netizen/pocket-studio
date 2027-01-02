package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.SILENT
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.stemView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Pads that fill themselves. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The live pads opened empty (Benjamin's list n° 12): the ready-to-play set
 * ([com.pocketstudio.model.LiveStarter]) made by [make] at the project's tempo goes on them,
 * once per project (emptied by hand later, they stay empty). One quiet step: « Annuler » never
 * meets it. A pad filled meanwhile keeps its sound.
 */
internal fun RhythmViewModel.fillLiveStarterBody(make: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) {
    if (!NativeEngine.isAvailable || !com.pocketstudio.model.LiveStarter.wanted(project.value) || liveStarterJob?.isActive == true) return
    // Asked again: why the last try failed is no longer true.
    if (_sampleTask.value === liveStarterFailure) _sampleTask.value = SampleTask.Idle
    val job = viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
        try {
            awaitSoundsLoaded()
            val madeAt = project.value.tempoBpm
            val sounds = make(madeAt)
            val made = HashMap<Int, com.pocketstudio.model.LiveStarter.Made>()
            for ((i, sound) in sounds) {
                val pad = com.pocketstudio.model.LiveStarter.PADS.getOrNull(i) ?: continue
                val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(sound.first, pad.name) }
                padSamples.register(prepared)
                made[i] = com.pocketstudio.model.LiveStarter.Made(sample.file, sound.second)
            }
            // Its loops follow the tempo from then on (step 4e), its hits stay as they are.
            val files = made.values.map { it.file }.toSet()
            // In every step of Annuler too: undoing an older change leaves the pads filled (C18-live-97).
            session.editEverywhere { q ->
                val live = com.pocketstudio.model.LiveStarter.applied(q.live, made)
                q.copy(live = live.copy(clips = live.clips.map { c -> if (c != null && c.file in files && !c.oneShot) c.copy(bpm = madeAt) else c }))
            }
            pushLive()
            AppLog.add("Pads prêts à jouer : ${made.size} sons posés")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            AppLog.add("Pads prêts à jouer : mémoire insuffisante")
            sayLiveStarterFailed()
        } catch (e: Throwable) {
            // Audit ultra round 2, zone 1: an engine that cannot take a sound ends the set here, never the app.
            AppLog.add("Pads prêts à jouer : échec (${e.message ?: e.javaClass.simpleName})")
            sayLiveStarterFailed()
        } finally {
            // One given up on ([LIVE_STARTER_MS]) never hides the « Préparation… » of the next.
            if (liveStarterJob === coroutineContext[kotlinx.coroutines.Job]) _liveStarting.value = false
        }
    }
    liveStarterJob = job
    _liveStarting.value = true
    job.start()
    // T12-56: « Préparation… » never stays, even when making a sound blocks its thread (a cancel alone would wait for it).
    viewModelScope.launch {
        if (kotlinx.coroutines.withTimeoutOrNull(LIVE_STARTER_MS) { job.join() } != null) return@launch
        AppLog.add("Pads prêts à jouer : trop long, abandonné")
        job.cancel()
        if (liveStarterJob !== job) return@launch
        liveStarterJob = null
        _liveStarting.value = false
        sayLiveStarterFailed()
    }
}

/** T12-56: why Pad Live opens without its ready pads; a sound being loaded or recorded keeps its own message, and this one is said right after (S-rvm-1). */
internal fun RhythmViewModel.sayLiveStarterFailed() {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
        val failed = liveStarterJob
        viewModelScope.launch {
            // Idle: neither its own words cut short, nor another failure hidden.
            _sampleTask.first { it is SampleTask.Idle }
            // Asked again meanwhile: the new try has its own end to tell.
            if (liveStarterJob === failed) sayLiveStarterFailed()
        }
        return
    }
    _sampleTask.value = SampleTask.Failed(tr("Les pads prêts à jouer n'ont pas pu être préparés : pose tes sons, ou rouvre Pad Live pour réessayer.")).also { liveStarterFailure = it }
}

/**
 * A song the assistant made ([Project.livePadsPending]): each track's loop of the scene where it
 * plays fullest, the riser's impact and the whole scene go onto the free live pads
 * ([com.pocketstudio.model.LivePadPlan]), rendered offline from the song as written, one by one
 * on a private engine (as « Rééchantillonner » records the song). One quiet change at the end, put in every
 * undo and redo step (an « Annuler » never meets it nor takes the pads off); pads already set stay. Interrupted (the
 * project closed), it starts over next time; failed, the pads stay empty and it is not tried again.
 */
internal fun RhythmViewModel.fillLivePads() {
    if (!NativeEngine.isAvailable || liveFill?.isActive == true) return
    liveFill = viewModelScope.launch {
        // Banks and multizone instruments still opening: waited for (else their track renders
        // silent, or its synth stand-in).
        awaitSoundsLoaded()
        // The song as it is once the sounds are in (edits made while waiting included).
        val p = project.value
        val plan = com.pocketstudio.model.LivePadPlan.of(p)
        val made = ArrayList<LiveClip>()
        try {
            for (spec in plan) {
                val view = p.stemView(spec.key, spec.scene)
                val frames = OfflineExport.framesFor(spec.bars, p.tempoBpm, p.beatsPerBar)
                val tail = if (spec.oneShot) OfflineExport.SAMPLE_RATE * 2L else OfflineExport.SAMPLE_RATE / 2L
                // A private engine costs tens of milliseconds to build: off the main thread.
                val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
                val data = try {
                    NativeEngine.captureInto(job) {
                        syncEngine(view)
                        NativeEngine.setMetronome(false)
                        // The view has no target (stemView); said again here: the pad is
                        // brought to the song's loudness once, live, in the master chain.
                        NativeEngine.setLoudnessTarget(null)
                    }
                    withContext(Dispatchers.Default) { job.renderToArray(frames, tail) }
                } finally {
                    // Native instruments share reference counts: freed on the main thread only.
                    withContext(NonCancellable + Dispatchers.Main) { job.close() }
                }
                if (data.isEmpty()) continue
                val audio = withContext(Dispatchers.Default) {
                    if (spec.oneShot) com.pocketstudio.app.library.SoundLibraryViewModel.trimSilence(data)
                    else com.pocketstudio.app.library.SoundLibraryViewModel.loopOf(data, frames)
                }
                // A track the scene leaves silent (a riser held shut): no pad for it.
                if (audio.none { kotlin.math.abs(it) > SILENT }) continue
                val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), spec.name) }
                padSamples.register(prepared)
                made += LiveClip(sample.file, sample.name, (spec.bars * p.beatsPerBar).coerceAtMost(LivePads.MAX_BEATS), spec.oneShot, bpm = if (spec.oneShot) 0.0 else p.tempoBpm)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("Pads live du morceau : échec (${e.message ?: e.javaClass.simpleName})")
        } catch (e: OutOfMemoryError) {
            AppLog.add("Pads live du morceau : mémoire insuffisante")
        }
        // In every undo and redo step too: an « Annuler » of an edit made while they were rendered keeps
        // the pads (else they came off, and were rendered again at the next opening).
        session.editEverywhere { q ->
            var live = q.live
            var next = 0
            for (clip in made) {
                while (next < LivePads.MAX && live.clips.getOrNull(next) != null) next++
                if (next >= LivePads.MAX) break
                live = live.with(next, clip.sanitized())
                next++
            }
            q.copy(live = live, livePadsPending = false)
        }
        pushLive()
        AppLog.add("Pads live du morceau : ${made.size} sons préparés")
    }
}
