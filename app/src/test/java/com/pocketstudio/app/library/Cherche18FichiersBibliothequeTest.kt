package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.MySound
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.StarterWizard
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

/** CHERCHE-18, files zone, the sound library: red tests of the defects found (docs/audits/ultra/cherche-18/fichiers.md). */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersBibliothequeTest {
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

    private fun offer(vararg entries: PackEntry) {
        @Suppress("UNCHECKED_CAST")
        val packs = SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(vm) as MutableStateFlow<PacksUi>
        packs.value = packs.value.copy(index = IndexState.Ready(PackIndex(entries.toList())))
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
    }

    /** ✕ › « Quitter » (« Quitter sans créer le morceau ? ») while the song is being prepared: no song. */
    @Test
    fun leavingTheAssistantWhileItPreparesCreatesNoSong() {
        for (v in 0 until 16) vm.kitCache[v] = com.pocketstudio.app.audio.Pcm(FloatArray(960), 2, 48000)
        vm.openWizard()
        vm.chooseStyle("techno")
        vm.setMood(StarterWizard.Mood.Dark)
        vm.stopPreview()
        // A line on one of my own sounds: read from the phone, so the song is not ready at once.
        val store = MySoundLibrary.store(app)
        val f = store.newFile()
        com.pocketstudio.app.audio.FloatWav.write(f, com.pocketstudio.app.audio.Pcm(FloatArray(9600) { 0.2f }, 2, 48000))
        store.add(MySound(f.nameWithoutExtension, "Mon clap", "clap", f.name, seconds = 0.1, createdAt = 1L))
        @Suppress("UNCHECKED_CAST")
        val wizard = SoundLibraryViewModel::class.java.getDeclaredField("_wizard").apply { isAccessible = true }.get(vm) as MutableStateFlow<WizardUi>
        val line = wizard.value.rows.entries.first { it.value.enabled }
        wizard.value = wizard.value.copy(rows = wizard.value.rows + (line.key to line.value.copy(sound = SoundOption(SoundRef.Mine(f.nameWithoutExtension), "Mon clap"), chosen = true)))
        var made = 0
        vm.create { _, _, _ -> made++ }
        assertTrue("still preparing", vm.wizard.value.creating && made == 0)
        vm.closeWizard()
        val until = System.currentTimeMillis() + 5_000
        while (made == 0 && System.currentTimeMillis() < until) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5) }
        assertEquals("songs made after « Quitter »", 0, made)
    }

    /** « Ma bibliothèque », storage full: a new name that could not be written is not taken away without a word. */
    @Test
    fun aRenameThatCouldNotBeWrittenIsSaid() {
        val store = MySoundLibrary.store(app)
        val f = store.newFile().apply { writeBytes(ByteArray(64)) }
        val kept = store.add(MySound(f.nameWithoutExtension, "Voix", "vocal", f.name, seconds = 1.0, createdAt = 1L))
        File(store.dir, MySoundStore.INDEX + ".tmp").apply { deleteRecursively(); mkdirs() }
        val before = vm.packs.value.message
        vm.renameMine(kept.id, "Refrain")
        waitFor("answered") { vm.mySounds.value.isNotEmpty() }
        assertEquals("the old name is back", "Voix", vm.mySounds.value.single().name)
        assertFalse("nothing said", vm.packs.value.message == before)
    }
}
