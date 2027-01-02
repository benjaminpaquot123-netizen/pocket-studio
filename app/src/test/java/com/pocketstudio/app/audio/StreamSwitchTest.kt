package com.pocketstudio.app.audio

import com.pocketstudio.engine.StreamSwitch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** REV-1: starting or stopping the sound never freezes the screen. */
class StreamSwitchTest {
    @Test
    fun stoppingTheSoundReturnsAtOnceAndRunsOffTheCallersThread() {
        val release = CountDownLatch(1)
        var closedOn: Thread? = null
        val switch = StreamSwitch(open = { true }, close = {
            closedOn = Thread.currentThread()
            release.await(5, TimeUnit.SECONDS)  // a slow close (fade-out, driver)
        })
        val t0 = System.nanoTime()
        switch.stop()
        val tookMs = (System.nanoTime() - t0) / 1_000_000
        release.countDown()
        switch.settle()
        assertTrue("stop() blocked the caller for $tookMs ms", tookMs < 1000)
        assertNotEquals(Thread.currentThread(), closedOn)
    }

    @Test
    fun aStartAfterAStopRunsAfterItInOrder() {
        val order = Collections.synchronizedList(mutableListOf<String>())
        val switch = StreamSwitch(open = { order += "open"; true }, close = { Thread.sleep(50); order += "close" })
        switch.stop()
        assertTrue(switch.start())
        switch.stop()
        switch.settle()
        assertEquals(listOf("close", "open", "close"), order)
    }
}
