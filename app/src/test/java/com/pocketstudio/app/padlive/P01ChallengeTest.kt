package com.pocketstudio.app.padlive

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot P01 (LP-24, LP-26): « J'ai fini » before any touch does not end the try; a challenge opened on a page without
 * « coup » pads opens on the page whose pads it uses.
 */
@RunWith(RobolectricTestRunner::class)
class P01ChallengeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.session.edit { p ->
            p.copy(
                tempoBpm = 100.0, padLive = PadLiveSet(home = true),
                live = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", 4))
                    .withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)).withAt(9, LiveClip("l.wav", "Laser", 1, oneShot = true)),
            )
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    /** LP-24: the yellow button right after the example, touched before any hit, leaves the try open. */
    @Test
    fun finishingBeforeAnyTouchKeepsTheTryOpen() {
        val vm = vm()
        val c = vm.padLive.challenge
        c.open()
        c.yourTurn()
        c.finish()
        assertTrue("still the player's turn: ${c.ui.value}", c.ui.value is ChallengeUi.YourTurn)
        assertEquals("nothing scored", emptyList<Int>(), vm.project.value.padLive.stars)
        // A hit, then « J'ai fini »: scored.
        vm.padLive.touch(8, true)
        c.finish()
        assertTrue(c.ui.value is ChallengeUi.Done)
    }

    /** LP-26: opened on page B (empty), the challenge goes to page A, whose « coup » pads it uses. */
    @Test
    fun aChallengeOpenedOnAnEmptyPageGoesToItsPadsPage() {
        val vm = vm()
        vm.padLive.setPage(1)
        vm.padLive.challenge.open()
        val ready = vm.padLive.challenge.ui.value
        assertTrue("a challenge, not « il faut des pads coup »: $ready", ready is ChallengeUi.Ready)
        assertEquals("the page of its pads", 0, vm.project.value.padLive.shownPage)
        assertTrue((ready as ChallengeUi.Ready).c.hits.all { PadLive.pageOf(it.pad) == 0 })
    }
}
