package com.pocketstudio.app.perf

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.snapshots.Snapshot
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
 * Lot G (BenStudio Test v24 on the Xiaomi: slow frames Sons 69 %, Mix 54 %, Live 38 % while playing). Recompositions
 * were already bounded (PlayingRecomposeTest); what a reading still costs is the drawing it makes the phone record
 * again. A draw that reads a moving value records again the layer it sits in: in its own small layer, a few pixels;
 * in the layer of the scrolled screen (or in none, the window's root), the whole screen's texts and shapes.
 *
 * Here the readings move as while playing and, right after each one, before the frame draws, the layers it made dirty
 * are read from the window (the root counting as the whole window when a draw outside any layer read the change).
 * Their area, summed over the readings, is the share of the screen recorded again per reading.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class PlayingRedrawTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun finish() = h.finish()

    @Suppress("UNCHECKED_CAST")
    private fun <T> flow(name: String): MutableStateFlow<T> =
        RhythmViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(h.vm) as MutableStateFlow<T>

    private fun field(o: Any, name: String): Any? {
        var c: Class<*>? = o.javaClass
        while (c != null) {
            runCatching { return c.getDeclaredField(name).apply { isAccessible = true }.get(o) }
            c = c.superclass
        }
        return null
    }

    private fun composeView(): View {
        val content = compose.activity.findViewById<ViewGroup>(android.R.id.content)
        return content.getChildAt(0).let { v -> if (v is ViewGroup && v.javaClass.simpleName != "AndroidComposeView") v.getChildAt(0) else v }
    }

    private fun call(o: Any, name: String): Any? = o.javaClass.methods.first { it.name == name && it.parameterCount == 0 }.invoke(o)

    /** Every layer of the window, with the node it draws (the tags above it, its size in pixels). */
    private fun layers(root: Any): Map<Any, String> {
        val out = HashMap<Any, String>()
        fun walk(node: Any, path: String) {
            val tag = (call(node, "getSemanticsConfiguration") as androidx.compose.ui.semantics.SemanticsConfiguration?)
                ?.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }
            val here = if (tag != null) "${path.split('>').takeLast(2).joinToString(">")}>$tag" else path
            var c: Any? = call(node, "getOuterCoordinator\$ui")
            while (c != null) {
                call(c, "getLayer")?.let { layer ->
                    val size = call(c, "getSize-YbymL2g") as Long
                    out[layer] = "$here ${size shr 32}x${size and 0xffffffffL}"
                }
                c = call(c, "getWrapped\$ui")
            }
            @Suppress("UNCHECKED_CAST")
            for (child in call(node, "getChildren\$ui") as List<Any>) walk(child, here)
        }
        walk(root, "")
        return out
    }

    private class Redraw(val screenArea: Long) {
        var readings = 0
        var area = 0L
        var rootHits = 0
        var nanos = 0L
        val byLayer = HashMap<String, Int>()
        fun share() = area.toDouble() / (readings * screenArea)
        fun report() = "%.0f %% of the screen recorded again per reading (root %d of %d), %.2f ms a reading\n%s".format(
            share() * 100, rootHits, readings, nanos / 1e6 / (readings - 10),
            byLayer.entries.sortedByDescending { it.value }.take(20).joinToString("\n") { "  ${it.value} ${it.key}" },
        )
    }

    private fun playing(readings: Int = 60): Redraw {
        flow<TransportUi>("_transport").value = h.vm.transport.value.copy(playing = true)
        compose.waitForIdle()
        val live = flow<LiveUi>("_live")
        val meters = flow<FloatArray>("_meters")
        val loudness = flow<FloatArray>("_loudness")
        val clock = flow<Int>("_liveClock")
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val view = composeView()
        val root = call(view, "getRoot")!!
        val dirty = field(view, "dirtyLayers") as androidx.collection.MutableObjectList<*>
        val out = Redraw(view.width.toLong() * view.height)
        for (i in 0 until readings) {
            val step = i / 3
            // The previous frame drawn: nothing dirty yet (the window here draws in software, so the layers are
            // recorded again here as the phone's frame does).
            compose.mainClock.advanceTimeBy(1)
            Snapshot.sendApplyNotifications()
            settle(dirty)
            val wasDirty = view.isDirty
            clock.value = i
            live.value = LiveUi(step % 16, if (step % 2 == 0) setOf(0) else emptySet(), step, step)
            meters.value = FloatArray(NativeEngine.METERS) { ch -> 0.2f + 0.6f * ((i * 7 + ch * 3) % 10) / 10f }
            loudness.value = FloatArray(NativeEngine.LOUDNESS) { k ->
                when (k) {
                    NativeEngine.LOUDNESS_DRIVE -> 2.5f
                    NativeEngine.LOUDNESS_LOSS -> 0.4f
                    else -> -14f - (i % 5) - k
                }
            }
            // The frame: what the readings recompose, then lay out and draw again, makes its layers dirty too.
            val t0 = System.nanoTime()
            compose.mainClock.advanceTimeBy(32)
            Snapshot.sendApplyNotifications()
            out.readings++
            val layersNow = ArrayList<Any>()
            dirty.forEach { if (it != null) layersNow += it }
            if (layersNow.isEmpty() && view.isDirty && !wasDirty) {
                out.rootHits++
                out.area += out.screenArea
                out.byLayer["(root)"] = (out.byLayer["(root)"] ?: 0) + 1
            }
            val known = layers(root)
            for (layer in layersNow) {
                val name = known[layer] ?: "? (gone)"
                val dims = name.substringAfterLast(' ').split('x').mapNotNull { it.toLongOrNull() }
                if (dims.size == 2) out.area += dims[0] * dims[1]
                out.byLayer[name] = (out.byLayer[name] ?: 0) + 1
            }
            settle(dirty)
            if (i >= 10) out.nanos += System.nanoTime() - t0
        }
        compose.waitForIdle()
        return out
    }

    /** As the phone's frame does first: every dirty layer recorded again, then none dirty. */
    private fun settle(dirty: androidx.collection.MutableObjectList<*>) {
        repeat(3) {
            val now = ArrayList<Any>()
            dirty.forEach { if (it != null) now += it }
            if (now.isEmpty()) return
            for (layer in now) runCatching { call(layer, "updateDisplayList") }
            dirty.clear()
        }
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun check(screen: String, r: Redraw, max: Double) {
        val report = "$screen : ${r.report()}"
        println(report)
        assertTrue(report, r.share() <= max)
    }

    @Test
    fun sonsRedrawsLittleWhilePlaying() {
        h.start()
        tap("tab_Sons")
        compose.onNodeWithTag("rhythm").assertExists()
        check("Sons", playing(), MAX_SHARE)
    }

    @Test
    fun mixRedrawsLittleWhilePlaying() {
        h.start()
        tap("tab_Mix")
        compose.onNodeWithTag("mixer").assertExists()
        check("Mix", playing(), MIX_MAX)
    }

    @Test
    fun liveRedrawsLittleWhilePlaying() {
        h.start()
        tap("tab_Live")
        h.awaitTag("live_screen")
        flow<com.pocketstudio.model.LiveState?>("_liveGrid").value = com.pocketstudio.model.LiveState(row = 0)
        compose.waitForIdle()
        check("Live", playing(), MAX_SHARE)
    }

    @Test
    fun structureRedrawsLittleWhilePlaying() {
        h.start()
        tap("tab_Structure")
        tap("structure_parts")
        val session = flow<com.pocketstudio.app.rhythm.SessionUi>("_sessionUi")
        session.value = session.value.copy(songIndex = 0)
        check("Structure", playing(), MAX_SHARE)
    }

    companion object {
        const val MAX_SHARE = 0.10

        /** The Mix at 4 % once its meters and numbers stopped recording the faders and the card: a margin, never the 10 % a card laid out again 4 times a second costs. */
        const val MIX_MAX = 0.06
    }
}
