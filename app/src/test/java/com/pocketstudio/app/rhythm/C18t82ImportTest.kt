package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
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

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82ImportTest {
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
}
