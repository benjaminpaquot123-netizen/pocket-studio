package com.pocketstudio.app.bench

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchPristine
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.bassChannels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * The live bench's recorder (scripts/live-bench.sh): for each style, the assistant's one-touch
 * song opened as the app opens it, then ▶ pressed as « Ton morceau est prêt ! » does
 * ([RhythmViewModel.toggleSong]), the next parts staged as the app stages them after each scene
 * swap of the engine. `<style>.pslive` holds every command the LIVE engine got, with the app's
 * pauses (`WAIT ms`) and the swaps it waited for (`WAIT swaps`): `ps_live` plays it through the
 * engine as the phone's stream does.
 *
 * Off by default; `-Pbench.live=<dir>` turns it on (`-Pbench.render=<ps_render>`, `-Pbench.styles`).
 * `-Pbench.loop=<seconds>` (the soak, docs/TESTS-REELS.md): the song made about that long (cut
 * after the part that reaches it, or its parts played again after it) and looped (« le morceau reboucle »), staged as the app stages it
 * each time round, for the whole `-Pbench.seconds`.
 */
@RunWith(RobolectricTestRunner::class)
class LiveSongRecorder {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    /**
     * The app's clock moves as the wait lasts (Robolectric's stands still otherwise). The tempo fit of a pack's
     * loops and an instrument still being read wait on it (`delay`): with a still clock they never end, and a
     * style whose pack has loops or a multizone instrument « waited too long » for its sounds, every time.
     */
    private fun waitFor(what: String, seconds: Int = 60, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1000L
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            // The main clock moves with the wall clock (the phone's): a delay() on Main (awaitSoundsLoaded's
            // 50 ms poll while banks open, as with packs) never fired under idle() alone, and the bench gave up.
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(5))
            Thread.sleep(5)
        }
    }

    @Test
    fun recordsTheLivePlaybackOfEveryStyle() {
        val outDir = System.getProperty("ps.bench.live")?.takeIf { it.isNotBlank() }
        assumeTrue("live bench: run with -Pbench.live=<dir> (scripts/live-bench.sh)", outDir != null)
        val out = File(outDir!!).apply { mkdirs() }
        val renderer = System.getProperty("ps.bench.render")?.takeIf { it.isNotBlank() }?.let(::File)
        val only = System.getProperty("ps.bench.styles")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet().orEmpty()
        val styles = StarterWizard.STYLES.filter { only.isEmpty() || it.id in only }
        // How long ps_live will play each song: the parts staged up to there.
        val seconds = System.getProperty("ps.bench.seconds")?.toIntOrNull() ?: 150
        // The soak: songs this long at least, looped.
        val loopSeconds = System.getProperty("ps.bench.loop")?.toIntOrNull()
        // -Pbench.listen=drop: ▶ as « Écouter » plays it (about 8 bars before the first Drop, the phone's
        // « Tout tester » path) instead of « Depuis le début ».
        val fromDrop = System.getProperty("ps.bench.listen") == "drop"
        assumeTrue("no style matches ${only.joinToString()}", styles.isNotEmpty())

        // -Pbench.packs=<dir>: the style packs unpacked there (<id>/pack.json and its FLACs) installed first, as on a
        // phone that downloaded them; their FLACs read as BenchFlac gives them (each sound's length and channels).
        // Each FLAC of the packs a style names given as ffmpeg decodes it (BANC-SONS, D3); the others as BenchFlac's tones.
        val given = System.getProperty("ps.bench.packs")?.takeIf { it.isNotBlank() }?.let { from ->
            val to = com.pocketstudio.app.library.PackStore.dir(app)
            File(from).listFiles()?.filter { File(it, "pack.json").exists() }?.forEach { it.copyRecursively(File(to, it.name), overwrite = true) }
            check(BenchPackSounds.hasFfmpeg()) { "-Pbench.packs plays the packs' own sounds: it needs ffmpeg" }
            true
        } ?: false
        val packSounds = BenchPackSounds(app, if (given) BenchPackSounds::ffmpeg else null)
        val sink = RecordingSink(File(out, "samples"), renderer)
        NativeEngine.sink = sink
        try {
            val library = SoundLibraryViewModel(app)
            val projects = ProjectsViewModel(app)
            for (style in styles) {
                // Before the song opens: its packs readable (BANC-SONS, D1: else the built-in kit plays).
                packSounds.prepare(style)
                var made: Pair<Project, Map<String, Pcm>>? = null
                library.quickCreate(style.id) { project, sounds, _ -> made = project to sounds }
                waitFor("the song of ${style.id}", 120) { made != null || library.quick.value.error != null }
                val (made1, sounds) = checkNotNull(made) { "${style.id}: ${library.quick.value.error}" }
                library.quickDone()
                // G1b (-Pbench.sublayers=1): the bass music subs as layers of their bass (where they fold).
                val layered = if (System.getProperty("ps.bench.sublayers") == "1") com.pocketstudio.model.SubLayers.apply(made1) else made1
                val song = if (loopSeconds == null) layered else longAndLooped(layered, loopSeconds)
                var id: String? = null
                projects.create(song, sounds) { id = it }
                waitFor("the project of ${style.id}") { id != null }
                CurrentProject.set(app, id!!)

                // From here, what the live engine hears: the project opened, its sounds loaded.
                val live = StringBuilder()
                sink.live = live
                sink.swaps = 0
                sink.mark("PSCMD 1\nRATE 48000\nMETA style ${style.id}")
                // In a store of its own: cleared after its song (its coroutines and its sounds let go).
                val store = ViewModelStore()
                val vm = ViewModelProvider(store, ViewModelProvider.AndroidViewModelFactory(app))[RhythmViewModel::class.java]
                var loaded = false
                CoroutineScope(Dispatchers.Main).launch { vm.awaitSoundsLoadedForTest(); loaded = true }
                waitFor("the sounds of ${style.id}", 300) { loaded }
                val p = vm.project.value
                sink.mark("SONG bpm=${p.tempoBpm} parts=${p.song.size}")
                // The voices a measure renders alone (the mixer channel soloed in ps_live).
                benchVoiceMeta(p).forEach(sink::mark)
                // The basses' strips: the live bench plays them alone too (« basse au téléphone »).
                p.bassChannels().takeIf { it.isNotEmpty() }?.let { sink.mark("META bass ${it.joinToString(",")}") }
                // S6 (G5): the live gain the export will use, found offline before ▶ (posted when found).
                var drive = false
                CoroutineScope(Dispatchers.Main).launch { vm.awaitLiveDriveForTest(); drive = true }
                waitFor("the live gain of ${style.id}", 300) { drive }
                vm.liveDriveDb?.let { sink.mark("# live drive ${"%.2f".format(java.util.Locale.ROOT, it)} dB") }
                // The sheet shows, a moment passes, then ▶ « Depuis le début » (the whole song: the bench
                // hears the Intro too; « Écouter » itself starts 8 bars before the first Drop).
                sink.mark("WAIT ms 1000")
                val first = if (fromDrop) com.pocketstudio.model.FirstListen.startPart(p).coerceAtLeast(0) else 0
                if (fromDrop) vm.listenFromDrop() else vm.toggleSong()
                // The app's own pause before it stages the second part.
                sink.mark("WAIT ms 150")
                shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150))
                // Each swap the engine makes: the 40 ms watch sees it and stages the part after.
                val sixteenth = 15.0 / p.tempoBpm
                var steps = 0L
                // Looped: round and round the song (the part after the last is the first).
                val parts = if (p.songLoops) generateSequence(first) { it + 1 }.map { p.song[it % p.song.size] } else p.song.asSequence().drop(first)
                for ((i, part) in parts.withIndex()) {
                    steps += p.partSteps(part)
                    if (steps * sixteenth > seconds + 5 || (!p.songLoops && first + i == p.song.size - 1)) break
                    sink.mark("WAIT swaps ${i + 1}")
                    sink.mark("WAIT ms 40")
                    sink.swaps = i + 1
                    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40))
                }
                sink.live = null
                File(out, "${style.id}.pslive").writeText(live.toString())
                if (vm.transport.value.playing) vm.toggleSong()
                shadowOf(Looper.getMainLooper()).idle()
                store.clear()
                shadowOf(Looper.getMainLooper()).idle()
                // INSTABLES (v37 S0): a coroutine's uncaught exception named by the song it came after, kept where the
                // CI's artefact keeps it (OUT/log, not wiped when the recording fails): gradle.log has only its line.
                failOnUncaught(out, "after the song of ${style.id}")
                println("live bench: ${style.id} recorded (${live.length / 1024} KB)")
            }
            failOnUncaught(out, "at the end of the recording")
        } finally {
            NativeEngine.sink = null
        }
    }

    /** The uncaught exceptions of coroutines so far ([BenchPristine.uncaughtError]), written to OUT/log/uncaught.txt, as a red. */
    private fun failOnUncaught(out: File, where: String) {
        val error = BenchPristine.uncaughtError("LiveSongRecorder, $where") ?: return
        val text = buildString {
            appendLine(error.message)
            error.suppressed.forEach { appendLine(it.stackTraceToString()) }
        }
        runCatching { File(out.parentFile, "log").apply { mkdirs() }.resolve("uncaught.txt").appendText(text) }
        println(text)
        throw error
    }

    /**
     * [p]'s song about [seconds] long, looped: its first parts up to there when it is longer (a
     * short loop for the PR's soak), else played again after itself, part by part, until it lasts
     * that long (a long song, as a user's: at most [SongPart.MAX_PARTS][com.pocketstudio.model.SongPart.MAX_PARTS] parts).
     */
    private fun longAndLooped(p: Project, seconds: Int): Project {
        val sixteenth = 15.0 / p.tempoBpm
        val song = ArrayList<com.pocketstudio.model.SongPart>()
        var steps = 0L
        var next = 0
        while (steps * sixteenth < seconds && song.size < com.pocketstudio.model.SongPart.MAX_PARTS) {
            val part = p.song[next++ % p.song.size]
            song += part
            steps += p.partSteps(part)
        }
        println("live bench: ${p.name} made ${"%.0f".format(steps * sixteenth)} s long (${song.size} parts of ${p.song.size}), looped")
        return p.copy(song = song, songLoops = true)
    }
}

/**
 * The pack sounds the live bench plays (lot BANC-SONS): what a style's song reads, made readable before it opens.
 * Robolectric has no FLAC decoder; [BenchFlac] gives each FLAC a tone of its length, so the default packs (copied on
 * the first look at the packs) were never readable and the song took the built-in kit (D1), and every pluck of the
 * same length was one same tone, whatever its pack (D3). With [decode] (ffmpeg, -Pbench.packs), the files of the
 * packs a style names are given as they sound, before the tones of the others.
 */
internal class BenchPackSounds(private val context: android.content.Context, private val decode: ((File) -> Decoded?)?) {
    /** A FLAC decoded: 16-bit little-endian samples, interleaved. */
    class Decoded(val rate: Int, val channels: Int, val pcm16: ByteArray)

    private val dir get() = com.pocketstudio.app.library.PackStore.dir(context)
    private var tones = com.pocketstudio.app.human.BenchFlac(context, dir)

    /** The packs [style] names (its sounds, kit, loops), as the packs folder holds them. */
    fun packsOf(style: StarterWizard.Style): Set<String> {
        com.pocketstudio.app.library.PackStore.installed(context)
        val here = dir.list()?.toSet().orEmpty()
        return Regex("[a-z0-9_]+").findAll(style.toString()).map { it.value }.filter { it in here }.toSet()
    }

    fun prepare(style: StarterWizard.Style) = prepare(packsOf(style))

    fun prepare(packs: Set<String>) {
        // The default packs in place first (copied once, on the first look), as the phone has them before a song.
        com.pocketstudio.app.library.PackStore.installed(context)
        val decode = decode
        if (decode != null) {
            // The extractor takes a file's first track: the real sound goes in before any tone, the last song's let go.
            org.robolectric.shadows.ShadowMediaExtractor.reset()
            tones = com.pocketstudio.app.human.BenchFlac(context, dir)
            for (pack in packs.sorted()) {
                for (f in File(dir, pack).listFiles()?.filter { it.name.endsWith(".flac") }?.sorted().orEmpty()) {
                    val d = decode(f) ?: continue
                    if (d.channels < 1 || d.pcm16.size < 2 * d.channels) continue
                    val frames = d.pcm16.size / (2 * d.channels)
                    val format = android.media.MediaFormat.createAudioFormat(android.media.MediaFormat.MIMETYPE_AUDIO_FLAC, d.rate, d.channels).apply {
                        setLong(android.media.MediaFormat.KEY_DURATION, frames * 1_000_000L / d.rate)
                        setInteger(android.media.MediaFormat.KEY_PCM_ENCODING, android.media.AudioFormat.ENCODING_PCM_16BIT)
                    }
                    org.robolectric.shadows.ShadowMediaExtractor.addTrack(
                        org.robolectric.shadows.util.DataSource.toDataSource(context, android.net.Uri.fromFile(f), null), format, d.pcm16,
                    )
                }
            }
        }
        // Every other FLAC (and the FLAC decoder itself): BenchFlac's tones.
        tones.register()
    }

    companion object {
        /** As BenchFlac gives a loop: what is past this is not given (memory). */
        private const val MAX_SECONDS = 16

        /** [f] decoded by ffmpeg at its own rate and channels (from its STREAMINFO), or null when it is no FLAC. */
        fun ffmpeg(f: File): Decoded? {
            val head = runCatching { java.io.RandomAccessFile(f, "r").use { r -> ByteArray(26).also(r::readFully) } }.getOrNull() ?: return null
            if (String(head, 0, 4, Charsets.US_ASCII) != "fLaC") return null
            var v = 0L
            for (k in 18 until 26) v = (v shl 8) or (head[k].toLong() and 0xFF)
            val rate = ((v ushr 44) and 0xFFFFF).toInt()
            val channels = ((v ushr 41) and 7).toInt() + 1
            val p = ProcessBuilder("ffmpeg", "-nostdin", "-v", "error", "-i", f.path, "-t", "$MAX_SECONDS", "-f", "s16le", "-acodec", "pcm_s16le", "-")
                .redirectError(ProcessBuilder.Redirect.to(File("/dev/null"))).start()
            val pcm = p.inputStream.use { it.readBytes() }
            // Fresh review: one file ffmpeg cannot read keeps its tone instead of stopping the whole run.
            if (p.waitFor() != 0 || pcm.isEmpty()) return null
            return Decoded(rate, channels, pcm)
        }

        /** Whether ffmpeg runs here (the listening tool needs it: scripts/son/melodies/rendre.sh). */
        fun hasFfmpeg(): Boolean = runCatching {
            ProcessBuilder("ffmpeg", "-version").redirectErrorStream(true).start().let { it.inputStream.readBytes(); it.waitFor() == 0 }
        }.getOrDefault(false)
    }
}
