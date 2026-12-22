package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.AppViewModels
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * CHERCHE-18, zone remix: a library song's cut is left open, the user goes home and comes back; then the project's
 * own « Découper la chanson ». The whole app, by its buttons.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h860dp")
class Cherche18RemixChansonAPartTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    /** The songs' stems are read (20 s each); nothing sounds. */
    private class Sink : CommandSink {
        private var next = 1L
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
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = FRAMES
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray((minOf(count, FRAMES - start).coerceAtLeast(0) * 2).toInt()) { 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        @Synchronized override fun stemsStretched(handle: Long, ratio: Double): Long = next++
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @Before
    fun appViewModels() {
        NativeEngine.sink = Sink()
        h.appViewModelsOfThisTest()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        StemStore.dirFor(h.app, OTHER).parentFile?.deleteRecursively()
        File(h.app.filesDir, "stems-pinned.txt").delete()
    }

    private fun song(id: String, name: String): StemSet {
        val dir = StemStore.dirFor(h.app, id).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, name, 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        h.awaitTag(tag)
        closeNotice()
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    /** A message of the app standing over the thumb row is closed with its own cross first. */
    private fun closeNotice() {
        if (!shown("notice_close")) return
        compose.onNodeWithTag("notice_close", useUnmergedTree = true).performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /** The song the cut screen names under its title (« Nom · 0:20 »). */
    private fun songBeingCut(): String {
        h.awaitTag("cut_screen")
        return compose.onAllNodes(hasText(" · 0:20", substring = true) and hasAnyAncestor(hasTestTag("cut_screen")), useUnmergedTree = true)
            .fetchSemanticsNodes().first().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString("") { it.text }.substringBefore(" · ")
    }

    /** « Plus » › « Remix »: the Remix page, or the cut still open on it. */
    private fun remixPage() {
        tap("thumb_more")
        tap("plus_remix")
    }

    /** The project plays « Boys »; « Nuit » is only on the phone: « Bibliothèque de sons » › « Découper « Nuit » ». */
    private fun cutTheOtherSong() {
        val mine = song(MINE, "Boys")
        song(OTHER, "Nuit")
        h.start(simple = true, launchChoice = true, build = { useSong(mine) })
        ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java].refreshSets()
        tap("launch_continue")
        remixPage()
        h.awaitTag("remix_cut_thumb")
        tap("remix_cut_thumb")
        assertEquals("before anything else, the page cuts the project's song", "Boys", songBeingCut())
        back()
        tap("thumb_more")
        tap("plus_library")
        tap("library_cut_$OTHER")
        assertEquals("« Découper « Nuit » »", "Nuit", songBeingCut())
    }

    /** « Plus » › « Accueil », « Continuer » on the same project, « Plus » › « Remix »: the Remix page, as promised. */
    private fun homeAndBackOnTheRemixPage() {
        tap("thumb_more")
        tap("plus_home")
        tap("launch_continue")
        remixPage()
        assertEquals("the project still plays its own song", MINE, h.vm.project.value.remix.setId)
        assertTrue("the cut left before going home is still open", !shown("cut_screen"))
        h.awaitTag("remix_cut_thumb")
    }

    /** The cut of the project's own song left open, then « Accueil »: the Remix comes back on its page. */
    @Test
    fun theProjectsCutIsNotStillOpenAfterHome() {
        val mine = song(MINE, "Boys")
        h.start(simple = true, launchChoice = true, build = { useSong(mine) })
        tap("launch_continue")
        remixPage()
        tap("remix_cut_thumb")
        assertEquals("Boys", songBeingCut())
        homeAndBackOnTheRemixPage()
    }

    /** The cut of another song left open: after « Accueil », « Découper la chanson » is the project's song again. */
    @Test
    fun anotherSongsCutIsNotStillOpenAfterHome() {
        cutTheOtherSong()
        homeAndBackOnTheRemixPage()
        tap("remix_cut_thumb")
        assertEquals("« Découper la chanson » on the page of a project that plays « Boys »", "Boys", songBeingCut())
    }

    /** The same walk, the cut closed with « Retour » first. */
    @Test
    fun control_closedFirstTheRemixPageCutsTheProjectsSong() {
        cutTheOtherSong()
        back()
        assertTrue("« Retour » closed the cut", !shown("cut_screen"))
        homeAndBackOnTheRemixPage()
        tap("remix_cut_thumb")
        assertEquals("Boys", songBeingCut())
    }

    private companion object {
        const val MINE = "song-mine"
        const val OTHER = "song-other"
        const val FRAMES = 48_000L * 20
    }
}
