package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LiveFxSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-41: proofs on the Live take (effects waiting for a line, pads changed meanwhile, limits said). */
@RunWith(RobolectricTestRunner::class)
class C18t41LiveResetTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun recording(clip: LiveClip? = null): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        if (clip != null) vm.session.edit { p -> p.copy(live = p.live.withAt(0, clip)) }
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        return vm
    }

    private fun chop(vm: RhythmViewModel): List<Float> {
        val t = AutoTarget.live(AutoTarget.LIVE_CHOP)
        return vm.project.value.automation.firstOrNull { it.target == t }?.songCurve(16) ?: List(16) { 0f }
    }

    /** « Tout remettre » while an effect waits for its beat: nothing was heard, nothing is written. */
    @Test
    fun resetWhileAnEffectWaitsWritesNothing() {
        val vm = recording()
        vm.setLiveFxSettings(LiveFxSettings(grid = LiveFxSettings.GRID_BEAT))
        vm.takeClockForTest = 37
        vm.liveHold(AutoTarget.LIVE_CHOP, true)
        vm.takeClockForTest = 38
        vm.liveResetAll()
        for (s in 39..48) { vm.takeClockForTest = s; vm.tickPerformance() }
        vm.takeClockForTest = 60
        vm.togglePerformance()
        val c = chop(vm)
        assertEquals("the effect never sounded: $c", 0f, c.max())
    }
}
