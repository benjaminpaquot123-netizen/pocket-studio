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

/** Lot P-31: what the library says of its downloads, and what it asks for again. */
@RunWith(RobolectricTestRunner::class)
class P31TelechargementTest {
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

    /** What the screen knows of the packs, put by hand (a list read before the last pack came in). */
    private fun forgetInstalled() {
        @Suppress("UNCHECKED_CAST")
        val packs = SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(vm) as MutableStateFlow<PacksUi>
        packs.value = packs.value.copy(installed = emptyList())
    }

    private fun download(vararg ids: String) {
        ids.forEach { vm.downloadPack(it) }
        waitFor("downloaded") { vm.packs.value.downloading.isEmpty() }
    }

    /** S-n10-2: « Un téléchargement rate : je lis l'échec sur sa page, même si j'en lance un autre. » */
    @Test
    fun aFailureIsStillSaidWhenAnotherDownloadStarts() {
        failOn("a")
        offer(publish("a", there = false), publish("b"))
        held["b.zip"] = CountDownLatch(1)
        vm.downloadPack("b")
        assertTrue("while the other one comes: $said", "Pack a" in said)
        held.getValue("b.zip").countDown()
        waitFor("b is there") { vm.packs.value.downloading.isEmpty() }
        assertTrue("once it is there: $said", "Pack a" in said)
    }

    /** S-n10-2: so is what « Tout télécharger » could not bring. */
    @Test
    fun whatTheQueueCouldNotBringIsStillSaidWhenAnotherDownloadStarts() {
        offer(publish("a", there = false), publish("b"))
        vm.downloadAll(complete = false)
        waitFor("the queue ends") { vm.packs.value.queue == null }
        assertTrue("control: $said", "Pack a" in said)
        download("b")
        offer(publish("a", there = false), publish("b"), publish("c"))
        download("c")
        assertTrue("still said: $said", "Pack a" in said)
    }

    /** V1-055, first half: « Un téléchargement échoue puis réussit : le message d'échec s'en va ». */
    @Test
    fun aFailureGoesWhenTheSamePackComes() {
        failOn("a")
        offer(publish("a"))
        download("a")
        assertEquals("", said)
        assertTrue("it says it is there: ${vm.packs.value.readyNote}", "Pack a" in vm.packs.value.readyNote.orEmpty())
    }

    /** S-n10-2: « Tout télécharger » tries the failed pack again: its old failure goes, a failure it does not retry stays. */
    @Test
    fun everythingAskedAgainTakesTheOldFailureAway() {
        failOn("a")
        offer(publish("a"))
        vm.downloadAll(complete = false)
        waitFor("queue over") { vm.packs.value.queue == null }
        assertTrue("no failure left: $said", "n'a pas pu" !in said)
    }

    /** S-n10-2: « Tout compléter » leaves a pack already seen out: its failure stays said. */
    @Test
    fun completingWithoutTheFailedPackKeepsItsFailureSaid() {
        failOn("a")
        offer(publish("a", there = false), publish("b"), seen = setOf("a"))
        assertEquals("control: a is not asked for", listOf("b"), vm.packs.value.toComplete.map { it.id })
        held["b.zip"] = CountDownLatch(1)
        vm.downloadAll(complete = true)
        assertTrue("while the others come: $said", "Pack a" in said)
        held.getValue("b.zip").countDown()
        waitFor("queue over") { vm.packs.value.queue == null }
        assertTrue("once they are there: $said", "Pack a" in said)
    }

    /** S-n10-2: a failed pack asked for again with all the others, while one more comes on its own: its old failure goes. */
    @Test
    fun aFailureRetriedByTheQueueGoesEvenWhileAnotherComes() {
        failOn("a")
        offer(publish("a"), publish("z"), publish("b"))
        held["z.zip"] = CountDownLatch(1)
        vm.downloadPack("z")
        vm.downloadAll(complete = false)
        waitFor("queue over") { vm.packs.value.queue == null }
        assertTrue("control: a is there", vm.packs.value.installed.any { it.id == "a" })
        assertTrue("its failure is gone: $said", "n'a pas pu" !in said)
        held.getValue("z.zip").countDown()
        waitFor("z is there") { vm.packs.value.downloading.isEmpty() }
    }

    /** S-n10-2: read on its page, what « Tout télécharger » could not bring stays there when one of its packs is asked for again. */
    @Test
    fun whatIsLeftOfTheQueuesFailureStaysOnItsPage() {
        vm.openWizard("jump_up")
        offer(publish("a", there = false), publish("b", there = false))
        vm.downloadAll(complete = false)
        waitFor("queue over") { vm.packs.value.queue == null }
        assertTrue("control: $said", "Pack a" in said && "Pack b" in said)
        vm.next()
        assertEquals("control: left behind", "", said)
        offer(publish("a"), publish("b", there = false))
        download("a")
        assertEquals("nothing old on this page", "", said)
        vm.back()
        assertTrue("on its own page: $said", "Pack b" in said && "Pack a" !in said)
    }

    /** S-n3-2: « Un téléchargement a raté, je fais Suivant puis Retour : le message d'erreur est encore là. » */
    @Test
    fun theFailureIsThereAfterNextThenBack() {
        failOn("a")
        vm.next()
        vm.back()
        assertTrue("back on its page: $said", "Pack a" in said)
    }

    /** R-32-16: « Je rouvre la feuille des sons pendant un téléchargement : aucun paquet déjà là n'est repris de zéro. » */
    @Test
    fun aPackAlreadyThereIsNeverFetchedAgainOneByOne() {
        offer(publish("a"))
        download("a")
        assertEquals("control: fetched once", 1, asked.count { it == "a.zip" })
        forgetInstalled()
        download("a")
        assertEquals("not fetched again", 1, asked.count { it == "a.zip" })
        assertTrue("known again", vm.packs.value.installed.any { it.id == "a" })
    }

    @Test
    fun aPackAlreadyThereIsNeverFetchedAgainWithAllTheOthers() {
        offer(publish("a"), publish("b"))
        download("a")
        forgetInstalled()
        vm.downloadAll(complete = false)
        waitFor("queue over") { vm.packs.value.queue == null }
        assertEquals("not fetched again", 1, asked.count { it == "a.zip" })
        assertEquals("the other one came", setOf("a", "b"), vm.packs.value.installed.map { it.id }.toSet())
    }

    /** Control: a pack damaged on the phone (its list gone) is fetched again. */
    @Test
    fun control_aPackNoLongerThereIsFetched() {
        offer(publish("a"))
        download("a")
        PackStore.dir(app).deleteRecursively()
        forgetInstalled()
        download("a")
        assertEquals(2, asked.count { it == "a.zip" })
    }

    /** S-57-5: « Fermer un message de « Mes projets » n'efface pas une nouvelle de la bibliothèque que je n'ai pas lue. » */
    @Test
    fun closingTheProjectsMessageKeepsTheNewsOfTheLibrary() {
        offer(publish("a"))
        download("a")
        assertTrue("control: the news", "Pack a" in vm.packs.value.readyNote.orEmpty())
        val failed = "Cette écoute n'a pas pu être préparée : réessaie dans un instant."
        vm.notice(failed)
        vm.dismissMessage() // « Compris » of « Mes projets »
        assertEquals("the message is gone", "", said)
        assertTrue("the news is still to be read", "Pack a" in vm.packs.value.readyNote.orEmpty())
        vm.dismissMessage() // the library opens
        assertTrue("read in the library", "Pack a" in vm.packs.value.readyNote.orEmpty())
        vm.closed()
        vm.dismissMessage()
        assertEquals("read once", null, vm.packs.value.readyNote)
    }

    /** S-57-5: nor does a sound put on a live pad while the library is closed. */
    @Test
    fun aSoundPutElsewhereKeepsTheNewsOfTheLibrary() {
        offer(publish("a"))
        download("a")
        vm.use(SoundRef.Kit(0)) {}
        assertTrue("still to be read", "Pack a" in vm.packs.value.readyNote.orEmpty())
        vm.dismissMessage() // the library opens, the news is read
        vm.closed()
        vm.use(SoundRef.Kit(0)) {}
        assertEquals("read: it goes", null, vm.packs.value.readyNote)
    }

    /** S-57-5: nor do the two, one after the other. */
    @Test
    fun aMessageClosedThenASoundPutKeepTheNews() {
        offer(publish("a"))
        download("a")
        vm.notice("Cette écoute n'a pas pu être préparée : réessaie dans un instant.")
        vm.dismissMessage() // « Compris » of « Mes projets »
        vm.use(SoundRef.Kit(0)) {}
        assertTrue("still to be read", "Pack a" in vm.packs.value.readyNote.orEmpty())
    }
}
