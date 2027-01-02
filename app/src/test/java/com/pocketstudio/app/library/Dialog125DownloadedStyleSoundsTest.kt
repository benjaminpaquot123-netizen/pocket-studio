package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.FlacEncoder
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.human.BenchFlac
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * DIALOG-125 (audit ultra tour 0, seat a: « Télécharger les sons du style », then « Créer tout de suite avec les choix
 * conseillés » said « Des sons du pack … n'ont pas pu être lus : ton morceau prend les sons intégrés à la place »).
 * Acceptance: « Quand je crée un morceau après le téléchargement des sons du style, il utilise ces sons (pas de « n'ont
 * pas pu être lus »). » The pack is downloaded by the assistant's own path (a local server, real FLAC files, the bench's
 * decoder [BenchFlac] standing for the phone's), the lines move to it, and the song is made from it without a word of fallback.
 */
@RunWith(RobolectricTestRunner::class)
class Dialog125DownloadedStyleSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var server: HttpServer
    private val zips = java.util.concurrent.ConcurrentHashMap<String, ByteArray>()

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex ->
            val bytes = zips[ex.requestURI.path.substringAfterLast('/')]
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
        server.stop(0)
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
        PackStore.dir(app).deleteRecursively()
    }

    /** A « Drum & bass » pack as the release serves it: pack.json and real FLAC sounds, zipped. */
    private fun publish(): PackEntry {
        val wav = File(app.cacheDir, "d125-src.wav")
        FloatWav.write(wav, Pcm(FloatArray(2 * 4800) { k -> 0.4f * kotlin.math.sin(k * 0.05f) * (1f - k / 9600f) }, 2, 48_000))
        val flac = File(app.cacheDir, "d125-src.flac").also { FlacEncoder.encode(wav, it) }.readBytes()
        val files = listOf("kick", "snare", "clap", "hat", "perc", "bass").flatMap { k -> (1..2).map { "$k-$it.flac" } }
        val sounds = files.joinToString(",") { f ->
            val kind = f.substringBefore('-')
            """{"file":"$f","kind":"$kind","name":"${kind.replaceFirstChar { it.uppercase() }} ${f.substringAfter('-').substringBefore('.')}"}"""
        }
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z ->
            z.putNextEntry(ZipEntry("pack.json"))
            z.write("""{"id":"dnb","name":"Drum & bass","family":"Bass music","bpm":174.0,"sounds":[$sounds],"version":1}""".toByteArray())
            z.closeEntry()
            for (f in files) {
                z.putNextEntry(ZipEntry(f))
                z.write(flac)
                z.closeEntry()
            }
        }
        val bytes = out.toByteArray()
        zips["dnb.zip"] = bytes
        val sha = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        return PackEntry("dnb", "Drum & bass", "dnb.zip", sha, bytes.size.toLong())
    }

    private fun idleUntil(timeoutMs: Long = 30_000, done: () -> Boolean) {
        val until = System.currentTimeMillis() + timeoutMs
        while (!done() && System.currentTimeMillis() < until) {
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun aSongCreatedAfterTheStylesSoundsAreDownloadedPlaysThem() {
        val entry = publish()
        val vm = SoundLibraryViewModel(app)
        @Suppress("UNCHECKED_CAST")
        val packs = SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(vm) as MutableStateFlow<PacksUi>
        packs.value = packs.value.copy(index = IndexState.Ready(PackIndex(listOf(entry))))
        // The assistant on the style first, nothing downloaded: its lines on the built-in kit.
        vm.chooseStyle("jump_up")
        assertTrue(vm.wizard.value.rows.values.none { it.category.startsWith("pack:") })
        // « Télécharger les sons du style ».
        vm.downloadPack("dnb")
        idleUntil { vm.packs.value.downloading.isEmpty() && vm.packs.value.installed.isNotEmpty() }
        assertEquals(listOf("dnb"), vm.packs.value.installed.map { it.id })
        // The phone's FLAC decoder, on the bench.
        BenchFlac(app, PackStore.dir(app)).register()
        val onPack = vm.wizard.value.rows.filterValues { it.category == "pack:dnb" }
        assertTrue("the lines moved to the downloaded pack: ${vm.wizard.value.rows}", onPack.isNotEmpty())
        // « Créer tout de suite avec les choix conseillés ».
        var made: Pair<com.pocketstudio.model.Project, Map<String, Pcm>>? = null
        vm.create { p, files, _ -> made = p to files }
        idleUntil { made != null || vm.wizard.value.error != null }
        assertNull(vm.wizard.value.error)
        assertNotNull("no song made", made)
        val files = made!!.second
        assertNull("fallback said", vm.takeCreatedNotice())
        // Each line on the pack carries its own sound into the song (the built-in kit adds none: it is played, not read).
        val packLines = onPack.values.count { it.enabled }
        assertTrue("the song carries the downloaded sounds: ${files.keys} for $packLines lines on the pack", packLines > 0 && files.size >= packLines)
        assertTrue("silent pack sounds: ${files.keys}", files.values.all { pcm -> pcm.data.any { it != 0f } })
    }
}
