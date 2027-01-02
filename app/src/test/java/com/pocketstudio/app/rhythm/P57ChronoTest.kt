package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18-live-130: « Le chrono de la prise ne recule jamais. » */
@RunWith(RobolectricTestRunner::class)
class P57ChronoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var vm: RhythmViewModel? = null

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun stop() {
        vm?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun recording(): RhythmViewModel = RhythmViewModel(app).also { v ->
        vm = v
        v.toggleHit(0, 0)
        v.session.edit { it.copy(tempoBpm = 60.0) }
        v.togglePlay()
        v.takeClockForTest = 5
        v.togglePerformance()
        v.takeClockForTest = 16
        v.tickPerformance()
        assertTrue("recording: ${v.take.value}", v.take.value is TakeUi.Recording)
    }

    private fun RhythmViewModel.seconds(at: Int): Int {
        takeClockForTest = at
        tickPerformance()
        return (take.value as TakeUi.Recording).seconds
    }

    @Test
    fun aFasterTempoDoesNotTurnTheClockBack() {
        val v = recording()
        val before = v.seconds(16 + 80)
        assertEquals("control: 20 s at 60 BPM", 20, before)
        v.session.edit { it.copy(tempoBpm = 120.0) }
        val after = v.seconds(16 + 81)
        assertTrue("the clock went back from $before s to $after s", after >= before)
    }

    @Test
    fun control_theClockGoesOnAtOneTempo() {
        val v = recording()
        assertEquals(listOf(5, 10, 15), listOf(v.seconds(16 + 20), v.seconds(16 + 40), v.seconds(16 + 60)))
    }
}
