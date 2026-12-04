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
        var second = 0L
        try {
            play("attends 1")
            val began = System.currentTimeMillis()
            play("attends 1")
            second = System.currentTimeMillis() - began
        } finally {
            spin = false
            worker.join(2_000)
            SeparationJob.set(SeparationState.Idle)
        }
        // The first one waits (a busy worker may be real work: up to the cap); the second, the same work seen, no longer
        // does (each gesture's own rest, at most 5 s with a busy worker, stays).
        assertTrue("the second « attends 1 » on a worker that does not move took $second ms (a still wait is ${HumanTester.STILL_MS} ms)",
            second < HumanTester.STILL_MS - 5_000)
    }
}
