package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.generate.GenerationJob
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationModel
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.remix.SeparationState
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * C18-remix-195: a model bigger than the room left is said before anything is asked of the server.
 * The free room cannot be made up here: the model is said to be bigger than any disk instead.
 */
@RunWith(RobolectricTestRunner::class)
class C18t30PlaceModeleTest {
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

    /** The number said is what to free: here 300 Mo more than the room (the disk moves a little during the test). */
    @Test
    fun theMoToFreeAreTheOnesMissing() {
        val said = separationModel(app.filesDir.usableSpace + 300_000_000L)
        val mo = Regex("\\d+").find(said)?.value?.toInt() ?: 0
        assertTrue(said, mo in 200..400)
    }

    /** Control: with the room for it, the server is asked (the cut that follows is this server's). */
    @Test
    fun controlWithTheRoomTheDownloadStarts() {
        val said = generation(50_000L)
        assertEquals(said, 1, asked.get())
    }

    /** What a cut connection already brought is not asked for twice: only the rest needs room. */
    @Test
    fun onlyWhatIsStillToComeNeedsRoom() {
        val room = app.filesDir.usableSpace
        val size = room + 300_000_000L
        SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:1/htdemucs.onnx", "htdemucs.onnx", "0", size)
        val part = File(SeparationModel.file(app).apply { parentFile!!.mkdirs() }.parentFile, "htdemucs.onnx.part")
        // Sparse: 600 MB are said to be there already, so 300 MB less than the room are still to come.
        RandomAccessFile(part, "rw").use { it.setLength(600_000_000L) }
        SeparationService.downloadModel(app)
        run()
        val said = (SeparationJob.state.value as SeparationState.Failed).message
        assertFalse("a resume was refused for want of room: $said", said.contains("Stockage plein"))
    }

    private companion object {
        /** A thousand million million bytes: more than the machine running the test holds. */
        const val NO_ROOM = 1_000_000_000_000_000L
    }
}
