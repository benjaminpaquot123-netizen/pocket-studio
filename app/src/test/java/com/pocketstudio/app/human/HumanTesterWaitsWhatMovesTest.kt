package com.pocketstudio.app.human

import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationState
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REV-233: « attends » pumps real time while slow work runs, but a worker spinning in place (RUNNABLE, the same stack each
 * time) counted as work moving: with the separation's flag up, every « attends » cost the full 120 s cap. A worker whose
 * stack does not change has not moved, and once a wait ended on « nothing moves », the next one does not wait again
 * until something moves.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class HumanTesterWaitsWhatMovesTest : HumanTester("waits") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    @Volatile private var spin = true

    private fun spinInPlace() { while (spin) { Thread.onSpinWait() } }

    @Test
    fun twoWaitsOnAWorkerSpinningInPlaceDoNotCostTheCap() {
        begin()
        val worker = Thread({ spinInPlace() }, "DefaultDispatcher-worker-rev233").apply { isDaemon = true; start() }
        SeparationJob.set(SeparationState.Separating("rev233", 0.5f))
        val began = System.currentTimeMillis()
        try {
            play("attends 1")
            play("attends 1")
        } finally {
            spin = false
            worker.join(2_000)
            SeparationJob.set(SeparationState.Idle)
        }
        val spent = System.currentTimeMillis() - began
        assertTrue("two « attends 1 » on a worker that does not move took $spent ms (at most one still wait: ${HumanTester.STILL_MS} ms)",
            spent < HumanTester.STILL_MS + 8_000)
    }
}
