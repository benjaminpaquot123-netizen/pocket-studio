package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18T-86: a gesture recorded in a cut part, or during the fill that ends one, is written on the step the curve is heard at. */
@RunWith(RobolectricTestRunner::class)
class C18t86GestePartieCoupeeTest {
    @get:Rule
    val pristine = BenchPristineRule()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** The engine at song step [at]: the part heard since [part], the drums since [drums], every other track since [tracks]. */
    private class Playing(private val at: Int, private val part: Int, private val drums: Int, private val tracks: Int, base: CommandSink = BenchEngine()) :
        CommandSink by base {
        override fun transportStep() = at
        override fun songStep() = at
        override fun absoluteStep() = at - part
        override fun currentStep() = (at - drums) % 16
        override fun slotStates(out: IntArray) {
            for (k in 0 until out.size / 3) {
                out[k * 3] = NativeEngine.ROW_TAG
                out[k * 3 + 1] = NativeEngine.NO_LAUNCH
                out[k * 3 + 2] = if (k == LiveSlots.DRUMS) drums else tracks
            }
        }
    }

    /** The steps written by a pan of the 303 turned on step 53 of the song (bar 4), [loopSteps] the curve's own length. */
    private fun written(engine: Playing, song: List<SongPart>, loopSteps: Int): List<Int> {
        NativeEngine.sink = engine
        val vm = RhythmViewModel(ApplicationProvider.getApplicationContext<Application>())
        vm.session.edit { p ->
            p.copy(scenes = listOf(Scene("A", drums = DrumPattern(steps = 64)), Scene("B", drums = DrumPattern(steps = 16))), scene = 0, drums = DrumPattern(steps = 64), song = song)
        }
        val target = AutoTarget(AutoTarget.PAN, 1)
        vm.addAutomation(target)
        vm.setAutomationLoopSteps(0, loopSteps)
        vm._transport.value = vm._transport.value.copy(playing = true)
        vm.toggleAutomationRecord()
        vm.setChannelPan(1, 0.4f)
        return vm.project.value.automation.single().values.indices.filter { vm.project.value.automation.single().values[it] != null }
    }

    private val acid = LiveSlots.key(LiveSlots.ACID)
    private val cut = listOf(SongPart(0, bars = 3), SongPart(0, bars = 1, from = mapOf(acid to 3, SongPart.DRUMS to 3)))
    private val fill = listOf(SongPart(0, bars = 3), SongPart(1, bars = 1, play = mapOf(acid to 0), from = mapOf(acid to 3)))

    @Test
    fun control_aCurveOfThePartsLengthInAWholePart() = assertEquals(listOf(53), written(Playing(53, 0, 0, 0), listOf(SongPart(0)), 64))

    @Test
    fun aCurveOfThePartsLengthIsWrittenWhereTheCutPartIsHeard() = assertEquals(listOf(53), written(Playing(53, 48, 0, 0), cut, 64))

    @Test
    fun aCurveOfThePartsLengthIsWrittenWhereTheTrackIsDuringTheFill() = assertEquals(listOf(53), written(Playing(53, 48, 48, 0), fill, 64))

    @Test
    fun aCurveOfTheDrumsLoopIsWrittenWhereTheTrackIsDuringTheFill() = assertEquals(listOf(53), written(Playing(53, 48, 48, 0), fill, 0))
}
