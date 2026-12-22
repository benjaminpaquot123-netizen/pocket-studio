package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowSystemClock
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone remix (red test, nothing repaired): « Garder ce que je viens de jouer » once the tempo moved. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixMemoireTempoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun pass(ms: Long) = ShadowSystemClock.advanceBy(Duration.ofMillis(ms))

    /** Two keys played with the music stopped, ten minutes after the app was opened. */
    private fun played(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        pass(10 * 60_000L)
        for (pitch in listOf(60, 64)) {
            vm.synthNoteOn(pitch, 0.8f)
            pass(250)
            vm.synthNoteOff(pitch)
        }
        pass(1_000)
        assertTrue("something to keep", vm.canKeepPlayed.value)
        return vm
    }

    private fun RhythmViewModel.pitches() = project.value.synthNotes.notes.map { it.pitch }.sorted()

    @Test
    fun withoutATempoChangeTheNotesAreKept() {
        val vm = played()
        vm.keepPlayed()
        assertEquals(vm.notice.value, listOf(60, 64), vm.pitches())
    }

    @Test
    fun oneTouchOfTheTempoDownKeepsWhatWasPlayed() {
        val vm = played()
        vm.nudgeTempo(-1)
        vm.keepPlayed()
        assertEquals(vm.notice.value, listOf(60, 64), vm.pitches())
    }

    @Test
    fun aFasterTempoKeepsWhatWasPlayed() {
        val vm = played()
        vm.setSheetTempo(126.0)
        vm.keepPlayed()
        assertEquals(vm.notice.value, listOf(60, 64), vm.pitches())
    }
}
