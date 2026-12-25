package com.pocketstudio.app.human

import android.os.SystemClock
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.OfflineExport
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The phone's engine as far as the « testeur humain » can tell, for « Partager » (lot « tuto 4 »,
 * É0): Robolectric has no native engine, so the share said « le moteur audio n'est pas prêt »
 * where a phone exports. While the bench sets it as [com.pocketstudio.engine.NativeEngine.sink],
 * each render writes the length asked (the song, its tail) of a sound made from what the app described
 * to that private engine ([Voice]: its notes, levels and tempo; a WAV the app then compresses, checks,
 * measures and shares as it would a song), and the live engine's commands are let go. Never in the app.
 *
 * The Remix (2026-10-28): a separated song's stems are read from their WAVs when asked (a piece
 * for « → Pad », the waveforms), and where the song is while it plays along the project or alone
 * (« Écouter ») follows the bench's clock, as the engine's would.
 */
internal class BenchEngine(
    private val renderer: File? = System.getProperty("ps.bench.render")?.takeIf { it.isNotBlank() }?.let(::File),
) : CommandSink {
    private var next = 1L

    /**
     * Lot BANC-COMPO-2 (B5): with a renderer (-Pbench.render: ps_render), what the app tells each private engine is
     * recorded as the phone's engine would get it (its commands, its sounds) and its export is that song rendered by the
     * engine's own offline renderer, not the stand-in [Voice]. Null without one.
     */
    private val recorderDir: File? = renderer?.let {
        // Copies of every sound: gone when the JVM ends (the machine's disk is watched); kept until then, a later export reuses them.
        kotlin.io.path.createTempDirectory("bench-render").toFile().also { d -> Runtime.getRuntime().addShutdownHook(Thread { d.deleteRecursively() }) }
    }
    private val recorder: com.pocketstudio.app.bench.RecordingSink? =
        recorderDir?.let { com.pocketstudio.app.bench.RecordingSink(File(it, "samples"), renderer) }

    /** Each private engine's and each sound's number in [recorder]. */
    private val recorded = ConcurrentHashMap<Long, Long>()
    private val recordedSounds = ConcurrentHashMap<Long, Long>()

    /** Said once per engine: without a renderer, its exports are the stand-in tone (« export factice »), never silently. */
    @Volatile private var saidStandIn = false

    /** Renders asked for since this engine was made (tests). */
    @Volatile var renders = 0
        private set

    override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
        if (target != 0L) {
            recorded[target]?.let { recorder?.post(it, type, value, a, b) }
            // Audit ultra round 2 (n° 8): a private engine's loudness target (NativeEngine.setLoudnessTarget, 0: none),
            // honoured by its render as the native engine's two-pass master does (host test mp_club_and_streaming_exports_differ).
            if (type == CMD_MASTER && a == MASTER_TARGET) targets[target] = value
            // Audit ultra round 3 (lot A d): what the project is, heard in its render (two projects never read the same).
            described.getOrPut(target) { Described() }.add(type, value, a, b)
            return
        }
        // PLAN-RESTE 5.11 (control 12): what the live engine is told is heard too, for the live meters ([liveReading]).
        live.add(type, value, a, b)
        when (type) {
            CMD_SET_TRANSPORT -> {
                // What was due before this command is played first (a mark reached, the song's end).
                song.advance()
                // ■ ends the takes that record; one still waiting for its « 1 » stays armed (Engine.cpp's stopTransport:
                // « if (record_ && !recordOnStart_) finishRecording() »).
                if (value <= 0f) freezeTakes(started = true)
                val now = SystemClock.uptimeMillis()
                transportSince = if (value > 0f) now else -1L
                stepBase = 0.0
                // The count-in asked with ▶ (Engine.cpp: sequencer_.start(clamp(a, 0, 4))).
                countInBars = if (value > 0f) a.coerceIn(0, 4) else 0
                zeroAt = if (value > 0f) now + Math.round(countInBars * beatsPerBar * 4 * 15_000.0 / tempo) else -1L
                // A.16: the pads' clock snaps to the transport's beat on its step 0 (ClipLauncher::align).
                clips.transportZeroAt(zeroAt)
                // ▶ as Engine.cpp's SetTransport: the scene starts on step 0, the song at song step [b] (OUTSIDE_SONG, -1:
                // a scene alone); a swap armed before is dropped. ■: nothing waits any more.
                song.start(inSong = value > 0f && b >= 0, songStep = b.coerceAtLeast(0), playing = value > 0f)
            }
            // A tempo change while playing: the steps already played are kept (the clock does not jump back or ahead).
            CMD_SET_TEMPO -> if (value > 0f) {
                clips.advance()  // the pads' clock up to now at the old tempo
                val since = transportSince
                if (since >= 0) {
                    val now = SystemClock.uptimeMillis()
                    stepBase += (now - since) * tempo / 15_000.0
                    transportSince = now
                    // Still counting in: the « 1 » comes after the steps left, at the new tempo.
                    val left = countInBars * beatsPerBar * 4.0 - stepBase
                    if (left > 0) {
                        zeroAt = now + Math.round(left * 15_000.0 / value)
                        clips.transportZeroAt(zeroAt)
                    }
                }
                tempo = value.toDouble()
            }
            // Audit method v2 (engine always there): « Enregistrer la performance » marks the song on the next launch line and
            // waits for the engine to say it did (NativeEngine.songMarkStep); the bench's never said it, the take stayed « Prêt ».
            // A.8: the drum pattern's length and place, as Engine.cpp keeps them (see [SongClock.currentStep]).
            CMD_SET_PATTERN_STEPS -> song.patternSteps(a)
            CMD_STAGING -> song.staging = value > 0.5f
            CMD_SLOT_OFFSET -> song.slotOffset(a, b)
            // A.16 (G2): the Live grid's launch lines, as Engine.cpp arms and plays them (see [SongClock.armLaunch]).
            CMD_ARM_LAUNCH -> {
                heard("armLaunch $a ${b and 0x1FFFF} ${value.toInt()}")
                song.armLaunch(a, b, value)
            }
            CMD_CANCEL_LAUNCH -> {
                heard("cancelLaunch $a")
                song.cancelLaunch(a)
            }
            // A.7: played as Engine.cpp's MarkSong and onStep (see [SongClock.mark]).
            CMD_MARK_SONG -> song.mark(a, value)
            // Banc fiable 3.2 (T4-17) and its review: the scene swaps as Engine.cpp arms and plays them (see [SongClock]).
            CMD_ARM_SCENE_SWAP -> song.arm(a, b, value, stepsNow())
            CMD_BEATS_PER_BAR -> if (a > 0) {
                clips.advance()
                beatsPerBar = a
            }
            CMD_STEM_START -> stemStart = a.toLong()
            CMD_PLAY_PREVIEW -> previewSince = if (value > 0f) SystemClock.uptimeMillis() else -1L
            // Round 1 (lot banc, « Montre-moi » silent): the pads and notes the app plays through the engine, heard by the bench.
            CMD_TRIGGER_PAD -> hits.add(a)
            CMD_SYNTH_NOTE_ON -> notesOn.incrementAndGet()
            // A.16: the Live pads, as Engine.cpp hands them to ClipLauncher (idleClock: the sequencer not running).
            CMD_CLIP_PARAM -> clips.setParam(a, b, value)
            CMD_TOGGLE_CLIP -> {
                heard("toggleClip $a")
                if (a < 0) clips.stopAll() else clips.toggle(a, idleClock = transportSince < 0)
            }
            CMD_LAUNCH_CLIP_ROW -> {
                heard("launchClipRow $a $b")
                clips.launchRow(a, b, idleClock = transportSince < 0)
            }
        }
    }

    /** A.16: the Live pads of this engine (see [BenchClips]). */
    internal val clips = BenchClips({ SystemClock.uptimeMillis() }, { tempo }, { beatsPerBar })

    override fun clipStates(out: IntArray) = clips.states(out)

    /** A.16 (G2): the pads' and launch lines' commands this engine received, in order (at most the last [HEARD]). */
    private val padCommands = ArrayDeque<String>()

    private fun heard(what: String) = synchronized(padCommands) {
        padCommands.addLast(what)
        while (padCommands.size > HEARD) padCommands.removeFirst()
    }

    /** The pads' and launch lines' commands received since the last call (what the app sent the engine). */
    fun padCommandsHeard(): List<String> = synchronized(padCommands) { padCommands.toList().also { padCommands.clear() } }

    /** The pads triggered since the last [heardHits] (lanes, in order). */
    private val hits = java.util.concurrent.ConcurrentLinkedQueue<Int>()
    private val notesOn = java.util.concurrent.atomic.AtomicInteger()

    /** What the app played on the engine since the last call: the pads' lanes, and how many synth notes. */
    fun heardHits(): Pair<List<Int>, Int> {
        val lanes = generateSequence { hits.poll() }.toList()
        return lanes to notesOn.getAndSet(0)
    }

    // --- The microphone of the audio tracks (round 1, lot banc; NativeEngine.micStart & co. through the sink) ----

    /**
     * A take armed « on start » (the only kind the app arms): how long it may last, the count-in frames kept in front, what
     * it recorded once the transport stopped. It records from the transport's step 0, as Engine.cpp's onStep starts it
     * (recordOnStart_): after the count-in asked with ▶, on the engine's one clock (A.9).
     */
    private class Take(val seconds: Int, val preroll: Int) {
        @Volatile var frozen = -1L
    }

    private val takes = ConcurrentHashMap<Long, Take>()

    /** When the transport's step 0 comes or came (the « 1 » after the count-in; the bench's clock, ms), -1 stopped. */
    @Volatile private var zeroAt = -1L

    /** Takes recorded (tests). */
    @Volatile var micTakes = 0
        private set

    @Synchronized override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long =
        (next++).also { takes[it] = Take(seconds, prerollFrames) }

    /** Frames the take has recorded: from the transport's step 0 after ▶, as long as the transport runs. */
    private fun recorded(t: Take): Long {
        if (t.frozen >= 0) return t.frozen
        val zero = zeroAt
        if (transportSince < 0 || zero < 0) return 0L
        val ms = SystemClock.uptimeMillis() - zero
        return (ms * RATE / 1000).coerceIn(0L, t.seconds.toLong() * RATE)
    }

    override fun micStatus(handle: Long): FloatArray {
        val t = takes[handle] ?: return floatArrayOf(2f, 0f, 0f)
        val frames = recorded(t)
        val state = when {
            // The transport stopped after it started (or the take is full): over, as the engine's.
            t.frozen >= 0 || frames >= t.seconds.toLong() * RATE -> 2f
            // Before ▶, then the count-in: waiting for the « 1 ».
            transportSince < 0 || SystemClock.uptimeMillis() < zeroAt -> 0f
            else -> 1f
        }
        return floatArrayOf(state, frames.toFloat(), if (state == 1f) BenchMic.PEAK else 0.01f)
    }

    override fun micFinish(handle: Long): FloatArray? {
        val t = takes.remove(handle) ?: return null
        val frames = recorded(t).toInt()
        micTakes++
        return FloatArray(t.preroll + frames) { i -> if (i < t.preroll) 0f else BenchMic.voice((i - t.preroll).toLong()) }
    }

    /**
     * The transport stops: each take keeps what it recorded until then (at most [upTo] frames: the song's last bar line).
     * [started]: only the takes whose step 0 has come (■ during the count-in leaves a take armed for the next ▶).
     */
    private fun freezeTakes(upTo: Long = Long.MAX_VALUE, started: Boolean = false) {
        if (transportSince < 0 || started && SystemClock.uptimeMillis() < zeroAt) return
        takes.values.forEach { if (it.frozen < 0) it.frozen = minOf(recorded(it), upTo.coerceAtLeast(0L)) }
    }

    override fun scheduleFrom(target: Long, frame: Long) {
        recorded[target]?.let { recorder?.scheduleFrom(it, frame) }
    }

    override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
        if (target != 0L) {
            recorded[target]?.let { r ->
                val sound = if (sample == 0L) 0L else recordedSounds[sample]
                if (sound == null) System.err.println("banc : son $sample absent du rendu (export du moteur $target incomplet)")
                else recorder?.install(r, kind, index, sound)
            }
            if (sample != 0L) described.getOrPut(target) { Described() }.add(INSTALL + kind.ordinal, 1f, index, 0)
            return
        }
        when (kind) {
            CommandSink.Install.LiveClip -> clips.install(index and REFIT.inv(), sample, frames[sample] ?: 0L)
            CommandSink.Install.Stems -> playedStems = sample
            CommandSink.Install.PreviewStems -> previewStems = sample
            else -> Unit
        }
    }
    @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long =
        (next++).also {
            frames[it] = Math.round(data.size / channels.coerceAtLeast(1) * RATE.toDouble() / sampleRate.coerceAtLeast(1))
            recorder?.sampleCreate(data, channels, sampleRate)?.takeIf { r -> r != 0L }?.let { r -> recordedSounds[it] = r }
        }

    /** Each sample's length in frames at 48 kHz (Sample::create resamples to the engine's rate): a Live hit sounds that long. */
    private val frames = ConcurrentHashMap<Long, Long>()
    override fun sampleFrames(handle: Long): Long = OfflineExport.SAMPLE_RATE.toLong()
    override fun sampleRelease(handle: Long) = Unit
    @Synchronized override fun exportCreate(): Long = (next++).also { t -> recorder?.let { recorded[t] = it.exportCreate() } }
    override fun exportDestroy(target: Long) {
        recorded.remove(target)?.let { recorder?.exportDestroy(it) }
        targets.remove(target)
        described.remove(target)
    }

    /** Each private engine's loudness target (LUFS), as described to it. */
    private val targets = ConcurrentHashMap<Long, Float>()

    /** What the app told the live engine (its project, its channels' levels): the live meters' sound. */
    private val live = Described()
    private var reading: Pair<Any, FloatArray>? = null

    /**
     * PLAN-RESTE 5.11: the live meters' readings, measured on 3 s of the live project's sound with the app's own meter (no
     * constants): momentary, short-term and integrated loudness (LUFS), true peak (dBTP), and the level of its peak (0..1).
     * The same description, the same reading (cached): a replay reads the same screens.
     */
    @Synchronized fun liveReading(): FloatArray {
        val v = live.voice(RATE)
        val key = live.key()
        reading?.takeIf { it.first == key }?.let { return it.second }
        val frames = 3 * RATE
        val meter = com.pocketstudio.app.export.Loudness.Meter(RATE, 2)
        val piece = FloatArray(2 * CHUNK)
        var peak = 0f
        var at = 0L
        while (at < frames) {
            val n = minOf(CHUNK.toLong(), frames - at).toInt()
            fill(v, piece, at, n, frames.toLong(), frames.toLong(), 0L, 1f)
            for (k in 0 until 2 * n) peak = maxOf(peak, abs(piece[k]))
            meter.add(piece, n)
            at += n
        }
        val short = (meter.shortTermMax() ?: -70.0).toFloat()
        val integrated = (meter.integrated() ?: -70.0).toFloat()
        val out = floatArrayOf(short + 0.4f, short, integrated, (20 * kotlin.math.log10(peak.coerceAtLeast(1e-6f).toDouble())).toFloat(), peak)
        reading = key to out
        return out
    }

    /** What the app described to each private engine (its project), see [Described]. */
    private val described = ConcurrentHashMap<Long, Described>()

    /**
     * A project as its description reaches a private engine: how many notes and hits, its channels' levels, its
     * tempo, and a print of every command (two projects, or a loop of 1 bar and a song of 4, never sound the same).
     */
    private class Described {
        private var notes = 0
        /** Each channel's last level (a level sent again replaces the one before: the live channels move). */
        private val levels = HashMap<Int, Double>()
        private var print = 1469598103934665603L
        var bpm = 120.0
            private set

        @Synchronized fun add(type: Int, value: Float, a: Int, b: Int) {
            for (x in intArrayOf(type, a, b, value.toBits())) print = (print xor x.toLong()) * 1099511628211L
            when (type) {
                CMD_SET_DRUM_HIT, CMD_SYNTH_NOTE, CMD_SET_ACID_STEP -> if (value > 0f || type == CMD_SET_ACID_STEP && b != 0) notes++
                CMD_CHANNEL_VOLUME -> levels[a] = value.coerceIn(0f, 2f).toDouble()
                CMD_SET_TEMPO -> if (value in 20f..400f) bpm = value.toDouble()
            }
        }

        /** What makes its sound (for a cached reading). */
        @Synchronized fun key(): Any = Triple(minOf(notes, 400), levels.toMap(), print)

        /** The sound it gives: louder the more it plays (−24 to −9 dBFS), its pitch and colour from its print. */
        @Synchronized fun voice(rate: Int): Voice {
            val level = if (levels.isEmpty()) 0.8 else levels.values.sum() / levels.size
            val busy = 1.0 - kotlin.math.exp(-notes / 40.0)
            val amp = (0.063 + 0.29 * busy) * (level / 0.8).coerceIn(0.25, 1.25)
            val h = (print ushr 17).toInt() and 0x7FFFFFFF
            return Voice(rate, amp.coerceAtMost(0.35), 110.0 * 2.0.pow((h % 25) / 12.0), 0.1 + (h / 25 % 20) / 100.0, bpm)
        }
    }

    /**
     * A tone at [freq] Hz with its second harmonic ([colour]), pulsing on each beat at [bpm] (stereo, the right
     * a little quieter). Made from two tables (a cycle, a beat): minutes of it cost little.
     */
    internal class Voice(val rate: Int, val amp: Double, freq: Double, colour: Double, bpm: Double) {
        private val cycle = FloatArray((rate / freq).roundToInt().coerceAtLeast(8)) { i ->
            val t = 2 * PI * i / ((rate / freq).roundToInt().coerceAtLeast(8))
            (amp * (sin(t) + colour * sin(2 * t + 0.7)) / (1 + colour)).toFloat()
        }
        private val beat = FloatArray((rate * 60.0 / bpm).roundToInt().coerceAtLeast(1)) { i -> (0.78 + 0.22 * kotlin.math.exp(-i / (0.09 * rate))).toFloat() }

        /** The sound at frame [i] (left; the right is 0.9 of it). */
        fun at(i: Long): Float = cycle[(i % cycle.size).toInt()] * beat[(i % beat.size).toInt()]
    }

    /**
     * [count] frames from [from] of a render [total] frames long, its sound [sound] frames then dying away (the
     * tail), the last [fade] frames fading to silence; stereo interleaved into [out].
     */
    private fun fill(v: Voice, out: FloatArray, from: Long, count: Int, sound: Long, total: Long, fade: Long, gain: Float) {
        val tail = 0.05 * v.rate
        for (k in 0 until count) {
            val i = from + k
            var x = v.at(i) * gain
            if (i >= sound) x *= kotlin.math.exp(-(i - sound) / tail).toFloat()
            if (fade > 0 && i >= total - fade) x *= ((total - i).toFloat() / fade).coerceIn(0f, 1f)
            out[2 * k] = x
            out[2 * k + 1] = 0.9f * x
        }
    }

    /** What [target]'s render plays: its project's [Voice] at [rate] (a project described to no one: a quiet one). */
    private fun voiceOf(target: Long, rate: Int): Voice = (described[target] ?: Described()).voice(rate)

    /**
     * The gain that brings [target]'s render to its loudness target (1 without one), measured with the app's own meter
     * over the whole of it, its peak kept under −1 dBFS as the master's limiter would: a club and a streaming export
     * read their own targets (round 2), each project with its own peak.
     */
    private fun targetGain(target: Long, v: Voice, total: Long, sound: Long, fade: Long): Float {
        val lufs = targets[target]?.takeIf { it < 0f } ?: return 1f
        val meter = com.pocketstudio.app.export.Loudness.Meter(v.rate, 2)
        val piece = FloatArray(2 * CHUNK)
        var peak = 0f
        var at = 0L
        while (at < total) {
            val n = minOf(CHUNK.toLong(), total - at).toInt()
            fill(v, piece, at, n, sound, total, fade, 1f)
            for (k in 0 until 2 * n) peak = maxOf(peak, abs(piece[k]))
            meter.add(piece, n)
            at += n
        }
        val measured = meter.integrated() ?: return 1f
        val gain = 10.0.pow((lufs - measured) / 20.0)
        return minOf(gain, 10.0.pow(-1.0 / 20.0) / peak.coerceAtLeast(1e-6f)).toFloat()
    }

    /** Each render's progress (lot « tuto 5 »: the bar moves as on a phone) and its « Annuler ». */
    private val progress = java.util.concurrent.ConcurrentHashMap<Long, Float>()
    private val cancelled: MutableSet<Long> = java.util.concurrent.ConcurrentHashMap.newKeySet()

    override fun exportProgress(target: Long): Float = progress[target] ?: 0f
    override fun exportCancel(target: Long) { cancelled += target }

    override fun exportRender(
        target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
        sampleRate: Int, bits: Int,
    ): ExportResult {
        renders++
        // A phone renders a 3-minute song in a few seconds: the bench takes [RENDER_MS], its progress moving. Waited in slices
        // of 50 ms: a cancel (the app's, or the bench's at the end of a test: [cancelAllRenders]) ends it at once, not after a
        // step of a long render (PLAN-RESTE 4.5: a 60 s export of BenchTour1Test ran on into the tests after it).
        for (k in 1..STEPS) {
            val until = System.currentTimeMillis() + renderMs / STEPS
            while (true) {
                if (target in cancelled || cancelAll) return ExportResult.Cancelled
                val left = until - System.currentTimeMillis()
                if (left <= 0) break
                Thread.sleep(minOf(50L, left))
            }
            progress[target] = BEFORE_THE_FILE * k / STEPS
        }
        // B5: with a renderer, the song itself (its commands, its sounds) as the engine renders it; one asked for but not
        // there is refused (never the stand-in tone in its place).
        // T12-49: 100 % is said once the file is there, as the phone's engine does; until then the number goes on moving.
        if (renderer != null) return renderSong(target, path, frames, tailFrames, fadeOutFrames, autoTail, floatWav, sampleRate, bits)
            .also { if (it == ExportResult.Ok) progress[target] = 1f }
        if (!saidStandIn) {
            saidStandIn = true
            System.err.println("banc : export factice (son d'essai, pas le morceau) : -Pbench.render=<ps_render> pour rendre le morceau")
        }
        // The length asked (round 3, lot A d: always « 3 s » before): the song, then its tail (with autoTail, the engine
        // stops once the sound has died away: 0,5 s here), at the file's own rate.
        val tail = if (autoTail) minOf(tailFrames, RATE / 2L) else tailFrames
        val scale = sampleRate.toDouble() / RATE
        val total = Math.round(minOf(frames + tail, MAX_SECONDS * RATE) * scale).coerceAtLeast(1L)
        val sound = Math.round(frames * scale)
        val fade = Math.round(fadeOutFrames * scale)
        val v = voiceOf(target, sampleRate)
        val g = targetGain(target, v, total, sound, fade)
        writeWav(File(path), total, sampleRate) { out, from, n ->
            fill(v, out, from, n, sound, total, fade, g)
            progress[target] = BEFORE_THE_FILE + (0.99f - BEFORE_THE_FILE) * from / total
        }
        progress[target] = 1f
        return ExportResult.Ok
    }

    /** [target]'s song rendered by [renderer] (ps_render --as-app: the file the app writes), or [ExportResult.IoError]. */
    private fun renderSong(
        target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
        sampleRate: Int, bits: Int,
    ): ExportResult {
        val program = renderer ?: return ExportResult.IoError
        val sink = recorder ?: return ExportResult.IoError
        val dir = recorderDir ?: return ExportResult.IoError
        val id = recorded[target]
        if (id == null || !program.canExecute()) {
            System.err.println("banc : export refusé, pas de rendu du morceau (ps_render introuvable : $program)")
            return ExportResult.IoError
        }
        // Next to the recorded sounds: the command file names each one by its path relative to it.
        val cmd = File.createTempFile("export-", ".cmdtmp", dir)
        val said = File.createTempFile("export-", ".log", dir)
        var process: Process? = null
        return try {
            sink.exportRender(id, cmd.path, frames, tailFrames, fadeOutFrames, autoTail, floatWav, sampleRate, bits)
            val render = ProcessBuilder(program.absolutePath, "--as-app", cmd.absolutePath, File(path).absolutePath)
                .redirectErrorStream(true).redirectOutput(said).start().also { process = it }
            // ps_render does not say how far it is: the number creeps up, never to 100 %, and a cancel stops it at once.
            val from = System.nanoTime()
            while (!render.waitFor(50, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                if (target in cancelled || cancelAll) {
                    render.destroyForcibly().waitFor()
                    return ExportResult.Cancelled
                }
                val s = (System.nanoTime() - from) / 1e9f
                // The number moves by itself, so the app's own watch (a render stuck) cannot see this one: the bench stops it.
                if (s * 1000 > renderCapMs) {
                    render.destroyForcibly().waitFor()
                    System.err.println("banc : ps_render bloqué, arrêté après ${s.toInt()} s : ${said.readText().takeLast(400)}")
                    return ExportResult.IoError
                }
                progress[target] = BEFORE_THE_FILE + (0.99f - BEFORE_THE_FILE) * s / (s + 10f)
            }
            if (render.exitValue() == 0 && File(path).isFile) ExportResult.Ok
            else ExportResult.IoError.also { System.err.println("banc : ps_render a échoué : ${said.readText().takeLast(400)}") }
        } finally {
            process?.takeIf { it.isAlive }?.destroyForcibly()
            cmd.delete()
            said.delete()
        }
    }

    /** How long a render takes here (real time), [RENDER_MS] unless a test wants it longer. */
    @Volatile var renderMs = RENDER_MS

    /** A render longer than this is stuck: stopped, said, and the export fails (its number moves on, so the app cannot tell). */
    @Volatile internal var renderCapMs = RENDER_CAP_MS

    @Volatile private var cancelAll = false

    /** The end of a test: every render under way ends as cancelled (the app's export says « annulé »), none runs on. */
    fun cancelAllRenders() {
        cancelAll = true
        renderMs = RENDER_MS
    }

    override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
        // B5: the song as the engine renders it (an empty render when the renderer cannot: never the stand-in tone).
        if (renderer != null) {
            val id = recorded[target] ?: return FloatArray(0)
            return runCatching { recorder!!.exportRenderFloat(id, frames, tailFrames) }.getOrElse { FloatArray(0) }
        }
        val total = minOf(frames + tailFrames, MAX_SECONDS * RATE).coerceAtLeast(1L)
        val v = voiceOf(target, RATE)
        val g = targetGain(target, v, total, frames, 0L)
        return FloatArray(2 * total.toInt()).also { fill(v, it, 0L, total.toInt(), frames, total, 0L, g) }
    }

    /** A 32-bit float stereo WAV of [frames] frames, written a piece at a time ([piece] fills each one). */
    private fun writeWav(file: File, frames: Long, rate: Int, piece: (FloatArray, Long, Int) -> Unit) {
        val bytes = frames * 8
        val head = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray()); putInt((36 + bytes).toInt()); put("WAVE".toByteArray())
            put("fmt ".toByteArray()); putInt(16); putShort(3); putShort(2); putInt(rate); putInt(rate * 8); putShort(8); putShort(32)
            put("data".toByteArray()); putInt(bytes.toInt())
        }
        val samples = FloatArray(2 * CHUNK)
        val buf = ByteBuffer.allocate(8 * CHUNK).order(ByteOrder.LITTLE_ENDIAN)
        java.io.FileOutputStream(file).use { out ->
            out.write(head.array())
            var at = 0L
            while (at < frames) {
                val n = minOf(CHUNK.toLong(), frames - at).toInt()
                piece(samples, at, n)
                buf.clear()
                buf.asFloatBuffer().put(samples, 0, 2 * n)
                out.write(buf.array(), 0, 8 * n)
                at += n
            }
        }
    }

    // --- The Remix's stems ---------------------------------------------------------------------

    /** A song's four stems: their WAVs (read a piece at a time), or one sound in memory ([pcm]). */
    private class Stems(val files: List<WavFile>, val pcm: FloatArray?, val ratio: Double) {
        val frames: Long = if (pcm != null) pcm.size / 2L else Math.round(files.maxOf { it.frames.toDouble() * RATE / it.rate } * ratio)
    }

    private val stems = ConcurrentHashMap<Long, Stems>()
    @Volatile private var transportSince = -1L
    @Volatile private var stemStart = 0L
    @Volatile private var playedStems = 0L
    @Volatile private var previewSince = -1L
    @Volatile private var previewStems = 0L

    /** Bundles held now (tests: each one let go when the app is done with it). */
    val stemsHeld: Int get() = stems.size

    @Synchronized private fun keep(s: Stems): Long = (next++).also { stems[it] = s }

    override fun stemsLoad(paths: Array<String>): Long {
        val files = paths.map { File(it) }
        if (files.any { !it.isFile }) return 0L
        return runCatching { keep(Stems(files.map(::WavFile), null, 1.0)) }.getOrDefault(0L)
    }

    override fun stemsFromPcm(data: FloatArray): Long = keep(Stems(emptyList(), data.copyOf(), 1.0))
    override fun stemsFrames(handle: Long): Long = stems[handle]?.frames ?: 0L
    override fun stemsRelease(handle: Long): Boolean {
        stems.remove(handle)
        return true
    }

    override fun stemsStretched(handle: Long, ratio: Double): Long {
        val s = stems[handle] ?: return 0L
        return keep(Stems(s.files, s.pcm, s.ratio * ratio))
    }

    /** Stereo interleaved at 48 kHz, from frame [start] of the (stretched) song. */
    override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
        val s = stems[handle] ?: return FloatArray(0)
        val n = minOf(count, s.frames - start).coerceAtLeast(0L).toInt()
        if (n == 0) return FloatArray(0)
        s.pcm?.let { pcm -> return if (stem == 0) pcm.copyOfRange(2 * start.toInt(), 2 * (start.toInt() + n)) else FloatArray(2 * n) }
        val wav = s.files.getOrNull(stem) ?: return FloatArray(2 * n)
        val step = wav.rate.toDouble() / RATE / s.ratio  // source frames per output frame
        val first = floor(start * step).toLong()
        val src = wav.read(first, (n * step).toInt() + 3)
        return FloatArray(2 * n) { k ->
            val pos = (start + k / 2) * step - first
            val i = pos.toInt()
            val f = (pos - i).toFloat()
            val a = src.getOrElse(2 * i + k % 2) { 0f }
            val b = src.getOrElse(2 * (i + 1) + k % 2) { a }
            a + (b - a) * f
        }
    }

    /** The peak (0..1) of each of [buckets] slices of one stem. */
    override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray {
        val s = stems[handle] ?: return FloatArray(buckets)
        val out = FloatArray(buckets)
        if (s.pcm != null) {
            if (stem == 0) for (k in s.pcm.indices) {
                val b = (k / 2L * buckets / (s.pcm.size / 2)).toInt().coerceAtMost(buckets - 1)
                out[b] = maxOf(out[b], abs(s.pcm[k]))
            }
            return out
        }
        val wav = s.files.getOrNull(stem) ?: return out
        var at = 0L
        while (at < wav.frames) {
            val piece = wav.read(at, 1 shl 15)
            for (k in piece.indices) {
                val b = ((at + k / 2) * buckets / wav.frames).toInt().coerceAtMost(buckets - 1)
                out[b] = maxOf(out[b], abs(piece[k]).coerceAtMost(1f))
            }
            at += 1 shl 15
        }
        return out
    }

    /** The song playing along the project: from its start frame, as long as the transport runs. */
    override fun stemPosition(): Long {
        val since = transportSince
        val s = stems[playedStems] ?: return -1L
        if (since < 0) return -1L
        val pos = stemStart + (SystemClock.uptimeMillis() - since) * RATE / 1000
        return if (pos in 0 until s.frames) pos else -1L  // before the song comes in (R2): not heard yet
    }

    /** The project's tempo and bar (the bench keeps them as the project's: the app sets them before the engine came). */
    @Volatile var tempo = 120.0
    @Volatile var beatsPerBar = 4
    @Volatile private var countInBars = 0

    /**
     * Audit ultra round 3 (zone 4, n° 23): where the engine plays, in sixteenths with the fraction, negative during the
     * count-in (as NativeEngine.playPosition). Stuck at -1 before, the count-in showed « 1… » for good and a keyboard's
     * notes were never recorded (the app records at this position).
     * Audit « banc crédible » A.15 (F5): counted from the start of the scene playing, as Engine.cpp's playPosition_
     * (lastLocal_ = step - sceneStart_); it was counted from ▶, 32 steps too far once a part had taken over at step 32.
     */
    override fun playPosition(): Double {
        song.advance()
        val at = transportNow()
        return if (transportSince < 0) -1.0 else if (at < 0) at else at - song.sceneStart
    }

    /** The transport's sixteenths since ▶ with the fraction, negative during the count-in; -1 stopped. The one clock. */
    private fun transportNow(): Double {
        val since = transportSince
        if (since < 0) return -1.0
        val steps = stepBase + (SystemClock.uptimeMillis() - since) * tempo / 15_000.0
        return steps - countInBars * beatsPerBar * 4.0
    }

    /** The steps played before the last tempo change (since ▶). */
    @Volatile private var stepBase = 0.0

    /**
     * The transport's sixteenths since ▶, -1 stopped or counting in (Engine.cpp's transportStep_: stored on each step from 0,
     * -1 at ■): where a Pad Live take and the launch lines count from. Audit « banc crédible » A.9 (F4): the engine's own
     * clock; it was a number the bench's play head wrote here, counted another way (no count-in, the whole time since ▶ at
     * the tempo of the moment).
     */
    /** Audit « banc crédible » A.8 (F2): the drum pattern's step playing (see [SongClock.currentStep]). Was never said: -1. */
    override fun currentStep(): Int = song.currentStep()

    override fun transportStep(): Int {
        song.advance()
        return stepsNow()
    }

    /**
     * Banc fiable 3.2, rewritten after its review: the scene swaps of Engine.cpp (onStep, swapScene), played lazily on the
     * bench's clock. One swap waits at a time (a new arm replaces it, a negative [a] cancels it); it happens on the first bar
     * line after it was armed where the scene's own step reaches [a] (0: the next bar line); b 1 restarts the song at song
     * step [value], b 3 leaves the song, b 2 ends it (the transport stops on that bar line). Each one is counted
     * ([sceneSwaps]): the app follows the song's parts by that count.
     */
    private inner class SongClock {
        var inSong = false
        var songStart = 0
        var sceneStart = 0
        var swaps = 0
        private var swapAt = -1
        private var kind = 0
        private var restartAt = 0
        private var armedAt = -1
        // The song mark (Engine.cpp's markQuantum_, markSongStep_, songMarkStep_): waiting while its quantum is > 0.
        private var markQuantum = 0
        private var markFrom = 0
        private var markSongStep = 0
        var markStep = -1
            private set
        // The drum pattern (A.8): its length now and the waiting scene's (Engine.cpp's patternSteps_ and staged_.drumSteps),
        // the transport step its slot counts from, and the offsets a part started later in asks for (SetSlotOffset).
        @Volatile var staging = false
        private var steps = 16
        private var stagedSteps = 16

        // The Live grid's slots (Engine.cpp's slots_, A.16): the tag each plays (a scene, -1 stopped, ROW_TAG the row's) and
        // the step it started on, its launch waiting (tag, quantum, the line just passed when armed within its grace, the
        // last transport step played when armed: it fires from the next one), and the offsets a part started later in asks
        // for (SetSlotOffset: at the next ▶, or at the slot's next launch or swap while the app stages). The drums' slot (0)
        // is where the grid's head counts from (currentStep).
        private val tag = IntArray(SLOTS) { ROW_TAG }
        private val start = IntArray(SLOTS)
        private val pending = IntArray(SLOTS) { NO_LAUNCH }
        private val quantum = IntArray(SLOTS) { 1 }
        private val late = IntArray(SLOTS) { -1 }
        private val armedAfter = IntArray(SLOTS) { -1 }
        private val stagedOffset = IntArray(SLOTS)
        private val transportOffset = IntArray(SLOTS)
        /** The launches made, (slot, tag, step) each, until the app drains them (Engine.cpp's launchEvents_, 256 at most). */
        private val events = ArrayDeque<Int>()

        /** CMD_SET_PATTERN_STEPS: the pattern playing, or the waiting scene's while the app stages it. */
        @Synchronized fun patternSteps(n: Int) {
            advance()
            if (staging) stagedSteps = n.coerceIn(8, 256) else steps = n.coerceIn(8, 256)
        }

        /** CMD_SLOT_OFFSET: where in its part slot [slot] starts at ▶, or at the launch or swap being staged. */
        @Synchronized fun slotOffset(slot: Int, n: Int) {
            if (slot !in 0 until SLOTS) return
            if (staging) stagedOffset[slot] = n.coerceIn(0, 1 shl 20) else transportOffset[slot] = n.coerceIn(0, 1 shl 20)
        }

        /**
         * The step of the drum pattern playing, -1 stopped or counting in: Engine.cpp's currentStep_, the drums' own step
         * (their slot's start, the pattern's length), which is what the grid's head shows and where a gesture is recorded.
         */
        @Synchronized fun currentStep(): Int {
            advance()
            val now = stepsNow()
            return if (now < 0) -1 else Math.floorMod(now - start[0], steps)
        }

        /**
         * CMD_ARM_LAUNCH (Engine.cpp): the slots of [mask] take scene [value] (or stop: < 0) on the first transport step from
         * the next one that their quantum ([b] low bits) divides; armed less than the grace ([b] >> 17, 64ths of a step)
         * after a line, from the next step, counted from that line. A whole row cancels the scene swap armed before.
         */
        @Synchronized fun armLaunch(mask: Int, b: Int, value: Float) {
            advance()
            val m = mask and ALL_SLOTS
            if (m == 0) return
            val t = if (value.isFinite() && value >= 0f) minOf(32767, Math.round(value)) else -1
            val q = (b and 0x1FFFF).coerceIn(1, 1 shl 16)
            val grace = ((b shr 17) and 0x3FFF) / 64.0
            val last = stepsNow()
            var lateLine = -1
            if (grace > 0.0 && last >= 0) {
                val line = last - last % q
                val since = transportNow() - line
                if (since >= 0.0 && since < grace) lateLine = line
            }
            for (k in 0 until SLOTS) {
                if (m and (1 shl k) == 0) continue
                pending[k] = t
                quantum[k] = q
                late[k] = lateLine
                armedAfter[k] = last
            }
            staging = false
            if (m == ALL_SLOTS) swapAt = -1
        }

        /** CMD_CANCEL_LAUNCH: what [mask]'s slots waited for is dropped. */
        @Synchronized fun cancelLaunch(mask: Int) {
            advance()
            cancelLaunches(mask and ALL_SLOTS)
        }

        private fun cancelLaunches(mask: Int) {
            for (k in 0 until SLOTS) if (mask and (1 shl k) != 0) pending[k] = NO_LAUNCH
        }

        /** The step slot [k]'s launch fires on (Int.MAX_VALUE: none waits): the first from the next one that is a line. */
        private fun launchDue(k: Int): Int {
            if (pending[k] == NO_LAUNCH) return Int.MAX_VALUE
            val from = armedAfter[k] + 1
            return if (late[k] >= 0) from else (from + quantum[k] - 1) / quantum[k] * quantum[k]
        }

        /** Engine.cpp's launchSlots on step [step]: the slots due there launch (a whole row on one scene: a scene swap). */
        private fun launchSlots(step: Int) {
            val fired = (0 until SLOTS).filter { launchDue(it) == step }
            if (fired.isEmpty()) return
            val rowTag = pending[0]
            val row = fired.size == SLOTS && rowTag >= 0 && pending.all { it == rowTag }
            var rowAt = step
            for (k in fired) {
                val t = pending[k]
                val at = if (step % quantum[k] == 0 || late[k] < 0) step else late[k]
                if (k == 0) rowAt = at
                // swapSlot: the drums' pattern waiting takes over (an empty one keeps its length); the slot counts from here.
                if (k == 0 && t >= 0) steps = stagedSteps
                start[k] = at - stagedOffset[k]
                stagedOffset[k] = 0
                tag[k] = if (t < 0) -1 else t
                pending[k] = NO_LAUNCH
                late[k] = -1
                if (events.size < 3 * MAX_EVENTS) events.addAll(listOf(k, tag[k], at))
            }
            if (row) {
                sceneStart = rowAt
                swaps++
            }
        }

        /** Engine.cpp's slotStates: per slot, the tag playing, the tag waiting, the start step. */
        @Synchronized fun slotStates(out: IntArray) {
            advance()
            for (k in 0 until minOf(SLOTS, out.size / 3)) {
                out[k * 3] = tag[k]
                out[k * 3 + 1] = pending[k]
                out[k * 3 + 2] = start[k]
            }
        }

        /** The launches made since the last call into [out] (slot, tag, step each); how many. */
        @Synchronized fun drainLaunches(out: IntArray): Int {
            advance()
            var n = 0
            while (n < out.size / 3 && events.isNotEmpty()) {
                repeat(3) { out[n * 3 + it] = events.removeFirst() }
                n++
            }
            return n
        }

        /** ■ (stopTransport): nothing waits, every slot back on the row from step 0, the offsets forgotten. */
        private fun slotsStopped() {
            for (k in 0 until SLOTS) {
                pending[k] = NO_LAUNCH
                tag[k] = ROW_TAG
                start[k] = 0
                stagedOffset[k] = 0
                transportOffset[k] = 0
            }
        }

        /** ▶ ([playing]) or ■, as Engine.cpp's SetTransport and stopTransport. */
        @Synchronized fun start(inSong: Boolean, songStep: Int, playing: Boolean) {
            this.inSong = inSong
            songStart = -songStep
            sceneStart = 0
            swapAt = -1
            if (playing) {
                // Every slot counts from the first step (a part carrying on: from where it was); a launch armed while stopped
                // fires on it (and takes its staged offset then).
                for (k in 0 until SLOTS) {
                    tag[k] = ROW_TAG
                    start[k] = if (pending[k] != NO_LAUNCH) 0 else -transportOffset[k]
                    transportOffset[k] = 0
                    armedAfter[k] = -1
                }
            } else {
                // ■ forgets the offsets and what the grid armed, and ends a staging burst whose « off » was lost.
                slotsStopped()
                staging = false
            }
            if (playing) {
                // ▶ forgets the last mark; one asked before it is kept and comes true from step 0.
                markStep = -1
                markFrom = 0
            } else {
                // ■ drops a mark still waiting; the last one made stays readable until the next ▶.
                markQuantum = 0
            }
        }

        /**
         * CMD_MARK_SONG: the song is put at song step [songStep] on the first step, from the next one, that [quantum]
         * divides (0: nothing waits any more).
         */
        @Synchronized fun mark(quantum: Int, songStep: Float) {
            advance()
            markQuantum = quantum.coerceIn(0, 1 shl 16)
            markSongStep = if (songStep.isFinite()) Math.round(songStep.coerceAtLeast(0f)) else 0
            markFrom = stepsNow().let { if (it < 0) 0 else it + 1 }
        }

        @Synchronized fun arm(a: Int, b: Int, value: Float, now: Int) {
            advance()
            val swapWaits = swapAt >= 0
            swapAt = if (a < 0) -1 else a
            kind = b
            restartAt = if (value.isFinite()) value.toInt() else 0
            armedAt = now
            staging = false  // arming ends a staging burst even if its « off » was dropped (Engine.cpp)
            // The whole scene armed (or cancelled) drops what the grid armed, except « leave the song » with no swap waiting
            // while the grid waits (Engine.cpp's keepLaunches: the grid's launches stay armed).
            val keep = a < 0 && b == 3 && !swapWaits && pending.any { it != NO_LAUNCH }
            if (!keep) cancelLaunches(ALL_SLOTS)
            // « Leave the song » (the swap cancelled, kind 3): out of the song at once, the scene goes on (leaveSongNow).
            if (a < 0 && b == 3) inSong = false
        }

        /**
         * What waits (the song mark, the scene swap, the grid's launches) and whose step has come, played at that step and
         * in Engine.cpp's order on a same step: the song's end first, then the mark, then the swap, then the launches.
         */
        @Synchronized fun advance() {
            val now = stepsNow()
            if (now < 0) return
            while (true) {
                val q = markQuantum
                val line = if (q > 0) (markFrom + q - 1) / q * q else Int.MAX_VALUE
                val bar = (beatsPerBar * 4).coerceAtLeast(1)
                val due = if (swapAt < 0) Int.MAX_VALUE else sceneStart + (maxOf(1, armedAt + 1 - sceneStart, swapAt) + bar - 1) / bar * bar
                val launch = (0 until SLOTS).minOf { launchDue(it) }
                if (minOf(line, due, launch) > now) return
                if (launch < minOf(line, due)) {
                    launchSlots(launch)
                    continue
                }
                if (due <= line && kind == 2) {
                    // The song's end (T5-Ab-27, A.7): the transport stops on that bar line as ■ stops it (stopTransport). A
                    // take ends there with what it recorded up to it (the app then keeps it: RhythmViewModel.songEnded), and
                    // a mark still waiting is dropped.
                    swapAt = -1
                    swaps++
                    freezeTakes(Math.round(due * 15.0 * RATE / tempo))
                    transportSince = -1L
                    zeroAt = -1L
                    inSong = false
                    markQuantum = 0
                    slotsStopped()
                    staging = false
                    return
                }
                if (line <= due) {
                    markQuantum = 0
                    markStep = line
                    songStart = line - markSongStep
                    inSong = true
                    continue
                }
                swapAt = -1
                swaps++
                when (kind) {
                    1 -> { songStart = due - restartAt; inSong = true }
                    3 -> inSong = false
                }
                sceneStart = due
                // swapScene: the waiting scene's pattern takes over, every slot counts from this bar line (its staged offset).
                steps = stagedSteps
                for (k in 0 until SLOTS) {
                    start[k] = due - stagedOffset[k]
                    stagedOffset[k] = 0
                    tag[k] = ROW_TAG
                }
            }
        }
    }

    private val song = SongClock()

    /** Whole sixteenths since ▶ from the bench's clock (count-in excluded), -1 stopped or counting in. */
    private fun stepsNow(): Int = transportNow().let { if (it < 0) -1 else it.toInt() }

    /**
     * Banc fiable 3.2: the position of the part that loops; -1 stopped or counting in. Was always -1: counter frozen.
     * A.15 (F5): the steps since the scene playing started (Engine.cpp's absoluteStep_ = step - sceneStart_), not since ▶.
     */
    override fun absoluteStep(): Int {
        song.advance()
        val now = stepsNow()
        return if (now < 0) -1 else now - song.sceneStart
    }

    /** Banc fiable 3.2: steps since the song (re)started, as the top bar's « mesure N/… » reads them; -1 outside the song. */
    override fun songStep(): Int {
        song.advance()
        val now = stepsNow()
        return if (now < 0 || !song.inSong) -1 else now - song.songStart
    }

    /** A.16: the Live grid's slots as Engine.cpp publishes them (tag playing, tag waiting, start step each). */
    override fun slotStates(out: IntArray) = song.slotStates(out)

    /** A.16: the launches the grid made since the app last looked (Engine.cpp's launch events). */
    override fun drainLaunchEvents(out: IntArray): Int = song.drainLaunches(out)

    /** The scene swaps played (Engine.cpp's sceneSwaps_): the app moves to the next part on each. */
    override fun sceneSwaps(): Int {
        song.advance()
        return song.swaps
    }

    /**
     * Where the song was marked (a transport step), once the transport has reached that launch line; -1 before, with none,
     * or since the ▶ after it (Engine.cpp's songMarkStep_).
     */
    override fun songMarkStep(): Int {
        song.advance()
        return song.markStep
    }

    /** The transport's position with its fraction (Engine.cpp's transportPosition_), -1 stopped or counting in. */
    override fun transportPosition(): Double {
        song.advance()
        return transportNow().let { if (it < 0) -1.0 else it }
    }

    /** « Écouter » on the Remix page: from the top, until its end. */
    override fun previewPosition(): Long {
        val since = previewSince
        val s = stems[previewStems] ?: return -1L
        if (since < 0) return -1L
        val pos = (SystemClock.uptimeMillis() - since) * RATE / 1000
        if (pos >= s.frames) {
            previewSince = -1L
            return -1L
        }
        return pos
    }

    /** A float or 16-bit stereo WAV, read a piece at a time (stems are a few dozen MB). */
    private class WavFile(val file: File) {
        val rate: Int
        val channels: Int
        val bits: Int
        val dataAt: Long
        val frames: Long

        init {
            RandomAccessFile(file, "r").use { f ->
                var pos = 12L
                var r = 0
                var c = 0
                var b = 0
                var data = -1L
                var size = 0L
                val head = ByteArray(8)
                while (pos + 8 <= f.length()) {
                    f.seek(pos)
                    f.readFully(head)
                    val id = String(head, 0, 4)
                    val n = ByteBuffer.wrap(head, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
                    if (id == "fmt ") {
                        val fmt = ByteArray(16).also { f.readFully(it) }
                        val bb = ByteBuffer.wrap(fmt).order(ByteOrder.LITTLE_ENDIAN)
                        c = bb.getShort(2).toInt()
                        r = bb.getInt(4)
                        b = bb.getShort(14).toInt()
                    } else if (id == "data") {
                        data = pos + 8
                        size = n
                        break
                    }
                    pos += 8 + n + (n and 1)
                }
                require(data > 0 && r > 0 && c in 1..2 && (b == 32 || b == 16)) { "not a WAV: $file" }
                rate = r
                channels = c
                bits = b
                dataAt = data
                frames = size / (c * b / 8)
            }
        }

        /** [count] frames from [from], stereo interleaved (zeros past the end). */
        fun read(from: Long, count: Int): FloatArray {
            val out = FloatArray(2 * count)
            val have = (frames - from).coerceIn(0L, count.toLong()).toInt()
            if (have == 0 || from < 0) return out
            val width = bits / 8
            val bytes = ByteArray(have * channels * width)
            RandomAccessFile(file, "r").use { f ->
                f.seek(dataAt + from * channels * width)
                f.readFully(bytes)
            }
            val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until have) for (ch in 0..1) {
                val k = i * channels + if (channels == 2) ch else 0
                out[2 * i + ch] = if (width == 4) bb.getFloat(4 * k) else bb.getShort(2 * k) / 32768f
            }
            return out
        }
    }

    companion object {
        /** The longest render the bench makes (10 minutes): never reached by a song a tester makes. */
        const val MAX_SECONDS = 600L
        private const val CHUNK = 8192
        /** [install]'s kinds, counted in a project's print after the commands. */
        private const val INSTALL = 1000
        const val RENDER_MS = 1_200L
        private const val RENDER_CAP_MS = 300_000L
        private const val STEPS = 24
        /** T12-49: how far the number goes on the paced steps, before the file itself is made. */
        private const val BEFORE_THE_FILE = 0.9f
        private const val RATE = OfflineExport.SAMPLE_RATE
        // NativeEngine's own command numbers (its private CMD_… constants).
        private const val CMD_SET_TRANSPORT = 5
        private const val CMD_SET_PATTERN_STEPS = 9
        private const val CMD_STAGING = 39
        private const val CMD_SLOT_OFFSET = 73
        private const val CMD_ARM_LAUNCH = 71
        private const val CMD_CANCEL_LAUNCH = 72
        /** The Live grid's slots (NativeEngine.SLOTS, Engine.h's kSlots; the drums' is 0) and its tags. */
        private const val SLOTS = com.pocketstudio.engine.NativeEngine.SLOTS
        private const val ALL_SLOTS = com.pocketstudio.engine.NativeEngine.ALL_SLOTS
        private const val ROW_TAG = com.pocketstudio.engine.NativeEngine.ROW_TAG
        private const val NO_LAUNCH = com.pocketstudio.engine.NativeEngine.NO_LAUNCH
        private const val MAX_EVENTS = 256
        private const val CMD_BEATS_PER_BAR = 57
        private const val CMD_STEM_START = 32
        private const val CMD_PLAY_PREVIEW = 47
        private const val CMD_MARK_SONG = 75
        private const val CMD_ARM_SCENE_SWAP = 40
        private const val CMD_TRIGGER_PAD = 11
        private const val CMD_SYNTH_NOTE_ON = 16
        private const val CMD_SET_TEMPO = 6
        private const val CMD_SET_DRUM_HIT = 10
        private const val CMD_SET_ACID_STEP = 12
        private const val CMD_CHANNEL_VOLUME = 20
        private const val CMD_SYNTH_NOTE = 26
        private const val CMD_CLIP_PARAM = 45
        private const val CMD_TOGGLE_CLIP = 46
        private const val CMD_LAUNCH_CLIP_ROW = 150
        /** NativeEngine.REFIT: a LiveClip installed again at a new tempo (the same pad). */
        private const val REFIT = 0x100
        private const val HEARD = 256

        private const val CMD_MASTER = 67
        private const val MASTER_TARGET = 4
    }
}
