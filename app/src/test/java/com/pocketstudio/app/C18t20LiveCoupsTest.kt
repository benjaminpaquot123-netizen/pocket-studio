package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-20, copied from the search tests: « Coup » pads in a take, as they were heard. */
@RunWith(RobolectricTestRunner::class)
class C18t20LiveCoupsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val hit = LiveClip("h.wav", "Klaxon", beats = 1, oneShot = true)

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun take(tapsWhileWaiting: List<Int>, tapsInTheTake: List<Int>): List<LivePadTake.Span> {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, hit)) }
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        vm.takeClockForTest = 1
        vm.togglePerformance()
        assertTrue("waiting for its bar: ${vm.take.value}", vm.take.value is TakeUi.Armed)
        tapsWhileWaiting.forEach { vm.takeClockForTest = it; vm.toggleLive(0) }
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        tapsInTheTake.forEach { vm.takeClockForTest = it; vm.toggleLive(0) }
        vm.takeClockForTest = 40
        vm.togglePerformance()
        return vm.padSpansForTest.orEmpty()
    }

    /** Hits heard on beats 3 and 4 before the take begins: they are not in it. */
    @Test
    fun hitsPlayedBeforeTheTakeBeginsAreNotInIt() {
        val spans = take(listOf(2, 6), emptyList())
        assertEquals("heard at steps 4 and 8, the take begins at 16: $spans", emptyList<Double>(), spans.map { it.from })
    }

    /** The witness: a hit tapped once the take runs is written on its beat. */
    @Test
    fun aHitPlayedInTheTakeIsInIt() {
        assertEquals(listOf(20.0), take(emptyList(), listOf(18)).map { it.from })
    }
}
