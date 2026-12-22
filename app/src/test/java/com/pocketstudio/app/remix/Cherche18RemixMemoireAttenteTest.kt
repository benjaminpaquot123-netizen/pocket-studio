package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowSystemClock
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone remix (red test, nothing repaired): « Garder ce que je viens de jouer », music stopped, at 120. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixMemoireAttenteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun pass(ms: Long) = ShadowSystemClock.advanceBy(Duration.ofMillis(ms))

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { pass(5_000) }
    }

    private fun RhythmViewModel.key(pitch: Int) {
        synthNoteOn(pitch, 0.8f)
        pass(250)
        synthNoteOff(pitch)
        pass(250)
    }

    private fun RhythmViewModel.pitches() = project.value.synthNotes.notes.map { it.pitch }.sorted()

    private fun RhythmViewModel.hits() = project.value.drums.lanes.sumOf { it.hits.size }

    @Test
    fun keptAtOnceTheNotesAreThere() {
        val vm = vm()
        vm.key(60)
        vm.key(64)
        vm.keepPlayed(TakeSource.KEYS)
        assertEquals(listOf(60, 64), vm.pitches())
    }

    /** Twenty seconds to think it over: the button is still on, it must keep its word. */
    @Test
    fun theButtonStillOnAfterTwentySecondsKeepsTheNotes() {
        val vm = vm()
        vm.key(60)
        vm.key(64)
        pass(20_000)
        if (!vm.canKeepPlayed.value) return
        vm.keepPlayed(TakeSource.KEYS)
        assertEquals(vm.notice.value, listOf(60, 64), vm.pitches())
    }

    @Test
    fun keepingTheKeysLeavesThePadsToKeep() {
        val vm = vm()
        val before = vm.hits()
        vm.hitPad(9)
        pass(1_000)
        vm.key(60)
        vm.keepPlayed(TakeSource.KEYS)
        assertEquals(listOf(60), vm.pitches())
        vm.keepPlayed(TakeSource.PADS)
        assertEquals("the pads played just before are forgotten: ${vm.notice.value}", before + 1, vm.hits())
    }

    @Test
    fun nothingOnTheKeysDoesNotTakeThePadsButtonAway() {
        val vm = vm()
        val before = vm.hits()
        vm.hitPad(9)
        pass(500)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("the pads are still there to keep, the button went off", vm.canKeepPlayed.value)
        vm.keepPlayed(TakeSource.PADS)
        assertEquals(before + 1, vm.hits())
    }
}
