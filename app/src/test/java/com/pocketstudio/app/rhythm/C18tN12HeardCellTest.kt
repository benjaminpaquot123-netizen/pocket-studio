package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-N12, defect 9 (left by C18T-77): a pad on its own loop lights the cell heard, even when the drums did not start
 * with the part (the part after a cut or « Fill à la fin » carries them on; a brick launched on its own starts them later).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18tN12HeardCellTest {
    @get:Rule
    val compose = createComposeRule()

    private var live by mutableStateOf(LiveUi())

    /** The engine playing: the part started at transport step [part], the drums at [drums]. */
    private class Playing(private val part: Int, private val drums: Int, base: CommandSink = BenchEngine()) : CommandSink by base {
        var step = 0
        override fun transportStep() = part + step
        override fun absoluteStep() = step
        override fun songStep() = -1
        override fun slotStates(out: IntArray) {
            for (k in 0 until out.size / 3) {
                out[k * 3] = NativeEngine.ROW_TAG
                out[k * 3 + 1] = NativeEngine.NO_LAUNCH
                out[k * 3 + 2] = if (k == LiveSlots.DRUMS) drums else part
            }
        }
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    /** A pad of [length] steps with a hit on its third one. */
    private fun pad(length: Int): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[1] = DrumLane(hits = mapOf(2 to Hit(1f)), length = length)
        return Project(drums = DrumPattern(lanes = lanes)).sanitized()
    }

    /** The steps of the part (0 to 11) that light the cell. */
    private fun lit(engine: Playing, allPads: Boolean, length: Int = 6): List<Int> {
        NativeEngine.sink = engine
        val cell = if (allPads) "cell_1_2" else "step_2"
        compose.setContent {
            PocketStudioTheme { RhythmScreen(pad(length), TransportUi(playing = true, selectedPad = 1), { live }, canUndo = false, canRedo = false, actions = RhythmActions()) }
        }
        if (allPads) compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        fun shot(step: Int): IntArray {
            engine.step = step
            // The engine's own step in the drums' loop, as it publishes it.
            live = if (step < 0) LiveUi() else LiveUi(currentStep = Math.floorMod(step + engine.shift, 16), absoluteStep = step)
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(1_000)
            compose.waitForIdle()
            val b = compose.onNodeWithTag(cell, useUnmergedTree = true).performScrollTo().captureToImage().asAndroidBitmap().copy(android.graphics.Bitmap.Config.ARGB_8888, false)
            return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
        }
        val dark = shot(-1)
        return (0 until 12).filter { !shot(it).contentEquals(dark) }
    }

    private val Playing.shift get() = transportStep() - absoluteStep() - drumsStart()
    private fun Playing.drumsStart() = IntArray(3).also(::slotStates)[2]

    /** The drums carried on from 16 steps before the part: its step 0 is their 16th, the 4th of a 6-step pad. */
    @Test
    fun thePadsGridLightsTheCellHeardWhenTheDrumsCarryOn() = assertEquals(listOf(4, 10), lit(Playing(48, 32), allPads = false))

    @Test
    fun allPadsLightsTheCellHeardWhenTheDrumsCarryOn() = assertEquals(listOf(4, 10), lit(Playing(48, 32), allPads = true))

    /** Control: drums that started with the part. */
    @Test
    fun controlThePadsGridWhenTheDrumsStartWithThePart() = assertEquals(listOf(2, 8), lit(Playing(48, 48), allPads = false))

    @Test
    fun controlAllPadsWhenTheDrumsStartWithThePart() = assertEquals(listOf(2, 8), lit(Playing(48, 48), allPads = true))

    /** Control: a pad of the drums' length follows the engine's own step, right already. */
    @Test
    fun controlAPadOfTheWholeLoop() = assertEquals(listOf(2), lit(Playing(48, 32), allPads = false, length = 0))
}
