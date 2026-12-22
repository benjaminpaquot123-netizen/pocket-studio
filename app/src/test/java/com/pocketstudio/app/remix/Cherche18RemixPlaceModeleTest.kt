package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.generate.GenerationJob
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.generate.ModelDownload
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger

/**
 * CHERCHE-18, zone remix (red test, nothing repaired): a model bigger than the room left on the phone.
 * The free room cannot be made up here: the model is said to be bigger than any disk instead.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPlaceModeleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val separation = SeparationModel.SPEC
    @Suppress("UNCHECKED_CAST")
    private val specs = GenerationModel.SPECS as MutableList<VerifiedFile>
    private val first = specs[0]
    private val asked = AtomicInteger()
    private lateinit var server: HttpServer

    @After
    fun tearDown() {
        SeparationModel.SPEC = separation
        specs[0] = first
        SeparationJob.set(SeparationState.Idle)
        GenerationJob.set(ModelDownload.Idle)
        if (::server.isInitialized) server.stop(0)
        File(app.filesDir, "models").deleteRecursively()
    }

    /** A model of [size] bytes on a server that sends 1000 of them, then nothing more. */
    private fun model(name: String, size: Long): VerifiedFile {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex ->
            asked.incrementAndGet()
            ex.sendResponseHeaders(200, 1000)
            ex.responseBody.write(ByteArray(1000))
            ex.close()
        }
        server.start()
        return VerifiedFile("http://127.0.0.1:${server.address.port}/$name", name, "0", size)
    }

    private fun run() {
        val service = Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1).get()
        val until = System.currentTimeMillis() + 30_000
        while (!shadowOf(service).isStoppedBySelf) {
            assertTrue("the job never ended", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun generation(size: Long): String {
        // Every other file is there by its size (sparse): only the first one is asked for.
        GenerationModel.SPECS.drop(1).forEach { s ->
            RandomAccessFile(GenerationModel.file(app, s).apply { parentFile!!.mkdirs() }, "rw").use { it.setLength(s.sizeBytes) }
        }
        specs[0] = model(first.fileName, size)
        SeparationService.downloadGenerationModel(app)
        run()
        return (GenerationJob.download.value as ModelDownload.Failed).message
    }

    private fun separationModel(size: Long): String {
        SeparationModel.SPEC = model("htdemucs.onnx", size)
        SeparationService.downloadModel(app)
        run()
        return (SeparationJob.state.value as SeparationState.Failed).message
    }

    @Test
    fun theSoundGeneratorsModelIsNotStartedWithoutTheRoomForIt() {
        val said = generation(NO_ROOM)
        assertEquals("the download began without the room for it, then said: $said", 0, asked.get())
        assertTrue(said, said.contains("Stockage plein"))
    }

    @Test
    fun theSeparationsModelIsNotStartedWithoutTheRoomForIt() {
        val said = separationModel(NO_ROOM)
        assertEquals("the download began without the room for it, then said: $said", 0, asked.get())
        assertTrue(said, said.contains("Stockage plein"))
    }

    /** Control: with the room for it, the server is asked (the cut that follows is this server's). */
    @Test
    fun controlWithTheRoomTheDownloadStarts() {
        val said = generation(50_000L)
        assertEquals(said, 1, asked.get())
    }

    private companion object {
        /** A thousand million million bytes: more than the machine running the test holds. */
        const val NO_ROOM = 1_000_000_000_000_000L
    }
}
