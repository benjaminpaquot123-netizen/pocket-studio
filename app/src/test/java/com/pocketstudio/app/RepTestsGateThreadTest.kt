package com.pocketstudio.app

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/**
 * INST-ProjectGate, its mechanism replayed: a screen opens on a flow that a worker sets (as ProjectOpeningViewModel.ready), and
 * the effect it brings (ProjectGate's addObserver) must run on the main thread. Under the v1 rule the worker ran 18 of them
 * out of 2692; the emulator's tests take the v2 rule, as here ([RepTestsEmulatorRuleTest]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RepTestsGateThreadTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aGateOpenedByAWorkerRunsItsEffectsOnTheMainThread() {
        val opened = MutableStateFlow(0)
        val ranOn = ConcurrentHashMap<String, AtomicInteger>()
        compose.setContent {
            val round by opened.collectAsStateWithLifecycle()
            if (round > 0) DisposableEffect(round) {
                ranOn.getOrPut(Thread.currentThread().name.substringBefore(" @")) { AtomicInteger() }.incrementAndGet()
                onDispose { }
            }
        }
        compose.waitForIdle()
        // The worker sets the flow while the test's clock moves (the race of the emulator), many times over.
        val worker = thread(name = "opening-worker") {
            repeat(ROUNDS) {
                opened.value = it + 1
                Thread.sleep(0, 200_000)
            }
        }
        while (worker.isAlive) compose.mainClock.advanceTimeByFrame()
        worker.join()
        val until = System.currentTimeMillis() + 10_000
        while (ranOn.isEmpty() && System.currentTimeMillis() < until) compose.mainClock.advanceTimeByFrame()
        assertEquals("the gate's effects ran on (thread = times) $ranOn", setOf(Looper.getMainLooper().thread.name.substringBefore(" @")), ranOn.keys.toSet())
    }

    private companion object {
        const val ROUNDS = 3_000
    }
}
