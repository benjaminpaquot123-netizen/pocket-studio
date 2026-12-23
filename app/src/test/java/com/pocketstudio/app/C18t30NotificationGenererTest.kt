package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationModel
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.remix.SeparationState
import java.io.File
import java.io.RandomAccessFile
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18-remix-86: where a touch on the download's notification leads. */
@RunWith(RobolectricTestRunner::class)
class C18t30NotificationGenererTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private val spec = SeparationModel.SPEC

    @After
    fun tearDown() {
        silent?.close()
        SeparationModel.SPEC = spec
        SeparationJob.set(SeparationState.Idle)
        listOf("stems", "models", "separation").forEach { File(app.filesDir, it).deleteRecursively() }
    }

    /** A server that takes the call and answers nothing before the notification is read ([opened] then hangs up). */
    private var silent: java.net.ServerSocket? = null

    private fun slowModel() {
        val server = java.net.ServerSocket(0, 5, java.net.InetAddress.getByName("127.0.0.1")).also { silent = it }
        SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:${server.localPort}/htdemucs.onnx", "htdemucs.onnx", "0", 50_000L)
    }

    /** What the first notification of the next service start opens (the extra MainActivity reads). */
    private fun opened(): String? {
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val service = Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1).get()
        val said = shadowOf(service).lastForegroundNotification
        assertNotNull("no notification at all", said)
        silent?.close()
        // The job ends before the files go: else it would ask the network for them.
        val limit = System.nanoTime() + 20_000_000_000L
        while (!shadowOf(service).isStoppedBySelf && System.nanoTime() < limit) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
        assertTrue("the job never ended", shadowOf(service).isStoppedBySelf)
        return shadowOf(said.contentIntent).savedIntent.getStringExtra(SeparationService.EXTRA_OPEN)
    }

    @Test
    fun theGenerationModelsNotificationDoesNotOpenTheRemixPage() {
        // Every file there by its size (empty, sparse): nothing is asked of the network.
        GenerationModel.SPECS.forEach { spec ->
            val file = GenerationModel.file(app, spec).apply { parentFile!!.mkdirs() }
            RandomAccessFile(file, "rw").use { it.setLength(spec.sizeBytes) }
        }
        SeparationService.downloadGenerationModel(app)
        assertNotEquals("the sound generator's download opens the Remix page", SeparationService.OPEN_REMIX, opened())
    }

    /** Android tells two intents to the app apart by their code only: the playback's one must not take the Remix's extra. */
    @Test
    fun thePlaybacksNotificationNeverOpensTheRemixPage() {
        val playback = android.app.PendingIntent.getActivity(
            app, 0, android.content.Intent(app, MainActivity::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP),
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT,
        )
        slowModel()
        SeparationService.downloadModel(app)
        assertEquals(SeparationService.OPEN_REMIX, opened())
        assertEquals("the playback's notification opens the Remix page", null, shadowOf(playback).savedIntent.getStringExtra(SeparationService.EXTRA_OPEN))
    }

    /** Control: the separation's own notification opens the Remix page. */
    @Test
    fun theSeparationsNotificationOpensTheRemixPage() {
        slowModel()
        SeparationService.downloadModel(app)
        assertEquals(SeparationService.OPEN_REMIX, opened())
    }
}
