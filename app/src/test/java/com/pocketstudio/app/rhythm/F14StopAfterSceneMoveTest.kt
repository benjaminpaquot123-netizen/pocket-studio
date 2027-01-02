package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * F14, SEA-05 (tour 4 D b, screens 77-81): « Quand la lecture tourne sur un bloc, « Stop » l'arrête et « Lecture »
 * repart, même après un déplacement de bloc. » A block held and moved while it played, then Stop and Lecture.
 */
@RunWith(RobolectricTestRunner::class)
class F14StopAfterSceneMoveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun playingOnC(inSong: Boolean): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.duplicateScene()
        if (inSong) listOf(0, 1, 2).forEach(vm::addSongPart)
        vm.selectScene(2)
        vm.togglePlay()
        assertTrue(vm.transport.value.playing)
        return vm
    }

    private fun stopThenPlay(vm: RhythmViewModel) {
        vm.moveScene(2, 5)
        assertEquals("the moved block is the one shown", 5, vm.project.value.scene)
        vm.stop()
        assertFalse("Stop stops", vm.transport.value.playing)
        vm.togglePlay()
        assertTrue("Lecture plays again", vm.transport.value.playing)
        vm.stop()
        assertFalse("and Stop stops again", vm.transport.value.playing)
    }

    @Test
    fun outsideTheSong() = stopThenPlay(playingOnC(inSong = false))

    @Test
    fun inTheSong() = stopThenPlay(playingOnC(inSong = true))
}
