package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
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
 * Lot T18-11, the cut screen (« Découper la chanson ») under the app's real bars.
 * V2-020: « Je touche « Annuler » après une coupe : cette coupe est défaite, et « Rétablir » la remet. »
 * V1-110: « Dans « Découper la chanson », je touche le tempo : son panneau s'ouvre aussitôt, sur cet écran. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1811CutTest {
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
        com.pocketstudio.app.export.ExportRun.end(null)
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

    /** « Plus » › « Remix ». */
    private fun remixPage() {
        tap("thumb_more")
        tap("plus_remix")
    }

    private fun cutOpen() {
        val mine = song(MINE, "Boys")
        h.start(simple = true, launchChoice = true, build = { useSong(mine) })
        tap("launch_continue")
        remixPage()
        tap("remix_cut_thumb")
        h.awaitTag("cut_screen")
        tap("cut_auto")
        tap("cut_auto_${com.pocketstudio.model.AutoCut.Bars.ordinal}")
        h.awaitTag("cut_here")
        compose.waitForIdle()
    }

    /** What the project keeps of the cut: its pieces on every sound. */
    private fun kept() = h.vm.project.value.songCuts.stems

    /** A touch on the bars, that never scroll. */
    private fun touch(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    /** V2-020: ↶ of the bar takes the cut back, the cut stays open as it was, ↷ gives the cut again. */
    @Test
    fun undoAtTheThumbTakesTheLastCutBackAndRedoGivesItAgain() {
        cutOpen()
        val usual = said("cut_magnet")
        tap("cut_magnet")
        tap("cut_magnet_2")
        val magnet = said("cut_magnet")
        assertTrue("the magnet is changed: $magnet", magnet != usual)
        val before = kept()
        // The orange line inside a bar: a cut there makes a new piece.
        compose.onNodeWithTag("cut_wave", useUnmergedTree = true).performTouchInput { click(androidx.compose.ui.geometry.Offset(width * 0.43f, height * 0.6f)) }
        compose.mainClock.advanceTimeBy(800)
        tap("cut_here")
        val cut = kept()
        assertTrue("the cut is made: $before", cut.sumOf { it.pieces.size } == before.sumOf { it.pieces.size } + 1)
        touch("thumb_undo")
        assertEquals("« Annuler » takes the cut back", before, kept())
        assertTrue("the cut screen is still open", shown("cut_screen"))
        assertEquals("the magnet stays as it was set", magnet, said("cut_magnet"))
        assertEquals("the song stays in the project", MINE, h.vm.project.value.remix.setId)
        touch("thumb_redo")
        assertEquals("« Rétablir » gives the cut again", cut, kept())
        assertEquals(magnet, said("cut_magnet"))
        touch("thumb_undo")
        assertEquals("and « Annuler » takes it back once more", before, kept())
    }

    /** V2-020: a gesture on the song after the cut is the last one: « Annuler » takes it back first, then the cut. */
    @Test
    fun aTempoChangedAfterTheCutIsTakenBackFirst() {
        cutOpen()
        val before = kept()
        compose.onNodeWithTag("cut_wave", useUnmergedTree = true).performTouchInput { click(androidx.compose.ui.geometry.Offset(width * 0.43f, height * 0.6f)) }
        compose.mainClock.advanceTimeBy(800)
        tap("cut_here")
        val cut = kept()
        val bpm = h.vm.project.value.tempoBpm
        h.vm.session.edit { it.copy(tempoBpm = bpm + 7) }
        compose.mainClock.advanceTimeBy(800)
        touch("thumb_undo")
        assertEquals("the tempo first", bpm, h.vm.project.value.tempoBpm, 0.01)
        assertEquals("the cut still there", cut, kept())
        touch("thumb_undo")
        assertEquals("then the cut", before, kept())
        assertTrue("the cut screen is still open", shown("cut_screen"))
        touch("thumb_redo")
        assertEquals("« Rétablir » gives the cut again", cut, kept())
    }

    /** « Couper ici » at [share] of the curve, or a little further where a piece already starts. */
    private fun cutAt(share: Float) {
        val before = kept()
        for (at in listOf(share, share + 0.04f, share + 0.08f, share + 0.12f)) {
            cutOnceAt(at)
            if (kept() != before) return
        }
    }

    private fun cutOnceAt(share: Float) {
        compose.onNodeWithTag("cut_wave", useUnmergedTree = true).performTouchInput { click(androidx.compose.ui.geometry.Offset(width * share, height * 0.6f)) }
        compose.mainClock.advanceTimeBy(800)
        tap("cut_here")
    }

    private fun tempo(by: Int) {
        h.vm.session.edit { it.copy(tempoBpm = it.tempoBpm + by) }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    /** V2-020: a cut taken back stays so: « Annuler » again, the cut screen closed, never brings it back. */
    @Test
    fun aCutTakenBackDoesNotComeBackOnceTheScreenIsClosed() {
        cutOpen()
        cutAt(0.43f)
        val first = kept()
        cutAt(0.7f)
        assertTrue("a second cut", kept() != first)
        touch("thumb_undo")
        assertEquals("« Annuler » takes the second cut back", first, kept())
        back()
        assertTrue("the cut screen is closed", !shown("cut_screen"))
        touch("thumb_undo")
        assertTrue("« Annuler » never adds a piece", kept().sumOf { it.pieces.size } <= first.sumOf { it.pieces.size })
    }

    /** V2-020: cuts and gestures on the song, one after the other: « Annuler » takes each back from the last to the first, « Rétablir » the other way. */
    @Test
    fun cutsAndTheTempoGoBackOneByOneAndComeAgain() {
        cutOpen()
        val states = mutableListOf(kept() to h.vm.project.value.tempoBpm)
        fun note() { states += kept() to h.vm.project.value.tempoBpm }
        cutAt(0.43f); note()
        tempo(7); note()
        cutAt(0.7f); note()
        tempo(5); note()
        assertEquals("four gestures", 5, states.distinct().size)
        for (i in states.size - 2 downTo 0) {
            touch("thumb_undo")
            assertEquals("« Annuler », back to step $i", states[i], kept() to h.vm.project.value.tempoBpm)
            assertTrue("the cut screen is still open", shown("cut_screen"))
        }
        for (i in 1 until states.size) {
            touch("thumb_redo")
            assertEquals("« Rétablir », on to step $i", states[i], kept() to h.vm.project.value.tempoBpm)
            assertTrue("the cut screen is still open", shown("cut_screen"))
        }
        for (i in states.size - 2 downTo 0) {
            touch("thumb_undo")
            assertEquals("« Annuler » once more, back to step $i", states[i], kept() to h.vm.project.value.tempoBpm)
        }
    }

    /** V2-020: a song of the library cut apart leaves the project alone; its cuts go back by the bar all the same. */
    @Test
    fun aCutOfALibrarySongIsTakenBackAtTheThumbToo() {
        val mine = song(MINE, "Boys")
        song(OTHER, "Autre")
        h.start(simple = true, launchChoice = true, build = { useSong(mine) })
        androidx.lifecycle.ViewModelProvider(com.pocketstudio.app.projects.AppViewModels.of(h.app))[RemixViewModel::class.java].refreshSets()
        tap("launch_continue")
        tap("thumb_more")
        tap("plus_library")
        tap("library_cut_$OTHER")
        h.awaitTag("cut_screen")
        tap("cut_auto")
        tap("cut_auto_${com.pocketstudio.model.AutoCut.Bars.ordinal}")
        h.awaitTag("cut_here")
        // Every step so far goes back: the bar's ↶ is off before the cut.
        repeat(20) { if (h.vm.session.canUndo.value || CutHand.undoIsCut()) touch("thumb_undo") }
        assertTrue("nothing of the project's to take back", !h.vm.session.canUndo.value)
        compose.onNodeWithTag("thumb_undo", useUnmergedTree = true).assertIsNotEnabled()
        fun pieces() = CutHand.open!!.model.pieces.size
        val before = pieces()
        cutOnceAt(0.43f)
        assertEquals("the cut is made", before + 1, pieces())
        compose.onNodeWithTag("thumb_undo", useUnmergedTree = true).assertIsEnabled()
        touch("thumb_undo")
        assertEquals("« Annuler » takes the cut back", before, pieces())
        compose.onNodeWithTag("thumb_redo", useUnmergedTree = true).assertIsEnabled()
        touch("thumb_redo")
        assertEquals("« Rétablir » gives the cut again", before + 1, pieces())
        touch("thumb_undo")
        assertEquals("and « Annuler » takes it back once more", before, pieces())
        assertTrue("the cut screen is still open", shown("cut_screen"))
    }

    /** V2-028: the files being made are said at the top of the cut screen too, whose top bar is away. */
    @Test
    fun theFilesBeingMadeAreSaidOverTheCut() {
        cutOpen()
        com.pocketstudio.app.export.ExportRun.begin(h.app, "Mon morceau") {}
        com.pocketstudio.app.export.ExportRun.progress(0.4f, null)
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        assertTrue("a sign over the cut", shown("top_export"))
        assertTrue("it says how far: ${said("top_export")}", "40" in said("top_export"))
        com.pocketstudio.app.export.ExportRun.end(null)
        compose.waitForIdle()
        assertTrue("gone once the files are made", !shown("top_export"))
    }

    /** V1-110: the tempo's sheet opens over the cut, at once. */
    @Test
    fun theTempoSheetOpensOverTheCut() {
        cutOpen()
        touch("thumb_tempo")
        assertTrue("the tempo's sheet is there", shown("tempo_sheet"))
        assertTrue("over the cut, still open", shown("cut_screen"))
    }

    private fun said(tag: String): String {
        val out = StringBuilder()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text).orEmpty().forEach { out.append(it.text).append(' ') }
            n.config.getOrNull(SemanticsProperties.StateDescription)?.let { out.append(it).append(' ') }
            n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().forEach { out.append(it).append(' ') }
            n.children.forEach(::walk)
        }
        walk(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode())
        return out.toString()
    }

    private companion object {
        const val MINE = "song-mine"
        const val OTHER = "song-other"
        const val FRAMES = 48_000L * 20
    }
}
