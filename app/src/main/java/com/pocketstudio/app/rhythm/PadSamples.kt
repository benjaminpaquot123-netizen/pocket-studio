package com.pocketstudio.app.rhythm

import com.pocketstudio.model.i18n.tr

import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.takeWhole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.lang.ref.WeakReference
import java.util.UUID
import kotlin.math.abs

/** What the screen shows for a sample: its length and a min/max outline for the waveform. */
class SampleInfo(val seconds: Double, val peaks: FloatArray)

/**
 * The project's pad sounds: files in `<project>/samples/` (32-bit float WAV at their original
 * rate) and their native copies, resampled to 48 kHz, that the engine plays.
 * Load and save run on a background dispatcher; [native] and the map are read on the main thread.
 */
class PadSamples(private val dir: File, private val clock: () -> Long = { System.nanoTime() / 1_000_000 }) {
    private val loaded = HashMap<String, NativeSample>()
    private val _info = MutableStateFlow<Map<String, SampleInfo>>(emptyMap())
    val info: StateFlow<Map<String, SampleInfo>> = _info.asStateFlow()

    /**
     * C18-rythme-94: the new sounds in memory the project does not name yet (a kit's first ones while the others are
     * being made), by when they came: another sound placed meanwhile frees the unused ones ([prune]), not these.
     */
    private val waiting = HashMap<String, Waiting>()

    /**
     * Since when a sound waits, and the name its placement holds (S-72-2): a placement under way, or the undo history,
     * still holds the [PadSample] made; given up, nobody does. The maps' keys are copies, so they never hold it themselves.
     */
    private class Waiting(var since: Long, val held: WeakReference<String>)

    fun native(file: String): NativeSample? = loaded[file]

    /** Blocking (background): stores [pcm] as a new file and prepares it for the engine. */
    fun add(pcm: Pcm, name: String): Pair<PadSample, Prepared> {
        dir.mkdirs()
        val file = "${UUID.randomUUID().toString().take(12)}.wav"
        FloatWav.write(File(dir, file), pcm)
        return PadSample(file, name.takeWhole(PadSample.MAX_NAME)) to prepare(file, pcm, fresh = true)
    }

    /**
     * The sounds the project stopped using, kept [RETIRED_MS] before they go for good (as the
     * projects' trash): a take pushed out by the ninth, a sound a version still needed. Next to
     * `samples/` (never listed with them, never in a .zip).
     */
    private val retired = File(dir.parentFile ?: dir, RETIRED_DIR)

    /**
     * Blocking (background): reads the files the project uses; others are leftovers, put aside
     * (removed [RETIRED_MS] later, unless [keep] names them), but those in [keep]. A .tmp is a sound being written: spared,
     * unless it is over an hour old (the app killed while writing it), when it is only lost room.
     * A sound the project names again that was put aside comes back first.
     */
    fun loadAll(files: Set<String>, cleanUp: Boolean = true, keep: Set<String> = emptySet(), now: Long = System.currentTimeMillis()): List<Prepared> {
        files.forEach { name ->
            val there = File(dir, name)
            val aside = File(retired, name)
            if (!there.exists() && aside.isFile && PadSample(name, "").isSafe) {
                dir.mkdirs()
                if (aside.renameTo(there)) AppLog.add("Son $name : ramené des sons mis de côté")
            }
        }
        if (cleanUp) {
            dir.listFiles()?.filter {
                it.isFile && it.name !in files && it.name !in keep && (!it.name.endsWith(".tmp") || it.lastModified() < now - STALE_TMP_MS)
            }?.forEach { f ->
                if (f.name.endsWith(".tmp")) {
                    f.delete()
                } else {
                    retired.mkdirs()
                    val to = File(retired, f.name)
                    if (to.exists()) to.delete()
                    // Its time aside starts now (the file's own date is when it was recorded).
                    if (f.renameTo(to)) to.setLastModified(now)
                }
            }
            retired.listFiles()?.filter { it.isFile && it.name !in keep && it.lastModified() < now - RETIRED_MS }?.forEach { it.delete() }
        }
        return files.mapNotNull { file ->
            runCatching { prepare(file, FloatWav.read(File(dir, file))) }
                .onFailure { AppLog.add("Son illisible $file : ${it.message}") }
                .getOrNull()
        }
    }

    /**
     * Main thread: frees the sounds the project no longer uses (an older take, a replaced clip).
     * The engine keeps its own reference to what still plays; Annuler reloads with [missing].
     * A new sound not placed yet ([waiting]) stays while its placement holds it, for [WAITING_MS] at most after the last
     * sound made: given up (cancelled, the kit too big), it leaves at the first clean-up that finds nobody holding it.
     */
    fun prune(keep: Set<String>) {
        val now = clock()
        waiting.entries.removeAll { (file, w) -> file in keep || w.held.get() == null || now - w.since > WAITING_MS }
        loaded.keys.filter { it !in keep && it !in waiting }.forEach { loaded.remove(it)?.close() }
        _info.value = _info.value.filterKeys { it in keep || it in waiting }
    }

    /** Files of [files] not in memory (after [prune] and an undo). */
    fun missing(files: Set<String>): Set<String> = files.filterTo(HashSet()) { it !in loaded }

    /** Blocking (background): reads [files] again (never deletes anything). */
    fun reload(files: Set<String>): List<Prepared> = loadAll(files, cleanUp = false)

    /** Where [file] is stored (the engine's beat tracker reads it there). */
    fun fileOf(file: String): File = File(dir, file)

    /** Blocking (background): the sound of [file] as stored. */
    fun read(file: String): Pcm = FloatWav.read(File(dir, file))

    /** [fresh]: a sound just made ([add]), that no project names yet. */
    class Prepared(val file: String, val native: NativeSample, val info: SampleInfo, val fresh: Boolean = false)

    /** Blocking (background): [pcm], already stored as [file] (a microphone take), ready for the engine. */
    fun prepared(file: String, pcm: Pcm): Prepared = prepare(file, pcm)

    private fun prepare(file: String, pcm: Pcm, fresh: Boolean = false): Prepared {
        val native = NativeSample.create(pcm.data, pcm.channels, pcm.sampleRate) ?: error(tr("son inutilisable"))
        return Prepared(file, native, SampleInfo(pcm.seconds, peaks(pcm)), fresh)
    }

    /** Main thread: makes a prepared sample available to the pads. */
    fun register(p: Prepared) {
        val file = p.file.toCharArray().concatToString()  // a copy: see [Waiting]
        loaded.remove(file)?.close()  // removed first: a map keeps the key it already has
        loaded[file] = p.native
        // A long one is a whole clip or a take, never a kit's pad: too heavy to keep for nothing.
        if (p.fresh && p.info.seconds <= WAITING_MAX_SECONDS) {
            val now = clock()
            // A kit still coming: its first sounds, held by its placement, wait on with this one.
            waiting.values.forEach { if (it.held.get() != null) it.since = now }
            waiting[file] = Waiting(now, WeakReference(p.file))
        }
        _info.value = _info.value - file + (file to p.info)
    }

    // Tempo-fitted copies, by stretchKey. Only the ones in use are kept.
    private val stretched = HashMap<String, NativeSample>()

    private fun stretchKey(s: PadSample, bpm: Double) = "${s.file}|${s.start}|${s.end}|${s.fittedFrames(bpm)}|${s.pitch}"

    /** What [computeStretch] still has to make for the current pads (main thread). */
    fun missingStretches(samples: List<PadSample?>, bpm: Double): List<PadSample> =
        samples.filterNotNull().filter { it.fitBeats > 0 && loaded[it.file] != null && stretchKey(it, bpm) !in stretched }
            .distinctBy { stretchKey(it, bpm) }

    /** Main thread: the source a stretch job will read (looked up here, never from the worker). */
    fun sourceOf(s: PadSample): NativeSample? = loaded[s.file]

    fun keyOf(s: PadSample, bpm: Double) = stretchKey(s, bpm)

    /** Blocking (worker thread): the fitted copy of [s] made from [source], or null if too short. */
    fun computeStretch(source: NativeSample, s: PadSample, bpm: Double): NativeSample? =
        source.stretched(s.start, s.end, s.fittedFrames(bpm), s.pitch)

    /** Main thread. */
    fun registerStretch(key: String, sample: NativeSample?) {
        if (sample == null) return
        stretched.put(key, sample)?.close()
    }

    // Last fitted copy each pad got: it keeps playing while a new tempo's copy is computed.
    private val lastFitted = HashMap<Int, Pair<String, NativeSample>>()

    /** Main thread: gives every pad its sample (or its drum sound); fitted pads get their copy once ready. */
    fun pushPads(samples: List<PadSample?>, bpm: Double) {
        // An export or a demo described to its own engine: the open project's pads keep what they had (C18-rythme-462).
        val aside = NativeEngine.isCapturing
        // On the pads: placed. Removed later, such a sound is freed like any other.
        if (!aside) samples.forEach { s -> s?.files?.forEach { waiting.remove(it) } }
        if (!NativeEngine.isAvailable) return
        samples.forEachIndexed { pad, s ->
            val fresh = s?.takeIf { it.fitBeats > 0 }?.let { stretchKey(it, bpm) }?.let { k -> stretched[k]?.let { k to it } }
            if (!aside) {
                if (fresh != null) lastFitted[pad] = fresh
                if (s == null || s.fitBeats == 0) lastFitted.remove(pad)
            }
            val fitted = fresh?.second ?: s?.takeIf { it.fitBeats > 0 }?.let {
                // A demo's pad never gets the copy of another sound: the open project's, on the same pad.
                lastFitted[pad]?.takeIf { (key, _) -> !aside || key.startsWith("${s.file}|") }?.second
            }
            if (s != null) NativeEngine.setPadParams(pad, s.engineParams(stretched = fitted != null))
            NativeEngine.setPadSample(pad, fitted ?: s?.let { loaded[it.file] })
            // « Couches »: the base sound again as layer 0 (a pad with layers plays only them), then
            // each layer for its velocities. A fitted pad plays its fitted copy alone.
            if (s != null && fitted == null) padLayers(s).forEach { (layer, range, file) ->
                NativeEngine.setPadLayer(pad, layer, range.first, range.last, loaded[file])
            }
        }
        if (aside) return
        // The engine holds its own references: copies no pad uses any more can go.
        val inUse = lastFitted.values.map { it.first }.toSet() + held
        stretched.keys.filter { it !in inUse }.forEach { stretched.remove(it)?.close() }
    }

    /** The fitted copies an export plays, kept until it ends whatever the tempo becomes (C18-remix-146). */
    private var held = emptySet<String>()

    /** An export at [bpm] begins with [samples] on the pads; none: it is over. */
    fun hold(samples: List<PadSample?>, bpm: Double) {
        held = samples.mapNotNull { s -> s?.takeIf { it.fitBeats > 0 }?.let { stretchKey(it, bpm) } }.toSet()
    }

    /**
     * The engine's layers for [s] (layer index, velocities, file), the base sound first; empty
     * without layers, or when a sound is not in memory (the pad then plays its own sound alone).
     */
    fun padLayers(s: PadSample): List<Triple<Int, IntRange, String>> {
        val ranges = s.layerRanges()
        val files = s.files
        if (ranges.isEmpty() || files.any { it !in loaded }) return emptyList()
        return ranges.mapIndexed { i, r -> Triple(i, r, files[i]) }
    }

    fun close() {
        loaded.values.forEach { it.close() }
        loaded.clear()
        stretched.values.forEach { it.close() }
        stretched.clear()
        waiting.clear()
    }

    companion object {
        const val PEAK_BUCKETS = 2048
        /** A .tmp untouched this long is a write the app never finished (see [loadAll]). */
        const val STALE_TMP_MS = 3_600_000L
        /** The folder next to `samples/` the sounds no longer used wait in. */
        const val RETIRED_DIR = "samples-retired"
        /** How long a sound no longer used is kept: a week. */
        const val RETIRED_MS = 7L * 24 * 3_600_000L

        /** How long a new sound waits in memory to be placed: a kit downloaded sound by sound on a slow network. */
        const val WAITING_MS = 10L * 60_000L
        /** The longest new sound that waits: a pad's, not a whole clip (23 MB at most in stereo). */
        const val WAITING_MAX_SECONDS = 60.0

        /** Min and max of each bucket, interleaved; channels mixed. */
        fun peaks(pcm: Pcm, buckets: Int = PEAK_BUCKETS): FloatArray {
            val out = FloatArray(buckets * 2)
            val frames = pcm.frames
            if (frames == 0) return out
            for (b in 0 until buckets) {
                val from = (b.toLong() * frames / buckets).toInt()
                val to = maxOf(from + 1, ((b + 1).toLong() * frames / buckets).toInt()).coerceAtMost(frames)
                var lo = 0f
                var hi = 0f
                for (f in from until to) {
                    var v = 0f
                    for (c in 0 until pcm.channels) v += pcm.data[f * pcm.channels + c]
                    v /= pcm.channels
                    if (v < lo) lo = v
                    if (v > hi) hi = v
                }
                out[b * 2] = lo
                out[b * 2 + 1] = hi
            }
            return out
        }

        /** The endings of a sound's (or a video's) file, that leave its name; any other dot is part of it. */
        private val SOUND_ENDINGS = setOf(
            "wav", "wave", "mp3", "mp2", "flac", "m4a", "m4b", "m4r", "ac3", "au", "aac", "ogg", "oga", "opus", "aif", "aiff", "aifc", "caf", "wma", "amr", "awb",
            "mid", "midi", "mp4", "m4v", "3gp", "3gpp", "3g2", "webm", "weba", "mov", "mkv", "mka", "avi", "ts",
        )

        /** C18-rythme-93: a file's name without its ending; « v1.2 kick » has none and stays whole. */
        fun nameFrom(displayName: String?): String =
            displayName?.let { n -> if (n.substringAfterLast('.', "").trim().lowercase(java.util.Locale.ROOT) in SOUND_ENDINGS) n.substringBeforeLast('.') else n }?.takeIf { it.isNotBlank() }?.takeWhole(PadSample.MAX_NAME) ?: "Son importé"  // shown translated (DefaultNames)

        fun isSilent(pcm: Pcm) = pcm.data.all { abs(it) < 1e-4f }
    }
}
