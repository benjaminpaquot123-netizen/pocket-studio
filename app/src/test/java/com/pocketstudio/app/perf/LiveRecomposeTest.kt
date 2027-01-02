package com.pocketstudio.app.perf

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.ExperimentalComposeRuntimeApi
import androidx.compose.runtime.RecomposeScope
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.tooling.CompositionObserver
import androidx.compose.runtime.tooling.CompositionObserverHandle
import androidx.compose.runtime.tooling.CompositionRegistrationObserver
import androidx.compose.runtime.tooling.ObservableComposition
import androidx.compose.runtime.tooling.observe
import androidx.compose.ui.platform.findViewTreeCompositionContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.TransportUi
import com.pocketstudio.engine.NativeEngine
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot G, G3 (BenStudio Test v24: 38 % slow frames on the Live grid while playing). The Live's clock moves at each
 * 16th; what shows it (the bar.beat counter, its ring, the pads' light) must follow it in drawing, and compose again
 * only when the text it shows changes (once a beat), never at each 16th: a counter composed again lays its text out
 * again (fitted to its box, several measures) at every step.
 */
@OptIn(ExperimentalComposeRuntimeApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class LiveRecomposeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun finish() = h.finish()

    /** Every scope composed again (any composition of the window, subcompositions included), by its block's class. */
    private class Counter : CompositionRegistrationObserver, CompositionObserver {
        var total = 0
        val byScope = HashMap<String, Int>()
        private val handles = ArrayList<CompositionObserverHandle>()
        override fun onCompositionRegistered(composition: ObservableComposition) {
            composition.setObserver(this)?.let { handles += it }
        }
        override fun onCompositionUnregistered(composition: ObservableComposition) {}
        override fun onBeginComposition(composition: ObservableComposition) {}
        override fun onScopeEnter(scope: RecomposeScope) {
            total++
            // The composable entered: the first frame of the app's own code under the runtime's.
            val name = Throwable().stackTrace.firstOrNull { f ->
                f.className.startsWith("com.pocketstudio") && !f.className.contains("LiveRecomposeTest")
            }?.let { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
                ?: runCatching {
                    // Recomposed on its own (the frame's first): its block's class, and what it holds.
                    val block = scope.javaClass.getDeclaredField("block").apply { isAccessible = true }.get(scope)
                    val held = block?.javaClass?.declaredFields?.take(3)?.joinToString(",") { f ->
                        f.isAccessible = true
                        f.get(block)?.javaClass?.name?.substringAfterLast('.') ?: "null"
                    }
                    "? ${block?.javaClass?.name?.substringAfterLast('.')} [$held]"
                }.getOrNull() ?: "?"
            byScope[name] = (byScope[name] ?: 0) + 1
        }
        override fun onReadInScope(scope: RecomposeScope, value: Any) {}
        override fun onScopeExit(scope: RecomposeScope) {}
        override fun onEndComposition(composition: ObservableComposition) {}
        override fun onScopeInvalidated(scope: RecomposeScope, value: Any?) {}
        override fun onScopeDisposed(scope: RecomposeScope) {}
        fun reset() { total = 0; byScope.clear() }
        fun top(n: Int = 12) = byScope.entries.sortedByDescending { it.value }.take(n).joinToString("\n") { "  ${it.value} ${it.key}" }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> flow(name: String): MutableStateFlow<T> =
        RhythmViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(h.vm) as MutableStateFlow<T>

    /** The window's recomposer: the app's composition's parent (the root view's, else through its composition). */
    private fun recomposer(): Recomposer {
        val root = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        (root.findViewTreeCompositionContext() as? Recomposer)?.let { return it }
        fun field(o: Any, name: String): Any? {
            var c: Class<*>? = o.javaClass
            while (c != null) {
                runCatching { return c.getDeclaredField(name).apply { isAccessible = true }.get(o) }
                c = c.superclass
            }
            return null
        }
        val wrapped = field(root, "composition") ?: error("no composition on $root")
        val original = field(wrapped, "original") ?: wrapped
        return field(original, "parent") as? Recomposer ?: error("no recomposer: ${field(original, "parent")}")
    }

    /** The Live playing for [readings] readings 33 ms apart, its clock one 16th further every 3 (140 BPM). */
    private fun playing(readings: Int = 60): Counter {
        flow<TransportUi>("_transport").value = h.vm.transport.value.copy(playing = true)
        compose.waitForIdle()
        val counter = Counter()
        val handle = recomposer().observe(counter)
        val live = flow<LiveUi>("_live")
        val meters = flow<FloatArray>("_meters")
        val clock = flow<Int>("_liveClock")
        clock.value = 0
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        counter.reset()
        for (i in 0 until readings) {
            val step = i / 3
            clock.value = step
            live.value = LiveUi(step % 16, if (step % 2 == 0) setOf(0) else emptySet(), step, step)
            meters.value = FloatArray(NativeEngine.METERS) { ch -> 0.2f + 0.6f * ((i * 7 + ch * 3) % 10) / 10f }
            compose.mainClock.advanceTimeBy(33)
        }
        compose.waitForIdle()
        handle.dispose()
        return counter
    }

    @Test
    fun liveCounterComposesOnceABeat() {
        h.start()
        compose.onNodeWithTag("tab_Live").performClick()
        compose.waitForIdle()
        h.awaitTag("live_screen")
        flow<com.pocketstudio.model.LiveState?>("_liveGrid").value = com.pocketstudio.model.LiveState(row = 0)
        compose.waitForIdle()
        val counter = playing()
        val report = "Live : ${counter.total} scopes composed again in 60 readings (20 16ths, 5 beats)\n${counter.top(25)}"
        println(report)
        val counterScopes = counter.byScope.filterKeys { it.startsWith("LiveScreenKt.Counter") }.values.sum()
        assertTrue("the counter composed again $counterScopes times\n$report", counterScopes <= COUNTER_MAX)
        assertTrue(report, counter.total <= LIVE_MAX)
    }

    companion object {
        /** 5 beats in the 60 readings, and a margin: never once a 16th (20). */
        const val COUNTER_MAX = 8
        const val LIVE_MAX = 60
    }
}
