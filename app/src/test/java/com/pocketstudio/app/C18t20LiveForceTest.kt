package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-20, copied from the search tests: a loop already playing when ● starts keeps its strength and its place in the take. */
@RunWith(RobolectricTestRunner::class)
class C18t20LiveForceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    /** The strength written for a loop struck at 0.3, [before] ● or once the take runs. */
    private fun written(before: Boolean): Float {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("x.wav", "Boucle", beats = 4))) }
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        vm.takeClockForTest = 0
        if (before) { vm.padLive.midiPad(0, true, 0.3f); vm.livePadsSoundingForTest = setOf(0) }
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        if (!before) vm.padLive.midiPad(0, true, 0.3f)
        vm.takeClockForTest = 60
        vm.togglePerformance()
        return vm.padSpansForTest!!.single().velocity
    }

    /** A loop of two bars touched just before step [launched] (a bar line), ● from step [from]: how far in the loop the take has it at step 72. */
    private fun place(launched: Int, from: Int): Int {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("x.wav", "Boucle", beats = 8))) }
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        vm.takeClockForTest = launched - 11
        vm.padLive.midiPad(0, true, 1f)
        vm.livePadsSoundingForTest = setOf(0)
        vm.takeClockForTest = from - 11
        vm.togglePerformance()
        vm.takeClockForTest = from
        vm.tickPerformance()
        assertTrue("recording from $from: ${vm.take.value}", vm.take.value.let { it is TakeUi.Recording && it.start == from })
        vm.takeClockForTest = from + 60
        vm.togglePerformance()
        return Math.floorMod(72 - vm.padSpansForTest!!.single().from.toInt(), 32)
    }

    /** Witness: ● starts just as the loop starts again. */
    @Test
    fun aLoopStartingAgainWithTheTakeIsInPlace() = assertEquals((72 - 16) % 32, place(16, 48))

    /** ● starts in the middle of the loop: the take has it where it was heard. */
    @Test
    fun aLoopInItsMiddleWhenTheTakeStartsKeepsItsPlace() = assertEquals("steps into the loop at step 72", (72 - 16) % 32, place(16, 64))

    /** Witness: struck during the take. */
    @Test
    fun aLoopStruckSoftlyInTheTakeKeepsItsStrength() = assertEquals(0.3f, written(false), 1e-4f)

    /** Struck before ●: as loud in the take as it was heard. */
    @Test
    fun aLoopStruckSoftlyBeforeTheTakeKeepsItsStrength() = assertEquals(0.3f, written(true), 1e-4f)
}
