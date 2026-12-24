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
import org.junit.Assert.assertNull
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

/** Lot C18T-32, the sound library (C18-fichiers-16, 17, 18): the tests of CHERCHE-18, files zone, for these three defects. */
@RunWith(RobolectricTestRunner::class)
class C18t32BibliothequeTest {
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

    /** « Tout télécharger », the library closed, opened again while a pack is being unpacked: fetched once, whole. */
    @Test
    fun openingTheLibraryAgainNeverSpoilsThePackBeingInstalled() {
        val sounds = 1500
        offer(publish("a", sounds = sounds))
        vm.downloadAll(complete = false)
        val part = File(PackStore.dir(app), "a.part")
        waitFor("unpacking") { (part.list()?.size ?: 0) > 20 }
        vm.refreshPacks()
        waitFor("queue over") { vm.packs.value.queue == null }
        val got = vm.packs.value.installed.singleOrNull()?.sounds?.size ?: 0
        assertEquals("sounds installed, times downloaded, message ${vm.packs.value.message}", "$sounds, 1", "$got, ${asked.size}")
    }

    /** « Télécharger les sons du style »: two packs at once, one fails, the other gets there after it. */
    @Test
    fun aPackThatFailedIsStillSaidWhenAnotherGetsThere() {
        held["b.zip"] = CountDownLatch(1)
        offer(publish("a", there = false), publish("b"))
        vm.downloadPack("a")
        vm.downloadPack("b")
        waitFor("a failed") { "a" !in vm.packs.value.downloading }
        assertTrue("said at first", "Pack a" in vm.packs.value.message.orEmpty())
        held["b.zip"]!!.countDown()
        waitFor("b there") { vm.packs.value.downloading.isEmpty() }
        assertTrue("said: ${vm.packs.value.message} / ${vm.packs.value.readyNote}", "Pack a" in vm.packs.value.message.orEmpty())
    }

    /** A pack fetched on its own fails while « Tout télécharger » runs: the end of the queue names it too. */
    @Test
    fun aPackThatFailedAloneIsStillSaidWhenTheQueueEnds() {
        held["b.zip"] = CountDownLatch(1)
        offer(publish("a", there = false), publish("b"))
        vm.downloadPack("a")
        vm.downloadAll(complete = false)
        waitFor("a failed") { "a" !in vm.packs.value.downloading }
        held.getValue("b.zip").countDown()
        waitFor("queue over") { vm.packs.value.queue == null }
        val said = vm.packs.value.message.orEmpty()
        assertTrue("said: $said", "Pack a" in said)
        assertTrue("not up to date without it: $said", "à jour" !in said)
    }

    /** The other way round: what the queue could not fetch is still said when a pack fetched on its own gets there. */
    @Test
    fun whatTheQueueCouldNotFetchIsStillSaidWhenAPackGetsThereAfterIt() {
        held["b.zip"] = CountDownLatch(1)
        offer(publish("a", there = false), publish("b"))
        vm.downloadPack("b")
        vm.downloadAll(complete = false)
        waitFor("queue over") { vm.packs.value.queue == null }
        assertTrue("said at first", "Pack a" in vm.packs.value.message.orEmpty())
        held.getValue("b.zip").countDown()
        waitFor("b there") { vm.packs.value.downloading.isEmpty() }
        assertTrue("said: ${vm.packs.value.message}", "Pack a" in vm.packs.value.message.orEmpty())
    }

    /** The library closed while the queue runs, opened again once it is over: what could not come is still to be read. */
    @Test
    fun whatTheQueueCouldNotFetchIsStillToReadWhenTheLibraryIsOpenedAgain() {
        held["b.zip"] = CountDownLatch(1)
        offer(publish("a", there = false), publish("b"))
        vm.downloadAll(complete = false)
        vm.closed()
        held.getValue("b.zip").countDown()
        waitFor("queue over") { vm.packs.value.queue == null }
        vm.dismissMessage() // what opening the library does
        assertTrue("said: ${vm.packs.value.message}", "Pack a" in vm.packs.value.message.orEmpty())
        // Read, the library closed: it is not said for ever.
        vm.closed()
        vm.dismissMessage()
        assertNull(vm.packs.value.message)
    }

    /** « À jour » is only said when nothing is missing: here a pack fetched on its own was stopped meanwhile. */
    @Test
    fun theLibraryIsNotSaidUpToDateWithoutThePackThatWasStopped() {
        held["a.zip"] = CountDownLatch(1)
        held["b.zip"] = CountDownLatch(1)
        offer(publish("a"), publish("b"))
        vm.downloadPack("a")
        waitFor("a asked") { "a.zip" in asked }
        vm.downloadAll(complete = false)
        vm.cancelDownload("a")
        held.getValue("a.zip").countDown()
        waitFor("a stopped") { "a" !in vm.packs.value.downloading }
        held.getValue("b.zip").countDown()
        waitFor("queue over") { vm.packs.value.queue == null }
        val said = vm.packs.value.message.orEmpty()
        assertTrue("said: $said", said.isNotEmpty() && "à jour" !in said)
    }

    /** What a touch just got for an answer stays said when a pack arrives. */
    @Test
    fun aNoticeIsStillSaidWhenAPackArrives() {
        held["b.zip"] = CountDownLatch(1)
        offer(publish("b"))
        vm.downloadPack("b")
        waitFor("asked") { "b.zip" in asked }
        vm.notice("Réessaie dans un instant.")
        held.getValue("b.zip").countDown()
        waitFor("b there") { vm.packs.value.downloading.isEmpty() }
        assertEquals("Réessaie dans un instant.", vm.packs.value.message)
    }

    /** V1-163: a pack that arrives does not wipe out the preview that failed. */
    @Test
    fun aFailedPreviewIsStillSaidWhenAPackArrives() {
        held["b.zip"] = CountDownLatch(1)
        offer(publish("b"))
        vm.downloadPack("b")
        waitFor("asked") { "b.zip" in asked }
        vm.playForTest = { _, _ -> false }
        vm.preview(SoundRef.Kit(0))
        waitFor("the failure said") { "écoute" in vm.packs.value.message.orEmpty() }
        held.getValue("b.zip").countDown()
        waitFor("b there") { vm.packs.value.downloading.isEmpty() }
        assertTrue("said: ${vm.packs.value.message}", "écoute" in vm.packs.value.message.orEmpty())
    }

    /** A pack asked for in the assistant while « Tout télécharger » runs: something is said or shown. */
    @Test
    fun aPackAskedWhileAllAreDownloadingIsAnswered() {
        held["a.zip"] = CountDownLatch(1)
        offer(publish("a"), publish("b"))
        vm.downloadAll(complete = false)
        waitFor("asked") { "a.zip" in asked }
        val before = vm.packs.value
        vm.downloadPack("b")
        val after = vm.packs.value
        assertTrue("nothing changed on the screen", after.message != before.message || after.downloading != before.downloading)
        assertTrue("the pack waiting is named: ${after.message}", "Pack b" in after.message.orEmpty())
        held.getValue("a.zip").countDown()
        waitFor("all of them on the phone") { vm.packs.value.queue == null && vm.packs.value.installed.size == 2 }
    }

    @Test
    fun aPackTheQueueDoesNotHoldHasItsTurnAfterIt() {
        held["a.zip"] = CountDownLatch(1)
        offer(publish("a"), publish("b"), seen = setOf("b"))
        assertEquals("only the new pack is to complete", listOf("a"), vm.packs.value.toComplete.map { it.id })
        vm.downloadAll(complete = true)
        waitFor("asked") { "a.zip" in asked }
        vm.downloadPack("b")
        held.getValue("a.zip").countDown()
        waitFor("the pack that waited, on the phone too") { vm.packs.value.downloading.isEmpty() && vm.packs.value.installed.any { it.id == "b" } }
    }

    /** Stopping the queue takes the turn a pack was promised: it is said by its name. */
    @Test
    fun aPackPromisedItsTurnIsNamedWhenTheQueueIsStopped() {
        held["a.zip"] = CountDownLatch(1)
        offer(publish("a"), publish("b"), seen = setOf("b"))
        vm.downloadAll(complete = true)
        waitFor("asked") { "a.zip" in asked }
        vm.downloadPack("b")
        vm.cancelAll()
        held.getValue("a.zip").countDown()
        waitFor("queue over") { vm.packs.value.queue == null }
        val said = vm.packs.value.message.orEmpty()
        assertTrue("said: $said", "Pas téléchargé : ${vm.packs.value.toDownload.single { it.id == "b" }.name}." in said)
    }
}
