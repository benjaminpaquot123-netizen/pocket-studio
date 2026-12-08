package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot C03, CMA-13: on « Découper », « Annuler » took the song's import away with the cuts (they were written into the
 * import's own undo step). Acceptance: when I undo on Découper, only my last setting of the piece is undone, not the
 * song's import.
 */
@RunWith(RobolectricTestRunner::class)
class CutUndoKeepsSongTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun noEngine() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun span(start: Long, end: Long) = SongCuts("s1", listOf(StemCuts(3, span = CutPiece(start, end))))

    @Test
    fun undoOnTheCutScreenUndoesTheLastPieceSettingNotTheImport() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        // The song's import: one undo step of its own.
        vm.session.edit { it.copy(remix = Remix("s1", "Boys")) }
        // The cut screen opens: « Un bout » placed on its own, then moved twice by the finger.
        vm.stemBoard.saveCuts(span(0, 96_000))
        vm.stemBoard.saveCuts(span(48_000, 144_000))
        val cutsBefore = vm.cutsBack.value
        vm.stemBoard.saveCuts(span(96_000, 192_000))
        vm.undo()
        assertEquals("the song is still in the project", "s1", vm.project.value.remix.setId)
        assertEquals("only the last setting of the piece came off", span(48_000, 144_000), vm.project.value.songCuts)
        assertTrue("the cut screen is told to read the piece again", vm.cutsBack.value != cutsBefore)
        vm.redo()
        assertEquals(span(96_000, 192_000), vm.project.value.songCuts)
    }

    @Test
    fun aPiecePlacedOnItsOwnIsNoUndoStep() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(remix = Remix("s1", "Boys")) }
        vm.stemBoard.saveCuts(span(0, 96_000))
        // The first « Annuler » after opening the cut screen undoes the import itself (the piece placed alone goes with it).
        vm.undo()
        assertEquals(null, vm.project.value.remix.setId)
    }
}
