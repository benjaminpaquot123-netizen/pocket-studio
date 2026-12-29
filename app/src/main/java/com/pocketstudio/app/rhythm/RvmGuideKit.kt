package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Kit of the guide. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Socle 2 (owner: every tutorial on its style's box of sounds): the style's pack sounds on their
 * pads ([com.pocketstudio.model.tuto.TutoKit.sounds]: pad → pack id, pack name, sound), each decoded and
 * prepared, then all placed in one undo step; the other pads keep theirs, the studio voices on
 * those pads leave. [done] true once at least one came (a sound that cannot be read keeps the built-in one).
 */
internal fun RhythmViewModel.loadTutoKitBody(sounds: Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>>, done: (Boolean) -> Unit) {
    // Review (MINEUR 1): one load at a time (the offer may be seen again while this one runs).
    if (tutoKitLoading) return
    tutoKitLoading = true
    viewModelScope.launch {
        try {
            val app = getApplication<Application>()
            val pads = ArrayList<Pair<Int, PadSample>>()
            // Lot 6, T2 (seat D b #31): a pad the course names by its studio voice (« Rumble », « 808 ») keeps that
            // name with the pack's sound (it was « Techno · Caisse 2 », a name no step says).
            val voices = project.value.padVoices
            for ((lane, s) in sounds) {
                val (id, name, sound) = s
                val kept = voices[lane]?.kind?.takeIf { it == PadVoice.RUMBLE || it == PadVoice.BASS_808 }?.let { PadVoice.NAMES[it] }
                val file = com.pocketstudio.app.library.PackStore.file(app, id, sound)
                val pcm = withContext(Dispatchers.IO) {
                    runCatching { tutoKitDecodeForTest?.invoke(file) ?: com.pocketstudio.app.audio.AudioDecoder.decode(app, Uri.fromFile(file)) }
                        .onFailure { AppLog.add("Tuto : son du kit illisible, ${sound.file} (${it.message})") }.getOrNull()
                } ?: continue
                val prepared = runCatching { withContext(Dispatchers.IO) { padSamples.add(pcm.withoutTail(), kept ?: tutoPadName(name, lane)) } }
                    .onFailure { AppLog.add("Tuto : son du kit non préparé, ${sound.file} (${it.message})") }.getOrNull() ?: continue
                padSamples.register(prepared.second)
                pads += lane to prepared.first.copy(choke = if (lane == 5 || lane == 6) 1 else 0)
            }
            // Tour 9, CYMBALE-RIDE D2: a course with a ride whose pack has none gets the assistant's shaped ride (the
            // kit's cymbal a fifth up, short and softer), not the kit's long cymbal heard as a second open hat.
            if (pads.isNotEmpty()) {
                try {
                    tutoShapedRide(sounds, voices, pads.map { it.first }.toSet())?.let { pads += it }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    AppLog.add("Tuto : ride du kit non rendue (${e.message})")
                }
            }
            if (pads.isEmpty()) {
                done(false)
                return@launch
            }
            val byLane = pads.toMap()
            session.edit { p ->
                p.copy(
                    drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> byLane[i]?.let { l.copy(sample = it) } ?: l }),
                    padVoices = p.padVoices - byLane.keys,
                )
            }
            pushPads()
            if (NativeEngine.isAvailable) pushPadVoices(project.value)
            AppLog.add("Tuto : kit du style, ${pads.size} sons sur les pads")
            done(true)
        } finally {
            tutoKitLoading = false
        }
    }
}

/**
 * The Cymbal pad of the tutorial's kit when its course plays a ride and no pack sound came for it: the kit's
 * cymbal rendered and shaped as the assistant's songs have it ([com.pocketstudio.model.StarterWizard.kitShaped]), named as the tutorial
 * names its pads. Null: a pack ride was placed, the course has no ride line, or the pad is a studio voice.
 */
internal suspend fun RhythmViewModel.tutoShapedRide(
    sounds: Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>>,
    voices: Map<Int, PadVoice>,
    placed: Set<Int>,
): Pair<Int, PadSample>? {
    val lane = com.pocketstudio.model.StarterWizard.Role.Ride.lane
    if (lane in placed || lane in voices) return null
    val name = sounds.values.firstOrNull()?.second ?: return null
    val style = com.pocketstudio.model.StarterWizard.STYLES.firstOrNull { it.name == name } ?: return null
    val target = com.pocketstudio.model.tuto.TutoTarget.of(style.id) ?: return null
    if (target.style.lines.none { it.role == com.pocketstudio.model.StarterWizard.Role.Ride && it.voice == null }) return null
    val pcm = tutoRideRenderForTest?.invoke() ?: renderKitCymbal(lane) ?: return null
    val prepared = runCatching { withContext(Dispatchers.IO) { padSamples.add(pcm.withoutTail(), tutoPadName(name, lane)) } }
        .onFailure { AppLog.add("Tuto : ride du kit non préparée (${it.message})") }.getOrNull() ?: return null
    padSamples.register(prepared.second)
    val shaped = com.pocketstudio.model.StarterWizard.kitShaped(com.pocketstudio.model.StarterWizard.Role.Ride, prepared.first)
    return lane to shaped.copy(name = prepared.first.name)
}

/** Kit voice [voice] as the assistant renders it (kit v3, one hit at 120 BPM), null without the engine. */
internal suspend fun RhythmViewModel.renderKitCymbal(voice: Int): com.pocketstudio.app.audio.Pcm? {
    if (!NativeEngine.isAvailable) return null
    val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport(preview = true) } ?: return null
    val data = try {
        NativeEngine.captureInto(job) {
            NativeEngine.setKitVersion(com.pocketstudio.model.Project.KIT_V3)
            NativeEngine.setTempo(120.0)
            NativeEngine.setPatternSteps(16)
            NativeEngine.setDrumHit(voice, 0, 1f)
        }
        withContext(Dispatchers.Default) { job.renderToArray(OfflineExport.SAMPLE_RATE * 3L / 2, 0) }
    } finally {
        withContext(NonCancellable + Dispatchers.Main) { job.close() }
    }
    if (data.isEmpty()) return null
    return com.pocketstudio.app.audio.Pcm(com.pocketstudio.app.library.SoundLibraryViewModel.trimSilence(data), 2, OfflineExport.SAMPLE_RATE)
}
