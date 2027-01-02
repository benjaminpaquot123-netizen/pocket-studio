package com.pocketstudio.app.remix

import android.app.Application
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.time.Duration

/** Lot P-09: a separated song listened to while the phone keeps the sound, or after another song; a song's whole name. */
@RunWith(RobolectricTestRunner::class)
class P09EcouteTest {
    private class Sink(private val reads: Boolean = true) : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = if (reads || "illisible" !in paths[0]) 7L else 0L
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(0)
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets)
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val audio = shadowOf(app.getSystemService(AudioManager::class.java))

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun song(name: String) = StemSet(File(app.filesDir, "stems/$name"), name, 20.0, 0L, SongInfo(bpm = 120.0, firstBeat = 0.0))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            assertTrue(what, System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    /** S-33-1: « Le téléphone refuse le son à « Écouter » : l'appli me le dit. » */
    @Test
    fun aRefusedSoundIsSaid() {
        NativeEngine.sink = Sink()
        audio.setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_FAILED)
        val vm = RemixViewModel(app)
        vm.playAll(song("un"))
        until("the song never came") { vm.preview.value?.loading == false }
        assertEquals("control: refused", false, vm.preview.value!!.playing)
        val said = "Un appel ou une autre appli utilise le son : réessaie après."
        assertEquals("at « Écouter »", said, ShadowToast.getTextOfLatestToast())
        ShadowToast.reset()
        vm.playAll(song("un"))
        assertEquals("at ▶ again", said, ShadowToast.getTextOfLatestToast())
        vm.stop()
    }

    /** S-33-1: « …passer d'une chanson à l'autre ne relance pas la musique d'une autre appli. » */
    @Test
    fun anotherSongKeepsTheSound() {
        NativeEngine.sink = Sink()
        val vm = RemixViewModel(app)
        vm.playAll(song("un"))
        until("the first song never played") { vm.preview.value?.playing == true }
        vm.playAll(song("deux"))
        until("the second song never played") { vm.preview.value?.let { it.setId == song("deux").id && it.playing } == true }
        assertNull("the other app's music came back in between", audio.lastAbandonedAudioFocusRequest)
        vm.stop()
        assertNotNull("control: given back once stopped", audio.lastAbandonedAudioFocusRequest)
    }

    /** The next song cannot be read: nothing plays any more, so the sound is given back. */
    @Test
    fun aSongThatCannotBeReadGivesTheSoundBack() {
        NativeEngine.sink = Sink(reads = false)
        val vm = RemixViewModel(app)
        vm.playAll(song("un"))
        until("the first song never played") { vm.preview.value?.playing == true }
        vm.playAll(song("illisible"))
        until("the second song never gave up") { vm.preview.value == null }
        assertNotNull("the other app stays silent for nothing", audio.lastAbandonedAudioFocusRequest)
    }

    /** S-72-1: « Un son nommé « Mr. Oizo » ou « v1.2 » garde son nom entier. » (Remix) */
    @Test
    fun aSeparatedSongKeepsItsWholeName() {
        val name = RemixViewModel::class.java.getDeclaredMethod("songName", String::class.java).apply { isAccessible = true }
        val vm = RemixViewModel(app)
        assertEquals(listOf("Mr. Oizo", "v1.2", "v1.2", "Oizo"), listOf("Mr. Oizo", "v1.2", "v1.2.m4a", "Oizo.mp3").map { name.invoke(vm, it) })
    }
}
