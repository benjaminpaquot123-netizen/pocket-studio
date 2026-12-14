package com.pocketstudio.app.padlive

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot F45, LP-38: the tempo lowered from the challenge's frame is the one the next try plays at. */
@RunWith(RobolectricTestRunner::class)
class PadLive1ChallengeTempoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before fun setUp() { File(app.filesDir, "projects").deleteRecursively() }

    @Test
    fun aTempoLoweredBeforeTheTryIsTheTrysTempo() {
        val vm = RhythmViewModel(app).also { vm ->
            vm.livePadsSoundingForTest = emptySet()
            vm.padLive.toggleForTest = {}
            vm.session.edit { p ->
                p.copy(
                    tempoBpm = 100.0, padLive = PadLiveSet(home = true),
                    live = PadLive.newProject().live.withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)).withAt(9, LiveClip("l.wav", "Laser", 1, oneShot = true)),
                )
            }
        }
        val c = vm.padLive.challenge
        c.now = { 0L }
        c.open(2)
        assertEquals(100.0, (c.ui.value as ChallengeUi.Ready).c.bpm, 0.0)
        vm.nudgeTempo(-CHALLENGE_TEMPO_STEP * 2)
        c.yourTurn()
        assertEquals("slowed down by two touches of « − »", 90.0, (c.ui.value as ChallengeUi.YourTurn).c.bpm, 0.0)
    }
}
