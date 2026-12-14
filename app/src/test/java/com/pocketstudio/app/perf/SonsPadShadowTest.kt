package com.pocketstudio.app.perf

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.ui.layout.LayoutInfo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot G, G1 (BenStudio Test v24: 69 % slow frames on Sons while playing). The redraw and the recompositions of Sons
 * were already small (PlayingRedrawTest, PlayingRecomposeTest); what stays is the GPU: a coloured `Modifier.shadow`
 * under each of the 16 pads (and each pad's LED) is a blurred shadow the phone renders again at every frame a pad
 * lights. The pads' glow is painted instead (a cached soft halo), so no node of the Sons screen carries a shadow.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class SonsPadShadowTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun finish() = h.finish()

    private fun call(o: Any, name: String): Any? = o.javaClass.methods.first { it.name == name && it.parameterCount == 0 }.invoke(o)

    private fun composeView(): View {
        val content = compose.activity.findViewById<ViewGroup>(android.R.id.content)
        return content.getChildAt(0).let { v -> if (v is ViewGroup && v.javaClass.simpleName != "AndroidComposeView") v.getChildAt(0) else v }
    }

    /** Every modifier of a pad (`pad_<lane>` and what it holds) whose element is a shadow (`Modifier.shadow`, or a layer with an elevation). */
    private fun shadows(): List<String> {
        val out = ArrayList<String>()
        fun walk(node: Any, inPad: Boolean) {
            val tag = (call(node, "getSemanticsConfiguration") as androidx.compose.ui.semantics.SemanticsConfiguration?)
                ?.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }
            val pad = inPad || tag?.matches(Regex("pad_\\d+")) == true
            if (pad) for (info in (node as LayoutInfo).getModifierInfo()) {
                val m = info.modifier
                val name = m.javaClass.simpleName
                val elevation = runCatching {
                    m.javaClass.getDeclaredField("shadowElevation").apply { isAccessible = true }.getFloat(m)
                }.getOrDefault(0f)
                if (name.contains("Shadow") || elevation > 0f) out += "$tag $name ${info.coordinates.size}"
            }
            @Suppress("UNCHECKED_CAST")
            for (child in call(node, "getChildren\$ui") as List<Any>) walk(child, pad)
        }
        walk(call(composeView(), "getRoot")!!, false)
        assertTrue("the 16 pads of Sons", padsSeen(call(composeView(), "getRoot")!!) == 16)
        return out
    }

    private fun padsSeen(node: Any): Int {
        val tag = (call(node, "getSemanticsConfiguration") as androidx.compose.ui.semantics.SemanticsConfiguration?)
            ?.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }
        @Suppress("UNCHECKED_CAST")
        return (if (tag?.matches(Regex("pad_\\d+")) == true) 1 else 0) + (call(node, "getChildren\$ui") as List<Any>).sumOf { padsSeen(it) }
    }

    @Test
    fun sonsPadsCarryNoShadow() {
        h.start()
        compose.onNodeWithTag("tab_Sons").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("rhythm").assertExists()
        val found = shadows()
        assertTrue("shadows on Sons: ${found.size}\n${found.joinToString("\n")}", found.isEmpty())
    }
}
