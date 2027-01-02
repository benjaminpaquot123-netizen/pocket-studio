package com.pocketstudio.app.restes

import com.pocketstudio.app.ui.SoundOpener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Lot RESTES-C, défaut 2 (fin de REV-1): « L'ouverture de l'appli ne fige pas l'écran pendant le démarrage du son. » */
class RestesCSoundOpenerTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @org.junit.After fun tearDown() = scope.cancel()

    @Test
    fun openingTheSoundReturnsAtOnceAndOpensOffTheCallersThread() {
        val release = CountDownLatch(1)
        val openedOn = AtomicReference<Thread>()
        val result = AtomicReference<Boolean>()
        val done = CountDownLatch(1)
        val opener = SoundOpener(start = {
            openedOn.set(Thread.currentThread())
            release.await(5, TimeUnit.SECONDS) // a slow driver
            true
        }, stop = {})
        val t0 = System.nanoTime()
        opener.open(scope) { result.set(it); done.countDown() }
        val tookMs = (System.nanoTime() - t0) / 1_000_000
        release.countDown()
        assertTrue(done.await(5, TimeUnit.SECONDS))
        assertTrue("open() blocked the caller for $tookMs ms", tookMs < 1000)
        assertTrue(openedOn.get() !== Thread.currentThread())
        assertEquals(true, result.get())
    }

    @Test
    fun aCloseWhileTheSoundIsOpeningLeavesItShut() {
        val release = CountDownLatch(1)
        val open = AtomicBoolean(false)
        val followed = AtomicBoolean(false)
        val opened = CountDownLatch(1)
        val opener = SoundOpener(start = {
            release.await(5, TimeUnit.SECONDS)
            open.set(true); opened.countDown(); true
        }, stop = { open.set(false) })
        val job = opener.open(scope) { followed.set(true) }
        opener.close() // the app left while the driver was still opening
        release.countDown()
        assertTrue(opened.await(5, TimeUnit.SECONDS))
        kotlinx.coroutines.runBlocking { job.join() }
        assertFalse("the stream stayed open in the background", open.get())
        assertFalse("the follow-up ran after the app left", followed.get())
    }
}
