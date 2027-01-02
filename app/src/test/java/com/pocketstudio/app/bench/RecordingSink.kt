package com.pocketstudio.app.bench

import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/**
 * Records the engine calls of each export as a `.pscmd` file (format: engine/bench/ps_render.cpp,
 * docs/plan/son.md § 2.2), which `ps_render` replays on Linux through the engine core.
 *
 * Sounds go to [samplesDir] as raw float32, named by their content (the same kit voice is stored
 * once). The offline renders the app asks for while it builds a song (a kit voice rendered as a
 * pad sound) are run by [renderer] (the `ps_render` program): the app then gets the real sound.
 * Commands to the live engine (target 0) are only counted.
 *
 * A separated song (L-R2-SUITE) is kept as its four WAVs, copied beside the sounds, and written as
 * `SONGSTEMS`, its copies at another tempo as `SONGSTRETCH` (ps_live.cpp): the tools load and stretch
 * it as the phone does. What the app reads of it meanwhile (peaks, a cut) comes from those WAVs; a
 * stretched copy is only read at its own length, its sound being the engine's to make.
 */
class RecordingSink(private val samplesDir: File, private val renderer: File?) : CommandSink {
    private class Sound(val channels: Int, val rate: Int, val frames: Long, val file: String)

    private val sounds = HashMap<Long, Sound>()

    /** A song's four WAVs (drums, bass, other, vocals); [of], [ratio]: the copy of another song, this much longer ([length]: than the WAVs). */
    private class Song(val wavs: List<Wav>, val of: Long = 0L, val length: Double = 1.0, val ratio: Double = 1.0) {
        // As long as the shortest track (StemBundle::load).
        val frames: Long = Math.round(Math.round(wavs.minOf { it.frames * 48_000.0 / it.rate }) * length)
    }

    private val songs = HashMap<Long, Song>()
    // Per engine: the number each song has in its file, apart from the sounds' own.
    private val declaredSongs = HashMap<Long, MutableMap<Long, Int>>()
    private val exports = HashMap<Long, StringBuilder>()
    // Per export: the number each sound has in its file (1, 2…: by first use, so that the file does
    // not depend on the order sounds were loaded in).
    private val declared = HashMap<Long, MutableMap<Long, Int>>()
    private val renders = HashMap<String, FloatArray>()  // offline renders already run, by their commands
    // Their end-of-render report (ps_render --report), by their commands, and the last one per export.
    private val renderReports = HashMap<String, FloatArray>()
    private val reports = HashMap<Long, FloatArray>()
    private var next = 1L

    /** Commands sent to the live engine (not recorded). */
    var liveCommands = 0
        private set

    /**
     * While set, the live engine's commands (target 0) are also written there in the same format
     * (with `WAIT` lines the test adds): what the app sends the phone's engine, replayed by `ps_live`.
     */
    var live: StringBuilder? = null

    /** The scene swaps the live engine reports ([NativeEngine.sceneSwaps]): the test moves it on. */
    @Volatile var swaps = 0

    override fun sceneSwaps(): Int = swaps

    /** A line in the live recording (a `WAIT` the replay honours, a comment). */
    @Synchronized
    fun mark(line: String) {
        live?.append(line)?.append('\n')
    }

    /** Lines written after the header of the next [exportRender] (META, SONG, SECTION), then cleared. */
    var nextHeader: List<String> = emptyList()

    @Synchronized
    override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
        val out = exports[target] ?: run {
            liveCommands++
            live?.append("C ")?.append(type)?.append(' ')?.append(value.toString())?.append(' ')?.append(a)?.append(' ')?.append(b)?.append('\n')
            return
        }
        out.append("C ").append(type).append(' ').append(value.toString()).append(' ').append(a).append(' ').append(b).append('\n')
    }

    @Synchronized
    override fun scheduleFrom(target: Long, frame: Long) {
        exports[target]?.append("AT ")?.append(frame)?.append('\n')
    }

    @Synchronized
    override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
        val out = exports[target] ?: run {
            liveCommands++
            live ?: return
        }
        // Live only (the JNI never sends them to an export engine).
        if (kind == CommandSink.Install.LiveClip || kind == CommandSink.Install.PreviewStems) return
        if (kind == CommandSink.Install.Stems) {
            val number = if (sample == 0L) 0 else songNumber(target, sample, out)
            out.append("STEMS $number\n")
            return
        }
        var local = 0
        if (sample != 0L) {
            val numbers = declared.getOrPut(target) { HashMap() }
            local = numbers[sample] ?: (numbers.size + 1).also { n ->
                numbers[sample] = n
                val s = checkNotNull(sounds[sample]) { "unknown sample $sample" }
                out.append("SAMPLE $n ${s.channels} ${s.rate} ${samplesDir.name}/${s.file}\n")
            }
        }
        val line = when (kind) {
            CommandSink.Install.PadSample -> "PAD $index $local"
            CommandSink.Install.TrackSample -> "TRACKSAMPLE $index $local"
            CommandSink.Install.AudioClip -> "AUDIOCLIP $index $local"
            CommandSink.Install.Instrument -> "INSTRUMENT $index 0"
            CommandSink.Install.RemixCell -> "REMIXCELL $index $local"
            CommandSink.Install.Stems, CommandSink.Install.LiveClip, CommandSink.Install.PreviewStems -> return  // above
        }
        out.append(line).append('\n')
    }

    /** The number of the song [handle] for [target], declared in [out] at its first use (a copy: after the song it is made of). */
    private fun songNumber(target: Long, handle: Long, out: StringBuilder): Int {
        val numbers = declaredSongs.getOrPut(target) { HashMap() }
        numbers[handle]?.let { return it }
        val song = checkNotNull(songs[handle]) { "unknown song $handle" }
        val of = if (song.of != 0L) songNumber(target, song.of, out) else 0
        val n = numbers.size + 1
        numbers[handle] = n
        if (of != 0) out.append("SONGSTRETCH $n $of ${song.ratio}\n")
        else out.append("SONGSTEMS $n ${song.wavs.joinToString(" ") { "${samplesDir.name}/${it.file.name}" }}\n")
        return n
    }

    override fun stemsLoad(paths: Array<String>): Long {
        val wavs = paths.map { path -> runCatching { Wav(File(path)) }.getOrNull()?.takeIf { it.frames > 0 } ?: return 0L }
        if (wavs.size != STEMS) return 0L
        // Copied: the app may replace the song's files before the recording is played.
        val kept = wavs.map { Wav(keep(it.file)) }
        return synchronized(this) { (next++).also { songs[it] = Song(kept) } }
    }

    /** [source] copied into [samplesDir] under its content's name (the same track is stored once). */
    private fun keep(source: File): File {
        val digest = MessageDigest.getInstance("SHA-256")
        source.inputStream().use { input ->
            val part = ByteArray(1 shl 16)
            while (true) {
                val n = input.read(part)
                if (n < 0) break
                digest.update(part, 0, n)
            }
        }
        samplesDir.mkdirs()
        val file = File(samplesDir, digest.digest().take(10).joinToString("") { "%02x".format(it) } + ".wav")
        if (!file.exists()) source.copyTo(file)
        return file
    }

    /** [data] (stereo, 48 kHz) as the first track, the three others silent (NativeEngine.stemsFromPcm). */
    override fun stemsFromPcm(data: FloatArray): Long {
        val size = data.size and 1.inv()
        if (size < 2) return 0L
        samplesDir.mkdirs()
        val files = listOf(data, FloatArray(size)).map { pcm ->
            File.createTempFile("pcm-", ".wavtmp", samplesDir).also { it.writeBytes(floatWav(pcm, size)) }
        }
        try {
            return stemsLoad(Array(STEMS) { files[if (it == 0) 0 else 1].path })
        } finally {
            files.forEach { it.delete() }
        }
    }

    private fun floatWav(pcm: FloatArray, size: Int): ByteArray {
        val b = ByteBuffer.allocate(44 + size * 4).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + size * 4).put("WAVEfmt ".toByteArray()).putInt(16).putShort(3).putShort(2)
            .putInt(48_000).putInt(48_000 * 8).putShort(8).putShort(32).put("data".toByteArray()).putInt(size * 4)
        for (i in 0 until size) b.putFloat(pcm[i])
        return b.array()
    }

    @Synchronized
    override fun stemsFrames(handle: Long): Long = songs[handle]?.frames ?: 0L

    @Synchronized
    override fun stemsStretched(handle: Long, ratio: Double): Long {
        val song = songs[handle] ?: return 0L
        if (!(ratio > 0.25 && ratio < 4.0)) return 0L  // StemBundle::stretched
        return (next++).also { songs[it] = Song(song.wavs, handle, ratio * song.ratio, ratio) }
    }

    override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
        val song = synchronized(this) { songs[handle] }
        if (song == null || stem !in 0 until STEMS || start !in 0 until song.frames || count <= 0) return FloatArray(0)
        val n = minOf(count, song.frames - start).toInt()
        val step = song.wavs[stem].rate / 48_000.0 / song.length
        val first = (start * step).toLong()
        val read = song.wavs[stem].read(first, ((start + n) * step).toLong() + 2 - first)
        val out = FloatArray(n * 2)
        for (i in 0 until n) {
            val at = (start + i) * step - first
            val f = at.toInt()
            val part = (at - f).toFloat()
            for (c in 0..1) out[i * 2 + c] = read[f * 2 + c] * (1 - part) + read[f * 2 + 2 + c] * part
        }
        return out
    }

    override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray {
        val song = synchronized(this) { songs[handle] }
        if (song == null || stem !in 0 until STEMS || buckets <= 0) return FloatArray(0)
        val out = FloatArray(buckets)
        val wav = song.wavs[stem]
        val length = minOf(wav.frames, Math.round(song.frames / song.length * wav.rate / 48_000)).coerceAtLeast(1)
        var at = 0L
        while (at < length) {
            val n = minOf(1L shl 16, length - at)
            val read = wav.read(at, n)
            for (i in 0 until n.toInt()) {
                val b = minOf((at + i) * buckets / length, buckets - 1L).toInt()
                out[b] = maxOf(out[b], kotlin.math.abs(read[i * 2]), kotlin.math.abs(read[i * 2 + 1])).coerceAtMost(1f)
            }
            at += n
        }
        return out
    }

    override fun stemsRelease(handle: Long): Boolean = true  // kept: a later recording may still name it

    @Synchronized
    override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
        if (channels < 1 || data.size < channels) return 0L
        val bytes = ByteBuffer.allocate(data.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        bytes.asFloatBuffer().put(data)
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update("$channels/$sampleRate/".toByteArray())
        digest.update(bytes.array())
        val name = digest.digest().take(10).joinToString("") { "%02x".format(it) } + ".f32"
        samplesDir.mkdirs()
        val file = File(samplesDir, name)
        if (!file.exists()) file.writeBytes(bytes.array())
        val frames = data.size / channels
        // The engine's frames at 48 kHz (Sample::create resamples).
        val at48 = if (sampleRate == 48_000) frames.toLong() else Math.round(frames * 48_000.0 / sampleRate)
        val id = next++
        sounds[id] = Sound(channels, sampleRate, at48, name)
        return id
    }

    @Synchronized
    override fun sampleFrames(handle: Long): Long = sounds[handle]?.frames ?: 0L

    override fun sampleRelease(handle: Long) = Unit  // kept: a later export may still name it

    @Synchronized
    override fun exportCreate(): Long {
        val id = next++
        exports[id] = StringBuilder()
        return id
    }

    @Synchronized
    override fun exportDestroy(target: Long) {
        exports.remove(target)
        declared.remove(target)
        declaredSongs.remove(target)
        reports.remove(target)
    }

    private fun document(
        target: Long, header: List<String>, fade: Long, autoTail: Boolean, floatWav: Boolean, kind: String, frames: Long, tail: Long,
        sampleRate: Int = 48_000, bits: Int = 32,
    ): String {
        val body = checkNotNull(exports[target]) { "unknown export $target" }
        return buildString {
            append("PSCMD 1\nRATE 48000\n")
            header.forEach { append(it).append('\n') }
            append(body)
            append("AT -1\n")
            append("FADE $fade\n")
            append("OPTIONS ${if (autoTail) 1 else 0} ${if (floatWav) 1 else 0}\n")
            // The file's format as the app asked it (ps_render --as-app; the bench keeps float 48 kHz).
            append("FORMAT $sampleRate $bits\n")
            append("RENDER $kind $frames $tail\n")
        }
    }

    @Synchronized
    override fun exportRender(
        target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
        sampleRate: Int, bits: Int,
    ): ExportResult {
        val text = document(target, nextHeader, fadeOutFrames, autoTail, floatWav, "wav", frames, tailFrames, sampleRate, bits)
        nextHeader = emptyList()
        File(path).writeText(text)
        return ExportResult.Ok
    }

    override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
        val text = synchronized(this) { document(target, emptyList(), 0, false, false, "float", frames, tailFrames) }
        synchronized(renders) {
            renders[text]?.let { out ->
                renderReports[text]?.let { synchronized(this) { reports[target] = it } }
                return out.copyOf()
            }
        }
        val program = checkNotNull(renderer) { "an offline render needs ps_render (-Pbench.render)" }
        val dir = samplesDir.parentFile
        // Not « .pscmd »: a render still running when the test ends (the live gain's estimate, S6)
        // must not leave a file the bench would take for a song.
        val cmd = File.createTempFile("render-", ".cmdtmp", dir)
        val raw = File(dir, cmd.name.removeSuffix(".cmdtmp") + ".f32tmp")
        val json = File(dir, cmd.name.removeSuffix(".cmdtmp") + ".jsontmp")
        try {
            cmd.writeText(text)
            val process = ProcessBuilder(program.absolutePath, "--report", json.absolutePath, cmd.absolutePath, raw.absolutePath)
                .redirectErrorStream(true).start()
            val log = process.inputStream.bufferedReader().readText()
            check(process.waitFor() == 0) { "ps_render failed: $log" }
            val bytes = raw.readBytes()
            val out = FloatArray(bytes.size / 4)
            ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(out)
            val report = if (json.exists()) reportOf(json.readText()) else null
            synchronized(renders) {
                renders[text] = out.copyOf()
                report?.let { renderReports[text] = it }
            }
            report?.let { synchronized(this) { reports[target] = it } }
            return out
        } finally {
            cmd.delete()
            raw.delete()
            json.delete()
        }
    }

    @Synchronized
    override fun exportReport(target: Long): FloatArray? = reports[target]?.copyOf()

    /** ps_render's report (JSON) laid out as the JNI's exportReport ([NativeEngine.REPORT_LUFS]…). */
    private fun reportOf(text: String): FloatArray {
        fun num(key: String) = Regex("\"$key\": (-?[0-9.]+)").find(text)?.groupValues?.get(1)?.toFloat() ?: 0f
        return floatArrayOf(
            num("lufs"), num("true_peak_db"), num("seconds"), num("sample_rate"), num("drive_db"), num("loss_db"), num("loud_lufs"), num("mode"),
        )
    }

    /** A WAV of a separated song: 16-bit or float32, 1 or 2 channels, read a part at a time. */
    private class Wav(val file: File) {
        val rate: Int
        val frames: Long
        private val channels: Int
        private val float: Boolean
        private val data: Long

        init {
            RandomAccessFile(file, "r").use { f ->
                val head = ByteArray(12).also(f::readFully)
                require(String(head, 0, 4) == "RIFF" && String(head, 8, 4) == "WAVE") { "$file is not a WAV" }
                var format: ByteBuffer? = null
                while (true) {
                    val chunk = ByteBuffer.wrap(ByteArray(8).also(f::readFully)).order(ByteOrder.LITTLE_ENDIAN)
                    val name = String(chunk.array(), 0, 4)
                    val size = chunk.getInt(4).toLong() and 0xFFFFFFFFL
                    if (name == "data") {
                        val fmt = requireNotNull(format) { "$file has no format" }
                        channels = fmt.getShort(2).toInt()
                        rate = fmt.getInt(4)
                        val bits = fmt.getShort(14).toInt()
                        require(channels in 1..2 && rate > 0 && (bits == 16 || bits == 32)) { "$file: $channels channels, $bits bits" }
                        float = bits == 32
                        data = f.filePointer
                        frames = minOf(size, f.length() - data) / (channels * bits / 8)
                        break
                    }
                    if (name == "fmt ") format = ByteBuffer.wrap(ByteArray(size.toInt()).also(f::readFully)).order(ByteOrder.LITTLE_ENDIAN)
                    else f.seek(f.filePointer + size)
                    if (size % 2 == 1L) f.seek(f.filePointer + 1)
                }
            }
        }

        /** [count] stereo frames from [from]: silence past the end. */
        fun read(from: Long, count: Long): FloatArray {
            val out = FloatArray(count.toInt() * 2)
            val n = minOf(count, frames - from).toInt()
            if (n <= 0) return out
            val width = channels * if (float) 4 else 2
            val bytes = ByteArray(n * width)
            RandomAccessFile(file, "r").use { f ->
                f.seek(data + from * width)
                f.readFully(bytes)
            }
            val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until n) for (c in 0..1) {
                val at = i * channels + minOf(c, channels - 1)
                out[i * 2 + c] = if (float) b.getFloat(at * 4) else b.getShort(at * 2) / 32768f
            }
            return out
        }
    }

    private companion object {
        const val STEMS = 4
    }
}
