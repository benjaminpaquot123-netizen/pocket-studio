package com.pocketstudio.app.library

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.time.Duration
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Tour 10, D17 (tour 9 sorting, « douteux banc »): « Toucher « Télécharger le kit UK Garage » charge le kit ou affiche
 * une erreur claire. » Without the bench: the app's own pack library (no stand-in for it), a stand-in server for
 * the packs' zips, the kit not on the phone. (a) network cut: the touch says why on the kit's card, which stays to try
 * again; (b) network there: the packs come and the kit goes on the pads.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Tour10CoquilleKitDownloadTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "uk_garage"
    private val target = TutoTarget.of(style)!!
    private var server: HttpServer? = null
    private val zips = java.util.concurrent.ConcurrentHashMap<String, ByteArray>()

    @After
    fun end() {
        server?.stop(0)
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
        com.pocketstudio.engine.NativeEngine.sink = null
        TutoTestHooks.packs = null
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    /** The style's packs, published as zips the stand-in server serves (one sound per kind the style's lines use). */
    private fun publish(): List<PackEntry> {
        val s = target.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        val kinds = s.lines.map { it.role.packKind }.distinct()
        return ids.map { id ->
            val out = ByteArrayOutputStream()
            ZipOutputStream(out).use { z ->
                z.putNextEntry(ZipEntry("pack.json"))
                val sounds = kinds.joinToString(",") { k -> """{"file":"$k.flac","kind":"$k","name":"$k $id"}""" }
                z.write("""{"id":"$id","name":"Pack $id","sounds":[$sounds]}""".toByteArray())
                z.closeEntry()
                kinds.forEach { k ->
                    z.putNextEntry(ZipEntry("$k.flac"))
                    z.write(ByteArray(200) { it.toByte() })
                    z.closeEntry()
                }
            }
            val bytes = out.toByteArray()
            zips["$id.zip"] = bytes
            val sha = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
            PackEntry(id, "Pack $id", "$id.zip", sha, bytes.size.toLong(), kinds.size)
        }
    }

    private fun serve(network: Boolean) {
        if (!network) {
            // A port nothing listens on: the phone without internet (connection refused).
            val dead = java.net.ServerSocket(0).use { it.localPort }
            PackStore.releasesBase = "http://127.0.0.1:$dead/"
            return
        }
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            createContext("/") { ex ->
                val bytes = zips[ex.requestURI.path.substringAfterLast('/')]
                if (bytes == null) ex.sendResponseHeaders(404, -1) else {
                    ex.sendResponseHeaders(200, bytes.size.toLong())
                    ex.responseBody.write(bytes)
                }
                ex.close()
            }
            start()
        }
        PackStore.releasesBase = "http://127.0.0.1:${server!!.address.port}/"
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun await(what: String, timeoutMs: Long = 20_000, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!ok()) {
            Thread.sleep(20)
            idle(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time (kit \"${runCatching { progress().kit }.getOrNull()}\", log ${com.pocketstudio.app.report.AppLog.dump(8)})" }
        }
    }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun text(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text }
    private fun progress(): TutoProgress = PrefsTutoStore(h.app).load(h.vm.projectId)!!
    private fun padsWithSamples(): Set<Int> = h.vm.project.value.drums.lanes.withIndex().filter { it.value.sample != null }.map { it.index }.toSet()

    /** UK Garage, Pro, its first step done, the style's packs in the catalogue and none on the phone; then « Télécharger ». */
    private fun openAndTouch(network: Boolean): SoundLibraryViewModel {
        val entries = publish()
        serve(network)
        PackStore.dir(h.app).deleteRecursively()
        // The app's own library, its catalogue known (as after « refreshPacks »): what AppRoot gets from viewModel().
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = modelClass.getConstructor(android.app.Application::class.java).newInstance(h.app)
        }
        val library = ViewModelProvider(compose.activity, factory)[SoundLibraryViewModel::class.java]
        @Suppress("UNCHECKED_CAST")
        val packs = SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(library) as MutableStateFlow<PacksUi>
        packs.value = packs.value.copy(index = IndexState.Ready(PackIndex(entries)))
        TutoTestHooks.packs = null
        TutoTestHooks.player = null
        val first = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).first().steps.first().id
        h.start(simple = false, build = {
            tutoKitDecodeForTest = { _ -> Pcm(FloatArray(4800) { 0.4f * kotlin.math.sin(it * 0.07f) * (1f - it / 4800f) }, 1, 48_000) }
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, done = setOf(first)))
        })
        assertTrue("AppRoot uses this library", library === ViewModelProvider(compose.activity)[SoundLibraryViewModel::class.java])
        com.pocketstudio.engine.NativeEngine.sink = T10Sink()
        await("the kit's card") { has("tuto_kit_download") }
        compose.mainClock.advanceTimeBy(1_100L)
        compose.waitForIdle()
        repeat(12) {
            if (!has("tuto_text_more")) return@repeat
            compose.onNodeWithTag("tuto_text_more").performClick()
            compose.mainClock.advanceTimeBy(600)
            compose.waitForIdle()
        }
        val button = compose.onNodeWithTag("tuto_kit_download")
        runCatching { button.performScrollTo() }
        button.performClick()
        compose.waitForIdle()
        return library
    }

    @Test
    fun a_withoutNetworkTheTouchSaysWhy() {
        val library = openAndTouch(network = false)
        await("downloads over") { library.packs.value.downloading.isEmpty() && library.packs.value.message != null }
        await("the error said") { has("tuto_kit_error") }
        val said = text("tuto_kit_error")
        println("D17(a): error=« $said » card=${has("tuto_kit")} kit=\"${progress().kit}\"")
        assertTrue("a clear reason: $said", said.contains("n'a pas pu être téléchargé") && said.contains("pas de connexion internet"))
        assertTrue("the card stays, to try again", has("tuto_kit_download"))
    }

    @Test
    fun b_withNetworkTheKitGoesOnThePads() {
        val library = openAndTouch(network = true)
        await("kit decided", 30_000) { progress().kit.isNotEmpty() }
        val pads = TutoKit.sounds(target, library.packs.value.installed).keys
        println("D17(b): kit=${progress().kit} pads=${padsWithSamples()} installed=${library.packs.value.installed.map { it.id }} card=${has("tuto_kit")}")
        assertEquals(TutoProgress.KIT_PACK, progress().kit)
        assertTrue(pads.isNotEmpty())
        assertEquals(pads, padsWithSamples())
    }

    private class T10Sink : com.pocketstudio.engine.CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: com.pocketstudio.engine.CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4_800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            com.pocketstudio.engine.ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(9_600)
        override fun exportDestroy(target: Long) = Unit
    }
}
