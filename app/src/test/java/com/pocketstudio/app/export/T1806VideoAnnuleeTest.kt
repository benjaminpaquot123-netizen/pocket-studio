package com.pocketstudio.app.export

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.video.VideoExportViewModel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lot T18-06, V2-041 by the video: « Je tape un nom, je passe à la vidéo puis je l'annule : le morceau garde son
 * ancien nom. » The video's own ViewModel runs, its render held by the test.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class T1806VideoAnnuleeTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var rendering = CountDownLatch(1)
    private var letGo = CountDownLatch(1)
    private var result = ExportResult.Cancelled
    private val video by lazy { VideoExportViewModel(app) }
    private var vm: RhythmViewModel? = null
    private var shown by mutableStateOf(true)

    /** The engine as far as a share needs it: its render waits until the test lets it go. */
    private inner class Held : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            File(path).writeText("half a song")
            rendering.countDown()
            letGo.await(60, TimeUnit.SECONDS)
            return result
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun french() { I18n.lang = Lang.FR }

    @After
    fun end() {
        video.cancel()
        letGo.countDown()
        vm?.let { v -> waitUntil("the share never stopped") { !v.exportBusy } }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
        I18n.lang = Lang.FR
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(name: String = "Mon projet 1"): RhythmViewModel {
        val id = "t1806-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = name, song = listOf(SongPart(0))))
        CurrentProject.set(app, id)
        NativeEngine.sink = Held()
        return RhythmViewModel(app).also { v ->
            vm = v
            waitUntil("the project never opened") { v.project.value.name == name }
        }
    }

    /** « Partager », as a sheet (closed by the share) or as the Mode simple's page. */
    private fun show(vm: RhythmViewModel, page: Boolean, video: () -> Unit = {}) = compose.setContent {
        PocketStudioTheme {
            if (shown) ShareSheetRoute(vm, SharePrefs(app), close = { shown = false }, toStructure = {}, toMixer = null, otherExports = {}, video = video, page = page)
        }
    }

    private fun type(name: String) {
        compose.onNodeWithTag("share_name").performTextReplacement(name)
        compose.waitForIdle()
    }

    private fun toTheVideo(vm: RhythmViewModel, name: String) {
        show(vm, page = false)
        type(name)
        compose.onNodeWithTag("share_video").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(name, vm.project.value.name)
    }

    private fun makeIt(vm: RhythmViewModel) {
        rendering = CountDownLatch(1)
        letGo = CountDownLatch(1)
        video.start(vm)
        waitUntil("the video never rendered: ${video.state.value.error}") { rendering.count == 0L }
        idle()
    }

    private fun over(vm: RhythmViewModel) {
        letGo.countDown()
        waitUntil("the video never stopped") { !vm.videoBusy && ExportRun.state.value == null }
        idle()
    }

    /** A video made, as far as the rest of the app sees it (no H.264 encoder here). */
    private fun made(vm: RhythmViewModel) {
        vm.videoBusy = true
        ExportRun.begin(app, "Vidéo") {}
        idle()
        vm.videoBusy = false
        ExportRun.end("Vidéo prête : touche pour la partager.")
        idle()
    }

    private fun nameShown(name: String) {
        compose.waitForIdle()
        compose.onNodeWithTag("share_name").assertTextContains(name)
    }

    @Test
    fun aVideoCancelledGivesTheSongItsNameBack() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        makeIt(vm)
        video.cancel()
        over(vm)
        assertEquals("Mon projet 1", vm.project.value.name)
        assertFalse("nothing to undo", vm.session.canUndo.value)
        shown = true
        nameShown("Mon tube")
    }

    /** « Annuler » in the notification takes another way than the sheet's. */
    @Test
    fun cancelledFromTheNotificationToo() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        makeIt(vm)
        ExportRun.cancelNow()
        over(vm)
        assertEquals("Mon projet 1", vm.project.value.name)
    }

    /** It failed, « Réessayer », then « Annuler »: still the same video. */
    @Test
    fun cancelledAtTheSecondTry() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        result = ExportResult.IoError
        makeIt(vm)
        over(vm)
        assertTrue(video.state.value.error != null)
        assertEquals("Mon tube", vm.project.value.name)
        result = ExportResult.Cancelled
        makeIt(vm)
        video.cancel()
        over(vm)
        assertEquals("Mon projet 1", vm.project.value.name)
    }

    @Test
    fun control_aVideoMadeKeepsTheNameEvenWhenTheNextIsCancelled() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        made(vm)
        makeIt(vm)
        video.cancel()
        over(vm)
        assertEquals("Mon tube", vm.project.value.name)
    }

    /** The video given up without making it, the song worked on: a video of later has nothing to give back. */
    @Test
    fun control_aVideoOfLaterGivesNothingBack() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        vm.setTempo(91.0)
        makeIt(vm)
        video.cancel()
        over(vm)
        assertEquals("Mon tube", vm.project.value.name)
    }
}
