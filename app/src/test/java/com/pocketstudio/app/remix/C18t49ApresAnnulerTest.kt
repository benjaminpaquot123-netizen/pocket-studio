package com.pocketstudio.app.remix

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.separation.Demucs
import com.pocketstudio.separation.SeparationResult
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController
import java.io.File
import java.security.MessageDigest
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lot C18T-49 (C18-remix-15, tests of CHERCHE-18): another song asked right after « Annuler », while the cancelled job
 * still winds down to its next checkpoint (one pass of the model, several seconds on a phone).
 */
@RunWith(RobolectricTestRunner::class)
class C18t49ApresAnnulerTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val originalSpec = SeparationModel.SPEC
    private val realWork = SeparationService.work
    private val modelBytes = ByteArray(50_000) { (it % 251).toByte() }

    /** The model holds the first song in one pass until [pass] opens, then sees the cancel, as Demucs does. */
    private class SlowWork : SeparationService.Work {
        val inModel = CountDownLatch(1)
        val pass = CountDownLatch(1)
        val songs = java.util.Collections.synchronizedList(ArrayList<String>())
        override val available = true

        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio {
            songs += uri.lastPathSegment!!
            target.parentFile?.mkdirs()
            target.writeBytes(uri.toString().toByteArray().copyOf(4096))
            return AudioDecoder.RawAudio(target, 2, 44_100, 12L * 44_100)
        }

        override fun separate(model: File, raw: AudioDecoder.RawAudio, outDir: File, progress: Demucs.Progress): Pair<SeparationResult, String> {
            outDir.mkdirs()
            if (songs.size == 1) {
                inModel.countDown()
                pass.await(60, TimeUnit.SECONDS)
            }
            if (!progress.onProgress(0.5f)) return SeparationResult.Cancelled to ""
            Demucs.STEMS.forEach { File(outDir, "$it.wav").writeBytes(ByteArray(64)) }
            return SeparationResult.Ok to ""
        }

        override fun analyse(dir: File) = SongInfo(bpm = 124.0, firstBeat = 0.1)
        override fun availableMemory(context: Context) = Long.MAX_VALUE
    }

    @Before
    fun setUp() {
        SeparationJob.set(SeparationState.Idle)
        val sha = MessageDigest.getInstance("SHA-256").digest(modelBytes).joinToString("") { "%02x".format(it) }
        SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:1/htdemucs.onnx", "htdemucs.onnx", sha, modelBytes.size.toLong())
        SeparationModel.file(app).apply { parentFile!!.mkdirs() }.writeBytes(modelBytes)
    }

    @After
    fun tearDown() {
        SeparationService.work = realWork
        SeparationModel.SPEC = originalSpec
        SeparationJob.set(SeparationState.Idle)
        listOf("stems", "models", "separation", "projects").forEach { File(app.filesDir, it).deleteRecursively() }
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))

    private fun waitUntil(what: String, seconds: Int = 30, check: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun sendNext(service: ServiceController<SeparationService>, id: Int) {
        service.get().onStartCommand(shadowOf(app).nextStartedService, 0, id)
        idle()
    }

    /** The first song in the model, « Annuler » touched: the screen says « annulé » and offers a song again. */
    private fun cancelledMidPass(work: SlowWork): ServiceController<SeparationService> {
        SeparationService.work = work
        SeparationService.separate(app, Uri.parse("content://test/premiere"), "Première")
        val service = Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1)
        waitUntil("the first song never reached the model") { work.inModel.count == 0L }
        SeparationService.cancel(app)
        SeparationJob.cancelled()
        sendNext(service, 2)
        assertTrue("« Annuler » is said at once", SeparationJob.state.value is SeparationState.Cancelled)
        return service
    }

    @Test
    fun aSongChosenRightAfterCancelIsNotAnsweredWithAModelDownload() {
        val work = SlowWork()
        val service = cancelledMidPass(work)
        SeparationService.separate(app, Uri.parse("content://test/deuxieme"), "Deuxième")
        sendNext(service, 3)
        val said = SeparationJob.state.value
        val waits = SeparationService.waiting.value
        work.pass.countDown()
        assertFalse("no model is being downloaded, the screen says: $said", (said as? SeparationState.Failed)?.message.orEmpty().contains("téléchargement"))
        // What makes the screen say « La séparation annulée finit de s'arrêter : « Deuxième » passe juste après. » (RemixScreen).
        assertEquals("the true reason is not said", listOf("Deuxième", true), listOf((said as? SeparationState.Decoding)?.name, waits))
    }

    @Test
    fun aSongChosenRightAfterCancelIsSeparatedOnceThePassEnds() {
        val work = SlowWork()
        val service = cancelledMidPass(work)
        SeparationService.separate(app, Uri.parse("content://test/deuxieme"), "Deuxième")
        sendNext(service, 3)
        work.pass.countDown()
        repeat(200) { idle(); Thread.sleep(10) }
        assertEquals("the song asked for (state: ${SeparationJob.state.value})", listOf("Deuxième"), StemStore.list(app).map { it.name })
    }
}
