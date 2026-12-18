package com.pocketstudio.app.padlive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.record.NoteTakeUi
import com.pocketstudio.app.record.RecordBar
import com.pocketstudio.app.record.RecordBarActions
import com.pocketstudio.app.record.RecordBarUi
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, lot R, ANIM-R (« Pad Live, mode fête, défi et le point REC n'animent plus chaque image quand rien ne bouge »):
 * each one shown at rest (nothing plays, the challenge scored, no take running) changes nothing on screen for two
 * seconds of a 60 Hz clock. The control: the REC dot of a take running does change (the count can turn red).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
class T11RStillWhenNothingMovesTest {
    @get:Rule val compose = createComposeRule()

    private val ui: PadLiveUi by lazy {
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4)
    }

    /** Frames of a 60 Hz clock that carried a change over two seconds, the clock held from before the screen is set (REV-8). */
    private fun framesWithChange(content: @Composable () -> Unit): Int {
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { content() } }
        compose.mainClock.advanceTimeBy(500)
        val frames = HashSet<Long>()
        val obs = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) frames += compose.mainClock.currentTime / 16 }
        try {
            repeat(125) { compose.mainClock.advanceTimeBy(16) }
        } finally { obs.dispose() }
        return frames.size
    }

    @Test fun padLiveStopped() =
        assertEquals("Pad Live, nothing playing", 0, framesWithChange { PadLiveScreen(ui, PadLiveActions(), clockOf = { -1 }) })

    @Test fun partyStopped() =
        assertEquals("« Fête », nothing playing", 0, framesWithChange { PartyScreen(ui, PadLiveActions(), clockOf = { -1 }, levels = PadLevels(), readLevels = null, leave = {}) })

    @Test fun challengeScored() {
        val pads = PadLive.newProject().live.withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)).withAt(9, LiveClip("l.wav", "Laser", 1, oneShot = true))
        val c = PadChallenge.make(1, PadChallenge.shotsOf(pads, 0), 100.0)!!
        val r = PadChallenge.Result(right = 1, total = c.hits.size, extra = 0, stars = 0, matched = c.hits.indices.map { it == 0 }, tendency = 0)
        assertEquals("the challenge scored", 0, framesWithChange { ChallengePanel(ChallengeUi.Done(c, r), pads, ChallengeActions()) })
    }

    @Test fun recordBarIdle() =
        assertEquals("the record bar, no take", 0, framesWithChange { RecordBar(RecordBarUi(null, "Enregistrer ma mélodie"), RecordBarActions()) })

    @Test fun controlTheRecDotOfATakeBlinks() {
        val n = framesWithChange { RecordBar(RecordBarUi(NoteTakeUi(TakeSource.KEYS, TakePhase.RECORDING), "Enregistrer ma mélodie"), RecordBarActions()) }
        assertTrue("a take running: its dot blinks ($n frames with a change)", n > 10)
    }
}
