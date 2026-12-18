package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.concurrent.thread

/**
 * Lot C2, D2 (BenStudio Test v23): when the app goes to the background during a scenario, the robot pauses, waits for
 * the app to be in front again and resumes the same scenario; the report says « interrompu par l'utilisateur, repris »
 * instead of a failure (before: the step's waits ran on the wall clock and the scenario failed as « trop longue »).
 */
class PauseSortieTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun carnet() = Carnet(File(tmp.root, "c.tsv"))

    private val noMain = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        override fun pause(ms: Long) = Unit
    }

    @Test
    fun theDriverWaitsWhileTheAppIsAwayAndTheStepKeepsItsTime() {
        val c = carnet()
        val s = Sorties(c) {}
        s.etape = "effet_radio"
        val driver = InAppDriver(noMain) { emptyList() }
        driver.attente = { s.attendre() }
        driver.deadlineMs = System.currentTimeMillis() + 300
        s.arret()
        val back = thread { Thread.sleep(800); s.retour() }
        driver.idle(10)               // the app is away: waits for its return
        back.join()
        driver.idle(10)               // past the step's first end, still in time: the time away is not counted
        assertTrue("time away counted: ${driver.pauseMs}", driver.pauseMs >= 700)
        val note = c.lines().single { it.kind == Carnet.NOTE }
        assertTrue(note.text, note.text.startsWith("interrompu par l'utilisateur, repris"))
        assertEquals("effet_radio", c.lines().single { it.kind == Carnet.FAUSSE }.step)
    }

    @Test
    fun noExitNoWait() {
        val s = Sorties(carnet()) {}
        s.etape = "latence"
        assertEquals(0L, s.attendre())
    }

    /** A driver whose app is away for 1.2 s during the second look; the tag shows after its return. */
    private class Away : JourneyDriver {
        var looks = 0
        override var pauseMs = 0L
        override fun count(tag: String, merged: Boolean) = if (looks++ >= 2) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) = Unit
        override fun idle(ms: Long) {
            if (looks == 1) {
                Thread.sleep(1_200)
                pauseMs += 1_200
            }
        }
        override fun tags(pattern: Regex) = emptyList<String>()
    }

    @Test
    fun aWaitDoesNotCountTheTimeTheAppWasAway() {
        val tag = Journey(Away()).awaitAny("undo", timeoutMs = 500)
        assertEquals("undo", tag)
    }
    /**
     * Lot C2, D3 (v23, « Pro : l'effet radio sur une piste »): during the step the app went away and came back on BenStudio
     * Test's own screen (its launcher task), the studio still behind; the robot found no « Annuler » and failed in 15 s.
     * Now BenStudio Test's screen in front while the app is away brings the studio back (once per exit, never a loop).
     */
    @Test
    fun theTestScreenInFrontDuringAnExitBringsTheStudioBack() {
        var calls = 0
        val s = Sorties(carnet()) { calls++ }
        s.devantBanc()                 // no run: nothing
        s.etape = "effet_radio"
        s.devantBanc()                 // no exit: nothing
        assertEquals(0, calls)
        s.arret()
        assertEquals(1, calls)
        s.devantBanc()                 // the user came back on the test screen: the studio is brought back
        assertEquals(2, calls)
        s.devantBanc()                 // the fallback itself shows the test screen: no loop
        assertEquals(2, calls)
        s.retour()
        s.voulue = true                // a question asked: the robot's own screen in front is wanted
        s.arret()
        s.devantBanc()
        assertEquals(2, calls)
    }
}
