package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * SONS-77 (lot A): « Quand j'annule une prise micro, aucune piste vide ne reste. » A take that
 * never starts (engine down, microphone refused) takes away the track made for it, like a cancel.
 */
@RunWith(RobolectricTestRunner::class)
class LotASons77Test {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    @Test
    fun aTakeThatCannotStartLeavesNoEmptyTrack() {
        val vm = freshVm()
        val before = vm.project.value.audioTracks.map { it.id }
        val id = vm.micTakeTrack()
        assertNotNull(id)
        vm.recordAudio(id!!)  // no native engine under Robolectric: the take never starts
        assertEquals(before, vm.project.value.audioTracks.map { it.id })
    }

    @Test
    fun aRefusedMicrophoneLeavesNoEmptyTrack() {
        val vm = freshVm()
        val before = vm.project.value.audioTracks.map { it.id }
        assertNotNull(vm.micTakeTrack())
        vm.micTakeRefused()  // the permission dialog said no
        assertEquals(before, vm.project.value.audioTracks.map { it.id })
    }
}
