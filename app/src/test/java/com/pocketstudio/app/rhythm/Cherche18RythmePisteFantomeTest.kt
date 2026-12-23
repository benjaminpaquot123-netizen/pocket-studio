package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « rythme »: undo and redo around the deleted first track. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePisteFantomeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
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

    /** The deletion alone shows a track that exists. */
    @Test
    fun control_deletingTheFirstTrackShowsAnotherOne() {
        val vm = vm()
        vm.deleteTrack(0)
        vm.showsATrackThatExists()
    }
}
