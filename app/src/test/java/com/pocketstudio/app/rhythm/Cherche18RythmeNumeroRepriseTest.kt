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

/** C18-rythme: what still points at an old number: a part moved while it plays, a track deleted then added. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeNumeroRepriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Three parts, the third playing alone. */
    private fun playingOnC(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        app.filesDir.listFiles()?.filter { it.name.startsWith("live-take") }?.forEach { it.delete() }
        val vm = RhythmViewModel(app)
        vm.playingForTest = true
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.duplicateScene()
        vm.selectScene(2)
        vm.togglePlay()
        assertEquals(2, vm.liveGrid.value!!.row)
        return vm
    }

    /** A Live take from step 3 to the stop. */
    private fun takeUntilStop(vm: RhythmViewModel): List<Int> {
        vm.takeClockForTest = 3
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        vm.takeClockForTest = 40
        vm.togglePlay()
        return vm.project.value.song.map { it.scene }.distinct()
    }

    @Test
    fun theLiveGridFollowsAPartMovedWhileItPlays() {
        val vm = playingOnC()
        vm.moveScene(2, 5)
        assertEquals("the part shown", 5, vm.project.value.scene)
        assertEquals("the row lit in Live", 5, vm.liveGrid.value!!.row)
    }

    @Test
    fun aLiveTakeAfterAPartMovedWritesThePartHeard() {
        val vm = playingOnC()
        vm.moveScene(2, 5)
        val written = takeUntilStop(vm)
        assertEquals("the part heard", listOf(5), written)
    }

    @Test
    fun control_aLiveTakeWithNothingMovedWritesThePartHeard() {
        assertEquals(listOf(2), takeUntilStop(playingOnC()))
    }

    private fun trackVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.at(step: Double) { recordPositionForTest = step; playedClockForTest = step }

    private fun RhythmViewModel.playOn(id: Int) {
        selectTrack(id)
        at(0.0); synthNoteOn(60, 0.8f)
        at(1.0); synthNoteOff(60)
    }

    @Test
    fun keepingWhatWasPlayedPutsNothingOfADeletedTrackInTheNewOne() {
        val vm = trackVm()
        vm.addTrack()
        val id = vm.project.value.instrumentTracks.last().id
        vm.playOn(id)
        vm.deleteTrack(id)
        vm.addTrack()
        assertEquals("the number comes back", id, vm.project.value.instrumentTracks.last().id)
        vm.at(8.0)
        vm.keepPlayed()
        assertTrue("notes: ${vm.project.value.track(id).notes.notes}", vm.project.value.track(id).notes.notes.isEmpty())
    }

    @Test
    fun control_keepingWhatWasPlayedOnTheTrackThatStays() {
        val vm = trackVm()
        vm.addTrack()
        val id = vm.project.value.instrumentTracks.last().id
        vm.playOn(id)
        vm.at(8.0)
        vm.keepPlayed()
        assertEquals(listOf(60), vm.project.value.track(id).notes.notes.map { it.pitch })
    }
}
