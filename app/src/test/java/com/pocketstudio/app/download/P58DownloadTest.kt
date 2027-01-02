package com.pocketstudio.app.download

import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** S-30-2: « Deux téléchargements du même modèle partent ensemble : le fichier obtenu est bon. » */
class P58DownloadTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val body = ByteArray(300_000) { (it * 31 + it / 7).toByte() }
    private val sha = MessageDigest.getInstance("SHA-256").digest(body).joinToString("") { "%02x".format(it) }
    private val pool = Executors.newCachedThreadPool()
    private lateinit var server: HttpServer

    /** The first answer is half-way: the second download starts now. */
    private val half = CountDownLatch(1)
    private val goOn = CountDownLatch(1)

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = pool
        server.createContext("/model.onnx") { ex ->
            try {
                ex.sendResponseHeaders(200, body.size.toLong())
                ex.responseBody.write(body, 0, body.size / 2)
                ex.responseBody.flush()
                half.countDown()
                goOn.await(20, TimeUnit.SECONDS)
                ex.responseBody.write(body, body.size / 2, body.size - body.size / 2)
            } catch (_: IOException) {
                // The client went away.
            }
            ex.close()
        }
        server.start()
    }

    @After
    fun stop() {
        goOn.countDown()
        server.stop(0)
        pool.shutdownNow()
    }

    private fun spec() = VerifiedFile("http://127.0.0.1:${server.address.port}/model.onnx", "model.onnx", sha, body.size.toLong())

    @Test
    fun twoDownloadsOfOneFileBothEndWithTheRightFile() {
        val target = File(tmp.root, "models/model.onnx")
        val first = pool.submit { VerifiedDownload.fetch(spec(), target, {}) }
        assertTrue("the first one never started", half.await(20, TimeUnit.SECONDS))
        val second = pool.submit { VerifiedDownload.fetch(spec(), target, {}) }
        // Time for the second to reach the file the first is writing.
        Thread.sleep(1_000)
        goOn.countDown()
        val failed = listOf("first" to first, "second" to second).mapNotNull { (name, job) ->
            try {
                job.get(40, TimeUnit.SECONDS)
                null
            } catch (e: ExecutionException) {
                "$name: ${e.cause}"
            }
        }
        assertEquals(emptyList<String>(), failed)
        assertArrayEquals(body, target.readBytes())
        assertFalse(File(target.parentFile, "model.onnx.part").exists())
    }

    /** The one that waits can still be cancelled. */
    @Test
    fun theOneThatWaitsIsCancelled() {
        val target = File(tmp.root, "model.onnx")
        val first = pool.submit { VerifiedDownload.fetch(spec(), target, {}) }
        assertTrue("the first one never started", half.await(20, TimeUnit.SECONDS))
        val asked = CountDownLatch(1)
        val second = pool.submit { VerifiedDownload.fetch(spec(), target, {}, isCancelled = { asked.countDown(); true }) }
        assertTrue("never asked", asked.await(20, TimeUnit.SECONDS))
        assertTrue("a cancel ends it", runCatching { second.get(20, TimeUnit.SECONDS) }.exceptionOrNull() is ExecutionException)
        goOn.countDown()
        first.get(40, TimeUnit.SECONDS)
        assertArrayEquals(body, target.readBytes())
    }
}
