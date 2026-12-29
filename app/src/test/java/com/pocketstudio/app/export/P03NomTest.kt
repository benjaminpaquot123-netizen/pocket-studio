package com.pocketstudio.app.export

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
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
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lot P-03, M-06-1 to M-06-8: the name typed in « Partager », when the share or the video does not end well.
 * The app's own ViewModels run on the real sheet; the engine's render is held by the test.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P03NomTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var rendering = CountDownLatch(1)
    private var letGo = CountDownLatch(1)
    private var result = ExportResult.Cancelled
    private val video by lazy { VideoExportViewModel(app) }
    private var vm: RhythmViewModel? = null
    private var shown by mutableStateOf(true)
    private var film by mutableStateOf(false)
    private var closing: () -> Unit = {}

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
        vm?.cancelExport()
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
        val id = "p03-${System.nanoTime()}"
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
            if (shown) ShareSheetRoute(vm, SharePrefs(app), close = { closing(); shown = false }, toStructure = {}, toMixer = null, otherExports = {}, video = video, page = page)
            if (film) com.pocketstudio.app.export.video.VideoExportRoute(vm) { film = false }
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

    private fun goShare() {
        compose.onNodeWithTag("share_go").performClick()
        idle()
    }

    private fun shareIt() {
        goShare()
        waitUntil("the share never rendered") { rendering.count == 0L }
        idle()
    }

    /** The share's render is let go: with [result] it fails. */
    private fun shareOver(vm: RhythmViewModel) {
        letGo.countDown()
        waitUntil("the share never stopped") { !vm.exportBusy }
        idle()
        compose.waitForIdle()
    }

    /** M-06-1: « Vidéo », then its window closed without making one. */
    @Test
    fun theVideoClosedWithoutMakingItKeepsTheOldName() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        film = true
        compose.waitForIdle()
        compose.onNodeWithTag("video_create").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("video_close").performClick()
        compose.waitForIdle()
        assertFalse(film)
        assertEquals("Mon projet 1", vm.project.value.name)
        assertFalse("nothing to undo", vm.session.canUndo.value)
        shown = true
        nameShown("Mon tube")
    }

    /** M-06-1: a video made (its window closed after) keeps the name it bears. */
    @Test
    fun control_aVideoMadeThenClosedKeepsTheName() {
        val vm = open()
        toTheVideo(vm, "Mon tube")
        made(vm)
        film = true
        compose.waitForIdle()
        compose.onNodeWithTag("video_close").performClick()
        compose.waitForIdle()
        assertEquals("Mon tube", vm.project.value.name)
    }

    /** M-06-2: the app writes something on its own everywhere in the history: no gesture of the person's. */
    @Test
    fun anAutomaticWriteIsNoRetouch() {
        val vm = open()
        vm.setTempo(91.0)
        toTheVideo(vm, "Mon tube")
        vm.session.editEverywhere { it.copy(padLive = it.padLive.copy(page = 1)) }
        makeIt(vm)
        video.cancel()
        over(vm)
        assertEquals("Mon projet 1", vm.project.value.name)
    }

    /** M-06-2: an edit undone then another one made is a retouch, though the history is as deep as before. */
    @Test
    fun control_anEditUndoneThenAnotherIsARetouch() {
        val vm = open()
        vm.setTempo(91.0)
        toTheVideo(vm, "Mon tube")
        vm.undo()
        idle()
        vm.setTempo(97.0)
        idle()
        makeIt(vm)
        video.cancel()
        over(vm)
        assertEquals("Mon tube", vm.project.value.name)
    }

    /** M-06-3: « Mon tube » was a name chosen by hand once: « Annuler » finds it again. */
    @Test
    fun aNameChosenByHandIsNeverReplaced() {
        val vm = open("Autre")
        vm.renameProject("Mon tube")
        idle(1_000)
        vm.renameProject("Mon projet 1")
        idle(1_000)
        show(vm, page = true)
        type("Mon tube")
        shareIt()
        result = ExportResult.IoError
        shareOver(vm)
        assertEquals("the share failed: the old name", "Mon projet 1", vm.project.value.name)
        vm.undo()
        assertEquals("the name chosen by hand", "Mon tube", vm.project.value.name)
        vm.undo()
        assertEquals("Autre", vm.project.value.name)
        vm.redo()
        assertEquals("Mon tube", vm.project.value.name)
        vm.redo()
        assertEquals("Mon projet 1", vm.project.value.name)
    }

    /** M-06-2: renamed by hand first, then a share that fails, the app writing on its own meanwhile: the name comes back. */
    @Test
    fun anAutomaticWriteDuringAShareGivesTheHandGivenNameBack() {
        val vm = open("Autre")
        vm.renameProject("Mon projet 1")
        idle(1_000)
        show(vm, page = true)
        type("Mon tube")
        shareIt()
        vm.session.editEverywhere { it.copy(padLive = it.padLive.copy(page = 1)) }
        result = ExportResult.IoError
        shareOver(vm)
        assertEquals("Mon projet 1", vm.project.value.name)
        vm.undo()
        assertEquals("Autre", vm.project.value.name)
    }

    /** M-06-3: the same, the project's very first name being the one shared. */
    @Test
    fun anAutomaticWriteNeverTakesTheFirstNameEither() {
        val vm = open("Mon tube")
        vm.renameProject("Mon projet 1")
        idle(1_000)
        show(vm, page = true)
        type("Mon tube")
        shareIt()
        vm.session.editEverywhere { it.copy(padLive = it.padLive.copy(page = 1)) }
        result = ExportResult.IoError
        shareOver(vm)
        assertEquals("Mon projet 1", vm.project.value.name)
        vm.undo()
        assertEquals("the name chosen by hand", "Mon tube", vm.project.value.name)
    }

    /** M-06-5: the share never started: the song keeps its real name, said on the sheet, and nothing waits for a later share. */
    @Test
    fun aShareThatNeverStartedShowsTheRealName() {
        val vm = open()
        show(vm, page = false)
        type("Mon tube")
        NativeEngine.sink = null
        goShare()
        assertTrue(vm.export.value.error != null)
        vm.dismissShare()
        assertEquals("Mon projet 1", vm.project.value.name)
        shown = true
        nameShown("Mon tube")
        compose.onNodeWithTag("share_renames", useUnmergedTree = true).performScrollTo().assertTextContains("Mon projet 1", substring = true)
        // A later share without a name, cancelled, brings nothing old back.
        type("Autre titre")
        NativeEngine.sink = Held()
        vm.shareSong()
        waitUntil("the share never rendered") { rendering.count == 0L }
        idle()
        vm.cancelExport()
        nameShown("Autre titre")
    }

    /** M-06-6: a slow phone, more than 300 ms between the rename and the share: still one rename, part of the share. */
    @Test
    fun aSlowPhoneRenamesOnceToo() {
        val vm = open()
        closing = { Thread.sleep(400) }
        show(vm, page = false)
        type("Mon tube")
        shareIt()
        assertEquals("Mon tube", vm.project.value.name)
        assertFalse("no step of its own", vm.session.canUndo.value)
        vm.cancelExport()
        assertEquals("Mon projet 1", vm.project.value.name)
    }

    /** M-06-6: « Partager » touched twice in a row. */
    @Test
    fun touchedTwiceRenamesOnce() {
        val vm = open()
        show(vm, page = true)
        type("Mon tube")
        // Two touches before the share has begun to show.
        compose.runOnIdle { }
        compose.onNodeWithTag("share_go").performClick()
        compose.onNodeWithTag("share_go").performClick()
        waitUntil("the share never rendered") { rendering.count == 0L }
        idle()
        assertEquals("Mon tube", vm.project.value.name)
        assertFalse(vm.session.canUndo.value)
        vm.cancelExport()
        assertEquals("Mon projet 1", vm.project.value.name)
        nameShown("Mon tube")
    }

    /** M-06-7: a name the project did not take is handed back after a failure. */
    @Test
    fun aShareThatFailedLeavesTheNameTyped() {
        val vm = open("Ma chanson")
        show(vm, page = false)
        type("Mon tube")
        shareIt()
        result = ExportResult.IoError
        shareOver(vm)
        assertTrue(vm.export.value.error != null)
        vm.dismissShare()
        shown = true
        nameShown("Mon tube")
        assertEquals("Ma chanson", vm.project.value.name)
    }

    /** M-06-8: while it runs, the back gesture does what « Annuler » does. */
    @Test
    fun theBackGestureCancelsTheShare() {
        val vm = open()
        var said = 0
        compose.setContent {
            PocketStudioTheme { ShareProgressDialog(com.pocketstudio.app.rhythm.ExportUi(running = true, sharing = true), cancel = { said += 1 }, dismiss = { said += 100 }) }
        }
        compose.waitForIdle()
        @Suppress("DEPRECATION")
        (ShadowDialog.getLatestDialog() as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed()
        compose.waitForIdle()
        assertEquals(1, said)
        assertEquals("Mon projet 1", vm.project.value.name)
    }
}
