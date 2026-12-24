package com.pocketstudio.app

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.generate.GenerationJob
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationModel
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.remix.SeparationState
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.separation.Demucs
import com.pocketstudio.separation.SeparationResult
import java.io.File
import java.security.MessageDigest
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController

/** C18-remix-28, C18-remix-29: what the separation says when Android stops it, or when there is no network. */
@RunWith(RobolectricTestRunner::class)
class C18t30ServiceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val spec = SeparationModel.SPEC
    private val work = SeparationService.work
    private val model = ByteArray(50_000) { (it % 251).toByte() }

    private class Work(val analysing: CountDownLatch, val proceed: CountDownLatch) : SeparationService.Work {
        override val available = true
        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio {
            target.parentFile?.mkdirs()
            target.writeBytes(ByteArray(4096))
            return AudioDecoder.RawAudio(target, 2, 44_100, 12L * 44_100)
        }
        override fun separate(model: File, raw: AudioDecoder.RawAudio, outDir: File, progress: Demucs.Progress): Pair<SeparationResult, String> {
            outDir.mkdirs()
            Demucs.STEMS.forEach { File(outDir, "$it.wav").writeBytes(ByteArray(64)) }
            return SeparationResult.Ok to ""
        }
        override fun analyse(dir: File): SongInfo {
            analysing.countDown()
            proceed.await(20, TimeUnit.SECONDS)
            return SongInfo(bpm = 124.0, firstBeat = 0.1, root = 9, minor = true)
        }
        override fun availableMemory(context: Context) = Long.MAX_VALUE
    }

    @Before
    fun setUp() {
        SeparationJob.set(SeparationState.Idle)
        val sha = MessageDigest.getInstance("SHA-256").digest(model).joinToString("") { "%02x".format(it) }
        // Nothing listens on port 1: the connection is refused, as with no network.
        SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:1/htdemucs.onnx", "htdemucs.onnx", sha, model.size.toLong())
    }

    @After
    fun tearDown() {
        SeparationService.work = work
        SeparationModel.SPEC = spec
        SeparationJob.set(SeparationState.Idle)
        listOf("stems", "models", "separation").forEach { File(app.filesDir, it).deleteRecursively() }
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun runNextStart(): ServiceController<SeparationService> =
        Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1)

    @Test
    fun aSeparationStoppedByAndroidsDailyLimitKeepsSayingSo() {
        SeparationModel.file(app).apply { parentFile!!.mkdirs() }.writeBytes(model)
        val analysing = CountDownLatch(1)
        val proceed = CountDownLatch(1)
        SeparationService.work = Work(analysing, proceed)
        SeparationService.separate(app, Uri.parse("content://test/chanson.mp3"), "Chanson")
        val service = runNextStart()
        waitUntil("the analysis never started") { analysing.count == 0L }
        service.get().onTimeout(2, 0)
        val said = SeparationJob.state.value
        assertTrue("$said", said is SeparationState.Failed && said.message.contains("temps maximum"))
        proceed.countDown()
        waitUntil("the pass never ended") { !SeparationJob.marker(app).exists() }
        repeat(40) { idle(); Thread.sleep(5) }
        val after = SeparationJob.state.value
        assertTrue("the reason was said, then wiped: $after", after is SeparationState.Failed && after.message.contains("temps maximum"))
    }

    @Test
    fun aDownloadWithoutNetworkIsSaidInPlainFrench() {
        SeparationService.downloadModel(app)
        runNextStart()
        waitUntil("the failure never came") { SeparationJob.state.value is SeparationState.Failed }
        val said = (SeparationJob.state.value as SeparationState.Failed).message
        assertFalse("the system's own English words are shown: $said", Regex("connect|refused|resolve|host", RegexOption.IGNORE_CASE).containsMatchIn(said))
        assertTrue("nothing says there is no network, or what to do: $said", said.contains("pas de connexion internet") && said.contains("Vérifie ta connexion"))
    }

    /** The same words for the sound generator's model, and what to do next. */
    @Test
    fun theGenerationModelWithoutNetworkIsSaidInPlainFrench() {
        @Suppress("UNCHECKED_CAST") val specs = GenerationModel.SPECS as MutableList<VerifiedFile>
        val first = specs[0]
        specs[0] = VerifiedFile("http://127.0.0.1:1/${first.fileName}", first.fileName, "0", 50_000L)
        try {
            SeparationService.downloadGenerationModel(app)
            runNextStart()
            waitUntil("the failure never came") { GenerationJob.download.value is ModelDownload.Failed }
            val said = (GenerationJob.download.value as ModelDownload.Failed).message
            assertTrue(said, said.contains("pas de connexion internet") && said.contains("Vérifie ta connexion"))
        } finally {
            specs[0] = first
            GenerationJob.set(ModelDownload.Idle)
        }
    }
}
