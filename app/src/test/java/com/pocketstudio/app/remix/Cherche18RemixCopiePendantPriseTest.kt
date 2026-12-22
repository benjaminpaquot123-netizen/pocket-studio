package com.pocketstudio.app.remix

import android.os.Looper
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone remix (recording): the open song copied, or sent as a .zip, from « Mes projets » while a voice records. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixCopiePendantPriseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val store get() = ProjectStore(File(h.app.filesDir, "projects"))

    @Before
    fun appViewModels() = h.appViewModelsOfThisTest()

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) { since = SystemClock.uptimeMillis(); ended = -1L }
            else {
                if (ended < 0 && since >= 0) ended = frames()
                since = -1L
            }
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            preroll = prerollFrames
            return 7L
        }
        override fun micStatus(handle: Long): FloatArray = when {
            ended >= 0 -> floatArrayOf(2f, ended.toFloat(), 0.01f)
            since < 0 -> floatArrayOf(0f, 0f, 0f)
            else -> floatArrayOf(1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (i < preroll) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        private companion object {
            const val CMD_SET_TRANSPORT = 5
        }
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun tag(name: String) {
        h.awaitTag(name)
        compose.onNodeWithTag(name).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** A voice of a few seconds: stopped first ([finished]) or still recording, then [choice] in the menu of the open song's card. */
    private fun sungThen(finished: Boolean, choice: String) {
        NativeEngine.sink = MicEngine()
        h.start { setTempo(120.0); toggleStep(0); addAudioTrack() }
        val vm = h.vm
        val track = vm.project.value.audioTracks.last().id
        vm.recordAudio(track)
        until("the voice never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 4f }
        if (finished) {
            vm.stopAudioRecording()
            until("the take was never written") { !vm.takeSaving.value && vm.project.value.audioTracks.last().clip != null }
        }
        tag("tab_Plus")
        tag("plus_projects")
        tag("project_menu_${vm.projectId}")
        if (!finished) assertTrue("the voice still records under the menu", vm.audioRecording.value != null)
        compose.onNode(hasText(choice)).performClick()
        compose.waitForIdle()
    }

    /** The voice of the song named by [id] on the disk: its clip, with its file there. */
    private fun assertVoice(what: String, id: String) {
        val tracks: List<AudioTrack> = store.load(id)!!.audioTracks
        val clip = tracks.lastOrNull()?.clip
        assertNotNull("$what: its audio track plays the voice (tracks: ${tracks.map { it.name to it.clip?.file }})", clip)
        assertTrue("$what: the voice's file is there", File(h.app.filesDir, "projects/$id/samples/${clip!!.file}").isFile)
    }

    private fun copied(finished: Boolean) {
        sungThen(finished, "Dupliquer")
        val catalog = projectCatalog(h.app)
        until("the copy never came") { catalog.list().size == 2 }
        assertVoice("the copy", catalog.list().first { it.id != h.vm.projectId }.id)
    }

    private fun zipped(finished: Boolean) {
        val shared = File(h.app.cacheDir, ".")
        fun zip() = shared.walkTopDown().firstOrNull { it.name.endsWith(".pocketstudio.zip") }
        zip()?.delete()
        sungThen(finished, "Partager le morceau (.zip)")
        // Written whole: its size does not move any more.
        var size = -1L
        var steady = 0
        until("the .zip never came") {
            val now = zip()?.length() ?: 0L
            steady = if (now > 0 && now == size) steady + 1 else 0
            size = now
            steady > 50
        }
        val id = projectCatalog(h.app).importZip(zip()!!.inputStream()).id
        assertVoice("the .zip opened again", id)
    }

    @Test
    fun theSongCopiedWhileTheVoiceRecordsHasTheVoice() = copied(finished = false)

    @Test
    fun theZipMadeWhileTheVoiceRecordsHasTheVoice() = zipped(finished = false)

    @Test
    fun control_theSongCopiedAfterTheTakeHasTheVoice() = copied(finished = true)

    @Test
    fun control_theZipMadeAfterTheTakeHasTheVoice() = zipped(finished = true)

    /** The copy leaves the take going: it lands on the open song when it stops. */
    @Test
    fun control_theOpenSongKeepsTheVoice() {
        sungThen(false, "Dupliquer")
        until("the copy never came") { projectCatalog(h.app).list().size == 2 }
        h.vm.stopAudioRecording()
        until("the take never came") { !h.vm.takeSaving.value && h.vm.project.value.audioTracks.last().clip != null }
        kotlinx.coroutines.runBlocking { h.vm.flushNow() }
        assertVoice("the open song", h.vm.projectId)
    }
}
