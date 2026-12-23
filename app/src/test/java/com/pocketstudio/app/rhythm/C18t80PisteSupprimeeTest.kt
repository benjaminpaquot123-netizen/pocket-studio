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

/** C18T-80: what was played on a deleted track is not kept in a new one. */
@RunWith(RobolectricTestRunner::class)
class C18t80PisteSupprimeeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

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
    fun keepingWhatWasPlayedPutsNothingOfATrackUndoneInTheNewOne() {
        val vm = trackVm()
        vm.addTrack()
        val id = vm.project.value.instrumentTracks.last().id
        vm.playOn(id)
        vm.undo()
        assertTrue("the track is gone", vm.project.value.instrumentTracks.none { it.id == id })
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
