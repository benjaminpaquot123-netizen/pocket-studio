package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationModel
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.remix.SeparationState
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.time.Duration
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController

/** C18-remix-121: the model's download stopped by Android's daily limit goes on from where it was. */
@RunWith(RobolectricTestRunner::class)
class C18t30LimiteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val spec = SeparationModel.SPEC
    private val model = ByteArray(400_000) { (it % 251).toByte() }
    private val half = model.size / 2

    @After
    fun tearDown() {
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

    /** Half the model comes, [stop] happens, then the next try: the ranges asked of the server. */
    private fun rangesAfter(moreComes: Boolean, stop: (SeparationService) -> Unit): List<String?> {
        val ranges = Collections.synchronizedList(ArrayList<String?>())
        val gate = CountDownLatch(1)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
        server.createContext("/htdemucs.onnx") { ex ->
            val range = ex.requestHeaders.getFirst("Range")
            ranges += range
            runCatching {
                if (range != null) {
                    val from = range.removePrefix("bytes=").removeSuffix("-").toInt()
                    ex.sendResponseHeaders(206, (model.size - from).toLong())
                    ex.responseBody.write(model, from, model.size - from)
                } else {
                    ex.sendResponseHeaders(200, model.size.toLong())
                    ex.responseBody.write(model, 0, half)
                    ex.responseBody.flush()
                    if (ranges.size == 1) gate.await(20, TimeUnit.SECONDS)
                    if (moreComes || ranges.size > 1) ex.responseBody.write(model, half, model.size - half)
                }
            }
            ex.close()
        }
        server.start()
        try {
            val sha = MessageDigest.getInstance("SHA-256").digest(model).joinToString("") { "%02x".format(it) }
            SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:${server.address.port}/htdemucs.onnx", "htdemucs.onnx", sha, model.size.toLong())
            val part = File(SeparationModel.file(app).parentFile, "htdemucs.onnx.part")
            SeparationService.downloadModel(app)
            val service = runNextStart()
            waitUntil("half the model never came") { part.length() >= half }
            stop(service.get())
            gate.countDown()
            waitUntil("the first try never ended") { !SeparationJob.state.value.busy }
            repeat(60) { idle(); Thread.sleep(5) }
            SeparationJob.set(SeparationState.Idle)
            SeparationService.downloadModel(app)
            runNextStart()
            waitUntil("the second try never ended") { SeparationModel.isInstalled(app) }
            return ranges.toList()
        } finally {
            gate.countDown()
            server.stop(0)
        }
    }

    @Test
    fun whatCameBeforeAndroidsDailyLimitIsKept() {
        val asked = rangesAfter(moreComes = true) { it.onTimeout(2, 0) }
        assertEquals("on the next try the model starts over from zero: $asked", "bytes=", asked.last()?.take(6))
    }

    @Test
    fun whatCameBeforeACutConnectionIsKept() {
        val asked = rangesAfter(moreComes = false) { }
        assertEquals("$asked", "bytes=$half-", asked.last())
    }
}
