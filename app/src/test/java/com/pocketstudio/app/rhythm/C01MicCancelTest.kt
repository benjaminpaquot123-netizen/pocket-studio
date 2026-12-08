package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** SONS-77: a microphone take cancelled leaves no empty track behind. */
@RunWith(RobolectricTestRunner::class)
class C01MicCancelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    @Test
    fun aCancelledTakeLeavesNoEmptyTrack() {
        val vm = freshVm()
        val before = vm.project.value.audioTracks.map { it.id }
        val id = vm.micTakeTrack()
        assertNotNull(id)
        assertEquals(before.size + 1, vm.project.value.audioTracks.size)
        vm.cancelAudioRecording()
        assertEquals(before, vm.project.value.audioTracks.map { it.id })
    }

    @Test
    fun aTrackThatAlreadyExistedStaysAfterACancel() {
        val vm = freshVm()
        vm.addAudioTrack()
        val before = vm.project.value.audioTracks.map { it.id }
        vm.micTakeTrack()
        vm.cancelAudioRecording()
        assertEquals(before, vm.project.value.audioTracks.map { it.id })
    }

    /** C01 review: a track made for an earlier take, taken again for a new one, is not dropped by its cancel. */
    @Test
    fun aTrackMadeForAnEarlierTakeStaysAfterALaterCancel() {
        val vm = freshVm()
        val made = vm.micTakeTrack()
        assertNotNull(made)
        val before = vm.project.value.audioTracks.map { it.id }
        assertEquals("the same empty track is taken again", made, vm.micTakeTrack())
        vm.cancelAudioRecording()
        assertEquals(before, vm.project.value.audioTracks.map { it.id })
    }
}
