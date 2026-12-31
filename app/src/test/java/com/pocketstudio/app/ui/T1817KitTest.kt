package com.pocketstudio.app.ui

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource

/** Lot T18-17, V2-099: a downloaded pack's whole kit goes on the pads from the library, in the real app. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1817KitTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun aPackOnThePhone() {
        val folder = File(PackStore.dir(app), "t1817kit").apply { mkdirs() }
        File(folder, "pack.json").writeText(
            """{"id":"t1817kit","name":"Essai","sounds":[{"file":"kick.flac","kind":"kick","name":"Kick 1"},{"file":"snare.flac","kind":"snare","name":"Snare 1"}]}""",
        )
        PackStore.catalogueForTest = { PackIndex(listOf(PackEntry("t1817kit", "Essai", "essai.zip", "sha", 1_000L, sounds = 2))) }
        ShadowMediaCodec.addDecoder(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024) { input, output ->
                val n = minOf(input.remaining(), output.remaining())
                output.put(input.duplicate().also { it.limit(it.position() + n) })
                input.position(input.position() + n)
            },
        )
        val data = ByteArray(48_000) { if (it % 2 == 1 && (it / 200) % 2 == 0) 0x40 else 0 }
        for (name in listOf("kick.flac", "snare.flac")) {
            val file = File(folder, name).apply { writeBytes(ByteArray(16)) }
            val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 48_000, 2).apply {
                setLong(MediaFormat.KEY_DURATION, 250_000L)
                setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
            }
            ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        }
        NativeEngine.sink = BenchEngine()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        PackStore.catalogueForTest = null
        ShadowMediaCodec.clearCodecs()
        File(PackStore.dir(app), "t1817kit").deleteRecursively()
    }

    private fun words(): List<String> {
        val out = mutableListOf<String>()
        fun walk(n: SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }; n.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    private fun tap(tag: String) {
        assertTrue("« $tag » absent : ${words().take(40)}", shell.reached(10_000) { shell.has(tag) })
        shell.tap(tag)
        repeat(5) { shell.idle(100) }
    }

    private fun library() {
        h.start()
        tap("tab_Sons")
        if (shell.has("sons_Rythme")) tap("sons_Rythme")
        tap("open_library")
        check(shell.reached(20_000) { shell.has("library_show_t1817kit") }) { "mise en place : le pack n'est pas dans la liste" }
    }

    @Test
    fun oneButtonPutsTheWholeKitOnMyPads() {
        library()
        assertTrue("V2-099 : un bouton met le kit du pack : ${words().filter { "Essai" in it || "kit" in it }}", shell.has("library_kit_t1817kit"))
        tap("library_kit_t1817kit")
        assertTrue(
            "V2-099 : le kit est sur les pads (${h.vm.sampleTask.value}, ${h.vm.notice.value})",
            shell.reached(30_000) { h.vm.sampleTask.value is SampleTask.Idle && h.vm.project.value.drums.lanes[0].sample != null },
        )
        assertTrue("V2-099 : la caisse claire aussi", h.vm.project.value.drums.lanes[2].sample != null)
        assertFalse("V2-099 : la bibliothèque s'est refermée, les pads sont là", shell.has("library_title"))
    }

    /** A sound still being put: the button says so and the library stays open. */
    @Test
    fun aSoundBeingPutIsSaidAndTheLibraryStays() {
        library()
        compose.runOnIdle { h.vm._sampleTask.value = SampleTask.Busy("essai") }
        tap("library_kit_t1817kit")
        assertTrue("V2-099 : la bibliothèque reste ouverte", shell.has("library_title"))
        assertEquals("V2-099 : le refus se lit", 1, words().count { it.startsWith("Un son est encore en train") })
        compose.runOnIdle { h.vm._sampleTask.value = SampleTask.Idle }
    }
}
