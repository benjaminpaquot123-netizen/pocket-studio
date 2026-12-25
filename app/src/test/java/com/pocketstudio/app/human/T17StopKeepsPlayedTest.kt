package com.pocketstudio.app.human

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Tour 17, T17-02 (Hc #133, #138): « Quand j'arrête la lecture, ce que je viens de jouer est encore là. » */
@RunWith(RobolectricTestRunner::class)
class T17StopKeepsPlayedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun whatWasPlayedOverTheMusicCanStillBeKeptOnceStopped() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.togglePlay()
        assertTrue("playing", vm.transport.value.playing)
        vm.playedClockForTest = 1.0
        vm.synthNoteOn(60, 0.8f)
        vm.playedClockForTest = 2.0
        vm.synthNoteOff(60)
        assertTrue("something to keep while it plays", vm.canKeepPlayed.value)
        vm.togglePlay()
        assertFalse("stopped", vm.transport.value.playing)
        assertTrue("stopping forgot what was just played", vm.canKeepPlayed.value)
        vm.keepPlayed()
        assertTrue("the note is in the part", vm.project.value.synthNotes.notes.any { it.pitch == 60 })
    }
}
