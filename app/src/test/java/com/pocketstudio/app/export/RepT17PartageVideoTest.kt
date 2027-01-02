package com.pocketstudio.app.export

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.video.VideoExportViewModel
import com.pocketstudio.app.projects.CurrentProject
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

/** Lot REP-T17-PARTAGE: the video's file name, and the name a video gives to the song. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepT17PartageVideoTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Volatile private var rendered: String? = null

    /** Keeps the path of the sound the video asks for, and renders nothing. */
    private inner class Paths : CommandSink {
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
            rendered = path
            return ExportResult.Cancelled
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun french() { I18n.lang = Lang.FR }

    @After
    fun end() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
        I18n.lang = Lang.FR
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(name: String): RhythmViewModel {
        val id = "rep-t17-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = name, song = listOf(SongPart(0))))
        CurrentProject.set(app, id)
        NativeEngine.sink = Paths()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == name }
        return vm
    }

    private fun videoNameOf(project: String): String {
        val vm = open(project)
        val video = VideoExportViewModel(app)
        video.start(vm)
        waitUntil("the video never asked for its sound") { rendered != null }
        waitUntil("the video never stopped") { !video.state.value.running }
        return File(rendered!!).nameWithoutExtension
    }

    // T17-148: an Arabic name stays Arabic: no « video » in the middle of it.
    @Test
    fun anArabicSongsVideoHasNoLatinWordInItsName() {
        val name = videoNameOf("ليلة في المدينة")
        assertTrue(name, name.startsWith("ليلة-في-المدينة-"))
        assertFalse(name, name.any { it in 'a'..'z' || it in 'A'..'Z' })
    }

    // T17-148: one Latin word in it does not bring « video » back.
    @Test
    fun aNameInTwoScriptsTakesNoVideoMark() {
        val name = videoNameOf("ليلة remix")
        assertTrue(name, name.startsWith("ليلة-remix-"))
        assertFalse(name, "video" in name)
    }

    // T17-148: a name in Latin letters keeps its « -video » (the sound and the video of one song stay told apart).
    @Test
    fun aLatinNameKeepsItsVideoMark() {
        val name = videoNameOf("Mon tube")
        assertTrue(name, name.startsWith("Mon-tube-video-"))
    }

    private fun sheet(vm: RhythmViewModel, video: () -> Unit) {
        compose.setContent {
            PocketStudioTheme { ShareSheetRoute(vm, SharePrefs(app), close = {}, toStructure = {}, toMixer = null, otherExports = {}, video = video) }
        }
        compose.waitForIdle()
    }

    // T12-81-SUITE: the name a video gives to the song is no undo step, as the sound's.
    @Test
    fun aNameGivenByAVideoLeavesUndoUnlit() {
        val vm = open("Mon projet 1")
        var asked = 0
        sheet(vm) { asked++ }
        compose.onNodeWithTag("share_name").performTextReplacement("Mon tube")
        compose.waitForIdle()
        compose.onNodeWithTag("share_video").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, asked)
        assertEquals("Mon tube", vm.project.value.name)
        assertFalse("the video lights no « Annuler »", vm.session.canUndo.value)
    }

    // T12-81-SUITE: « renomme » switched off, the video leaves the song's name alone.
    @Test
    fun theSwitchOffKeepsTheSongsName() {
        val vm = open("Mon projet 1")
        sheet(vm) {}
        compose.onNodeWithTag("share_name").performTextReplacement("Mon tube")
        compose.waitForIdle()
        compose.onNodeWithTag("share_rename_project").performScrollTo().performClick()
        compose.onNodeWithTag("share_rename_project").assertIsOff()
        compose.onNodeWithTag("share_video").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("Mon projet 1", vm.project.value.name)
        assertFalse(vm.session.canUndo.value)
    }
}
