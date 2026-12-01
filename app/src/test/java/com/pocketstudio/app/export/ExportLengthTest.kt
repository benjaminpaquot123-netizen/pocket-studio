package com.pocketstudio.app.export

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ExportFade
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.partSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import android.os.Looper
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Report 0.22.1-7 (first export 306 s, then 13 s) and R56 (a part removed, the export three times
 * too long): the length « Exporter » renders is the one the song (or the loop) has now, the same
 * export after export, and a chosen part or selection follows the song's edits.
 */
@RunWith(RobolectricTestRunner::class)
class ExportLengthTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A fresh project with three filled scenes A, B, C and the song A B C. */
    private fun vmWithSong(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(0, 4)
        vm.duplicateScene()
        vm.toggleHit(0, 8)
        vm.selectScene(0)
        listOf(0, 1, 2).forEach(vm::addSongPart)
        return vm
    }

    private fun RhythmViewModel.partFrames(i: Int): Long = project.value.let { p ->
        Math.round(p.partSteps(p.song[i]) * 15.0 / p.tempoBpm * OfflineExport.SAMPLE_RATE)
    }

    private fun RhythmViewModel.startOf(i: Int): Long = (0 until i).sumOf { partFrames(it) }

    /** The card's settings once the screens have them (the main looper run). */
    private fun RhythmViewModel.card() = shadowOf(Looper.getMainLooper()).idle().let { export.value }

    private fun RhythmViewModel.choosePart(i: Int?) = setExportOptions(card().pro.copy(part = i))

    @Test
    fun threeExportsInARowOfTheSameSongHaveTheSameRightLength() {
        val vm = vmWithSong()
        val song = ExportSpan.songFrames(vm.project.value)
        assertEquals((0..2).sumOf { vm.partFrames(it) }, song)
        val spans = List(3) { vm.nextExportSpan() }
        spans.forEach { assertEquals(song, it.frames); assertEquals(0L, it.rangeStart) }
        assertEquals(1, spans.toSet().size)
        // The loop, chosen once, stays the loop export after export (never the song again).
        vm.setExportWhat(ExportWhat.Loop)
        val p = vm.project.value
        val loop = OfflineExport.framesFor(vm.card().bars, p.tempoBpm, p.beatsPerBar)
        List(3) { vm.nextExportSpan() }.forEach { assertEquals(loop, it.frames) }
        // « Annuler » (no export running here) keeps the choice and the length.
        vm.cancelExport()
        assertEquals(loop, vm.nextExportSpan().frames)
    }

    @Test
    fun aPartRemovedTheSongExportLastsWhatTheRemainingPartsLast() {
        val vm = vmWithSong()
        val three = vm.nextExportSpan().frames
        vm.removeSongPart(1)
        assertEquals(2, vm.project.value.song.size)
        val two = vm.nextExportSpan()
        assertEquals(vm.partFrames(0) + vm.partFrames(1), two.frames)
        assertTrue(two.frames < three)
        // Its fade (when one is chosen) fits the song left, half of it at most.
        vm.setExportFade(ExportFade.entries.last())
        val faded = vm.nextExportSpan()
        assertEquals(two.frames, faded.frames)
        assertTrue(faded.fadeFrames in 1..two.frames / 2)
        assertEquals(0L, faded.tailFrames)
    }

    @Test
    fun theChosenPartFollowsARemovalBeforeIt() {
        val vm = vmWithSong()
        vm.choosePart(1)  // B
        vm.removeSongPart(0)  // A gone: B is now the first part
        assertEquals(0, vm.card().pro.part)
        val span = vm.nextExportSpan()
        assertEquals(0L, span.rangeStart)
        assertEquals(vm.partFrames(0), span.frames)
    }

    @Test
    fun theChosenPartRemovedTheWholeSongIsExported() {
        val vm = vmWithSong()
        vm.choosePart(2)  // C
        vm.removeSongPart(2)
        assertNull(vm.card().pro.part)
        val span = vm.nextExportSpan()
        assertEquals(0L, span.rangeStart)
        assertEquals(vm.partFrames(0) + vm.partFrames(1), span.frames)
    }

    @Test
    fun theChosenPartFollowsAnInsertADuplicateAndAMove() {
        val vm = vmWithSong()
        vm.choosePart(1)  // B, at 1
        vm.insertSongPart(0, 2)  // C A B C: B at 2
        assertEquals(2, vm.card().pro.part)
        vm.duplicateSongPart(0)  // C C A B C: B at 3
        assertEquals(3, vm.card().pro.part)
        vm.moveSongPart(3, 0)  // B C C A C: B at 0
        assertEquals(0, vm.card().pro.part)
        vm.moveSongPart(1, 4)  // B C A C C: B stays at 0
        assertEquals(0, vm.card().pro.part)
        val span = vm.nextExportSpan()
        assertEquals(0L, span.rangeStart)
        assertEquals(vm.partFrames(0), span.frames)
        vm.choosePart(2)  // A
        vm.moveSongPart(0, 4)  // C A C C B: A at 1
        assertEquals(1, vm.card().pro.part)
        assertEquals(vm.startOf(1), vm.nextExportSpan().rangeStart)
    }

    @Test
    fun annulerAndRetablirBringTheChosenPartBackWithTheSong() {
        val vm = vmWithSong()
        vm.choosePart(2)  // C
        vm.removeSongPart(0)  // B C: C at 1
        assertEquals(1, vm.card().pro.part)
        vm.undo()  // A B C again: C at 2, never B
        assertEquals(2, vm.card().pro.part)
        assertEquals(vm.startOf(2), vm.nextExportSpan().rangeStart)
        vm.redo()
        assertEquals(1, vm.card().pro.part)
        vm.removeSongPart(1)  // C itself removed: the whole song
        assertNull(vm.card().pro.part)
        vm.undo()  // C back, chosen again
        assertEquals(1, vm.card().pro.part)
        assertEquals(vm.startOf(1), vm.nextExportSpan().rangeStart)
    }

    @Test
    fun aPartChangedInPlaceKeepsTheChoiceAnyOtherChangeExportsTheWholeSong() {
        val vm = vmWithSong()
        vm.choosePart(1)  // B
        vm.setSongRepeats(0, 2)  // A twice: B keeps its place, starts later
        assertEquals(1, vm.card().pro.part)
        assertEquals(vm.startOf(1), vm.nextExportSpan().rangeStart)
        vm.removeSongPart(0)  // B now first
        assertEquals(0, vm.card().pro.part)
        vm.setSongRepeats(0, 2)  // B twice: it can be cut in two now
        vm.splitSongPart(0, 1)  // B cut in two: the whole song, never half of it
        assertEquals(3, vm.project.value.song.size)
        assertNull(vm.card().pro.part)
        assertEquals(0L, vm.nextExportSpan().rangeStart)
    }

    @Test
    fun aSelectionPastTheSongsEndIsCutAtTheEndNeverACrash() {
        val vm = vmWithSong()
        val p = vm.project.value
        val total = ExportSpan.songFrames(p)
        for ((from, to) in listOf(30 to 40, 4 to 40, 1 to 99, 3 to 3, 2 to 1)) {
            val range = ExportOptions(fromBar = from, toBar = to).songRange(p)!!
            assertTrue("$from..$to: $range", !range.isEmpty() && range.first >= 0 && range.last + 1 <= total)
        }
        // Bars chosen, then parts removed: the export still runs, on the song left.
        vm.setExportOptions(vm.card().pro.copy(fromBar = 3, toBar = 3))
        vm.removeSongPart(2)
        vm.removeSongPart(1)
        val span = vm.nextExportSpan()
        // The song's last bar, never a blip.
        val left = vm.project.value
        assertEquals(Math.round(left.stepsPerBar * 15.0 / left.tempoBpm * OfflineExport.SAMPLE_RATE).coerceAtMost(ExportSpan.songFrames(left)), span.keptFrames)
        assertTrue(span.frames <= ExportSpan.songFrames(vm.project.value))
    }

    @Test
    fun everyPartRemovedTheExportIsTheLoopAgain() {
        val vm = vmWithSong()
        vm.choosePart(0)
        repeat(3) { vm.removeSongPart(0) }
        val p = vm.project.value
        assertTrue(p.song.isEmpty())
        assertNull(vm.card().pro.part)
        assertEquals(ExportWhat.Loop, vm.card().what)
        assertEquals(OfflineExport.framesFor(vm.card().bars, p.tempoBpm, p.beatsPerBar), vm.nextExportSpan().frames)
        // An empty song never has a part or a selection to export.
        assertNull(ExportOptions(part = 0).songRange(p))
        assertNull(ExportOptions(fromBar = 1, toBar = 4).songRange(p))
        assertEquals(0L, ExportSpan.songFrames(p))
    }
}
