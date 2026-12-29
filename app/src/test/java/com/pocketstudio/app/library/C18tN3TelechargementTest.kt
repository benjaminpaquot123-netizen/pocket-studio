package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Lot C18T-N3, left over from lot 32: a failed download is said on the assistant's page where it failed, and stays there. */
@RunWith(RobolectricTestRunner::class)
class C18tN3TelechargementTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var server: HttpServer
    private val pool = Executors.newCachedThreadPool()
    private val zips = ConcurrentHashMap<String, ByteArray>()
    private val held = ConcurrentHashMap<String, CountDownLatch>()
    private val asked = java.util.Collections.synchronizedList(mutableListOf<String>())
    private val vm by lazy { SoundLibraryViewModel(app) }

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = pool
        server.createContext("/") { ex ->
            val name = ex.requestURI.path.substringAfterLast('/')
            asked += name
            held[name]?.await(30, TimeUnit.SECONDS)
            val bytes = zips[name]
            if (bytes == null) ex.sendResponseHeaders(404, -1) else {
                ex.sendResponseHeaders(200, bytes.size.toLong())
                ex.responseBody.write(bytes)
            }
            ex.close()
        }
        server.start()
        PackStore.releasesBase = "http://127.0.0.1:${server.address.port}/"
        PackStore.dir(app).deleteRecursively()
    }

    @After
    fun stop() {
        held.values.forEach { it.countDown() }
        server.stop(0)
        pool.shutdownNow()
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
    }

    private fun waitFor(what: String, ok: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!ok()) {
            assertTrue("timeout: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
    }

    /** A pack of [sounds] sounds on the stand-in server ([there] false: the server does not have it). */
    private fun publish(id: String, there: Boolean = true, sounds: Int = 1): PackEntry {
        val names = List(sounds) { "kick_$it.flac" }
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z ->
            z.putNextEntry(ZipEntry("pack.json"))
            z.write("""{"id":"$id","name":"Pack $id","sounds":[${names.joinToString(",") { """{"file":"$it","kind":"kick","name":"$it"}""" }}]}""".toByteArray())
            for (n in names) {
                z.putNextEntry(ZipEntry(n))
                z.write(ByteArray(20_000) { it.toByte() })
            }
        }
        val bytes = out.toByteArray()
        if (there) zips["$id.zip"] = bytes
        val sha = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        return PackEntry(id, "Pack $id", "$id.zip", sha, bytes.size.toLong())
    }

    private fun offer(vararg entries: PackEntry, seen: Set<String> = emptySet()) {
        @Suppress("UNCHECKED_CAST")
        val packs = SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(vm) as MutableStateFlow<PacksUi>
        packs.value = packs.value.copy(index = IndexState.Ready(PackIndex(entries.toList())), seen = seen)
    }

    private val said get() = vm.packs.value.message.orEmpty()

    /** The assistant open on a style's first page, where [ids]' downloads fail. */
    private fun failOn(vararg ids: String) {
        vm.openWizard("jump_up")
        offer(*ids.map { publish(it, there = false) }.toTypedArray())
        ids.forEach { vm.downloadPack(it) }
        waitFor("failed") { vm.packs.value.downloading.isEmpty() }
        ids.forEach { assertTrue("control: said on its own page: $said", "Pack $it" in said) }
    }

    @Test
    fun aFailedDownloadDoesNotFollowMeToTheNextPage() {
        failOn("a", "b")
        vm.next()
        assertEquals("on the next page", "", said)
        vm.back()
        // C18T-N10: the message waits on the page where it failed.
        assertTrue("back on its page: $said", "Pack a" in said && "Pack b" in said)
    }

    @Test
    fun aFailedDownloadDoesNotFollowMeBackToTheStyles() {
        failOn("a")
        vm.back()
        assertEquals("", said)
        vm.chooseStyle("jump_up")
        assertEquals("", said)
    }

    @Test
    fun aFailedDownloadIsNotThereWhenIOpenTheAssistantAgain() {
        failOn("a")
        vm.closeWizard()
        vm.openWizard()
        assertEquals("", said)
    }

    /** What « Tout télécharger » left out takes the same way as a pack on its own. */
    @Test
    fun whatTheQueueLeftOutDoesNotFollowMeEither() {
        vm.openWizard("jump_up")
        held["a.zip"] = CountDownLatch(1)
        offer(publish("a"), publish("b", there = false))
        vm.downloadAll(complete = false)
        vm.cancelAll()
        vm.downloadPack("c".also { offer(publish("a"), publish("b", there = false), publish("c", there = false)) })
        held.getValue("a.zip").countDown()
        waitFor("queue over") { vm.packs.value.queue == null }
        assertTrue("control: said on its own page: $said", "Pas téléchargé" in said && "Pack c" in said)
        vm.next()
        assertEquals("", said)
    }

    /** A download still running when I go on: its failure is new on the page where I am. */
    @Test
    fun controlAFailureThatComesLaterIsSaidWhereIAm() {
        vm.openWizard("jump_up")
        held["a.zip"] = CountDownLatch(1)
        offer(publish("a", there = false))
        vm.downloadPack("a")
        vm.next()
        held.getValue("a.zip").countDown()
        waitFor("failed") { vm.packs.value.downloading.isEmpty() }
        assertTrue("said: $said", "Pack a" in said)
    }

    /** Tried again on another page, in the same words: said again. */
    @Test
    fun controlTheSamePackFailingAgainIsSaidAgain() {
        failOn("a")
        vm.next()
        vm.downloadPack("a")
        waitFor("failed again") { vm.packs.value.downloading.isEmpty() }
        assertTrue("said: $said", "Pack a" in said)
    }

    /** C18-fichiers-17: the assistant left, the library still tells what could not come, until it has been read there. */
    @Test
    fun controlTheLibraryStillTellsWhatFailed() {
        failOn("a")
        vm.next()
        vm.closeWizard()
        vm.dismissMessage()
        assertTrue("said: $said", "Pack a" in said)
        vm.closed()
        assertEquals("", said)
    }
}
