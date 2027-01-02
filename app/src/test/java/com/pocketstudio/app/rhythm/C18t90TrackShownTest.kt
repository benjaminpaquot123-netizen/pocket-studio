package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18-rythme-72 and 434: a deleted first track is never the track shown. */
@RunWith(RobolectricTestRunner::class)
class C18t90TrackShownTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine that swallows everything: without one, the tracks are never sent again after « Annuler ». */
    private class Sink : CommandSink {
        private var next = 100L
        override fun currentStep(): Int = -1
        override fun playPosition(): Double = -1.0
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
        override fun stemsLoad(paths: Array<String>): Long = 0L
        override fun stemsFrames(handle: Long): Long = 0L
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(0)
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets)
        override fun stemsStretched(handle: Long, ratio: Double): Long = 0L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun vm(): RhythmViewModel {
        NativeEngine.sink = Sink()
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { v -> v.session.edit { p -> p.addTrack("Deux", 0)!!.addTrack("Trois", 0)!! } }
    }

    private fun RhythmViewModel.showsATrackThatExists() {
        assertTrue("the first track is gone from the lists", project.value.firstTrackDeleted)
        val listed = project.value.tracks.map { it.id }
        assertTrue("the track shown (${selectedTrack.value}) is one of the listed ones $listed", selectedTrack.value in listed)
    }

    /** First track deleted, « + Piste », then « Annuler ». */
    @Test
    fun undoingAnAddedTrackNeverShowsTheDeletedFirstTrack() {
        val vm = vm()
        vm.deleteTrack(0)
        vm.addTrack()
        assertEquals("the new track takes the free place", 0, vm.selectedTrack.value)
        vm.undo()
        vm.showsATrackThatExists()
    }

    /** First track deleted, « Annuler », shown again, then « Rétablir ». */
    @Test
    fun redoingTheDeletionNeverShowsTheDeletedFirstTrack() {
        val vm = vm()
        vm.deleteTrack(0)
        vm.undo()
        vm.selectTrack(0)
        vm.redo()
        vm.showsATrackThatExists()
    }

    /** First track deleted, another one duplicated, then « Annuler ». */
    @Test
    fun undoingADuplicateNeverShowsTheDeletedFirstTrack() {
        val vm = vm()
        vm.deleteTrack(0)
        vm.duplicateTrack(vm.project.value.tracks.first().id)
        vm.undo()
        vm.showsATrackThatExists()
    }

    /** First track deleted, the second one shown then deleted: the one that is left is shown (C18-rythme-72). */
    @Test
    fun deletingTheTrackShownNeverShowsTheDeletedFirstTrack() {
        val vm = vm()
        val (second, third) = vm.project.value.tracks.map { it.id }
        vm.deleteTrack(0)
        assertEquals("another track is shown", second, vm.selectedTrack.value)
        vm.selectTrack(third)
        vm.deleteTrack(third)
        vm.showsATrackThatExists()
        assertEquals("the track the keys play", vm.selectedTrack.value, NativeEngine.liveTrack)
    }

    /** The deletion alone shows a track that exists. */
    @Test
    fun control_deletingTheFirstTrackShowsAnotherOne() {
        val vm = vm()
        vm.deleteTrack(0)
        vm.showsATrackThatExists()
    }

    /** A duplicate undone while the first track is there: the first track is shown, and it exists. */
    @Test
    fun control_undoingADuplicateShowsTheFirstTrackWhenItIsThere() {
        val vm = vm()
        vm.duplicateTrack(vm.project.value.tracks.last().id)
        vm.undo()
        assertTrue("the first track is there", !vm.project.value.firstTrackDeleted)
        assertEquals("the first track is shown", 0, vm.selectedTrack.value)
    }
}
