package com.pocketstudio.app

import android.app.Application
import android.app.Notification
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedFile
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController

/** C18-remix-68: what the notification says while the song is read. */
@RunWith(RobolectricTestRunner::class)
class C18t30NotificationTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val spec = SeparationModel.SPEC
    private val work = SeparationService.work
    private val model = ByteArray(50_000) { (it % 251).toByte() }

    private class Work(val reading: CountDownLatch, val proceed: CountDownLatch) : SeparationService.Work {
        override val available = true
        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio {
            reading.countDown()
            proceed.await(20, TimeUnit.SECONDS)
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
    fun theNotificationSaysTheSongIsBeingRead() {
        // Without it the service posts nothing at all: red for the wrong reason.
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        SeparationModel.file(app).apply { parentFile!!.mkdirs() }.writeBytes(model)
        val reading = CountDownLatch(1)
        val proceed = CountDownLatch(1)
        SeparationService.work = Work(reading, proceed)
        SeparationService.separate(app, Uri.parse("content://test/chanson.mp3"), "Chanson")
        val service = runNextStart()
        try {
            waitUntil("the reading never started") { reading.count == 0L }
            assertTrue("the screen says it", SeparationJob.state.value is SeparationState.Decoding)
            repeat(20) { idle(); Thread.sleep(5) }
            val manager = shadowOf(app.getSystemService(android.app.NotificationManager::class.java))
            val said = (manager.allNotifications + listOfNotNull(shadowOf(service.get()).lastForegroundNotification))
                .flatMap { n -> listOf(Notification.EXTRA_TITLE, Notification.EXTRA_TEXT).map { n.extras.getCharSequence(it)?.toString().orEmpty() } }
            assertTrue("the notification still says: $said", said.any { "Lecture de" in it })
        } finally {
            proceed.countDown()
            waitUntil("the pass never ended") { !SeparationJob.marker(app).exists() }
        }
    }
}
