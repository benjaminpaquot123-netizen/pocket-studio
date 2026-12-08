package com.pocketstudio.app.padlive

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot F15, LP-36: armed, a « coup » pad tapped while nothing plays never reaches a bar line (the take
 * waits for one that sounds): a word says to press Jouer or start a loop. A loop tapped starts the bars: no word.
 */
@RunWith(RobolectricTestRunner::class)
class F15TakeHintTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Armed forever: the engine never sees a sounding bar line. */
    private class Waiting : ResampleSource {
        override fun start(seconds: Int): Long = 7L
        override fun status(handle: Long): LongArray = longArrayOf(0L, 0L)
        override fun stop(handle: Long) = Unit
        override fun finish(handle: Long): FloatArray = FloatArray(0)
    }

    private val toggled = ArrayList<Int>()

    private fun vm(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = { toggled += it }
        vm.padLive.played.sourceForTest = Waiting()
        vm.session.edit { p ->
            p.copy(
                tempoBpm = 120.0, padLive = PadLiveSet(home = true),
                live = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", 4)).withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)),
            )
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @Test
    fun aHitTappedArmedWithNothingPlayingSaysToPressPlay() {
        val vm = vm()
        vm.padLive.played.press()
        assertEquals(PlayedTakeUi.Armed, vm.padLive.played.ui.value)
        vm.padLive.touch(8, true)
        vm.padLive.touch(8, false)
        assertEquals("the hit still sounds", listOf(8), toggled)
        val word = vm.padLive.played.message.value
        assertTrue("a word about Jouer: $word", word != null && "Jouer" in word)
        vm.padLive.played.cancel()
    }

    @Test
    fun aLoopTappedArmedSaysNothing() {
        val vm = vm()
        vm.padLive.played.press()
        vm.padLive.touch(0, true)
        assertNull(vm.padLive.played.message.value)
        vm.padLive.played.cancel()
    }

    @Test
    fun notArmedAHitSaysNothing() {
        val vm = vm()
        vm.padLive.touch(8, true)
        assertNull(vm.padLive.played.message.value)
    }
}
