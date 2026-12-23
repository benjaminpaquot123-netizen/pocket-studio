package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** C18T-AILLEURS R12, L6, L10, 02g and Y18: what the app does behind the screens. Red on the base. */
@RunWith(RobolectricTestRunner::class)
class C18tAilleursViewModelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    /** [p] saved, [files] put beside it, then opened as the app does. */
    private fun open(p: Project, files: (File) -> Unit = {}): RhythmViewModel {
        val id = "ail-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        files(store.folder(id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    // --- R12 ---

    /** The decoder waits for it: a long file, still being read while the user goes on. */
    private val decode = CountDownLatch(1)

    /** [seconds] of sound (8 kHz mono) in a file the decoder can read. */
    private fun soundFile(seconds: Int): Uri {
        val codec = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            decode.await(20, TimeUnit.SECONDS)
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, codec))
        val file = File(app.cacheDir, "ail-$seconds.m4a").apply { writeBytes(ByteArray(16)) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 8_000, 1).apply {
            setLong(MediaFormat.KEY_DURATION, seconds * 1_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray(seconds * 16_000) { if (it % 2 == 1 && (it / 50) % 2 == 0) 0x40 else 0 }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    /** The track holding a sound asked for on the first one, the second touched meanwhile when [moved]. */
    private fun trackOfTheImport(moved: Boolean): String {
        val p = Project().addTrack("Deux")!!
        val second = p.tracks.single().id
        val vm = open(p)
        vm.importTrackSound(soundFile(1))
        if (moved) vm.selectTrack(second)
        decode.countDown()
        fun has(id: Int) = vm.project.value.track(id).sampled.file != null
        waitUntil("no sound came: ${vm.trackSoundBusy.value}") { has(0) || has(second) }
        return if (has(0)) "first" else "second"
    }

    @Test
    fun controlAnImportedSoundGoesOnItsTrack() = assertEquals("first", trackOfTheImport(moved = false))

    @Test
    fun anImportedSoundGoesOnTheTrackItWasAskedFor() = assertEquals("first", trackOfTheImport(moved = true))

    // --- L6 ---

    /** A ramp that rises, on live pad 1 as [clip] plays it, kept in the library: its first and last levels. */
    private fun keptEnds(clip: LiveClip): Pair<Float, Float> {
        val rising = Pcm(FloatArray(4_800) { it / 4_800f * 0.9f + 0.01f }, 1, 48_000)
        val vm = open(Project(live = LivePads().withAt(0, clip))) { FloatWav.write(File(it, "samples/${clip.file}").apply { parentFile!!.mkdirs() }, rising) }
        val dir = MySoundLibrary.store(app)
        val before = dir.list().map { it.id }.toSet()
        assertTrue(vm.keepLivePadInLibrary(0))
        waitUntil("nothing was kept: ${vm.notice.value}") { dir.list().any { it.id !in before } }
        val kept = FloatWav.read(File(dir.dir, dir.list().first { it.id !in before }.file)).data
        return kept.first() to kept.last()
    }

    @Test
    fun controlALivePadPlayedStraightIsKeptAsHeard() {
        val (first, last) = keptEnds(LiveClip("ail.wav", "Montée"))
        assertTrue("$first then $last", first < last)
    }

    /** « À l'envers » on the pad: what is kept starts loud, as the pad is heard. */
    @Test
    fun aLivePadPlayedBackwardsIsKeptAsHeard() {
        val (first, last) = keptEnds(LiveClip("ail.wav", "Montée", reverse = true))
        assertTrue("kept straight: $first then $last", first > last)
    }

    // --- 02g ---

    /** What is said on opening a song whose track keeps [kept] takes, one more waiting since the app was closed. */
    private fun saidWithATakeWaiting(kept: Int): String {
        fun take(n: Int) = AudioClip("take$n.wav", "Prise numéro $n", seconds = 1.0)
        val clips = (kept downTo 1).map(::take)
        val track = AudioTrack(0, "Voix", clip = clips.first(), previous = clips.getOrNull(1), older = clips.drop(2))
        val waiting = PendingTake(0, "neuve.wav", "Neuve", 1.0, 120.0, replaces = clips.first().file)
        val vm = open(Project(audioTracks = listOf(track))) { folder ->
            val sound = Pcm(FloatArray(48_000) { 0.3f }, 1, 48_000)
            (clips.map { it.file } + "neuve.wav").forEach { FloatWav.write(File(folder, "samples/$it").apply { parentFile!!.mkdirs() }, sound) }
            PendingTakes.write(folder, waiting)
        }
        val now = vm.project.value.audioTracks.single()
        assertEquals("the waiting take is not on its track", "neuve.wav", now.clip?.file)
        val all = listOf(now.clip) + now.otherTakes
        assertEquals("the oldest take", kept < AudioTrack.MAX_TAKES, all.any { it?.file == "take1.wav" })
        return listOfNotNull(vm.notice.value, vm.done.value).joinToString(" ")
    }

    @Test
    fun controlATakeThatFitsIsSaidOnOpening() = assertTrue(saidWithATakeWaiting(2).contains("gardée"))

    @Test
    fun theOldestTakePushedOutOnOpeningIsNamed() {
        val said = saidWithATakeWaiting(AudioTrack.MAX_TAKES)
        assertTrue("« Prise numéro 1 » went without a word: « $said »", said.contains("Prise numéro 1"))
    }

    // --- 02c ---

    /** Whether a take waiting since the app was closed is on its track or spoken of, its track now playing another take when [moved]. */
    private fun waitingTakeKeptOrNamed(moved: Boolean): Boolean {
        val clip = AudioClip("autre.wav", "Autre", seconds = 1.0)
        val waiting = PendingTake(0, "neuve.wav", "Neuve", 1.0, 120.0, replaces = if (moved) "avant.wav" else clip.file)
        val vm = open(Project(audioTracks = listOf(AudioTrack(0, "Voix", clip = clip)))) { folder ->
            val sound = Pcm(FloatArray(48_000) { 0.3f }, 1, 48_000)
            listOf("autre.wav", "neuve.wav").forEach { FloatWav.write(File(folder, "samples/$it").apply { parentFile!!.mkdirs() }, sound) }
            PendingTakes.write(folder, waiting)
        }
        val on = vm.project.value.audioTracks.flatMap { listOfNotNull(it.clip) + it.otherTakes }.any { it.file == "neuve.wav" }
        return on || listOfNotNull(vm.notice.value, vm.done.value).any { it.contains("prise", ignoreCase = true) }
    }

    @Test
    fun controlATakeWaitingForItsTrackIsKept() = assertTrue(waitingTakeKeptOrNamed(moved = false))

    @Test
    fun aTakeWaitingForATrackThatMovedOnIsNotForgottenInSilence() =
        assertTrue("the take is neither on the track nor spoken of", waitingTakeKeptOrNamed(moved = true))

    // --- Y18 ---

    /** The melody written for a song made as Acid house, now called [name]. */
    private fun writtenMelody(name: String): List<Note> {
        val vm = open(Project().addTrack("Lead")!!)
        vm.session.edit { it.copy(style = "acid_house") }
        vm.renameProject(name)
        vm.addTrackOf(TrackKind.Melody, write = true)
        assertNotNull(vm.project.value.style)
        return vm.project.value.tracks.last().notes.notes
    }

    @Test
    fun controlTheSameSongGetsTheSameMelody() = assertEquals(writtenMelody("Acid house"), writtenMelody("Acid house"))

    @Test
    fun aRenamedSongKeepsItsStyleForANewMelody() = assertEquals(writtenMelody("Acid house"), writtenMelody("Pour Lou"))

    // --- L10 ---

    /** A message of the workshop said after ↶ (an empty choice, refused: the project does not change, ↷ stays). */
    private fun saidThen(step: (RhythmViewModel) -> Unit): String? {
        val vm = open(Project())
        vm.toggleHit(0, 0)
        pass(1_000)
        vm.undo()
        vm.stemBoard.send(com.pocketstudio.app.remix.StemSelection("song", 3, 0, 0), com.pocketstudio.app.remix.StemDestination.LivePads(listOf(1)))
        assertNotNull("something is said", vm.stemBoard.state.value.message)
        step(vm)
        return vm.stemBoard.state.value.message
    }

    @Test
    fun redoClosesTheWorkshopsMessageLikeUndo() = assertEquals(null, saidThen { vm ->
        vm.redo()
        assertTrue("the hit is back", vm.project.value.drums != Project().drums)
    })

    @Test
    fun controlUndoClosesTheWorkshopsMessage() = assertEquals(null, saidThen { vm ->
        vm.toggleHit(1, 0)
        pass(1_000)
        vm.undo()
    })
}
