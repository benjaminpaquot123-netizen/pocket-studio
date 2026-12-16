package com.pocketstudio.app.perf

import android.os.Looper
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
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SessionUi
import com.pocketstudio.app.rhythm.TransportUi
import com.pocketstudio.engine.NativeEngine
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Tour 9, ECRANS-LENTS (BenStudio Test v34, « Images lentes par écran, avec un écran témoin »: the witness 1 %,
 * Structure 41-84 %, sound library 50-52 %, Live 39-51 %, Mes projets up to 20 %). Each screen shown while the song
 * plays for 4 s, the engine's readings moving as the poll moves them (the 16th, its lights, the meters, the bar, the
 * part): every scope composed again in the window is counted. A screen showing the moving song composes again only
 * what shows it; a screen that does not show it (the library, the projects) no more than the witness (the Plus page).
 */
@OptIn(ExperimentalComposeRuntimeApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class FrameBudget1215Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun finish() = h.finish()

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
            val name = Throwable().stackTrace.firstOrNull { f ->
                f.className.startsWith("com.pocketstudio") && !f.className.contains("FrameBudget1215Test")
            }?.let { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
                ?: runCatching {
                    // Composed again on its own (the frame's first): its block's class.
                    val block = scope.javaClass.getDeclaredField("block").apply { isAccessible = true }.get(scope)
                    "? ${block?.javaClass?.name?.substringAfterLast('.')}"
                }.getOrNull() ?: "?"
            val full = if (name.startsWith("?")) "$name [${lastWhy[scope]}] read at ${readAt[scope]}" else name
            byScope[full] = (byScope[full] ?: 0) + 1
        }
        val readAt = java.util.IdentityHashMap<RecomposeScope, String>()
        override fun onReadInScope(scope: RecomposeScope, value: Any) {
            if (readAt[scope] != null) return
            readAt[scope] = Throwable().stackTrace.firstOrNull { f -> f.className.startsWith("com.pocketstudio") && !f.className.contains("FrameBudget1215Test") }
                ?.let { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" } ?: "?"
        }
        override fun onScopeExit(scope: RecomposeScope) {}
        override fun onEndComposition(composition: ObservableComposition) {}
        val why = HashMap<String, Int>()
        val lastWhy = java.util.IdentityHashMap<RecomposeScope, String>()
        override fun onScopeInvalidated(scope: RecomposeScope, value: Any?) {
            val where = Throwable().stackTrace.firstOrNull { f -> f.className.startsWith("com.pocketstudio") && !f.className.contains("FrameBudget1215Test") }
                ?.let { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" } ?: "?"
            val calc = value?.let { v -> runCatching { v.javaClass.getDeclaredField("calculation").apply { isAccessible = true }.get(v)?.javaClass?.name?.substringAfterLast('.') }.getOrNull() }
            val k = "${value?.javaClass?.simpleName} ${calc ?: value.toString().take(60)} <- $where"
            lastWhy[scope] = k
            why[k] = (why[k] ?: 0) + 1
        }
        override fun onScopeDisposed(scope: RecomposeScope) {}
        fun reset() { total = 0; byScope.clear(); why.clear() }
        fun dispose() = handles.forEach { it.dispose() }
        fun top(n: Int = 20) = byScope.entries.sortedByDescending { it.value }.take(n).joinToString("\n") { "  ${it.value} ${it.key}" }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> flow(name: String): MutableStateFlow<T> =
        RhythmViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(h.vm) as MutableStateFlow<T>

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

    private fun settle() = repeat(8) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.mainClock.advanceTimeBy(100); compose.waitForIdle()
    }

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { node.performScrollTo() }
        node.performClick()
        settle()
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /**
     * The song playing for 4 s at 120 BPM (32 16ths, 2 bars), read 30 times a second as the engine's poll reads it:
     * the 16th and its lights at each reading, the Live's clock at each 16th, the meters and loudness, the bar, the part.
     */
    private fun playing(): Counter {
        flow<TransportUi>("_transport").value = h.vm.transport.value.copy(playing = true)
        settle()
        val live = flow<LiveUi>("_live")
        val meters = flow<FloatArray>("_meters")
        val loudness = flow<FloatArray>("_loudness")
        val clock = flow<Int>("_liveClock")
        val bar = flow<Int>("_playBar")
        val session = flow<SessionUi>("_sessionUi")
        clock.value = 0
        bar.value = 0
        session.value = session.value.copy(songIndex = 0)
        settle()
        val counter = Counter()
        val handle = recomposer().observe(counter)
        counter.reset()
        for (i in 0 until READINGS) {
            val step = i * 33 / 125
            if (clock.value != step) clock.value = step
            live.value = LiveUi(step % 16, if (step % 2 == 0) setOf(0) else emptySet(), step, step)
            meters.value = FloatArray(NativeEngine.METERS) { ch -> 0.2f + 0.6f * ((i * 7 + ch * 3) % 10) / 10f }
            loudness.value = FloatArray(NativeEngine.LOUDNESS) { k ->
                when (k) {
                    NativeEngine.LOUDNESS_DRIVE -> 2.5f
                    NativeEngine.LOUDNESS_LOSS -> 0.4f
                    else -> -14f - (i % 5) - k
                }
            }
            if (bar.value != step / 16) {
                bar.value = step / 16
                session.value = session.value.copy(songIndex = (step / 16).coerceAtMost(h.vm.project.value.song.size - 1))
            }
            compose.mainClock.advanceTimeBy(33)
        }
        compose.waitForIdle()
        handle.dispose()
        counter.dispose()
        return counter
    }

    private fun measured(screen: String, c: Counter, max: Int): Int {
        val report = "$screen : ${c.total} scopes composed again in 4 s of playing ($READINGS readings)\n${c.top()}"
        // What made them compose again (the state written, or the parent composing them again: « null »).
        println(report); println("why:\n" + c.why.entries.sortedByDescending { it.value }.take(15).joinToString("\n") { "  ${it.value} ${it.key}" })
        assertTrue(report, c.total <= max)
        return c.total
    }

    /** The witness: the Plus page, which shows nothing of the song playing. */
    @Test
    fun witness() {
        h.start()
        settle()
        tap("tab_Plus")
        check(has("plus_projects")) { "no Plus page" }
        measured("Témoin (Plus)", playing(), WITNESS_MAX)
    }

    @Test
    fun structure() {
        h.start()
        settle()
        tap("tab_Structure")
        measured("Structure (ligne du temps)", playing(), TIMELINE_MAX)
        tap("structure_parts")
        measured("Structure (parties)", playing(), PARTS_MAX)
    }

    @Test
    fun sounds() {
        h.appViewModelsOfThisTest()
        // The library's card is on the Mode simple's Plus page.
        h.start(simple = true)
        settle()
        tap("thumb_more")
        tap("plus_library")
        check(has("library")) { "no library" }
        measured("Bibliothèque de sons", playing(), STILL_MAX)
    }

    @Test
    fun live() {
        h.start()
        settle()
        tap("tab_Live")
        h.awaitTag("live_screen")
        flow<com.pocketstudio.model.LiveState?>("_liveGrid").value = com.pocketstudio.model.LiveState(row = 0)
        settle()
        measured("Live", playing(), LIVE_MAX)
    }

    @Test
    fun projects() {
        h.start()
        settle()
        tap("tab_Plus")
        tap("plus_projects")
        check(has("projects")) { "no projects" }
        measured("Mes projets", playing(), STILL_MAX)
    }

    companion object {
        /** 4 s read 30 times a second. */
        const val READINGS = 120

        /**
         * Measured on 0fdbdf9c3 (counts are exact: the same at each run): the witness 42, Mes projets 42, the library 41,
         * the Live 97 (its counter and its two fitted texts once a beat, lot G), the Structure's timeline 140 (its
         * track headers once at the part's change), the Structure's parts 483: each part's row composed again at each
         * 16th (90), the song's clock at each reading. Fixed: 369, what is left composed again at the part's change
         * (the screen's state built anew in AppRoot.kt, not this lot's file). ECRANS-LENTS-APPROOT (E1b): that state and
         * its actions kept while what they show stays (AppRoot.kt): 291.
         */
        const val WITNESS_MAX = 50
        const val STILL_MAX = 50
        const val TIMELINE_MAX = 160
        const val PARTS_MAX = 300
        const val LIVE_MAX = 110
    }
}
