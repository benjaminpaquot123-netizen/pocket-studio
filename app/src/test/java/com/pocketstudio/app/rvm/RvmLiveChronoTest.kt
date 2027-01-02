package com.pocketstudio.app.rvm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * REV-66: « Enregistrement en direct lancé à l'arrêt : le chrono ne compte pas la mesure de décompte. »
 * The REC chronometer of the notification starts when the transport leaves the count-in, not at ●.
 */
@RunWith(RobolectricTestRunner::class)
class RvmLiveChronoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun theChronometerWaitsForTheCountInOfALiveTakeStartedStopped() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.liveCountInForTest = true
        vm.takeClockForTest = -1  // counting in
        vm.toggleRecord()
        repeat(10) { idle() }
        assertTrue("a take", vm.recording.value)
        assertTrue("the notification says REC", vm.playbackShownForTest.recording)
        assertEquals("no chronometer during the count-in", 0L, vm.playbackShownForTest.recordingSince)
        vm.takeClockForTest = 0  // the bar of count-in is over
        repeat(20) { idle() }
        assertTrue("the chronometer starts with the take", vm.playbackShownForTest.recordingSince > 0L)
        vm.toggleRecord()
        repeat(5) { idle() }
        assertEquals("no chronometer once the take ended", 0L, vm.playbackShownForTest.recordingSince)
    }
}
