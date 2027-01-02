package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Lot P-05, C18-rythme-302: the track made from a song's bass or voice is named in the app's language. */
@RunWith(RobolectricTestRunner::class)
class P05TrackNameTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM: a kick each half second, a bass holding one note for its first [bassSeconds]. */
    private class Sink(val bassSeconds: Double = 2.0) : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(frames.toInt() * 2) { 0.1f }
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val t = (start + i / 2) / 48_000.0
                when (stem) {
                    0 -> (t % 0.5).let { u -> (0.8 * sin(2 * PI * 55 * u) * exp(-14 * u)).toFloat() }
                    1 -> if (t < bassSeconds) (0.5 * sin(2 * PI * 55 * t)).toFloat() else 0f
                    else -> (0.3 * sin(2 * PI * 220 * t)).toFloat()
                }
            }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "p05-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel, name: String) {
        val dir = StemStore.dirFor(app, "p05-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, name, 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil({ "the stems never loaded" }) { vm.stemOverview.value != null }
    }

    /** The name of the track « en notes » makes from [song], as saved and read again. */
    private fun trackOf(song: String, voice: Boolean = false): String {
        val vm = open(Project(tempoBpm = 120.0, scenes = listOf(Scene("A")), scene = 0, song = listOf(SongPart(0))).sanitized())
        withSong(vm, song)
        val before = vm.project.value.tracks.size
        if (voice) vm.voiceToNotes() else vm.bassToNotes(false)
        waitUntil({ "no track: ${vm.sampleTask.value} ${vm.notice.value}" }) { vm.project.value.tracks.size > before }
        return ProjectJson.decode(ProjectJson.encode(vm.project.value)).sanitized().tracks.last().name
    }

    @Test
    fun theTrackOfTheBassInNotesIsTranslated() {
        I18n.lang = Lang.EN
        assertEquals("${tr("Basse")} · Ma chanson", DefaultNames.shown(trackOf("Ma chanson")))
    }

    @Test
    fun theTrackOfTheVoiceInNotesIsTranslated() {
        I18n.lang = Lang.EN
        assertEquals("${tr("Voix")} · Ma chanson", DefaultNames.shown(trackOf("Ma chanson", voice = true)))
    }

    @Test
    fun theTrackOfALongSongIsTranslatedToo() {
        I18n.lang = Lang.EN
        val shown = DefaultNames.shown(trackOf("Ma très longue chanson de l'été"))
        assertTrue(shown, shown.startsWith("${tr("Basse")} · Ma très"))
    }

    @Test
    fun control_theTrackReadsInFrench() = assertEquals("Basse · Ma chanson", DefaultNames.shown(trackOf("Ma chanson")))

    /** A track the user named stays as typed, even with the app's own words. */
    @Test
    fun control_aTrackTheUserNamedStaysAsTyped() {
        I18n.lang = Lang.EN
        listOf("Basse · live", "Voix · Ma chanson", "Basse live").forEach { assertEquals(it, DefaultNames.shown(it)) }
    }

    @Test
    fun control_theSameNameOnAPadIsTranslated() {
        I18n.lang = Lang.EN
        assertEquals("${tr("Basse")} · Ma chanson", DefaultNames.shownOnPad("Basse · Ma chanson"))
    }
}
