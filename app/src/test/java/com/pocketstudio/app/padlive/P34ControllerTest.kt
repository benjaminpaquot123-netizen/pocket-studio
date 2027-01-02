package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.midi.ControllerAction
import com.pocketstudio.app.midi.rhythmKnobHost
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-34: a controller off the Pad Live screen: the groups of its pads (N-20-1), what its ■ says (S-77-1). */
@RunWith(RobolectricTestRunner::class)
class P34ControllerTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val touched = mutableListOf<Int>()

    private lateinit var opened: RhythmViewModel

    /** The pads silent again: what watches them ends. */
    @After
    fun tearDown() {
        opened.livePadsSoundingForTest = emptySet()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3))
    }

    private fun vm(sounding: Set<Int>): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm ->
            opened = vm
            vm.session.edit { p ->
                val live = PadLive.newProject().live
                    .withAt(0, LiveClip("a.wav", "Un", 4, group = 1))
                    .withAt(1, LiveClip("b.wav", "Deux", 4, group = 1))
                    .withAt(2, LiveClip("c.wav", "Trois", 4))
                    .withAt(3, LiveClip("d.wav", "Coup", 1, oneShot = true, group = 1))
                p.copy(live = live)
            }
            vm.livePadsSoundingForTest = sounding
            vm.liveToggledForTest = { touched += it }
        }
    }

    // --- N-20-1 -------------------------------------------------------------------------------------------------------

    @Test
    fun aPadOfAControllerCutsTheOthersOfItsGroup() {
        val vm = vm(setOf(0, 2, 3))
        assertEquals("Pad live 2", rhythmKnobHost(vm).act(ControllerAction.LivePad(1, 0.8f)))
        assertEquals("the loop and the hit of its group cut, then itself", listOf(0, 3, 1), touched)
    }

    /** Witnesses: a pad stopped, or without a group, cuts nothing. */
    @Test
    fun aPadStoppedOrAloneCutsNothing() {
        val vm = vm(setOf(0, 1))
        rhythmKnobHost(vm).act(ControllerAction.LivePad(1, 1f))
        rhythmKnobHost(vm).act(ControllerAction.LivePad(2, 1f))
        assertEquals(listOf(1, 2), touched)
    }

    // --- S-77-1 -------------------------------------------------------------------------------------------------------

    @Test
    fun theStopOfPadsSoundingAloneIsSaid() {
        assertEquals("Arrêt", rhythmKnobHost(vm(setOf(2))).act(ControllerAction.Stop))
    }

    @Test
    fun theStopOfNothingSaysNothing() {
        assertNull(rhythmKnobHost(vm(emptySet())).act(ControllerAction.Stop))
    }
}
